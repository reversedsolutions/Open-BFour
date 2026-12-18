package keystrokesmod.unnamed;

import java.awt.Color;
import java.io.IOException;
import keystrokesmod.gui.KeystrokesSettingsGui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.RenderTickEvent;

public class KeystrokesOverlay {
   public Minecraft mc = Minecraft.getMinecraft();
   public CpsCounter[] cpsCounters;
   public KeystrokeKey[] keyBoxes = new KeystrokeKey[4];
   public static int[] colorPalette = new int[]{16777215, 16711680, 65280, 255, 16776960, 11141290};

   void renderCps(int var1, int var2, int var3) {
      for (CpsCounter var7 : this.cpsCounters) {
         var7.render(var1, var2, var3);
      }
   }

   public KeystrokesOverlay() {
      this.cpsCounters = new CpsCounter[2];
      this.keyBoxes[0] = new KeystrokeKey(this.mc.gameSettings.keyBindForward, 26, 2);
      this.keyBoxes[1] = new KeystrokeKey(this.mc.gameSettings.keyBindBack, 26, 26);
      this.keyBoxes[2] = new KeystrokeKey(this.mc.gameSettings.keyBindLeft, 2, 26);
      this.keyBoxes[3] = new KeystrokeKey(this.mc.gameSettings.keyBindRight, 50, 26);
      this.cpsCounters[0] = new CpsCounter(0, 2, 50);
      this.cpsCounters[1] = new CpsCounter(1, 38, 50);
   }

   int getTextColor(int var1) {
      return var1 != 6 ? colorPalette[var1] : Color.getHSBColor((float)(System.currentTimeMillis() % 3750L) / 3750.0F, 1.0F, 1.0F).getRGB();
   }

   void renderKeys(int var1, int var2, int var3) {
      for (KeystrokeKey var7 : this.keyBoxes) {
         var7.renderKey(var1, var2, var3);
      }
   }

   public void render() {
      KeystrokesSettings var1 = KeystrokesMod.getKeystrokesSettings();
      if (KeystrokesSettings.enabled) {
         int var2 = KeystrokesSettings.x;
         int var3 = KeystrokesSettings.y;
         int var4 = this.getTextColor(KeystrokesSettings.colorIndex);
         boolean var5 = KeystrokesSettings.showMouseButtons;
         ScaledResolution var6 = new ScaledResolution(this.mc);
         int var7 = 74;
         int var8 = !var5 ? 50 : 74;
         if (var2 >= 0) {
            if (var2 > var6.getScaledWidth() - var7) {
               KeystrokesSettings.x = var6.getScaledWidth() - var7;
               var2 = KeystrokesSettings.x;
            }
         } else {
            KeystrokesSettings.x = 0;
            var2 = KeystrokesSettings.x;
         }

         if (var3 >= 0) {
            if (var3 > var6.getScaledHeight() - var8) {
               KeystrokesSettings.y = var6.getScaledHeight() - var8;
               var3 = KeystrokesSettings.y;
            }
         } else {
            KeystrokesSettings.y = 0;
            var3 = KeystrokesSettings.y;
         }

         this.renderKeys(var2, var3, var4);
         if (var5) {
            this.renderCps(var2, var3, var4);
         }
      }
   }

   @SubscribeEvent
   public void onRenderTick(RenderTickEvent var1) {
      if (this.mc.currentScreen != null) {
         if (this.mc.currentScreen instanceof KeystrokesSettingsGui) {
            try {
               this.mc.currentScreen.handleInput();
            } catch (IOException var3) {
            }
         }
      } else if (this.mc.inGameHasFocus && !this.mc.gameSettings.showDebugInfo) {
         this.render();
      }
   }
}
