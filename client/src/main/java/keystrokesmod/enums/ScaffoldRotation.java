package keystrokesmod.enums;

public enum ScaffoldRotation {
   Lazy,
   Simple,
   Strict;

   public static ScaffoldRotation[] valuesCache = values();
   public static ScaffoldRotation[] enumValues = new ScaffoldRotation[]{Simple, Strict, Lazy};
}
