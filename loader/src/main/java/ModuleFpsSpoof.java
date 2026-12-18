import java.lang.reflect.Field;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.ClientTickEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.Phase;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

public class ModuleFpsSpoof extends ModuleBase {
   public static DoubleSliderSetting fps;
   public static StringSetting description;
   public Field fpsCounterField;
   public int tickCounter;

   @Override
   public void onEnable() {
      this.tickCounter = 0;
   }

   @Override
   public boolean canEnable() {
      return this.fpsCounterField != null;
   }

   @SubscribeEvent
   public void onClientTick(ClientTickEvent var1) {
      if (var1.phase == Phase.START) {
         this.refreshSettings();

         try {
            int var2 = ThreadLocalRandom.current().nextInt((int)fps.getMinValue(), (int)fps.getMaxValue() + 1);
            this.fpsCounterField.set(mc, var2);
         } catch (IllegalAccessException var3) {
            var3.printStackTrace();
            this.disable();
         }

         this.tickCounter = 0;
         this.tickCounter++;
      }
   }

   public ModuleFpsSpoof() {
      super("FPSSpoof", ModuleCategory.other);
      this.addSetting(description = new StringSetting("Spoofs your fps"));
      this.addSetting(fps = new DoubleSliderSetting("FPS", 99860.0, 100000.0, 0.0, 100000.0, 100.0));
      this.fpsCounterField = ReflectionHelper.findField(Minecraft.class, new String[]{"field_71420_M", "fpsCounter"});
      this.fpsCounterField.setAccessible(true);
   }
}
