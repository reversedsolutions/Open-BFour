package keystrokesmod.enums;

import keystrokesmod.Defaults;
import net.minecraft.item.ItemStack;

public enum ArmorPiece {
   LEGGINGS(1, 7),
   CHESTPLATE(2, 6),
   BOOTS(0, 8),
   HELMET(3, 5);

   public int armorScore;
   public int tieCount;
   public int armorSlotIndex;
   public static ArmorPiece[] values = new ArmorPiece[]{ArmorPiece.BOOTS, LEGGINGS, CHESTPLATE, ArmorPiece.HELMET};
   public int inventorySlot;

   public ItemStack getItemStack() {
      return Defaults.mc.thePlayer.inventory.armorItemInSlot(this.armorSlotIndex);
   }

    ArmorPiece(int var3, int var4) {
      this.armorSlotIndex = var3;
      this.inventorySlot = var4;
   }

   public static ArmorPiece fromName(String var0) {
      return Enum.valueOf(ArmorPiece.class, var0);
   }

   public static ArmorPiece[] getValues() {
      return (ArmorPiece[])values.clone();
   }
}
