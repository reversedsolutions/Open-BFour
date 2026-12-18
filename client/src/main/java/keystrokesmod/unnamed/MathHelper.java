package keystrokesmod.unnamed;

public class MathHelper {
   public static void initRenderTables() {
      Render2DUtils.initTrigTables();
   }

   public static boolean exceedsThreshold(double var0, double var2, double var4) {
      return Math.abs(var0 - var2) > var4;
   }
}
