package keystrokesmod.unnamed;

import java.awt.Color;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;

public class KeystrokeKey {
   public KeyBinding keyBinding;
   public double textBrightness;
   public int xOffset;
   public int backgroundShade;
   public int yOffset;
   public long lastToggleTime;
   public Minecraft mc = Minecraft.getMinecraft();
   public boolean wasKeyDown = true;

   public void renderKey(int var1, int var2, int var3) {
      boolean var4 = this.keyBinding.isKeyDown();
      String var5 = Keyboard.getKeyName(this.keyBinding.getKeyCode());
      if (var4 != this.wasKeyDown) {
         this.wasKeyDown = var4;
         this.lastToggleTime = System.currentTimeMillis();
      }

      if (!var4) {
         this.backgroundShade = Math.max(0, 255 - (int)(2L * (System.currentTimeMillis() - this.lastToggleTime)));
         this.textBrightness = Math.min(1.0, (System.currentTimeMillis() - this.lastToggleTime) / 20.0);
      } else {
         this.backgroundShade = Math.min(255, (int)(2L * (System.currentTimeMillis() - this.lastToggleTime)));
         this.textBrightness = Math.max(0.0, 1.0 - (System.currentTimeMillis() - this.lastToggleTime) / 20.0);
      }

      int var6 = var3 >> 16 & 0xFF;
      int var7 = var3 >> 8 & 0xFF;
      int var8 = var3 & 0xFF;
      int var9 = new Color(var6, var7, var8).getRGB();
      Gui.drawRect(
         var1 + this.xOffset,
         var2 + this.yOffset,
         var1 + this.xOffset + 22,
         var2 + this.yOffset + 22,
         2013265920 + (this.backgroundShade << 16) + (this.backgroundShade << 8) + this.backgroundShade
      );
      if (KeystrokesSettings.outline) {
         Gui.drawRect(var1 + this.xOffset, var2 + this.yOffset, var1 + this.xOffset + 22, var2 + this.yOffset + 1, var9);
         Gui.drawRect(var1 + this.xOffset, var2 + this.yOffset + 21, var1 + this.xOffset + 22, var2 + this.yOffset + 22, var9);
         Gui.drawRect(var1 + this.xOffset, var2 + this.yOffset, var1 + this.xOffset + 1, var2 + this.yOffset + 22, var9);
         Gui.drawRect(var1 + this.xOffset + 21, var2 + this.yOffset, var1 + this.xOffset + 22, var2 + this.yOffset + 22, var9);
      }

      this.mc
         .fontRendererObj
         .drawString(
            var5,
            var1 + this.xOffset + 8,
            var2 + this.yOffset + 8,
            -16777216 + ((int)(var6 * this.textBrightness) << 16) + ((int)(var7 * this.textBrightness) << 8) + (int)(var8 * this.textBrightness)
         );
   }

   public KeystrokeKey(KeyBinding var1, int var2, int var3) {
      this.lastToggleTime = 0L;
      this.backgroundShade = 255;
      this.textBrightness = 1.0;
      this.keyBinding = var1;
      this.xOffset = var2;
      this.yOffset = var3;
   }
}
