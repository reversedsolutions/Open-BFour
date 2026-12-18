public class ModuleTimer extends ModuleBase {
   public static NumberSetting speed;
   public static BooleanSetting strafeOnly;

   @Override
   public void onPlayerUpdate() {
      if (mc.currentScreen instanceof ClickGuiScreen) {
         ClientUtils.resetTimerSpeed();
      } else {
         if (strafeOnly.isEnabled() && mc.thePlayer.moveStrafing == 0.0F) {
            ClientUtils.resetTimerSpeed();
            return;
         }

         ClientUtils.getTimer().timerSpeed = (float)speed.getValue();
      }
   }

   @Override
   public void onDisable() {
      ClientUtils.resetTimerSpeed();
   }

   public ModuleTimer() {
      super("Timer", ModuleCategory.movement);
      speed = new NumberSetting("Speed", 1.0, 0.5, 2.5, 0.01);
      strafeOnly = new BooleanSetting("Strafe only", false);
      this.addSetting(speed);
      this.addSetting(strafeOnly);
   }
}
