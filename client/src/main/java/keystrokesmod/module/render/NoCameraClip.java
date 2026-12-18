package keystrokesmod.module.render;

import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.TextSetting;

public class NoCameraClip extends Module {
   public static TextSetting description;

   public NoCameraClip() {
      super("NoCameraClip", Category.render, 0);
      this.addSetting(description = new TextSetting("Allows camera through blocks."));
   }
}
