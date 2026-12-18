public class MathUtils {
   public static double randomDouble(double var0, double var2) {
      return var0 + (var2 - var0) * Math.random();
   }

   public static int randomInt(int var0, int var1) {
      return (int)(Math.random() * (var1 - var0 + 1)) + var0;
   }

   public static double round(double var0, int var2) {
      if (var2 != 0) {
         double var3 = Math.pow(10.0, var2);
         return Math.round(var0 * var3) / var3;
      } else {
         return Math.round(var0);
      }
   }
}
