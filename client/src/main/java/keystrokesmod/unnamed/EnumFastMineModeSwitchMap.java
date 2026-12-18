package keystrokesmod.unnamed;

import keystrokesmod.enums.FastMineMode;

public class EnumFastMineModeSwitchMap {
   public static int[] switchMap = new int[((FastMineMode[])FastMineMode.values()).length];

   static {
      try {
         switchMap[FastMineMode.Pre.ordinal()] = 1;
      } catch (NoSuchFieldError var3) {
      }

      try {
         switchMap[FastMineMode.Post.ordinal()] = 2;
      } catch (NoSuchFieldError var2) {
      }

      try {
         switchMap[FastMineMode.Increment.ordinal()] = 3;
      } catch (NoSuchFieldError var1) {
      }
   }
}
