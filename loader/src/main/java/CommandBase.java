public abstract class CommandBase {
   public int minArgs;
   public String description;
   public String[] argDescriptions;
   public String name;
   public String[] aliases;
   public int maxArgs;

   public CommandBase(String var1, String var2, int var3, int var4, String[] var5, String[] var6) {
      this.name = var1;
      this.description = var2;
      this.minArgs = var3;
      this.maxArgs = var4;
      this.argDescriptions = var5;
      this.aliases = var6;
   }

   public String[] getAliases() {
      return this.aliases;
   }

   public void printUsage() {
      Terminal.addOutput("Incorrect arguments! Run help " + this.getName() + " for usage info");
   }

   public CommandBase(String var1, String var2, int var3, int var4, String[] var5) {
      this(var1, var2, var3, var4, var5, new String[0]);
   }

   public void setArgDescriptions(String[] var1) {
      this.argDescriptions = var1;
   }

   public int getMinArgs() {
      return this.minArgs;
   }

   public String getDescription() {
      return this.description;
   }

   public int getMaxArgs() {
      return this.maxArgs;
   }

   public void execute(String[] var1) {
   }

   public String[] getArgDescriptions() {
      return this.argDescriptions;
   }

   public String getName() {
      return this.name;
   }
}
