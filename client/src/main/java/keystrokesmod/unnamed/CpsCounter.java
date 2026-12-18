package keystrokesmod.unnamed;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public class CpsCounter {
   public double textAlpha;
   public static String[] buttonNames = new String[]{"LMB", "RMB"};
   public int backgroundShade;
   public List<Long> clickTimes;
   public boolean wasPressed;
   public long lastPressTime;
   public int y;
   public int x;
   public Minecraft mc = Minecraft.getMinecraft();
   public int button;

   public void render(int var1, int var2, int var3) {
      boolean var4 = Mouse.isButtonDown(this.button);
      String var5 = buttonNames[this.button];
      if (var4 != this.wasPressed) {
         this.wasPressed = var4;
         this.lastPressTime = System.currentTimeMillis();
         if (var4) {
            this.clickTimes.add(this.lastPressTime);
         }
      }

      if (!var4) {
         this.backgroundShade = Math.max(0, 255 - (int)(2L * (System.currentTimeMillis() - this.lastPressTime)));
         this.textAlpha = Math.min(1.0, (System.currentTimeMillis() - this.lastPressTime) / 20.0);
      } else {
         this.backgroundShade = Math.min(255, (int)(2L * (System.currentTimeMillis() - this.lastPressTime)));
         this.textAlpha = Math.max(0.0, 1.0 - (System.currentTimeMillis() - this.lastPressTime) / 20.0);
      }

      int var6 = var3 >> 16 & 0xFF;
      int var7 = var3 >> 8 & 0xFF;
      int var8 = var3 & 0xFF;
      int var9 = new Color(var6, var7, var8).getRGB();
      Gui.drawRect(
         var1 + this.x,
         var2 + this.y,
         var1 + this.x + 34,
         var2 + this.y + 22,
         2013265920 + (this.backgroundShade << 16) + (this.backgroundShade << 8) + this.backgroundShade
      );
      if (KeystrokesSettings.outline) {
         Gui.drawRect(var1 + this.x, var2 + this.y, var1 + this.x + 34, var2 + this.y + 1, var9);
         Gui.drawRect(var1 + this.x, var2 + this.y + 21, var1 + this.x + 34, var2 + this.y + 22, var9);
         Gui.drawRect(var1 + this.x, var2 + this.y, var1 + this.x + 1, var2 + this.y + 22, var9);
         Gui.drawRect(var1 + this.x + 33, var2 + this.y, var1 + this.x + 34, var2 + this.y + 22, var9);
      }

      this.mc
         .fontRendererObj
         .drawString(
            var5,
            var1 + this.x + 8,
            var2 + this.y + 4,
            -16777216 + ((int)(var6 * this.textAlpha) << 16) + ((int)(var7 * this.textAlpha) << 8) + (int)(var8 * this.textAlpha)
         );
      String var10 = MouseClickTracker.getLeftCps() + " CPS";
      String var11 = MouseClickTracker.getRightCps() + " CPS";
      int var12 = this.mc.fontRendererObj.getStringWidth(var10);
      int var13 = this.mc.fontRendererObj.getStringWidth(var11);
      boolean var14 = this.button == 0;
      int var15 = !var14 ? var13 : var12;
      GL11.glScalef(0.5F, 0.5F, 0.5F);
      this.mc
         .fontRendererObj
         .drawString(
            !var14 ? var11 : var10,
            (var1 + this.x + 17) * 2 - var15 / 2,
            (var2 + this.y + 14) * 2,
            -16777216 + ((int)(255.0 * this.textAlpha) << 16) + ((int)(255.0 * this.textAlpha) << 8) + (int)(255.0 * this.textAlpha)
         );
      GL11.glScalef(2.0F, 2.0F, 2.0F);
   }

   public CpsCounter(int var1, int var2, int var3) {
      this.clickTimes = new ArrayList<>();
      this.wasPressed = true;
      this.lastPressTime = 0L;
      this.backgroundShade = 255;
      this.textAlpha = 1.0;
      this.button = var1;
      this.x = var2;
      this.y = var3;
   }
}
