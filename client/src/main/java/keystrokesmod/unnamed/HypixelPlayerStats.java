package keystrokesmod.unnamed;

public class HypixelPlayerStats {
   public boolean hasRank;
   public double wlr;
   public String displayName;
   public int level;
   public boolean failed;
   public HypixelStats stats;
   public String uuid;
   public int winstreak;
   public double fkdr;
   public boolean invalid;

   public HypixelPlayerStats(String var1) {
      this.uuid = var1;
      this.stats = ApiUtils.fetchHypixelBedwarsStats(var1);
      if (this.stats == null) {
         this.failed = true;
      } else if (!(this.invalid = this.stats.notFound)) {
         if (!this.stats.displayName.isEmpty()) {
            this.displayName = this.stats.displayName;
         }

         this.hasRank = this.stats.hasRank;
         this.level = this.stats.bedwarsLevel;
         this.winstreak = this.stats.winstreak;
         this.fkdr = ClientUtils.round(this.stats.fkdr, 1);
         this.wlr = ClientUtils.round(this.stats.wlr, 1);
      }
   }
}
