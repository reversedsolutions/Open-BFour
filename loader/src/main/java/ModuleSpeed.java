import org.lwjgl.input.Keyboard;

public class ModuleSpeed extends ModuleBase {
   public static StringSetting description;
   public static BooleanSetting strafeOnly;
   public static NumberSetting speed;

   public ModuleSpeed() {
      super("Speed", ModuleCategory.movement);
      this.addSetting(description = new StringSetting("Hypixel max: 1.13"));
      this.addSetting(speed = new NumberSetting("Speed", 1.2, 1.0, 1.5, 0.01));
      this.addSetting(strafeOnly = new BooleanSetting("Strafe only", false));
   }

   @Override
   public void onPlayerUpdate() {
      double var1 = NativeGameApi.getBaseSpeed();
      if (var1 != 0.0
         && mc.thePlayer.onGround
         && !mc.thePlayer.capabilities.isFlying
         && (!strafeOnly.isEnabled() || mc.thePlayer.moveStrafing != 0.0F)
         && (mc.thePlayer.hurtTime != mc.thePlayer.maxHurtTime || mc.thePlayer.maxHurtTime <= 0)
         && !Keyboard.isKeyDown(mc.gameSettings.keyBindJump.getKeyCode())) {
         double var3 = speed.getValue() - (speed.getValue() - 1.0) * 0.5;
         NativeGameApi.applyMoveSpeed(var1 * var3, true);
      }
   }
}
