import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import net.minecraft.client.Minecraft;

public class ClientConfig {
   public String clickGuiPosPrefix;
   public File configDir;
   public String terminalHiddenPrefix;
   public String terminalSizePrefix;
   public String loadedConfigPrefix;
   public String terminalOpenedPrefix;
   public String hypixelApiPrefix;
   public String pasteApiPrefix;
   public String fileName = "config";
   public static Minecraft mc = Minecraft.getMinecraft();
   public File configFile;
   public String terminalPosPrefix;

   public String serializeClickGuiPositions() {
      StringBuilder var1 = new StringBuilder();

      for (CategoryPanel var3 : RavenClient.clickGui.getCategoryList()) {
         var1.append(var3.category.name());
         var1.append("~");
         var1.append(var3.getX());
         var1.append("~");
         var1.append(var3.getY());
         var1.append("~");
         var1.append(var3.isExpanded());
         var1.append("/");
      }

      return var1.substring(0, var1.toString().length() - 2);
   }

   public ClientConfig() {
      this.hypixelApiPrefix = "hypixel-api~ ";
      this.pasteApiPrefix = "paste-api~ ";
      this.clickGuiPosPrefix = "clickgui-pos~ ";
      this.loadedConfigPrefix = "loaded-cfg~ ";
      this.terminalPosPrefix = "terminal-pos~ ";
      this.terminalSizePrefix = "terminal-size~ ";
      this.terminalHiddenPrefix = "terminal-hidden~ ";
      this.terminalOpenedPrefix = "terminal-opened~ ";
      this.configDir = new File(Minecraft.getMinecraft().mcDataDir, "keystrokes");
      if (!this.configDir.exists()) {
         this.configDir.mkdir();
      }

      this.configFile = new File(this.configDir, this.fileName);
      if (!this.configFile.exists()) {
         try {
            this.configFile.createNewFile();
         } catch (IOException var2) {
            var2.printStackTrace();
         }
      }
   }

   public static void loadKeystrokesConfig() {
      try {
         File var0 = new File(mc.mcDataDir + File.separator + "keystrokesmod", "config");
         if (!var0.exists()) {
            return;
         }

         BufferedReader var1 = new BufferedReader(new FileReader(var0));

         String var3;
         for (int var2 = 0; (var3 = var1.readLine()) != null; var2++) {
            switch (var2) {
               case 0:
                  KeystrokesConfig.hudX = Integer.parseInt(var3);
                  break;
               case 1:
                  KeystrokesConfig.hudY = Integer.parseInt(var3);
                  break;
               case 2:
                  KeystrokesConfig.enabled = Boolean.parseBoolean(var3);
                  break;
               case 3:
                  KeystrokesConfig.showMouseButtons = Boolean.parseBoolean(var3);
                  break;
               case 4:
                  KeystrokesConfig.textColorIndex = Integer.parseInt(var3);
                  break;
               case 5:
                  KeystrokesConfig.outline = Boolean.parseBoolean(var3);
            }
         }

         var1.close();
      } catch (Throwable var4) {
         var4.printStackTrace();
      }
   }

   public static void saveKeystrokesConfig() {
      try {
         File var0 = new File(mc.mcDataDir + File.separator + "keystrokesmod", "config");
         if (!var0.exists()) {
            var0.getParentFile().mkdirs();
            var0.createNewFile();
         }

         FileWriter var1 = new FileWriter(var0, false);
         var1.write(
            KeystrokesConfig.hudX
               + "\n"
               + KeystrokesConfig.hudY
               + "\n"
               + KeystrokesConfig.enabled
               + "\n"
               + KeystrokesConfig.showMouseButtons
               + "\n"
               + KeystrokesConfig.textColorIndex
               + "\n"
               + KeystrokesConfig.outline
         );
         var1.close();
      } catch (Throwable var2) {
         var2.printStackTrace();
      }
   }

   void parseClickGuiPositions(String var1) {
      for (String var5 : var1.split("/")) {
         for (CategoryPanel var7 : RavenClient.clickGui.getCategoryList()) {
            if (var5.startsWith(var7.category.name())) {
               List var8 = MiscUtils.toList(var5.split("~"));
               var7.setX(Integer.parseInt((String)var8.get(1)));
               var7.setY(Integer.parseInt((String)var8.get(2)));
               var7.setExpanded(Boolean.parseBoolean((String)var8.get(3)));
            }
         }
      }
   }

