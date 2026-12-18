import java.lang.reflect.Field;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.Phase;
import net.minecraftforge.fml.common.gameevent.TickEvent.PlayerTickEvent;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

public class ModuleFastPlace extends ModuleBase {
   public static BooleanSetting blocksOnly;
   public static NumberSetting delayMs;
   public static Field rightClickDelayField = ReflectionHelper.findField(Minecraft.class, new String[]{"field_71467_ac", "rightClickDelayTimer"});

   static {
      if (rightClickDelayField != null) {
         rightClickDelayField.setAccessible(true);
      }
   }

   public ModuleFastPlace() {
      super("FastPlace", ModuleCategory.player);
      this.addSetting(delayMs = new NumberSetting("Delay", 0.0, 0.0, 4.0, 1.0));
      this.addSetting(blocksOnly = new BooleanSetting("Blocks only", true));
   }

   @SubscribeEvent
   public void onPlayerTick(PlayerTickEvent var1) {
      if (var1.phase == Phase.END && NativeGameApi.isInGame() && mc.inGameHasFocus && rightClickDelayField != null) {
         if (blocksOnly.isEnabled()) {
            ItemStack var2 = mc.thePlayer.getHeldItem();
            if (var2 == null || !(var2.getItem() instanceof ItemBlock)) {
               return;
            }
         }

         try {
            int var5 = (int)delayMs.getValue();
            if (var5 != 0) {
               if (var5 == 4) {
                  return;
               }

               int var3 = rightClickDelayField.getInt(mc);
               if (var3 == 4) {
                  rightClickDelayField.set(mc, var5);
               }
            } else {
               rightClickDelayField.set(mc, 0);
            }
         } catch (IllegalAccessException | IndexOutOfBoundsException var4) {
         }
      }
   }

   @Override
   public boolean canEnable() {
      return rightClickDelayField != null;
   }
}
