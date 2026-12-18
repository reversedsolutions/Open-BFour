package keystrokesmod.unnamed;

import keystrokesmod.enums.GlslShader;
import net.minecraft.client.renderer.GlStateManager;

public class EllipseShader extends ShaderProgram {
   public void drawEllipse(float var1, float var2, float var3, float var4, float var5, int var6) {
      if (this.programId != -1) {
         this.useProgram();
         float var7 = var3 - var1;
         float var8 = var4 - var2;
         this.setFloatUniforms("u_size", var7, var8);
         this.setFloatUniforms("u_radius", var5);
         float var9 = (var6 >> 24 & 0xFF) / 255.0F;
         float var10 = (var6 >> 16 & 0xFF) / 255.0F;
         float var11 = (var6 >> 8 & 0xFF) / 255.0F;
         float var12 = (var6 & 0xFF) / 255.0F;
         this.setFloatUniforms("u_color", var10, var11, var12, var9);
         GlStateManager.color(var10, var11, var12, var9);
         GlStateManager.enableBlend();
         GlStateManager.blendFunc(770, 771);
         GlStateManager.enableAlpha();
         GlStateManager.alphaFunc(516, 0.0F);
         this.drawTexturedRect(var1, var2, var7, var8);
         GlStateManager.disableBlend();
         this.unbindProgram();
      }
   }

   public EllipseShader() {
      super(GlslShader.ELLIPSE);
   }
}
