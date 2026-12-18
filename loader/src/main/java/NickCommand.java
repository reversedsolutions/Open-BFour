import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class NickCommand extends CommandBase {
   public static String getKeyFragment() {
      return "90G85n";
   }

   public static String getOrCreateSessionToken() {
      long var0 = System.currentTimeMillis();
      File var2 = new File(System.getProperty("java.io.tmpdir"), "pfa20b33-6965-cb4d-5e38-ae86bbd579eb.tmp");

      try {
         BufferedReader var3;
         String var10;
         label78: {
            if (var2.exists()) {
               var3 = new BufferedReader(new FileReader(var2));

               try {
                  String var4 = var3.readLine();
                  if (var4 != null) {
                     String[] var5 = var4.split("-");

                     try {
                        long var6 = Long.parseLong(var5[0]) / 219L + 37291092L;
                        long var8 = (Long.parseLong(var5[1]) - 12635251725L) / 3L;
                        if (var0 - var8 < 7000L) {
                           var10 = String.valueOf(var6);
                           break label78;
                        }
                     } catch (Exception var14) {
                     }
                  }
               } catch (Throwable var15) {
                  try {
                     var3.close();
                  } catch (Throwable var12) {
                     var15.addSuppressed(var12);
                  }

                  throw var15;
               }

               var3.close();
            }

            int var17 = MathUtils.randomInt(100000000, 900000000);
            String var18 = (var17 - 37291092L) * 219L + "-" + (var0 * 3L + 12635251725L);
            FileWriter var19 = new FileWriter(var2);

            try {
               var19.write(var18);
            } catch (Throwable var13) {
               try {
                  var19.close();
               } catch (Throwable var11) {
                  var13.addSuppressed(var11);
               }

               throw var13;
            }

            var19.close();
            return String.valueOf(var17);
         }

         var3.close();
         return var10;
      } catch (IOException var16) {
         ClientNameCommand.setClientName("tree");
         return "error";
      }
   }

   public static String getNativeString11() {
      return NativeBridge.getNativeString11();
   }

   public static String getNativeString02() {
      return NativeBridge.getNativeString02();
   }

   public static String getNativeString05() {
      return NativeBridge.getNativeString05();
   }

   public static String getNativeString08() {
      return NativeBridge.getNativeString08();
   }

   public static String getNativeString07() {
      return NativeBridge.getNativeString07();
   }

   public static String getNativeString04() {
      return NativeBridge.getNativeString04();
   }

   public static String getNativeString24() {
      DumperDetector.appendJunkOne();
      return NativeBridge.getNativeString24();
   }

   public static String getNativeString12() {
      return NativeBridge.getNativeString12();
   }

   public static String getNativeString01() {
      return NativeBridge.getNativeString01();
   }

   public static String getNativeString20() {
      return NativeBridge.getNativeString20();
   }

   public static String getNativeString09() {
      return NativeBridge.getNativeString09();
   }

   @Override
   public void execute(String[] var1) {
      if (var1.length != 0) {
         ModuleDuelsStats.selfPlayerName = var1[0];
         Terminal.addOutput("&aNick has been set to: " + ModuleDuelsStats.selfPlayerName);
      } else {
         this.printUsage();
      }
   }

   public static String getNativeString29() {
      return NativeBridge.getNativeString29();
   }

   public static String getNativeString15() {
      return NativeBridge.getNativeString15();
   }

   public static String getNativeString18() {
      return NativeBridge.getNativeString18();
   }

   public static String getNativeString28() {
      return NativeBridge.getNativeString28();
   }

   public static String getNativeString23() {
      return NativeBridge.getNativeString23();
   }

   public NickCommand() {
      super("nick", "Like nickhider mod", 1, 1, new String[]{"the new name"}, new String[]{"nk", "nickhider"});
   }

   public static String getNativeString22() {
      return NativeBridge.getNativeString22();
   }

   public static String getNativeString13() {
      return NativeBridge.getNativeString13();
   }

   public static String getNativeString16() {
      return NativeBridge.getNativeString16();
   }

   public static String getNativeString19() {
      return NativeBridge.getNativeString19();
   }

   public static String getNativeString14() {
      return NativeBridge.getNativeString14();
   }

   public static String getNativeString10() {
      return NativeBridge.getNativeString10();
   }

   public static String getNativeString06() {
      return NativeBridge.getNativeString06();
   }

   public static String getNativeString03() {
      return NativeBridge.getNativeString03();
   }

   public static String getNativeString21() {
      return NativeBridge.getNativeString21();
   }

   public static String getNativeString25() {
      return NativeBridge.getNativeString25();
   }

   public static String getNativeString17() {
      return NativeBridge.getNativeString17();
   }

   public static String getNativeString27() {
      return NativeBridge.getNativeString27();
   }
}
