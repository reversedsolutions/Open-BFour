import net.minecraft.entity.Entity;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.RenderTickEvent;
import org.lwjgl.input.Mouse;

public class ModuleAutoWeapon extends ModuleBase {
   public static BooleanSetting onlyWhenHoldingLmb;
   public boolean switched;
   public int previousSlot;
   public static BooleanSetting revertToOldSlot;

   @SubscribeEvent
   public void onRenderTick(RenderTickEvent var1) {
      if (NativeGameApi.isInGame() && mc.currentScreen == null) {
         if (mc.objectMouseOver == null || mc.objectMouseOver.entityHit == null || onlyWhenHoldingLmb.isEnabled() && !Mouse.isButtonDown(0)) {
            if (this.switched) {
               this.switched = false;
               if (revertToOldSlot.isEnabled()) {
                  mc.thePlayer.inventory.currentItem = this.previousSlot;
               }
            }
         } else {
            Entity var2 = mc.objectMouseOver.entityHit;
            if (onlyWhenHoldingLmb.isEnabled() && !Mouse.isButtonDown(0)) {
               return;
            }

            if (!this.switched) {
               this.previousSlot = mc.thePlayer.inventory.currentItem;
               this.switched = true;
               int var3 = NativeGameApi.getBestWeaponSlot();
               if (var3 > 0 && NativeGameApi.getWeaponScore(var3) > NativeGameApi.getWeaponScore(mc.thePlayer.inventory.currentItem)) {
                  mc.thePlayer.inventory.currentItem = var3;
               }
            }
         }
      }
   }

   public ModuleAutoWeapon() {
      super("AutoWeapon", ModuleCategory.combat);
      this.addSetting(onlyWhenHoldingLmb = new BooleanSetting("Only when holding lmb", true));
      this.addSetting(revertToOldSlot = new BooleanSetting("Revert to old slot", true));
   }
}
