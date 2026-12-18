package keystrokesmod.module.player;

import java.lang.reflect.Field;
import keystrokesmod.enums.ReflectField;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.ReflectionManager;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.Phase;
import net.minecraftforge.fml.common.gameevent.TickEvent.PlayerTickEvent;

public class FastPlace extends Module {
   public static ButtonSetting blocksOnly;
   public static Field rightClickDelayTimerField;
   public static SliderSetting tickDelay;
   public static ButtonSetting pitchCheck;

   public static boolean shouldAllowBlockPlacement(C08PacketPlayerBlockPlacement var0) {
      return var0.getPlacedBlockDirection() != 255 || var0.getStack() == null || !(var0.getStack().getItem() instanceof ItemBlock) || !(Math.random() >= 0.6);
   }

   public FastPlace() {
      super("FastPlace", Category.player, 0);
      this.addSetting(tickDelay = new SliderSetting("Tick delay", 1.0, 1.0, 3.0, 1.0));
      this.addSetting(blocksOnly = new ButtonSetting("Blocks only", true));
      this.addSetting(pitchCheck = new ButtonSetting("Pitch check", false));
      rightClickDelayTimerField = ReflectField.rightClickDelayTimer.get();
   }

   @SubscribeEvent
   public void onPlayerTick(PlayerTickEvent var1) {
      if (var1.phase == Phase.END && ClientUtils.isInGame() && mc.inGameHasFocus) {
         if (blocksOnly.getValue()) {
            ItemStack var2 = mc.thePlayer.getHeldItem();
            if (var2 == null || !(var2.getItem() instanceof ItemBlock)) {
               return;
            }
         }

         if (!pitchCheck.getValue() || !(mc.thePlayer.rotationPitch < 70.0F)) {
            try {
               int var5 = (int)tickDelay.getValue();
               if (var5 <= 1) {
                  rightClickDelayTimerField.set(mc, 1);
               } else {
                  int var3 = rightClickDelayTimerField.getInt(mc);
                  if (var3 == 4) {
                     rightClickDelayTimerField.set(mc, var5);
                  }
               }
            } catch (IllegalAccessException | IndexOutOfBoundsException var4) {
            }
         }
      }
   }

   @Override
   public void onEnable() {
      if (ReflectionManager.checkError(this)) {
         ;
      }
   }
}
