package keystrokesmod.enums;

public enum FlyMode {
   Fast,
   Vanilla;

   public static FlyMode[] valuesCache = values();
   public static FlyMode[] enumValues = new FlyMode[]{FlyMode.Vanilla, Fast};
}
