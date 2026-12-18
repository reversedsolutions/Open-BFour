public class VersionCommand extends CommandBase {
   @Override
   public void execute(String[] var1) {
      VersionInfo var2 = new VersionInfo("1c2knjcn13", "Awckdnn1", 23);
      Object var3 = null;
      Terminal.addOutput("Your build: " + var2);
      Terminal.addOutput("Latest version: " + var3);
   }

   public VersionCommand() {
      super("version", "tells you what build of B+ you are using", 0, 0, new String[0], new String[]{"v", "ver", "which", "build", "b"});
   }
}
