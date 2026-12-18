public enum DuelsGameMode {
   SKYWARS,
   OVERALL,
   SUMO,
   BRIDGE,
   CLASSIC,
   OP,
   UHC;

   public static DuelsGameMode[] enumValues = new DuelsGameMode[]{
      OVERALL, DuelsGameMode.BRIDGE, DuelsGameMode.UHC, SKYWARS, DuelsGameMode.CLASSIC, DuelsGameMode.SUMO, DuelsGameMode.OP
   };

   public static DuelsGameMode valueOfName(String var0) {
      return Enum.valueOf(DuelsGameMode.class, var0);
   }

   public static DuelsGameMode[] getValues() {
      return (DuelsGameMode[])enumValues.clone();
   }
}
