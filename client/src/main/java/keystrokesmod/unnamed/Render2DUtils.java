package keystrokesmod.unnamed;

import java.awt.Color;
import java.util.ArrayList;
import keystrokesmod.gui.ClickGui;
import keystrokesmod.module.client.Gui;

public class Render2DUtils {
   public static double[] cosTable;
   public static double[] sinTable;
   public static double[] cosTableObtuse;
   public static double[] sinTableObtuse;

   public static void drawRect(float var0, float var1, float var2, float var3, int var4) {
      RenderHelper.drawRect(var0, var1, var2, var3, var4);
   }

   public static void drawRoundedRect(float var0, float var1, float var2, float var3, float var4, int var5, int var6, int var7) {
      RenderHelper.drawRoundedRect(var0, var1, var2, var3, var4, var5, var6, var7);
   }

   public static void drawRoundedRectColor(float var0, float var1, float var2, float var3, float var4, RenderColor var5, RenderColor var6, RenderColor var7) {
      RenderHelper.drawRoundedRectColor(var0, var1, var2, var3, var4, var5, var6, var7);
   }

   public static void initTrigTables() {
      sinTable = new double[31];
      cosTable = new double[31];

      for (int var0 = 0; var0 <= 90; var0 += 3) {
         int var1 = var0 / 3;
         double var2 = var0 * (float) (Math.PI / 180.0);
         sinTable[var1] = Math.sin(var2);
         cosTable[var1] = Math.cos(var2);
      }

      sinTableObtuse = new double[31];
      cosTableObtuse = new double[31];

      for (int var4 = 90; var4 <= 180; var4 += 3) {
         double var5 = var4 * (float) (Math.PI / 180.0);
         int var3 = (var4 - 90) / 3;
         sinTableObtuse[var3] = Math.sin(var5);
         cosTableObtuse[var3] = Math.cos(var5);
      }
   }

   public static void drawWatermark(int var0, int var1, boolean var2) {
      if (ClientUtils.mc != null && ClientUtils.mc.fontRendererObj != null) {
         int measured = ClientUtils.mc.fontRendererObj.getStringWidth(KeystrokesMod.username);
         if (measured > 0) {
            KeystrokesMod.usernameWidth = measured;
         }
      }

      int var3 = var0;
      ClientUtils.mc.fontRendererObj.drawStringWithShadow("welcome, ", var3, var1 - 20, Gui.watermarkColor.rgb);
      var3 += 45;
      RenderUtils.drawText(KeystrokesMod.username, null, var3, var1 - 20, true, false, false, true, ClientUtils.mc.fontRendererObj);
      var3 += KeystrokesMod.usernameWidth;
      ClientUtils.mc.fontRendererObj.drawStringWithShadow(" (#" + KeystrokesMod.userId + ")", var3, var1 - 20, Gui.watermarkColor.rgb);
      ClientUtils.mc.fontRendererObj.drawStringWithShadow("raven premium-14", var0, var1 - 10, Gui.watermarkColor.rgb);
      String var4 = "blowsy";
      String var5 = "dev. ";
      int var6 = 24;
      int var7;
      if (!var2) {
         var7 = var4.length();
      } else {
         long var8 = System.currentTimeMillis() - ClickGui.openTime + 50L;
         var7 = (int)(var8 / 500L);
      }

      ClientUtils.mc.fontRendererObj.drawStringWithShadow(var5, var0, var1, Gui.watermarkColor.rgb);
      int var14 = 0;

      for (int var9 = 0; var9 < var4.length(); var9++) {
         char var10 = var4.charAt(var9);
         int var11;
         if (var9 >= var7) {
            var10 = (char)(ClientUtils.getRandom().nextInt(26) + 97);
            var11 = Gui.watermarkColor.rgb;
         } else {
            var11 = Gui.watermarkColor.rgb;
         }

         ClientUtils.mc.fontRendererObj.drawStringWithShadow(String.valueOf(var10), var0 + var6 + var14, var1, var11);
         var14 += ClientUtils.mc.fontRendererObj.getCharWidth(var10);
      }
   }

   public static void drawRoundedGradientRect(float var0, float var1, float var2, float var3, float var4, int var5, int var6, int var7, int var8) {
      RenderHelper.drawRoundedGradientRect(var0, var1, var2, var3, var4, var5, var6, var8, var8);
   }

   public static void drawRoundedSolidRect(float var0, float var1, float var2, float var3, float var4, int var5) {
      RenderHelper.drawRoundedSolidRect(var0, var1, var2, var3, var4, var5);
   }

   public static Color lerpColor(Color var0, Color var1, double var2) {
      return RenderHelper.lerpColor(var0, var1, var2);
   }
}
