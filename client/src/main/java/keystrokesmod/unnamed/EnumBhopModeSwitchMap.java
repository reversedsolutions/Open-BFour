package keystrokesmod.unnamed;

import keystrokesmod.enums.BhopMode;

public class EnumBhopModeSwitchMap {
   public static int[] switchMap = new int[((BhopMode[])BhopMode.values()).length];

   static {
      try {
         switchMap[BhopMode.Ground.ordinal()] = 1;
      } catch (NoSuchFieldError var8) {
      }

      try {
         switchMap[BhopMode.Damage.ordinal()] = 2;
      } catch (NoSuchFieldError var7) {
      }

      try {
         switchMap[BhopMode.Strafe.ordinal()] = 3;
      } catch (NoSuchFieldError var6) {
      }

      try {
         switchMap[BhopMode.Glide.ordinal()] = 4;
      } catch (NoSuchFieldError var5) {
      }

      try {
         switchMap[BhopMode._8_tick.ordinal()] = 5;
      } catch (NoSuchFieldError var4) {
      }

      try {
         switchMap[BhopMode._9_tick.ordinal()] = 6;
      } catch (NoSuchFieldError var3) {
      }

      try {
         switchMap[BhopMode._9_tick_strafe.ordinal()] = 7;
      } catch (NoSuchFieldError var2) {
      }

      try {
         switchMap[BhopMode._11_tick_strafe.ordinal()] = 8;
      } catch (NoSuchFieldError var1) {
      }
   }
}
