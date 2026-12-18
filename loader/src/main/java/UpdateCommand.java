public class UpdateCommand extends CommandBase {
   public UpdateCommand() {
      super("update", "Assists you in updating the client", 0, 0, new String[0], new String[]{"upgrade"});
   }

   @Override
   public void execute(String[] var1) {
      Terminal.addOutput("No need to upgrade, You are on the latest build");
   }
}
