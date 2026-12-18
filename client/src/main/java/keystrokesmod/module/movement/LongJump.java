package keystrokesmod.module.movement;

import keystrokesmod.enums.LongJumpMode;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.player.Scaffold;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.LongJumpModeSwitch;
import keystrokesmod.unnamed.ModuleManager;
import keystrokesmod.unnamed.PacketUtils;
import keystrokesmod.unnamed.PlayerMotion;
import keystrokesmod.unnamed.PlayerUtils;
import keystrokesmod.unnamed.RotationUtils;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.server.S27PacketExplosion;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;

public class LongJump extends Module {
   public static LongJumpMode[] modeValues = LongJumpMode.getValues();
   public static SliderSetting verticalMotion;
   public static ButtonSetting addMotion;
   public static ButtonSetting jump;
   public static int motionTickCounter = -1;
   public static SliderSetting horizontalBoost;
   public static long lastFireballTime;
   public static ButtonSetting stopMotionOnDisable;
   public static SliderSetting motionTicks;
   public static LongJumpMode currentMode = LongJumpMode.Vanilla;
   public static int fireballDelayTicks;
   public static SliderSetting mode;
   public static ButtonSetting invertYaw;
   public static int previousSlot = -1;

   static void applyHorizontalBoost() {
      if (horizontalBoost.getValue() != 0.0) {
         double var0 = horizontalBoost.getValue();
         ClientUtils.setMotionByMovement(var0);
      }
   }

   public static void onMoveInput(PlayerMotion var0) {
      switch (LongJumpModeSwitch.modeSwitch[currentMode.ordinal()]) {
         case 1:
            applyHorizontalBoost();
            applyVerticalMotion();
            break;
         case 2:
            if (fireballDelayTicks > 0 && ++fireballDelayTicks >= 3) {
               fireballDelayTicks = 0;
               int var1 = findValidFireballSlot(false);
               if (var1 != -1) {
                  mc.thePlayer.inventory.currentItem = var1;
                  float[] var2 = getFireballRotation();
                  MovingObjectPosition var3 = PlayerUtils.rayTraceFromPlayer(3.0, var2[0], var2[1]);
                  MovingObjectPosition var4 = null;
                  if (var3 != null && var3.typeOfHit == MovingObjectType.BLOCK) {
                     var4 = mc.objectMouseOver;
                     mc.objectMouseOver = var3;
                  }

                  lastFireballTime = System.currentTimeMillis();
                  PlayerUtils.rightClickMouse();
                  if (var4 != null) {
                     mc.objectMouseOver = var4;
                  }

                  if (jump.getValue() && mc.thePlayer.onGround && !PlayerUtils.isInLiquid()) {
                     PlayerUtils.jump();
                  }
               }
            } else if (motionTickCounter == 1) {
               if (invertYaw.getValue()) {
                  mc.thePlayer.motionY += 0.025;
               }

               applyHorizontalBoost();
            }
      }
   }

   static int findFireballSlot() {
      for (int var0 = 0; var0 < InventoryPlayer.getHotbarSize(); var0++) {
         ItemStack var1 = mc.thePlayer.inventory.getStackInSlot(var0);
         if (var1 != null && var1.getItem() == Items.fire_charge) {
            return var0;
         }
      }

      return -1;
   }

   @Override
   public void onEnable() {
      if (horizontalBoost.getValue() == 0.0 && verticalMotion.getValue() == 0.0) {
         ClientUtils.sendModuleMessage(ModuleManager.longJump, "&cValues are set to 0!");
         this.disable();
      } else {
         if (currentMode == LongJumpMode.Fireball_Auto) {
            int var1 = findValidFireballSlot(true);
            if (var1 != -1) {
               previousSlot = mc.thePlayer.inventory.currentItem;
               mc.thePlayer.inventory.currentItem = var1;
               fireballDelayTicks = 1;
            }
         }
      }
   }

   static void restoreHotbarSlot() {
      if (previousSlot != -1) {
         mc.thePlayer.inventory.currentItem = previousSlot;
         previousSlot = -1;
      }
   }

