public class DuelsGameModeSwitchMap {
   public static int[] switchMap = new int[((DuelsGameMode[])DuelsGameMode.getValues()).length];

   static {
      try {
         switchMap[DuelsGameMode.OVERALL.ordinal()] = 1;
      } catch (NoSuchFieldError var7) {
      }

      try {
         switchMap[DuelsGameMode.BRIDGE.ordinal()] = 2;
      } catch (NoSuchFieldError var6) {
      }

      try {
         switchMap[DuelsGameMode.UHC.ordinal()] = 3;
      } catch (NoSuchFieldError var5) {
      }

      try {
         switchMap[DuelsGameMode.SKYWARS.ordinal()] = 4;
      } catch (NoSuchFieldError var4) {
      }

      try {
         switchMap[DuelsGameMode.CLASSIC.ordinal()] = 5;
      } catch (NoSuchFieldError var3) {
      }

      try {
         switchMap[DuelsGameMode.SUMO.ordinal()] = 6;
      } catch (NoSuchFieldError var2) {
      }

      try {
         switchMap[DuelsGameMode.OP.ordinal()] = 7;
      } catch (NoSuchFieldError var1) {
      }
   }
}
