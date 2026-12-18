package keystrokesmod.module.render;

import java.awt.Color;
import keystrokesmod.enums.ClientTheme;
import keystrokesmod.enums.TargetHudMode;
import keystrokesmod.gui.TargetHudPositionGui;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.client.Gui;
import keystrokesmod.module.combat.KillAura;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.module.setting.TextSetting;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.Render2DUtils;
import keystrokesmod.unnamed.RenderUtils;
import keystrokesmod.unnamed.ShaderProgram;
import keystrokesmod.unnamed.SmoothTimer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;

public class TargetHUD extends Module {
   public static ButtonSetting renderESP;
   public static double animatedHealth;
   public static double targetHealth = -1.0;
   public static SliderSetting mode;
   public static int posX = 70;
   public static int posY = 40;
   public static ClientTheme themeColor = ClientTheme.RAINBOW;
   public static SliderSetting theme;
   public static double previousHealth = -1.0;
   public static TextSetting description;
   public static ButtonSetting traditionalHealthColor;
   public static TargetHudMode hudMode = TargetHudMode.Modern;
   public static ButtonSetting showWinOrLoss;
   public static long lastHealthUpdateTime = -1L;
   public static ButtonSetting editPosition;

   public static void renderLegacy(SmoothTimer var0, String var1, double var2) {
      drawLegacyHud(var0, var1, var2);
   }

   @Override
   public void onSettingToggle(ButtonSetting var1) {
      if (var1 == editPosition) {
         mc.displayGuiScreen(new TargetHudPositionGui());
      }
   }

   public static void renderModern(SmoothTimer var0, String var1, double var2) {
      drawModernHud(var0, var1, var2);
   }

   public static void renderTargetHud(SmoothTimer var0, String var1, double var2) {
      hudMode.render(var0, var1, var2);
   }

   @Override
   public void onSettingsChanged() {
      hudMode = TargetHudMode.valuesCache[mode.getValueInt()];
      themeColor = ClientTheme.cachedValues[theme.getValueInt()];
   }

