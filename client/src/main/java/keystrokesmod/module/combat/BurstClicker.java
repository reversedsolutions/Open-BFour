package keystrokesmod.module.combat;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.module.setting.TextSetting;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.KeystrokesMod;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.item.ItemBlock;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.RenderTickEvent;

public class BurstClicker extends Module {
   public static SliderSetting delay;
   public static TextSetting description;
   public Method rightClickMethod;
   public static ButtonSetting placeWithBlocks;
   public boolean pendingRelease;
   public static SliderSetting clicks;
   public static ButtonSetting delayRandomizer;
   public boolean pendingPress = false;

   void performClick(boolean var1) {
      boolean var2 = placeWithBlocks.getValue() && mc.thePlayer.getHeldItem() != null && mc.thePlayer.getHeldItem().getItem() instanceof ItemBlock;
      if (!var2) {
         int var3 = mc.gameSettings.keyBindAttack.getKeyCode();
         KeyBinding.setKeyBindState(var3, var1);
         if (var1) {
            KeyBinding.onTick(var3);
         }
      } else {
         try {
            this.rightClickMethod.invoke(mc);
         } catch (InvocationTargetException | IllegalAccessException var4) {
         }
      }

      ClientUtils.setMouseButtonState(!var2 ? 0 : 1, var1);
   }

   public BurstClicker() {
      super(new char[]{'B', 'u', 'r', 's', 't', 'C', 'l', 'i', 'c', 'k', 'e', 'r'}, Category.combat, 0);
      this.pendingRelease = false;
      this.rightClickMethod = null;
      this.addSetting(description = new TextSetting("Artificial dragclicking."));
      this.addSetting(clicks = new SliderSetting("Clicks", 0.0, 0.0, 50.0, 1.0));
      this.addSetting(delay = new SliderSetting("Delay (ms)", 5.0, 1.0, 40.0, 1.0));
      this.addSetting(delayRandomizer = new ButtonSetting("Delay randomizer", true));
      this.addSetting(placeWithBlocks = new ButtonSetting("Place with blocks", false));

      try {
         this.rightClickMethod = mc.getClass().getDeclaredMethod("func_147121_ag");
      } catch (NoSuchMethodException var4) {
         try {
            this.rightClickMethod = mc.getClass().getDeclaredMethod("rightClickMouse");
         } catch (NoSuchMethodException var3) {
         }
      }

      if (this.rightClickMethod != null) {
         this.rightClickMethod.setAccessible(true);
      }
   }

   @Override
   public void onEnable() {
      if (clicks.getValue() != 0.0 && mc.currentScreen == null && mc.inGameHasFocus) {
         KeystrokesMod.getExecutorService().execute(this::runBurst);
      } else {
         this.disable();
      }
   }

   @SubscribeEvent
   public void onRenderTick(RenderTickEvent var1) {
      if (ClientUtils.isInGame()) {
         if (!this.pendingPress) {
            if (this.pendingRelease) {
               this.performClick(false);
               this.pendingRelease = false;
            }
         } else {
            this.performClick(true);
            this.pendingPress = false;
         }
      }
   }

   void runBurst() {
      try {
         int var1 = (int)clicks.getValue();
         int var2 = (int)delay.getValue();

         for (int var3 = 0; var3 < var1 * 2 && this.isEnabled() && ClientUtils.isInGame() && mc.currentScreen == null && mc.inGameHasFocus; var3++) {
            if (var3 % 2 != 0) {
               this.pendingRelease = true;
            } else {
               this.pendingPress = true;
               if (var2 != 0) {
                  int var4 = var2;
                  if (delayRandomizer.getValue()) {
                     var4 += ClientUtils.getRandom().nextInt(25) * (!ClientUtils.getRandom().nextBoolean() ? 1 : -1);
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
      this.pendingPress = false;
      this.pendingRelease = false;
   }
}
