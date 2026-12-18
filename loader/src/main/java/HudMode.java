public enum HudMode {
   KOPAMED,
   ASTOLFO,
   ASTOLFO2,
   ASTOLFO3,
   RAVEN2,
   RAVEN;

   public static HudMode[] enumValues = new HudMode[]{HudMode.RAVEN, HudMode.RAVEN2, ASTOLFO, HudMode.ASTOLFO2, HudMode.ASTOLFO3, KOPAMED};

   public static HudMode valueOfName(String var0) {
      return Enum.valueOf(HudMode.class, var0);
   }

   public static HudMode[] getValues() {
      return (HudMode[])enumValues.clone();
   }
}
