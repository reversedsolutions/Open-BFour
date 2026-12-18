public class ModuleFallSpeed extends ModuleBase {
   public static NumberSetting motion;
   public static StringSetting description;
   public static BooleanSetting disableXzMotion;

   public ModuleFallSpeed() {
      super("FallSpeed", ModuleCategory.player);
      this.addSetting(description = new StringSetting("Vanilla max: 3.92"));
      this.addSetting(motion = new NumberSetting("Motion", 5.0, 0.0, 8.0, 0.1));
      this.addSetting(disableXzMotion = new BooleanSetting("Disable XZ motion", true));
   }

   @Override
   public void onPlayerUpdate() {
      if (mc.thePlayer.fallDistance >= 2.5) {
         ModuleBase var1 = RavenClient.moduleManager.getModuleByClass(ModuleFly.class);
         ModuleBase var2 = RavenClient.moduleManager.getModuleByClass(ModuleNoFall.class);
         if (var1 != null && var1.isEnabled() || var2 != null && var2.isEnabled()) {
            return;
         }

         if (mc.thePlayer.capabilities.isCreativeMode || mc.thePlayer.capabilities.isFlying) {
            return;
         }

         if (mc.thePlayer.isOnLadder() || mc.thePlayer.isInWater() || mc.thePlayer.isInLava()) {
            return;
         }

         mc.thePlayer.motionY = -motion.getValue();
         if (disableXzMotion.isEnabled()) {
            mc.thePlayer.motionX = mc.thePlayer.motionZ = 0.0;
         }
      }
   }
}
