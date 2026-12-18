import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.RenderTickEvent;
import org.lwjgl.input.Mouse;

public class ModuleAutoBlock extends ModuleBase {
   public static DoubleSliderSetting distanceToPlayer;
   public static DoubleSliderSetting blockDurationMs;
   public boolean blocking;
   public static NumberSetting chance;
   public CooldownTimer blockTimer = new CooldownTimer(0L);

   static void pressUseItem() {
      int var0 = mc.gameSettings.keyBindUseItem.getKeyCode();
      KeyBinding.setKeyBindState(var0, true);
      KeyBinding.onTick(var0);
      ClientUtils.setMouseButtonState(1, true);
   }

   static void releaseUseItem() {
      int var0 = mc.gameSettings.keyBindUseItem.getKeyCode();
      KeyBinding.setKeyBindState(var0, false);
      ClientUtils.setMouseButtonState(1, false);
   }

   public ModuleAutoBlock() {
      super("AutoBlock", ModuleCategory.combat);
      this.addSetting(blockDurationMs = new DoubleSliderSetting("Block duration (MS)", 20.0, 100.0, 1.0, 500.0, 1.0));
      this.addSetting(distanceToPlayer = new DoubleSliderSetting("Distance to player (blocks)", 0.0, 3.0, 0.0, 6.0, 0.01));
      this.addSetting(chance = new NumberSetting("Chance %", 100.0, 0.0, 100.0, 1.0));
   }

   @SubscribeEvent
   public void onRenderTick(RenderTickEvent var1) {
      if (NativeGameApi.isInGame()) {
         if (!this.blocking) {
            if (Mouse.isButtonDown(0)
               && mc.objectMouseOver != null
               && mc.objectMouseOver.entityHit != null
               && mc.thePlayer.getDistanceToEntity(mc.objectMouseOver.entityHit) >= distanceToPlayer.getMinValue()
               && mc.objectMouseOver.entityHit != null
               && mc.thePlayer.getDistanceToEntity(mc.objectMouseOver.entityHit) <= distanceToPlayer.getMaxValue()
               && (chance.getValue() == 100.0 || Math.random() <= chance.getValue() / 100.0)) {
               this.blocking = true;
               this.blockTimer.setDuration((long)blockDurationMs.getMaxValue());
               this.blockTimer.start();
               pressUseItem();
            }
         } else {
            if ((this.blockTimer.isElapsed() || !Mouse.isButtonDown(0)) && blockDurationMs.getMinValue() <= this.blockTimer.getElapsed()) {
               this.blocking = false;
               releaseUseItem();
            }
         }
      }
   }
}
