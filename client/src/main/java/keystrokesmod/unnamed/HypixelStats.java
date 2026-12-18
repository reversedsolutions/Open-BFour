package keystrokesmod.unnamed;

public class HypixelStats {
   public double threesWlr;
   public int soloWins;
   public double duelsWlr;
   public double doublesWlr;
   public boolean notFound;
   public int threesFinalKills;
   public int soloLosses;
   public int wins;
   public int soloFinalDeaths;
   public int threesWins;
   public boolean hasRank;
   public int gamesPlayed;
   public double doublesFkdr;
   public int doublesLosses;
   public int foursFinalKills;
   public String displayName;
   public int finalDeaths;
   public double maxModeWinstreak;
   public int doublesFinalKills;
   public double minFkdr;
   public int doublesFinalDeaths;
   public int soloFinalKills;
   public int foursLosses;
   public int doublesWins;
   public double soloWlr;
   public double threesFkdr;
   public int foursFinalDeaths;
   public int losses;
   public int threesWinstreak;
   public double fkdr;
   public double foursFkdr;
   public int doublesWinstreak;
   public int bedsLost;
   public boolean partyChannel;
   public double wlr;
   public int foursWinstreak;
   public int duelsLosses;
   public double maxFkdr;
   public int threesLosses;
   public int threesFinalDeaths;
   public int finalKills;
   public int winstreak;
   public int foursWins;
   public double soloFkdr;
   public int bedwarsLevel;
   public double foursWlr;
   public int soloWinstreak;
   public int duelsWins;
   public int duelsWinstreak;

   public HypixelStats(
      String var1,
      boolean var2,
      boolean var3,
      int var4,
      int var5,
      int var6,
      int var7,
      int var8,
      int var9,
      int var10,
      int var11,
      int var12,
      int var13,
      int var14,
      int var15,
      int var16,
      int var17,
      int var18,
      int var19,
      int var20,
      int var21,
      int var22,
      int var23,
      int var24,
      int var25,
      int var26,
      int var27,
      int var28,
      int var29,
      int var30,
      int var31,
      int var32,
      int var33,
      int var34
   ) {
      this.displayName = var1;
      this.partyChannel = var2;
      this.hasRank = var3;
      this.bedwarsLevel = var4;
      this.gamesPlayed = var5;
      this.bedsLost = var6;
      this.wins = var7;
      this.losses = var8;
      this.winstreak = var9;
      this.finalKills = var10;
      this.finalDeaths = var11;
      this.soloWins = var12;
      this.soloLosses = var13;
      this.soloWinstreak = var14;
      this.soloFinalKills = var15;
      this.soloFinalDeaths = var16;
      this.doublesWins = var17;
      this.doublesLosses = var18;
      this.doublesWinstreak = var19;
      this.doublesFinalKills = var20;
      this.doublesFinalDeaths = var21;
      this.threesWins = var22;
      this.threesLosses = var23;
      this.threesWinstreak = var24;
      this.threesFinalKills = var25;
      this.threesFinalDeaths = var26;
      this.foursWins = var27;
      this.foursLosses = var28;
      this.foursWinstreak = var29;
      this.foursFinalKills = var30;
      this.foursFinalDeaths = var31;
      this.duelsWinstreak = var32;
      this.duelsWins = var33;
      this.duelsLosses = var34;
      this.fkdr = var11 != 0 ? this.roundToTwoDecimals((double)var10 / var11) : var10;
      this.wlr = var8 != 0 ? this.roundToTwoDecimals((double)var7 / var8) : var7;
      this.soloFkdr = var16 != 0 ? this.roundToTwoDecimals((double)var15 / var16) : var15;
      this.soloWlr = var13 != 0 ? this.roundToTwoDecimals((double)var12 / var13) : var12;
      this.doublesFkdr = var21 != 0 ? this.roundToTwoDecimals((double)var20 / var21) : var20;
      this.doublesWlr = var18 != 0 ? this.roundToTwoDecimals((double)var17 / var18) : var17;
      this.threesFkdr = var26 != 0 ? this.roundToTwoDecimals((double)var25 / var26) : var25;
      this.threesWlr = var23 != 0 ? this.roundToTwoDecimals((double)var22 / var23) : var22;
      this.foursFkdr = var31 != 0 ? this.roundToTwoDecimals((double)var30 / var31) : var30;
      this.foursWlr = var28 != 0 ? this.roundToTwoDecimals((double)var27 / var28) : var27;
      this.duelsWlr = var34 != 0 ? this.roundToTwoDecimals((double)var33 / var34) : var33;
      this.maxModeWinstreak = Math.max(Math.max(var14, var19), Math.max(var24, var29));
      this.maxFkdr = Math.max(Math.max(this.soloFkdr, this.doublesFkdr), Math.max(this.threesFkdr, this.foursFkdr));
      this.minFkdr = Math.min(Math.min(this.soloFkdr, this.doublesFkdr), Math.min(this.threesFkdr, this.foursFkdr));
   }

   double roundToTwoDecimals(double var1) {
      return Math.round(var1 * 100.0) / 100.0;
   }

   public HypixelStats(boolean var1) {
      this.notFound = var1;
      this.bedwarsLevel = 0;
   }
}
