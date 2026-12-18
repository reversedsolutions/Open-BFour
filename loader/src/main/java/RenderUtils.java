import java.awt.Color;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import org.lwjgl.opengl.GL11;

public class RenderUtils {
   public static Minecraft mc = Minecraft.getMinecraft();
   public static boolean overlayStateFlag = false;

   public static void drawEntityRing(double var0, double var2, double var4, double var6, int var8, float var9, int var10, boolean var11) {
      float var12 = (var10 >> 24 & 0xFF) / 255.0F;
      float var13 = (var10 >> 16 & 0xFF) / 255.0F;
      float var14 = (var10 >> 8 & 0xFF) / 255.0F;
      float var15 = (var10 & 0xFF) / 255.0F;
      Minecraft.getMinecraft().entityRenderer.disableLightmap();
      GL11.glDisable(3553);
      GL11.glEnable(3042);
      GL11.glBlendFunc(770, 771);
      GL11.glDisable(2929);
      GL11.glEnable(2848);
      GL11.glDepthMask(false);
      GL11.glLineWidth(var9);
      if (!var11) {
         GL11.glColor4f(var13, var14, var15, var12);
      }

      GL11.glBegin(1);
      long var16 = 0L;
      long var18 = 15000L / var8;
      long var20 = var18 / 2L;

      for (int var22 = 0; var22 < var8 * 2; var22++) {
         if (var11) {
            if (var22 % 2 != 0) {
               if (var22 == 47) {
                  var16 = var20;
               }

               var16 += var18;
            }

            int var23 = ClientUtils.rainbowColorWithOffset(2L, var16);
            float var24 = (var23 >> 16 & 0xFF) / 255.0F;
            float var25 = (var23 >> 8 & 0xFF) / 255.0F;
            float var26 = (var23 & 0xFF) / 255.0F;
            GL11.glColor3f(var24, var25, var26);
         }

         double var27 = (Math.PI * 2) * var22 / var8 + Math.toRadians(180.0);
         GL11.glVertex3d(var0 + Math.cos(var27) * var6, var2, var4 + Math.sin(var27) * var6);
      }

      GL11.glEnd();
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glDepthMask(true);
      GL11.glDisable(2848);
      GL11.glEnable(2929);
      GL11.glDisable(3042);
      GL11.glEnable(3553);
      Minecraft.getMinecraft().entityRenderer.enableLightmap();
   }

