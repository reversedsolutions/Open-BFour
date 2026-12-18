package keystrokesmod.unnamed;

import keystrokesmod.enums.BedWarsAlert;

public class EnumBedWarsAlertSwitchMap {
   public static int[] switchMap = new int[((BedWarsAlert[])BedWarsAlert.getValues()).length];

   static {
      try {
         switchMap[BedWarsAlert.DIA_ARMOR.ordinal()] = 1;
      } catch (NoSuchFieldError var5) {
      }

      try {
         switchMap[BedWarsAlert.FIREBALL.ordinal()] = 2;
      } catch (NoSuchFieldError var4) {
      }

      try {
         switchMap[BedWarsAlert.INVIS.ordinal()] = 3;
      } catch (NoSuchFieldError var3) {
      }

      try {
         switchMap[BedWarsAlert.OBBY.ordinal()] = 4;
      } catch (NoSuchFieldError var2) {
      }

      try {
         switchMap[BedWarsAlert.PEARL.ordinal()] = 5;
      } catch (NoSuchFieldError var1) {
      }
   }
}
