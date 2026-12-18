package keystrokesmod.unnamed;

import java.awt.Color;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Comparator;
import java.util.List;
import keystrokesmod.Defaults;
import keystrokesmod.module.other.NameHider;
import keystrokesmod.module.player.Scaffold;
import keystrokesmod.module.render.HUD;
import keystrokesmod.module.render.Nametags;
import keystrokesmod.module.render.PlayerESP;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms.TransformType;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.resources.model.IBakedModel;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.client.shader.ShaderGroup;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraftforge.client.ForgeHooksClient;
import org.lwjgl.opengl.GL11;

public class RenderHelper implements Defaults {
   public static float[] findPlaceRotation(BlockPos var0, EnumFacing var1, float var2, float var3) {
      float var4 = 0.0F;
      float var5 = 0.0F;
      float var6 = PlayerUtils.getMoveYaw();
      float var7 = var6 + var2;
      float var8 = var6 + 170.0F;
      float var9 = mc.playerController.getBlockReachDistance();
      float var10 = 360.0F;
      float var11 = var7;

      while (var11 <= var8) {
         float var12 = (float)(var11 + RotationUtils.randomOffset());

         for (float var13 = 90.0F; var13 > 30.0F; var13 -= var13 > 80.0F ? 1.0F : 10.0F) {
            float var14 = RotationUtils.clampPitch((float)(var13 + RotationUtils.randomOffset()));
            MovingObjectPosition var15 = PlayerUtils.rayTraceSpecificBlock(var0, var1, var9, var12, var14);
            if (var15 != null) {
               float var16 = Math.abs(var6 - var12);
               if (var16 < var10) {
                  var10 = var16;
                  var4 = var12;
                  var5 = var14;
               }
            }
         }

         var11 += var3;
      }

      return var10 == 360.0F ? null : new float[]{var4, var5};
   }

   public static void drawTexturedRect(double var0, double var2, double var4, double var6) {
      GL11.glBegin(7);
      GL11.glTexCoord2f(0.0F, 0.0F);
      GL11.glVertex2d(var0, var2 + var6);
      GL11.glTexCoord2f(1.0F, 0.0F);
      GL11.glVertex2d(var0 + var4, var2 + var6);
      GL11.glTexCoord2f(1.0F, 1.0F);
      GL11.glVertex2d(var0 + var4, var2);
      GL11.glTexCoord2f(0.0F, 1.0F);
      GL11.glVertex2d(var0, var2);
      GL11.glEnd();
   }

