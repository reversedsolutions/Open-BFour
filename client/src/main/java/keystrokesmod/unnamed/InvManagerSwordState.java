package keystrokesmod.unnamed;

public class InvManagerSwordState {
   public static int swordScoreTieCount;
   public static double currentSwordScore = -1.0;
   public static int currentSwordSlot = -1;

   static void resetSwordState() {
      currentSwordSlot = -1;
      currentSwordScore = -1;
   }
}
