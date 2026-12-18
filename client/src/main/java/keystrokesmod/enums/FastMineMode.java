package keystrokesmod.enums;

public enum FastMineMode {
   Post,
   Increment,
   Pre;

   public static FastMineMode[] valuesCache = values();
   public static FastMineMode[] enumValues = new FastMineMode[]{FastMineMode.Pre, Post, Increment};
}
