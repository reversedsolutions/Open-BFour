package keystrokesmod.unnamed;

import java.awt.Color;
import org.lwjgl.opengl.GL11;

public class RenderColor {
   public float alpha;
   public long gradientEndColor;
   public int rgb;
   public float red;
   public long colorHex;
   public int greenInt;
   public int alphaInt;
   public float blue;
   public float green;
   public int redInt;
   public boolean hexMode;
   public int blueInt;
   public Color awtColor;

   public float[] getColorComponents() {
      int var1 = this.gradientEndColor != 0L ? ClientUtils.getRainbowColor(this.colorHex, this.gradientEndColor) : ClientUtils.getRainbowColor(this.colorHex);
      return new float[]{(var1 >> 16 & 0xFF) / 255.0F, (var1 >> 8 & 0xFF) / 255.0F, (var1 & 0xFF) / 255.0F, this.alpha};
   }

   public static int packRgb(int var0, int var1, int var2) {
      return var0 << 16 | var1 << 8 | var2;
   }

   public RenderColor(long var1, long var3, int var5) {
      this.hexMode = true;
      this.colorHex = var1;
      this.gradientEndColor = var3;
      this.alpha = var5 / 255.0F;
   }

   public static void applyGlColor(RenderColor var0) {
      if (!var0.hexMode) {
         GL11.glColor4d(var0.red, var0.green, var0.blue, var0.alpha);
      } else {
         float[] var1 = var0.getColorComponents();
         GL11.glColor4d(var1[0], var1[1], var1[2], var1[3]);
      }
   }

   public RenderColor(int var1, int var2, int var3, int var4) {
      this.redInt = var1;
      this.red = var1 / 255.0F;
      this.greenInt = var2;
      this.green = var2 / 255.0F;
      this.blueInt = var3;
      this.blue = var3 / 255.0F;
      this.alphaInt = var4;
      this.alpha = var4 / 255.0F;
      this.awtColor = new Color(var1, var2, var3, var4);
      this.rgb = this.awtColor.getRGB();
   }
}
