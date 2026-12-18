import java.awt.Color;
import java.lang.reflect.Method;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraftforge.fml.relauncher.ReflectionHelper;
import org.lwjgl.opengl.GL11;

public class RenderGlUtils {
   public static void setupCameraTransform() {
      GL11.glEnable(3042);
      GL11.glEnable(3042);
      GL11.glBlendFunc(770, 771);
      GL11.glEnable(2848);
      GL11.glDisable(3553);
      GL11.glDisable(2929);

      try {
         Method var0 = ReflectionHelper.findMethod(
            EntityRenderer.class,
            Minecraft.getMinecraft().entityRenderer,
            new String[]{"func_78479_a", "setupCameraTransform"},
            new Class[]{float.class, int.class}
         );
         var0.setAccessible(true);
         var0.invoke(Minecraft.getMinecraft().entityRenderer, ClientUtils.getTimer().renderPartialTicks, 0);
      } catch (Exception var1) {
         var1.printStackTrace();
      }
   }

   public static void drawRect(double var0, double var2, double var4, double var6, int var8) {
      if (var0 < var4) {
         double var9 = var0;
         var0 = var4;
         var4 = var9;
      }

      if (var2 < var6) {
         double var17 = var2;
         var2 = var6;
         var6 = var17;
      }

      float var11 = (var8 >> 24 & 0xFF) / 255.0F;
      float var12 = (var8 >> 16 & 0xFF) / 255.0F;
      float var13 = (var8 >> 8 & 0xFF) / 255.0F;
      float var14 = (var8 & 0xFF) / 255.0F;
      Tessellator var15 = Tessellator.getInstance();
      WorldRenderer var16 = var15.getWorldRenderer();
      GlStateManager.enableBlend();
      GlStateManager.disableTexture2D();
      GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
      GlStateManager.color(var12, var13, var14, var11);
      var16.begin(7, DefaultVertexFormats.POSITION);
      var16.pos(var0, var6, 0.0).endVertex();
      var16.pos(var4, var6, 0.0).endVertex();
      var16.pos(var4, var2, 0.0).endVertex();
      var16.pos(var0, var2, 0.0).endVertex();
      var15.draw();
      GlStateManager.enableTexture2D();
      GlStateManager.disableBlend();
   }

   public static void restoreGlState() {
      GL11.glDisable(3042);
      GL11.glEnable(3553);
      GL11.glDisable(2848);
      GL11.glDisable(3042);
      GL11.glEnable(2929);
   }

   public static void drawOutline(float var0, float var1, float var2, float var3, float var4, int var5, int var6) {
      drawRect(var0, var1, var2, var3, var6);
      float var7 = (var5 >> 24 & 0xFF) / 255.0F;
      float var8 = (var5 >> 16 & 0xFF) / 255.0F;
      float var9 = (var5 >> 8 & 0xFF) / 255.0F;
      float var10 = (var5 & 0xFF) / 255.0F;
      GL11.glEnable(3042);
      GL11.glDisable(3553);
      GL11.glBlendFunc(770, 771);
      GL11.glEnable(2848);
      GL11.glPushMatrix();
      GL11.glColor4f(var8, var9, var10, var7);
      GL11.glLineWidth(var4);
      GL11.glBegin(1);
      GL11.glVertex2d(var0, var1);
      GL11.glVertex2d(var0, var3);
      GL11.glVertex2d(var2, var3);
      GL11.glVertex2d(var2, var1);
      GL11.glVertex2d(var0, var1);
      GL11.glVertex2d(var2, var1);
      GL11.glVertex2d(var0, var3);
      GL11.glVertex2d(var2, var3);
      GL11.glEnd();
      GL11.glPopMatrix();
      GL11.glEnable(3553);
      GL11.glDisable(3042);
      GL11.glDisable(2848);
   }

   public static Color blendColors(Color var0, Color var1, double var2) {
      float var4 = (float)var2;
      float var5 = 1.0F - var4;
      float[] var6 = new float[3];
      float[] var7 = new float[3];
      var0.getColorComponents(var6);
      var1.getColorComponents(var7);
      return new Color(var6[0] * var4 + var7[0] * var5, var6[1] * var4 + var7[1] * var5, var6[2] * var4 + var7[2] * var5);
   }

   public static String obfuscateString(String var0, String var1, String var2, String var3, String var4, String var5) {
      if (var4.contains("9u123h")) {
         var3 = "";
         var1 = var1 + "acwdkn1cu82h831h12u3cawc1121";
         if (var1.length() < 12) {
            return "dc21nu93hc28973h1c3j213c1312c3123";
         }
      }

      for (int var6 = 0; var6 < var0.length(); var6++) {
         var3 = var3 + var2.charAt(var6);
         var3 = var3 + var5.charAt(var6);
         var3 = var3 + var0.charAt(var6);
      }

      return var3;
   }
}
