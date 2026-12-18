import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.util.StringUtils;
import org.lwjgl.Sys;

public class MiscUtils {
   public static String getRandomElement(String[] var0) {
      return var0[StringObfuscator.random.nextInt(var0.length)];
   }

   public static double roundToDecimals(double var0, int var2) {
      if (var2 != 0) {
         double var3 = Math.pow(10.0, var2);
         return Math.round(var0 * var3) / var3;
      } else {
         return Math.round(var0);
      }
   }

   public static String joinStrings(String[] var0, String var1) {
      if (var0 == null) {
         return "";
      }

      if (var0.length <= 1) {
         return "";
      }

      StringBuilder var2 = new StringBuilder(var0[0]);

      for (int var3 = 1; var3 < var0.length; var3++) {
         var2.append(var1).append(var0[var3]);
      }

      return var2.toString();
   }

   public static String capitalize(String var0) {
      return var0.substring(0, 1).toUpperCase() + var0.substring(1);
   }

   public static ArrayList<String> toArrayList(String[] var0) {
      return new ArrayList<>(Arrays.asList(var0));
   }

   public static String stripFormattingChars(String var0) {
      char[] var1 = StringUtils.stripControlCodes(var0).toCharArray();
      StringBuilder var2 = new StringBuilder();

      for (char var6 : var1) {
         if (var6 < 127 && var6 > 20) {
            var2.append(var6);
         }
      }

      return var2.toString();
   }

   public static List<String> toList(String[] var0) {
      ArrayList var1 = new ArrayList();
      Collections.addAll(var1, var0);
      return var1;
   }

   public static int getJsonInt(JsonObject var0, String var1) {
      try {
         return var0.get(var1).getAsInt();
      } catch (NullPointerException var3) {
         return 0;
      }
   }

   public static long getCurrentTimeMillis() {
      return Sys.getTime() * 1000L / Sys.getTimerResolution();
   }

   public static JsonObject parseJsonObject(String var0) {
      return new JsonParser().parse(var0).getAsJsonObject();
   }

   public static int randomInt(double var0, double var2) {
      return (int)(Math.random() * (var2 - var0) + var0);
   }

   public static String getCurrentDateTime() {
      DateTimeFormatter var0 = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
      LocalDateTime var1 = LocalDateTime.now();
      return var0.format(var1);
   }

   public static int indexOf(String var0, String[] var1) {
      for (int var2 = 0; var2 < var1.length; var2++) {
         if (var1[var2].equals(var0)) {
            return var2;
         }
      }

      return -1;
   }

   public static Random getRandom() {
      return StringObfuscator.random;
   }
}
