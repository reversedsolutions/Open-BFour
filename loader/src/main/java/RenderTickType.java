public enum RenderTickType {
   Render,
   Tick;

   public static RenderTickType[] enumValues = new RenderTickType[]{RenderTickType.Tick, Render};

   public static RenderTickType valueOfName(String var0) {
      return Enum.valueOf(RenderTickType.class, var0);
   }

   public static RenderTickType[] getValues() {
      return (RenderTickType[])enumValues.clone();
   }
}
