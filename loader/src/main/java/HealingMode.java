public enum HealingMode {
   FOOD,
   ALL,
   SOUP,
   GAPPLE;

   public static HealingMode[] enumValues = new HealingMode[]{SOUP, HealingMode.GAPPLE, FOOD, ALL};

   public static HealingMode[] getValues() {
      return (HealingMode[])enumValues.clone();
   }

   public static HealingMode valueOfName(String var0) {
      return Enum.valueOf(HealingMode.class, var0);
   }
}
