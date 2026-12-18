package keystrokesmod.unnamed;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import keystrokesmod.Defaults;

public class ClientConfigIO implements Defaults {
   public static String rootDirectory = mc.mcDataDir + File.separator + "keystrokes";
   public static String modDirectory = rootDirectory + "mod";

   public static void loadKeystrokesConfig() {
      try {
         File var0 = new File(modDirectory, "config");
         if (!var0.exists()) {
            return;
         }

         BufferedReader var1 = new BufferedReader(new FileReader(var0));
         int var2 = 0;

         String var3;
         while ((var3 = var1.readLine()) != null) {
            var2++;
            switch (var2) {
               case 1:
                  KeystrokesSettings.x = Integer.parseInt(var3);
                  break;
               case 2:
                  KeystrokesSettings.y = Integer.parseInt(var3);
                  break;
               case 3:
                  KeystrokesSettings.colorIndex = Integer.parseInt(var3);
                  break;
               case 4:
                  KeystrokesSettings.showMouseButtons = Boolean.parseBoolean(var3);
                  break;
               case 5:
                  KeystrokesSettings.enabled = Boolean.parseBoolean(var3);
                  break;
               case 6:
                  KeystrokesSettings.outline = Boolean.parseBoolean(var3);
            }
         }

         var1.close();
      } catch (Exception var4) {
      }
   }

   public static void saveApiConfig() {
      try {
         File var0 = new File(rootDirectory, "config.txt");
         if (!var0.exists()) {
            var0.getParentFile().mkdirs();
            var0.createNewFile();
         }

         FileWriter var1 = new FileWriter(var0, false);
         var1.write("api: " + HttpUtils.apiKey + "\n");
         var1.close();
      } catch (Exception var2) {
      }
   }

   public static void saveKeystrokesConfig() {
      try {
         File var0 = new File(modDirectory, "config");
         if (!var0.exists()) {
            var0.getParentFile().mkdirs();
            var0.createNewFile();
         }

         FileWriter var1 = new FileWriter(var0, false);
         var1.write(
            KeystrokesSettings.x
               + "\n"
               + KeystrokesSettings.y
               + "\n"
               + KeystrokesSettings.colorIndex
               + "\n"
               + KeystrokesSettings.showMouseButtons
               + "\n"
               + KeystrokesSettings.enabled
               + "\n"
               + KeystrokesSettings.outline
         );
         var1.close();
      } catch (Exception var2) {
      }
   }

   public static void loadConfig() {
      File var0 = new File(rootDirectory, "config.txt");
      boolean var1 = false;
      if (var0.exists()) {
         try {
            BufferedReader var2 = new BufferedReader(new FileReader(var0));

            String var3;
            while ((var3 = var2.readLine()) != null) {
               if (var3.contains(": ")) {
                  String[] var4 = var3.split(": ");
                  if (var4.length > 1 && var3.startsWith("api:")) {
                     HttpUtils.apiKey = var4[1];
                  }
               }
            }

            var2.close();
            var1 = true;
         } catch (Exception var5) {
         }
      }

      if (!var1) {
         saveApiConfig();
      }

      ProfileManager.loadProfiles();
      ScriptManager.loadScripts();
   }

   static void validateApiKey() {
      if (!HttpUtils.isValidApiKey(HttpUtils.apiKey)) {
         HttpUtils.apiKey = "";
      }
   }
}
