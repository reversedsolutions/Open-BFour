public class ModuleAntiShuffle extends ModuleBase {
   public static StringSetting description;

   public static String stripObfuscation(String var0) {
      return var0.replace("Â§k", "");
   }

   public ModuleAntiShuffle() {
      super("AntiShuffle", ModuleCategory.render);
      this.addSetting(description = new StringSetting(MiscUtils.capitalize("remove") + " &k"));
   }
}
