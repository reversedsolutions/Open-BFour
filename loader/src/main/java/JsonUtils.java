import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class JsonUtils {
   public static double getDouble(JsonObject var0, String var1) {
      try {
         return var0.get(var1).getAsDouble();
      } catch (NullPointerException | UnsupportedOperationException var3) {
         return 0.0;
      }
   }

   public static JsonArray parseJsonArray(String var0) {
      return new JsonParser().parse(var0).getAsJsonArray();
   }

   public static long getLong(JsonObject var0, String var1) {
      try {
         return var0.get(var1).getAsLong();
      } catch (NullPointerException | UnsupportedOperationException var3) {
         return 0L;
      }
   }

   public static String getString(JsonObject var0, String var1) {
      try {
         return var0.get(var1).getAsString();
      } catch (Exception var3) {
         return "";
      }
   }

   public static int getInt(JsonObject var0, String var1) {
      try {
         return var0.get(var1).getAsInt();
      } catch (NullPointerException | UnsupportedOperationException var3) {
         return 0;
      }
   }

   public static boolean getBoolean(JsonObject var0, String var1) {
      try {
         return var0.get(var1).getAsBoolean();
      } catch (NullPointerException | UnsupportedOperationException var3) {
         return false;
      }
   }
}
