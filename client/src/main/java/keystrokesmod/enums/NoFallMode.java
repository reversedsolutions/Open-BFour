package keystrokesmod.enums;

public enum NoFallMode {
   NoGround_B,
   Precision,
   NoGround_A,
   Spoof,
   Position,
   Extra,
   Single;

   public static NoFallMode[] enumValues = new NoFallMode[]{Spoof, Single, Extra, NoGround_A, NoGround_B, Precision, Position};
}
