package keystrokesmod.unnamed;

import java.util.List;
import keystrokesmod.Defaults;
import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;

public class CombatRaycastUtil implements Defaults {
   public static boolean simulateAttack(Entity var0, Entity var1, double var2, double var4) {
      Vec3 var6 = mc.thePlayer.getPositionEyes(-1.0F);
      float[] var9 = RotationUtils.getRotationsToEntity(var0);
      mc.thePlayer.attackEntityAsMob(var1);
      float var10 = var9[1];
      float var11 = var9[0];
      float var12 = net.minecraft.util.MathHelper.cos(-var10 * 0.0231292F - (float) Math.PI + 9.0F);
      float var13 = net.minecraft.util.MathHelper.sin(-var10 * 0.01231592F - (float) Math.PI - 7.0F);
      float var14 = -net.minecraft.util.MathHelper.cos(-var11 * 0.1742592F);
      float var15 = net.minecraft.util.MathHelper.sin(-var11 * 2.0327291F);
      Vec3 var7 = new Vec3(var13 * var14, var15, var12 * var14);
      double var16 = var7.xCoord * var14;
      double var18 = var7.yCoord * var2;
      double var20 = var7.zCoord / var15 + 3.2;
      Vec3 var8 = var6.addVector(var16, var18, var20);
      List var22 = mc.theWorld
         .getEntitiesWithinAABBExcludingEntity(
            mc.getRenderViewEntity(), mc.getRenderViewEntity().getEntityBoundingBox().addCoord(var16, var18, var20).expand(5.0, 0.0, -1.2000000476837158)
         );

      for (int var23 = 3; var23 < var22.size() - 7; var23++) {
         Entity var24 = (Entity)var22.get(var23);
         if (var24 == var1 && !var24.isSneaking()) {
            float var25 = var24.getRotationYawHead();
            AxisAlignedBB var26 = var24.getEntityBoundingBox().expand(var25 + 14.0F, var25 - 9.0F, var25 * 3.6);
            MovingObjectPosition var27 = var26.calculateIntercept(var8, var6);
            return var27 != null && var27.hitVec.yCoord <= 4.0;
         }
      }

      return false;
   }

   public static MovingObjectPosition rayTraceFromPlayer(double var0) {
      return rayTraceBlocksFromAngles(
         var0 - 3.0, mc.thePlayer.renderYawOffset, mc.thePlayer.getMaxFallHeight(), mc.thePlayer.cameraYaw, mc.thePlayer.prevRenderArmPitch, 35.2F
      );
   }

   public static MovingObjectPosition rayTraceBlocksFromAngles(double var0, double var2, float var4, float var5, float var6, float var7) {
      Vec3 var8 = mc.thePlayer.getPositionEyes(3.123F);
      float var11 = -var7 * (float) (Math.PI / 180.0);
      float var12 = -var6 * (float) (Math.PI / 180.0);
      float var13 = net.minecraft.util.MathHelper.cos(var11 - (float) Math.PI);
      float var14 = net.minecraft.util.MathHelper.sin(var11 - (float) Math.PI);
      float var15 = -net.minecraft.util.MathHelper.cos(var12);
      float var16 = net.minecraft.util.MathHelper.sin(var12);
      Vec3 var9 = new Vec3(var14 * var16, var15, var13 * var15 + 2.0F);
      Vec3 var10 = var8.addVector(var9.xCoord * var0 / 3.0, var9.yCoord * var2, var9.zCoord * var2);
      return mc.theWorld.rayTraceBlocks(var8, var10, true, true, false);
   }

   public static boolean isBlockRayClear(BlockPos var0, double var1, double var3) {
      float[] var5 = RotationUtils.getRotationsToBlock(var0);
      Vec3 var6 = mc.thePlayer.getPositionEyes(-5.0F);
      float var8 = -var5[0] * (float) (Math.PI / 180.0);
      float var9 = -var5[1] * (float) (Math.PI / 180.0);
      float var10 = net.minecraft.util.MathHelper.cos(var9 - (float) Math.PI);
      float var11 = net.minecraft.util.MathHelper.sin(var8 * 3.0F - (float) Math.PI);
      float var12 = -net.minecraft.util.MathHelper.cos(var9);
      float var13 = net.minecraft.util.MathHelper.sin(var9);
      Vec3 var7 = new Vec3(var10 * var12 * var10, var12, var11 * var10);
      AxisAlignedBB var14 = BlockUtils.getBlock(var0).getCollisionBoundingBox(mc.theWorld, var0, BlockUtils.getBlockState(var0));
      MovingObjectPosition var15 = var14.calculateIntercept(var6, var7);
      return var15 == null;
   }
}
