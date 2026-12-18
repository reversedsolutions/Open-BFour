public class ModuleBoost extends ModuleBase {
   public static NumberSetting timeTicks;
   public static NumberSetting multiplier;
   public static StringSetting description;
   public boolean timerWasEnabled;
   public int startTicks = 0;

   @Override
   public void onPlayerUpdate() {
      if (this.startTicks == 0) {
         this.startTicks = mc.thePlayer.ticksExisted;
      }

      ClientUtils.getTimer().timerSpeed = (float)multiplier.getValue();
      if (this.startTicks == mc.thePlayer.ticksExisted - timeTicks.getValue()) {
         ClientUtils.resetTimerSpeed();
         this.disable();
      }
   }

   @Override
   public void onDisable() {
      this.startTicks = 0;
      if (ClientUtils.getTimer().timerSpeed != 1.0F) {
         ClientUtils.resetTimerSpeed();
      }

      if (this.timerWasEnabled) {
         ModuleBase var1 = RavenClient.moduleManager.getModuleByClass(ModuleTimer.class);
         if (var1 != null) {
            var1.enable();
         }
      }

      this.timerWasEnabled = false;
   }

   public ModuleBoost() {
      super("Boost", ModuleCategory.movement);
      this.timerWasEnabled = false;
      this.addSetting(description = new StringSetting("20 ticks are in 1 second"));
      this.addSetting(multiplier = new NumberSetting("Multiplier", 2.0, 1.0, 3.0, 0.05));
      this.addSetting(timeTicks = new NumberSetting("Time (ticks)", 15.0, 1.0, 80.0, 1.0));
   }

   @Override
   public void onEnable() {
      ModuleBase var1 = RavenClient.moduleManager.getModuleByClass(ModuleTimer.class);
      if (var1 != null && var1.isEnabled()) {
         this.timerWasEnabled = true;
         var1.disable();
      }
   }
}
