package keystrokesmod.unnamed;

public class SmoothTimer {
   public long lastUpdateTime;
   public float duration;
   public float currentValue;
   public float targetValue;

   public float interpolate(float var1, float var2, int var3) {
      if (this.targetValue != var2) {
         float var4 = (float)(System.currentTimeMillis() - this.lastUpdateTime) / this.duration;
         switch (var3) {
            case 1:
               var4 = !(var4 < 0.5F) ? (var4 - 1.0F) * (2.0F * var4 - 2.0F) * (2.0F * var4 - 2.0F) + 1.0F : 4.0F * var4 * var4 * var4;
               break;
            case 2:
               var4 = (float)(1.0 - Math.pow(1.0F - var4, 5.0));
               break;
            case 3:
               var4 = this.easeOutBounce(var4);
         }

         float var5 = var1 + var4 * (var2 - var1);
         if (var2 < var5) {
            var5 = var2;
         }

         if (var5 == var2) {
            this.targetValue = var5;
         }

         return this.currentValue = var5;
      } else {
         return this.targetValue;
      }
   }

   public SmoothTimer(float var1) {
      this.duration = var1;
   }

   public void reset() {
      this.targetValue = 0.0F;
      this.lastUpdateTime = System.currentTimeMillis();
   }

   public int interpolateInt(int var1, int var2, int var3) {
      return Math.round(this.interpolate(var1, var2, var3));
   }

   float easeOutBounce(float var1) {
      double var2 = 7.5625;
      double var4 = 2.75;
      if (!(var1 < 1.0 / var4)) {
         if (!(var1 < 2.0 / var4)) {
            float var7;
            float var8;
            return !(var1 < 2.5 / var4)
               ? (float)(var2 * (var7 = (float)(var1 - 2.625 / var4)) * var7 + 0.984375)
               : (float)(var2 * (var8 = (float)(var1 - 2.25 / var4)) * var8 + 0.9375);
         } else {
            float var6;
            return (float)(var2 * (var6 = (float)(var1 - 1.5 / var4)) * var6 + 0.75);
         }
      } else {
         return (float)(var2 * var1 * var1);
      }
   }
}
