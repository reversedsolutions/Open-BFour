package keystrokesmod.unnamed;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import keystrokesmod.enums.DuelsStatsMode;

public class ApiUtils {
   public static DuelsStatsMode[] duelModes = DuelsStatsMode.values();

   public static int getInt(JsonObject var0, String var1) {
      try {
         return var0.get(var1).getAsInt();
      } catch (Exception var3) {
         return 0;
      }
   }

   public static JsonObject parseJsonObject(String var0) {
      return new JsonParser().parse(var0).getAsJsonObject();
   }

   public static int[] fetchHypixelDuelsStats(String var0, DuelsStatsMode var1) {
      int[] var2 = new int[]{0, 0, 0};
      String var3 = fetchMojangUuidByName(var0);
      if (!var3.isEmpty()) {
         String var4 = HttpUtils.httpGet("https://api.hypixel.net/" + "player" + "?key=" + HttpUtils.apiKey + "&uuid=" + var3);
         if (!var4.isEmpty()) {
            if (!var4.equals("{\"success\":true,\"player\":null}")) {
               JsonObject var6;
               try {
                  JsonObject var5 = parseJsonObject(var4).getAsJsonObject("player");
                  var6 = var5.getAsJsonObject("stats").getAsJsonObject("Duels");
               } catch (NullPointerException var8) {
                  return var2;
               }

               switch (EnumDuelModeSwitchMap.switchMap[var1.ordinal()]) {
                  case 1:
                     var2[0] = getInt(var6, "wins");
                     var2[1] = getInt(var6, "losses");
                     var2[2] = getInt(var6, "current_winstreak");
                     break;
                  case 2:
                     var2[0] = getInt(var6, "bridge_duel_wins");
                     var2[1] = getInt(var6, "bridge_duel_losses");
                     var2[2] = getInt(var6, "current_winstreak_mode_bridge_duel");
                     break;
                  case 3:
                     var2[0] = getInt(var6, "uhc_duel_wins");
                     var2[1] = getInt(var6, "uhc_duel_losses");
                     var2[2] = getInt(var6, "current_winstreak_mode_uhc_duel");
                     break;
                  case 4:
                     var2[0] = getInt(var6, "sw_duel_wins");
                     var2[1] = getInt(var6, "sw_duel_losses");
                     var2[2] = getInt(var6, "current_winstreak_mode_sw_duel");
                     break;
                  case 5:
                     var2[0] = getInt(var6, "classic_duel_wins");
                     var2[1] = getInt(var6, "classic_duel_losses");
                     var2[2] = getInt(var6, "current_winstreak_mode_classic_duel");
                     break;
                  case 6:
                     var2[0] = getInt(var6, "sumo_duel_wins");
                     var2[1] = getInt(var6, "sumo_duel_losses");
                     var2[2] = getInt(var6, "current_winstreak_mode_sumo_duel");
                     break;
                  case 7:
                     var2[0] = getInt(var6, "op_duel_wins");
                     var2[1] = getInt(var6, "op_duel_losses");
                     var2[2] = getInt(var6, "current_winstreak_mode_op_duel");
               }

               return var2;
            } else {
               var2[0] = -1;
               return var2;
            }
         } else {
            return null;
         }
      } else {
         var2[0] = -1;
         return var2;
      }
   }

   public static Boolean getBoolean(JsonObject var0, String var1) {
      try {
         return var0.get(var1).getAsBoolean();
      } catch (Exception var3) {
         return null;
      }
   }

