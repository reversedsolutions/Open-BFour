package keystrokesmod.unnamed;

import keystrokesmod.Defaults;
import net.minecraft.block.Block;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;

public class ItemUtils implements Defaults {
   public static boolean isItem(ItemStack var0, Item var1) {
      return var0 != null && var0.getItem() == var1;
   }

   public static boolean isSameItem(ItemStack var0, ItemStack var1) {
      Item var2 = var0 == null ? null : var0.getItem();
      Item var3 = var1 == null ? null : var1.getItem();
      return var2 == var3;
   }

   public static boolean isPlaceableItem(Item var0) {
      return var0 instanceof ItemBlock
         || var0 == Items.fire_charge
         || var0 == Items.spawn_egg
         || var0 == Items.bed
         || var0 == Items.repeater
         || var0 == Items.comparator;
   }

   public static String getItemName(Item var0) {
      return var0 == null ? "null" : var0.getRegistryName().replaceFirst("minecraft:", "");
   }

   public static float getBreakSpeed(ItemStack var0, Block var1) {
      float var2 = var0.getStrVsBlock(var1);
      if (var2 > 1.0F) {
         int var3 = EnchantmentHelper.getEnchantmentLevel(Enchantment.efficiency.effectId, var0);
         if (var3 > 0) {
            var2 += var3 * var3 + 1;
         }
      }

      return var2;
   }

   public static boolean isSword(ItemStack var0) {
      return var0 != null && var0.getItem() instanceof ItemSword;
   }

   public static int findBestToolSlot(Block var0) {
      float var1 = 1.0F;
      int var2 = -1;

      for (int var3 = 0; var3 < InventoryPlayer.getHotbarSize(); var3++) {
         ItemStack var4 = mc.thePlayer.inventory.getStackInSlot(var3);
         if (var4 != null) {
            float var5 = getBreakSpeed(var4, var0);
            if (var5 > var1) {
               var1 = var5;
               var2 = var3;
            }
         }
      }

      return var2;
   }

   public static boolean isBlockItem(ItemStack var0) {
      return var0 != null && var0.getItem() instanceof ItemBlock;
   }

   public static String getItemNameFromStack(ItemStack var0) {
      return getItemName(var0 == null ? null : var0.getItem());
   }
}
