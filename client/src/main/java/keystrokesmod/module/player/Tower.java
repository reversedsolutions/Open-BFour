package keystrokesmod.module.player;

import keystrokesmod.enums.TowerMode;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.module.setting.TextSetting;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.EnumTowerModeSwitchMap;
import keystrokesmod.unnamed.HypixelUtils;
import keystrokesmod.unnamed.MathUtils;
import keystrokesmod.unnamed.ModuleManager;
import keystrokesmod.unnamed.PlayerMotion;
import keystrokesmod.unnamed.PlayerUtils;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;

public class Tower extends Module {
   public static SliderSetting diagonalSpeed;
   public static boolean towerSprinting;
   public static SliderSetting slowedTicks;
   public static TextSetting description;
   public static SliderSetting mode;
   public static SliderSetting speed;
   public static ButtonSetting disableInLiquid;
   public static int diagonalHoldTicks;
   public static int slowTicksRemaining;
   public static int modeTicks;
   public static ButtonSetting setbackRecovery;
   public static ButtonSetting disableWhileCollided;
   public static boolean towering;
   public static ButtonSetting disableWhileHurt;
   public static boolean towerEnabled;
   public static TowerMode towerMode = TowerMode.Vanilla;
   public static SliderSetting slowedSpeed;
   public static ButtonSetting sprintJumpForward;

   public static void resetState() {
      towering = false;
      towerEnabled = false;
      modeTicks = 0;
      slowTicksRemaining = 0;
      diagonalHoldTicks = 0;
   }

   public static void updateTowerSetting(ButtonSetting var0) {
      if (!var0.getValue()) {
         if (towerEnabled) {
            resetState();
         }
      } else if (!towerEnabled) {
         enableTower();
      }
   }

   public Tower() {
      super("Tower", Category.player);
      this.addSetting(description = new TextSetting("Works with Safewalk & Scaffold."));
      this.addSetting(mode = new SliderSetting("Mode", TowerMode.valuesCache, Enum::name, towerMode.ordinal()));
      this.addSetting(speed = new SliderSetting("Speed", 1.2, 0.5, 8.0, 0.1));
      this.addSetting(diagonalSpeed = new SliderSetting("Diagonal speed", 1.2, 0.5, 8.0, 0.1));
      this.addSetting(slowedSpeed = new SliderSetting("Slowed speed", 1.0, 0.0, 1.0, 0.02));
      this.addSetting(slowedTicks = new SliderSetting("Slowed ticks", 4.0, 0.0, 20.0, 1.0));
      this.addSetting(disableInLiquid = new ButtonSetting("Disable in liquid", true));
      this.addSetting(disableWhileCollided = new ButtonSetting("Disable while collided", false));
      this.addSetting(disableWhileHurt = new ButtonSetting("Disable while hurt", false));
      this.addSetting(setbackRecovery = new ButtonSetting("Setback recovery", false));
      this.addSetting(sprintJumpForward = new ButtonSetting("Sprint jump forward", false));
   }

   static double calculateMotion(boolean var0, double var1) {
      double var3 = ((!var0 ? speed.getValue() : diagonalSpeed.getValue()) + var1) / 10.0 + MathUtils.randomDouble(1.0E-4);
      var3 += PlayerUtils.getSpeedBoost(0.053);
      return !(var3 > 0.0) ? 0.0 : var3;
   }

   static boolean canTower() {
      if (mc.thePlayer.capabilities.isFlying || mc.currentScreen != null) {
         return false;
      }

      if (ModuleManager.isEnabled(ModuleManager.scaffold) && Scaffold.canTower()) {
         ItemStack var0 = mc.thePlayer.getHeldItem();
         if (var0 == null || !(var0.getItem() instanceof ItemBlock)) {
            return false;
         } else if (!PlayerUtils.isMoving() || !PlayerUtils.isJumpKeyDown()) {
            return false;
         } else if (disableInLiquid.getValue() && PlayerUtils.isInLiquid()) {
            return false;
         } else if (disableWhileCollided.getValue() && mc.thePlayer.isCollidedHorizontally) {
            return false;
         } else if (disableWhileHurt.getValue() && mc.thePlayer.hurtTime > 0) {
            return false;
         } else if (setbackRecovery.getValue() && NoRotate.hasRecentRotationSetback(300L)) {
            PlayerUtils.setJumpInput(false);
            return false;
         } else {
            return true;
         }
      } else {
         return false;
      }
   }

   public static void updateTower() {
      if (!canTower()) {
         if (towering) {
            towering = false;
            if (slowTicksRemaining == 0) {
               slowTicksRemaining = slowedTicks.getValueInt();
            }

            modeTicks = 0;
            Scaffold.resetStartY();
         }
      } else {
         if (towering) {
         }

         towering = true;
         slowTicksRemaining = 0;
         towerSprinting = sprintJumpForward.getValue() && !PlayerUtils.isMovingDiagonally();
         PlayerUtils.setJumpInput(false);
         mc.thePlayer.setSprinting(towerSprinting);
      }

      if (slowTicksRemaining > 0) {
         slowTicksRemaining--;
         if (PlayerUtils.isMoving()) {
            boolean var0 = false;
            if (!(PlayerUtils.getSpeedBoost(1.0) > 0.0)) {
               if (!Scaffold.fastScaffoldMode.isJumpMode) {
                  var0 = true;
               } else if (!Scaffold.fastScaffoldMode.canFastScaffold()) {
                  var0 = true;
               } else {
                  PlayerUtils.scaleHorizontalMotion(0.4);
               }
            } else {
               var0 = true;
            }

            if (var0) {
               ClientUtils.setForwardSpeed(slowedSpeed.getValue() / 10.0);
            }
         }
      }
   }

