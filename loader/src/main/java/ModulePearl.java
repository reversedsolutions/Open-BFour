import java.util.ArrayList;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.item.ItemStack;

public class ModulePearl extends ModuleBase {
   public BooleanSetting preferSlotEnabled;
   public static ArrayList<KeyBinding> keyBindings = new ArrayList<>();
   public NumberSetting preferSlot;

   public ModulePearl() {
      super("Pearl", ModuleCategory.hotkey);
      this.addSetting(this.preferSlotEnabled = new BooleanSetting("Prefer a slot", false));
      this.addSetting(this.preferSlot = new NumberSetting("Prefer wich slot", 6.0, 1.0, 9.0, 1.0));
   }

   public static boolean isEnderPearl(int var0) {
      ItemStack var1 = mc.thePlayer.inventory.getStackInSlot(var0);
      return var1 != null && var1.getDisplayName().equalsIgnoreCase("ender pearl");
   }

   @Override
   public void onEnable() {
      if (NativeGameApi.isInGame()) {
         if (this.preferSlotEnabled.isEnabled()) {
            int var1 = (int)this.preferSlot.getValue() - 1;
            if (isEnderPearl(var1)) {
               mc.thePlayer.inventory.currentItem = var1;
               this.disable();
               return;
            }
         }

         for (int var2 = 0; var2 <= 8; var2++) {
            if (isEnderPearl(var2)) {
               mc.thePlayer.inventory.currentItem = var2;
               this.disable();
               return;
            }
         }

         this.disable();
      }
   }
}
