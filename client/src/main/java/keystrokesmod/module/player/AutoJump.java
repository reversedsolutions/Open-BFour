package keystrokesmod.module.player;

import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.unnamed.ClientUtils;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.Phase;
import net.minecraftforge.fml.common.gameevent.TickEvent.PlayerTickEvent;

public class AutoJump extends Module {
   public boolean jumpKeySet = false;
   public static ButtonSetting cancelWhenShifting;

   void setJumpKey(boolean var1) {
      KeyBinding.setKeyBindState(mc.gameSettings.keyBindJump.getKeyCode(), var1);
   }

   @Override
   public void onDisable() {
      this.setJumpKey(this.jumpKeySet = false);
   }

   public AutoJump() {
      super("AutoJump", Category.player, 0);
      this.addSetting(cancelWhenShifting = new ButtonSetting("Cancel when shifting", true));
   }

   @SubscribeEvent
   public void onPlayerTick(PlayerTickEvent var1) {
      if (var1.phase == Phase.END && ClientUtils.isInGame()) {
         if (mc.thePlayer.onGround && (!cancelWhenShifting.getValue() || !mc.thePlayer.isSneaking())) {
            if (!mc.theWorld
               .getCollidingBoundingBoxes(
                  mc.thePlayer, mc.thePlayer.getEntityBoundingBox().offset(mc.thePlayer.motionX / 3.0, -1.0, mc.thePlayer.motionZ / 3.0)
               )
               .isEmpty()) {
               if (this.jumpKeySet) {
                  this.setJumpKey(this.jumpKeySet = false);
               }
            } else {
               this.setJumpKey(this.jumpKeySet = true);
            }
         } else if (this.jumpKeySet) {
            this.setJumpKey(this.jumpKeySet = false);
         }
      }
   }
}
