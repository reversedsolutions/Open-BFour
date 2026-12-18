package keystrokesmod.enums;

public enum MovementDirection {
   FORWARD_RIGHT(true, true, false),
   BACK(false, false, true),
   LEFT(false, false, false),
   FORWARD_LEFT(true, true, false),
   BACK_LEFT(true, false, true),
   RIGHT(false, false, false),
   FORWARD(false, true, false),
   BACK_RIGHT(true, false, true),
   NONE(false, false, false);

   public static MovementDirection[] enumValues = new MovementDirection[]{
      MovementDirection.NONE,
      MovementDirection.FORWARD,
      MovementDirection.FORWARD_LEFT,
      FORWARD_RIGHT,
      BACK,
      MovementDirection.BACK_LEFT,
      MovementDirection.BACK_RIGHT,
      MovementDirection.LEFT,
      MovementDirection.RIGHT
   };
   public boolean diagonal;
   public boolean forward;
   public boolean backward;

    MovementDirection(boolean var3, boolean var4, boolean var5) {
      this.diagonal = var3;
      this.forward = var4;
      this.backward = var5;
   }
}
