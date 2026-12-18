import java.lang.reflect.Field;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.PlayerTickEvent;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

public class ModuleDelayRemover extends ModuleBase {
   public Field leftClickCounterField;
   public static StringSetting description;

   @Override
   public boolean canEnable() {
      return this.leftClickCounterField != null;
   }

   public ModuleDelayRemover() {
      super("Delay Remover", ModuleCategory.combat);
      this.setDefaultEnabled(true);
      this.addSetting(description = new StringSetting("Gives you 1.7 hitreg."));
      this.leftClickCounterField = ReflectionHelper.findField(Minecraft.class, new String[]{"field_71429_W", "leftClickCounter"});
      if (this.leftClickCounterField != null) {
         this.leftClickCounterField.setAccessible(true);
      }
   }

   @SubscribeEvent
   public void onPlayerTick(PlayerTickEvent var1) {
      if (NativeGameApi.isInGame() && this.leftClickCounterField != null) {
         if (!mc.inGameHasFocus || mc.thePlayer.capabilities.isCreativeMode) {
            return;
         }

         try {
            this.leftClickCounterField.set(mc, 0);
         } catch (IllegalAccessException | IndexOutOfBoundsException var3) {
            var3.printStackTrace();
            this.disable();
         }
      }
   }
}