   public static void drawFilledBoundingBox(AxisAlignedBB var0, float var1, float var2, float var3) {
      float var4 = 0.25F;
      Tessellator var5 = Tessellator.getInstance();
      WorldRenderer var6 = var5.getWorldRenderer();
      var6.begin(7, DefaultVertexFormats.POSITION_COLOR);
      var6.pos(var0.minX, var0.minY, var0.minZ).color(var1, var2, var3, var4).endVertex();
      var6.pos(var0.minX, var0.maxY, var0.minZ).color(var1, var2, var3, var4).endVertex();
      var6.pos(var0.maxX, var0.minY, var0.minZ).color(var1, var2, var3, var4).endVertex();
      var6.pos(var0.maxX, var0.maxY, var0.minZ).color(var1, var2, var3, var4).endVertex();
      var6.pos(var0.maxX, var0.minY, var0.maxZ).color(var1, var2, var3, var4).endVertex();
      var6.pos(var0.maxX, var0.maxY, var0.maxZ).color(var1, var2, var3, var4).endVertex();
      var6.pos(var0.minX, var0.minY, var0.maxZ).color(var1, var2, var3, var4).endVertex();
      var6.pos(var0.minX, var0.maxY, var0.maxZ).color(var1, var2, var3, var4).endVertex();
      var5.draw();
      var6.begin(7, DefaultVertexFormats.POSITION_COLOR);
      var6.pos(var0.maxX, var0.maxY, var0.minZ).color(var1, var2, var3, var4).endVertex();
      var6.pos(var0.maxX, var0.minY, var0.minZ).color(var1, var2, var3, var4).endVertex();
      var6.pos(var0.minX, var0.maxY, var0.minZ).color(var1, var2, var3, var4).endVertex();
      var6.pos(var0.minX, var0.minY, var0.minZ).color(var1, var2, var3, var4).endVertex();
      var6.pos(var0.minX, var0.maxY, var0.maxZ).color(var1, var2, var3, var4).endVertex();
      var6.pos(var0.minX, var0.minY, var0.maxZ).color(var1, var2, var3, var4).endVertex();
      var6.pos(var0.maxX, var0.maxY, var0.maxZ).color(var1, var2, var3, var4).endVertex();
      var6.pos(var0.maxX, var0.minY, var0.maxZ).color(var1, var2, var3, var4).endVertex();
      var5.draw();
      var6.begin(7, DefaultVertexFormats.POSITION_COLOR);
      var6.pos(var0.minX, var0.maxY, var0.minZ).color(var1, var2, var3, var4).endVertex();
      var6.pos(var0.maxX, var0.maxY, var0.minZ).color(var1, var2, var3, var4).endVertex();
      var6.pos(var0.maxX, var0.maxY, var0.maxZ).color(var1, var2, var3, var4).endVertex();
      var6.pos(var0.minX, var0.maxY, var0.maxZ).color(var1, var2, var3, var4).endVertex();
      var6.pos(var0.minX, var0.maxY, var0.minZ).color(var1, var2, var3, var4).endVertex();
      var6.pos(var0.minX, var0.maxY, var0.maxZ).color(var1, var2, var3, var4).endVertex();
      var6.pos(var0.maxX, var0.maxY, var0.maxZ).color(var1, var2, var3, var4).endVertex();
      var6.pos(var0.maxX, var0.maxY, var0.minZ).color(var1, var2, var3, var4).endVertex();
      var5.draw();
      var6.begin(7, DefaultVertexFormats.POSITION_COLOR);
      var6.pos(var0.minX, var0.minY, var0.minZ).color(var1, var2, var3, var4).endVertex();
      var6.pos(var0.maxX, var0.minY, var0.minZ).color(var1, var2, var3, var4).endVertex();
      var6.pos(var0.maxX, var0.minY, var0.maxZ).color(var1, var2, var3, var4).endVertex();
      var6.pos(var0.minX, var0.minY, var0.maxZ).color(var1, var2, var3, var4).endVertex();
      var6.pos(var0.minX, var0.minY, var0.minZ).color(var1, var2, var3, var4).endVertex();
      var6.pos(var0.minX, var0.minY, var0.maxZ).color(var1, var2, var3, var4).endVertex();
      var6.pos(var0.maxX, var0.minY, var0.maxZ).color(var1, var2, var3, var4).endVertex();
      var6.pos(var0.maxX, var0.minY, var0.minZ).color(var1, var2, var3, var4).endVertex();
      var5.draw();
      var6.begin(7, DefaultVertexFormats.POSITION_COLOR);
      var6.pos(var0.minX, var0.minY, var0.minZ).color(var1, var2, var3, var4).endVertex();
      var6.pos(var0.minX, var0.maxY, var0.minZ).color(var1, var2, var3, var4).endVertex();
      var6.pos(var0.minX, var0.minY, var0.maxZ).color(var1, var2, var3, var4).endVertex();
      var6.pos(var0.minX, var0.maxY, var0.maxZ).color(var1, var2, var3, var4).endVertex();
      var6.pos(var0.maxX, var0.minY, var0.maxZ).color(var1, var2, var3, var4).endVertex();
      var6.pos(var0.maxX, var0.maxY, var0.maxZ).color(var1, var2, var3, var4).endVertex();
      var6.pos(var0.maxX, var0.minY, var0.minZ).color(var1, var2, var3, var4).endVertex();
      var6.pos(var0.maxX, var0.maxY, var0.minZ).color(var1, var2, var3, var4).endVertex();
      var5.draw();
      var6.begin(7, DefaultVertexFormats.POSITION_COLOR);
      var6.pos(var0.minX, var0.maxY, var0.maxZ).color(var1, var2, var3, var4).endVertex();
      var6.pos(var0.minX, var0.minY, var0.maxZ).color(var1, var2, var3, var4).endVertex();
      var6.pos(var0.minX, var0.maxY, var0.minZ).color(var1, var2, var3, var4).endVertex();
      var6.pos(var0.minX, var0.minY, var0.minZ).color(var1, var2, var3, var4).endVertex();
      var6.pos(var0.maxX, var0.maxY, var0.minZ).color(var1, var2, var3, var4).endVertex();
      var6.pos(var0.maxX, var0.minY, var0.minZ).color(var1, var2, var3, var4).endVertex();
      var6.pos(var0.maxX, var0.maxY, var0.maxZ).color(var1, var2, var3, var4).endVertex();
      var6.pos(var0.maxX, var0.minY, var0.maxZ).color(var1, var2, var3, var4).endVertex();
      var5.draw();
   }

