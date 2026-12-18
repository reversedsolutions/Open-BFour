package keystrokesmod.unnamed;

import net.minecraft.util.BlockPos;
import net.minecraft.util.Vec3;

public class Vec3d {
   public double y;
   public double z;
   public double x;

   public Vec3d(double var1, double var3, double var5) {
      this.x = var1;
      this.y = var3;
      this.z = var5;
   }

   public double getY() {
      return this.y;
   }

   public BlockPos toBlockPos() {
      return new BlockPos(this.x, this.y, this.z);
   }

   public double getX() {
      return this.x;
   }

   public Vec3 toVec3() {
      return new Vec3(this.x, this.y, this.z);
   }

   public Vec3d floor() {
      return new Vec3d(Math.floor(this.x), Math.floor(this.y), Math.floor(this.z));
   }

   public double distanceSqTo(Vec3d var1) {
      return Math.pow(var1.x - this.x, 2.0) + Math.pow(var1.y - this.y, 2.0) + Math.pow(var1.z - this.z, 2.0);
   }

   public Vec3d add(double var1, double var3, double var5) {
      return new Vec3d(this.x + var1, this.y + var3, this.z + var5);
   }

   public double getZ() {
      return this.z;
   }

   public Vec3d addVec(Vec3d var1) {
      return this.add(var1.getX(), var1.getY(), var1.getZ());
   }
}