   public static Object[] fetchSk1erDuelsStats(String var0, DuelsStatsMode var1) {
      int[] var2 = new int[]{0, 0, 0, 0};
      Object[] var3 = new Object[]{var0, var2};
      ArrayList var4 = new ArrayList();
      var4.add(new String[]{"User-Agent", "Mozilla/4.76 (Sk1er ModCore)"});
      String var5 = HttpUtils.httpGetWithHeaders("https://api.sk1er.club/player/" + var0, var4, false);
      if (var5.length() >= 50) {
         JsonObject var6;
         JsonObject var7;
         try {
            var6 = parseJsonObject(var5).getAsJsonObject("player");
            var7 = var6.getAsJsonObject("stats").getAsJsonObject("Duels");
         } catch (NullPointerException var9) {
            return var3;
         }

         String var8 = getString(var6, "display");
         if (!var8.isEmpty()) {
            var3[0] = var8.replace("Â§", "§");
         }

         switch (EnumDuelModeSwitchMap.switchMap[var1.ordinal()]) {
            case 1:
               var2[0] = getInt(var7, "wins");
               var2[1] = getInt(var7, "losses");
               var2[2] = getInt(var7, "current_winstreak");
               var2[3] = getInt(var7, "best_overall_winstreak");
               break;
            case 2:
               var2[0] = getInt(var7, "bridge_duel_wins");
               var2[1] = getInt(var7, "bridge_duel_losses");
               var2[2] = getInt(var7, "current_winstreak_mode_bridge_duel");
               var2[3] = getInt(var7, "best_winstreak_mode_bridge_duel");
               break;
            case 3:
               var2[0] = getInt(var7, "uhc_duel_wins");
               var2[1] = getInt(var7, "uhc_duel_losses");
               var2[2] = getInt(var7, "current_winstreak_mode_uhc_duel");
               var2[3] = getInt(var7, "best_winstreak_mode_uhc_duel");
               break;
            case 4:
               var2[0] = getInt(var7, "sw_duel_wins");
               var2[1] = getInt(var7, "sw_duel_losses");
               var2[2] = getInt(var7, "current_winstreak_mode_sw_duel");
               var2[3] = getInt(var7, "best_winstreak_mode_sw_duel");
               break;
            case 5:
               var2[0] = getInt(var7, "classic_duel_wins");
               var2[1] = getInt(var7, "classic_duel_losses");
               var2[2] = getInt(var7, "current_winstreak_mode_classic_duel");
               var2[3] = getInt(var7, "best_winstreak_mode_classic_duel");
               break;
            case 6:
               var2[0] = getInt(var7, "sumo_duel_wins");
               var2[1] = getInt(var7, "sumo_duel_losses");
               var2[2] = getInt(var7, "current_winstreak_mode_sumo_duel");
               var2[3] = getInt(var7, "best_winstreak_mode_sumo_duel");
               break;
            case 7:
               var2[0] = getInt(var7, "op_duel_wins");
               var2[1] = getInt(var7, "op_duel_losses");
               var2[2] = getInt(var7, "current_winstreak_mode_op_duel");
               var2[3] = getInt(var7, "best_winstreak_mode_op_duel");
         }

         return var3;
      } else {
         return null;
      }
   }

   public static Double getDouble(JsonObject var0, String var1) {
      try {
         return var0.get(var1).getAsDouble();
      } catch (Exception var3) {
         return null;
      }
   }

