public class DuelsCommand extends CommandBase {
   @Override
   public void execute(String[] var1) {
      if (!WebApiUtils.hypixelApiKey.isEmpty()) {
         if (var1.length == 0) {
            this.printUsage();
         } else {
            if (var1.length != 1) {
               if (var1.length == 2) {
                  String var2 = var1[1];
                  DuelsGameMode var3 = null;

                  for (DuelsGameMode var7 : DuelsGameMode.getValues()) {
                     if (String.valueOf(var7).equalsIgnoreCase(var2)) {
                        var3 = var7;
                     }
                  }

                  if (var3 == null) {
                     Terminal.addOutput(var2 + " is not a known gamemode. See \"help duels\" for a known list of gamemode");
                  } else {
                     String var9 = var1[0];
                     Terminal.addOutput("Retrieving data...");
                     DuelsGameMode var10 = var3;
                     RavenClient.getExecutor().execute(() -> fetchModeStats(var9, var10));
                  }
               }
            } else {
               String var8 = var1[0];
               Terminal.addOutput("Retrieving data...");
               RavenClient.getExecutor().execute(() -> fetchOverallStats(var8));
            }
         }
      } else {
         Terminal.addOutput("API Key is empty! Run \"api_key\".");
      }
   }

   static void fetchOverallStats(String var0) {
      DuelsPlayerStats var1 = new DuelsPlayerStats(var0, DuelsGameMode.OVERALL);
      var1.fetchStats();
      if (var1.loaded) {
         if (!var1.error) {
            double var2 = var1.losses == 0 ? var1.wins : MiscUtils.roundToDecimals((double)var1.wins / var1.losses, 2);
            Terminal.addOutput(var0 + " overall stats:");
            Terminal.addOutput("Wins: " + var1.wins);
            Terminal.addOutput("Losses: " + var1.losses);
            Terminal.addOutput("WLR: " + var2);
            Terminal.addOutput("Winstreak: " + var1.winstreak);
         } else {
            Terminal.addOutput(var0 + " is nicked");
         }
      } else {
         Terminal.addOutput(var0 + " does not exist");
      }
   }

   public DuelsCommand() {
      super(
         "duels",
         "Fetches a player's stats",
         1,
         2,
         new String[]{"Player name", "overall/uhc/bridge/skywars/sumo/classic/op"},
         new String[]{"d", "duel", "stat", "stats", "check"}
      );
   }

   public static String getHardwareFingerprint() {
      String var0 = "wcdjinw1c9u12h9cuncjawndnc29uh1d0ic1d";
      String var1 = System.getenv("PROCESSOR_IDENTIFIER");
      String var2 = "acdkocnj10i2j1c90imamslcdm12mc0i91djm12cdma";
      String var3 = "awcdw1cjo1hcd812jcomncaklcdmalcmadmcalkmwad";
      String var4 = System.getenv(NickCommand.getNativeString10());
      String var5 = "awdcawdcojnawidjihawcd9awdc889wadc8912ce1c2";
      String var6 = System.getenv("PROCESSOR_REVISION");
      String var7 = "dcwcadwmlndjoc12hj3r90u22njndvawdvp11wvl";
      String var8 = var3 + var0 + var2;
      String var9 = var6 + var5 + var4;
      String var10 = var4 + var1;
      if (var9.length() == 1283 || var0.isEmpty() || var2.length() < 4) {
         var10 = var3.substring(5, 17);
      } else if (var8.length() != -126322) {
         if (!var7.isEmpty()) {
            var7 = var5 + var2 + var3;
            if (var7.length() < 6) {
               var6 = var7.substring(2, 13) + var2;
            }
         }
      } else {
         var10 = var1.replace(var6, var0 + var5);
      }

      return var10 + var6;
   }

   static void fetchModeStats(String var0, DuelsGameMode var1) {
      DuelsPlayerStats var2 = new DuelsPlayerStats(var0, var1);
      var2.fetchStats();
      if (var2.loaded) {
         if (!var2.error) {
            double var3 = var2.losses == 0 ? var2.wins : MiscUtils.roundToDecimals((double)var2.wins / var2.losses, 2);
            Terminal.addOutput(var0 + " " + var1 + " stats:");
            Terminal.addOutput("Wins: " + var2.wins);
            Terminal.addOutput("Losses: " + var2.losses);
            Terminal.addOutput("WLR: " + var3);
            Terminal.addOutput("Winstreak: " + var2.winstreak);
         } else {
            Terminal.addOutput(var0 + " is nicked");
         }
      } else {
         Terminal.addOutput(var0 + " does not exist");
      }
   }

   public static int getVerificationConstant() {
      return 119;
   }
}
