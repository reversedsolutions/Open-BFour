public class ModuleStopMotion extends ModuleBase {
   public static BooleanSetting stopY;
   public static BooleanSetting stopZ;
   public static BooleanSetting stopX;

   @Override
   public void onEnable() {
      if (NativeGameApi.isInGame()) {
         if (stopX.isEnabled()) {
            mc.thePlayer.motionX = 0.0;
         }

         if (stopY.isEnabled()) {
            mc.thePlayer.motionY = 0.0;
         }

         if (stopZ.isEnabled()) {
            mc.thePlayer.motionZ = 0.0;
         }

         this.disable();
      } else {
         this.disable();
      }
   }

   public ModuleStopMotion() {
      super("Stop Motion", ModuleCategory.movement);
      this.addSetting(stopX = new BooleanSetting("Stop X", true));
      this.addSetting(stopY = new BooleanSetting("Stop Y", true));
      this.addSetting(stopZ = new BooleanSetting("Stop Z", true));
   }
}
