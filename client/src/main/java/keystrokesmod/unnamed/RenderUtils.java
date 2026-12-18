package keystrokesmod.unnamed;

import java.awt.Color;
import java.lang.reflect.InvocationTargetException;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import keystrokesmod.Defaults;
import keystrokesmod.enums.ReflectionMethod;
import keystrokesmod.module.player.Freecam;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.world.AntiBot;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.Vec3;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.glu.GLU;

public class RenderUtils implements Defaults {
   public static Frustum frustum = new Frustum();
   public static int scaledHeight;
   public static FloatBuffer texEnvColorBuffer = BufferUtils.createFloatBuffer(4);
   public static int lightBackgroundColor = new Color(0, 0, 0, 90).getRGB();
   public static IntBuffer viewportBuffer = GLAllocation.createDirectIntBuffer(16);
   public static int darkBackgroundColor = new Color(0, 0, 0, 125).getRGB();
   public static FloatBuffer modelViewBuffer = GLAllocation.createDirectFloatBuffer(16);
   public static FloatBuffer projectionBuffer = GLAllocation.createDirectFloatBuffer(16);
   public static FloatBuffer screenCoordsBuffer = GLAllocation.createDirectFloatBuffer(3);
   public static int scaledWidth;
   public static int scaleFactor;

   public static int clampAlpha(int var0) {
      if (var0 <= 255) {
         return var0 >= 4 ? var0 : 4;
      } else {
         return 255;
      }
   }

   public static void drawBlockBox(
      int var0, int var1, int var2, float var3, float var4, float var5, float var6, float var7, float var8, int var9, boolean var10, boolean var11
   ) {
      RenderHelper.drawBox3D(var0, var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11);
   }

   static boolean isBoundingBoxInFrustum(AxisAlignedBB var0) {
      Entity var1 = mc.getRenderViewEntity();
      if (var1 == null) {
         return false;
      }

      frustum.setPosition(var1.posX, var1.posY, var1.posZ);
      return frustum.isBoundingBoxInFrustum(var0);
   }

   public static void setupOverlayRendering() {
      mc.entityRenderer.setupOverlayRendering();
   }

   public static void drawText(String var0, String var1, int var2, int var3, boolean var4, boolean var5, boolean var6, boolean var7, FontRenderer var8) {
      if (!var0.isEmpty()) {
         String[] var9 = var1 != null ? var0.split(var1) : null;
         if (var5) {
            int var10 = 5;
            int var11 = 0;
            if (var1 != null) {
               for (String var15 : var9) {
                  int var16 = var8.getStringWidth(var15);
                  if (var16 > var11) {
                     var11 = var16;
                  }
               }
            } else {
               var11 = var8.getStringWidth(var0);
            }

            int var25 = var11 + var10;
            int var28 = var1 == null ? 1 : var9.length;
            int var31 = var2 - var10;
            int var33 = var3 - var10;
            int var35 = var2 + var25;
            int var17 = var3 + var28 * (var8.FONT_HEIGHT + 5) - 6 + var10;
            Gui.drawRect(var31, var33, var35, var17, darkBackgroundColor);
            if (var6) {
               Gui.drawRect(var31 - 1, var33 - 1, var35 + 1, var33, -1);
               Gui.drawRect(var31 - 1, var17, var35 + 1, var17 + 1, -1);
               Gui.drawRect(var31 - 1, var33, var31, var17, -1);
               Gui.drawRect(var35, var33, var35 + 1, var17, -1);
            }
         }

         if (!var7) {
            if (var1 != null) {
               int var21 = var3;

               for (String var32 : var9) {
                  var8.drawString(var32, var2, var21, -1, var4);
                  var21 += var8.FONT_HEIGHT + 5;
               }
            } else {
               var8.drawString(var0, var2, var3, -1, var4);
            }
         } else {
            int var22 = var2;
            int var24 = var3;
            int var27 = 0;
            long var30 = 0L;
            long var34 = 0L;
            long var36 = 3L;

            for (int var19 = 0; var19 < var0.length(); var19++) {
               char var20 = var0.charAt(var19);
               if (var1 != null && var20 == var1.charAt(0)) {
                  var27++;
                  var22 = var2;
                  var24 += var8.FONT_HEIGHT + 5;
                  var30 = var34 * var27;
               } else {
                  var8.drawString(String.valueOf(var20), var22, var24, ClientUtils.getRainbowColor(var36, var30), var4);
                  var22 += var8.getCharWidth(var20);
                  if (var20 != ' ') {
                     var30 -= 90L;
                  }
               }
            }
         }
      }
   }

