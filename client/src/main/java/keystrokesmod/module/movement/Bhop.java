package keystrokesmod.module.movement;

import keystrokesmod.enums.BhopMode;
import keystrokesmod.enums.NoSlowMode;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.player.BedAura;
import keystrokesmod.module.player.NoRotate;
import keystrokesmod.module.player.Scaffold;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.EnumBhopModeSwitchMap;
import keystrokesmod.unnamed.HypixelUtils;
import keystrokesmod.unnamed.KeystrokesMod;
import keystrokesmod.unnamed.MathUtils;
import keystrokesmod.unnamed.ModuleManager;
import keystrokesmod.unnamed.PlayerMotion;
import keystrokesmod.unnamed.PlayerUtils;
import net.minecraft.network.play.server.S12PacketEntityVelocity;

public class Bhop extends Module {
   public static ButtonSetting maximizeStrafe;
   public static boolean setbackFlag;
   public static BhopMode bhopMode = BhopMode.Ground;
   public static SliderSetting speed;
   public static ButtonSetting autoJump;
   public static ButtonSetting disableWhileSneaking;
   public static SliderSetting strafeDecay;
   public static ButtonSetting setbackRecovery;
   public static int setbackTicks;
   public static long lastDamageTime;
   public static SliderSetting offset;
   public static SliderSetting mode;
   public static ButtonSetting disableInLiquid;
   public static double lastMinY;
   public static ButtonSetting disableInInventory;
   public static ButtonSetting stopMotion;

   public static void resetJumpInput() {
      if (canBhop()) {
         PlayerUtils.setJumpInput(false);
      }
   }

   @Override
   public void onDisable() {
      if (stopMotion.getValue()) {
         ClientUtils.setMotionByMovement(0.0);
      }

      setbackTicks = 0;
      lastMinY = lastDamageTime = 0;
      setbackFlag = false;
      bhopMode.onDisable();
   }

   @Override
   public void onSettingsChanged() {
      bhopMode = BhopMode.valuesCache[mode.getValueInt()];
   }

   @Override
   public String getInfo() {
      if (bhopMode == BhopMode._8_tick || bhopMode == BhopMode._9_tick) {
         return "Low";
      } else {
         return bhopMode != BhopMode._9_tick_strafe && bhopMode != BhopMode._11_tick_strafe ? mode.getValueString() : "Semi";
      }
   }

   public Bhop() {
      super("Bhop", Category.movement, 0);
      this.addSetting(mode = new SliderSetting("Mode", BhopMode.valuesCache, Enum::name, bhopMode.ordinal()));
      this.addSetting(speed = new SliderSetting("Speed", "x", 1.0, 0.9, 2.5, 0.02));
      this.addSetting(offset = new SliderSetting("Offset", 0.0, -2.0, 2.0, 0.05));
      this.addSetting(strafeDecay = new SliderSetting("Strafe decay", 0.0, 0.0, 0.5, 0.01));
      this.addSetting(autoJump = new ButtonSetting("Auto jump", false));
      this.addSetting(disableInInventory = new ButtonSetting("Disable in inventory", true));
      this.addSetting(disableInLiquid = new ButtonSetting("Disable in liquid", true));
      this.addSetting(disableWhileSneaking = new ButtonSetting("Disable while sneaking", true));
      this.addSetting(maximizeStrafe = new ButtonSetting("Maximize strafe", false));
      this.addSetting(setbackRecovery = new ButtonSetting("Setback recovery", false));
      this.addSetting(stopMotion = new ButtonSetting("Stop motion", false));
   }

