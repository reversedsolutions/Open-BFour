package keystrokesmod.unnamed;

import keystrokesmod.enums.BedAuraBreakMode;

public class EnumBedAuraModeSwitchMap {
   public static int[] switchMap = new int[((BedAuraBreakMode[])BedAuraBreakMode.getValues()).length];

   static {
      try {
         switchMap[BedAuraBreakMode.Legit.ordinal()] = 1;
      } catch (NoSuchFieldError var3) {
      }

      try {
         switchMap[BedAuraBreakMode.Instant.ordinal()] = 2;
      } catch (NoSuchFieldError var2) {
      }

      try {
         switchMap[BedAuraBreakMode.Swap.ordinal()] = 3;
      } catch (NoSuchFieldError var1) {
      }
   }
}
