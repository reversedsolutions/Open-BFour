public class FriendsCommand extends CommandBase {
   @Override
   public void execute(String[] var1) {
      if (var1.length != 0) {
         if (!var1[0].equalsIgnoreCase("list")) {
            if (var1.length != 2) {
               this.printUsage();
            } else if (!var1[0].equalsIgnoreCase("add")) {
               if (var1[0].equalsIgnoreCase("remove")) {
                  boolean var2 = Boolean.parseBoolean(ModuleAimAssist.removeFriendByName(var1[1]));
                  if (!var2) {
                     Terminal.addOutput("An error occurred!");
                  } else {
                     Terminal.addOutput("Successfully removed " + var1[1] + " from your friends list!");
                  }
               }
            } else {
               boolean var3 = ModuleAimAssist.addFriendByName(var1[1]);
               if (!var3) {
                  Terminal.addOutput("An error occurred!");
               } else {
                  Terminal.addOutput("Successfully added " + var1[1] + " to your friends list!");
               }
            }
         } else {
            this.listFriends();
         }
      } else {
         this.listFriends();
      }
   }

   public void listFriends() {
      Terminal.addOutput("Your friends are:");
   }

   public FriendsCommand() {
      super(
         "friends",
         "Allows you to manage and view your friends list",
         1,
         2,
         new String[]{"add / remove / list", "Player's name"},
         new String[]{"f", "amigos", "lonely4ever"}
      );
   }
}
