package keystrokesmod.unnamed;

import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;

public class KeystrokesCommand extends CommandBase {
   public String getCommandName() {
      return "keystrokesmod";
   }

   public String getCommandUsage(ICommandSender var1) {
      return "/keystrokesmod";
   }

   public void processCommand(ICommandSender var1, String[] var2) {
      KeystrokesMod.openKeystrokesGui();
   }

   public int getRequiredPermissionLevel() {
      return 0;
   }
}
