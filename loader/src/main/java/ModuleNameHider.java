public class ModuleNameHider extends ModuleBase {
   public static String replacementName = "ravenb+";
   public static StringSetting description;

   public ModuleNameHider() {
      super("Name Hider", ModuleCategory.other);
      this.addSetting(description = new StringSetting(MiscUtils.capitalize("command") + ": cname [name]"));
   }

   public static String hidePlayerName(String var0) {
      if (mc.thePlayer != null) {
         var0 = !ModuleDuelsStats.selfPlayerName.isEmpty()
            ? var0.replace(ModuleDuelsStats.selfPlayerName, replacementName)
            : var0.replace(mc.thePlayer.getName(), replacementName);
      }

      return var0;
   }
}
