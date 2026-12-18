package keystrokesmod.unnamed;

import keystrokesmod.Defaults;
import keystrokesmod.module.client.Settings;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;

public class RotationUtils implements Defaults {
   public static float lastPitchDelta;
   public static float lastYawDelta;

   public static double getYawDiffToEntity(Entity var0, boolean var1) {
      return net.minecraft.util.MathHelper.wrapAngleTo180_double(
         getYawToCoords(var0.posX, var0.posZ) - (var1 && RotationManager.rotating ? RotationManager.rotationYaw : mc.thePlayer.rotationYaw)
      );
   }

   public static float[] getRotationsToEntityFrom(Entity var0, float var1, float var2) {
      float[] var3 = getRotationsToEntity(var0);
      return var3 == null ? null : applyMouseGcd(var3[0], var3[1], var1, var2);
   }

   public static void setPlayerRotations(float[] var0) {
      if (var0 != null) {
         mc.thePlayer.rotationYaw = var0[0];
         mc.thePlayer.rotationPitch = var0[1];
      }
   }

   public static float[] getCurrentRotations() {
      float[] var0 = new float[2];
      if (RotationManager.rotating && RotationManager.wasRotating) {
         var0[0] = RotationManager.rotationYaw;
         var0[1] = RotationManager.rotationPitch;
      } else {
         var0[0] = mc.thePlayer.rotationYaw;
         var0[1] = mc.thePlayer.rotationPitch;
      }

      return var0;
   }

   public static float[] applyMouseGcd(float var0, float var1, float var2, float var3) {
      float var4 = var0 - var2;
      float var5 = Math.abs(var4);
      float var6 = var1 - var3;
      float var7 = mc.gameSettings.mouseSensitivity * 0.6F + 0.2F;
      double var8 = var7 * var7 * var7 * 1.2;
      float var10 = lastYawDelta = (float)(Math.round(var4 / var8) * var8);
      float var11 = lastPitchDelta = (float)(Math.round(var6 / var8) * var8);
      var0 = var2 + var10;
      var1 = var3 + var11;
      if (!(var5 >= 1.0F)) {
         if (var5 <= 0.04) {
            var0 = (float)(var0 + (!(var5 > 0.0F) ? -0.01 : 0.01));
         }
      } else {
         int var12 = (int)Settings.randomYawFactor.getValue();
         if (var12 != 0) {
            var12 = var12 * 100 + ClientUtils.randomInt(-30, 30);
            var0 = (float)(var0 + ClientUtils.randomInt(-var12, var12) / 100.0);
         }
      }

      return new float[]{var0, clampPitch(var1)};
   }

   public static float[] getRotationsToBlock(BlockPos var0) {
      return getRotationsToBlockFace(var0, null);
   }

   public static void setRotationsToEntity(Entity var0) {
      if (var0 != null) {
         setPlayerRotations(getRotationsToEntityFrom(var0, RotationManager.lastYaw, RotationManager.lastPitch));
      }
   }

   public static float[] getRotationsToBlockFace(BlockPos var0, EnumFacing var1) {
      double var2 = var0.getX() + 0.45 - mc.thePlayer.posX;
      double var4 = var0.getY() + 0.45 - (mc.thePlayer.posY + mc.thePlayer.getEyeHeight());
      double var6 = var0.getZ() + 0.45 - mc.thePlayer.posZ;
      if (var1 != null) {
         var2 += var1.getDirectionVec().getX() * 0.5;
         var4 += var1.getDirectionVec().getY() * 0.5;
         var6 += var1.getDirectionVec().getZ() * 0.5;
      }

      double var8 = Math.sqrt(var2 * var2 + var6 * var6);
      float var10 = (float)(Math.atan2(var6, var2) * 57.295780181884766) - 90.0F;
      float var11 = (float)(-(Math.atan2(var4, var8) * 57.295780181884766));
      return new float[]{
         mc.thePlayer.rotationYaw + net.minecraft.util.MathHelper.wrapAngleTo180_float(var10 - mc.thePlayer.rotationYaw),
         clampPitch(mc.thePlayer.rotationPitch + net.minecraft.util.MathHelper.wrapAngleTo180_float(var11 - mc.thePlayer.rotationPitch))
      };
   }

   public static float getYawToCoords(double var0, double var2) {
      double var4 = var0 - mc.thePlayer.posX;
      double var6 = var2 - mc.thePlayer.posZ;
      double var8 = Math.atan2(var4, var6) * 57.295780181884766;
      return (float)(var8 * -1.0);
   }

   public static double randomOffset() {
      return Math.random() - 0.5;
   }

   public static float[] getRotationsToEntity(Entity var0) {
      if (var0 == null) {
         return null;
      }

      double var1 = var0.posX - mc.thePlayer.posX;
      double var5 = var0.posZ - mc.thePlayer.posZ;
      double var3;
      if (!(var0 instanceof EntityLivingBase)) {
         var3 = (var0.getEntityBoundingBox().minY + var0.getEntityBoundingBox().maxY) / 2.0 - (mc.thePlayer.posY + mc.thePlayer.getEyeHeight());
      } else {
         EntityLivingBase var7 = (EntityLivingBase)var0;
         var3 = var7.posY + var7.getEyeHeight() * 0.9 - (mc.thePlayer.posY + mc.thePlayer.getEyeHeight());
      }

      double var12 = Math.sqrt(var1 * var1 + var5 * var5);
      float var9 = (float)(Math.atan2(var5, var1) * 57.295780181884766) - 90.0F;
      float var10 = (float)(-(Math.atan2(var3, var12) * 57.295780181884766));
      float[] var11 = getCurrentRotations();
      return new float[]{
         var11[0] + net.minecraft.util.MathHelper.wrapAngleTo180_float(var9 - var11[0]),
         clampPitch(var11[1] + net.minecraft.util.MathHelper.wrapAngleTo180_float(var10 - var11[1]))
      };
   }

