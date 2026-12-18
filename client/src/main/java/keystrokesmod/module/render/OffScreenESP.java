package keystrokesmod.module.render;

import keystrokesmod.enums.OffScreenArrowStyle;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.PlayerUtils;
import keystrokesmod.unnamed.RenderUtils;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.Phase;
import net.minecraftforge.fml.common.gameevent.TickEvent.RenderTickEvent;
import org.lwjgl.opengl.GL11;

public class OffScreenESP extends Module {
   public static ButtonSetting teamColors;
   public static ButtonSetting lockToEdge;
   public static SliderSetting circleRadius;
   public static SliderSetting arrow;
   public static ButtonSetting renderHead;
   public static OffScreenArrowStyle[] arrowModes = OffScreenArrowStyle.getValues();
   public static OffScreenArrowStyle arrowMode = OffScreenArrowStyle.Caret;
   public static ButtonSetting showInvis;
   public static ButtonSetting renderOnlyThreats;

   @SubscribeEvent
   public void onRenderTick(RenderTickEvent var1) {
      if (var1.phase == Phase.END && PlayerUtils.canRenderHud()) {
         for (Entity var3 : mc.theWorld.loadedEntityList) {
            if (var3 instanceof EntityLivingBase
               && var3 != mc.thePlayer
               && ((EntityLivingBase)var3).deathTime == 0
               && (showInvis.getValue() || !var3.isInvisible())) {
               this.renderOffScreenIndicator(var3, var1.renderTickTime);
            }
         }
      }
   }

   public OffScreenESP() {
      super("OffScreenESP", Category.render, 0);
      this.addSetting(arrow = new SliderSetting("Arrow", arrowModes, Enum::name, 0.0));
      this.addSetting(circleRadius = new SliderSetting("Circle radius", 50.0, 30.0, 200.0, 5.0));
      this.addSetting(lockToEdge = new ButtonSetting("Lock to edge", false));
      this.addSetting(teamColors = new ButtonSetting("Team colors", true));
      this.addSetting(renderHead = new ButtonSetting("Render head", true));
      this.addSetting(renderOnlyThreats = new ButtonSetting("Render only threats", false));
      this.addSetting(showInvis = new ButtonSetting("Show invis", true));
   }

   static void drawDistanceLabel(Entity var0, double var1, double var3) {
      GlStateManager.popMatrix();
      GlStateManager.pushMatrix();
      GlStateManager.translate(var1, var3, 0.0);
      GlStateManager.scale(0.8, 0.8, 0.8);
      String var5 = (int)mc.thePlayer.getDistanceToEntity(var0) + "m";
      mc.fontRendererObj.drawString(var5, -mc.fontRendererObj.getStringWidth(var5) / 2, -4.0F, -1, true);
      GlStateManager.popMatrix();
   }

