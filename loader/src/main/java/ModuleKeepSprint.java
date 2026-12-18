import net.minecraft.entity.Entity;

public class ModuleKeepSprint extends ModuleBase {
   public static StringSetting description;
   public static NumberSetting slowPercent;
   public static BooleanSetting onlyReduceReachHits;

   public ModuleKeepSprint() {
      super("KeepSprint", ModuleCategory.movement);
      this.addSetting(description = new StringSetting("Default is 40% motion reduction."));
      this.addSetting(slowPercent = new NumberSetting("Slow %", 40.0, 0.0, 100.0, 1.0));
      this.addSetting(onlyReduceReachHits = new BooleanSetting("Only reduce reach hits", false));
   }

   public static void applyKeepSprint(Entity var0) {
      ModuleBase var3 = RavenClient.moduleManager.getModuleByClass(ModuleReach.class);
      if (onlyReduceReachHits.isEnabled() && var3 != null && var3.isEnabled() && !mc.thePlayer.capabilities.isCreativeMode) {
         double var6 = mc.objectMouseOver.hitVec.distanceTo(mc.getRenderViewEntity().getPositionEyes(1.0F));
         double var4;
         if (!(var6 > 3.0)) {
            var4 = 0.6;
         } else {
            var4 = (100.0 - (float)slowPercent.getValue()) / 100.0;
         }

         mc.thePlayer.motionX *= var4;
         mc.thePlayer.motionZ *= var4;
      } else {
         double var1 = (100.0 - (float)slowPercent.getValue()) / 100.0;
         mc.thePlayer.motionX *= var1;
         mc.thePlayer.motionZ *= var1;
      }
   }
}
