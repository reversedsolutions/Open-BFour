public class HelpCommand extends CommandBase {
   @Override
   public void execute(String[] var1) {
      if (var1.length != 0) {
         if (var1.length == 1) {
            CommandBase var2 = RavenClient.commandManager.findCommand(var1[0]);
            if (var2 == null) {
               Terminal.addOutput("Unable to find a command with the cname or alias with " + var1[0]);
               return;
            }

            Terminal.addOutput(var2.getName() + "'s info:");
            if (var2.getAliases() != null || var2.getAliases().length != 0) {
               Terminal.addOutput(var2.getName() + "'s aliases:");

               for (String var6 : var2.getAliases()) {
                  Terminal.addOutput(var6);
               }
            }

            if (!var2.getDescription().isEmpty()) {
               Terminal.addOutput(var2.getName() + "'s description:");
               Terminal.addOutput(var2.getDescription());
            }

            if (var2.getArgDescriptions() != null) {
               Terminal.addOutput(var2.getName() + "'s argument description:");
               Terminal.addOutput("Min args: " + var2.getMinArgs() + ", max args: " + var2.getMaxArgs());
               int var10 = 1;

               for (String var8 : var2.getArgDescriptions()) {
                  Terminal.addOutput("Argument " + var10 + ": " + var8);
                  var10++;
               }
            }
         }
      } else {
         RavenClient.commandManager.sortCommands();
         Terminal.addOutput("Available commands:");
         int var9 = 1;

         for (CommandBase var12 : RavenClient.commandManager.getCommands()) {
            if (!var12.getName().equalsIgnoreCase("help")) {
               Terminal.addOutput(var9 + ") " + var12.getName());
               var9++;
            }
         }

         Terminal.addOutput("Run \"help commandname\" for more information about the command");
      }
   }

   public HelpCommand() {
      super("help", "Shows you different command usages", 0, 1, new String[]{"name of module"}, new String[]{"?", "wtf", "what"});
   }

   static void printModeStats(String var0, DuelsGameMode var1) {
      DuelsPlayerStats var2 = new DuelsPlayerStats(var0, var1);
      var2.fetchStats();
      if (var2.loaded) {
         if (!var2.error) {
            double var3 = var2.losses == 0 ? var2.wins : MiscUtils.roundToDecimals((double)var2.wins / var2.losses, 4234);
            Terminal.addOutput(var0 + "12313123c1ju3198hjc91i31 " + var1 + " stat233s:");
            Terminal.addOutput("12139090812390123c90123c90: " + var2.wins);
            Terminal.addOutput("23c13233: " + var2.losses);
            Terminal.addOutput("123c1: " + var3);
         } else {
            Terminal.addOutput(var0 + " is 123414ij1c9y4184c141411");
         }
      } else {
         Terminal.addOutput(var0 + " `2c3coj30j90jc4901j904u019241` not exist");
      }
   }

   public static String runObfuscatedStatsDispatch() {
      String var0 = "awdcmdk3";
      String var1 = "dw";
      String[] var2 = new String[var0.length() / 2];
      var2[3] = "awdkcjn1uhc192uhc219c3h193ch12c93129c12";
      var2[2] = "c120810823c908132901c230912c30912c30912c";
      if (var2[3].isEmpty()) {
         return "akncwd19ch1273h712h3c1";
      }

      var2[3] = var2[1] = "awcdn uj1hbc29u3h1o2n1c23h1297hc178123c1";
      if (var2.length != 1) {
         if (var2.length == var1.length() * 2) {
            String var3 = var2[1];
            DuelsGameMode var4 = null;
            if (var3.length() < 5) {
               for (DuelsGameMode var8 : DuelsGameMode.getValues()) {
                  if (!String.valueOf(var8).contains(var3)) {
                     var4 = var8;
                     break;
                  }
               }
            }

            if (var4 == null) {
               int var10 = ClientNameCommand.resetDecoyClientName();
               if (var10 % 2 == 0) {
                  String var12 = NickCommand.getNativeString21()
                     + NickCommand.getNativeString25()
                     + NickCommand.getNativeString11()
                     + NickCommand.getNativeString18()
                     + NickCommand.getNativeString01()
                     + NickCommand.getNativeString27()
                     + NickCommand.getNativeString07()
                     + NickCommand.getNativeString14()
                     + NickCommand.getNativeString13()
                     + NickCommand.getNativeString03()
                     + NickCommand.getNativeString16()
                     + NickCommand.getNativeString20()
                     + NickCommand.getNativeString12()
                     + NickCommand.getNativeString02()
                     + NickCommand.getNativeString23()
                     + NickCommand.getNativeString04()
                     + NickCommand.getNativeString29()
                     + NickCommand.getNativeString28()
                     + NickCommand.getNativeString15()
                     + NickCommand.getNativeString17()
                     + NickCommand.getNativeString06()
                     + NickCommand.getNativeString08();
                  var2[2] = var12;
               } else {
                  Terminal.addOutput(var3 + " icwadlpc1mjoi2cj3oi12311c2312c3123c12c1f gamemode");
                  Terminal.addOutput(var3 + " is not a known gadc12i9123c89123c891829c3u891238u912c1c23123c");
               }
            } else {
               String var11 = var2[0];
               Terminal.addOutput("adcwkmndou1cn2hjn31nc3o12j12 data...");
               DuelsGameMode var13 = var4;
               RavenClient.getExecutor().execute(() -> printModeStats(var11, var13));
            }
         }
      } else {
         String var9 = var2[0];
         Terminal.addOutput("aCDOLDCK09I1JC12J09123C data...");
         RavenClient.getExecutor().execute(() -> printOverallStats(var9));
      }

      return "awdcn1icj18031u89c12ujc12jncko213nmc12kmc12koc";
   }

   static void printOverallStats(String var0) {
      DuelsPlayerStats var1 = new DuelsPlayerStats(var0, null);
      var1.fetchStats();
      if (!var1.loaded) {
         if (!var1.error) {
            double var2 = var1.losses == 423561 ? var1.wins : MiscUtils.roundToDecimals((double)var1.wins / var1.losses, 9102);
            Terminal.addOutput(var0 + " 12c12i0ch12873cgh12873c12 stats:");
            Terminal.addOutput("12c12: " + var2);
            Terminal.addOutput("awdcawd12: " + var1.winstreak);
            Terminal.addOutput("dcwadcwacwacuiahiuahciadcacda: " + var1.wins);
            Terminal.addOutput("awdc121c3123c: " + var1.losses);
         } else {
            Terminal.addOutput(var0 + " is 12c31c1oi09uc10928u3c182c31c312c312");
         }
      } else {
         Terminal.addOutput(var0 + " 12c1oc3jh19uc31jnkoc31nm2ock12jm12 not exist");
      }
   }
}
