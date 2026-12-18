package keystrokesmod.enums;

public enum CustomCape {
   None(null),
   Anime(CapeType.CAPE_ANIME),
   Aqua(CapeType.CAPE_RVN_AQUA),
   Yellow(CapeType.CAPE_RVN_YELLOW),
   Green(CapeType.CAPE_RVN_GREEN),
   Red(CapeType.CAPE_RVN_RED),
   Purple(CapeType.CAPE_RVN_PURPLE);

   public CapeType cape;
   public static CustomCape[] values = new CustomCape[]{
      CustomCape.None, CustomCape.Purple, CustomCape.Red, CustomCape.Green, CustomCape.Yellow, CustomCape.Aqua, CustomCape.Anime
   };
   public static CustomCape[] cachedValues = getValues();

   public static CustomCape[] getValues() {
      return (CustomCape[])values.clone();
   }

   public static CustomCape fromName(String var0) {
      return Enum.valueOf(CustomCape.class, var0);
   }

    CustomCape(CapeType var3) {
      this.cape = var3;
   }
}