   public static void drawTracerLine(Entity var0, int var1, float var2) {
      if (var0 != null) {
         double var3 = var0.lastTickPosX
            + (var0.posX - var0.lastTickPosX) * ClientUtils.getTimer().renderPartialTicks
            - Minecraft.getMinecraft().getRenderManager().viewerPosX;
         double var5 = var0.getEyeHeight()
            + var0.lastTickPosY
            + (var0.posY - var0.lastTickPosY) * ClientUtils.getTimer().renderPartialTicks
            - Minecraft.getMinecraft().getRenderManager().viewerPosY;
         double var7 = var0.lastTickPosZ
            + (var0.posZ - var0.lastTickPosZ) * ClientUtils.getTimer().renderPartialTicks
            - Minecraft.getMinecraft().getRenderManager().viewerPosZ;
         float var9 = (var1 >> 24 & 0xFF) / 255.0F;
         float var10 = (var1 >> 16 & 0xFF) / 255.0F;
         float var11 = (var1 >> 8 & 0xFF) / 255.0F;
         float var12 = (var1 & 0xFF) / 255.0F;
         GL11.glPushMatrix();
         GL11.glEnable(3042);
         GL11.glEnable(2848);
         GL11.glDisable(2929);
         GL11.glDisable(3553);
         GL11.glBlendFunc(770, 771);
         GL11.glEnable(3042);
         GL11.glLineWidth(var2);
         GL11.glColor4f(var10, var11, var12, var9);
         GL11.glBegin(2);
         GL11.glVertex3d(0.0, Minecraft.getMinecraft().thePlayer.getEyeHeight(), 0.0);
         GL11.glVertex3d(var3, var5, var7);
         GL11.glEnd();
         GL11.glDisable(3042);
         GL11.glEnable(3553);
         GL11.glEnable(2929);
         GL11.glDisable(2848);
         GL11.glDisable(3042);
         GL11.glPopMatrix();
      }
   }

