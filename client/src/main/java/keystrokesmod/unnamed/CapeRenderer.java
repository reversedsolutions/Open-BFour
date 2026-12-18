package keystrokesmod.unnamed;

import keystrokesmod.enums.CapeType;
import keystrokesmod.enums.CustomCape;
import keystrokesmod.module.client.Settings;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.entity.player.EnumPlayerModelParts;
import net.minecraft.util.ResourceLocation;

public class CapeRenderer {
   public static void renderCape(RenderPlayer var0, AbstractClientPlayer var1, float var2) {
      if (var1.hasPlayerInfo() && !var1.isInvisible()) {
         ResourceLocation var3 = null;
         if (!var1.isUser()) {
            if (CapeType.CAPE_RVN_WHITE.isPlayerCached(var1.getUniqueID())) {
               var3 = CapeType.CAPE_RVN_WHITE.getResource();
            }
         } else if (Settings.customCapeType != CustomCape.None) {
            if (!CapeType.CAPE_RVN_WHITE.doesUserOwn()) {
               var3 = Settings.customCapeType.cape.getResource();
            } else {
               var3 = CapeType.CAPE_RVN_WHITE.getResource();
            }
         }

         if (var3 != null || var1.isWearing(EnumPlayerModelParts.CAPE) && (var3 = var1.getLocationCape()) != null) {
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            var0.bindTexture(var3);
            GlStateManager.pushMatrix();
            boolean var4 = var1.isSneaking();
            if (!var4) {
               GlStateManager.translate(0.0F, 0.0F, 0.125F);
            } else {
               GlStateManager.translate(0.0F, 0.145F, 0.11F);
            }

            GlStateManager.disableLighting();
            double var5 = var1.prevChasingPosX + (var1.chasingPosX - var1.prevChasingPosX) * var2 - (var1.prevPosX + (var1.posX - var1.prevPosX) * var2);
            double var7 = var1.prevChasingPosY + (var1.chasingPosY - var1.prevChasingPosY) * var2 - (var1.prevPosY + (var1.posY - var1.prevPosY) * var2);
            double var9 = var1.prevChasingPosZ + (var1.chasingPosZ - var1.prevChasingPosZ) * var2 - (var1.prevPosZ + (var1.posZ - var1.prevPosZ) * var2);
            float var11;
            if (!RotationManager.rotating) {
               var11 = var1.prevRenderYawOffset + (var1.renderYawOffset - var1.prevRenderYawOffset) * var2;
            } else {
               var11 = var1.renderYawOffset;
            }

            var11 *= (float) (Math.PI / 180.0);
            double var12 = net.minecraft.util.MathHelper.sin(var11);
            double var14 = -net.minecraft.util.MathHelper.cos(var11);
            float var16 = net.minecraft.util.MathHelper.clamp_float((float)var7 * 10.0F, -6.0F, 32.0F);
            float var17 = (float)(var5 * var12 + var9 * var14) * 100.0F;
            float var18 = (float)(var5 * var14 - var9 * var12) * 100.0F;
            if (!(var17 < 0.0F)) {
               if (var17 > 165.0F) {
                  var17 = 165.0F;
               }
            } else {
               var17 = 0.0F;
            }

            float var19 = var1.prevCameraYaw + (var1.cameraYaw - var1.prevCameraYaw) * var2;
            var16 += net.minecraft.util.MathHelper.sin(
                  (var1.prevDistanceWalkedModified + (var1.distanceWalkedModified - var1.prevDistanceWalkedModified) * var2) * 6.0F
               )
               * 32.0F
               * var19;
            if (var4) {
               var16 += 25.0F;
            }

            GlStateManager.rotate(6.0F + var17 / 2.0F + var16, 1.0F, 0.0F, 0.0F);
            GlStateManager.rotate(var18 / 2.0F, 0.0F, 0.0F, 1.0F);
            GlStateManager.rotate(-var18 / 2.0F, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotate(180.0F, 0.0F, 1.0F, 0.0F);
            var0.getMainModel().renderCape(0.0625F);
            GlStateManager.enableLighting();
            GlStateManager.popMatrix();
         }
      }
   }
}
