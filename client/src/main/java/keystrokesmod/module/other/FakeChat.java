package keystrokesmod.module.other;

import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.TextSetting;
import keystrokesmod.unnamed.ClientUtils;

public class FakeChat extends Module {
   public static TextSetting description;
   public static String message = "&eThis is a fake chat message.";

   public FakeChat() {
      super("Fake Chat", Category.other, 0);
      this.addSetting(description = new TextSetting(ClientUtils.translateColors("Command: '&efakechat [text]&r'")));
   }

   @Override
   public void onEnable() {
      if (!message.contains("\\n")) {
         ClientUtils.sendRawMessage(message);
      } else {
         String[] var1 = message.split("\\\\n");

         for (String var5 : var1) {
            ClientUtils.sendRawMessage(var5);
         }
      }

      this.disable();
   }
}
