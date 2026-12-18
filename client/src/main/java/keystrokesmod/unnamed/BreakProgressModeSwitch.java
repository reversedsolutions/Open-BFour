package keystrokesmod.unnamed;

import keystrokesmod.enums.BreakProgressMode;

public class BreakProgressModeSwitch {
   public static int[] modeSwitch = new int[((BreakProgressMode[])BreakProgressMode.values()).length];

   static {
      try {
         modeSwitch[BreakProgressMode.Percentage.ordinal()] = 1;
      } catch (NoSuchFieldError var3) {
      }

      try {
         modeSwitch[BreakProgressMode.Seconds.ordinal()] = 2;
      } catch (NoSuchFieldError var2) {
      }

      try {
         modeSwitch[BreakProgressMode.Raw.ordinal()] = 3;
      } catch (NoSuchFieldError var1) {
      }
   }
}
