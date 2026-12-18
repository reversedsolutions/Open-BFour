package keystrokesmod.unnamed;

import keystrokesmod.enums.DuelsStatsMode;

public class EnumDuelModeSwitchMap {
   public static int[] switchMap = new int[((DuelsStatsMode[])DuelsStatsMode.values()).length];

   static {
      try {
         switchMap[DuelsStatsMode.OVERALL.ordinal()] = 1;
      } catch (NoSuchFieldError var7) {
      }

      try {
         switchMap[DuelsStatsMode.BRIDGE.ordinal()] = 2;
      } catch (NoSuchFieldError var6) {
      }

      try {
         switchMap[DuelsStatsMode.UHC.ordinal()] = 3;
      } catch (NoSuchFieldError var5) {
      }

      try {
         switchMap[DuelsStatsMode.SKYWARS.ordinal()] = 4;
      } catch (NoSuchFieldError var4) {
      }

      try {
         switchMap[DuelsStatsMode.CLASSIC.ordinal()] = 5;
      } catch (NoSuchFieldError var3) {
      }

      try {
         switchMap[DuelsStatsMode.SUMO.ordinal()] = 6;
      } catch (NoSuchFieldError var2) {
      }

      try {
         switchMap[DuelsStatsMode.OP.ordinal()] = 7;
      } catch (NoSuchFieldError var1) {
      }
   }
}
