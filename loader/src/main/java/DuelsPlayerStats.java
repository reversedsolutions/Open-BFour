import com.google.gson.JsonObject;

public class DuelsPlayerStats {
   public int losses;
   public boolean loaded = true;
   public int wins;
   public String playerName;
   public DuelsGameMode mode;
   public String uuid;
   public boolean error = false;
   public int winstreak;

   public void fetchStats() {
      if (this.uuid == null) {
         this.uuid = HypixelApiUtils.fetchUuidByName(this.playerName);
         if (this.uuid.isEmpty()) {
            this.loaded = false;
            return;
         }
      }

      String var1 = WebApiUtils.httpGet("https://api.hypixel.net/player?key=" + WebApiUtils.hypixelApiKey + "&uuid=" + this.uuid);
      if (!var1.isEmpty()) {
         if (!var1.equals("{\"success\":true,\"player\":null}")) {
            JsonObject var2;
            try {
               JsonObject var3 = HypixelApiUtils.parseJsonObject(var1).getAsJsonObject("player");
               this.playerName = var3.get("displayname").getAsString();
               var2 = var3.getAsJsonObject("stats").getAsJsonObject("Duels");
            } catch (NullPointerException var4) {
               return;
            }

            switch (GameModeStatsMap.ordinalMap[this.mode.ordinal()]) {
               case 1:
                  this.wins = HypixelApiUtils.getInt(var2, "wins");
                  this.losses = HypixelApiUtils.getInt(var2, "losses");
                  this.winstreak = HypixelApiUtils.getInt(var2, "current_winstreak");
                  break;
               case 2:
                  this.wins = HypixelApiUtils.getInt(var2, "bridge_duel_wins");
                  this.losses = HypixelApiUtils.getInt(var2, "bridge_duel_losses");
                  this.winstreak = HypixelApiUtils.getInt(var2, "current_winstreak_mode_bridge_duel");
                  break;
               case 3:
                  this.wins = HypixelApiUtils.getInt(var2, "uhc_duel_wins");
                  this.losses = HypixelApiUtils.getInt(var2, "uhc_duel_losses");
                  this.winstreak = HypixelApiUtils.getInt(var2, "current_winstreak_mode_uhc_duel");
                  break;
               case 4:
                  this.wins = HypixelApiUtils.getInt(var2, "sw_duel_wins");
                  this.losses = HypixelApiUtils.getInt(var2, "sw_duel_losses");
                  this.winstreak = HypixelApiUtils.getInt(var2, "current_winstreak_mode_sw_duel");
                  break;
               case 5:
                  this.wins = HypixelApiUtils.getInt(var2, "classic_duel_wins");
                  this.losses = HypixelApiUtils.getInt(var2, "classic_duel_losses");
                  this.winstreak = HypixelApiUtils.getInt(var2, "current_winstreak_mode_classic_duel");
                  break;
               case 6:
                  this.wins = HypixelApiUtils.getInt(var2, "sumo_duel_wins");
                  this.losses = HypixelApiUtils.getInt(var2, "sumo_duel_losses");
                  this.winstreak = HypixelApiUtils.getInt(var2, "current_winstreak_mode_sumo_duel");
                  break;
               case 7:
                  this.wins = HypixelApiUtils.getInt(var2, "op_duel_wins");
                  this.losses = HypixelApiUtils.getInt(var2, "op_duel_losses");
                  this.winstreak = HypixelApiUtils.getInt(var2, "current_winstreak_mode_op_duel");
            }
         } else {
            this.error = true;
         }
      } else {
         this.error = true;
      }
   }

   public DuelsPlayerStats(String var1, DuelsGameMode var2) {
      this.wins = 0;
      this.losses = 0;
      this.winstreak = 0;
      this.playerName = var1;
      this.mode = var2;
   }

   public DuelsPlayerStats(PlayerUuid var1, DuelsGameMode var2) {
      this.wins = 0;
      this.losses = 0;
      this.winstreak = 0;
      this.uuid = var1.uuid;
      this.mode = var2;
   }
}