   public static void drawBlockOutline(BlockPos var0, int var1, boolean var2) {
      if (var0 != null) {
         double var3 = var0.getX() - Minecraft.getMinecraft().getRenderManager().viewerPosX;
         double var5 = var0.getY() - Minecraft.getMinecraft().getRenderManager().viewerPosY;
         double var7 = var0.getZ() - Minecraft.getMinecraft().getRenderManager().viewerPosZ;
         GL11.glBlendFunc(770, 771);
         GL11.glEnable(3042);
         GL11.glLineWidth(2.0F);
         GL11.glDisable(3553);
         GL11.glDisable(2929);
         GL11.glDepthMask(false);
         float var9 = (var1 >> 24 & 0xFF) / 255.0F;
         float var10 = (var1 >> 16 & 0xFF) / 255.0F;
         float var11 = (var1 >> 8 & 0xFF) / 255.0F;
         float var12 = (var1 & 0xFF) / 255.0F;
         GL11.glColor4d(var10, var11, var12, var9);
         RenderGlobal.drawSelectionBoundingBox(new AxisAlignedBB(var3, var5, var7, var3 + 1.0, var5 + 1.0, var7 + 1.0));
         if (var2) {
            drawFilledBoundingBox(new AxisAlignedBB(var3, var5, var7, var3 + 1.0, var5 + 1.0, var7 + 1.0), var10, var11, var12);
         }

         GL11.glEnable(3553);
         GL11.glEnable(2929);
         GL11.glDepthMask(true);
         GL11.glDisable(3042);
      }
   }

   public static void drawCircle2D(double var0, double var2, int var4, int var5, int var6) {
      float var7 = (var6 >> 24 & 0xFF) / 255.0F;
      float var8 = (var6 >> 16 & 0xFF) / 255.0F;
      float var9 = (var6 >> 8 & 0xFF) / 255.0F;
      float var10 = (var6 & 0xFF) / 255.0F;
      Tessellator var11 = Tessellator.getInstance();
      WorldRenderer var12 = var11.getWorldRenderer();
      GlStateManager.enableBlend();
      GlStateManager.disableTexture2D();
      GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
      GlStateManager.color(var8, var9, var10, var7);
      var12.begin(6, DefaultVertexFormats.POSITION);

      for (int var13 = 0; var13 < var5; var13++) {
         double var14 = (Math.PI * 2) * var13 / var5 + Math.toRadians(180.0);
         var12.pos(var0 + Math.sin(var14) * var4, var2 + Math.cos(var14) * var4, 0.0).endVertex();
      }

      var11.draw();
      GlStateManager.enableTexture2D();
      GlStateManager.disableBlend();
   }

   public static void drawBackgroundOverlay(int var0, int var1, int var2) {
      int var3 = var2 != -1 ? var2 : -1089466352;
      Gui.drawRect(0, 0, var0, var1, var3);
   }

