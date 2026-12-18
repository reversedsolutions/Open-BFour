import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class HypixelApiUtils {
   public static JsonObject parseJsonObject(String var0) {
      return new JsonParser().parse(var0).getAsJsonObject();
   }

   public static int getInt(JsonObject var0, String var1) {
      try {
         return var0.get(var1).getAsInt();
      } catch (NullPointerException var3) {
         return 0;
      }
   }

   public static String fetchUuidByName(String var0) {
      String var1 = "";
      String var2 = WebApiUtils.httpGet("https://api.mojang.com/users/profiles/minecraft/" + var0);
      if (!var2.isEmpty()) {
         try {
            var1 = var2.split("d\":\"")[1].split("\"")[0];
         } catch (ArrayIndexOutOfBoundsException var4) {
         }
      }

      return var1;
   }

   public static int[] fetchDuelsStats(String var0, DuelsGameMode var1) {
      int[] var2 = new int[]{0, 0, 0};
      String var3 = var0;
      String var4 = WebApiUtils.httpGet("https://api.hypixel.net/player?key=" + WebApiUtils.hypixelApiKey + "&uuid=" + var3);
      if (!var4.isEmpty()) {
         if (!var4.equals("{\"success\":true,\"player\":null}")) {
            JsonObject var5;
            try {
               JsonObject var6 = parseJsonObject(var4).getAsJsonObject("player");
               var5 = var6.getAsJsonObject("stats").getAsJsonObject("Duels");
            } catch (NullPointerException var7) {
               return var2;
            }

            switch (DuelsGameModeSwitchMap.switchMap[var1.ordinal()]) {
               case 1:
                  var2[0] = getInt(var5, "wins");
                  var2[1] = getInt(var5, "losses");
                  var2[2] = getInt(var5, "current_winstreak");
                  break;
               case 2:
                  var2[0] = getInt(var5, "bridge_duel_wins");
                  var2[1] = getInt(var5, "bridge_duel_losses");
                  var2[2] = getInt(var5, "current_winstreak_mode_bridge_duel");
                  break;
               case 3:
                  var2[0] = getInt(var5, "uhc_duel_wins");
                  var2[1] = getInt(var5, "uhc_duel_losses");
                  var2[2] = getInt(var5, "current_winstreak_mode_uhc_duel");
                  break;
               case 4:
                  var2[0] = getInt(var5, "sw_duel_wins");
                  var2[1] = getInt(var5, "sw_duel_losses");
                  var2[2] = getInt(var5, "current_winstreak_mode_sw_duel");
                  break;
               case 5:
                  var2[0] = getInt(var5, "classic_duel_wins");
                  var2[1] = getInt(var5, "classic_duel_losses");
                  var2[2] = getInt(var5, "current_winstreak_mode_classic_duel");
                  break;
               case 6:
                  var2[0] = getInt(var5, "sumo_duel_wins");
                  var2[1] = getInt(var5, "sumo_duel_losses");
                  var2[2] = getInt(var5, "current_winstreak_mode_sumo_duel");
                  break;
               case 7:
                  var2[0] = getInt(var5, "op_duel_wins");
                  var2[1] = getInt(var5, "op_duel_losses");
                  var2[2] = getInt(var5, "current_winstreak_mode_op_duel");
            }

            return var2;
         } else {
            var2[0] = -1;
            return var2;
         }
      } else {
         return null;
      }
   }
}
