package keystrokesmod.unnamed;

import keystrokesmod.enums.WeatherLightningMode;

public class WeatherLightningModeSwitchMap {
   public static int[] modeSwitchMap = new int[((WeatherLightningMode[])WeatherLightningMode.values()).length];

   static {
      try {
         modeSwitchMap[WeatherLightningMode.Uncommon.ordinal()] = 1;
      } catch (NoSuchFieldError var5) {
      }

      try {
         modeSwitchMap[WeatherLightningMode.Common.ordinal()] = 2;
      } catch (NoSuchFieldError var4) {
      }

      try {
         modeSwitchMap[WeatherLightningMode.Frequent.ordinal()] = 3;
      } catch (NoSuchFieldError var3) {
      }

      try {
         modeSwitchMap[WeatherLightningMode.Intense.ordinal()] = 4;
      } catch (NoSuchFieldError var2) {
      }

      try {
         modeSwitchMap[WeatherLightningMode.Chaotic.ordinal()] = 5;
      } catch (NoSuchFieldError var1) {
      }
   }
}
