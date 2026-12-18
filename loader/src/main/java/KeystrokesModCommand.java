import net.minecraft.command.ICommandSender;

public class KeystrokesModCommand extends net.minecraft.command.CommandBase {
   public void processCommand(ICommandSender var1, String[] var2) {
      ClientBootstrap.openConfigGui();
   }

   public String getCommandUsage(ICommandSender var1) {
      return "/keystrokesmod";
   }

   public int getRequiredPermissionLevel() {
      return 0;
   }

   public String getCommandName() {
      return "keystrokesmod";
   }

   public boolean canCommandSenderUseCommand(ICommandSender var1) {
      return true;
   }
}