   static void drawModernHud(SmoothTimer var0, String var1, double var2) {
      if (showWinOrLoss.getValue()) {
         boolean var4 = var2 <= ClientUtils.getTotalHealth(mc.thePlayer) / mc.thePlayer.getMaxHealth();
         var1 = var1 + " " + "§" + (!var4 ? "cL" : "aW");
      }

      int var29 = 8;
      int var5 = mc.fontRendererObj.getStringWidth(var1) + var29;
      int var6 = RenderUtils.scaledWidth / 2 - var5 / 2 + posX;
      int var7 = RenderUtils.scaledHeight / 2 + posY;
      int var8 = var6 - var29;
      int var9 = var7 - var29;
      int var10 = var6 + var5;
      int var11 = var7 + mc.fontRendererObj.FONT_HEIGHT - 1 + var29;
      int var12 = var0 == null ? 255 : 255 - var0.interpolateInt(0, 255, 1);
      if (var12 <= 0) {
         lastHealthUpdateTime = -1L;
         previousHealth = targetHealth = -1L;
      } else {
         int var13 = Math.min(var12, 100);
         int var14 = Math.min(var12, 210);
         int[] var15 = themeColor.getRGB();
         int var16 = var8 + 6;
         int var17 = var10 - 6;
         int var18 = var11;
         boolean var19 = targetHealth < previousHealth;
         if (targetHealth == -1.0) {
            targetHealth = var2;
         } else {
            long var20 = System.currentTimeMillis();
            long var22 = var20 - lastHealthUpdateTime;
            long var26 = !var19 ? 500L : 800L;
            if (var2 == targetHealth) {
               if (var22 > var26) {
                  animatedHealth = var2;
               } else {
                  double var24 = Math.min(1.0, (double)var22 / var26);
                  var24 = 1.0F - (float)Math.pow(1.0 - var24, 5.0);
                  animatedHealth = previousHealth + (targetHealth - previousHealth) * var24;
               }
            } else {
               if (var22 <= var26) {
                  previousHealth = animatedHealth;
               } else {
                  previousHealth = targetHealth;
               }

               targetHealth = var2;
               lastHealthUpdateTime = var20;
            }
         }

         var2 = animatedHealth;
         int var21;
         int var23;
         int var30;
         int var31;
         if (!traditionalHealthColor.getValue()) {
            var30 = RenderUtils.withAlpha(var15[0], var14);
            var31 = RenderUtils.withAlpha(var15[0], var13);
            if (!(var2 > 0.15)) {
               var21 = var30;
               var23 = var31;
            } else {
               var21 = RenderUtils.withAlpha(var15[1], var14);
               var23 = RenderUtils.withAlpha(var15[0], var13);
            }
         } else {
            int var33 = RenderUtils.getHealthColor(var2);
            var30 = var21 = RenderUtils.withAlpha(var33, var14);
            var31 = var23 = RenderUtils.withAlpha(var33, var13);
         }

         float var34 = var14 / 210.0F;
         ShaderProgram.kawaseBloom.beginBloom();
         ShaderProgram.ellipseShader.drawEllipse(var8, var9, var10, var11 + 13, 5.0F, RenderUtils.withAlpha(Color.black.getRGB(), var14));
         ShaderProgram.kawaseBloom.renderBloom(2, 1.3F * var34);
         ShaderProgram.kawaseBlur.prepareMask();
         ShaderProgram.ellipseShader.drawEllipse(var8, var9, var10, var11 + 13, 5.0F, -1);
         ShaderProgram.kawaseBlur.renderBloom(2, 2.0F * var34);
         Render2DUtils.drawRoundedSolidRect(var16, var18, var17, var18 + 5, 4.0F, RenderUtils.withAlpha(Color.black.getRGB(), var13));
         if (!var19) {
            Render2DUtils.drawRoundedGradientRect(var16, var18, (float)(var17 + (var16 - var17) * (1.0 - var2)), var18 + 5, 4.0F, var30, var30, var21, var21);
         } else {
            if (targetHealth < 1.0) {
               Render2DUtils.drawRoundedGradientRect(var16, var18, (float)(var17 + (var16 - var17) * (1.0 - var2)), var18 + 5, 4.0F, var31, var31, var23, var23);
            }

            Render2DUtils.drawRoundedGradientRect(
               var16, var18, (float)(var17 + (var16 - var17) * (1.0 - targetHealth)), var18 + 5, 4.0F, var30, var30, var21, var21
            );
         }

         GlStateManager.pushMatrix();
         GL11.glEnable(3042);
         GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
         mc.fontRendererObj.drawString(var1, var6, var7, RenderUtils.withAlpha(Gui.labelTextColor.rgb, RenderUtils.clampAlpha(var12)), true);
         GL11.glDisable(3042);
         GlStateManager.popMatrix();
      }
   }

   @Override
   public void onDisable() {
      lastHealthUpdateTime = -1L;
      previousHealth = targetHealth = -1L;
   }

   @SubscribeEvent
   public void onRenderWorldLast(RenderWorldLastEvent var1) {
      if (renderESP.getValue() && ClientUtils.isInGame()) {
         if (KillAura.target != null) {
            RenderUtils.drawEntityESP(KillAura.target, 2, themeColor.getRGB(0.0), var1.partialTicks);
         }
      }
   }