   static void applyBhopMotion(PlayerMotion var0, boolean var1) {
      if (!mc.thePlayer.onGround) {
         if (!mc.thePlayer.isCollidedHorizontally) {
            if (!var1 || setbackTicks < 0) {
               return;
            }

            double var2 = ClientUtils.getHorizontalSpeed();
            switch (EnumBhopModeSwitchMap.switchMap[bhopMode.ordinal()]) {
               case 1:
               case 2:
                  if (bhopMode == BhopMode.Damage && System.currentTimeMillis() - lastDamageTime < 500L) {
                     ClientUtils.setMotionByMovement(var2);
                  } else if (maximizeStrafe.getValue()) {
                     switch (PlayerUtils.getMotionYFraction()) {
                        case -4475:
                           if (PlayerUtils.getDistanceToGround(mc.thePlayer) < 1.0) {
                              ClientUtils.setMotionByMovement(var2);
                           }

                           return;
                        case 3332:
                           ClientUtils.setMotionByMovement(var2);
                     }
                  }
                  break;
               case 3:
                  ClientUtils.setMotionByMovement(var2);
                  break;
               case 4:
                  if (PlayerUtils.getDistanceToGround(mc.thePlayer) > 1.25 && HypixelUtils.isHypixel()) {
                     bhopMode.glideBlocked = 1;
                  } else {
                     double var14 = 0.0;
                     double var6 = 0.0;
                     switch (PlayerUtils.getMotionYFraction()) {
                        case -3766:
                           var14 = -0.15 + Double.parseDouble("0.00000" + PlayerUtils.getEntityIdJitter());
                           var6 = 0.275;
                           break;
                        case -2254:
                           var14 = -0.1;
                           var6 = 0.27;
                           break;
                        case -2225:
                        case -1470:
                           var6 = 0.27;
                           break;
                        case -1764:
                           var14 = -0.07;
                           var6 = 0.27;
                           break;
                        case 3332:
                           bhopMode.glideBlocked = 0;
                           var6 = var2;
                     }

                     if (bhopMode.glideBlocked == 0) {
                        if (var14 != 0.0) {
                           mc.thePlayer.motionY = var14;
                        }

                        if (var6 != 0.0) {
                           var6 = Math.max(var2, var6);
                           if (PlayerUtils.airTicks > 1) {
                              var6 *= 1.0 - strafeDecay.getValue();
                           }

                           ClientUtils.setMotionByMovement(var6);
                        }
                     }
                  }
                  break;
               case 5:
                  switch (PlayerUtils.getMotionYFraction()) {
                     case -4674:
                        if (maximizeStrafe.getValue() && PlayerUtils.getDistanceToGround(mc.thePlayer) < 1.0) {
                           ClientUtils.setMotionByMovement(var2);
                        }

                        return;
                     case -3920:
                        mc.thePlayer.motionY -= 0.0049;
                        return;
                     case -1050:
                        mc.thePlayer.motionY -= 0.215;
                        return;
                     case -262:
                        mc.thePlayer.motionY -= 9.0E-4;
                        return;
                     case 682:
                        mc.thePlayer.motionY -= 0.015;
                        return;
                     case 1648:
                        double var13 = !HypixelUtils.isHypixel() ? 0.18 : 0.015158;
                        mc.thePlayer.motionY = mc.thePlayer.motionY - (var13 + Double.parseDouble("0.000000" + PlayerUtils.getEntityIdJitter()));
                        return;
                     case 3332:
                        if (maximizeStrafe.getValue()) {
                           ClientUtils.setMotionByMovement(var2);
                        }

                        return;
                     default:
                        return;
                  }
               case 6:
                  switch (PlayerUtils.getMotionYFraction()) {
                     case -4269:
                        if (maximizeStrafe.getValue() && PlayerUtils.getDistanceToGround(mc.thePlayer) < 1.0) {
                           ClientUtils.setMotionByMovement(var2);
                        }

                        return;
                     case -886:
                        mc.thePlayer.motionY -= 0.12;
                        return;
                     case 1648:
                        double var12 = !HypixelUtils.isHypixel() ? 0.08 : 0.014;
                        mc.thePlayer.motionY = mc.thePlayer.motionY - (var12 + Double.parseDouble("0.00000" + PlayerUtils.getEntityIdJitter()));
                        return;
                     case 3332:
                        if (maximizeStrafe.getValue()) {
                           ClientUtils.setMotionByMovement(var2);
                        }

                        return;
                     default:
                        return;
                  }
               case 7:
                  switch (PlayerUtils.getMotionYFraction()) {
                     case -4530:
                     case -3822:
                     case 3332:
                        if (PlayerUtils.getDistanceToGround(mc.thePlayer) < 1.0) {
                           ClientUtils.setMotionByMovement(var2);
                        }

                        return;
                     case -3920:
                        if (!(PlayerUtils.getDistanceToGround(mc.thePlayer) < 1.0)) {
                           mc.thePlayer.motionY -= 0.0049;
                        } else {
                           mc.thePlayer.motionY = -0.31;
                           ClientUtils.setMotionByMovement(var2 * (1.0 - strafeDecay.getValue()));
                        }

                        return;
                     case -1050:
                        mc.thePlayer.motionY -= 0.215;
                        return;
                     case -262:
                        mc.thePlayer.motionY -= 9.0E-4;
                        return;
                     case 682:
                        mc.thePlayer.motionY -= 0.015;
                        return;
                     case 1648:
                        double var11 = !HypixelUtils.isHypixel() ? 0.18 : 0.015158;
                        mc.thePlayer.motionY = mc.thePlayer.motionY - (var11 + Double.parseDouble("0.000000" + PlayerUtils.getEntityIdJitter()));
                        return;
                     default:
                        return;
                  }
               case 8:
                  boolean var4 = false;
                  switch (PlayerUtils.getMotionYFraction()) {
                     case -3920:
                        if (!(PlayerUtils.getDistanceToGround(mc.thePlayer) < 1.0)) {
                           mc.thePlayer.motionY -= 0.0049;
                        } else {
                           mc.thePlayer.motionY = -0.31;
                           ClientUtils.setMotionByMovement(var2 * (1.0 - strafeDecay.getValue()));
                        }
                        break;
                     case -3822:
                        mc.thePlayer.motionY += 0.15;
                        var4 = true;
                        break;
                     case -3060:
                        mc.thePlayer.motionY += 0.1;
                        var4 = true;
                        break;
                     case -2802:
                        mc.thePlayer.motionY += 0.2;
                        var4 = true;
                        break;
                     case -1570:
                        var4 = true;
                        break;
                     case -1050:
                        mc.thePlayer.motionY -= 0.215;
                        break;
                     case -262:
                        mc.thePlayer.motionY -= 9.0E-4;
                        break;
                     case 682:
                        mc.thePlayer.motionY -= 0.015;
                        break;
                     case 1648:
                        double var5 = !HypixelUtils.isHypixel() ? 0.18 : 0.015158;
                        mc.thePlayer.motionY = mc.thePlayer.motionY - (var5 + Double.parseDouble("0.000000" + PlayerUtils.getEntityIdJitter()));
                        break;
                     case 3332:
                        ClientUtils.setMotionByMovement(var2);
                  }

                  if (var4 && PlayerUtils.getDistanceToGround(mc.thePlayer) < 1.0) {
                     ClientUtils.setMotionByMovement(var2);
                  }
            }
         }
      } else {
         PlayerUtils.jump();
         if (var1) {
            double var10 = PlayerUtils.getSpeedBoost(0.06);
            if (var10 == 0.06) {
               var10 = 0.03;
            }

            double var15 = ClientUtils.getHorizontalSpeed();
            double var17 = 0.48475 + var10;
            double var8 = var17 * speed.getValue() + offset.getValue() / 100.0 - MathUtils.randomDouble(1.0E-4);
            if (!PlayerUtils.getMoveDirection().forward) {
               var8 += 0.03;
            }

            if (var8 < var15) {
               var8 = var15;
            }

            if (setbackFlag) {
               setbackFlag = false;
               var8 *= 0.95;
            }

            ClientUtils.setMotionByMovement(var8);
            if (KeystrokesMod.debugMode) {
               ClientUtils.sendDebugMessage(ModuleManager.bhop, "&7speed set to &b" + var8);
            }
         }

         if (setbackTicks != -1) {
            if (setbackTicks == -2) {
               setbackTicks = 0;
            }
         } else {
            setbackTicks--;
         }
      }
   }

