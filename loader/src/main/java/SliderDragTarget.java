public enum SliderDragTarget {
   NONE,
   MIN,
   MAX;

   public static SliderDragTarget[] enumValues = new SliderDragTarget[]{MIN, MAX, NONE};

   public static SliderDragTarget valueOfName(String var0) {
      return Enum.valueOf(SliderDragTarget.class, var0);
   }

   public static SliderDragTarget[] getValues() {
      return (SliderDragTarget[])enumValues.clone();
   }
}