   public static void enableTower() {
      towerEnabled = true;
   }

   public static void modifyMovementPacket(PlayerMotion var0) {
      if (towering) {
         mc.thePlayer.setSprinting(false);
         boolean var1 = PlayerUtils.isMovingDiagonally();
         boolean var2 = false;
         if (!var1) {
            if (diagonalHoldTicks > 0 && ++diagonalHoldTicks < 8) {
               var1 = true;
            }
         } else {
            diagonalHoldTicks = 1;
         }

         label111:
         switch (EnumTowerModeSwitchMap.switchMap[towerMode.ordinal()]) {
            case 1:
               if (mc.thePlayer.onGround) {
                  double var7 = calculateBaseMotion(var1);
                  PlayerUtils.jumpWithMotion(var7);
                  if (var7 > 0.175) {
                     var2 = true;
                  }
               }
               break;
            case 2:
               if (mc.thePlayer.ticksExisted % 2 == 0) {
                  mc.thePlayer.motionY = 0.21 + speed.getValue() * 0.0525;
                  double var6 = Math.min(0.17 + speed.getValue() * 0.015, 0.27) + MathUtils.randomDouble(1.0E-4);
                  ClientUtils.setMotionByMovement(var6);
               }
               break;
            case 3:
            case 4:
               switch (PlayerUtils.getPosYFraction()) {
                  case 0:
                     if (modeTicks > 2) {
                        if (!HypixelUtils.isHypixel()) {
                           var0.onGround = true;
                        } else {
                           var0.y = var0.y + Double.parseDouble("0.0003" + PlayerUtils.getEntityIdJitter());
                        }

                        mc.thePlayer.motionY = 0.0;
                        modeTicks = 0;
                     } else {
                        PlayerUtils.jumpWithMotion(calculateBaseMotion(var1));
                        var0.onGround = true;
                        if (towerMode != TowerMode._2_tick) {
                           modeTicks++;
                        }
                     }
                     break label111;
                  case 4200:
                     mc.thePlayer.motionY = 0.33000001311302185;
                     break label111;
                  case 7500:
                     mc.thePlayer.motionY = 1.0 - mc.thePlayer.posY % 1.0;
                  default:
                     break label111;
               }
            case 5:
            case 6:
               switch (PlayerUtils.getPosYFraction()) {
                  case 0:
                     PlayerUtils.jumpWithMotion(calculateBaseMotion(var1));
                     break label111;
                  case 13:
                  case 1661:
                  case 2492:
                     var0.y = Math.floor(var0.y);
                     if (!HypixelUtils.isHypixel()) {
                        var0.onGround = true;
                     } else {
                        var0.y = var0.y + Double.parseDouble("0.0003" + PlayerUtils.getEntityIdJitter());
                     }

                     if (PlayerUtils.getPosYFraction() == (towerMode != TowerMode._4_tick ? 2492 : 1661)) {
                        mc.thePlayer.motionY--;
                     }
                  default:
                     break label111;
               }
            case 7:
               if (!mc.thePlayer.onGround) {
                  if (modeTicks != 1) {
                     if (modeTicks == 2) {
                        mc.thePlayer.motionY--;
                        modeTicks = 0;
                     }
                  } else {
                     int var3 = PlayerUtils.getPosYFraction();
                     if (var3 != 4191) {
                        if (var3 > 2200 && var3 < 2500) {
                           modeTicks = 2;
                        }
                     } else {
                        mc.thePlayer.motionY = 0.3275;
                     }
                  }
               } else {
                  double var5 = calculateBaseMotion(var1);
                  PlayerUtils.jumpWithMotion(var5);
                  if (var5 > 0.175) {
                     var2 = true;
                  }

                  if (HypixelUtils.isHypixel()) {
                     mc.thePlayer.motionY = mc.thePlayer.motionY - (9.0E-4 - Double.parseDouble("0.00000" + PlayerUtils.getEntityIdJitter()));
                  }

                  modeTicks = 1;
               }
         }

         if (var2 && Scaffold.jumpFacingForward.getValue()) {
            Scaffold.yawFlipTicks = 1;
            Scaffold.jumpPlaceDelay = 3;
         }
      }
   }

   @Override
   public void onSettingsChanged() {
      towerMode = TowerMode.valuesCache[mode.getValueInt()];
   }

   static boolean isCollidingAhead() {
      return !mc.theWorld
         .getCollidingBoundingBoxes(mc.thePlayer, mc.thePlayer.getEntityBoundingBox().offset(-2.0 * mc.thePlayer.motionX, -1.0, -2.0 * mc.thePlayer.motionZ))
         .isEmpty();
   }

   public static void stopTower() {
      towering = false;
      if (towerMode == TowerMode._2__5_tick && modeTicks >= 2 && mc.thePlayer.motionY == 0.41999998688697815) {
         mc.thePlayer.motionY = 0.16659951058455766;
      }

      diagonalHoldTicks = 0;
      modeTicks = 0;
   }

   static double calculateBaseMotion(boolean var0) {
      return calculateMotion(var0, 0.0);
   }
}