   public static void setupCameraTransform(float var0) {
      try {
         ReflectionMethod.setupCameraTransform.get().invoke(mc.entityRenderer, var0, 0);
      } catch (InvocationTargetException | IllegalAccessException var2) {
      }
   }

   public static void drawBlockBoxAtPosWithHeight(BlockPos var0, float var1, int var2, boolean var3, boolean var4) {
      drawBlockBoxAtCoords(var0.getX(), var0.getY(), var0.getZ(), var1, var2, var3, var4);
   }

   public static void drawCircle2D(double var0, double var2, double var4, int var6, int var7) {
      if (var6 >= 3) {
         float var8 = (var7 >> 24 & 0xFF) / 255.0F;
         float var9 = (var7 >> 16 & 0xFF) / 255.0F;
         float var10 = (var7 >> 8 & 0xFF) / 255.0F;
         float var11 = (var7 & 0xFF) / 255.0F;
         Tessellator var12 = Tessellator.getInstance();
         WorldRenderer var13 = var12.getWorldRenderer();
         GlStateManager.enableBlend();
         GlStateManager.disableTexture2D();
         GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
         GL11.glColor4f(var9, var10, var11, var8);
         double var14 = Math.toRadians(180.0);
         var13.begin(6, DefaultVertexFormats.POSITION);

         for (int var16 = 0; var16 < var6; var16++) {
            double var17 = (Math.PI * 2) * var16 / var6 + var14;
            var13.pos(var0 + Math.sin(var17) * var4, var2 + Math.cos(var17) * var4, 0.0).endVertex();
         }

         var12.draw();
         GlStateManager.enableTexture2D();
         GlStateManager.disableBlend();
      }
   }

   public static void drawLineToEntity(Entity var0, float var1, int var2) {
      if (var0 != null) {
         float var3 = ClientUtils.getTimer().renderPartialTicks;
         double var4 = var0.lastTickPosX + (var0.posX - var0.lastTickPosX) * var3 - mc.getRenderManager().viewerPosX;
         double var6 = var0.getEyeHeight() - 0.4 + var0.lastTickPosY + (var0.posY - var0.lastTickPosY) * var3 - mc.getRenderManager().viewerPosY;
         double var8 = var0.lastTickPosZ + (var0.posZ - var0.lastTickPosZ) * var3 - mc.getRenderManager().viewerPosZ;
         float var10 = (var2 >> 24 & 0xFF) / 255.0F;
         float var11 = (var2 >> 16 & 0xFF) / 255.0F;
         float var12 = (var2 >> 8 & 0xFF) / 255.0F;
         float var13 = (var2 & 0xFF) / 255.0F;
         GL11.glPushMatrix();
         GL11.glEnable(3042);
         GL11.glEnable(2848);
         GL11.glDisable(2929);
         GL11.glDisable(3553);
         GL11.glBlendFunc(770, 771);
         GL11.glLineWidth(var1);
         GlStateManager.color(var11, var12, var13, var10);
         GL11.glBegin(2);
         GL11.glVertex3d(0.0 - mc.thePlayer.posX, mc.thePlayer.getEyeHeight(), 0.0);
         GL11.glVertex3d(var4, var6, var8);
         GL11.glEnd();
         GL11.glEnable(3553);
         GL11.glEnable(2929);
         GL11.glDisable(2848);
         GL11.glDisable(3042);
         GL11.glPopMatrix();
      }
   }

   public static void drawBlockBoxAtCoords(int var0, int var1, int var2, float var3, int var4, boolean var5, boolean var6) {
      drawBlockBox(var0, var1, var2, 0.0F, 0.0F, 0.0F, 1.0F, var3, 1.0F, var4, var5, var6);
   }

