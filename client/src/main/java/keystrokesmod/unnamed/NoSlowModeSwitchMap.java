package keystrokesmod.unnamed;

import keystrokesmod.enums.NoSlowMode;

public class NoSlowModeSwitchMap {
   public static int[] modeSwitchMap = new int[((NoSlowMode[])NoSlowMode.getValues()).length];

   static {
      try {
         modeSwitchMap[NoSlowMode.Float.ordinal()] = 1;
      } catch (NoSuchFieldError var5) {
      }

      try {
         modeSwitchMap[NoSlowMode.Jump.ordinal()] = 2;
      } catch (NoSuchFieldError var4) {
      }

      try {
         modeSwitchMap[NoSlowMode.Interact.ordinal()] = 3;
      } catch (NoSuchFieldError var3) {
      }

      try {
         modeSwitchMap[NoSlowMode.Invalid.ordinal()] = 4;
      } catch (NoSuchFieldError var2) {
      }

      try {
         modeSwitchMap[NoSlowMode.Sneak.ordinal()] = 5;
      } catch (NoSuchFieldError var1) {
      }
   }
}
