import io.netty.util.internal.ThreadLocalRandom;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.RenderTickEvent;
import org.lwjgl.input.Keyboard;

public class ModuleAutoHeadHitter extends ModuleBase {
   public static NumberSetting jumpPressesPerSecond;
   public static StringSetting description;
   public static BooleanSetting onlyWhenHoldingJump;
   public double lastJumpTime;
   public static BooleanSetting cancelIfSneaking;

   @SubscribeEvent
   public void onRenderTick(RenderTickEvent var1) {
      if (NativeGameApi.isInGame() && mc.currentScreen == null) {
         if (!cancelIfSneaking.isEnabled() || !mc.thePlayer.isSneaking()) {
            if (!onlyWhenHoldingJump.isEnabled() || Keyboard.isKeyDown(mc.gameSettings.keyBindJump.getKeyCode())) {
               if (NativeGameApi.isBlockAbove()
                  && mc.thePlayer.onGround
                  && this.lastJumpTime
                        + 1000.0
                           / ThreadLocalRandom.current().nextDouble(jumpPressesPerSecond.getValue() - 0.543543, jumpPressesPerSecond.getValue() + 1.32748923)
                     < System.currentTimeMillis()) {
                  mc.thePlayer.jump();
                  this.lastJumpTime = System.currentTimeMillis();
               }
            }
         }
      }
   }

   @Override
   public void onEnable() {
      this.lastJumpTime = System.currentTimeMillis();
      super.onEnable();
   }

   public ModuleAutoHeadHitter() {
      super("AutoHeadHitter", ModuleCategory.movement);
      this.addSetting(description = new StringSetting("Spams spacebar when under blocks"));
      this.addSetting(cancelIfSneaking = new BooleanSetting("Cancel if snkeaing", true));
      this.addSetting(onlyWhenHoldingJump = new BooleanSetting("Only when holding jump", true));
      this.addSetting(jumpPressesPerSecond = new NumberSetting("Jump Presses per second", 12.0, 1.0, 20.0, 1.0));
   }
}