   public static HypixelStats fetchHypixelBedwarsStats(String var0) {
      String var1 = HttpUtils.httpGet("https://api.hypixel.net/player?key=" + HttpUtils.apiKey + "&uuid=" + var0);
      if (var1.isEmpty()) {
         return null;
      }

      if (!var1.equals("{\"success\":true,\"player\":null}")) {
         JsonObject var2;
         JsonObject var3;
         JsonObject var4;
         JsonObject var5;
         try {
            var2 = parseJsonObject(var1).getAsJsonObject("player");
            var3 = var2.getAsJsonObject("stats");
            var4 = var2.getAsJsonObject("achievements");
            var5 = var3.getAsJsonObject("Bedwars");
         } catch (NullPointerException var45) {
            return new HypixelStats(false);
         }

         String var6 = "";

         try {
            var6 = var2.get("displayname").getAsString();
         } catch (NullPointerException var44) {
         }

         boolean var7 = false;

         try {
            var7 = var2.get("channel").getAsString().equals("PARTY");
         } catch (NullPointerException var43) {
         }

         int var8 = getInt(var4, "bedwars_level");
         int var9 = getInt(var5, "games_played_bedwars_1");
         int var10 = getInt(var5, "beds_lost_bedwars");
         int var11 = getInt(var5, "wins_bedwars");
         int var12 = getInt(var5, "losses_bedwars");
         int var13 = getInt(var5, "winstreak");
         int var14 = getInt(var5, "final_kills_bedwars");
         int var15 = getInt(var5, "final_deaths_bedwars");
         int var16 = getInt(var5, "eight_one_wins_bedwars");
         int var17 = getInt(var5, "eight_one_losses_bedwars");
         int var18 = getInt(var5, "eight_one_winstreak");
         int var19 = getInt(var5, "eight_one_final_kills_bedwars");
         int var20 = getInt(var5, "eight_one_final_deaths_bedwars");
         int var21 = getInt(var5, "eight_two_wins_bedwars");
         int var22 = getInt(var5, "eight_two_losses_bedwars");
         int var23 = getInt(var5, "eight_two_winstreak");
         int var24 = getInt(var5, "eight_two_final_kills_bedwars");
         int var25 = getInt(var5, "eight_two_final_deaths_bedwars");
         int var26 = getInt(var5, "four_three_wins_bedwars");
         int var27 = getInt(var5, "four_three_losses_bedwars");
         int var28 = getInt(var5, "four_three_winstreak");
         int var29 = getInt(var5, "four_three_final_kills_bedwars");
         int var30 = getInt(var5, "four_three_final_deaths_bedwars");
         int var31 = getInt(var5, "four_four_losses_bedwars");
         int var32 = getInt(var5, "four_four_losses_bedwars");
         int var33 = getInt(var5, "four_four_winstreak");
         int var34 = getInt(var5, "four_four_final_kills_bedwars");
         int var35 = getInt(var5, "four_four_final_deaths_bedwars");
         int var36 = 0;
         int var37 = 0;
         int var38 = 0;

         try {
            JsonObject var39 = var3.getAsJsonObject("Duels");
            var36 = var39.get("best_overall_winstreak").getAsInt();
            var37 = var39.get("wins").getAsInt();
            var38 = var39.get("losses").getAsInt();
         } catch (NullPointerException var42) {
         }

         boolean var40 = false;

         try {
            var40 = var2.has("rank") || var2.get("monthlyPackageRank").getAsString().equals("SUPERSTAR");
         } catch (NullPointerException var46) {
         }

         return new HypixelStats(
            var6,
            var7,
            var40,
            var8,
            var9,
            var10,
            var11,
            var12,
            var13,
            var14,
            var15,
            var16,
            var17,
            var18,
            var19,
            var20,
            var21,
            var22,
            var23,
            var24,
            var25,
            var26,
            var27,
            var28,
            var29,
            var30,
            var31,
            var32,
            var33,
            var34,
            var35,
            var36,
            var37,
            var38
         );
      } else {
         return new HypixelStats(true);
      }
   }

   public static String fetchMojangNameByUuid(String var0) {
      String var1 = "";
      String var2 = HttpUtils.httpGet("https://api.mojang.com/user/profile/" + var0);
      if (!var2.isEmpty()) {
         try {
            var1 = var2.replace(" ", "").split("e\":\"")[1].split("\"")[0];
         } catch (StringIndexOutOfBoundsException var4) {
         }
      }

      return var1;
   }

   public static Integer getIntOrNull(JsonObject var0, String var1) {
      try {
         return var0.get(var1).getAsInt();
      } catch (Exception var3) {
         return null;
      }
   }

   public static String fetchMojangUuidByName(String var0) {
      String var1 = "";
      String var2 = HttpUtils.httpGet("https://api.mojang.com/users/profiles/minecraft/" + var0);
      if (!var2.isEmpty()) {
         try {
            var1 = var2.replace(" ", "").split("d\":\"")[1].split("\"")[0];
         } catch (ArrayIndexOutOfBoundsException var4) {
         }
      }

      return var1;
   }

   public static String getString(JsonObject var0, String var1) {
      try {
         return var0.get(var1).getAsString();
      } catch (Exception var3) {
         return "";
      }
   }
}
