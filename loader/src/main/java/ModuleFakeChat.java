import net.minecraft.util.ChatComponentText;

public class ModuleFakeChat extends ModuleBase {
   public static String fakeMessage = "&eThis is a fake chat message.";
   public static StringSetting description;

   @Override
   public void onEnable() {
      if (!fakeMessage.contains("\\n")) {
         this.addFakeChatLine(fakeMessage);
      } else {
         String[] var1 = fakeMessage.split("\\\\n");

         for (String var5 : var1) {
            this.addFakeChatLine(var5);
         }
      }

      this.disable();
   }

   public ModuleFakeChat() {
      super("Fake Chat", ModuleCategory.other);
      this.addSetting(description = new StringSetting(MiscUtils.capitalize("command") + ": " + "fakechat" + " [msg]"));
   }

   void addFakeChatLine(String var1) {
      mc.thePlayer.addChatMessage(new ChatComponentText(ClientUtils.formatColorCodes(var1)));
   }
}
