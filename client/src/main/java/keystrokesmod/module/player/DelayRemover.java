package keystrokesmod.module.player;

import keystrokesmod.enums.ReflectField;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.ReflectionManager;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.Phase;
import net.minecraftforge.fml.common.gameevent.TickEvent.PlayerTickEvent;

public class DelayRemover extends Module {
   public static ButtonSetting n17Hitreg;
   public static ButtonSetting removeJumpTicks;

   @SubscribeEvent
   public void onPlayerTick(PlayerTickEvent var1) {
      if (var1.phase == Phase.END && mc.inGameHasFocus && ClientUtils.isInGame()) {
         if (n17Hitreg.getValue()) {
            try {
               ReflectField.leftClickCounter.get().set(mc, 0);
            } catch (Exception var4) {
            }
         }

         if (removeJumpTicks.getValue()) {
            try {
               ReflectField.jumpTicks.get().set(mc.thePlayer, 0);
            } catch (Exception var3) {
            }
         }
      }
   }

   public DelayRemover() {
      super("Delay Remover", Category.player, 0);
      this.addSetting(n17Hitreg = new ButtonSetting("1.7 hitreg", true));
      this.addSetting(removeJumpTicks = new ButtonSetting("Remove jump ticks", false));
   }

   @Override
   public void onEnable() {
      if (ReflectionManager.checkError(this)) {
         ;
      }
   }
}