   public static float clampPitch(float var0) {
      return net.minecraft.util.MathHelper.clamp_float(var0, -90.0F, 90.0F);
   }

   public static void rotateBody(float var0) {
      mc.thePlayer.rotationYawHead = var0;
      if (Settings.rotateBody.getValue()) {
         if (!Settings.fullBody.getValue()) {
            float var1 = net.minecraft.util.MathHelper.wrapAngleTo180_float(var0 - mc.thePlayer.renderYawOffset);
            mc.thePlayer.renderYawOffset += var1 * 0.3F;
            float var2 = net.minecraft.util.MathHelper.wrapAngleTo180_float(var0 - mc.thePlayer.renderYawOffset);
            var2 = Math.max(-75.0F, Math.min(75.0F, var2));
            mc.thePlayer.renderYawOffset = var0 - var2;
            if (var2 * var2 > 2500.0F) {
               mc.thePlayer.renderYawOffset += var2 * 0.2F;
            }
         } else {
            mc.thePlayer.renderYawOffset = var0;
         }
      }
   }

   public static float[] getRotationsToBlockFrom(BlockPos var0, EnumFacing var1, float var2, float var3) {
      float[] var4 = getRotationsToBlockFace(var0, var1);
      return applyMouseGcd(var4[0], var4[1], var2, var3);
   }

   public static double getAbsYawDiffToEntity(Entity var0, boolean var1) {
      return Math.abs(getYawDiffToEntity(var0, var1));
   }

   public static void setRotationsToEntityCurrent(Entity var0) {
      if (var0 != null) {
         setPlayerRotations(getRotationsToEntity(var0));
      }
   }

   public static float[] getRotationsToCoords(double var0, double var2, double var4) {
      double var6 = var0 - mc.thePlayer.posX;
      double var8 = var2 - (mc.thePlayer.posY + mc.thePlayer.getEyeHeight());
      double var10 = var4 - mc.thePlayer.posZ;
      double var12 = Math.sqrt(var6 * var6 + var10 * var10);
      float var14 = (float)(Math.atan2(var10, var6) * 57.295780181884766) - 90.0F;
      float var15 = (float)(-(Math.atan2(var8, var12) * 57.295780181884766));
      return new float[]{
         mc.thePlayer.rotationYaw + net.minecraft.util.MathHelper.wrapAngleTo180_float(var14 - mc.thePlayer.rotationYaw),
         clampPitch(mc.thePlayer.rotationPitch + net.minecraft.util.MathHelper.wrapAngleTo180_float(var15 - mc.thePlayer.rotationPitch) + 3.0F)
      };
   }

   public static float[] getRotationsToEntityPredicted(Entity var0, int var1) {
      if (var0 == null) {
         return null;
      }

      if (var1 == 0) {
         return getRotationsToEntity(var0);
      }

      double var2 = var0.posX;
      double var4 = var0.posY;
      double var6 = var0.posZ;
      double var8 = var2 - var0.lastTickPosX;
      double var10 = var6 - var0.lastTickPosZ;

      for (int var12 = 0; var12 < var1; var12++) {
         var2 += var8;
         var6 += var10;
      }

      double var22 = var2 - mc.thePlayer.posX;
      double var14;
      if (!(var0 instanceof EntityLivingBase)) {
         var14 = (var0.getEntityBoundingBox().minY + var0.getEntityBoundingBox().maxY) / 2.0 - (mc.thePlayer.posY + mc.thePlayer.getEyeHeight());
      } else {
         EntityLivingBase var16 = (EntityLivingBase)var0;
         var14 = var4 + var16.getEyeHeight() * 0.9 - (mc.thePlayer.posY + mc.thePlayer.getEyeHeight());
      }

      double var23 = var6 - mc.thePlayer.posZ;
      double var18 = Math.sqrt(var22 * var22 + var23 * var23);
      float var20 = (float)(Math.atan2(var23, var22) * 57.295780181884766) - 90.0F;
      float var21 = (float)(-(Math.atan2(var14, var18) * 57.295780181884766));
      return new float[]{
         mc.thePlayer.rotationYaw + net.minecraft.util.MathHelper.wrapAngleTo180_float(var20 - mc.thePlayer.rotationYaw),
         clampPitch(mc.thePlayer.rotationPitch + net.minecraft.util.MathHelper.wrapAngleTo180_float(var21 - mc.thePlayer.rotationPitch) + 3.0F)
      };
   }

   public static float[] getRotationsToCoordsFrom(double var0, double var2, double var4, float var6, float var7) {
      float[] var8 = getRotationsToCoords(var0, var2, var4);
      return applyMouseGcd(var8[0], var8[1], var6, var7);
   }
}
