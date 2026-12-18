package keystrokesmod.unnamed;

import net.minecraft.util.EnumFacing;

public class TrajectoriesFacingSwitch {
   public static int[] switchMap = new int[((EnumFacing[])EnumFacing.values()).length];

   static {
      try {
         switchMap[EnumFacing.WEST.ordinal()] = 1;
      } catch (NoSuchFieldError var6) {
      }

      try {
         switchMap[EnumFacing.EAST.ordinal()] = 2;
      } catch (NoSuchFieldError var5) {
      }

      try {
         switchMap[EnumFacing.NORTH.ordinal()] = 3;
      } catch (NoSuchFieldError var4) {
      }

      try {
         switchMap[EnumFacing.SOUTH.ordinal()] = 4;
      } catch (NoSuchFieldError var3) {
      }

      try {
         switchMap[EnumFacing.DOWN.ordinal()] = 5;
      } catch (NoSuchFieldError var2) {
      }

      try {
         switchMap[EnumFacing.UP.ordinal()] = 6;
      } catch (NoSuchFieldError var1) {
      }
   }
}
