package keystrokesmod.enums;

public enum LongJumpMode {
   Vanilla(false),
   Fireball_Auto(true);

   public static LongJumpMode[] values = new LongJumpMode[]{Vanilla, Fireball_Auto};
   public boolean usesFireball;

   public static LongJumpMode fromName(String var0) {
      return Enum.valueOf(LongJumpMode.class, var0);
   }

   public static LongJumpMode[] getValues() {
      return (LongJumpMode[])values.clone();
   }

    LongJumpMode(boolean var3) {
      this.usesFireball = var3;
   }
}
