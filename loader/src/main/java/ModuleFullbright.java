import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.PlayerTickEvent;

public class ModuleFullbright extends ModuleBase {
   public float previousGamma;
   public float fullbrightGamma;

   public ModuleFullbright() {
      super("Fullbright", ModuleCategory.render);
      this.addSetting(new StringSetting("No more darkness!"));
      this.fullbrightGamma = 10000.0F;
   }

   @SubscribeEvent
   public void onPlayerTick(PlayerTickEvent var1) {
      if (NativeGameApi.isInGame()) {
         if (mc.gameSettings.gammaSetting != this.fullbrightGamma) {
            mc.gameSettings.gammaSetting = this.fullbrightGamma;
         }
      } else {
         this.onDisable();
      }
   }

   @Override
   public void onDisable() {
      super.onEnable();
      mc.gameSettings.gammaSetting = this.previousGamma;
   }

   @Override
   public void onEnable() {
      this.previousGamma = mc.gameSettings.gammaSetting;
      super.onEnable();
   }
}
