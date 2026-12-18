package keystrokesmod.unnamed;

import keystrokesmod.enums.LongJumpMode;

public class LongJumpModeSwitch {
   public static int[] modeSwitch = new int[((LongJumpMode[])LongJumpMode.getValues()).length];

   static {
      try {
         modeSwitch[LongJumpMode.Vanilla.ordinal()] = 1;
      } catch (NoSuchFieldError var2) {
      }

      try {
         modeSwitch[LongJumpMode.Fireball_Auto.ordinal()] = 2;
      } catch (NoSuchFieldError var1) {
      }
   }
}
