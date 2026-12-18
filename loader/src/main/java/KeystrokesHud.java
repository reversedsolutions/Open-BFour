import java.awt.Color;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.RenderTickEvent;

public class KeystrokesHud {
   public static int[] colorPalette = new int[]{16777215, 16711680, 65280, 255, 16776960, 11141290};
   public MouseButtonsRenderer[] mouseKeys;
   public Minecraft mc = Minecraft.getMinecraft();
   public KeystrokesKey[] movementKeys = new KeystrokesKey[4];

   int getColor(int var1) {
      return var1 != 6 ? colorPalette[var1] : Color.getHSBColor((float)(System.currentTimeMillis() % 3750L) / 3750.0F, 1.0F, 1.0F).getRGB();
   }

   public KeystrokesHud() {
      this.mouseKeys = new MouseButtonsRenderer[2];
      this.movementKeys[0] = new KeystrokesKey(this.mc.gameSettings.keyBindForward, 26, 2);
      this.movementKeys[1] = new KeystrokesKey(this.mc.gameSettings.keyBindBack, 26, 26);
      this.movementKeys[2] = new KeystrokesKey(this.mc.gameSettings.keyBindLeft, 2, 26);
      this.movementKeys[3] = new KeystrokesKey(this.mc.gameSettings.keyBindRight, 50, 26);
      this.mouseKeys[0] = new MouseButtonsRenderer(0, 2, 50);
      this.mouseKeys[1] = new MouseButtonsRenderer(1, 38, 50);
   }

   public void renderKeystrokes() {
      KeystrokesConfig var1 = ClientBootstrap.getKeystrokesConfig();
      if (KeystrokesConfig.enabled) {
         int var2 = KeystrokesConfig.hudX;
         int var3 = KeystrokesConfig.hudY;
         int var4 = this.getColor(KeystrokesConfig.textColorIndex);
         boolean var5 = KeystrokesConfig.showMouseButtons;
         ScaledResolution var6 = new ScaledResolution(this.mc);
         int var7 = 74;
         int var8 = !var5 ? 50 : 74;
         if (var2 >= 0) {
            if (var2 > var6.getScaledWidth() - var7) {
               KeystrokesConfig.hudX = var6.getScaledWidth() - var7;
               var2 = KeystrokesConfig.hudX;
            }
         } else {
            KeystrokesConfig.hudX = 0;
            var2 = KeystrokesConfig.hudX;
         }

         if (var3 >= 0) {
            if (var3 > var6.getScaledHeight() - var8) {
               KeystrokesConfig.hudY = var6.getScaledHeight() - var8;
               var3 = KeystrokesConfig.hudY;
            }
         } else {
            KeystrokesConfig.hudY = 0;
            var3 = KeystrokesConfig.hudY;
         }

         this.renderMovementKeys(var2, var3, var4);
         if (var5) {
            this.renderMouseKeys(var2, var3, var4);
         }
      }
   }

   void renderMovementKeys(int var1, int var2, int var3) {
      for (KeystrokesKey var7 : this.movementKeys) {
         var7.renderKey(var1, var2, var3);
      }
   }

   void renderMouseKeys(int var1, int var2, int var3) {
      for (MouseButtonsRenderer var7 : this.mouseKeys) {
         MouseButtonsRenderer.renderMouseButtons(var1, var2, var3);
      }
   }

   @SubscribeEvent
   public void onRenderTick(RenderTickEvent var1) {
      if (this.mc.currentScreen != null) {
         if (this.mc.currentScreen instanceof KeystrokesConfigGui) {
            try {
               this.mc.currentScreen.handleInput();
            } catch (IOException var3) {
            }
         }
      } else if (this.mc.inGameHasFocus && !this.mc.gameSettings.showDebugInfo) {
         this.renderKeystrokes();
      }
   }
}
