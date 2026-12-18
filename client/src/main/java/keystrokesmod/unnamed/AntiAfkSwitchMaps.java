package keystrokesmod.unnamed;

import keystrokesmod.enums.AntiAfkMode;
import keystrokesmod.enums.AntiAfkSpin;

public class AntiAfkSwitchMaps {
   public static int[] spinSwitchMap = new int[((AntiAfkSpin[])AntiAfkSpin.getValues()).length];
   public static int[] afkModeSwitchMap;

   static {
      try {
         spinSwitchMap[AntiAfkSpin.Random.ordinal()] = 1;
      } catch (NoSuchFieldError var7) {
      }

      try {
         spinSwitchMap[AntiAfkSpin.Right.ordinal()] = 2;
      } catch (NoSuchFieldError var6) {
      }

      try {
         spinSwitchMap[AntiAfkSpin.Left.ordinal()] = 3;
      } catch (NoSuchFieldError var5) {
      }

      afkModeSwitchMap = new int[((AntiAfkMode[])AntiAfkMode.getValues()).length];

      try {
         afkModeSwitchMap[AntiAfkMode.Shuffle.ordinal()] = 1;
      } catch (NoSuchFieldError var4) {
      }

      try {
         afkModeSwitchMap[AntiAfkMode.Forward.ordinal()] = 2;
      } catch (NoSuchFieldError var3) {
      }

      try {
         afkModeSwitchMap[AntiAfkMode.Backward.ordinal()] = 3;
      } catch (NoSuchFieldError var2) {
      }

      try {
         afkModeSwitchMap[AntiAfkMode.Wander.ordinal()] = 4;
      } catch (NoSuchFieldError var1) {
      }
   }
}
