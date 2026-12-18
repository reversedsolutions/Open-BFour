package keystrokesmod.module.render;

import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.module.setting.TextSetting;

public class NoHurtCam extends Module {
   public static TextSetting description;
   public static SliderSetting multiplier;

   public NoHurtCam() {
      super("NoHurtCam", Category.render, 0);
      this.addSetting(description = new TextSetting("Vanilla is 14x multiplier."));
      this.addSetting(multiplier = new SliderSetting("Multiplier", 14.0, -40.0, 40.0, 1.0));
   }
}