   void renderOffScreenIndicator(Entity var1, float var2) {
      if (!lockToEdge.getValue() || !RenderUtils.isEntityInFrustum(var1)) {
         int var3 = -1;
         double var4 = var1.lastTickPosX + (var1.posX - var1.lastTickPosX) * var2;
         double var6 = var1.getEyeHeight() - 0.4 + var1.lastTickPosY + (var1.posY - var1.lastTickPosY) * var2;
         double var8 = var1.lastTickPosZ + (var1.posZ - var1.lastTickPosZ) * var2;
         ScaledResolution var10 = new ScaledResolution(mc);
         if (!lockToEdge.getValue()) {
            Vec3 var11 = RenderUtils.worldToScreen(var4, var6, var8, var10.getScaleFactor(), var2);
            if (var11 != null) {
               double var12 = var11.xCoord - var10.getScaledWidth() / 2.0;
               double var14 = var11.yCoord - var10.getScaledHeight() / 2.0;
               boolean var16 = var11.zCoord < 1.0003684;
               if (!var16) {
                  var12 *= -1.0;
                  var14 *= -1.0;
               }

               double var17 = Math.atan2(var12, var14);
               double var19 = Math.atan2(var14, var12) * 57.295780181884766 + 90.0;
               double var21 = Math.hypot(var12, var14);
               double var23 = circleRadius.getValue();
               if (renderHead.getValue()) {
                  var23 += 20.0;
               }

               if (var16 && var21 < var23 + 15.0) {
                  return;
               }

               double var25 = var10.getScaledWidth() / 2.0;
               double var27 = var10.getScaledHeight() / 2.0;
               double var29 = Math.sin(var17);
               double var31 = Math.cos(var17);
               double var33 = var25 + var23 * var29;
               double var35 = var27 + var23 * var31;
               drawArrow(var33, var35, (float)var19, var3);
               var33 = var25 + (var23 - 13.0) * var29;
               var35 = var27 + (var23 - 13.0) * var31;
               drawDistanceLabel(var1, var33, var35);
               if (renderHead.getValue()) {
                  var33 = var25 + (var23 - 29.0) * var29;
                  var35 = var27 + (var23 - 29.0) * var31;
                  drawPlayerHead(var33, var35);
               }
            }
         } else {
            Vec3 var37 = RenderUtils.worldToScreen(var4, var6, var8, var10.getScaleFactor(), var2);
            if (var37 == null) {
               return;
            }

            double var38 = var37.xCoord - var10.getScaledWidth() / 2.0;
            double var39 = var37.yCoord - var10.getScaledHeight() / 2.0;
            boolean var40 = var37.zCoord < 1.0003684;
            if (!var40) {
               var38 *= -1.0;
               var39 *= -1.0;
            }

            double var41 = Math.atan2(var38, var39);
            double var42 = Math.atan2(var39, var38) * 57.295780181884766 + 90.0;
            double var43 = var10.getScaledWidth() / 2.0;
            double var44 = var10.getScaledHeight() / 2.0;
            double var45 = Math.sin(var41);
            double var46 = Math.cos(var41);
            double var47 = Math.hypot(var43, var44);
            double var48 = var43 + var47 * var45;
            double var52 = var44 + var47 * var46;
            var48 = Math.max(10.0, Math.min(var48, var10.getScaledWidth() - 10));
            var52 = Math.max(10.0, Math.min(var52, var10.getScaledHeight() - 10));
            ClientUtils.sendMessage(var42 + " " + var47 + " " + var48);
            drawArrow(var48, var52, (float)var42, -1);
            drawDistanceLabel(var1, var48 - 13.0, var52 - 13.0);
            if (renderHead.getValue()) {
               drawPlayerHead(var48 - 29.0, var52 - 29.0);
            }
         }
      }
   }

   static void drawArrow(double var0, double var2, float var4, int var5) {
      GlStateManager.pushMatrix();
      GlStateManager.translate(var0, var2, 0.0);
      GlStateManager.rotate(var4, 0.0F, 0.0F, 1.0F);
      GlStateManager.scale(1.0F, 1.0F, 1.0F);
      if (arrowMode != OffScreenArrowStyle.Caret) {
         if (arrowMode != OffScreenArrowStyle.Greater_than) {
            if (arrowMode == OffScreenArrowStyle.Triangle) {
               RenderUtils.drawCircle2D(0.0, 0.0, 5.0, 3, var5);
            }
         } else {
            GlStateManager.rotate(-90.0F, 0.0F, 0.0F, 1.0F);
            GlStateManager.scale(1.5, 1.5, 1.5);
            mc.fontRendererObj.drawString(">", -2.0F, -4.0F, var5, false);
         }
      } else {
         if (var5 == -1) {
            GL11.glColor3d(1.0, 1.0, 1.0);
         }

         GL11.glEnable(3042);
         GL11.glDisable(3553);
         GL11.glBlendFunc(770, 771);
         GL11.glEnable(2848);
         double var6 = 0.6108652353286743;
         double var8 = 9.0;
         double var10 = 5.0;
         GL11.glLineWidth(3.0F);
         GL11.glBegin(3);
         GL11.glVertex2d(Math.sin(-var6) * var8, Math.cos(-var6) * var8 - var10);
         GL11.glVertex2d(0.0, -var10);
         GL11.glVertex2d(Math.sin(var6) * var8, Math.cos(var6) * var8 - var10);
         GL11.glEnd();
         GL11.glEnable(3553);
         GL11.glDisable(3042);
         GL11.glDisable(2848);
      }
   }

   @Override
   public void onSettingsChanged() {
      arrowMode = arrowModes[arrow.getValueInt()];
   }

   static void drawPlayerHead(double var0, double var2) {
      GlStateManager.pushMatrix();
      GlStateManager.translate(var0, var2, 0.0);
      GlStateManager.scale(1.2, 1.2, 1.2);
      ResourceLocation var4 = mc.thePlayer.getLocationSkin();
      mc.getTextureManager().bindTexture(var4);
      Gui.drawScaledCustomSizeModalRect(-4, -4, 8.0F, 8.0F, 8, 8, 8, 8, 64.0F, 64.0F);
      GlStateManager.popMatrix();
   }
}
