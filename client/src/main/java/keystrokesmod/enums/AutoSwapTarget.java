package keystrokesmod.enums;

import keystrokesmod.Defaults;
import net.minecraft.item.ItemStack;

public enum AutoSwapTarget {
   Scaffold;

   public static AutoSwapTarget[] enumValues = new AutoSwapTarget[]{AutoSwapTarget.Scaffold};
   public int slotIndex;

   public ItemStack getItemStack() {
      return Defaults.mc.thePlayer.inventory.getStackInSlot(this.slotIndex);
   }
}
