public class ModuleVClip extends ModuleBase {
   public static NumberSetting distance;

   public ModuleVClip() {
      super("VClip", ModuleCategory.movement);
      this.addSetting(distance = new NumberSetting("Distace", 2.0, -10.0, 10.0, 0.5));
   }

   @Override
   public void onEnable() {
      if (distance.getValue() != 0.0) {
         mc.thePlayer.setPosition(mc.thePlayer.posX, mc.thePlayer.posY + distance.getValue(), mc.thePlayer.posZ);
      }

      this.disable();
   }
}
