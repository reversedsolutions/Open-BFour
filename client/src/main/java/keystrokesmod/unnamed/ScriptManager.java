package keystrokesmod.unnamed;

import java.awt.Color;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.scripts.Manager_C0141;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.module.setting.TextSetting;
import net.minecraftforge.common.MinecraftForge;

public class ScriptManager {
   public static String classpath = "";
   public static boolean scriptsLoading = false;
   public static String scriptHookClass = "";
   public static String scriptBaseClass = "";
   public static HashMap<Script, Module> scripts = new HashMap<>();
   public static EventHandler scriptEventListener;
   public static int failedScriptCount;
   public static String obfuscationString = "awdcnj12hci3h12i3";
   public static boolean firstLoad = true;
   public static String obfuscationKey = "KxJ123@!N@mdAMW";
   public static int loadedScriptCount;
   public static String compileDirectory = System.getProperty("java.io.tmpdir") + "cmyfwsgke2sl";
   public static List<String> defaultImports = Arrays.asList(
      Color.class.getName(),
      List.class.getName(),
      ArrayList.class.getName(),
      Arrays.class.getName(),
      Map.class.getName(),
      HashMap.class.getName(),
      HashSet.class.getName(),
      ConcurrentHashMap.class.getName(),
      LinkedHashMap.class.getName(),
      Collections.class.getName(),
      Iterator.class.getName(),
      Comparator.class.getName(),
      AtomicBoolean.class.getName(),
      AtomicInteger.class.getName(),
      AtomicLong.class.getName(),
      Random.class.getName(),
      Pattern.class.getName(),
      Matcher.class.getName()
   );
   public static int lineOffset = ScriptManager.defaultImports.size() + 2;
   public static Script currentScript;
   public static HashSet<String> blockedPatterns = new HashSet<>(
      Arrays.asList(
         "java.",
         "javax.",
         "sun.",
         "com.",
         "jdk.",
         "System.",
         "Runtime.",
         "ProcessBuilder(",
         "Thread.",
         "ClassLoader.",
         "ClassLoader(",
         "Class.",
         "Package.",
         "StackWalker.",
         ".getClass(",
         ".getSuperclass(",
         ".getPackage(",
         ".getMethods(",
         ".getDeclaredMethods(",
         ".getFields(",
         ".getDeclaredFields(",
         ".getConstructors(",
         ".getDeclaredConstructors(",
         ".getMethod(",
         ".getDeclaredMethod(",
         ".getField(",
         ".getDeclaredField(",
         ".getConstructor(",
         ".getDeclaredConstructor(",
         ".printStackTrace(",
         ".getStackTrace("
      )
   );
   public static List<Object[]> pendingSettings = new ArrayList<>();

   public static void invokeEvent(String var0, Object... var1) {
      for (Entry var3 : scripts.entrySet()) {
         if (((Module)var3.getValue()).isEnabled()) {
            ((Script)var3.getKey()).invokeVoid(var0, var1);
         }
      }
   }

   static boolean isSourceSafe(String var0) {
      var0 = var0.replaceAll("\\s+", "");

      for (String var2 : blockedPatterns) {
         if (var0.contains(var2)) {
            return false;
         }
      }

      return true;
   }

   public static void enableScript(Script var0) {
      if (scriptEventListener == null) {
         ReflectionManager.invokeStaticMethod(scriptBaseClass, "protected_setupCache", void.class);
         KeystrokesMod.registerListener(scriptEventListener = new EventHandler());
      }

      var0.invokeVoid("onEnable");
   }

   public static void disableScript(Script var0) {
      if (scriptEventListener != null) {
         boolean var1 = true;

         for (Entry var3 : scripts.entrySet()) {
            if (((Module)var3.getValue()).isEnabled()) {
               var1 = false;
               break;
            }
         }

         if (var1) {
            MinecraftForge.EVENT_BUS.unregister(scriptEventListener);
            scriptEventListener = null;
            ReflectionManager.invokeStaticMethod(scriptBaseClass, "protected_resetCache", void.class, false);
         }
      }

      var0.invokeVoid("onDisable");
   }

