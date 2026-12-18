package keystrokesmod.unnamed;

public class PlayerMotion {
   public boolean onGround;
   public double y;
   public float yaw;
   public boolean sneaking;
   public boolean sprinting;
   public float pitch;
   public double x;
   public double z;

   public void fromArray(Object[] var1) {
      this.x = (Double)var1[0];
      this.y = (Double)var1[1];
      this.z = (Double)var1[2];
      this.yaw = (Float)var1[3];
      this.pitch = (Float)var1[4];
      this.onGround = (Boolean)var1[5];
      this.sprinting = (Boolean)var1[6];
      this.sneaking = (Boolean)var1[7];
   }

   public PlayerMotion(double var1, double var3, double var5, float var7, float var8, boolean var9, boolean var10, boolean var11) {
      this.x = var1;
      this.y = var3;
      this.z = var5;
      this.yaw = var7;
      this.pitch = var8;
      this.onGround = var9;
      this.sprinting = var10;
      this.sneaking = var11;
   }

   public Object[] toArray() {
      return new Object[]{this.x, this.y, this.z, this.yaw, this.pitch, this.onGround, this.sprinting, this.sneaking};
   }
}
