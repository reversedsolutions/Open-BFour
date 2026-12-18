package keystrokesmod.enums;

import keystrokesmod.Defaults;
import keystrokesmod.module.player.Scaffold;
import keystrokesmod.module.player.Tower;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.PlayerUtils;
import org.lwjgl.input.Mouse;

public enum FastScaffoldMode {
   Float(true, false),
   Disabled(false, false),
   Side(true, false),
   Jump_C(true, true),
   Jump_A(false, true),
   Vanilla(true, false),
   Jump_B(false, true),
   Jump_D(true, true),
   Constant(false, false),
   Edge(false, false);

   public static FastScaffoldMode[] values = new FastScaffoldMode[]{
      FastScaffoldMode.Disabled,
      FastScaffoldMode.Vanilla,
      FastScaffoldMode.Constant,
      FastScaffoldMode.Edge,
      Float,
      FastScaffoldMode.Jump_A,
      FastScaffoldMode.Jump_B,
      FastScaffoldMode.Jump_C,
      FastScaffoldMode.Jump_D,
      FastScaffoldMode.Side
   };
   public int floatJumpTriggered;
   public boolean requiresForwardInput;
   public int modeState;
   public static FastScaffoldMode[] cachedValues = getValues();
   public boolean isJumpMode;
   public double jumpHeightThreshold;

   public void onEnable() {
      if (this == Jump_B || this == Jump_C) {
         this.jumpHeightThreshold = 2.2;
      } else if (this != Jump_D) {
         if (this == Side) {
            this.modeState = 4;
         }
      } else {
         this.jumpHeightThreshold = 2.5;
      }
   }

   public boolean canFastScaffold() {
      if (this == Disabled) {
         return false;
      }

      if (!Tower.towering && !PlayerUtils.isJumpKeyDown() && !Defaults.mc.thePlayer.isSneaking()) {
         if (this != Float) {
            if (!PlayerUtils.isMoving()) {
               return false;
            }

            if (this.requiresForwardInput && !this.isJumpMode && !PlayerUtils.getMoveDirection().forward) {
               return false;
            }
         }

         if (Scaffold.fastOnRMB.getValue() && !Mouse.isButtonDown(1)) {
            return false;
         } else if (this == Edge) {
            return Defaults.mc.thePlayer.onGround && !PlayerUtils.isMovingDiagonally();
         } else {
            return this != Side ? true : !PlayerUtils.isMovingDiagonally();
         }
      } else {
         return false;
      }
   }

   public static FastScaffoldMode fromName(String var0) {
      return Enum.valueOf(FastScaffoldMode.class, var0);
   }

   public static FastScaffoldMode[] getValues() {
      return (FastScaffoldMode[])values.clone();
   }

   public void onDisable(boolean var1) {
      if (this.isJumpMode && !var1 && !Tower.towering && Tower.slowedTicks.getValue() > 0.0) {
         ClientUtils.setForwardSpeed(0.05);
      }

      this.modeState = 0;
   }

    FastScaffoldMode(boolean var3, boolean var4) {
      this.requiresForwardInput = var3;
      this.isJumpMode = var4;
   }
}
