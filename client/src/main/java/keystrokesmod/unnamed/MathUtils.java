package keystrokesmod.unnamed;

import java.util.Arrays;
import java.util.function.Function;

public class MathUtils {
   public static int getDigitCount(int var0) {
      return String.valueOf(var0).length();
   }

   public static double randomDouble(double var0) {
      return var0 * Math.random();
   }

   public static double randomRangeDouble(double var0, double var2) {
      return var0 + (var2 - var0) * Math.random();
   }

   public static String formatWithCommas(String var0) {
      if (var0.length() > 3) {
         String[] var1 = var0.split("\\.");
         String var2 = "(\\d)(?=(\\d{3})+$)";
         if (var1.length != 2) {
            return var0.replaceAll(var2, "$1,");
         } else {
            return var1[0].length() > 3 ? var1[0].replaceAll(var2, "$1,") + "." + var1[1] : var0;
         }
      } else {
         return var0;
      }
   }

   public static <T, R extends String> String[] mapToStringArray(T[] var0, Function<T, R> var1) {
      return (String[])Arrays.stream(var0).map(var1).toArray(MathUtils::newStringArray);
   }

   public static float randomRangeFloat(float var0, float var1) {
      return (float)(var0 + (var1 - var0) * Math.random());
   }

   public static float randomFloat(float var0) {
      return (float)(var0 * Math.random());
   }

   public static String formatNumber(double var0, boolean var2) {
      String var3;
      if (var0 % 1.0 != 0.0) {
         var3 = String.valueOf(var0);
      } else {
         var3 = String.valueOf((int)var0);
      }

      if (var2) {
         var3 = formatWithCommas(var3);
      }

      return var3;
   }

   static String[] newStringArray(int var0) {
      return new String[var0];
   }
}
