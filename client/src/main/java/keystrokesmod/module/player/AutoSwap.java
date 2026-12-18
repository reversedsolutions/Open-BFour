package keystrokesmod.module.player;

import keystrokesmod.enums.AutoSwapTarget;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.TextSetting;
import keystrokesmod.unnamed.BlockUtils;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.KeystrokesMod;
import keystrokesmod.unnamed.ModuleManager;
import keystrokesmod.unnamed.PacketUtils;
import keystrokesmod.unnamed.PlayerUtils;
import net.minecraft.block.Block;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;

public class AutoSwap extends Module {
   public static ButtonSetting swapToGreaterStack;
   public static boolean swappedBlocks;
   public static ButtonSetting onlySameType;
   public static TextSetting description;
   public static ButtonSetting spoofItem;

   public static void swapToBestBlockSlot(AutoSwapTarget var0) {
      swappedBlocks = false;
      if (!PacketUtils.blockPlacementSent && !PlayerUtils.isInventoryOpen()) {
         ItemStack var1 = mc.thePlayer.getHeldItem();
         boolean var2 = isPlaceableBlockStack(var1);
         if (swapToGreaterStack.getValue() || !var2 || var1.stackSize <= 0) {
            removeEmptyBlockStacks();
            int var3 = -1;
            int var4 = -1;

            for (int var5 = InventoryPlayer.getHotbarSize() - 1; var5 >= 0; var5--) {
               if (var5 != mc.thePlayer.inventory.currentItem) {
                  ItemStack var6 = mc.thePlayer.inventory.getStackInSlot(var5);
                  if (BlockUtils.isBlockItem(var6)
                     && var3 < var6.stackSize
                     && (!var2 || var1.stackSize < var6.stackSize && (!onlySameType.getValue() || var1.getItem() == var6.getItem()))
                     && BlockUtils.isPlaceableBlock(((ItemBlock)var6.getItem()).getBlock())) {
                     var3 = var6.stackSize;
                     var4 = var5;
                  }
               }
            }

            if (var4 != -1 && mc.thePlayer.inventory.currentItem != var4) {
               PlayerUtils.setCurrentSlot(var4, false);
               swappedBlocks = true;
               if (KeystrokesMod.debugMode) {
                  Block var7 = ((ItemBlock)mc.thePlayer.inventory.getStackInSlot(var4).getItem()).getBlock();
                  ClientUtils.sendDebugMessage(
                     ModuleManager.autoSwap, "&7swapped to slot &b" + var4 + " &7(&d" + var7.getLocalizedName() + "&7) with size &b" + var3
                  );
               }
            }
         }
      }
   }

   public static void restorePreviousSlot(AutoSwapTarget var0, boolean var1) {
      swappedBlocks = false;
      if (var0.slotIndex != -1) {
         int var2 = var0.slotIndex;
         var0.slotIndex = -1;
         if (var1 && !PlayerUtils.isInventoryOpen()) {
            mc.thePlayer.inventory.currentItem = var2;
         }
      }
   }

   public AutoSwap() {
      super("AutoSwap", Category.player);
      this.addSetting(description = new TextSetting("Automatically swaps blocks."));
      this.addSetting(onlySameType = new ButtonSetting("Only same type", false));
      this.addSetting(spoofItem = new ButtonSetting("Spoof item", false));
      this.addSetting(swapToGreaterStack = new ButtonSetting("Swap to greater stack", false));
   }

   public static void removeEmptyBlockStacks() {
      for (int var0 = 0; var0 < InventoryPlayer.getHotbarSize(); var0++) {
         ItemStack var1 = mc.thePlayer.inventory.getStackInSlot(var0);
         if (var1 != null && var1.getItem() instanceof ItemBlock && var1.stackSize == 0) {
            mc.thePlayer.inventory.setInventorySlotContents(var0, null);
            if (KeystrokesMod.debugMode) {
               ClientUtils.sendDebugMessage(ModuleManager.autoSwap, "&7set contents of slot &b" + var0 + " &7to null");
            }
         }
      }
   }

   public static void saveCurrentSlot(AutoSwapTarget var0) {
      var0.slotIndex = mc.thePlayer.inventory.currentItem;
   }

   public static boolean isPlaceableBlockStack(ItemStack var0) {
      return BlockUtils.isBlockItem(var0) && BlockUtils.isPlaceableBlock(((ItemBlock)var0.getItem()).getBlock());
   }

   public static int countAvailableBlocks() {
      int var0 = 0;

      for (int var1 = 0; var1 < InventoryPlayer.getHotbarSize(); var1++) {
         ItemStack var2 = mc.thePlayer.inventory.getStackInSlot(var1);
         if (isPlaceableBlockStack(var2)) {
            var0 += var2.stackSize;
         }
      }

      return var0;
   }
}