   public static void drawSpeedHud(boolean var0, boolean var1) {
      ScaledResolution var2 = new ScaledResolution(mc);
      String var3 = "";
      int var4 = -1;
      if (var0) {
         double var5 = ClientUtils.getEntityBps((Entity)(Freecam.cameraEntity == null ? mc.thePlayer : Freecam.cameraEntity), 2);
         if (!(var5 < 10.0)) {
            if (!(var5 < 30.0)) {
               if (!(var5 < 60.0)) {
                  if (!(var5 < 160.0)) {
                     var4 = Color.black.getRGB();
                  } else {
                     var4 = Color.red.getRGB();
                  }
               } else {
                  var4 = Color.orange.getRGB();
               }
            } else {
               var4 = Color.yellow.getRGB();
            }
         } else {
            var4 = Color.green.getRGB();
         }

         var3 = var3 + var5 + "bps";
      }

      if (var1) {
         double var7 = ClientUtils.getHorizontalSpeed();
         if (!var3.isEmpty()) {
            var3 = var3 + " ";
         }

         var3 = var3 + ClientUtils.round(var7, 3);
      }

      int var8 = var2.getScaledWidth() / 2 - mc.fontRendererObj.getStringWidth(var3) / 2;
      int var6 = var2.getScaledHeight() / 2 + 15;
      mc.fontRendererObj.drawString(var3, var8, var6, var4, false);
   }

   public static boolean isEntityInFrustum(Entity var0) {
      return isBoundingBoxInFrustum(var0.getEntityBoundingBox());
   }

   public static int getEntityTeamColor(EntityLivingBase var0) {
      int var1 = 16777215;
      if (var0 instanceof EntityPlayer) {
         ScorePlayerTeam var2 = (ScorePlayerTeam)var0.getTeam();
         if (var2 != null) {
            String var3 = FontRenderer.getFormatFromString(var2.getColorPrefix());
            if (var3.length() >= 2) {
               var1 = mc.fontRendererObj.getColorCode(var3.charAt(1));
            }
         }
      }

      return 0xFF000000 | var1 & 16777215;
   }

   public static void drawFilledBox(AxisAlignedBB var0, float var1, float var2, float var3, float var4) {
      RenderHelper.drawFilledBox(var0, var1, var2, var3, var4);
   }

   public static void drawCircle3D(double var0, double var2, double var4, double var6, int var8, double var9, int var11, boolean var12) {
      if (var8 >= 3) {
         float var13 = (var11 >> 24 & 0xFF) / 255.0F;
         float var14 = (var11 >> 16 & 0xFF) / 255.0F;
         float var15 = (var11 >> 8 & 0xFF) / 255.0F;
         float var16 = (var11 & 0xFF) / 255.0F;
         mc.entityRenderer.disableLightmap();
         GL11.glDisable(3553);
         GL11.glEnable(3042);
         GL11.glBlendFunc(770, 771);
         GL11.glDisable(2929);
         GL11.glEnable(2848);
         GL11.glDepthMask(false);
         GL11.glLineWidth((float)var9);
         if (!var12) {
            GL11.glColor4f(var14, var15, var16, var13);
         }

         GL11.glBegin(1);
         long var17 = 0L;
         long var19 = 15000L / var8;
         long var21 = var19 / 2L;

         for (int var23 = 0; var23 < var8 * 2; var23++) {
            if (var12) {
               if (var23 % 2 != 0) {
                  if (var23 == 47) {
                     var17 = var21;
                  }

                  var17 += var19;
               }

               int var24 = ClientUtils.getRainbowColor(2L, var17);
               float var25 = (var24 >> 16 & 0xFF) / 255.0F;
               float var26 = (var24 >> 8 & 0xFF) / 255.0F;
               float var27 = (var24 & 0xFF) / 255.0F;
               GL11.glColor3f(var25, var26, var27);
            }

            double var28 = (Math.PI * 2) * var23 / var8 + Math.toRadians(180.0);
            GL11.glVertex3d(var0 + Math.cos(var28) * var6, var2, var4 + Math.sin(var28) * var6);
         }

         GL11.glEnd();
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GL11.glDepthMask(true);
         GL11.glDisable(2848);
         GL11.glEnable(2929);
         GL11.glDisable(3042);
         GL11.glEnable(3553);
         mc.entityRenderer.enableLightmap();
      }
   }