   public static void drawFilledBox(AxisAlignedBB var0, float var1, float var2, float var3, float var4) {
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

   public static void drawHudBackground(int var0, int var1, int var2, int var3, int var4, int var5, int var6, int var7) {
      drawRect(var1 + var3 + 0.5F, var2 + mc.fontRendererObj.FONT_HEIGHT, var1 + var3 + 1.5F, var2 - var5, var6);
      drawRect(var1 - 2.5F, var2 + mc.fontRendererObj.FONT_HEIGHT, var1 - 1.5F, var2 - var5, var6);
      if (!HUD.drawBackground.getValue()) {
         drawRect(var1 + var3 + 1.5F, var2 + mc.fontRendererObj.FONT_HEIGHT, var1 + var3 + 2, var2 - var5, RenderUtils.lightBackgroundColor);
         drawRect(var1 - 1.5F, var2 + mc.fontRendererObj.FONT_HEIGHT, var1 - 1.0F, var2 - var5, RenderUtils.lightBackgroundColor);
      }

      if (var0 == 0) {
         drawRect(var1 - 2.5F, var2 - var5, var1 + var3 + 1.5F, var2 - var5 - 1, var6);
      } else if (HUD.alignRight.getValue()) {
         drawRect(var1 - 2.5F - (var4 - var3), var2 - var5 + 1, var1 - 2.5F, var2 - var5, var6);
      } else {
         drawRect(var1 + var3 + 1.5F + (var4 - var3), var2 - var5 + 1, var1 + var3 + 1.5F, var2 - var5, var6);
      }

      if (var0 == var7) {
         drawRect(var1 - 2.5F, var2 + mc.fontRendererObj.FONT_HEIGHT, var1 + var3 + 1.5F, var2 + mc.fontRendererObj.FONT_HEIGHT + 1, var6);
      }
   }

   public static void drawHudLeftBackground(int var0, int var1, int var2, int var3, int var4, int var5, int var6) {
      drawRect(var1 - 2.5F, var2 + mc.fontRendererObj.FONT_HEIGHT, var1 - 1.5F, var2 - var5, var6);
      if (!HUD.drawBackground.getValue()) {
         drawRect(var1 - 1.5F, var2 + mc.fontRendererObj.FONT_HEIGHT, var1 - 1.0F, var2 - var5, RenderUtils.lightBackgroundColor);
      }

      if (var0 > 0 && HUD.alignRight.getValue()) {
         drawRect(var1 - 2.5F - (var4 - var3), var2 - var5 + 1, var1 - 2.5F, var2 - var5, var6);
      }
   }

   static double distanceSqFromPlayer(Vec3 var0) {
      double var1 = mc.thePlayer.posX - var0.xCoord;
      double var3 = mc.thePlayer.posY - 1.0 - var0.yCoord;
      double var5 = mc.thePlayer.posZ - var0.zCoord;
      return var1 * var1 + var3 * var3 + var5 * var5;
   }

   public static void drawHealthBar(EntityLivingBase var0, double var1, double var3, double var5) {
      double var7 = Math.min(var0.getHealth() / var0.getMaxHealth(), 1.0F);
      int var9 = (int)(74.0 * var7);
      GL11.glTranslated(var1, var3 - 0.2, var5);
      GL11.glRotated(-mc.getRenderManager().playerViewY, 0.0, 1.0, 0.0);
      GlStateManager.disableDepth();
      GL11.glScalef(0.03F, 0.03F, 0.03F);
      int var10 = 21;
      drawRect(var10, -1.0F, var10 + 4, 75.0F, Color.black.getRGB());
      drawRect(var10 + 1, var9, var10 + 3, 74.0F, Color.darkGray.getRGB());
      drawRect(var10 + 1, 0.0F, var10 + 3, var9, RenderUtils.getHealthColor(var7));
      GlStateManager.enableDepth();
   }

   public static boolean collectPlacementPositions(List<Vec3> var0, int var1, int var2) {
      for (int var3 = -5; var3 <= 5; var3++) {
         for (int var4 = -5; var4 <= 5; var4++) {
            for (int var5 = -3; var5 <= 0; var5++) {
               double var6 = mc.thePlayer.posX + var3;
               double var8 = mc.thePlayer.posY + var5;
               double var10 = mc.thePlayer.posZ + var4;
               if (var1 <= 0 || Math.floor(var8) == var2) {
                  BlockPos var12 = BlockUtils.toBlockPos(var6, var8, var10);
                  if (!BlockUtils.isReplaceable(var12)) {
                     for (int var13 = -1; var13 <= 1; var13 += 2) {
                        switch (var1) {
                           case 0:
                              var0.add(new Vec3(var6 + var13, var8, var10));
                              var0.add(new Vec3(var6, var8, var10 + var13));
                           case 1:
                              var0.add(new Vec3(var6, var8 + var13, var10));
                              break;
                           case 2:
                              var0.add(new Vec3(var6 + var13, var8, var10));
                              var0.add(new Vec3(var6, var8, var10 + var13));
                        }
                     }
                  }
               }
            }
         }
      }

      if (var0.isEmpty()) {
         return false;
      }

      var0.sort(Comparator.comparingDouble(RenderHelper::distanceSqFromPlayer));
      return true;
   }

   public static String applyNameHider(String var0) {
      if (ModuleManager.isEnabled(ModuleManager.nameHider) && mc.thePlayer != null) {
         String var1 = PlayerUtils.getPlayerName();
         if (var0.length() >= var1.length()) {
            var0 = var0.replace(var1, NameHider.hiddenName);
         }
      }

      if (ModuleManager.isEnabled(ModuleManager.antiShuffle)) {
         var0 = var0.replace("§k", "");
      }

      return var0;
   }

   public static void drawRoundedRectColor(float var0, float var1, float var2, float var3, float var4, RenderColor var5, RenderColor var6, RenderColor var7) {
      var0 *= 2.0F;
      var1 *= 2.0F;
      var2 *= 2.0F;
      var3 *= 2.0F;
      GL11.glPushAttrib(1);
      GL11.glScaled(0.5, 0.5, 0.5);
      GL11.glEnable(3042);
      GL11.glDisable(3553);
      GL11.glEnable(2848);
      GL11.glBegin(9);
      RenderColor.applyGlColor(var5);
      float var8 = var0 + var4;
      float var9 = var1 + var4;
      float var10 = var2 - var4;
      float var11 = var3 - var4;

      for (int var12 = 0; var12 <= 30; var12++) {
         GL11.glVertex2d(var8 + Render2DUtils.sinTable[var12] * -var4, var9 + Render2DUtils.cosTable[var12] * -var4);
      }

      for (int var17 = 0; var17 <= 30; var17++) {
         GL11.glVertex2d(var8 + Render2DUtils.sinTableObtuse[var17] * -var4, var11 + Render2DUtils.cosTableObtuse[var17] * -var4);
      }

      for (int var18 = 0; var18 <= 30; var18++) {
         GL11.glVertex2d(var10 + Render2DUtils.sinTable[var18] * var4, var11 + Render2DUtils.cosTable[var18] * var4);
      }

      for (int var19 = 0; var19 <= 30; var19++) {
         GL11.glVertex2d(var10 + Render2DUtils.sinTableObtuse[var19] * var4, var9 + Render2DUtils.cosTableObtuse[var19] * var4);
      }

      GL11.glEnd();
      GL11.glPushMatrix();
      GL11.glShadeModel(7425);
      GL11.glLineWidth(2.0F);
      GL11.glBegin(2);
      if (var6 != null) {
         RenderColor.applyGlColor(var6);
      }

      for (int var20 = 0; var20 <= 30; var20++) {
         GL11.glVertex2d(var8 + Render2DUtils.sinTable[var20] * -var4, var9 + Render2DUtils.cosTable[var20] * -var4);
      }

      for (int var21 = 0; var21 <= 30; var21++) {
         GL11.glVertex2d(var8 + Render2DUtils.sinTableObtuse[var21] * -var4, var11 + Render2DUtils.cosTableObtuse[var21] * -var4);
      }

      if (var7 != null) {
         RenderColor.applyGlColor(var7);
      }

      for (int var22 = 0; var22 <= 30; var22++) {
         GL11.glVertex2d(var10 + Render2DUtils.sinTable[var22] * var4, var11 + Render2DUtils.cosTable[var22] * var4);
      }

      for (int var23 = 0; var23 <= 30; var23++) {
         GL11.glVertex2d(var10 + Render2DUtils.sinTableObtuse[var23] * var4, var9 + Render2DUtils.cosTableObtuse[var23] * var4);
      }

      GL11.glEnd();
      GL11.glPopMatrix();
      GL11.glEnable(3553);
      GL11.glDisable(3042);
      GL11.glDisable(2848);
      GL11.glEnable(3553);
      GL11.glScaled(2.0, 2.0, 2.0);
      GL11.glPopAttrib();
      GL11.glLineWidth(1.0F);
      GL11.glShadeModel(7424);
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
   }

   public static void renderItemWithNametag(ItemStack var0, float var1, float var2) {
      GlStateManager.pushMatrix();
      RenderUtils.drawItemStack(var0, var1, var2);
      GlStateManager.scale(0.5, 0.5, 0.5);
      GlStateManager.enableAlpha();
      GlStateManager.disableDepth();
      Nametags.drawItemOverlay(var0, var1 * 2.0F, var2 * 2.0F);
      GlStateManager.enableDepth();
      GlStateManager.scale(2.0F, 2.0F, 2.0F);
      GlStateManager.popMatrix();
   }

   public static void drawRect(float var0, float var1, float var2, float var3, int var4) {
      if (var0 < var2) {
         float var5 = var0;
         var0 = var2;
         var2 = var5;
      }

      if (var1 < var3) {
         float var11 = var1;
         var1 = var3;
         var3 = var11;
      }

      float var12 = (var4 >> 24 & 0xFF) / 255.0F;
      float var6 = (var4 >> 16 & 0xFF) / 255.0F;
      float var7 = (var4 >> 8 & 0xFF) / 255.0F;
      float var8 = (var4 & 0xFF) / 255.0F;
      Tessellator var9 = Tessellator.getInstance();
      WorldRenderer var10 = var9.getWorldRenderer();
      GlStateManager.pushMatrix();
      GlStateManager.enableBlend();
      GlStateManager.disableTexture2D();
      GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
      GlStateManager.color(var6, var7, var8, var12);
      var10.begin(7, DefaultVertexFormats.POSITION);
      var10.pos(var0, var3, 0.0).endVertex();
      var10.pos(var2, var3, 0.0).endVertex();
      var10.pos(var2, var1, 0.0).endVertex();
      var10.pos(var0, var1, 0.0).endVertex();
      var9.draw();
      GlStateManager.enableTexture2D();
      GlStateManager.disableBlend();
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      GlStateManager.popMatrix();
   }

   public static int invokeScriptBoolean(Script var0, String var1, Object... var2) {
      if (var0.scriptClass != null && var0.instance != null) {
         Method var3 = null;

         for (Method var7 : var0.scriptClass.getDeclaredMethods()) {
            if (var7.getParameterCount() == var2.length && var7.getReturnType().equals(boolean.class) && var7.getName().equals(var1)) {
               var3 = var7;
               break;
            }
         }

         if (var3 != null) {
            try {
               var3.setAccessible(true);
               Object var9 = var3.invoke(var0.instance, var2);
               if (var9 instanceof Boolean) {
                  return (Boolean)var9 ? 1 : 0;
               }
            } catch (IllegalAccessException | InvocationTargetException var8) {
               var0.reportError(var8, true);
            }
         }

         return -1;
      } else {
         return -1;
      }
   }

   public static BlockPos findPlaceableBlock(List<Vec3> var0, BlockPos var1) {
      for (int var2 = 0; var2 < var0.size(); var2++) {
         Vec3 var3 = (Vec3)var0.get(var2);
         BlockPos var4 = BlockUtils.toBlockPos(var3.xCoord, var3.yCoord, var3.zCoord);
         if (BlockUtils.isReplaceable(var4) && Scaffold.findPlacementFacing(var4, var1) != null) {
            return var4;
         }
      }

      return null;
   }

   public static void drawRoundedGradientRect(float var0, float var1, float var2, float var3, float var4, int var5, int var6, int var7, int var8) {
      var0 *= 2.0F;
      var1 *= 2.0F;
      var2 *= 2.0F;
      var3 *= 2.0F;
      var4 = Math.min(var4, Math.min((var2 - var0) / 2.0F, (var3 - var1) / 2.0F));
      float var9 = var0 + var4;
      float var10 = var1 + var4;
      float var11 = var2 - var4;
      float var12 = var3 - var4;
      GL11.glEnable(3042);
      GL11.glDisable(3553);
      GL11.glBlendFunc(770, 771);
      GL11.glEnable(2848);
      GL11.glShadeModel(7425);
      GL11.glPushAttrib(0);
      GL11.glScaled(0.5, 0.5, 0.5);
      GL11.glEnable(3042);
      GL11.glDisable(3553);
      GL11.glEnable(2848);
      GL11.glShadeModel(7425);
      GL11.glBegin(9);
      glColor(var5);

      for (int var13 = 0; var13 <= 30; var13++) {
         GL11.glVertex2d(var9 + Render2DUtils.sinTable[var13] * -var4, var10 + Render2DUtils.cosTable[var13] * -var4);
      }

      glColor(var6);

      for (int var19 = 0; var19 <= 30; var19++) {
         GL11.glVertex2d(var9 + Render2DUtils.sinTableObtuse[var19] * -var4, var12 + Render2DUtils.cosTableObtuse[var19] * -var4);
      }

      glColor(var7);

      for (int var20 = 0; var20 <= 30; var20++) {
         GL11.glVertex2d(var11 + Render2DUtils.sinTable[var20] * var4, var12 + Render2DUtils.cosTable[var20] * var4);
      }

      glColor(var8);

      for (int var21 = 0; var21 <= 30; var21++) {
         GL11.glVertex2d(var11 + Render2DUtils.sinTableObtuse[var21] * var4, var10 + Render2DUtils.cosTableObtuse[var21] * var4);
      }

      GL11.glEnd();
      GL11.glEnable(3553);
      GL11.glDisable(3042);
      GL11.glDisable(2848);
      GL11.glDisable(3042);
      GL11.glEnable(3553);
      GL11.glScaled(2.0, 2.0, 2.0);
      GL11.glPopAttrib();
      GL11.glEnable(3553);
      GL11.glDisable(3042);
      GL11.glDisable(2848);
      GL11.glShadeModel(7424);
   }

   public static void renderPlayerOutlines(Framebuffer var0, ShaderGroup var1, ICamera var2, float var3) {
      GlStateManager.pushMatrix();
      GlStateManager.depthFunc(519);
      var0.framebufferClear();
      var0.bindFramebuffer(false);
      mc.theWorld.theProfiler.endStartSection("entityOutlines");
      net.minecraft.client.renderer.RenderHelper.disableStandardItemLighting();
      mc.getRenderManager().setRenderOutlines(true);
      List var4 = mc.theWorld.playerEntities;
      double var5 = mc.getRenderManager().viewerPosX;
      double var7 = mc.getRenderManager().viewerPosY;
      double var9 = mc.getRenderManager().viewerPosZ;

      for (int var11 = 0; var11 < var4.size(); var11++) {
         EntityPlayer var12 = (EntityPlayer)var4.get(var11);
         if ((var12 != mc.getRenderViewEntity() || mc.gameSettings.thirdPersonView != 0 && !var12.isPlayerSleeping())
            && var12.isInRangeToRender3d(var5, var7, var9)
            && (var12.ignoreFrustumCheck || var12.riddenByEntity == mc.thePlayer || var2.isBoundingBoxInFrustum(var12.getEntityBoundingBox()))
            && (!PlayerESP.isOutlineEnabled(false) || PlayerESP.shouldRenderEntity(var12))) {
            mc.getRenderManager().renderEntitySimple(var12, var3);
         }
      }

      mc.getRenderManager().setRenderOutlines(false);
      net.minecraft.client.renderer.RenderHelper.enableStandardItemLighting();
      GlStateManager.depthMask(false);
      var1.loadShaderGroup(var3);
      GlStateManager.enableLighting();
      GlStateManager.depthMask(true);
      mc.getFramebuffer().bindFramebuffer(false);
      GlStateManager.enableBlend();
      GlStateManager.enableColorMaterial();
      GlStateManager.depthFunc(515);
      GlStateManager.enableDepth();
      GlStateManager.enableAlpha();
      GlStateManager.popMatrix();
   }

   public static void drawHudRightBackground(int var0, int var1, int var2, int var3, int var4, int var5, int var6) {
      drawRect(var1 + var3 + 0.5F, var2 + mc.fontRendererObj.FONT_HEIGHT, var1 + var3 + 1.5F, var2 - var5, var6);
      if (!HUD.drawBackground.getValue()) {
         drawRect(var1 + var3 + 1.5F, var2 + mc.fontRendererObj.FONT_HEIGHT, var1 + var3 + 2, var2 - var5, RenderUtils.lightBackgroundColor);
      }

      if (var0 > 0 && !HUD.alignRight.getValue()) {
         drawRect(var1 + var3 + 1.5F + (var4 - var3), var2 - var5 + 1, var1 + var3 + 1.5F, var2 - var5, var6);
      }
   }

   public static float[] invokeScriptFloatArray(Script var0, String var1, Object... var2) {
      if (var0.scriptClass != null && var0.instance != null) {
         Method var3 = null;

         for (Method var7 : var0.scriptClass.getDeclaredMethods()) {
            if (var7.getParameterCount() == var2.length && var7.getReturnType().equals(float[].class) && var7.getName().equals(var1)) {
               var3 = var7;
               break;
            }
         }

         if (var3 != null) {
            try {
               var3.setAccessible(true);
               Object var9 = var3.invoke(var0.instance, var2);
               if (var9 instanceof float[]) {
                  return (float[])var9;
               }
            } catch (IllegalAccessException | InvocationTargetException var8) {
               var0.reportError(var8, true);
            }
         }

         return null;
      } else {
         return null;
      }
   }

   public static void glColor(int var0) {
      float var1 = (var0 >> 24 & 0xFF) / 255.0F;
      float var2 = (var0 >> 16 & 0xFF) / 255.0F;
      float var3 = (var0 >> 8 & 0xFF) / 255.0F;
      float var4 = (var0 & 0xFF) / 255.0F;
      GL11.glColor4f(var2, var3, var4, var1);
   }

   public static boolean invokeScriptVoid(Script var0, String var1, Object... var2) {
      if (var0.scriptClass != null && var0.instance != null) {
         Method var3 = null;

         for (Method var7 : var0.scriptClass.getDeclaredMethods()) {
            if (var7.getParameterCount() == var2.length && var7.getReturnType().equals(void.class) && var7.getName().equals(var1)) {
               var3 = var7;
               break;
            }
         }

         if (var3 != null) {
            try {
               var3.setAccessible(true);
               var3.invoke(var0.instance, var2);
               return true;
            } catch (IllegalAccessException | InvocationTargetException var8) {
               var0.reportError(var8, true);
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public static void renderItem(ItemStack var0, float var1, float var2) {
      if (var0 != null && var0.getItem() != null) {
         net.minecraft.client.renderer.RenderHelper.enableGUIStandardItemLighting();
         mc.getRenderItem().zLevel = -100.0F;
         IBakedModel var3 = mc.getRenderItem().getItemModelMesher().getItemModel(var0);
         GlStateManager.pushMatrix();
         mc.renderEngine.bindTexture(TextureMap.locationBlocksTexture);
         mc.renderEngine.getTexture(TextureMap.locationBlocksTexture).setBlurMipmap(false, false);
         GlStateManager.enableRescaleNormal();
         GlStateManager.enableAlpha();
         GlStateManager.alphaFunc(516, 0.1F);
         GlStateManager.enableBlend();
         GlStateManager.blendFunc(770, 771);
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         GlStateManager.translate(var1, var2, 100.0F + mc.getRenderItem().zLevel);
         GlStateManager.translate(8.0F, 8.0F, 0.0F);
         GlStateManager.scale(1.0F, 1.0F, -1.0F);
         GlStateManager.scale(0.5F, 0.5F, 0.5F);
         if (var3.isGui3d()) {
            GlStateManager.scale(40.0F, 40.0F, 40.0F);
            GlStateManager.rotate(210.0F, 1.0F, 0.0F, 0.0F);
            GlStateManager.rotate(-135.0F, 0.0F, 1.0F, 0.0F);
            GlStateManager.enableLighting();
         } else {
            GlStateManager.scale(64.0F, 64.0F, 64.0F);
            GlStateManager.rotate(180.0F, 1.0F, 0.0F, 0.0F);
            GlStateManager.disableLighting();
         }

         var3 = ForgeHooksClient.handleCameraTransforms(var3, TransformType.GUI);
         mc.getRenderItem().renderItem(var0, var3);
         GlStateManager.disableBlend();
         GlStateManager.disableAlpha();
         GlStateManager.disableRescaleNormal();
         GlStateManager.disableLighting();
         GlStateManager.popMatrix();
         mc.renderEngine.bindTexture(TextureMap.locationBlocksTexture);
         mc.renderEngine.getTexture(TextureMap.locationBlocksTexture).restoreLastBlurMipmap();
         mc.getRenderItem().zLevel = 0.0F;
         net.minecraft.client.renderer.RenderHelper.disableStandardItemLighting();
      }
   }

   public static void drawRoundedRect(float var0, float var1, float var2, float var3, float var4, int var5, int var6, int var7) {
      var0 *= 2.0F;
      var1 *= 2.0F;
      var2 *= 2.0F;
      var3 *= 2.0F;
      GL11.glPushAttrib(1);
      GL11.glScaled(0.5, 0.5, 0.5);
      GL11.glEnable(3042);
      GL11.glDisable(3553);
      GL11.glEnable(2848);
      GL11.glBegin(9);
      glColor(var5);
      float var8 = var0 + var4;
      float var9 = var1 + var4;
      float var10 = var2 - var4;
      float var11 = var3 - var4;

      for (int var12 = 0; var12 <= 30; var12++) {
         GL11.glVertex2d(var8 + Render2DUtils.sinTable[var12] * -var4, var9 + Render2DUtils.cosTable[var12] * -var4);
      }

      for (int var17 = 0; var17 <= 30; var17++) {
         GL11.glVertex2d(var8 + Render2DUtils.sinTableObtuse[var17] * -var4, var11 + Render2DUtils.cosTableObtuse[var17] * -var4);
      }

      for (int var18 = 0; var18 <= 30; var18++) {
         GL11.glVertex2d(var10 + Render2DUtils.sinTable[var18] * var4, var11 + Render2DUtils.cosTable[var18] * var4);
      }

      for (int var19 = 0; var19 <= 30; var19++) {
         GL11.glVertex2d(var10 + Render2DUtils.sinTableObtuse[var19] * var4, var9 + Render2DUtils.cosTableObtuse[var19] * var4);
      }

      GL11.glEnd();
      GL11.glPushMatrix();
      GL11.glShadeModel(7425);
      GL11.glLineWidth(2.0F);
      GL11.glBegin(2);
      if (var6 != 0) {
         glColor(var6);
      }

      for (int var20 = 0; var20 <= 30; var20++) {
         GL11.glVertex2d(var8 + Render2DUtils.sinTable[var20] * -var4, var9 + Render2DUtils.cosTable[var20] * -var4);
      }

      for (int var21 = 0; var21 <= 30; var21++) {
         GL11.glVertex2d(var8 + Render2DUtils.sinTableObtuse[var21] * -var4, var11 + Render2DUtils.cosTableObtuse[var21] * -var4);
      }

      if (var7 != 0) {
         glColor(var7);
      }

      for (int var22 = 0; var22 <= 30; var22++) {
         GL11.glVertex2d(var10 + Render2DUtils.sinTable[var22] * var4, var11 + Render2DUtils.cosTable[var22] * var4);
      }

      for (int var23 = 0; var23 <= 30; var23++) {
         GL11.glVertex2d(var10 + Render2DUtils.sinTableObtuse[var23] * var4, var9 + Render2DUtils.cosTableObtuse[var23] * var4);
      }

      GL11.glEnd();
      GL11.glPopMatrix();
      GL11.glEnable(3553);
      GL11.glDisable(3042);
      GL11.glDisable(2848);
      GL11.glEnable(3553);
      GL11.glScaled(2.0, 2.0, 2.0);
      GL11.glPopAttrib();
      GL11.glLineWidth(1.0F);
      GL11.glShadeModel(7424);
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
   }

   public static void drawBox3D(
      int var0, int var1, int var2, float var3, float var4, float var5, float var6, float var7, float var8, int var9, boolean var10, boolean var11
   ) {
      double var12 = var0 - mc.getRenderManager().viewerPosX;
      double var14 = var1 - mc.getRenderManager().viewerPosY;
      double var16 = var2 - mc.getRenderManager().viewerPosZ;
      GL11.glPushMatrix();
      GL11.glBlendFunc(770, 771);
      GL11.glEnable(3042);
      GL11.glLineWidth(2.0F);
      GL11.glDisable(3553);
      GL11.glDisable(2929);
      GL11.glDepthMask(false);
      float var18 = (var9 >> 24 & 0xFF) / 255.0F;
      float var19 = (var9 >> 16 & 0xFF) / 255.0F;
      float var20 = (var9 >> 8 & 0xFF) / 255.0F;
      float var21 = (var9 & 0xFF) / 255.0F;
      GL11.glColor4f(var19, var20, var21, var18);
      AxisAlignedBB var22 = new AxisAlignedBB(var12 + var3, var14 + var4, var16 + var5, var12 + var6, var14 + var7, var16 + var8);
      if (var10) {
         RenderGlobal.drawSelectionBoundingBox(var22);
      }

      if (var11) {
         drawFilledBox(var22, var19, var20, var21, 0.25F);
      }

      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glEnable(3553);
      GL11.glEnable(2929);
      GL11.glDepthMask(true);
      GL11.glDisable(3042);
      GL11.glPopMatrix();
   }

   public static Color lerpColor(Color var0, Color var1, double var2) {
      if (var2 <= 0.0) {
         return var1;
      }

      if (var2 >= 1.0) {
         return var0;
      }

      double var4 = 1.0 - var2;
      int var6 = (int)(var0.getRed() * var2 + var1.getRed() * var4);
      int var7 = (int)(var0.getGreen() * var2 + var1.getGreen() * var4);
      int var8 = (int)(var0.getBlue() * var2 + var1.getBlue() * var4);
      return new Color(var6, var7, var8);
   }

   public static void drawRoundedSolidRect(float var0, float var1, float var2, float var3, float var4, int var5) {
      var0 *= 2.0F;
      var1 *= 2.0F;
      var2 *= 2.0F;
      var3 *= 2.0F;
      var4 = Math.min(var4, Math.min((var2 - var0) / 2.0F, (var3 - var1) / 2.0F));
      float var6 = var0 + var4;
      float var7 = var1 + var4;
      float var8 = var2 - var4;
      float var9 = var3 - var4;
      GL11.glPushAttrib(0);
      GL11.glScaled(0.5, 0.5, 0.5);
      GL11.glEnable(3042);
      GL11.glDisable(3553);
      GL11.glEnable(2848);
      GL11.glBegin(9);
      glColor(var5);

      for (int var10 = 0; var10 <= 30; var10++) {
         GL11.glVertex2d(var6 + Render2DUtils.sinTable[var10] * -var4, var7 + Render2DUtils.cosTable[var10] * -var4);
      }

      for (int var16 = 0; var16 <= 30; var16++) {
         GL11.glVertex2d(var6 + Render2DUtils.sinTableObtuse[var16] * -var4, var9 + Render2DUtils.cosTableObtuse[var16] * -var4);
      }

      for (int var17 = 0; var17 <= 30; var17++) {
         GL11.glVertex2d(var8 + Render2DUtils.sinTable[var17] * var4, var9 + Render2DUtils.cosTable[var17] * var4);
      }

      for (int var18 = 0; var18 <= 30; var18++) {
         GL11.glVertex2d(var8 + Render2DUtils.sinTableObtuse[var18] * var4, var7 + Render2DUtils.cosTableObtuse[var18] * var4);
      }

      GL11.glEnd();
      GL11.glEnable(3553);
      GL11.glDisable(3042);
      GL11.glDisable(2848);
      GL11.glEnable(3553);
      GL11.glScaled(2.0, 2.0, 2.0);
      GL11.glPopAttrib();
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
   }
}
