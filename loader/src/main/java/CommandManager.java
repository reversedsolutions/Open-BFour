import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Minecraft;

public class CommandManager {
   public List<CommandBase> commandCache;
   public List<CommandBase> commands = new ArrayList<>();

   public CommandManager() {
      this.commandCache = new ArrayList<>();
      this.registerCommand(new UpdateCommand());
      this.registerCommand(new HelpCommand());
      this.registerCommand(new NativeCommand());
      new JnicNative();
      this.registerCommand(new ClearCommand());
      this.registerCommand(new DebugCommand());
      new DumperDetector();
      this.registerCommand(new DuelsCommand());
      this.registerCommand(new FakeChatCommand());
      this.registerCommand(new NickCommand());
      this.registerCommand(new ShoutoutCommand());
      this.registerCommand(new UwuCommand());
      this.registerCommand(new FriendsCommand());
      new ConfigCommandHandler();
      this.registerCommand(new VersionCommand());
      this.registerCommand(new ClientNameCommand());
   }

   static int compareCommandWidth(CommandBase var0, CommandBase var1) {
      return Minecraft.getMinecraft().fontRendererObj.getStringWidth(var1.getName()) - Minecraft.getMinecraft().fontRendererObj.getStringWidth(var0.getName());
   }

   public void sendUnknownCommandMessage(String var1) {
      Terminal.addOutput("Command '" + var1 + "' not found! Report this on the discord if this is an error!");
   }

   public void sortCommands() {
      if (!ModuleHud.alphabeticalSort.isEnabled()) {
         this.commandCache.sort(CommandManager::compareCommandWidth);
      } else {
         this.commandCache.sort(Comparator.comparing(CommandBase::getName));
      }
   }

   public List<CommandBase> getCommands() {
      return this.commands;
   }

   public void registerCommand(CommandBase var1) {
      this.commands.add(var1);
   }

   public CommandBase findCommand(String var1) {
      for (CommandBase var3 : this.commands) {
         if (var3.getName().equalsIgnoreCase(var1)) {
            return var3;
         }

         for (String var7 : var3.getAliases()) {
            if (var7.equalsIgnoreCase(var1)) {
               return var3;
            }
         }
      }

      return null;
   }

   public void dispatchCommand(String var1, String[] var2) {
      CommandBase var3 = RavenClient.commandManager.findCommand(var1);
      if (var3 == null) {
         this.sendUnknownCommandMessage(var1);
      } else {
         var3.execute(var2);
      }
   }
}