   public static void drawGradientRect(float var0, float var1, float var2, float var3, int var4, int var5) {
      if (var0 < var2) {
         float var6 = var0;
         var0 = var2;
         var2 = var6;
      }

      if (var1 < var3) {
         float var16 = var1;
         var1 = var3;
         var3 = var16;
      }

      float var17 = (var4 >> 24 & 0xFF) / 255.0F;
      float var7 = (var4 >> 16 & 0xFF) / 255.0F;
      float var8 = (var4 >> 8 & 0xFF) / 255.0F;
      float var9 = (var4 & 0xFF) / 255.0F;
      float var10 = (var5 >> 24 & 0xFF) / 255.0F;
      float var11 = (var5 >> 16 & 0xFF) / 255.0F;
      float var12 = (var5 >> 8 & 0xFF) / 255.0F;
      float var13 = (var5 & 0xFF) / 255.0F;
      GlStateManager.disableTexture2D();
      GlStateManager.enableBlend();
      GlStateManager.disableAlpha();
      GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
      GlStateManager.shadeModel(7425);
      Tessellator var14 = Tessellator.getInstance();
      WorldRenderer var15 = var14.getWorldRenderer();
      var15.begin(7, DefaultVertexFormats.POSITION_COLOR);
      var15.pos(var2, var1, 0.0).color(var7, var8, var9, var17).endVertex();
      var15.pos(var0, var1, 0.0).color(var7, var8, var9, var17).endVertex();
      var15.pos(var0, var3, 0.0).color(var11, var12, var13, var10).endVertex();
      var15.pos(var2, var3, 0.0).color(var11, var12, var13, var10).endVertex();
      var14.draw();
      GlStateManager.shadeModel(7424);
      GlStateManager.disableBlend();
      GlStateManager.enableAlpha();
      GlStateManager.enableTexture2D();
   }

   public static void setTextureEnvColor(int var0) {
      texEnvColorBuffer.put(0, (var0 >> 16 & 0xFF) / 255.0F);
      texEnvColorBuffer.put(1, (var0 >> 8 & 0xFF) / 255.0F);
      texEnvColorBuffer.put(2, (var0 & 0xFF) / 255.0F);
      texEnvColorBuffer.put(3, (var0 >> 24 & 0xFF) / 255.0F);
      GL11.glTexEnv(8960, 8705, texEnvColorBuffer);
      GL11.glTexEnvi(8960, 8704, 34160);
      GL11.glTexEnvi(8960, 34161, 7681);
      GL11.glTexEnvi(8960, 34176, 34166);
      GL11.glTexEnvi(8960, 34192, 768);
      GL11.glTexEnvi(8960, 34162, 7681);
      GL11.glTexEnvi(8960, 34184, 5890);
      GL11.glTexEnvi(8960, 34200, 770);
   }

   public static void drawItemStack(ItemStack var0, float var1, float var2) {
      RenderHelper.renderItem(var0, var1, var2);
   }

   public static boolean shouldRenderEntity(EntityLivingBase var0, ButtonSetting var1) {
      if (var0.deathTime == 0) {
         return !var1.getValue() && var0.isInvisible() ? false : isEntityInFrustum(var0) && !AntiBot.isBotEntity(var0);
      } else {
         return false;
      }
   }

   public static void drawBackgroundRect(int var0, int var1, int var2) {
      int var3 = var2 != -1 ? var2 : darkBackgroundColor;
      Gui.drawRect(0, 0, var0, var1, var3);
   }

