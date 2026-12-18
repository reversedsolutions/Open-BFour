import net.minecraft.item.Item;
import net.minecraft.item.ItemAppleGold;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemSoup;
import net.minecraft.item.ItemStack;

public class ModuleHealing extends ModuleBase {
   public StringSetting modeDescription;
   public NumberSetting preferSlot;
   public NumberSetting mode;
   public BooleanSetting preferSlotEnabled;

   public boolean isGoldenApple(int var1) {
      ItemStack var2 = mc.thePlayer.inventory.getStackInSlot(var1);
      return var2 == null ? false : var2.getItem() instanceof ItemAppleGold;
   }

   public boolean isFood(int var1) {
      ItemStack var2 = mc.thePlayer.inventory.getStackInSlot(var1);
      return var2 == null ? false : var2.getItem() instanceof ItemFood;
   }

   @Override
   public void onEnable() {
      if (NativeGameApi.isInGame()) {
         if (this.preferSlotEnabled.isEnabled()) {
            int var1 = (int)this.preferSlot.getValue() - 1;
            if (HealingMode.getValues()[(int)this.mode.getValue() - 1] == HealingMode.SOUP && this.isSoup(var1)) {
               mc.thePlayer.inventory.currentItem = var1;
               this.disable();
               return;
            }

            if (HealingMode.getValues()[(int)this.mode.getValue() - 1] == HealingMode.GAPPLE && this.isGoldenApple(var1)) {
               mc.thePlayer.inventory.currentItem = var1;
               this.disable();
               return;
            }

            if (HealingMode.getValues()[(int)this.mode.getValue() - 1] == HealingMode.FOOD && this.isFood(var1)) {
               mc.thePlayer.inventory.currentItem = var1;
               this.disable();
               return;
            }

            if (HealingMode.getValues()[(int)this.mode.getValue() - 1] == HealingMode.ALL
               && (this.isGoldenApple(var1) || this.isFood(var1) || this.isSoup(var1))) {
               mc.thePlayer.inventory.currentItem = var1;
               this.disable();
               return;
            }
         }

         for (int var2 = 0; var2 <= 8; var2++) {
            if (HealingMode.getValues()[(int)this.mode.getValue() - 1] == HealingMode.SOUP && this.isSoup(var2)) {
               mc.thePlayer.inventory.currentItem = var2;
               this.disable();
               return;
            }

            if (HealingMode.getValues()[(int)this.mode.getValue() - 1] == HealingMode.GAPPLE && this.isGoldenApple(var2)) {
               mc.thePlayer.inventory.currentItem = var2;
               this.disable();
               return;
            }

            if (HealingMode.getValues()[(int)this.mode.getValue() - 1] == HealingMode.FOOD && this.isFood(var2)) {
               mc.thePlayer.inventory.currentItem = var2;
               this.disable();
               return;
            }

            if (HealingMode.getValues()[(int)this.mode.getValue() - 1] == HealingMode.ALL
               && (this.isGoldenApple(var2) || this.isFood(var2) || this.isSoup(var2))) {
               mc.thePlayer.inventory.currentItem = var2;
               this.disable();
               return;
            }
         }

         this.disable();
      }
   }

   @Override
   public void refreshSettings() {
      this.modeDescription.setValue("Mode: " + HealingMode.getValues()[(int)this.mode.getValue() - 1]);
   }

   public ModuleHealing() {
      super("Healing", ModuleCategory.hotkey);
      this.addSetting(this.preferSlotEnabled = new BooleanSetting("Prefer a slot", false));
      this.addSetting(this.preferSlot = new NumberSetting("Prefer wich slot", 8.0, 1.0, 9.0, 1.0));
      this.addSetting(this.mode = new NumberSetting("Value:", 1.0, 1.0, 4.0, 1.0));
      this.addSetting(this.modeDescription = new StringSetting("Mode: SOUP"));
   }

   public static boolean isLadderItem(int var0) {
      ItemStack var1 = mc.thePlayer.inventory.getStackInSlot(var0);
      return var1 != null && var1.getDisplayName().equalsIgnoreCase("ladder");
   }

   public boolean isSoup(int var1) {
      ItemStack var2 = mc.thePlayer.inventory.getStackInSlot(var1);
      return var2 == null ? false : var2.getItem() instanceof ItemSoup;
   }

   public boolean isAnyItem(int var1) {
      ItemStack var2 = mc.thePlayer.inventory.getStackInSlot(var1);
      return var2 == null ? false : var2.getItem() instanceof Item;
   }
}
