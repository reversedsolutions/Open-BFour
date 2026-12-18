package keystrokesmod.enums;

public enum FreecamMode {
   Spoof,
   Freeze;

   public static FreecamMode[] values = new FreecamMode[]{Spoof, FreecamMode.Freeze};
   public static FreecamMode[] cachedValues = getValues();

   public static FreecamMode[] getValues() {
      return (FreecamMode[])values.clone();
   }

   public static FreecamMode fromName(String var0) {
      return Enum.valueOf(FreecamMode.class, var0);
   }
}
