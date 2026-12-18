package keystrokesmod.enums;

import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.WeatherLightningModeSwitchMap;

public enum WeatherLightningMode {
   Frequent,
   Disabled,
   Chaotic,
   Intense,
   Vanilla,
   Common,
   Uncommon;

   public static WeatherLightningMode[] enumValues = new WeatherLightningMode[]{
      WeatherLightningMode.Disabled,
      WeatherLightningMode.Vanilla,
      WeatherLightningMode.Uncommon,
      WeatherLightningMode.Common,
      WeatherLightningMode.Frequent,
      WeatherLightningMode.Intense,
      WeatherLightningMode.Chaotic
   };
   public static WeatherLightningMode[] valuesCache = values();

   public boolean shouldStrike() {
      if (this != Vanilla) {
         double var1 = Math.random();
         switch (WeatherLightningModeSwitchMap.modeSwitchMap[this.ordinal()]) {
            case 1:
               return var1 > 0.9999;
            case 2:
               return var1 > 0.999;
            case 3:
               return var1 > 0.99;
            case 4:
               return var1 > 0.9;
            case 5:
               return var1 > 0.3;
            default:
               return false;
         }
      } else {
         return ClientUtils.getRandom().nextInt(100000) == 0;
      }
   }
}
