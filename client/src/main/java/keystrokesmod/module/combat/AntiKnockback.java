package keystrokesmod.module.combat;

import java.lang.reflect.Field;
import java.util.HashMap;
import keystrokesmod.enums.ReflectField;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.movement.LongJump;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.module.setting.TextSetting;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.HypixelUtils;
import keystrokesmod.unnamed.KeystrokesMod;
import keystrokesmod.unnamed.MathUtils;
import keystrokesmod.unnamed.ModuleManager;
import keystrokesmod.unnamed.PlayerMotion;
import keystrokesmod.unnamed.PlayerUtils;
import keystrokesmod.unnamed.ReflectionManager;
import net.minecraft.init.Items;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.network.play.server.S27PacketExplosion;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.input.Mouse;

public class AntiKnockback extends Module {
   public static SliderSetting horizontal;
   public static Field motionXField = ReflectField.motionX.get();
   public static ButtonSetting cancelOffGround;
   public static SliderSetting damageBoost;
   public static long lastExplosionCancelTime;
   public static Field motionYField = ReflectField.motionY.get();
   public static ButtonSetting boostWithLMB;
   public static ButtonSetting unusedSetting;
   public static ButtonSetting cancelExplosion;
   public static ButtonSetting cancelWhileFalling;
   public static boolean boostPending;
   public static ButtonSetting cancelBurning;
   public static ButtonSetting disableInLobby;
   public static Field motionZField = ReflectField.motionZ.get();
   public static long fireballStage;
   public static long cancelCounter;
   public static SliderSetting vertical;
   public static TextSetting description;
   public static long lastFireballTime;
   public static SliderSetting cancelInterval;

   @Override
   public String getInfo() {
      return horizontal.getValueString() + " " + vertical.getValueString();
   }

   @Override
   public String getDisplayName() {
      return this.appendInfo("Velocity");
   }

   public static void onBlockPlacement(C08PacketPlayerBlockPlacement var0) {
      if (var0.getPlacedBlockDirection() != 255) {
         if (var0.getStack() != null && var0.getStack().getItem() == Items.fire_charge) {
            if (!ModuleManager.isEnabled(ModuleManager.longJump) || LongJump.lastFireballTime <= 0L) {
               lastFireballTime = System.currentTimeMillis();
               fireballStage = 1L;
               if (KeystrokesMod.debugMode) {
                  ClientUtils.sendDebugMessage(ModuleManager.antiKnockback, "&7sent interact c08 with fireball");
               }
            }
         }
      }
   }

   @Override
   public void onUpdate() {
      if (fireballStage > 0L && ClientUtils.absDiff(lastFireballTime, System.currentTimeMillis()) > 750L) {
         resetFireballState();
         if (KeystrokesMod.debugMode) {
            ClientUtils.sendDebugMessage(ModuleManager.antiKnockback, "&7time limit exceeded, reset fireball stage");
         }
      }

      if (boostPending) {
         boostPending = false;
         double var1 = ClientUtils.getHorizontalSpeed();
         double var3 = var1 * damageBoost.getValue();
         var3 = Math.max(var3, 0.35);
         var3 -= MathUtils.randomDouble(0.001);
         ClientUtils.setMotionByMovement(var3);
      }
   }

   @SubscribeEvent
   public void onEntityJoinWorld(EntityJoinWorldEvent var1) {
      if (var1.entity == mc.thePlayer) {
         boostPending = false;
      }
   }

   @Override
   public void onEnable() {
      if (ReflectionManager.checkError(this)) {
         ;
      }
   }

   static boolean modifyVelocity(S12PacketEntityVelocity var0) {
      double var1 = horizontal.getValue();
      double var3 = vertical.getValue();
      if (var1 == 0.0 && var3 == 0.0) {
         return true;
      }

      try {
         if (var1 == 0.0) {
            mc.thePlayer.motionY = motionYField.getInt(var0) / 8000.0 * (var3 / 100.0);
            return true;
         }

         if (var1 != 100.0) {
            double var5 = var1 / 100.0;
            int var7 = (int)(motionXField.getInt(var0) * var5);
            int var8 = (int)(motionZField.getInt(var0) * var5);
            motionXField.setInt(var0, var7);
            motionZField.setInt(var0, var8);
         }

         if (var3 != 100.0) {
            int var10 = (int)(motionYField.getInt(var0) * (var3 / 100.0));
            motionYField.setInt(var0, var10);
         }
      } catch (IllegalAccessException var9) {
      }

      return false;
   }

   static void resetFireballState() {
      fireballStage = 0L;
      lastFireballTime = 0L;
   }

   @Override
   public void onDisable() {
      cancelCounter = 0L;
      lastExplosionCancelTime = 0L;
      resetFireballState();
   }

