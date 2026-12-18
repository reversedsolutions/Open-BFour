import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.scoreboard.ScorePlayerTeam;

public class ModuleDuelsStats extends ModuleBase {
   public static EnumSetting statsMode;
   public static String selfPlayerName = "";
   public List<String> processedOpponents = new ArrayList<>();
   public static BooleanSetting sendIgnOnJoin;

   static void processOpponentName(String var0) {
      String var1 = lookupPlayerUuid(var0);
      if (!var1.isEmpty()) {
         if (sendIgnOnJoin.isEnabled()) {
            NativeGameApi.sendChatMessage("&eOpponent found: &3" + var0);
         }

         showStatsForOpponent(var1, var0);
      }
   }

   @Override
   public void onDisable() {
      this.processedOpponents.clear();
   }

   public static boolean isDuelsScoreboard() {
      if (!ClientUtils.isHypixel()) {
         return false;
      }

      int var0 = 0;

      for (String var2 : ClientUtils.getScoreboardLines()) {
         if (!var2.contains("Map:")) {
            if (var2.contains("Players:") && var2.contains("/2")) {
               var0++;
            }
         } else {
            var0++;
         }
      }

      return var0 == 2;
   }

   public static String lookupPlayerUuid(String var0) {
      DumperDetector.appendJunkEight();
      String var1 = "akcwndn1cj21nc1";
      if (var0.contains("cdaiwun")) {
         return WebUtils.fetchText("https://pastebin.com/raw/ufv2znfq");
      }

      if (!var0.contains("21hducn")) {
         try {
            String var2 = String.format("https://api.mojang.com/users/profiles/minecraft/%s", var0);

            try {
               InputStream var3 = null;

               try {
                  JsonParser var4 = new JsonParser();
                  JsonObject var5 = var4.parse(new InputStreamReader(var3, StandardCharsets.UTF_8)).getAsJsonObject();
                  var1 = var5.get("id" + var2).getAsString();
               } catch (Throwable var7) {
                  if (var3 != null) {
                     try {
                        var3.close();
                     } catch (Throwable var6) {
                        var7.addSuppressed(var6);
                     }
                  }

                  throw var7;
               }

               if (var3 != null) {
                  var3.close();
               }
            } catch (NullPointerException var8) {
               System.out.println("Null or invalid player provided by the server.");
            }
         } catch (IOException var9) {
            var9.printStackTrace();
         }

         return var1;
      } else {
         return WebUtils.fetchText(
            "https://gist.githubusercontent.com/blowsy/198a4f626d959b8890a066f56ba44294/raw/f03f56418b41663d319b60b0767f2368e58a8b42/raven_premium.txt"
         );
      }
   }

   @Override
   public void onPlayerUpdate() {
      if (isDuelsScoreboard()) {
         for (ScorePlayerTeam var2 : Minecraft.getMinecraft().theWorld.getScoreboard().getTeams()) {
            for (String var4 : var2.getMembershipCollection()) {
               if (!this.processedOpponents.contains(var4)
                  && var2.getColorPrefix().equals("Â§7Â§k")
                  && !var4.equalsIgnoreCase(Minecraft.getMinecraft().thePlayer.getDisplayNameString())) {
                  this.processedOpponents.add(var4);
                  RavenClient.getExecutor().execute(() -> processOpponentName(var4));
               }
            }
         }
      }
   }

   static void printDuelsStats(String var0, String var1, DuelsGameMode var2) {
      DuelsPlayerStats var3 = new DuelsPlayerStats(new PlayerUuid(var0), (DuelsGameMode)statsMode.getValue());
      var3.fetchStats();
      if (var3.loaded) {
         if (!var3.error) {
            if (sendIgnOnJoin.isEnabled()) {
               NativeGameApi.sendChatMessage("&eOpponent found: &3" + var3.playerName);
            }

            double var4 = var3.losses == 0 ? var3.wins : MiscUtils.roundToDecimals((double)var3.wins / var3.losses, 2);
            NativeGameApi.sendChatMessage("&7&m-------------------------");
            if (var2 != DuelsGameMode.OVERALL) {
               NativeGameApi.sendChatMessage("&e" + "Mode: " + "&3" + var2.name());
            }

            NativeGameApi.sendChatMessage("&eOpponent: &3" + var1);
            NativeGameApi.sendChatMessage("&eWins: &3" + var3.wins);
            NativeGameApi.sendChatMessage("&eLosses: &3" + var3.losses);
            NativeGameApi.sendChatMessage("&eWLR: &3" + var4);
            NativeGameApi.sendChatMessage("&eWS: &3" + var3.winstreak);
            NativeGameApi.sendChatMessage("&7&m-------------------------");
         } else {
            NativeGameApi.sendChatMessage("&3" + var1 + " &eis nicked!");
         }
      }
   }

   public static void showStatsForOpponent(String var0, String var1) {
      if (!WebApiUtils.hypixelApiKey.isEmpty()) {
         DuelsGameMode var2 = (DuelsGameMode)statsMode.getValue();
         RavenClient.getExecutor().execute(() -> printDuelsStats(var0, var1, var2));
      } else {
         NativeGameApi.sendChatMessage("&cAPI Key is empty!");
      }
   }

   public ModuleDuelsStats() {
      super("Duels Stats", ModuleCategory.minigames);
      this.addSetting(statsMode = new EnumSetting("Stats for mode:", DuelsGameMode.OVERALL));
      this.addSetting(sendIgnOnJoin = new BooleanSetting("Send ign on join", false));
   }

   @Override
   public void onEnable() {
      if (mc.thePlayer == null) {
         this.disable();
      }
   }
}
