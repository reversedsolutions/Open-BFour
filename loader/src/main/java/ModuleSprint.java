import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.PlayerTickEvent;

public class ModuleSprint extends ModuleBase {
   public static BooleanSetting omniSprint;

   @SubscribeEvent
   public void onPlayerTick(PlayerTickEvent var1) {
      if (NativeGameApi.isInGame() && mc.inGameHasFocus) {
         EntityPlayerSP var2 = mc.thePlayer;
         if (!omniSprint.isEnabled()) {
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindSprint.getKeyCode(), true);
         } else if (NativeGameApi.isMovingForward() && var2.getFoodStats().getFoodLevel() > 6) {
            var2.setSprinting(true);
         }
      }
   }

   public ModuleSprint() {
      super("Sprint", ModuleCategory.movement);
      omniSprint = new BooleanSetting("OmniSprint", false);
      this.addSetting(omniSprint);
   }
}
