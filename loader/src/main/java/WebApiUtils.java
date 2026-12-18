import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class WebApiUtils {
   public static String pasteApiToken = "";
   public static String hypixelApiKey = "";

   public static String httpGet(String var0) {
      String var1 = "";
      HttpURLConnection var2 = null;

      try {
         URL var3 = new URL(var0);
         var2 = (HttpURLConnection)var3.openConnection();
         var1 = readResponse(var2);
      } catch (IOException var7) {
      } finally {
         if (var2 != null) {
            var2.disconnect();
         }
      }

      return var1;
   }

   public static boolean isValidHypixelKey(String var0) {
      String var1 = httpGet("https://api.hypixel.net/key?key=" + var0);
      return !var1.isEmpty() && !var1.contains("Invalid");
   }

   public static List<String> fetchPaste(String var0) {
      try {
         HttpURLConnection var9 = (HttpURLConnection)new URL(var0).openConnection();
         var9.setRequestProperty("X-Auth-Token", pasteApiToken);
         var9.setRequestMethod("GET");
         var9.setDoOutput(true);
         var9.connect();
         ArrayList var2 = new ArrayList();
         BufferedReader var3 = new BufferedReader(new InputStreamReader(var9.getInputStream()));
         JsonParser var4 = new JsonParser();
         JsonObject var5 = (JsonObject)var4.parse(var3.readLine());
         JsonObject var6 = var5.getAsJsonObject("paste");
         var2.add("true");
         JsonObject var7 = (JsonObject)var6.getAsJsonArray("sections").get(0);
         var2.add(var7.get("name") + "");
         var2.add(var7.get("contents") + "");
         var9.disconnect();
         return var2;
      } catch (Exception var8) {
         var8.printStackTrace();
         ArrayList var1 = new ArrayList();
         var1.add("false");
         return var1;
      }
   }

   public static String readResponse(HttpURLConnection var0) {
      if (var0 != null) {
         try {
            BufferedReader var1 = new BufferedReader(new InputStreamReader(var0.getInputStream()));

            String var2;
            try {
               StringBuilder var3 = new StringBuilder();

               String var4;
               while ((var4 = var1.readLine()) != null) {
                  var3.append(var4);
               }

               String var5 = var3.toString();
               var0.disconnect();
               var2 = var5;
            } finally {
               var1.close();
            }

            return var2;
         } catch (Exception var10) {
         }
      }

      return "";
   }

   public static boolean isHttpUrl(String var0) {
      return var0.startsWith("http") && var0.contains(".") && var0.contains("://");
   }

   public static String buildPasteUrl(String var0) {
      StringBuilder var1 = new StringBuilder();
      var1.append("https://api.paste.ee/v1/pastes/");
      var1.append(var0.split("/")[((String[])var0.split("/")).length - 1]);
      return var1.toString();
   }

   public static boolean isPasteEeUrl(String var0) {
      return isHttpUrl(var0) && var0.contains("paste.ee");
   }

   public static String uploadPaste(String var0, String var1) {
      try {
         HttpURLConnection var2 = (HttpURLConnection)new URL("https://api.paste.ee/v1/pastes/").openConnection();
         var2.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
         var2.setRequestProperty("X-Auth-Token", pasteApiToken);
         var2.setRequestMethod("POST");
         var2.setDoOutput(true);
         var2.connect();
         String var5 = "{\"description\":\"Raven B+ Config\",\"expiration\":\"never\",\"sections\":[{\"name\":\"TitleGoesHere\",\"syntax\":\"text\",\"contents\":\"BodyGoesHere\"}]}"
            .replace("TitleGoesHere", var0)
            .replace("BodyGoesHere", var1)
            .replace("\\", "");

         try (OutputStream var3 = var2.getOutputStream()) {
            var3.write(var5.getBytes(StandardCharsets.UTF_8));
            var3.flush();
         }

         var2.disconnect();
         BufferedReader var6 = new BufferedReader(new InputStreamReader(var2.getInputStream()));
         JsonParser var7 = new JsonParser();
         JsonObject var8 = (JsonObject)var7.parse(var6.readLine());
         return var8.get("link").toString().replace("\"", "");
      } catch (Exception var17) {
         return "";
      }
   }
}