   public static boolean onExplosionPacket(S27PacketExplosion var0) {
      if (disableInLobby.getValue() && HypixelUtils.getDuelState() == 1) {
         return false;
      }

      double var1 = mc.thePlayer.getDistanceSq(var0.getX(), var0.getY(), var0.getZ());
      if (fireballStage == 1L && var1 <= 6.0) {
         lastFireballTime = System.currentTimeMillis();
         fireballStage = 2L;
         if (KeystrokesMod.debugMode) {
            ClientUtils.sendDebugMessage(ModuleManager.antiKnockback, "&7detected s27 from self-inflicted fireball");
         }

         return true;
      } else if (cancelExplosion.getValue() && var1 <= 15.0) {
         lastExplosionCancelTime = System.currentTimeMillis();
         return true;
      } else {
         return false;
      }
   }

   static boolean shouldBoost() {
      return damageBoost.isModified()
         && (!boostWithLMB.getValue() || Mouse.isButtonDown(0))
         && !mc.thePlayer.onGround
         && PlayerUtils.isMoving()
         && !PlayerUtils.isInLiquid();
   }

   public static void onPlayerInput(PlayerMotion var0) {
   }

   public AntiKnockback() {
      super("AntiKnockback", Category.combat, 0);
      this.addSetting(description = new TextSetting("Overrides Velocity."));
      this.addSetting(horizontal = new SliderSetting("Horizontal", "%", 100.0, 0.0, 100.0, 1.0));
      this.addSetting(vertical = new SliderSetting("Vertical", "%", 100.0, 0.0, 100.0, 1.0));
      this.addSetting(disableInLobby = new ButtonSetting("Disable in lobby", false));
      this.addSetting(cancelBurning = new ButtonSetting("Cancel burning", false));
      this.addSetting(cancelExplosion = new ButtonSetting("Cancel explosion", false));
      this.addSetting(cancelWhileFalling = new ButtonSetting("Cancel while falling", false));
      this.addSetting(cancelOffGround = new ButtonSetting("Cancel off ground", false));
      HashMap var1 = new HashMap();
      var1.put(1.0, "§cDisabled");
      this.addSetting(cancelInterval = new SliderSetting("Cancel interval", "", 1.0, 1.0, 5.0, 1.0, var1));
      HashMap var2 = new HashMap();
      var2.put(0.8, "§cDisabled");
      this.addSetting(damageBoost = new SliderSetting("Damage boost", "x", 0.8, 0.8, 1.6, 0.01, var2));
      this.addSetting(boostWithLMB = new ButtonSetting("Boost with LMB", false));
   }

   public static boolean onVelocityPacket(S12PacketEntityVelocity var0) {
      if (disableInLobby.getValue() && HypixelUtils.getDuelState() == 1) {
         return false;
      }

      if (fireballStage == 2L) {
         resetFireballState();
         if (KeystrokesMod.debugMode) {
            ClientUtils.sendDebugMessage(ModuleManager.antiKnockback, "&7cancelling fireball s12");
         }

         return false;
      } else {
         if (ModuleManager.isEnabled(ModuleManager.longJump) && LongJump.motionTickCounter == 0) {
            return false;
         }

         if (lastExplosionCancelTime > 0L) {
            if (ClientUtils.absDiff(lastExplosionCancelTime, System.currentTimeMillis()) < 10L) {
               if (KeystrokesMod.debugMode) {
                  ClientUtils.sendDebugMessage(
                     ModuleManager.antiKnockback,
                     "&7cancelling s12 from s27, time: &b" + ClientUtils.absDiff(lastExplosionCancelTime, System.currentTimeMillis()) + "ms"
                  );
               }

               lastExplosionCancelTime = 0L;
               return true;
            }

            lastExplosionCancelTime = 0L;
         }

         if (!mc.thePlayer.onGround) {
            if (shouldBoost()) {
               boostPending = true;
               return false;
            }

            if (cancelOffGround.getValue()) {
               return true;
            }

            if (cancelWhileFalling.getValue()
               && (mc.thePlayer.motionY < -0.55 || mc.thePlayer.motionY < -0.08 && PlayerUtils.getDistanceToGround(mc.thePlayer) > 5.0)) {
               return true;
            }
         }

         if (cancelBurning.getValue() && mc.thePlayer.isBurning() && Math.abs(var0.getMotionX()) < 2010 && Math.abs(var0.getMotionZ()) < 2010) {
            return true;
         } else if (cancelInterval.isModified() && ++cancelCounter >= cancelInterval.getValue() && !mc.thePlayer.onGround) {
            cancelCounter = 0L;
            return true;
         } else {
            return modifyVelocity(var0);
         }
      }
   }
}
