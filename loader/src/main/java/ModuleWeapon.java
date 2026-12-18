import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.item.ItemStack;

public class ModuleWeapon extends ModuleBase {
   @Override
   public void onEnable() {
      if (NativeGameApi.isInGame()) {
         int var1 = -1;
         double var2 = -1.0;

         for (int var4 = 0; var4 <= 8; var4++) {
            ItemStack var5 = mc.thePlayer.inventory.getStackInSlot(var4);
            if (var5 != null) {
               for (AttributeModifier var7 : var5.getAttributeModifiers().values()) {
                  if (var7.getAmount() > var2) {
                     var2 = var7.getAmount();
                     var1 = var4;
                  }
               }
            }
         }

         if (var1 > -1 && var2 > -1.0 && mc.thePlayer.inventory.currentItem != var1) {
            NativeGameApi.setCurrentSlot(var1);
         }

         this.disable();
      }
   }

   public ModuleWeapon() {
      super("Weapon", ModuleCategory.hotkey);
   }
}
