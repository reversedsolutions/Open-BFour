package keystrokesmod.module.movement;

import keystrokesmod.gui.ClickGui;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.unnamed.ClientUtils;

public class Timer extends Module {
   public static ButtonSetting strafeOnly;
   public static SliderSetting speed;

   @Override
   public void onUpdate() {
      if (mc.currentScreen instanceof ClickGui) {
         ClientUtils.resetTimer();
      } else {
         if (strafeOnly.getValue() && mc.thePlayer.moveStrafing == 0.0F) {
            ClientUtils.resetTimer();
            return;
         }

         ClientUtils.setTimerSpeed((float)speed.getValue());
      }
   }

   @Override
   public String getInfo() {
      return speed.getValueString();
   }

   @Override
   public void onDisable() {
      ClientUtils.resetTimer();
   }

   public Timer() {
      super("Timer", Category.movement, 0);
      this.addSetting(speed = new SliderSetting("Speed", 1.0, 0.5, 2.5, 0.01));
      this.addSetting(strafeOnly = new ButtonSetting("Strafe only", false));
   }
}
