import java.awt.Color;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;

public class KeystrokesKey {
   public boolean pressed;
   public int offsetX;
   public int offsetY;
   public Minecraft mc = Minecraft.getMinecraft();
   public long lastStateChangeTime;
   public KeyBinding keyBinding;

   public KeystrokesKey(KeyBinding var1, int var2, int var3) {
      this.pressed = true;
      this.lastStateChangeTime = 0L;
      this.keyBinding = var1;
      this.offsetX = var2;
      this.offsetY = var3;
   }

   public void renderKey(int var1, int var2, int var3) {
      boolean var4 = this.keyBinding.isKeyDown();
      String var5 = Keyboard.getKeyName(this.keyBinding.getKeyCode());
      if (var4 != this.pressed) {
         this.pressed = var4;
         this.lastStateChangeTime = System.currentTimeMillis();
      }

      double var6 = 1.0;
      int var8;
      if (!var4) {
         var8 = Math.max(0, 255 - (int)(2L * (System.currentTimeMillis() - this.lastStateChangeTime)));
         var6 = Math.min(1.0, (System.currentTimeMillis() - this.lastStateChangeTime) / 20.0);
      } else {
         var8 = Math.min(255, (int)(2L * (System.currentTimeMillis() - this.lastStateChangeTime)));
         var6 = Math.max(0.0, 1.0 - (System.currentTimeMillis() - this.lastStateChangeTime) / 20.0);
      }

      int var9 = var3 >> 16 & 0xFF;
      int var10 = var3 >> 8 & 0xFF;
      int var11 = var3 & 0xFF;
      int var12 = new Color(var9, var10, var11).getRGB();
      Gui.drawRect(var1 + this.offsetX, var2 + this.offsetY, var1 + this.offsetX + 22, var2 + this.offsetY + 22, 2013265920 + (var8 << 16) + (var8 << 8) + var8);
      if (KeystrokesConfig.outline) {
         Gui.drawRect(var1 + this.offsetX, var2 + this.offsetY, var1 + this.offsetX + 22, var2 + this.offsetY + 1, var12);
         Gui.drawRect(var1 + this.offsetX, var2 + this.offsetY + 21, var1 + this.offsetX + 22, var2 + this.offsetY + 22, var12);
         Gui.drawRect(var1 + this.offsetX, var2 + this.offsetY, var1 + this.offsetX + 1, var2 + this.offsetY + 22, var12);
         Gui.drawRect(var1 + this.offsetX + 21, var2 + this.offsetY, var1 + this.offsetX + 22, var2 + this.offsetY + 22, var12);
      }

      this.mc
         .fontRendererObj
         .drawString(
            var5, var1 + this.offsetX + 8, var2 + this.offsetY + 8, -16777216 + ((int)(var9 * var6) << 16) + ((int)(var10 * var6) << 8) + (int)(var11 * var6)
         );
   }
}
