package keystrokesmod.unnamed;

import keystrokesmod.enums.NoFallMode;

public class NoFallModeSwitchMap {
   public static int[] modeSwitchMap = new int[((NoFallMode[])NoFallMode.values()).length];

   static {
      try {
         modeSwitchMap[NoFallMode.Spoof.ordinal()] = 1;
      } catch (NoSuchFieldError var7) {
      }

      try {
         modeSwitchMap[NoFallMode.Single.ordinal()] = 2;
      } catch (NoSuchFieldError var6) {
      }

      try {
         modeSwitchMap[NoFallMode.Extra.ordinal()] = 3;
      } catch (NoSuchFieldError var5) {
      }

      try {
         modeSwitchMap[NoFallMode.NoGround_A.ordinal()] = 4;
      } catch (NoSuchFieldError var4) {
      }

      try {
         modeSwitchMap[NoFallMode.NoGround_B.ordinal()] = 5;
      } catch (NoSuchFieldError var3) {
      }

      try {
         modeSwitchMap[NoFallMode.Precision.ordinal()] = 6;
      } catch (NoSuchFieldError var2) {
      }

      try {
         modeSwitchMap[NoFallMode.Position.ordinal()] = 7;
      } catch (NoSuchFieldError var1) {
      }
   }
}
