public enum ClickStyle {
   Raven,
   SKid;

   public static ClickStyle[] enumValues = new ClickStyle[]{ClickStyle.Raven, ClickStyle.SKid};

   public static ClickStyle valueOfName(String var0) {
      return Enum.valueOf(ClickStyle.class, var0);
   }

   public static ClickStyle[] getValues() {
      return (ClickStyle[])enumValues.clone();
   }
}
