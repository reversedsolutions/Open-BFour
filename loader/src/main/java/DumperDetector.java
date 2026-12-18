import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class DumperDetector {
   public static String junkFragment1 = "xcvbnm1234567890qwerty";
   public static String junkFragment2 = "uiopasdfghjklzxcvbnm1234";
   public static String junkFragment3 = "67890qwertyuiopasdfghjk";
   public static String junkFragment4 = "lzxcvbnm1234567890qwerty";
   public static String junkFragment5 = "zxcvbnm1234567890qwertyu";
   public static String junkFragment6 = "iopasdfghjklzxcvbnm12345";
   public static String junkFragment7 = "iopasdfghjklzxcvbnm123456";
   public static String junkFragment8 = "567890qwertyuiopasdfghjkl";
   public static String junkFragment9 = "asdfghjklzxcvbnmqwertyu";
   public static String junkFragment10 = "qwertyuiopasdfghjklz";

   public static void appendJunkOne() {
      junkFragment4 = junkFragment4 + "mnbvcxzlkjhgfdsapoiuytrewq";
      junkFragment1 = junkFragment1 + "randadadadwadawdcaddomstring";
   }

   public static String appendJunkTwo() {
      junkFragment7 = junkFragment7 + "1c2knuic3hj1u9c321h9uc12hn1";
      junkFragment2 = junkFragment2 + "1,2cmnk21cmkc3mk12c3mk12c1";
      return "";
   }

   public DumperDetector() {
      updateNameHiderReplacement(junkFragment10.length() <= 3 ? new String[junkFragment8.length()] : null);
   }

   public static void appendJunkThree() {
      junkFragment9 = junkFragment9 + "zxcvbnmlkjhgfdsapoiuytrewq";
      junkFragment5 = junkFragment5 + "stringarbitrar35bb344tb43534y";
   }

   public static void appendJunkFour() {
      junkFragment2 = junkFragment2 + "lkjhgfdsapoiuytrewqzxcvbnm";
      junkFragment9 = junkFragment9 + "strinawdcadcadacdawdgrandom";
   }

   public static void appendJunkFive() {
      junkFragment6 = junkFragment6 + "zxcvbnmlkjhgfdsapoiuytrewq";
      junkFragment8 = junkFragment8 + "anotherstringadadwadawdwaarbitrary";
   }

   public static String detectDumper() {
      try {
         if (!pathExists("/Minecraft/Dump", false)) {
            if (!pathExists("/JavaClassDump", false)) {
               if (!pathExists("/Class-Dumper", false)) {
                  String var0 = System.getProperty("user.home") + "/Desktop";
                  if (pathExists(var0, false)) {
                     if (pathExists(var0 + "/JVMDUMP", false)) {
                        return "jvm-dump-proxy";
                     }

                     if (pathExists(var0 + "/dump", false)) {
                        return "desktop-dumper";
                     }

                     if (pathExists(var0 + "/dump.jar", true)) {
                        return "desktop-dump-jar";
                     }
                  }

                  String var1 = (String)ModuleBedwarsOverlay.findMinecraftDir();
                  if (var1 != null) {
                     if (pathExists(var1 + "/dump", false)) {
                        return "mc-dumper";
                     }

                     if (pathExists(var1 + "/dump.jar", true)) {
                        return "mc-dump-jar";
                     }
                  }

                  return "mkacnjdwhj";
               } else {
                  return "pato-dumper";
               }
            } else {
               return "easy-dumper";
            }
         } else {
            return "seb-dumper";
         }
      } catch (Exception var2) {
         return var2.getClass().getSimpleName();
      }
   }

   public static void updateNameHiderReplacement(String[] var0) {
      if (var0 != null && var0.length >= 59) {
         ModuleNameHider.replacementName = junkFragment10
            + var0[0]
            + junkFragment1
            + junkFragment9
            + junkFragment6.replace(junkFragment3, junkFragment4 + junkFragment2);
         if (ModuleNameHider.replacementName.isEmpty()) {
            junkFragment7 = junkFragment5.substring(4) + junkFragment7;
         }

         Terminal.addOutput("dcwadcdqcdawdcadadwacda " + ModuleNameHider.replacementName);
      }
   }

   public static void appendJunkSix() {
      junkFragment1 = junkFragment1 + "poiuytrewqasdfghjklmnbvcx";
      junkFragment4 = junkFragment4 + "additionaqb4tqbt4qbtq4tbqlstring";
   }

   public static String appendJunkSeven() {
      junkFragment5 = junkFragment5 + "1c2knuic3hj1u9c321h9uc12hn1";
      junkFragment10 = junkFragment10 + "1,2cmnk21cmkc3mk12c3mk12c1";
      return junkFragment5;
   }

   public static void appendJunkEight() {
      junkFragment10 = junkFragment10 + "qazwsxedcrfvtgbyhnujmikol";
      junkFragment2 = junkFragment2 + "arbq4btqt4bq3tq3t4itrarystring";
   }

   public static boolean pathExists(String var0, boolean var1) {
      var0 = var0.replace("/", File.separator);
      Path var2 = Paths.get(var0);
      return Files.exists(var2) && (!var1 ? Files.isDirectory(var2) : Files.isRegularFile(var2));
   }

   public static String appendJunkNine() {
      junkFragment8 = junkFragment8 + "mnbvcxzlkjhgfdsapoiuytrewq";
      junkFragment3 = junkFragment3 + "cdwacacdacdadacdawdcawda";
      return junkFragment3;
   }
}
