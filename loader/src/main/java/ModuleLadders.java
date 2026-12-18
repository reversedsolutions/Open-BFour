import net.minecraft.item.ItemStack;

public class ModuleLadders extends ModuleBase {
   public BooleanSetting preferSlotEnabled;
   public NumberSetting preferSlot;

   @Override
   public void onEnable() {
      if (NativeGameApi.isInGame()) {
         if (this.preferSlotEnabled.isEnabled()) {
            int var1 = (int)this.preferSlot.getValue() - 1;
            if (isLadder(var1)) {
               mc.thePlayer.inventory.currentItem = var1;
               this.disable();
               return;
            }
         }

         for (int var2 = 0; var2 <= 8; var2++) {
            if (isLadder(var2)) {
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

   public static boolean isLadder(int var0) {
      ItemStack var1 = mc.thePlayer.inventory.getStackInSlot(var0);
      return var1 == null ? false : var1 != null && var1.getDisplayName().equalsIgnoreCase("ladder");
   }

   public ModuleLadders() {
      super("Ladders", ModuleCategory.hotkey);
      this.addSetting(this.preferSlotEnabled = new BooleanSetting("Prefer a slot", false));
      this.addSetting(this.preferSlot = new NumberSetting("Prefer wich slot", 8.0, 1.0, 9.0, 1.0));
   }
}