   public static void drawEntityESP(Entity var0, int var1, int var2, float var3) {
      if (var0 instanceof EntityLivingBase) {
         double var4 = var0.lastTickPosX + (var0.posX - var0.lastTickPosX) * var3 - mc.getRenderManager().viewerPosX;
         double var6 = var0.lastTickPosY + (var0.posY - var0.lastTickPosY) * var3 - mc.getRenderManager().viewerPosY;
         double var8 = var0.lastTickPosZ + (var0.posZ - var0.lastTickPosZ) * var3 - mc.getRenderManager().viewerPosZ;
         GlStateManager.pushMatrix();
         if (var1 != 3) {
            if (var1 != 4) {
               if (var1 != 6) {
                  if (var2 == 0) {
                     var2 = ClientUtils.getRainbowColor(2L, 0L);
                  }

                  float var10 = (var2 >> 24 & 0xFF) / 255.0F;
                  float var11 = (var2 >> 16 & 0xFF) / 255.0F;
                  float var12 = (var2 >> 8 & 0xFF) / 255.0F;
                  float var13 = (var2 & 0xFF) / 255.0F;
                  if (var1 != 5) {
                     AxisAlignedBB var14 = var0.getEntityBoundingBox().expand(0.1, 0.1, 0.1);
                     AxisAlignedBB var15 = new AxisAlignedBB(
                        var14.minX - var0.posX + var4,
                        var14.minY - var0.posY + var6,
                        var14.minZ - var0.posZ + var8,
                        var14.maxX - var0.posX + var4,
                        var14.maxY - var0.posY + var6,
                        var14.maxZ - var0.posZ + var8
                     );
                     GL11.glBlendFunc(770, 771);
                     GL11.glEnable(3042);
                     GL11.glDisable(3553);
                     GL11.glDisable(2929);
                     GL11.glDepthMask(false);
                     GL11.glLineWidth(2.0F);
                     GL11.glColor4f(var11, var12, var13, var10);
                     if (var1 != 1) {
                        if (var1 == 2) {
                           drawFilledBoxDefaultAlpha(var15, var11, var12, var13);
                        }
                     } else {
                        RenderGlobal.drawSelectionBoundingBox(var15);
                     }

                     GL11.glEnable(3553);
                     GL11.glEnable(2929);
                     GL11.glDepthMask(true);
                     GL11.glDisable(3042);
                  } else {
                     GL11.glTranslated(var4, var6 - 0.2, var8);
                     GL11.glRotated(-mc.getRenderManager().playerViewY, 0.0, 1.0, 0.0);
                     GlStateManager.disableDepth();
                     GL11.glScalef(0.03F, 0.03F, 0.03F);
                     int var21 = 95;
                     drawCircle2D(0.0, var21, 10.0, 3, Color.black.getRGB());

                     for (int var22 = 0; var22 < 6; var22++) {
                        drawCircle2D(0.0, var21 + (10 - var22), 3.0, 4, Color.black.getRGB());
                     }

                     for (int var23 = 0; var23 < 7; var23++) {
                        drawCircle2D(0.0, var21 + (10 - var23), 2.0, 4, var2);
                     }

                     drawCircle2D(0.0, var21, 8.0, 3, var2);
                     GlStateManager.enableDepth();
                  }
               } else {
                  drawCircle3D(var4, var6, var8, 0.7, 45, 1.5, var2, var2 == 0);
               }
            } else {
               RenderHelper.drawHealthBar((EntityLivingBase)var0, var4, var6, var8);
            }
         } else {
            GL11.glTranslated(var4, var6 - 0.2, var8);
            GL11.glRotated(-mc.getRenderManager().playerViewY, 0.0, 1.0, 0.0);
            GlStateManager.disableDepth();
            GL11.glScalef(0.03F, 0.03F, 0.03F);
            int var16 = Color.black.getRGB();
            float var17 = 0.5F;
            RenderHelper.drawRect(-20.0F - var17, 75.0F, 20.0F + var17, 75.0F + var17, var16);
            RenderHelper.drawRect(-20.0F - var17, -1.0F - var17, 20.0F + var17, -1.0F, var16);
            RenderHelper.drawRect(-20.0F - var17, -1.0F, -20.0F, 75.0F, var16);
            RenderHelper.drawRect(20.0F + var17, -1.0F, 20.0F, 75.0F, var16);
            var17 = 1.5F;
            if (var2 != 0) {
               RenderHelper.drawRect(-20.0F, 75.0F, 20.0F, 75.0F - var17, var2);
               RenderHelper.drawRect(-20.0F, -1.0F, 20.0F, -1.0F + var17, var2);
               RenderHelper.drawRect(-20.0F, -1.0F + var17, -20.0F + var17, 75.0F - var17, var2);
               RenderHelper.drawRect(20.0F, -1.0F + var17, 20.0F - var17, 75.0F - var17, var2);
            } else {
               int var19 = ClientUtils.getRainbowColor(2L, 0L);
               int var20 = ClientUtils.getRainbowColor(2L, 1000L);
               drawGradientRect(-20.0F, -1.0F + var17, -20.0F + var17, 75.0F - var17, var19, var20);
               drawGradientRect(20.0F, -1.0F + var17, 20.0F - var17, 75.0F - var17, var19, var20);
               RenderHelper.drawRect(-20.0F, 75.0F, 20.0F, 75.0F - var17, var19);
               RenderHelper.drawRect(-20.0F, -1.0F, 20.0F, -1.0F + var17, var20);
            }

            GlStateManager.enableDepth();
         }

         GlStateManager.popMatrix();
      }
   }

