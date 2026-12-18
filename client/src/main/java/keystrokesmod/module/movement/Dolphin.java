package keystrokesmod.module.movement;

import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.PlayerUtils;
import net.minecraft.client.settings.GameSettings;

public class Dolphin extends Module {
   public static SliderSetting verticalSpeed;
   public static ButtonSetting disableWhileUsing;
   public static ButtonSetting disableVerticalWhileMoving;
   public static SliderSetting horizontalSpeed;
   public static ButtonSetting buoyant;
   public static ButtonSetting forwardOnly;

   public Dolphin() {
      super("Dolphin", Category.movement, 0);
      this.addSetting(horizontalSpeed = new SliderSetting("Horizontal speed", 1.0, 1.0, 8.0, 0.1));
      this.addSetting(verticalSpeed = new SliderSetting("Vertical speed", 1.0, 1.0, 8.0, 0.1));
      this.addSetting(buoyant = new ButtonSetting("Buoyant", false));
      this.addSetting(disableWhileUsing = new ButtonSetting("Disable while using", true));
      this.addSetting(disableVerticalWhileMoving = new ButtonSetting("Disable vertical while moving", false));
      this.addSetting(forwardOnly = new ButtonSetting("Forward only", true));
   }

   public static void onWaterTick() {
      if (mc.thePlayer.isInWater() && !mc.thePlayer.capabilities.isFlying) {
         if (!disableWhileUsing.getValue() || !mc.thePlayer.isUsingItem()) {
            if (!forwardOnly.getValue() || mc.gameSettings.keyBindForward.isPressed()) {
               if (buoyant.getValue()) {
                  mc.thePlayer.motionY = 0.0;
               }

               if (PlayerUtils.isMoving()) {
                  double var0 = 0.078 * horizontalSpeed.getValue();
                  ClientUtils.setMotionByMovement(var0);
                  if (disableVerticalWhileMoving.getValue()) {
                     return;
                  }
               }

               if (!PlayerUtils.isJumpKeyDown()) {
                  if (!mc.thePlayer.onGround && GameSettings.isKeyDown(mc.gameSettings.keyBindSneak)) {
                     mc.thePlayer.movementInput.sneak = false;
                     mc.thePlayer.motionY = -0.1 - 0.03 * verticalSpeed.getValue();
                  } else if (buoyant.getValue()) {
                     mc.thePlayer.motionY = 0.0;
                  }
               } else {
                  mc.thePlayer.motionY = 0.02 + 0.04 * verticalSpeed.getValue();
               }
            }
         }
      }
   }
}
