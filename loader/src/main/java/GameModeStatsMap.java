public class GameModeStatsMap {
   public static int[] ordinalMap = new int[((DuelsGameMode[])DuelsGameMode.getValues()).length];

   static {
      try {
         ordinalMap[DuelsGameMode.OVERALL.ordinal()] = 1;
      } catch (NoSuchFieldError var7) {
      }

      try {
         ordinalMap[DuelsGameMode.BRIDGE.ordinal()] = 2;
      } catch (NoSuchFieldError var6) {
      }

      try {
         ordinalMap[DuelsGameMode.UHC.ordinal()] = 3;
      } catch (NoSuchFieldError var5) {
      }

      try {
         ordinalMap[DuelsGameMode.SKYWARS.ordinal()] = 4;
      } catch (NoSuchFieldError var4) {
      }

      try {
         ordinalMap[DuelsGameMode.CLASSIC.ordinal()] = 5;
      } catch (NoSuchFieldError var3) {
      }

      try {
         ordinalMap[DuelsGameMode.SUMO.ordinal()] = 6;
      } catch (NoSuchFieldError var2) {
      }

      try {
         ordinalMap[DuelsGameMode.OP.ordinal()] = 7;
      } catch (NoSuchFieldError var1) {
      }
   }
}
