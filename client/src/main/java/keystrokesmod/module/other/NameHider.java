package keystrokesmod.module.other;

import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.TextSetting;
import keystrokesmod.unnamed.ClientUtils;

public class NameHider extends Module {
   public static TextSetting description;
   public static String hiddenName = "raven";

   public NameHider() {
      super("Name Hider", Category.other, 0);
      this.addSetting(description = new TextSetting(ClientUtils.translateColors("Command: '&ecname [name]&r'")));
   }
}
