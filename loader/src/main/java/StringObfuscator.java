/**
 * Java-visible view of the string obfuscator used by the reconstructed source.
 *
 * <p>The JNIC native library was compiled against the original obfuscated
 * StringObfuscator class and its NativeBridge inner thread helper. Those
 * original class files are kept in {@code loader/native-overlay/} and are
 * overlaid into the remapped jar by the {@code remapNativeNames} Gradle task
 * after name remapping, because the deobfuscated baseline dropped the
 * native-facing fields and methods (including the static string field that
 * native {@code downloadUpdate} looks up). Do not remove that overlay unless
 * the native library is replaced as well.
 */
import java.util.Random;

public class StringObfuscator {
   public static Random random = new Random();

   public static int wrapCharCode(int var0) {
      if (var0 <= 126) {
         if (var0 < 32) {
            var0 = 126 - (32 - var0) + 1;
         }
      } else {
         var0 = 32 + (var0 - 126) - 1;
      }

      return var0;
   }

   public static String transformString(String var0) {
      if (var0.isEmpty()) {
         return "";
      }

      StringBuilder var1 = new StringBuilder(var0);
      if (var1.length() > 1) {
         char var2 = var1.charAt(0);
         var1.setCharAt(0, var1.charAt(var1.length() - 1));
         var1.setCharAt(var1.length() - 1, var2);
      }

      char[] var9 = var1.toString().toCharArray();

      for (int var3 = 0; var3 < var9.length; var3++) {
         if (var3 % 2 != 0) {
            int var4 = wrapCharCode(var9[var3] + 9);
            var1.setCharAt(var3, (char)var4);
         }
      }

      String var10 = "";

      for (int var7 : var1.reverse().toString().toCharArray()) {
         int var8 = wrapCharCode(var7 - 16);
         var10 = var10 + (char)var8;
      }

      return var10;
   }
}
