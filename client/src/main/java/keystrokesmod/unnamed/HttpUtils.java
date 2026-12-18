package keystrokesmod.unnamed;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;

public class HttpUtils {
   public static String apiKey = "";

   public static boolean isValidApiKey(String var0) {
      String var1 = httpGet("https://api.hypixel.net/key?key=" + var0);
      return !var1.isEmpty() && !var1.contains("Invalid API");
   }

   public static String sendHttpRequest(String var0, List<String[]> var1, int var2, int var3, boolean var4) {
      String var6 = "";
      HttpURLConnection var7 = null;

      try {
         URL var5 = new URL(var0);
         var7 = (HttpURLConnection)var5.openConnection();
         var7.setConnectTimeout(var2);
         var7.setReadTimeout(var3);
         var7.setRequestProperty(
            "User-Agent", "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.37 (KHTML, like Gecko) Chrome/51.0.2705.103 Safari/537.37"
         );
         if (var1 != null && !var1.isEmpty()) {
            for (String[] var9 : var1) {
               var7.setRequestProperty(var9[0], var9[1]);
            }
         }

         var6 = readResponse(var7, var4);
      } catch (IOException var13) {
      } finally {
         if (var7 != null) {
            var7.disconnect();
         }
      }

      return var6;
   }

   public static String httpGetWithHeaders(String var0, List<String[]> var1, boolean var2) {
      return sendHttpRequest(var0, var1, 10000, 10000, var2);
   }

   public static String httpGet(String var0) {
      return httpRequest(var0, false);
   }

   static String readResponse(HttpURLConnection var0, boolean var1) {
      if (var0 != null) {
         try (BufferedReader var2 = new BufferedReader(new InputStreamReader(var0.getInputStream()))) {
            StringBuilder var5 = new StringBuilder();

            String var4;
            while ((var4 = var2.readLine()) != null) {
               var5.append(var4 + (!var1 ? "" : "\n"));
            }

            if (!var1) {
               return var5.toString();
            }

            return var5.toString().trim();
         } catch (IOException var21) {
         }
      }

      return "";
   }

   public static String httpRequest(String var0, boolean var1) {
      String var3 = "";
      HttpURLConnection var4 = null;

      try {
         URL var2 = new URL(var0);
         var4 = (HttpURLConnection)var2.openConnection();
         var4.setConnectTimeout(10000);
         var4.setReadTimeout(10000);
         var3 = readResponse(var4, var1);
      } catch (IOException var9) {
      } finally {
         if (var4 != null) {
            var4.disconnect();
         }
      }

      return var3;
   }
}
