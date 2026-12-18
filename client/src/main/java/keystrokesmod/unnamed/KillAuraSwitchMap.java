package keystrokesmod.unnamed;

import keystrokesmod.enums.KillAuraAutoBlockMode;
import keystrokesmod.enums.KillAuraSortMode;

public class KillAuraSwitchMap {
   public static int[] autoblockSwitchMap;
   public static int[] sortModeSwitchMap = new int[((KillAuraSortMode[])KillAuraSortMode.getValues()).length];

   static {
      try {
         sortModeSwitchMap[KillAuraSortMode.Distance.ordinal()] = 1;
      } catch (NoSuchFieldError var11) {
      }

      try {
         sortModeSwitchMap[KillAuraSortMode.Health.ordinal()] = 2;
      } catch (NoSuchFieldError var10) {
      }

      try {
         sortModeSwitchMap[KillAuraSortMode.Hurttime.ordinal()] = 3;
      } catch (NoSuchFieldError var9) {
      }

      try {
         sortModeSwitchMap[KillAuraSortMode.Yaw.ordinal()] = 4;
      } catch (NoSuchFieldError var8) {
      }

      autoblockSwitchMap = new int[((KillAuraAutoBlockMode[])KillAuraAutoBlockMode.values()).length];

      try {
         autoblockSwitchMap[KillAuraAutoBlockMode.Swap.ordinal()] = 1;
      } catch (NoSuchFieldError var7) {
      }

      try {
         autoblockSwitchMap[KillAuraAutoBlockMode.Partial.ordinal()] = 2;
      } catch (NoSuchFieldError var6) {
      }

      try {
         autoblockSwitchMap[KillAuraAutoBlockMode.Interact_A.ordinal()] = 3;
      } catch (NoSuchFieldError var5) {
      }

      try {
         autoblockSwitchMap[KillAuraAutoBlockMode.Interact_B.ordinal()] = 4;
      } catch (NoSuchFieldError var4) {
      }

      try {
         autoblockSwitchMap[KillAuraAutoBlockMode.Vanilla.ordinal()] = 5;
      } catch (NoSuchFieldError var3) {
      }

      try {
         autoblockSwitchMap[KillAuraAutoBlockMode.Damage.ordinal()] = 6;
      } catch (NoSuchFieldError var2) {
      }

      try {
         autoblockSwitchMap[KillAuraAutoBlockMode.Fake.ordinal()] = 7;
      } catch (NoSuchFieldError var1) {
      }
   }
}
