package keystrokesmod.unnamed;

import keystrokesmod.enums.TowerMode;

public class EnumTowerModeSwitchMap {
   public static int[] switchMap = new int[((TowerMode[])TowerMode.values()).length];

   static {
      try {
         switchMap[TowerMode.Vanilla.ordinal()] = 1;
      } catch (NoSuchFieldError var7) {
      }

      try {
         switchMap[TowerMode.Fly.ordinal()] = 2;
      } catch (NoSuchFieldError var6) {
      }

      try {
         switchMap[TowerMode._2_tick.ordinal()] = 3;
      } catch (NoSuchFieldError var5) {
      }

      try {
         switchMap[TowerMode._2__5_tick.ordinal()] = 4;
      } catch (NoSuchFieldError var4) {
      }

      try {
         switchMap[TowerMode._4_tick.ordinal()] = 5;
      } catch (NoSuchFieldError var3) {
      }

      try {
         switchMap[TowerMode._5_tick.ordinal()] = 6;
      } catch (NoSuchFieldError var2) {
      }

      try {
         switchMap[TowerMode._6_tick.ordinal()] = 7;
      } catch (NoSuchFieldError var1) {
      }
   }
}
