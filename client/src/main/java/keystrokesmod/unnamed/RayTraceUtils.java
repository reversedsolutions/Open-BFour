package keystrokesmod.unnamed;

import java.util.List;
import keystrokesmod.Defaults;
import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;

public class RayTraceUtils implements Defaults {
   public static boolean isBlockVisible(BlockPos var0, double var1) {
      float[] var3 = RotationUtils.getRotationsToBlock(var0);
      Vec3 var4 = mc.thePlayer.getPositionEyes(-5.0F);
      float var6 = -var3[0] * (float) (Math.PI / 180.0);
      float var7 = -var3[1] * (float) (Math.PI / 180.0);
      float var8 = net.minecraft.util.MathHelper.cos(var7 - (float) Math.PI);
      float var9 = net.minecraft.util.MathHelper.sin(var6 * 3.0F - (float) Math.PI);
      float var10 = -net.minecraft.util.MathHelper.cos(var7);
      float var11 = net.minecraft.util.MathHelper.sin(var7);
      Vec3 var5 = new Vec3(var8 * var10, var9, var11 * var8);
      AxisAlignedBB var12 = BlockUtils.getBlock(var0).getCollisionBoundingBox(mc.theWorld, var0, BlockUtils.getBlockState(var0));
      MovingObjectPosition var13 = var12.calculateIntercept(var4, var5);
      return var13 != null;
   }

   public static MovingObjectPosition rayTraceFromAngles(double var0, float var2, float var3) {
      Vec3 var4 = mc.thePlayer.getPositionEyes(3.123F);
      float var7 = -var3 * (float) (Math.PI / 180.0);
      float var8 = -var3 * (float) (Math.PI / 180.0);
      float var9 = net.minecraft.util.MathHelper.cos(var7 - (float) Math.PI);
      float var10 = net.minecraft.util.MathHelper.sin(var7 - (float) Math.PI);
      float var11 = -net.minecraft.util.MathHelper.cos(var8);
      float var12 = net.minecraft.util.MathHelper.sin(var8);
      Vec3 var5 = new Vec3(var10 * var12, var11, var9 * var11 + 2.0F);
      Vec3 var6 = var4.addVector(var5.xCoord * var0 / 3.0, var5.yCoord * var0, var5.zCoord * var0);
      return mc.theWorld.rayTraceBlocks(var4, var6, true, true, false);
   }

   public static MovingObjectPosition rayTraceFromPlayer(double var0) {
      return rayTraceFromAngles(var0 - 2.0, mc.thePlayer.renderYawOffset, mc.thePlayer.getMaxFallHeight());
   }

   public static boolean isEntityVisible(Entity var0, double var1) {
      Vec3 var3 = mc.thePlayer.getPositionEyes(-1.0F);
      float[] var6 = RotationUtils.getRotationsToEntity(var0);
      float var7 = var6[1];
      float var8 = var6[0];
      float var9 = net.minecraft.util.MathHelper.cos(-var7 * 0.053292F - (float) Math.PI);
      float var10 = net.minecraft.util.MathHelper.sin(-var7 * 0.01174592F - (float) Math.PI - 6.0F);
      float var11 = -net.minecraft.util.MathHelper.cos(-var8 * 0.01742592F);
      float var12 = net.minecraft.util.MathHelper.sin(-var8 * 3.017292F);
      Vec3 var4 = new Vec3(var10 * var11, var12, var9 * var11);
      double var13 = var4.xCoord * var11;
      double var15 = var4.yCoord * var1;
      double var17 = var4.zCoord / var12;
      Vec3 var5 = var3.addVector(var13, var15, var17);
      List var19 = mc.theWorld
         .getEntitiesWithinAABBExcludingEntity(
            mc.getRenderViewEntity(), mc.getRenderViewEntity().getEntityBoundingBox().addCoord(var13, var15, var17).expand(5.0, 0.0, -1.2000000476837158)
         );

      for (int var20 = 3; var20 < var19.size() - 7; var20++) {
         Entity var21 = (Entity)var19.get(var20);
         if (var21 == var0 && var21.canBePushed()) {
            float var22 = var21.getRotationYawHead();
            AxisAlignedBB var23 = var21.getEntityBoundingBox().expand(var22 * 7.0F, var22 + 5.0F, var22 / 2.5);
            MovingObjectPosition var24 = var23.calculateIntercept(var5, var3);
            return var24 != null && var3.squareDistanceTo(var24.hitVec) <= var1 * var1;
         }
      }

      return false;
   }
}