   static boolean canBhop() {
      if (mc.thePlayer.capabilities.isFlying) {
         return false;
      }

      if (Scaffold.scaffolding || ModuleManager.isEnabled(ModuleManager.fly)) {
         return false;
      }

      if (BedAura.disableBhop.getValue() && BedAura.targetBlock != null) {
         return false;
      }

      if (disableInInventory.getValue() && PlayerUtils.isInventoryOpen()) {
         return false;
      }

      if (disableInLiquid.getValue() && PlayerUtils.isInLiquid()) {
         return false;
      }

      if (disableWhileSneaking.getValue() && mc.thePlayer.isSneaking()) {
         return false;
      }

      if (!NoSlow.jumpModeActive && (NoSlow.currentMode != NoSlowMode.Jump || NoSlow.usingTicks <= 0)) {
         if (setbackRecovery.getValue() && NoRotate.hasRecentSetback(300L)) {
            setbackTicks = -1;
            setbackFlag = true;
            return false;
         } else {
            return true;
         }
      } else {
         return false;
      }
   }

   public static void onMoveInput(PlayerMotion var0) {
      if (canBhop()) {
         boolean var1 = PlayerUtils.isMoving();
         if (var1 || autoJump.getValue()) {
            applyBhopMotion(var0, var1);
         } else if (stopMotion.getValue()) {
            ClientUtils.setMotionByMovement(0.0);
         }
      }

      lastMinY = var0.y;
   }

   public static void onVelocityPacket(S12PacketEntityVelocity var0) {
      if (bhopMode == BhopMode.Damage && var0.getMotionY() != -627) {
         lastDamageTime = System.currentTimeMillis();
         if (KeystrokesMod.debugMode) {
            ClientUtils.sendDebugMessage(ModuleManager.bhop, "&7damage taken by player: &d" + var0.getMotionY());
         }
      }
   }
}