   public static String getLoadingDots(long var0) {
      String var2 = "";
      int var3 = (int)(System.currentTimeMillis() / var0 % 4L);

      for (int var4 = 0; var4 < var3; var4++) {
         var2 = var2 + ".";
      }

      return var2;
   }

   public static void drawChromaString(String var0, char var1, int var2, int var3, long var4, long var6, boolean var8, FontRenderer var9) {
      int var10 = var2;
      int var11 = 0;
      long var12 = 0L;

      for (int var14 = 0; var14 < var0.length(); var14++) {
         char var15 = var0.charAt(var14);
         if (var15 != var1) {
            var9.drawString(String.valueOf(var15), var2, var3, ClientUtils.getRainbowColor(var4, var12), var8);
            var2 += var9.getCharWidth(var15);
            if (var15 != ' ') {
               var12 -= 90L;
            }
         } else {
            var11++;
            var2 = var10;
            var3 += var9.FONT_HEIGHT + 5;
            var12 = var6 * var11;
         }
      }
   }

   public static void resetTextureEnv() {
      GL11.glTexEnvi(8960, 8704, 8448);
      GL11.glTexEnvi(8960, 34161, 8448);
      GL11.glTexEnvi(8960, 34162, 8448);
      GL11.glTexEnvi(8960, 34176, 5890);
      GL11.glTexEnvi(8960, 34184, 5890);
      GL11.glTexEnvi(8960, 34192, 768);
      GL11.glTexEnvi(8960, 34200, 770);
   }

   public static Vec3 worldToScreen(double var0, double var2, double var4, int var6, float var7) {
      if (!ReflectionManager.reflectionError) {
         var0 -= mc.getRenderManager().viewerPosX;
         var2 -= mc.getRenderManager().viewerPosY;
         var4 -= mc.getRenderManager().viewerPosZ;
         setupCameraTransform(var7);
         GL11.glGetFloat(2982, projectionBuffer);
         GL11.glGetFloat(2983, modelViewBuffer);
         GL11.glGetInteger(2978, viewportBuffer);
         if (GLU.gluProject((float)var0, (float)var2, (float)var4, projectionBuffer, modelViewBuffer, viewportBuffer, screenCoordsBuffer)) {
            Vec3 var8 = new Vec3(screenCoordsBuffer.get(0) / var6, (Display.getHeight() - screenCoordsBuffer.get(1)) / var6, screenCoordsBuffer.get(2));
            setupOverlayRendering();
            return var8;
         }

         setupOverlayRendering();
      }

      return null;
   }

   public static float getCameraYaw() {
      return (float)Math.atan2(ActiveRenderInfo.getRotationZ(), ActiveRenderInfo.getRotationX());
   }

   public static void drawFilledBoxDefaultAlpha(AxisAlignedBB var0, float var1, float var2, float var3) {
      drawFilledBox(var0, var1, var2, var3, 0.25F);
   }

   public static int getHealthColor(double var0) {
      return !(var0 < 0.3) ? (!(var0 < 0.5) ? (!(var0 < 0.7) ? Color.green.getRGB() : Color.yellow.getRGB()) : Color.orange.getRGB()) : Color.red.getRGB();
   }

   public static void drawBlockBoxAtPos(BlockPos var0, int var1, boolean var2, boolean var3) {
      drawBlockBoxAtCoords(var0.getX(), var0.getY(), var0.getZ(), 1.0F, var1, var2, var3);
   }

