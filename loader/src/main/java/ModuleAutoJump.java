import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.PlayerTickEvent;

public class ModuleAutoJump extends ModuleBase {
   public static BooleanSetting cancelWhenShifting;
   public boolean jumpKeyPressed = false;

   void setJumpKey(boolean var1) {
      KeyBinding.setKeyBindState(mc.gameSettings.keyBindJump.getKeyCode(), var1);
   }

   @SubscribeEvent
   public void onPlayerTick(PlayerTickEvent var1) {
      if (NativeGameApi.isInGame()) {
         if (mc.thePlayer.onGround && (!cancelWhenShifting.isEnabled() || !mc.thePlayer.isSneaking())) {
            if (!mc.theWorld
               .getCollidingBoundingBoxes(
                  mc.thePlayer, mc.thePlayer.getEntityBoundingBox().offset(mc.thePlayer.motionX / 3.0, -1.0, mc.thePlayer.motionZ / 3.0)
               )
               .isEmpty()) {
               if (this.jumpKeyPressed) {
                  this.setJumpKey(this.jumpKeyPressed = false);
               }
            } else {
               this.setJumpKey(this.jumpKeyPressed = true);
            }
         } else if (this.jumpKeyPressed) {
            this.setJumpKey(this.jumpKeyPressed = false);
         }
      }
   }

   @Override
   public void onDisable() {
      this.setJumpKey(this.jumpKeyPressed = false);
   }

   public ModuleAutoJump() {
      super("AutoJump", ModuleCategory.player);
      this.addSetting(cancelWhenShifting = new BooleanSetting("Cancel when shifting", true));
   }
}
