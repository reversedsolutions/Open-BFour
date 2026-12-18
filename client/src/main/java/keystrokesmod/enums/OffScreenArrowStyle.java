package keystrokesmod.enums;

public enum OffScreenArrowStyle {
   Greater_than,
   Triangle,
   Caret;

   public static OffScreenArrowStyle[] values = new OffScreenArrowStyle[]{OffScreenArrowStyle.Caret, Greater_than, Triangle};

   public static OffScreenArrowStyle fromName(String var0) {
      return Enum.valueOf(OffScreenArrowStyle.class, var0);
   }

   public static OffScreenArrowStyle[] getValues() {
      return (OffScreenArrowStyle[])values.clone();
   }
}
