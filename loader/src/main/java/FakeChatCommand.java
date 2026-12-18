public class FakeChatCommand extends CommandBase {
   public FakeChatCommand() {
      super("fakechat", "Sends a message in chat", 1, 600, new String[]{"text"}, new String[]{"fkct"});
   }

   @Override
   public void execute(String[] var1) {
      if (var1.length != 0) {
         String var3 = MiscUtils.joinStrings(var1, " ");
         String var2 = var3.replaceFirst("fakechat", "").substring(1);
         if (!var2.isEmpty() && !var2.equals("\\n")) {
            ModuleFakeChat.fakeMessage = var2;
            Terminal.addOutput("Message set!");
         } else {
            Terminal.addOutput("&cInvalid message.");
         }
      } else {
         this.printUsage();
      }
   }
}
