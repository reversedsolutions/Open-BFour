package keystrokesmod.enums;

public enum BedAuraBreakMode {
   Legit,
   Swap,
   Instant;

   public static BedAuraBreakMode[] values = new BedAuraBreakMode[]{Legit, BedAuraBreakMode.Instant, BedAuraBreakMode.Swap};
   public static BedAuraBreakMode[] cachedValues = getValues();

   public static BedAuraBreakMode fromName(String var0) {
      return Enum.valueOf(BedAuraBreakMode.class, var0);
   }

   public static BedAuraBreakMode[] getValues() {
      return (BedAuraBreakMode[])values.clone();
   }
}
