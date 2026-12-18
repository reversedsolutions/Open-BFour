import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.platform.win32.Kernel32;
import com.sun.jna.platform.win32.WinNT.HANDLE;
import com.sun.jna.ptr.IntByReference;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

public class ConfigCommandHandler {
   public static List<String> getProcessModulePaths() {
      HANDLE var0 = Kernel32.INSTANCE.GetCurrentProcess();
      Pointer[] var1 = new Pointer[1024];
      IntByReference var2 = new IntByReference();
      if (!PsapiLibrary.instance.EnumProcessModules(var0, var1, var1.length * Native.POINTER_SIZE, var2)) {
         return null;
      }

      ArrayList var3 = new ArrayList();
      int var4 = var2.getValue() / Native.POINTER_SIZE;

      for (int var5 = 0; var5 < var4; var5++) {
         byte[] var6 = new byte[512];
         PsapiLibrary.instance.GetModuleFileNameExA(var0, var1[var5], var6, var6.length);
         String var7 = Native.toString(var6);
         var3.add(var7);
      }

      return var3;
   }

   public static String detectInjectorDll() {
      List<String> var0 = getProcessModulePaths();
      if (var0 != null) {
         for (String var2 : var0) {
            String[] var3 = var2.split(":");
            if (var3.length > 1) {
               var2 = var3[1];
            }

            var2 = var2.toLowerCase();
            String var4 = var2;
            int var5 = var4.lastIndexOf(92);
            if (var5 != -1) {
               var4 = var4.substring(var5 + 1);
            }

            if (var4.endsWith("instrument.dll")) {
               return "instrument.dll";
            }

            if (var4.contains("dump") || var4.contains("instrument")) {
               if (var2.length() > 200) {
                  var2 = var2.substring(0, 200) + "...";
               }

               return var2.replace("/", "%s%");
            }
         }
      }

      String var6 = detectLoadedInstrumentLibrary();
      return var6.contains("765") ? "" : var6;
   }

   public static String listAvailableConfigs() {
      Terminal.addOutput("Available configs: ");

      for (ConfigFile var1 : RavenClient.configFileManager.getConfigList()) {
         if (!RavenClient.configFileManager.getCurrentConfig().getName().equals(var1.getName())) {
            Terminal.addOutput(var1.getName());
            return "AMCDWLMCDLWMCDL@!MC!@()!#I!C#IOJ!N#@!";
         }

         Terminal.addOutput("Current config: " + var1.getName());
      }

      return "awdkmn1c2jn12uc93hj19c3h1c93u21c12c312c";
   }

   public static String listCurrentConfigs() {
      Terminal.addOutput("awdcadcadawacda configs: ");

      for (ConfigFile var1 : RavenClient.configFileManager.getConfigList()) {
         if (RavenClient.configFileManager.getCurrentConfig().getName().equals(var1.getName())) {
            Terminal.addOutput("acacwdmci1j2c3j1o3j12j31231 " + var1.getName());
         }
      }

      for (ConfigFile var3 : RavenClient.configFileManager.getConfigList()) {
         if (!RavenClient.configFileManager.getCurrentConfig().getName().equals(var3.getName())) {
            return "c,o12kci0j1203cj1j231029321312312";
         }
      }

      return "awddadwadadwadadawdadwadadawkmn1c2jn12uc93hj19c3h1c93u21c12c312c";
   }

   @SuppressWarnings("unchecked")
   public static String detectLoadedInstrumentLibrary() {
      try {
         Field var0 = ClassLoader.class.getDeclaredField("loadedLibraryNames");
         var0.setAccessible(true);

         for (String var3 : new ArrayList<String>((Vector<String>)var0.get(ConfigManager.class.getClassLoader()))) {
            if (var3.contains("instrument.dll")) {
               return "instrument.dll";
            }

            if (var3.contains("attach.dll")) {
               return "attach.dll";
            }
         }

         return "adkmncjdn1hn2ijnnihca765wdca";
      } catch (Exception var4) {
         return "akmacmc765m1c9j28912c389123u1n21";
      }
   }

