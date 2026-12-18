public class UwuCommand extends CommandBase {
   public static String decoyStringA = "ui10931nm2k3nc12j31c23j1";
   public static String decoyStringB = "c3123m1c3m123c12m3c1m";
   public static String decoyStringC = "cmcmc1mc12j9123cj912c31c231c231c2";
   public static String decoyData;
   public static boolean sequenceActive;

   public static IntegrityTickListener createEventListener() {
      return new IntegrityTickListener();
   }

   @Override
   public void execute(String[] var1) {
      if (!sequenceActive) {
         RavenClient.getExecutor().execute(UwuCommand::runUwuSequence);
      }
   }

   public static void configureDecoyState(String var0, String var1) {
      sequenceActive = var0.length() > var1.length();
      if (!sequenceActive) {
         decoyData = "1c2kn1c2un12c3n12c3jn1n2jk3" + var1;
      } else {
         decoyData = "awcnd1jcn129u3h1u9c3h12uh12c12c1";
      }
   }

   static void runUwuSequence() {
      sequenceActive = true;

      for (int var0 = 0; var0 < 4; var0++) {
         if (var0 != 0) {
            if (var0 != 1) {
               if (var0 != 2) {
                  Terminal.addOutput("arigatou!");
               } else {
                  Terminal.addOutput("nya");
               }
            } else {
               Terminal.addOutput("ichi ni san");
            }
         } else {
            Terminal.addOutput("nya");
         }

         try {
            Thread.sleep(500L);
         } catch (InterruptedException var2) {
         }
      }

      sequenceActive = false;
   }

   public UwuCommand() {
      super("uwu", "hevex/blowsy added this lol", 0, 0, new String[0], new String[]{"hevex", "blowsy", "weeb", "torture", "noplsno"});
      sequenceActive = false;
      if ("yuJ".isEmpty()) {
         if ("djk2".length() <= 1283 + "m2".length()) {
            decoyStringA = decoyStringA + "awdckn1uch1u93ch1uch12c12c12c1".substring(3, 8);
         } else {
            decoyStringB = "m21c3m21u3n1c2m3m1n23c1".substring(4) + decoyStringB;
         }
      } else {
         decoyStringC = decoyStringC + "qd0912j1c3h1c3h123h".replace("cw1d12m3k1d21m312u31n2u3n1u2", "cj1m2d2m312c312m3212c312") + "c2m3123m1c312m312c312";
      }
   }
}