   public static void loadScripts() {
      failedScriptCount = 0;
      loadedScriptCount = 0;
      if (classpath.isEmpty()) {
         obfuscationString = obfuscationString + "adkmmwkcmkdcm12".length() + "adkwm1828218912";
      } else if (!scriptsLoading && Manager_C0141.javaCompiler != null) {
         scriptsLoading = true;
         if (!firstLoad) {
            Iterator var0 = scripts.entrySet().iterator();

            while (var0.hasNext()) {
               Entry var1 = (Entry)var0.next();
               ((Script)var1.getKey()).unload(false);
               var0.remove();
            }
         } else {
            firstLoad = false;
            File var9 = new File(compileDirectory);
            if (var9.exists() && var9.isDirectory()) {
               File[] var11 = var9.listFiles();
               if (var11 != null) {
                  for (File var5 : var11) {
                     var5.delete();
                  }
               }
            }
         }

         File var10 = new File(ClientConfigIO.rootDirectory, "scripts");
         if (var10.exists() && var10.isDirectory()) {
            File[] var12 = var10.listFiles();
            if (var12 != null) {
               HashSet<String> var13 = new HashSet<>();
               ArrayList<Script> var14 = new ArrayList<>();

               for (File var7 : var12) {
                  if (var7.isFile() && var7.canRead() && !var13.contains(var7.getName())) {
                     var13.add(var7.getName());
                     Script var8 = loadScriptFile(var7);
                     if (var8 != null) {
                        var14.add(var8);
                        loadedScriptCount++;
                     } else {
                        failedScriptCount++;
                     }
                  }
               }

               for (Script var18 : var14) {
                  initializeScript(var18);
               }
            }
         } else {
            var10.mkdirs();
            obfuscationKey = "J!@C#I#J!@IJC#JI!@".replace("mwkcadwa", "awcdn189298312");
         }

         scriptsLoading = false;
      }
   }

   public static int invokeCancelableEvent(String var0, Object... var1) {
      boolean var2 = false;
      boolean var3 = false;

      for (Entry var5 : scripts.entrySet()) {
         if (((Module)var5.getValue()).isEnabled()) {
            int var6 = ((Script)var5.getKey()).invokeBoolean(var0, var1);
            if (var6 != -1) {
               var2 = true;
               if (var6 == 0 && !var3) {
                  var3 = true;
               }
            }
         }
      }

      return !var2 ? -1 : (!var3 ? 1 : 0);
   }

