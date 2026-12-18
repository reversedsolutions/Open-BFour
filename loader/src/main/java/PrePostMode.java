public enum PrePostMode {
   PRE,
   POST;

   public static PrePostMode[] enumValues = new PrePostMode[]{PRE, POST};

   public static PrePostMode valueOfName(String var0) {
      return Enum.valueOf(PrePostMode.class, var0);
   }

   public static PrePostMode[] getValues() {
      return (PrePostMode[])enumValues.clone();
   }
}