   public static void drawLineToBlockPos(BlockPos var0, int var1, float var2) {
      if (var0 != null) {
         float var3 = ClientUtils.getTimer().renderPartialTicks;
         double var4 = var0.getX() * var3 - mc.getRenderManager().viewerPosX;
         double var6 = var0.getY() * var3 - mc.getRenderManager().viewerPosY;
         double var8 = var0.getZ() * var3 - mc.getRenderManager().viewerPosZ;
         float var10 = (var1 >> 24 & 0xFF) / 255.0F;
         float var11 = (var1 >> 16 & 0xFF) / 255.0F;
         float var12 = (var1 >> 8 & 0xFF) / 255.0F;
         float var13 = (var1 & 0xFF) / 255.0F;
         GL11.glPushMatrix();
         GL11.glEnable(3042);
         GL11.glEnable(2848);
         GL11.glDisable(2929);
         GL11.glDisable(3553);
         GL11.glBlendFunc(770, 771);
         GL11.glEnable(3042);
         GL11.glLineWidth(var2);
         GL11.glColor4f(var11, var12, var13, var10);
         GL11.glBegin(2);
         GL11.glVertex3d(0.0, mc.thePlayer.getEyeHeight(), 0.0);
         GL11.glVertex3d(var4, var6, var8);
         GL11.glEnd();
         GL11.glDisable(3042);
         GL11.glEnable(3553);
         GL11.glEnable(2929);
         GL11.glDisable(2848);
         GL11.glDisable(3042);
         GL11.glPopMatrix();
      }
   }

   public static float getCameraPitch() {
      return (float)Math.acos(ActiveRenderInfo.getRotationXZ());
   }

   public static void updateScaledResolution() {
      ScaledResolution var0 = new ScaledResolution(mc);
      scaledWidth = var0.getScaledWidth();
      scaledHeight = var0.getScaledHeight();
      scaleFactor = var0.getScaleFactor();
   }

   public static void drawBlockBoxWithBounds(
      BlockPos var0, float var1, float var2, float var3, float var4, float var5, float var6, int var7, boolean var8, boolean var9
   ) {
      drawBlockBox(var0.getX(), var0.getY(), var0.getZ(), var1, var2, var3, var4, var5, var6, var7, var8, var9);
   }

   public static void drawEntityBox(EntityLivingBase var0, int var1, float var2) {
      GlStateManager.pushMatrix();
      double var3 = var0.lastTickPosX + (var0.posX - var0.lastTickPosX) * var2 - mc.getRenderManager().viewerPosX;
      double var5 = var0.lastTickPosY + (var0.posY - var0.lastTickPosY) * var2 - mc.getRenderManager().viewerPosY;
      double var7 = var0.lastTickPosZ + (var0.posZ - var0.lastTickPosZ) * var2 - mc.getRenderManager().viewerPosZ;
      AxisAlignedBB var9 = var0.getEntityBoundingBox().expand(0.1, 0.1, 0.1);
      AxisAlignedBB var10 = new AxisAlignedBB(
         var9.minX - var0.posX + var3,
         var9.minY - var0.posY + var5,
         var9.minZ - var0.posZ + var7,
         var9.maxX - var0.posX + var3,
         var9.maxY - var0.posY + var5,
         var9.maxZ - var0.posZ + var7
      );
      GL11.glBlendFunc(770, 771);
      GL11.glEnable(3042);
      GL11.glDisable(3553);
      GL11.glDisable(2929);
      GL11.glDepthMask(false);
      float var11 = (var1 >> 24 & 0xFF) / 255.0F;
      float var12 = (var1 >> 16 & 0xFF) / 255.0F;
      float var13 = (var1 >> 8 & 0xFF) / 255.0F;
      float var14 = (var1 & 0xFF) / 255.0F;
      drawFilledBox(var10, var12, var13, var14, var11);
      GL11.glEnable(3553);
      GL11.glEnable(2929);
      GL11.glDepthMask(true);
      GL11.glDisable(3042);
      GlStateManager.popMatrix();
   }

   public static int withAlpha(int var0, int var1) {
      return var0 & 16777215 | var1 << 24;
   }
}
