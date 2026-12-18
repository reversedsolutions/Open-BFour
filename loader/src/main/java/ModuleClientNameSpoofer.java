public class ModuleClientNameSpoofer extends ModuleBase {
   public static StringSetting description;
   public static String spoofedName = "";

   public ModuleClientNameSpoofer() {
      super("ClientNameSpoofer", ModuleCategory.client);
      this.addSetting(description = new StringSetting(MiscUtils.capitalize("command") + ": f3name [name]"));
   }
}
