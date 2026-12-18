import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;

public class ModuleBlocks extends ModuleBase {
   public BooleanSetting preferSlotEnabled;
   public NumberSetting preferSlot;

   @Override
   public void onEnable() {
      if (NativeGameApi.isInGame()) {
         if (this.preferSlotEnabled.isEnabled()) {
            int var1 = (int)this.preferSlot.getValue() - 1;
            ItemStack var2 = mc.thePlayer.inventory.getStackInSlot(var1);
            if (var2 != null && var2.getItem() instanceof ItemBlock) {
               mc.thePlayer.inventory.currentItem = var1;
               this.disable();
               return;
            }
         }

         for (int var3 = 0; var3 <= 8; var3++) {
            ItemStack var4 = mc.thePlayer.inventory.getStackInSlot(var3);
            if (var4 != null
               && var4.getItem() instanceof ItemBlock
               && (((ItemBlock)var4.getItem()).getBlock().isFullBlock() || ((ItemBlock)var4.getItem()).getBlock().isFullCube())) {
               if (mc.thePlayer.inventory.currentItem == var3) {
                  return;
               }

               mc.thePlayer.inventory.currentItem = var3;
               this.disable();
               return;
            }
         }

         this.disable();
      }
   }

   public ModuleBlocks() {
      super("Blocks", ModuleCategory.hotkey);
      this.addSetting(this.preferSlotEnabled = new BooleanSetting("Prefer a slot", false));
      this.addSetting(this.preferSlot = new NumberSetting("Prefer wich slot", 9.0, 1.0, 9.0, 1.0));
   }
}
