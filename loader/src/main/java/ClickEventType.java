public enum ClickEventType {
   Tick,
   Render;

   public static ClickEventType[] enumValues = new ClickEventType[]{Tick, Render};

   public static ClickEventType[] getValues() {
      return (ClickEventType[])enumValues.clone();
   }

   public static ClickEventType valueOfName(String var0) {
      return Enum.valueOf(ClickEventType.class, var0);
   }
}
