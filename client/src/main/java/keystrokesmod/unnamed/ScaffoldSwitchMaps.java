package keystrokesmod.unnamed;

import keystrokesmod.enums.FastScaffoldMode;
import keystrokesmod.enums.ScaffoldRotation;
import net.minecraft.util.EnumFacing;

public class ScaffoldSwitchMaps {
   public static int[] facingSwitch;
   public static int[] swingModeSwitch;
   public static int[] towerModeSwitch = new int[((FastScaffoldMode[])FastScaffoldMode.getValues()).length];

   static {
      try {
         towerModeSwitch[FastScaffoldMode.Constant.ordinal()] = 1;
      } catch (NoSuchFieldError var16) {
      }

      try {
         towerModeSwitch[FastScaffoldMode.Edge.ordinal()] = 2;
      } catch (NoSuchFieldError var15) {
      }

      try {
         towerModeSwitch[FastScaffoldMode.Float.ordinal()] = 3;
      } catch (NoSuchFieldError var14) {
      }

      try {
         towerModeSwitch[FastScaffoldMode.Jump_A.ordinal()] = 4;
      } catch (NoSuchFieldError var13) {
      }

      try {
         towerModeSwitch[FastScaffoldMode.Jump_B.ordinal()] = 5;
      } catch (NoSuchFieldError var12) {
      }

      try {
         towerModeSwitch[FastScaffoldMode.Jump_C.ordinal()] = 6;
      } catch (NoSuchFieldError var11) {
      }

      try {
         towerModeSwitch[FastScaffoldMode.Jump_D.ordinal()] = 7;
      } catch (NoSuchFieldError var10) {
      }

      try {
         towerModeSwitch[FastScaffoldMode.Side.ordinal()] = 8;
      } catch (NoSuchFieldError var9) {
      }

      facingSwitch = new int[((EnumFacing[])EnumFacing.values()).length];

      try {
         facingSwitch[EnumFacing.NORTH.ordinal()] = 1;
      } catch (NoSuchFieldError var8) {
      }

      try {
         facingSwitch[EnumFacing.SOUTH.ordinal()] = 2;
      } catch (NoSuchFieldError var7) {
      }

      try {
         facingSwitch[EnumFacing.EAST.ordinal()] = 3;
      } catch (NoSuchFieldError var6) {
      }

      try {
         facingSwitch[EnumFacing.WEST.ordinal()] = 4;
      } catch (NoSuchFieldError var5) {
      }

      try {
         facingSwitch[EnumFacing.UP.ordinal()] = 5;
      } catch (NoSuchFieldError var4) {
      }

      try {
         facingSwitch[EnumFacing.DOWN.ordinal()] = 6;
      } catch (NoSuchFieldError var3) {
      }

      swingModeSwitch = new int[((ScaffoldRotation[])ScaffoldRotation.values()).length];

      try {
         swingModeSwitch[ScaffoldRotation.Simple.ordinal()] = 1;
      } catch (NoSuchFieldError var2) {
      }

      try {
         swingModeSwitch[ScaffoldRotation.Lazy.ordinal()] = 2;
      } catch (NoSuchFieldError var1) {
      }
   }
}
