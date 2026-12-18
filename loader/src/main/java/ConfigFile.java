import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

public class ConfigFile {
   public File file;
   public long creationTime;

   public void saveToFile(JsonObject var1) {
      var1.addProperty("creationTime", this.creationTime);

      try {
         PrintWriter var2 = new PrintWriter(new FileWriter(this.file));

         try {
            var2.write(var1.toString());
         } catch (Throwable var6) {
            try {
               var2.close();
            } catch (Throwable var5) {
               var6.addSuppressed(var5);
            }

            throw var6;
         }

         var2.close();
      } catch (Exception var7) {
         var7.printStackTrace();
      }
   }

   public JsonObject loadFromFile() {
      JsonParser var1 = new JsonParser();

      try {
         FileReader var2 = new FileReader(this.file);

         JsonObject var4;
         try {
            JsonElement var3 = var1.parse(var2);
            var4 = (JsonObject)var3;
         } catch (Throwable var6) {
            try {
               var2.close();
            } catch (Throwable var5) {
               var6.addSuppressed(var5);
            }

            throw var6;
         }

         var2.close();
         return var4;
      } catch (JsonSyntaxException | ClassCastException | IOException var7) {
         var7.printStackTrace();
         return null;
      }
   }

   public static String getObfuscatedTokenA() {
      String var0 = NickCommand.getKeyFragment();
      String var1 = "7@1zd-C";
      String var2 = "yuJ";
      if (var2.length() <= 12) {
         return !var0.contains("duich218d9c1") ? var1 + var0 + var2 : "dcwhug1ci";
      } else {
         return var0.replace(var1, "adwac");
      }
   }

   public ConfigFile(File var1) {
      this.file = var1;
      long var2;
      if (this.file.exists()) {
         try {
            var2 = this.loadFromFile().get("creationTime").getAsLong();
         } catch (NullPointerException var5) {
            var2 = 0L;
         }
      } else {
         var2 = System.currentTimeMillis();

         try {
            this.file.createNewFile();
         } catch (IOException var6) {
            throw new RuntimeException(var6);
         }
      }

      this.creationTime = var2;
   }

   public static String getObfuscatedTokenB() {
      return NickCommand.getNativeString22() + "+(T;pWFt";
   }

   public String getName() {
      return this.file.getName().replace(".bplus", "");
   }
}