   static boolean isValidScriptName(String var0) {
      if (!var0.isEmpty() && var0.length() <= 14 && !var0.equalsIgnoreCase("Manager")) {
         for (int var4 : var0.toCharArray()) {
            if (!Character.isLetterOrDigit((char)var4) && var4 != 95 && var4 != 45) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   static Script loadScriptFile(File var0) {
      if (!var0.getName().startsWith("_") && var0.getName().endsWith(".java")) {
         String var1 = var0.getName().replace(".java", "");
         if (isValidScriptName(var1)) {
            String var2 = "";
            boolean var3 = false;

            try {
               BufferedReader var4 = new BufferedReader(new FileReader(var0));
               List<String> var5 = new ArrayList<>();
               ArrayList<String> var6 = new ArrayList<>();

               String var7;
               while ((var7 = var4.readLine()) != null) {
                  if (var7.contains("decrypt - \"")) {
                     String var8 = decryptSourceLine(var7);
                     if (var8 != null) {
                        var3 = true;
                        var5 = Arrays.asList(var8.split("\n"));
                        break;
                     }
                  }

                  var5.add(var7);
               }

               Iterator var21 = var5.iterator();

               while (var21.hasNext()) {
                  String var9 = (String)var21.next();
                  if (var9.contains("load - \"")) {
                     String var10 = var9.trim();
                     if (var10.startsWith("load - \"") && var10.endsWith("\"") && var10.length() > "load - \"\"".length()) {
                        String var11 = var10.split("\"")[1];
                        String var12 = var11.replaceFirst("https://", "").replaceFirst("http://", "").replaceFirst("www\\.", "");
                        if (var12.contains("/")) {
                           String[] var13 = var12.split("/");

                           for (String var17 : var13) {
                              if (var17.length() > 0) {
                                 var12 = var17;
                                 break;
                              }
                           }
                        }

                        ArrayList var25 = new ArrayList();
                        var25.add(
                           new String[]{
                              "uid", ClientUtils.md5("AG@ynq&>KT5N)btN" + var12 + System.getenv("COMPUTERNAME") + System.getenv("PROCESSOR_IDENTIFIER"))
                           }
                        );
                        String var26 = HttpUtils.httpGetWithHeaders(var11, var25, true);
                        if (!var26.isEmpty()) {
                           var6.addAll(Arrays.asList(var26.split("\n")));
                        }
                        continue;
                     }
                  }

                  var2 = var2 + var9 + "\n";
               }

               for (String var23 : var6) {
                  if (var23.contains("decrypt - \"")) {
                     String var24 = decryptSourceLine(var23);
                     if (var24 != null) {
                        var3 = true;
                        var2 = var24;
                        break;
                     }
                  }

                  var2 = var2 + var23 + "\n";
               }

               var4.close();
            } catch (Exception var18) {
            }

            if (var2.isEmpty()) {
               return null;
            } else if (isSourceSafe(var2)) {
               Script var19 = new Script(var1);
               var19.buildSource(var2);
               var19.hiddenErrors = var3;
               var19.compile();
               Module var20 = new Module(var19, 0);
               scripts.put(var19, var20);
               return var19;
            } else {
               ClientUtils.sendMessage("&7Script &b" + var1 + "&7 blocked, &cunsafe code&7 detected!");
               return null;
            }
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   static String decryptSourceLine(String var0) {
      String var1 = var0.trim();
      String var2 = ".~0m0";
      if (var1.startsWith("decrypt - \"") && var1.endsWith("\"") && var1.length() > "decrypt - \"\"".length()) {
         var2 = var2 + "s4";
         String var3 = var1.split("\"")[1];
         String var4 = ClientUtils.decryptAes("cos:Gl(D" + var2 + "+", var3);
         if (!var4.isEmpty()) {
            return var4;
         }
      }

      return null;
   }

   public static void initializeScript(Script var0) {
      var0.invokeVoid("onLoad");
      Module var1 = scripts.get(var0);
      if (!pendingSettings.isEmpty()) {
         for (Object[] var3 : pendingSettings) {
            switch ((Integer)var3[0]) {
               case 0:
                  var1.addSetting(new TextSetting((String)var3[1]));
                  break;
               case 1:
                  var1.addSetting(new ButtonSetting((String)var3[1], (Boolean)var3[2]));
                  break;
               case 2:
                  var1.addSetting(new SliderSetting((String)var3[1], (String)var3[2], (Double)var3[3], (Double)var3[4], (Double)var3[5], (Double)var3[6]));
                  break;
               case 3:
                  var1.addSetting(new SliderSetting((String)var3[1], (String)var3[2], (String[])var3[4], ((Integer)var3[3]).intValue()));
            }
         }

         pendingSettings.clear();
      }

      Category.scripts.getManager().addComponent(var1);
   }

   public static float[] invokeFloatArray(String var0, Object... var1) {
      for (Entry var3 : scripts.entrySet()) {
         if (((Module)var3.getValue()).isEnabled()) {
            float[] var4 = ((Script)var3.getKey()).invokeFloatArray(var0, var1);
            if (var4 != null) {
               return var4;
            }
         }
      }

      return null;
   }
}
