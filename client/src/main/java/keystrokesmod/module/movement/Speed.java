package keystrokesmod.module.movement;

import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.PlayerUtils;

public class Speed extends Module {
   public static SliderSetting speed;
   public static ButtonSetting strafeOnly;

   @Override
   public void onUpdate() {
      double var1 = ClientUtils.getHorizontalSpeed();
      if (var1 != 0.0) {
         if (mc.thePlayer.onGround && !mc.thePlayer.capabilities.isFlying) {
            if (!strafeOnly.getValue() || mc.thePlayer.moveStrafing != 0.0F) {
               if (mc.thePlayer.hurtTime != mc.thePlayer.maxHurtTime || mc.thePlayer.maxHurtTime <= 0) {
                  if (!PlayerUtils.isJumpKeyDown()) {
                     if (ClientUtils.isPlayerMoving()) {
                        double var3 = speed.getValue() - (speed.getValue() - 1.0) * 0.5;
                        ClientUtils.setMotionByMovement(var1 * var3);
                     }
                  }
               }
            }
         }
      }
   }

   public Speed() {
      super("Speed", Category.movement, 0);
      this.addSetting(speed = new SliderSetting("Speed", 1.2, 1.0, 1.5, 0.01));
      this.addSetting(strafeOnly = new ButtonSetting("Strafe only", false));
   }
}
