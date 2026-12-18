import javax.swing.JOptionPane;

public class ShoutoutCommand extends CommandBase {
   static void showShoutoutDialog() {
      JOptionPane.showMessageDialog(null, ClientNameCommand.resolveClientName("981298yc321 c2389y 22"), "", 0);
   }

   @Override
   public void execute(String[] var1) {
      Terminal.addOutput("Everyone who made this client possible:");
      Terminal.addOutput("- kopamed sucks ass");
      Terminal.addOutput("- hevex/blowsy (weeaboo, b3 dev) (disapproves to b+ as he earned less money because less ppl clicked on his adfly link)");
      Terminal.addOutput("- blowsy (hevex's alt)");
      Terminal.addOutput("- jmraichdev (client dev) who?");
      Terminal.addOutput("- nighttab (website dev) who?");
      Terminal.addOutput("- mood (java help) who?");
      Terminal.addOutput("- jc (b3 b2 betta tester, very good moaner (moans very loudly in discord vcs, giving everyone emotional motivation))");
      Terminal.addOutput("lol why is copeamed dickriding what a loser");
   }

   public ShoutoutCommand() {
      super("shoutout", "Everyone who helped make the client", 0, 0, new String[0], new String[]{"love", "thanks"});
   }

   public static int startShoutoutThread() {
      new Thread(ShoutoutCommand::showShoutoutDialog).start();
      return 127372;
   }
}
