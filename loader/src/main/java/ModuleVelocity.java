import net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.input.Keyboard;

public class ModuleVelocity extends ModuleBase {
   public static NumberSetting chance;
   public static NumberSetting vertical;
   public static NumberSetting horizontal;
   public static BooleanSetting disableWhileHoldingS;
   public static BooleanSetting onlyWhileTargeting;

   public ModuleVelocity() {
      super("Velocity", ModuleCategory.combat);
      this.addSetting(horizontal = new NumberSetting("Horizontal", 90.0, 0.0, 100.0, 1.0));
      this.addSetting(vertical = new NumberSetting("Vertical", 100.0, 0.0, 100.0, 1.0));
      this.addSetting(chance = new NumberSetting("Chance", 100.0, 0.0, 100.0, 1.0));
      this.addSetting(onlyWhileTargeting = new BooleanSetting("Only while targeting", false));
      this.addSetting(disableWhileHoldingS = new BooleanSetting("Disable while holding S", false));
   }

   @SubscribeEvent
   public void onLivingUpdate(LivingUpdateEvent var1) {
      if (NativeGameApi.isInGame() && mc.thePlayer.maxHurtTime > 0 && mc.thePlayer.hurtTime == mc.thePlayer.maxHurtTime) {
         if (onlyWhileTargeting.isEnabled() && (mc.objectMouseOver == null || mc.objectMouseOver.entityHit == null)) {
            return;
         }

         if (disableWhileHoldingS.isEnabled() && Keyboard.isKeyDown(mc.gameSettings.keyBindBack.getKeyCode())) {
            return;
         }

         if (chance.getValue() != 100.0) {
            double var2 = Math.random();
            if (var2 >= chance.getValue() / 100.0) {
               return;
            }
         }

         if (horizontal.getValue() != 100.0) {
            mc.thePlayer.motionX = mc.thePlayer.motionX * (horizontal.getValue() / 100.0);
            mc.thePlayer.motionZ = mc.thePlayer.motionZ * (horizontal.getValue() / 100.0);
         }

         if (vertical.getValue() != 100.0) {
            mc.thePlayer.motionY = mc.thePlayer.motionY * (vertical.getValue() / 100.0);
         }
      }
   }
}