   public static void drawGradientText(String var0, char var1, int var2, int var3, long var4, long var6, boolean var8, FontRenderer var9) {
      int var10 = var2;
      int var11 = 0;
      long var12 = 0L;

      for (int var14 = 0; var14 < var0.length(); var14++) {
         char var15 = var0.charAt(var14);
         if (var15 != var1) {
            var9.drawString(String.valueOf(var15), var2, var3, ClientUtils.getRainbowColor((int)var4, (int)var12), var8);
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

   public static HudCorner getCornerQuadrant(int var0, int var1, double var2, double var4) {
      int var6 = (int)(var2 / 4.0);
      int var7 = (int)var4;
      HudCorner var8 = null;
      if (var1 < var6) {
         if (var0 < var7) {
            var8 = HudCorner.UPLEFT;
         }

         if (var0 > var7) {
            var8 = HudCorner.UPRIGHT;
         }
      }

      if (var1 > var6) {
         if (var0 < var7) {
            var8 = HudCorner.DOWNLEFT;
         }

         if (var0 > var7) {
            var8 = HudCorner.DOWNRIGHT;
         }
      }

      return var8;
   }

   public static void drawGradientRect(int var0, int var1, int var2, int var3, int var4, int var5) {
      if (var0 < var2) {
         int var6 = var0;
         var0 = var2;
         var2 = var6;
      }

      if (var1 < var3) {
         int var17 = var1;
         var1 = var3;
         var3 = var17;
      }

      float var7 = (var4 >> 24 & 0xFF) / 255.0F;
      float var8 = (var4 >> 16 & 0xFF) / 255.0F;
      float var9 = (var4 >> 8 & 0xFF) / 255.0F;
      float var10 = (var4 & 0xFF) / 255.0F;
      float var11 = (var5 >> 24 & 0xFF) / 255.0F;
      float var12 = (var5 >> 16 & 0xFF) / 255.0F;
      float var13 = (var5 >> 8 & 0xFF) / 255.0F;
      float var14 = (var5 & 0xFF) / 255.0F;
      GlStateManager.disableTexture2D();
      GlStateManager.enableBlend();
      GlStateManager.disableAlpha();
      GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
      GlStateManager.shadeModel(7425);
      Tessellator var15 = Tessellator.getInstance();
      WorldRenderer var16 = var15.getWorldRenderer();
      var16.begin(7, DefaultVertexFormats.POSITION_COLOR);
      var16.pos(var2, var1, 0.0).color(var8, var9, var10, var7).endVertex();
      var16.pos(var0, var1, 0.0).color(var8, var9, var10, var7).endVertex();
      var16.pos(var0, var3, 0.0).color(var12, var13, var14, var11).endVertex();
      var16.pos(var2, var3, 0.0).color(var12, var13, var14, var11).endVertex();
      var15.draw();
      GlStateManager.shadeModel(7424);
      GlStateManager.disableBlend();
      GlStateManager.enableAlpha();
      GlStateManager.enableTexture2D();
   }

   public static void drawEntityEsp(Entity var0, int var1, double var2, double var4, int var6, boolean var7) {
      if (var0 instanceof EntityLivingBase) {
         double var8 = var0.lastTickPosX
            + (var0.posX - var0.lastTickPosX) * ClientUtils.getTimer().renderPartialTicks
            - Minecraft.getMinecraft().getRenderManager().viewerPosX;
         double var10 = var0.lastTickPosY
            + (var0.posY - var0.lastTickPosY) * ClientUtils.getTimer().renderPartialTicks
            - Minecraft.getMinecraft().getRenderManager().viewerPosY;
         double var12 = var0.lastTickPosZ
            + (var0.posZ - var0.lastTickPosZ) * ClientUtils.getTimer().renderPartialTicks
            - Minecraft.getMinecraft().getRenderManager().viewerPosZ;
         float var14 = (float)var2 / 40.0F;
         if (var0 instanceof EntityPlayer && var7 && ((EntityPlayer)var0).hurtTime != 0) {
            var6 = Color.RED.getRGB();
         }

         GlStateManager.pushMatrix();
         if (var1 == 3) {
            GL11.glTranslated(var8, var10 - 0.2, var12);
            GL11.glRotated(-Minecraft.getMinecraft().getRenderManager().playerViewY, 0.0, 1.0, 0.0);
            GlStateManager.disableDepth();
            GL11.glScalef(0.03F + var14, 0.03F + var14, 0.03F + var14);
            int var24 = Color.black.getRGB();
            Gui.drawRect(-20, -1, -26, 75, var24);
            Gui.drawRect(20, -1, 26, 75, var24);
            Gui.drawRect(-20, -1, 21, 5, var24);
            Gui.drawRect(-20, 70, 21, 75, var24);
            if (var6 == 0) {
               int var26 = ClientUtils.rainbowColorWithOffset(2L, 0L);
               int var28 = ClientUtils.rainbowColorWithOffset(2L, 1000L);
               drawGradientRect(-21, 0, -25, 74, var26, var28);
               drawGradientRect(21, 0, 25, 74, var26, var28);
               Gui.drawRect(-21, 0, 21, 4, var28);
               Gui.drawRect(-21, 71, 21, 74, var26);
            } else {
               Gui.drawRect(-21, 0, -25, 74, var6);
               Gui.drawRect(21, 0, 25, 74, var6);
               Gui.drawRect(-21, 0, 24, 4, var6);
               Gui.drawRect(-21, 71, 25, 74, var6);
            }

            GlStateManager.enableDepth();
         } else if (var1 == 4) {
            EntityLivingBase var25 = (EntityLivingBase)var0;
            double var27 = var25.getHealth() / var25.getMaxHealth();
            int var29 = (int)(74.0 * var27);
            int var30 = !(var27 < 0.3)
               ? (!(var27 < 0.5) ? (!(var27 < 0.7) ? Color.green.getRGB() : Color.yellow.getRGB()) : Color.orange.getRGB())
               : Color.red.getRGB();
            GL11.glTranslated(var8, var10 - 0.2, var12);
            GL11.glRotated(-Minecraft.getMinecraft().getRenderManager().playerViewY, 0.0, 1.0, 0.0);
            GlStateManager.disableDepth();
            GL11.glScalef(0.03F + var14, 0.03F + var14, 0.03F + var14);
            int var23 = (int)(21.0 + var4 * 2.0);
            Gui.drawRect(var23, -1, var23 + 5, 75, Color.black.getRGB());
            Gui.drawRect(var23 + 1, var29, var23 + 4, 74, Color.darkGray.getRGB());
            Gui.drawRect(var23 + 1, 0, var23 + 4, var29, var30);
            GlStateManager.enableDepth();
         } else if (var1 == 6) {
            drawEntityRing(var8, var10, var12, 0.699999988079071, 45, 1.5F, var6, var6 == 0);
         } else {
            if (var6 == 0) {
               var6 = ClientUtils.rainbowColorWithOffset(2L, 0L);
            }

            float var16 = (var6 >> 24 & 0xFF) / 255.0F;
            float var17 = (var6 >> 16 & 0xFF) / 255.0F;
            float var18 = (var6 >> 8 & 0xFF) / 255.0F;
            float var19 = (var6 & 0xFF) / 255.0F;
            if (var1 != 5) {
               AxisAlignedBB var20 = var0.getEntityBoundingBox().expand(0.1 + var2, 0.1 + var2, 0.1 + var2);
               AxisAlignedBB var21 = new AxisAlignedBB(
                  var20.minX - var0.posX + var8,
                  var20.minY - var0.posY + var10,
                  var20.minZ - var0.posZ + var12,
                  var20.maxX - var0.posX + var8,
                  var20.maxY - var0.posY + var10,
                  var20.maxZ - var0.posZ + var12
               );
               GL11.glBlendFunc(770, 771);
               GL11.glEnable(3042);
               GL11.glDisable(3553);
               GL11.glDisable(2929);
               GL11.glDepthMask(false);
               GL11.glLineWidth(2.0F);
               GL11.glColor4f(var17, var18, var19, var16);
               if (var1 != 1) {
                  if (var1 == 2) {
                     drawFilledBoundingBox(var21, var17, var18, var19);
                  }
               } else {
                  RenderGlobal.drawSelectionBoundingBox(var21);
               }

               GL11.glEnable(3553);
               GL11.glEnable(2929);
               GL11.glDepthMask(true);
               GL11.glDisable(3042);
            } else {
               GL11.glTranslated(var8, var10 - 0.2, var12);
               GL11.glRotated(-Minecraft.getMinecraft().getRenderManager().playerViewY, 0.0, 1.0, 0.0);
               GlStateManager.disableDepth();
               GL11.glScalef(0.03F + var14, 0.03F, 0.03F + var14);
               drawCircle2D(0.0, 95.0, 10, 3, Color.black.getRGB());

               for (int var15 = 0; var15 < 6; var15++) {
                  drawCircle2D(0.0, 95 + (10 - var15), 3, 4, Color.black.getRGB());
               }

               for (int var22 = 0; var22 < 7; var22++) {
                  drawCircle2D(0.0, 95 + (10 - var22), 2, 4, var6);
               }

               drawCircle2D(0.0, 95.0, 8, 3, var6);
               GlStateManager.enableDepth();
            }
         }

         GlStateManager.popMatrix();
      }
   }
}
