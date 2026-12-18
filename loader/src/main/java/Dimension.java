public enum Dimension {
   END(1),
   OVERWORLD(0),
   NETHER(-1);

   public int dimensionId;
   public static Dimension[] enumValues = new Dimension[]{NETHER, OVERWORLD, END};

   public static Dimension valueOfName(String var0) {
      return Enum.valueOf(Dimension.class, var0);
   }

   public int getDimensionID() {
      return this.dimensionId;
   }

    Dimension(int var3) {
      this.dimensionId = var3;
   }

   public static Dimension[] getValues() {
      return (Dimension[])enumValues.clone();
   }
}
