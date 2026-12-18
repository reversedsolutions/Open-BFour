package keystrokesmod.enums;

public enum AntiAfkMode {
   Backward,
   Forward,
   Shuffle,
   Wander,
   None;

   public static AntiAfkMode[] values = new AntiAfkMode[]{AntiAfkMode.None, AntiAfkMode.Shuffle, AntiAfkMode.Forward, Backward, AntiAfkMode.Wander};

   public static AntiAfkMode[] getValues() {
      return (AntiAfkMode[])values.clone();
   }

   public static AntiAfkMode fromName(String var0) {
      return Enum.valueOf(AntiAfkMode.class, var0);
   }
}
