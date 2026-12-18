package keystrokesmod.unnamed;

import keystrokesmod.Defaults;
import keystrokesmod.enums.MovementFixSource;
import keystrokesmod.module.combat.KillAura;
import keystrokesmod.module.combat.RodAimbot;
import keystrokesmod.module.minigames.Quakecraft;
import keystrokesmod.module.minigames.WoolWars;
import keystrokesmod.module.movement.InvMove;
import keystrokesmod.module.movement.LongJump;
import keystrokesmod.module.movement.NoSlow;
import keystrokesmod.module.player.AntiFireball;
import keystrokesmod.module.player.BedAura;
import keystrokesmod.module.player.Freecam;
import keystrokesmod.module.player.Scaffold;
import keystrokesmod.module.player.WaterBucket;
import net.minecraft.entity.EntityLivingBase;

public class RotationManager implements Defaults {
   public static float lastPitch;
   public static float lastReportedPitch;
   public static boolean wasRotating;
   public static MovementFixSource rotationSource;
   public static float lastYaw;
   public static float rotationPitch;
   public static float rotationYaw;
   public static boolean rotating;

   public static float getInterpolatedPitch(EntityLivingBase var0, float var1) {
      return var0 == mc.thePlayer && rotating
         ? lastReportedPitch + (rotationPitch - lastReportedPitch) * var1
         : var0.prevRotationPitch + (var0.rotationPitch - var0.prevRotationPitch) * var1;
   }

   public static void setRotation(float[] var0) {
      rotationYaw = var0[0];
      rotationPitch = var0[1];
   }

   public static void setLastRotation(float var0, float var1, float var2) {
      lastYaw = var0;
      lastPitch = var1;
      lastReportedPitch = var2;
   }

   public static float[] getModuleRotation(float var0, float var1) {
      float[] var2;
      if (Freecam.isSpoofModeActive() && (var2 = Freecam.getSpoofRotations()) != null) {
         rotationSource = MovementFixSource.FREECAM;
      } else if ((var2 = Scaffold.getRotations(var0, var1)) != null) {
         rotationSource = MovementFixSource.SCAFFOLD;
      } else if (LongJump.fireballDelayTicks > 0 && (var2 = LongJump.getFireballRotation()) != null) {
         rotationSource = MovementFixSource.LONGJUMP;
      } else if (ModuleManager.isEnabled(ModuleManager.waterBucket) && (var2 = WaterBucket.getSilentAimRotations()) != null) {
         rotationSource = MovementFixSource.WATERBUCKET;
      } else if (NoSlow.interactDelayTicks > 0 && (var2 = NoSlow.getTargetRotation()) != null) {
         rotationSource = MovementFixSource.NOSLOW;
      } else if (ModuleManager.isEnabled(ModuleManager.bedAura) && (var2 = BedAura.getBedAuraRotations(var0, var1)) != null) {
         rotationSource = MovementFixSource.BEDAURA;
      } else if (KillAura.activeRotationMode.silent && (var2 = KillAura.getTargetRotations(var0, var1)) != null) {
         rotationSource = MovementFixSource.KILLAURA;
      } else if (ModuleManager.isEnabled(ModuleManager.antiFireball) && (var2 = AntiFireball.getFireballRotations(var0, var1)) != null) {
         rotationSource = MovementFixSource.ANTIFIREBALL;
      } else if (ModuleManager.isEnabled(ModuleManager.quakecraft) && (var2 = Quakecraft.getAimRotations()) != null) {
         rotationSource = MovementFixSource.QUAKECRAFT;
      } else if (ModuleManager.isEnabled(ModuleManager.rodAimbot) && (var2 = RodAimbot.getRodRotations()) != null) {
         rotationSource = MovementFixSource.RODAIMBOT;
      } else if (ModuleManager.isEnabled(ModuleManager.woolWars) && (var2 = WoolWars.getPlaceRotations(var0, var1)) != null) {
         rotationSource = MovementFixSource.WOOLWARS;
      } else if (ModuleManager.isEnabled(ModuleManager.invMove) && (var2 = InvMove.getSavedRotation()) != null) {
         rotationSource = MovementFixSource.INVMANAGER;
      } else if (ScriptManager.scriptEventListener != null && (var2 = EventHandler.getRotations()) != null) {
         rotationSource = MovementFixSource.SCRIPT;
      }

      return var2;
   }
}
