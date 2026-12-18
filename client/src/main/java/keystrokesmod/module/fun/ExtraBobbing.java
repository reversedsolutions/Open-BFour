package keystrokesmod.module.fun;

import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.SliderSetting;

public class ExtraBobbing extends Module {
   public static SliderSetting level;
   public boolean savedViewBobbing;

   @Override
   public void onDisable() {
      mc.gameSettings.viewBobbing = this.savedViewBobbing;
   }

   public ExtraBobbing() {
      super("Extra bobbing", Category.fun, 0);
      this.addSetting(level = new SliderSetting("Level", 1.0, 0.0, 4.0, 0.05));
   }

   @Override
   public void onEnable() {
      this.savedViewBobbing = mc.gameSettings.viewBobbing;
      if (!this.savedViewBobbing) {
         mc.gameSettings.viewBobbing = true;
      }
   }

   @Override
   public void onUpdate() {
      if (!mc.gameSettings.viewBobbing) {
         mc.gameSettings.viewBobbing = true;
      }

      if (mc.thePlayer.movementInput.moveForward != 0.0F || mc.thePlayer.movementInput.moveStrafe != 0.0F) {
         mc.thePlayer.cameraYaw = (float)(mc.thePlayer.cameraYaw + level.getValue() / 2.0);
      }
   }
}
