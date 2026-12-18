import net.minecraft.client.settings.KeyBinding;

public class ModuleBhop extends ModuleBase {
   public double speedFactor = 0.0025;
   public static NumberSetting speed;

   @Override
   public void onPlayerUpdate() {
      ModuleBase var1 = RavenClient.moduleManager.getModuleByClass(ModuleFly.class);
      if (var1 != null && !var1.isEnabled() && NativeGameApi.isMovingForward() && !mc.thePlayer.isInWater()) {
         KeyBinding.setKeyBindState(mc.gameSettings.keyBindJump.getKeyCode(), false);
         mc.thePlayer.noClip = true;
         if (mc.thePlayer.onGround) {
            mc.thePlayer.jump();
         }

         mc.thePlayer.setSprinting(true);
         double var2 = 0.0025 * speed.getValue();
         double var4 = (float)(Math.sqrt(mc.thePlayer.motionX * mc.thePlayer.motionX + mc.thePlayer.motionZ * mc.thePlayer.motionZ) + var2);
         NativeGameApi.applyBhopSpeed(var4);
      }
   }

   public ModuleBhop() {
      super("Bhop", ModuleCategory.movement);
      this.addSetting(speed = new NumberSetting("Speed", 2.0, 1.0, 15.0, 0.2));
   }
}
