package keystrokesmod.unnamed;

import keystrokesmod.enums.TargetHudMode;

public class TargetHudModeSwitchMap {
   public static int[] modeSwitchMap = new int[((TargetHudMode[])TargetHudMode.values()).length];

   static {
      try {
         modeSwitchMap[TargetHudMode.Modern.ordinal()] = 1;
      } catch (NoSuchFieldError var2) {
      }

      try {
         modeSwitchMap[TargetHudMode.Legacy.ordinal()] = 2;
      } catch (NoSuchFieldError var1) {
      }
   }
}
