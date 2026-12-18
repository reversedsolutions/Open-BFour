package keystrokesmod.unnamed;

import keystrokesmod.enums.FlyMode;

public class FlyModeSwitchMap {
   public static int[] flyModeMap = new int[((FlyMode[])FlyMode.values()).length];

   static {
      try {
         flyModeMap[FlyMode.Vanilla.ordinal()] = 1;
      } catch (NoSuchFieldError var2) {
      }

      try {
         flyModeMap[FlyMode.Fast.ordinal()] = 2;
      } catch (NoSuchFieldError var1) {
      }
   }
}
