import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.item.ItemBlock;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.RenderTickEvent;

public class ModuleBurstClicker extends ModuleBase {
   public static StringSetting description;
   public Method rightClickMethod;
   public static BooleanSetting placeWhenBlock;
   public static NumberSetting delayMs;
   public static BooleanSetting delayRandomizer;
   public boolean attackKeyPressed;
   public boolean attackKeyReleasePending = false;
   public static NumberSetting clicks;

   public ModuleBurstClicker() {
      super("BurstClicker", ModuleCategory.combat);
      this.attackKeyPressed = false;
      this.rightClickMethod = null;
      this.addSetting(description = new StringSetting("Artificial dragclicking."));
      this.addSetting(clicks = new NumberSetting("Clicks", 0.0, 0.0, 50.0, 1.0));
      this.addSetting(delayMs = new NumberSetting("Delay (ms)", 5.0, 1.0, 40.0, 1.0));
      this.addSetting(delayRandomizer = new BooleanSetting("Delay randomizer", true));
      this.addSetting(placeWhenBlock = new BooleanSetting("Place when block", false));

      try {
         try {
            this.rightClickMethod = mc.getClass().getDeclaredMethod("func_147121_ag");
         } catch (NoSuchMethodException var4) {
            try {
               this.rightClickMethod = mc.getClass().getDeclaredMethod("rightClickMouse");
            } catch (NoSuchMethodException var3) {
            }
         }
      } catch (NoClassDefFoundError var5) {
         var5.printStackTrace();
      }

      if (this.rightClickMethod != null) {
         this.rightClickMethod.setAccessible(true);
      }
   }

   @SubscribeEvent
   public void onRenderTick(RenderTickEvent var1) {
      if (NativeGameApi.isInGame()) {
         if (!this.attackKeyReleasePending) {
            if (this.attackKeyPressed) {
               this.toggleAttackKey(false);
               this.attackKeyPressed = false;
            }
         } else {
            this.toggleAttackKey(true);
            this.attackKeyReleasePending = false;
         }
      }
   }

   void burstClickLoop() {
      try {
         int var1 = (int)clicks.getValue();
         int var2 = (int)delayMs.getValue();

         for (int var3 = 0; var3 < var1 * 2 && this.isEnabled() && NativeGameApi.isInGame() && mc.currentScreen == null && mc.inGameHasFocus; var3++) {
            if (var3 % 2 != 0) {
               this.attackKeyPressed = true;
            } else {
               this.attackKeyReleasePending = true;
               if (var2 != 0) {
                  int var4 = var2;
                  if (delayRandomizer.isEnabled()) {
                     var4 = var2 + MiscUtils.getRandom().nextInt(25) * (!MiscUtils.getRandom().nextBoolean() ? 1 : -1);
                     if (var4 <= 0) {
                        var4 = var2 / 3 - var4;
                     }
                  }

                  Thread.sleep(var4);
               }
            }
         }

         this.disable();
      } catch (InterruptedException var5) {
      }
   }

   @Override
   public void onDisable() {
      this.attackKeyReleasePending = false;
      this.attackKeyPressed = false;
   }

   @Override
   public void onEnable() {
      if (clicks.getValue() != 0.0 && mc.currentScreen == null && mc.inGameHasFocus) {
         RavenClient.getExecutor().execute(this::burstClickLoop);
      } else {
         this.disable();
      }
   }

   void toggleAttackKey(boolean var1) {
      boolean var2 = placeWhenBlock.isEnabled() && mc.thePlayer.getHeldItem() != null && mc.thePlayer.getHeldItem().getItem() instanceof ItemBlock;
      if (!var2) {
         int var3 = mc.gameSettings.keyBindAttack.getKeyCode();
         KeyBinding.setKeyBindState(var3, var1);
         if (var1) {
            KeyBinding.onTick(var3);
         }
      } else {
         try {
            this.rightClickMethod.invoke(mc);
         } catch (IllegalAccessException | InvocationTargetException var4) {
         }
      }

      ClientUtils.setMouseButtonState(!var2 ? 0 : 1, var1);
   }
}
