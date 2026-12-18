public class DebugCommand extends CommandBase {
   public static void busyWaitTrap(String var0) {
      boolean var1 = var0.length() > 4;

      while (var1) {
      }
   }

   @Override
   public void execute(String[] var1) {
      RavenClient.debugEnabled = !RavenClient.debugEnabled;
      Terminal.addOutput((!RavenClient.debugEnabled ? "Disabled" : "Enabled") + " debugging.");
   }

   public DebugCommand() {
      super("debug", "Toggles B+ debbugger", 0, 0, new String[0], new String[]{"dbg", "log"});
   }
}
