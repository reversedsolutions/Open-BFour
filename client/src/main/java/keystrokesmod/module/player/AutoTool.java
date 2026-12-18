package keystrokesmod.module.player;

import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.ItemUtils;
import keystrokesmod.unnamed.KeystrokesMod;
import keystrokesmod.unnamed.ModuleManager;
import keystrokesmod.unnamed.PlayerUtils;
import net.minecraft.block.Block;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import org.lwjgl.input.Mouse;

public class AutoTool extends Module {
   public static ButtonSetting onlyWhileCrouching;
   public static ButtonSetting spoofItem;
   public static ButtonSetting requireMouseDown;
   public boolean hoveringTarget;
   public long hoverTicks;
   public static SliderSetting hoverDelay;
   public static int previousSlot = -1;
   public static ButtonSetting swapToPreviousSlot;
   public static ButtonSetting disableWhileRightClick;

   public static boolean swapToSlot(int var0) {
      if (var0 != -1) {
         mc.thePlayer.inventory.currentItem = var0;
         return true;
      } else {
         return false;
      }
   }

   static void restorePreviousSlot() {
      if (previousSlot != -1) {
         if (KeystrokesMod.debugMode) {
            ClientUtils.sendDebugMessage(ModuleManager.autoTool, "&7swapping back to slot &b" + previousSlot);
         }

         swapToSlot(previousSlot);
         previousSlot = -1;
      }
   }

   @Override
   public void onDisable() {
      restorePreviousSlot();
      this.hoverTicks = 0L;
      this.hoveringTarget = false;
   }

   public AutoTool() {
      super("AutoTool", Category.player, 0);
      this.addSetting(hoverDelay = new SliderSetting("Hover delay", 0.0, 0.0, 20.0, 1.0));
      this.addSetting(disableWhileRightClick = new ButtonSetting("Disable while right click", true));
      this.addSetting(onlyWhileCrouching = new ButtonSetting("Only while crouching", false));
      this.addSetting(requireMouseDown = new ButtonSetting("Require mouse down", true));
      this.addSetting(spoofItem = new ButtonSetting("Spoof item", false));
      this.addSetting(swapToPreviousSlot = new ButtonSetting("Swap to previous slot", true));
   }

   @Override
   public void onUpdate() {
      if (mc.inGameHasFocus
         && mc.currentScreen == null
         && (!disableWhileRightClick.getValue() || !Mouse.isButtonDown(1))
         && (!onlyWhileCrouching.getValue() || mc.thePlayer.isSneaking())) {
         MovingObjectPosition var1 = mc.objectMouseOver;
         if (var1 == null || var1.typeOfHit != MovingObjectType.BLOCK) {
            this.hoverTicks = 0L;
            restorePreviousSlot();
            this.hoveringTarget = false;
         } else if (hoverDelay.getValue() == 0.0 || !(++this.hoverTicks < hoverDelay.getValue())) {
            if (requireMouseDown.getValue() && !Mouse.isButtonDown(0)) {
               restorePreviousSlot();
               this.hoveringTarget = false;
            } else {
               if (!this.hoveringTarget && swapToPreviousSlot.getValue()) {
                  previousSlot = PlayerUtils.getCurrentSlot();
               }

               this.hoveringTarget = true;
               Block var2 = mc.theWorld.getBlockState(var1.getBlockPos()).getBlock();
               swapToSlot(ItemUtils.findBestToolSlot(var2));
            }
         }
      } else {
         restorePreviousSlot();
         this.hoveringTarget = false;
      }
   }
}
