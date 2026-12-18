public enum TickEventType {
   RENDER,
   TICK;

   public static TickEventType[] enumValues = new TickEventType[]{RENDER, TickEventType.TICK};

   public static TickEventType[] getValues() {
      return (TickEventType[])enumValues.clone();
   }

   public static TickEventType valueOfName(String var0) {
      return Enum.valueOf(TickEventType.class, var0);
   }
}
