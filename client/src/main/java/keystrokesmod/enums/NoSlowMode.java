package keystrokesmod.enums;

public enum NoSlowMode {
   Jump,
   Invalid,
   Interact,
   Sneak,
   Float,
   Vanilla;

   public static NoSlowMode[] values = new NoSlowMode[]{NoSlowMode.Vanilla, Float, Interact, Invalid, Jump, Sneak};
   public static NoSlowMode[] cachedValues = getValues();

   public static NoSlowMode[] getValues() {
      return (NoSlowMode[])values.clone();
   }

   public static NoSlowMode fromName(String var0) {
      return Enum.valueOf(NoSlowMode.class, var0);
   }
}
