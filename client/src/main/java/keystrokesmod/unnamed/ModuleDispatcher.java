package keystrokesmod.unnamed;

import keystrokesmod.module.combat.AntiKnockback;
import keystrokesmod.module.combat.Hitbox;
import keystrokesmod.module.combat.KillAura;
import keystrokesmod.module.combat.RodAimbot;
import keystrokesmod.module.combat.WTap;
import keystrokesmod.module.minigames.AutoRequeue;
import keystrokesmod.module.minigames.AutoWho;
import keystrokesmod.module.minigames.Quakecraft;
import keystrokesmod.module.minigames.WoolWars;
import keystrokesmod.module.movement.Bhop;
import keystrokesmod.module.movement.InvMove;
import keystrokesmod.module.movement.LongJump;
import keystrokesmod.module.movement.NoSlow;
import keystrokesmod.module.other.AntiCheat;
import keystrokesmod.module.player.AntiFireball;
import keystrokesmod.module.player.AutoPlace;
import keystrokesmod.module.player.BedAura;
import keystrokesmod.module.player.Freecam;
import keystrokesmod.module.player.InvManager;
import keystrokesmod.module.player.NoFall;
import keystrokesmod.module.player.Scaffold;
import keystrokesmod.module.player.Tower;

public class ModuleDispatcher {
   public static void dispatchPostMotion() {
      if (ModuleManager.isEnabled(ModuleManager.killAura)) {
         KillAura.updateRotation();
      }

      if (ModuleManager.isEnabled(ModuleManager.noSlow)) {
         NoSlow.resetInteractState();
      }

      if (Quakecraft.shotPending) {
         Quakecraft.executeShot();
      }

      if (ScriptManager.scriptEventListener != null) {
         EventHandler.onPostMotion();
      }
   }

   public static void dispatchPreMotion(PlayerMotion var0) {
      PlayerUtils.updateGroundAirTicks(var0);
      if (Hitbox.interceptedAttack) {
         Hitbox.attackTarget();
      }

      if (ModuleManager.isEnabled(ModuleManager.wTap)) {
         WTap.clearSprintInput(var0);
      }

      if (KeystrokesMod.licenseKey.length() == 10) {
         if (ModuleManager.isEnabled(ModuleManager.bedAura)) {
            BedAura.updateBedAura(var0);
         }

         if (Tower.towerEnabled) {
            Tower.modifyMovementPacket(var0);
         }

         if (ModuleManager.isEnabled(ModuleManager.scaffold)) {
            Scaffold.modifyMovementPacket(var0);
         }

         if (ModuleManager.isEnabled(ModuleManager.noSlow)) {
            NoSlow.onMoveInput(var0);
         }

         if (AntiFireball.hasTarget) {
            AntiFireball.attackFireball();
         }

         if (ModuleManager.isEnabled(ModuleManager.bhop)) {
            Bhop.onMoveInput(var0);
         }

         if (ModuleManager.isEnabled(ModuleManager.longJump)) {
            LongJump.onMoveInput(var0);
         }

         if (ModuleManager.isEnabled(ModuleManager.autoPlace)) {
            AutoPlace.updateAutoPlace(var0);
         }

         if (ModuleManager.isEnabled(ModuleManager.antiKnockback)) {
            AntiKnockback.onPlayerInput(var0);
         }

         if (ModuleManager.isEnabled(ModuleManager.invMove)) {
            InvMove.onMoveInput(var0);
         }

         if (ModuleManager.isEnabled(ModuleManager.quakecraft)) {
            Quakecraft.updateTarget();
         }

         if (ModuleManager.isEnabled(ModuleManager.rodAimbot)) {
            RodAimbot.executeRodCast();
         }

         if (ModuleManager.isEnabled(ModuleManager.freecam)) {
            Freecam.applySpoofInput(var0);
         }

         if (ModuleManager.isEnabled(ModuleManager.noFall)) {
            NoFall.processMovementPacket(var0);
         }

         if (ModuleManager.isEnabled(ModuleManager.antiCheat)) {
            AntiCheat.updatePlayers(var0);
         }

         if (ScriptManager.scriptEventListener != null) {
            EventHandler.onPreMotion(var0);
         }
      }
   }

   public static void dispatchUpdate() {
      KeystrokesMod.resetDisabledModules();
      if (ModuleManager.isEnabled(ModuleManager.killAura)) {
         KillAura.updateKillAura();
      }

      if (ModuleManager.isEnabled(ModuleManager.scaffold)) {
         Scaffold.updateScaffold();
      }

      if (ModuleManager.isEnabled(ModuleManager.longJump)) {
         LongJump.onTickUpdate();
      }

      if (ModuleManager.isEnabled(ModuleManager.invManager)) {
         InvManager.tickInventoryManager();
      }

      if (ModuleManager.isEnabled(ModuleManager.woolWars)) {
         WoolWars.onTick();
      }

      if (ModuleManager.isEnabled(ModuleManager.autoRequeue)) {
         AutoRequeue.onTick();
      }

      if (ModuleManager.isEnabled(ModuleManager.autoWho)) {
         AutoWho.onTick();
      }

      if (ScriptManager.scriptEventListener != null) {
         EventHandler.onPreUpdate();
      }
   }
}
