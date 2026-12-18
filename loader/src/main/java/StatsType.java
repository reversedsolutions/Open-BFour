public enum StatsType {
   WLR,
   OVERALLTHREAT,
   PLAYER_NAME,
   LEVEL,
   FINALS,
   WINS,
   WS,
   NICKED,
   BBBLR,
   FKDR;

   public static StatsType[] enumValues = new StatsType[]{
      LEVEL, PLAYER_NAME, StatsType.NICKED, StatsType.WS, StatsType.BBBLR, StatsType.FKDR, WLR, FINALS, WINS, OVERALLTHREAT
   };

   public static StatsType valueOfName(String var0) {
      return Enum.valueOf(StatsType.class, var0);
   }

   public static StatsType[] getValues() {
      return (StatsType[])enumValues.clone();
   }
}