   public void loadConfig() {
      for (String var3 : this.readConfigLines()) {
         if (!var3.startsWith(this.hypixelApiPrefix)) {
            if (!var3.startsWith(this.pasteApiPrefix)) {
               if (!var3.startsWith(this.clickGuiPosPrefix)) {
                  if (!var3.startsWith(this.loadedConfigPrefix)) {
                     if (!var3.startsWith("HUDX~ ")) {
                        if (!var3.startsWith("HUDY~ ")) {
                           if (!var3.startsWith(this.terminalPosPrefix)) {
                              if (!var3.startsWith(this.terminalSizePrefix)) {
                                 if (!var3.startsWith(this.terminalOpenedPrefix)) {
                                    if (var3.startsWith(this.terminalHiddenPrefix)) {
                                       try {
                                          ModuleTerminal var4 = (ModuleTerminal)RavenClient.moduleManager.getModuleByClass(ModuleTerminal.class);
                                          var4.setEnabled(!Boolean.parseBoolean(var3.replace(this.terminalHiddenPrefix, "")));
                                       } catch (Exception var7) {
                                       }
                                    }
                                 } else {
                                    try {
                                       RavenClient.clickGui.terminal.expanded = Boolean.parseBoolean(var3.replace(this.terminalOpenedPrefix, ""));
                                    } catch (Exception var8) {
                                    }
                                 }
                              } else {
                                 try {
                                    String[] var13 = var3.replace(this.terminalSizePrefix, "").split(",");
                                    int var5 = Integer.parseInt(var13[0]);
                                    int var6 = Integer.parseInt(var13[1]);
                                    RavenClient.clickGui.terminal.setSize(var5, var6);
                                 } catch (Exception var9) {
                                 }
                              }
                           } else {
                              try {
                                 String[] var14 = var3.replace(this.terminalPosPrefix, "").split(",");
                                 int var15 = Integer.parseInt(var14[0]);
                                 int var16 = Integer.parseInt(var14[1]);
                                 RavenClient.clickGui.terminal.setPosition(var15, var16);
                              } catch (Exception var10) {
                              }
                           }
                        } else {
                           try {
                              ModuleHud.setHudY(Integer.parseInt(var3.replace("HUDY~ ", "")));
                           } catch (Exception var11) {
                              var11.printStackTrace();
                           }
                        }
                     } else {
                        try {
                           ModuleHud.setHudX(Integer.parseInt(var3.replace("HUDX~ ", "")));
                        } catch (Exception var12) {
                           var12.printStackTrace();
                        }
                     }
                  } else {
                     RavenClient.configFileManager.loadConfigByName(var3.replace(this.loadedConfigPrefix, ""));
                  }
               } else {
                  this.parseClickGuiPositions(var3.replace(this.clickGuiPosPrefix, ""));
               }
            } else {
               WebApiUtils.pasteApiToken = var3.replace(this.pasteApiPrefix, "");
            }
         } else {
            WebApiUtils.hypixelApiKey = var3.replace(this.hypixelApiPrefix, "");
            // Offline build: do not validate the API key against Hypixel at startup.
         }
      }
   }

   public void saveConfig() {
      ArrayList<String> var1 = new ArrayList<>();
      var1.add(this.hypixelApiPrefix + WebApiUtils.hypixelApiKey);
      var1.add(this.pasteApiPrefix + WebApiUtils.pasteApiToken);
      var1.add(this.clickGuiPosPrefix + this.serializeClickGuiPositions());
      var1.add(this.loadedConfigPrefix + RavenClient.configFileManager.getCurrentConfig().getName());
      var1.add("HUDX~ " + ModuleHud.getHudX());
      var1.add("HUDY~ " + ModuleHud.getHudY());
      var1.add(this.terminalPosPrefix + RavenClient.clickGui.terminal.getX() + "," + RavenClient.clickGui.terminal.getY());
      var1.add(this.terminalSizePrefix + RavenClient.clickGui.terminal.getWidth() + "," + RavenClient.clickGui.terminal.getHeight());
      var1.add(this.terminalOpenedPrefix + RavenClient.clickGui.terminal.expanded);
      var1.add(this.terminalHiddenPrefix + RavenClient.clickGui.terminal.hidden);
      PrintWriter var2 = null;

      try {
         var2 = new PrintWriter(this.configFile);

         for (String var4 : var1) {
            var2.println(var4);
         }

         var2.close();
      } catch (IOException var5) {
         var5.printStackTrace();
      }
   }

   static void validateHypixelKey() {
      if (!WebApiUtils.isValidHypixelKey(WebApiUtils.hypixelApiKey)) {
         WebApiUtils.hypixelApiKey = "";
      }
   }

   List<String> readConfigLines() {
      ArrayList var1 = new ArrayList();
      Scanner var2 = null;

      try {
         var2 = new Scanner(this.configFile);
      } catch (FileNotFoundException var4) {
         var4.printStackTrace();
      }

      while (var2.hasNextLine()) {
         var1.add(var2.nextLine());
      }

      return var1;
   }
}
