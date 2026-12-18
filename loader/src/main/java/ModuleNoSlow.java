public class ModuleNoSlow extends ModuleBase {
   public static NumberSetting slowPercent;
   public static StringSetting hypixelMaxDescription;
   public static StringSetting description;

   public static void applySlow() {
      float var0 = (100.0F - (float)slowPercent.getValue()) / 100.0F;
      mc.thePlayer.movementInput.moveStrafe *= var0;
      mc.thePlayer.movementInput.moveForward *= var0;
   }

   public ModuleNoSlow() {
      super("NoSlow", ModuleCategory.movement);
      this.addSetting(description = new StringSetting("Default is 80% motion reduction."));
      this.addSetting(hypixelMaxDescription = new StringSetting("Hypixel max: 22%"));
      this.addSetting(slowPercent = new NumberSetting("Slow %", 80.0, 0.0, 80.0, 1.0));
   }
}