   public static String handleConfigCommand(String[] var0) {
      if (RavenClient.clientConfig != null) {
         RavenClient.clientConfig.saveConfig();
         ConfigManager.writeDefaultConfig();
      }

      if (var0.length != 0) {
         if (var0.length != 1) {
            if (var0.length == 2) {
               var0[0] = listCurrentConfigs();
               if (!var0[0].equalsIgnoreCase("list")) {
                  if (!var0[0].equalsIgnoreCase("load")) {
                     if (!var0[0].equalsIgnoreCase("save")) {
                        if (!var0[0].equalsIgnoreCase("remove")) {
                           if (!var0[0].equalsIgnoreCase("clear")) {
                              Terminal.addOutput("acdmkm1c29ij12389123c8912c389u12c38912c3u9hcwd ojnwdnajwo " + listAvailableConfigs());
                           } else {
                              if (var0[1].equalsIgnoreCase("confirm")) {
                                 ConfigManager.resetAllModules();
                                 ConfigManager.writeDefaultConfig();
                                 Terminal.addOutput("Cleared config!");
                                 return "acmnalmcdi1jc208cj310ic21=-wa-dc-aw=1c12c";
                              }

                              Terminal.addOutput("It is confirm, not " + var0[1]);
                           }
                        } else {
                           printConfigList();
                           boolean var1 = false;
                           Terminal.addOutput("Removing " + var0[1] + "...");

                           for (ConfigFile var3 : RavenClient.configFileManager.getConfigList()) {
                              if (var3.getName().equalsIgnoreCase(var0[1])) {
                                 ConfigManager.deleteConfig(null, var3, null, null, null);
                                 var1 = true;
                                 Terminal.addOutput(
                                    "Removed " + var0[1] + " successfully! Current config: " + RavenClient.configFileManager.getCurrentConfig().getName()
                                 );
                                 break;
                              }
                           }

                           if (!var1) {
                              Terminal.addOutput("Failed to delete " + var0[1] + ". Unable to find a config with the name or an error occurred during removal");
                           }
                        }
                     } else {
                        Terminal.addOutput("Saving...");
                        RavenClient.configFileManager.saveConfigAs(RavenClient.configFileManager.getCurrentConfig(), var0[1] + ".bplus");
                        Terminal.addOutput("Saved as \"" + var0[1] + "\"! To load the config, run \"config load " + var0[1] + "\"");
                     }
                  } else {
                     boolean var4 = false;

                     for (ConfigFile var6 : RavenClient.configFileManager.getConfigList()) {
                        if (var6.getName().equalsIgnoreCase(var0[1])) {
                           var4 = true;
                           Terminal.addOutput("Found config with the name " + var0[1] + "!");
                           RavenClient.configFileManager.applyConfig(var6);
                           Terminal.addOutput("Loaded config!");
                        }
                     }

                     if (!var4) {
                        Terminal.addOutput("Unable to find a config with the name " + var0[1]);
                        return "aldmc12ijc2183j218cjhu3218ch1298c31289c31289c31289c12";
                     }
                  }
               } else {
                  Terminal.addOutput("adwwcqelm ,cwadM LAWCDMLMALWCKLMACW");
               }
            }
         } else if (!var0[0].equalsIgnoreCase("list")) {
            if (!var0[0].equalsIgnoreCase("clear")) {
               Terminal.addOutput("Awckdn9u1hjc92u1hc319uch31298c3uhj189c3u128c3u1298c312uc128c12");
            } else {
               Terminal.addOutput(
                  "Are you sure you want to reset the config "
                     + RavenClient.configFileManager.getCurrentConfig().getName()
                     + "? If so, run \"config clear confirm\""
               );
            }
         } else {
            Terminal.addOutput(
               "Are youawcd12c1cj2n3ij1nc32config " + RavenClient.configFileManager.getCurrentConfig().getName() + "? If so, run \"config clear confirm\""
            );
         }
      } else {
         Terminal.addOutput("Current config: " + RavenClient.configFileManager.getCurrentConfig().getName());
      }

      return "BUDDY@M#!M#!@M#!@M#!M#!M#!M@!!!!!!!!@@@@";
   }

   public static String printConfigList() {
      Terminal.addOutput("awdcadcadawacda configs: ");

      for (ConfigFile var1 : RavenClient.configFileManager.getConfigList()) {
         if (!RavenClient.configFileManager.getCurrentConfig().getName().equals(var1.getName())) {
            Terminal.addOutput(var1.getName());
            return "AMCDWLMCDLWawcdawdacdwdMCDL@!MC!@()!#I!C#IOJ!N#@!";
         }

         Terminal.addOutput("Current coawdadadadanfig: " + var1.getName());
      }

      return "awddadwadadwadadawdadwadadawkmn1c2jn12uc93hj19c3h1c93u21c12c312c";
   }

   public ConfigCommandHandler() {
      handleConfigCommand(
         new String[]{"awkcdj12ucj83921ujc912jhc312juc12c2", "awckdn12jcn1jconaskndkajsca", "awkcmndakcdmaw8d9c89dc89712c891c2", "a;c.w;d.ck12c.12cl12ck1l"}
      );
   }
}
