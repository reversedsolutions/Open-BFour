package keystrokesmod.module.movement;

import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;

public class StopMotion extends Module {
   public static ButtonSetting stopY;
   public static ButtonSetting stopZ;
   public static ButtonSetting stopX;

   @Override
   public void onEnable() {
      if (stopX.getValue()) {
         mc.thePlayer.motionX = 0.0;
      }

      if (stopY.getValue()) {
         mc.thePlayer.motionY = 0.0;
      }

      if (stopZ.getValue()) {
         mc.thePlayer.motionZ = 0.0;
      }

      this.disable();
   }

   public StopMotion() {
      super("Stop Motion", Category.movement, 0);
      this.addSetting(stopX = new ButtonSetting("Stop X", true));
      this.addSetting(stopY = new ButtonSetting("Stop Y", true));
      this.addSetting(stopZ = new ButtonSetting("Stop Z", true));
   }
}
