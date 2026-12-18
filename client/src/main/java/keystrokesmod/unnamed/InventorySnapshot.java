package keystrokesmod.unnamed;

import keystrokesmod.module.player.InvManager;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;

public class InventorySnapshot {
   public int[][] armorInfo;
   public int itemCount;
   public int size;
   public double[] bestSword = new double[]{-1.0, -1.0};
   public int emptySlotCount;
   public IInventory inventory;

   public void invalidateIfWorseThan(InventorySnapshot var1) {
      if (var1.bestSword[1] > this.bestSword[1]) {
         this.bestSword[1] = -1.0;
      }

      for (int var2 = 0; var2 < this.armorInfo[0].length; var2++) {
         if (var1.armorInfo[1][var2] > this.armorInfo[1][var2]) {
            this.armorInfo[1][var2] = -1;
         }
      }
   }

   public InventorySnapshot(IInventory var1, boolean var2) {
      this.armorInfo = new int[][]{{-1, -1, -1, -1}, {-1, -1, -1, -1}};
      this.inventory = var1;
      this.size = !var2 ? var1.getSizeInventory() : var1.getSizeInventory() - 4;
      int var3 = (int)(InvManager.swordSlot.getValue() - 1.0) + (!var2 ? (this.size != 54 ? 54 : 81) : 0);

      for (int var4 = 0; var4 < this.size; var4++) {
         ItemStack var5 = var1.getStackInSlot(var4);
         if (var5 != null) {
            this.itemCount++;
         } else if (var4 >= 9) {
            this.emptySlotCount++;
         }

         if (var4 != var3) {
            if (var5 != null && InvManager.isSwordStack(var5)) {
               double var6 = ClientUtils.getAttackDamage(var5);
               if (var6 > this.bestSword[1]) {
                  this.bestSword[1] = var6;
                  this.bestSword[0] = var4;
               }
               continue;
            }
         } else {
            InvManagerSwordState.swordScoreTieCount = 0;
            if (var5 != null && InvManager.isSwordStack(var5)) {
               InvManagerSwordState.currentSwordSlot = var4;
               InvManagerSwordState.currentSwordScore = ClientUtils.getAttackDamage(var5);
               continue;
            }

            InvManagerSwordState.resetSwordState();
         }

         if (var5 != null && InvManager.isArmorStack(var5)) {
            ItemArmor var9 = (ItemArmor)var5.getItem();
            int var7 = 3 - var9.armorType;
            int var8 = InvManager.getArmorScore(var5);
            if (var8 > this.armorInfo[1][var7]) {
               this.armorInfo[1][var7] = var8;
               this.armorInfo[0][var7] = var4;
            }
         }
      }
   }
}
