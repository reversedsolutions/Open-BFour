package keystrokesmod.module.player;

import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.unnamed.ClientUtils;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.Phase;
import net.minecraftforge.fml.common.gameevent.TickEvent.PlayerTickEvent;

public class Safewalk extends Module {
   public static ButtonSetting pitchCheck;
   public static ButtonSetting blocksOnly;
   public static SliderSetting delayUntilNextShift;
   public boolean sneakActive = false;
   public long lastShiftTime = 0L;
   public static ButtonSetting disableOnForward;
   public static ButtonSetting shift;

   void updateShiftState(boolean var1) {
      if (!this.sneakActive) {
         if (!var1) {
            return;
         }
      } else if (var1) {
         return;
      }

      if (!var1) {
         if (GameSettings.isKeyDown(mc.gameSettings.keyBindSneak)) {
            return;
         }

         this.lastShiftTime = System.currentTimeMillis();
      } else {
         long var2 = (long)delayUntilNextShift.getValue();
         if (var2 > 0L) {
            if (ClientUtils.absDiff(this.lastShiftTime, System.currentTimeMillis()) < var2) {
               return;
            }

            this.lastShiftTime = System.currentTimeMillis();
         }
      }

      KeyBinding.setKeyBindState(mc.gameSettings.keyBindSneak.getKeyCode(), this.sneakActive = var1);
   }

   @Override
   public void onDisable() {
      if (shift.getValue() && ClientUtils.isPlayerOverAir()) {
         this.updateShiftState(false);
      }

      this.sneakActive = false;
      this.lastShiftTime = 0L;
   }

   @SubscribeEvent
   public void onPlayerTick(PlayerTickEvent var1) {
      if (var1.phase == Phase.END) {
         if (shift.getValue() && ClientUtils.isInGame()) {
            if (mc.thePlayer.onGround && ClientUtils.isPlayerOverAir()) {
               if (blocksOnly.getValue()) {
                  ItemStack var2 = mc.thePlayer.getHeldItem();
                  if (var2 == null || !(var2.getItem() instanceof ItemBlock)) {
                     this.updateShiftState(false);
                     return;
                  }
               }

               if (disableOnForward.getValue() && GameSettings.isKeyDown(mc.gameSettings.keyBindForward)) {
                  this.updateShiftState(false);
                  return;
               }

               if (pitchCheck.getValue() && mc.thePlayer.rotationPitch < 70.0F) {
                  this.updateShiftState(false);
                  return;
               }

               this.updateShiftState(true);
            } else if (this.sneakActive) {
               this.updateShiftState(false);
            }

            if (this.sneakActive && mc.thePlayer.capabilities.isFlying) {
               this.updateShiftState(false);
            }
         }
      }
   }

   public Safewalk() {
      super("Safewalk", Category.player, 0);
      this.addSetting(delayUntilNextShift = new SliderSetting("Delay until next shift", 0.0, 0.0, 800.0, 10.0));
      this.addSetting(blocksOnly = new ButtonSetting("Blocks only", true));
      this.addSetting(disableOnForward = new ButtonSetting("Disable on forward", false));
      this.addSetting(pitchCheck = new ButtonSetting("Pitch check", false));
      this.addSetting(shift = new ButtonSetting("Shift", false));
   }

   @SubscribeEvent
   public void onGuiOpen(GuiOpenEvent var1) {
      if (shift.getValue() && var1.gui == null) {
         this.sneakActive = mc.thePlayer.isSneaking();
      }
   }
}