   public static boolean onExplosionPacket(S27PacketExplosion var0) {
      if (lastFireballTime != 0L && !(mc.thePlayer.getDistanceSq(var0.getX(), var0.getY(), var0.getZ()) > 9.0)) {
         lastFireballTime = 0L;
         restoreHotbarSlot();
         motionTickCounter = 0;
         return true;
      } else {
         return false;
      }
   }

   static void applyVerticalMotion() {
      if (verticalMotion.getValue() != 0.0) {
         double var0 = verticalMotion.getValue();
         if (!addMotion.getValue()) {
            mc.thePlayer.motionY = var0;
         } else {
            mc.thePlayer.motionY += var0;
         }
      }

      if (invertYaw.getValue()) {
         mc.thePlayer.motionY += 0.025;
      }
   }

   static int findValidFireballSlot(boolean var0) {
      int var1 = findFireballSlot();
      if (var1 != -1) {
         if (Scaffold.scaffolding || var0 && PlayerUtils.getDistanceToGround(mc.thePlayer) > 3.0 || !var0 && !PacketUtils.isInteractionIdle()) {
            ClientUtils.sendModuleMessage(ModuleManager.longJump, "&cCan't throw fireball right now.");
            ModuleManager.longJump.disable();
            var1 = -1;
         }
      } else {
         ClientUtils.sendModuleMessage(ModuleManager.longJump, "&cFireball not found.");
         ModuleManager.longJump.disable();
      }

      return var1;
   }

   @Override
   public void onDisable() {
      if (stopMotionOnDisable.getValue()) {
         ClientUtils.setMotionByMovement(0.0);
      }

      fireballDelayTicks = 0;
      lastFireballTime = 0;
      motionTickCounter = -1;
      restoreHotbarSlot();
   }

   public static void onTickUpdate() {
      if (motionTickCounter != -1) {
         if (++motionTickCounter > motionTicks.getValue()) {
            ModuleManager.longJump.disable();
            return;
         }
      } else if (!currentMode.usesFireball) {
         motionTickCounter = 1;
      }

      if (currentMode == LongJumpMode.Fireball_Auto) {
         if (lastFireballTime > 0L && ClientUtils.absDiff(lastFireballTime, System.currentTimeMillis()) > 750L) {
            ClientUtils.sendModuleMessage(ModuleManager.longJump, "&cFireball timed out.");
            ModuleManager.longJump.disable();
            return;
         }

         if (motionTickCounter > 0) {
            applyVerticalMotion();
         }
      }
   }

   @Override
   public void onSettingsChanged() {
      currentMode = modeValues[(int)mode.getValue()];
      if (this.isEnabled()) {
         this.disable();
      }
   }

   public LongJump() {
      super("Long Jump", Category.movement, 0);
      this.addSetting(mode = new SliderSetting("Mode", modeValues, Enum::name, 0.0));
      this.addSetting(horizontalBoost = new SliderSetting("Horizontal boost", 0.0, 0.0, 4.0, 0.05));
      this.addSetting(verticalMotion = new SliderSetting("Vertical motion", 0.0, 0.0, 1.0, 0.01));
      this.addSetting(motionTicks = new SliderSetting("Motion ticks", 1.0, 1.0, 80.0, 1.0));
      this.addSetting(addMotion = new ButtonSetting("Add motion", false));
      this.addSetting(invertYaw = new ButtonSetting("Invert yaw", false));
      this.addSetting(jump = new ButtonSetting("Jump", false));
      this.addSetting(stopMotionOnDisable = new ButtonSetting("Stop motion on disable", false));
   }

   public static float[] getFireballRotation() {
      float var0;
      float var1;
      if (!invertYaw.getValue()) {
         var0 = mc.thePlayer.rotationYaw;
         var1 = 90.0F;
      } else {
         var0 = mc.thePlayer.rotationYaw - 180.0F + (float)RotationUtils.randomOffset();
         var1 = 85.0F;
      }

      return new float[]{var0, var1};
   }
}
