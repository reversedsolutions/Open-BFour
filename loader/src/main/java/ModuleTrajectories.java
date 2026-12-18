import net.minecraft.item.ItemEgg;
import net.minecraft.item.ItemFishingRod;
import net.minecraft.item.ItemSnowball;
import net.minecraft.item.ItemStack;

public class ModuleTrajectories extends ModuleBase {
   public NumberSetting preferSlot;
   public BooleanSetting preferSlotEnabled;

   public ModuleTrajectories() {
      super("Trajectories", ModuleCategory.hotkey);
      this.addSetting(this.preferSlotEnabled = new BooleanSetting("Prefer a slot", false));
      this.addSetting(this.preferSlot = new NumberSetting("Prefer wich slot", 5.0, 1.0, 9.0, 1.0));
   }

   @Override
   public void onEnable() {
      if (NativeGameApi.isInGame()) {
         if (this.preferSlotEnabled.isEnabled()) {
            int var1 = (int)this.preferSlot.getValue() - 1;
            if (isProjectileItem(var1)) {
               mc.thePlayer.inventory.currentItem = var1;
               this.disable();
               return;
            }
         }

         for (int var2 = 0; var2 <= 8; var2++) {
            if (isProjectileItem(var2)) {
               if (mc.thePlayer.inventory.currentItem == var2) {
                  return;
               }

               mc.thePlayer.inventory.currentItem = var2;
               this.disable();
               return;
            }
         }

         this.disable();
      }
   }

   public static boolean isProjectileItem(int var0) {
      ItemStack var1 = mc.thePlayer.inventory.getStackInSlot(var0);
      return var1 != null && (var1.getItem() instanceof ItemSnowball || var1.getItem() instanceof ItemEgg || var1.getItem() instanceof ItemFishingRod);
   }
}
