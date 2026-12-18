package keystrokesmod.module.render;

import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.TextSetting;

public class AntiShuffle extends Module {
   public static TextSetting description;

   public AntiShuffle() {
      super("AntiShuffle", Category.render, 0);
      this.addSetting(description = new TextSetting("Removes obfuscation (§khey§r)."));
   }
}
