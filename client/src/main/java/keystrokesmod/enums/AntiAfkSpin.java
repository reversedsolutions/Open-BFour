package keystrokesmod.enums;

public enum AntiAfkSpin {
   Left,
   Right,
   None,
   Random;

   public static AntiAfkSpin[] values = new AntiAfkSpin[]{AntiAfkSpin.None, AntiAfkSpin.Random, AntiAfkSpin.Right, AntiAfkSpin.Left};

   public static AntiAfkSpin[] getValues() {
      return (AntiAfkSpin[])values.clone();
   }

   public static AntiAfkSpin fromName(String var0) {
      return Enum.valueOf(AntiAfkSpin.class, var0);
   }
}
