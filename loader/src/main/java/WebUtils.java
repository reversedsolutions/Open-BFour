import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.renderer.texture.TextureUtil;
import org.apache.commons.io.IOUtils;
import xyz.daikirai.raven.Defaults;

public class WebUtils implements Defaults {
   public static Pattern metaImagePattern = Pattern.compile("<meta property=\"(?:og:image|twitter:image)\" content=\"(?<url>.+?)\".*?/?>");
   public static Pattern imgSrcPattern = Pattern.compile("<img.*?src=\"(?<url>.+?)\".*?>");

   public static BufferedImage fetchImage(String var0) {
      HttpURLConnection var1 = null;

      BufferedImage var16;
      try {
         var1 = (HttpURLConnection)new URL(var0).openConnection();
         var1.setRequestMethod("GET");
         var1.setUseCaches(true);
         var1.setInstanceFollowRedirects(true);
         if (var0.contains("imgur")) {
            var1.addRequestProperty("Referer", "https://imgur.com/");
         }

         var1.setRequestProperty(
            "User-Agent",
            "Mozilla/5.0 (Windows; U; Windows NT 10.4; Win64; x64; en-US) AppleWebKit/602.31 (KHTML, like Gecko) Chrome/50.0.1097.205 Safari/602.0 Edge/17.27902"
         );
         var1.setDoOutput(true);
         var1.connect();
         InputStream var2 = var1.getInputStream();

         label170: {
            BufferedImage var18;
            try {
               label164: {
                  if (var1.getHeaderField("Content-Type").contains("text/html")) {
                     String var3 = IOUtils.toString(var2);
                     String var4 = "";
                     Matcher var5;
                     if (!(var5 = metaImagePattern.matcher(var3)).find()) {
                        if ((var5 = imgSrcPattern.matcher(var3)).find()) {
                           var4 = var5.group("url");
                        }
                     } else {
                        var4 = var5.group("url");
                     }

                     if (var4.startsWith("/")) {
                        URL var6 = new URL(var0);
                        var4 = var6.getProtocol() + "://" + var6.getHost() + var4;
                     }

                     if (!var4.isEmpty()) {
                        var1.disconnect();
                        var18 = fetchImage(var4);
                        break label164;
                     }
                  }

                  var16 = TextureUtil.readBufferedImage(var2);
                  break label170;
               }
            } catch (Throwable var13) {
               if (var2 != null) {
                  try {
                     var2.close();
                  } catch (Throwable var12) {
                     var13.addSuppressed(var12);
                  }
               }

               throw var13;
            }

            if (var2 != null) {
               var2.close();
            }

            return var18;
         }

         if (var2 != null) {
            var2.close();
         }
      } catch (Exception var14) {
         return null;
      } finally {
         if (var1 != null) {
            var1.disconnect();
         }
      }

      return var16;
   }

   public static String fetchText(String var0) {
      String var2 = "";
      HttpURLConnection var3 = null;

      try {
         URL var1 = new URL(var0);
         var3 = (HttpURLConnection)var1.openConnection();
         var3.setConnectTimeout(8000);
         var3.setReadTimeout(8000);
         var3.setRequestProperty(
            "User-Agent",
            "Mozilla/5.0 (Windows; U; Windows NT 10.4; Win64; x64; en-US) AppleWebKit/602.31 (KHTML, like Gecko) Chrome/50.0.1097.205 Safari/602.0 Edge/17.27902"
         );
         var2 = readResponse(var3);
      } catch (IOException var8) {
      } finally {
         if (var3 != null) {
            var3.disconnect();
         }
      }

      return var2;
   }

   public static String readResponse(HttpURLConnection var0) {
      if (var0 != null) {
         try {
            BufferedReader var1 = new BufferedReader(new InputStreamReader(var0.getInputStream()));

            String var4;
            try {
               StringBuilder var3 = new StringBuilder();

               String var2;
               while ((var2 = var1.readLine()) != null) {
                  var3.append(var2);
               }

               var4 = var3.toString();
            } catch (Throwable var6) {
               try {
                  var1.close();
               } catch (Throwable var5) {
                  var6.addSuppressed(var5);
               }

               throw var6;
            }

            var1.close();
            return var4;
         } catch (IOException var7) {
         }
      }

      return "";
   }
}