   static void drawLegacyHud(SmoothTimer var0, String var1, double var2) {
      if (showWinOrLoss.getValue()) {
         boolean var4 = var2 <= ClientUtils.getTotalHealth(mc.thePlayer) / mc.thePlayer.getMaxHealth();
         var1 = var1 + " " + "§" + (!var4 ? "cL" : "aW");
      }

      int var28 = 8;
      int var5 = mc.fontRendererObj.getStringWidth(var1) + var28;
      int var6 = RenderUtils.scaledWidth / 2 - var5 / 2 + posX;
      int var7 = RenderUtils.scaledHeight / 2 + posY;
      int var8 = var6 - var28;
      int var9 = var7 - var28;
      int var10 = var6 + var5;
      int var11 = var7 + mc.fontRendererObj.FONT_HEIGHT - 1 + var28;
      int var12 = var0 == null ? 255 : 255 - var0.interpolateInt(0, 255, 1);
      if (var12 <= 0) {
         lastHealthUpdateTime = -1L;
         previousHealth = targetHealth = -1L;
      } else {
         int var13 = Math.min(var12, 100);
         int var14 = Math.min(var12, 210);
         int[] var15 = themeColor.getRGB();
         int var16 = var8 + 6;
         int var17 = var10 - 6;
         int var18 = var11;
         if (targetHealth == -1.0) {
            targetHealth = var2;
         } else {
            long var19 = System.currentTimeMillis();
            long var21 = var19 - lastHealthUpdateTime;
            long var25 = 100L;
            if (var2 == targetHealth) {
               if (var21 > var25) {
                  animatedHealth = var2;
               } else {
                  double var23 = Math.min(1.0, (double)var21 / var25);
                  animatedHealth = previousHealth + (targetHealth - previousHealth) * var23;
               }
            } else {
               if (var21 <= var25) {
                  previousHealth = animatedHealth;
               } else {
                  previousHealth = targetHealth;
               }

               targetHealth = var2;
               lastHealthUpdateTime = var19;
            }
         }

         var2 = animatedHealth;
         int var20;
         int var29;
         if (!traditionalHealthColor.getValue()) {
            var29 = RenderUtils.withAlpha(var15[0], var14);
            var20 = !(var2 > 0.15) ? var29 : RenderUtils.withAlpha(var15[1], var14);
         } else {
            var29 = var20 = RenderUtils.withAlpha(RenderUtils.getHealthColor(var2), var14);
         }

         Render2DUtils.drawRoundedRect(
            var8,
            var9,
            var10,
            var11 + 13,
            10.0F,
            RenderUtils.withAlpha(Color.black.getRGB(), var13),
            RenderUtils.withAlpha(var15[0], var12),
            RenderUtils.withAlpha(var15[1], var12)
         );
         if (var2 < 1.0) {
            Render2DUtils.drawRoundedSolidRect(var16, var18, var17, var18 + 5, 4.0F, RenderUtils.withAlpha(Color.black.getRGB(), var13));
         }

         Render2DUtils.drawRoundedGradientRect(var16, var18, (float)(var17 + (var16 - var17) * (1.0 - var2)), var18 + 5, 4.0F, var29, var29, var29, var20);
         GlStateManager.pushMatrix();
         GL11.glEnable(3042);
         GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
         mc.fontRendererObj.drawString(var1, var6, var7, RenderUtils.withAlpha(Gui.labelTextColor.rgb, RenderUtils.clampAlpha(var12)), true);
         GL11.glDisable(3042);
         GlStateManager.popMatrix();
      }
   }

   public TargetHUD() {
      super("TargetHUD", Category.render, 0);
      this.addSetting(description = new TextSetting("Only renders with KillAura."));
      this.addSetting(mode = new SliderSetting("Mode", TargetHudMode.valuesCache, Enum::name, 0.0));
      this.addSetting(theme = new SliderSetting("Theme", ClientTheme.displayNames, themeColor.ordinal()));
      this.addSetting(editPosition = new ButtonSetting("Edit position"));
      this.addSetting(renderESP = new ButtonSetting("Render ESP", false));
      this.addSetting(showWinOrLoss = new ButtonSetting("Show win or loss", false));
      this.addSetting(traditionalHealthColor = new ButtonSetting("Traditional health color", false));
   }
}
