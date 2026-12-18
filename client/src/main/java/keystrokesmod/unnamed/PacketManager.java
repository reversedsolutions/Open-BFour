package keystrokesmod.unnamed;

import keystrokesmod.Defaults;
import keystrokesmod.module.client.Assistant;
import keystrokesmod.module.combat.AntiKnockback;
import keystrokesmod.module.combat.JumpReset;
import keystrokesmod.module.combat.KillAura;
import keystrokesmod.module.minigames.BedWars;
import keystrokesmod.module.minigames.DuelsStats;
import keystrokesmod.module.movement.Bhop;
import keystrokesmod.module.movement.InvMove;
import keystrokesmod.module.movement.LongJump;
import keystrokesmod.module.movement.NoSlow;
import keystrokesmod.module.other.AntiCheat;
import keystrokesmod.module.other.ChatBypass;
import keystrokesmod.module.other.DebugAC;
import keystrokesmod.module.other.LatencyAlerts;
import keystrokesmod.module.other.Test;
import keystrokesmod.module.other.ViewPackets;
import keystrokesmod.module.player.AutoPlace;
import keystrokesmod.module.player.BedAura;
import keystrokesmod.module.player.Blink;
import keystrokesmod.module.player.FakeLag;
import keystrokesmod.module.player.FastPlace;
import keystrokesmod.module.player.Freecam;
import keystrokesmod.module.player.NoRotate;
import keystrokesmod.module.player.Scaffold;
import keystrokesmod.module.player.Tower;
import keystrokesmod.module.world.Weather;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.ThreadQuickExitException;
import net.minecraft.network.play.client.C01PacketChatMessage;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.client.C09PacketHeldItemChange;
import net.minecraft.network.play.client.C0APacketAnimation;
import net.minecraft.network.play.client.C0DPacketCloseWindow;
import net.minecraft.network.play.client.C0EPacketClickWindow;
import net.minecraft.network.play.client.C16PacketClientStatus;
import net.minecraft.network.play.server.S03PacketTimeUpdate;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.network.play.server.S23PacketBlockChange;
import net.minecraft.network.play.server.S27PacketExplosion;
import net.minecraft.network.play.server.S2FPacketSetSlot;
import net.minecraft.network.play.server.S30PacketWindowItems;
import net.minecraft.network.play.server.S3EPacketTeams;

public class PacketManager implements Defaults {
   public static boolean onSendPacket(Packet var0) {
      if (PacketUtils.clientPacket != null && PacketUtils.clientPacket == var0) {
         return postSendPacket(var0, ModuleManager.isEnabled(ModuleManager.viewPackets) && ViewPackets.sent.getValue());
      }

      boolean var1 = false;
      if (ModuleManager.isEnabled(ModuleManager.viewPackets) && ViewPackets.sent.getValue()) {
         if (!ViewPackets.includeCancelled.getValue()) {
            var1 = true;
         } else {
            ViewPackets.onPacketSent(var0);
         }
      }

      PacketUtils.onPacketSend(var0);
      if (var0 instanceof C01PacketChatMessage) {
         String var2 = ((C01PacketChatMessage)var0).getMessage();
         if (Assistant.handleAskCommand(var2)) {
            return false;
         }

         if (ModuleManager.isEnabled(ModuleManager.chatBypass) && ChatBypass.processChatMessage(var2)) {
            return false;
         }
      }

      if (ScriptManager.scriptEventListener != null && PacketUtils.scriptPacket != var0 && !EventHandler.onPacketSent(var0)) {
         return false;
      }

      if (ModuleManager.isEnabled(ModuleManager.freecam) && !Freecam.allowPacket(var0)) {
         return false;
      }

      if (ModuleManager.isEnabled(ModuleManager.fakeLag) && !FakeLag.delayPacket(var0)) {
         return false;
      }

      if (ModuleManager.isEnabled(ModuleManager.killAura) && !KillAura.allowOutgoingPacket(var0)) {
         return false;
      }

      if (!(var0 instanceof C03PacketPlayer)) {
         if (!(var0 instanceof C09PacketHeldItemChange)) {
            if (!(var0 instanceof C07PacketPlayerDigging)) {
               if (!(var0 instanceof C08PacketPlayerBlockPlacement)) {
                  if (!(var0 instanceof C0APacketAnimation)) {
                     if (!(var0 instanceof C16PacketClientStatus)) {
                        if (!(var0 instanceof C0DPacketCloseWindow)) {
                           if (var0 instanceof C0EPacketClickWindow
                              && ModuleManager.isEnabled(ModuleManager.invMove)
                              && !InvMove.onClickWindowPacket((C0EPacketClickWindow)var0)) {
                              return false;
                           }
                        } else if (ModuleManager.isEnabled(ModuleManager.invMove) && !InvMove.onCloseWindowPacket((C0DPacketCloseWindow)var0)) {
                           return false;
                        }
                     } else if (ModuleManager.isEnabled(ModuleManager.invMove) && !InvMove.onClientStatusPacket((C16PacketClientStatus)var0)) {
                        return false;
                     }
                  } else if (ModuleManager.isEnabled(ModuleManager.autoPlace) && !AutoPlace.consumePlacementSkip()) {
                     return false;
                  }
               } else {
                  C08PacketPlayerBlockPlacement var3 = (C08PacketPlayerBlockPlacement)var0;
                  if (ModuleManager.isEnabled(ModuleManager.noSlow) && !NoSlow.onBlockPlacementPacket(var3)) {
                     return false;
                  }

                  if (ModuleManager.isEnabled(ModuleManager.bedAura) && !BedAura.allowPlaceBlockPacket(var3)) {
                     return false;
                  }

                  if (ModuleManager.isEnabled(ModuleManager.autoPlace) && !AutoPlace.allowPlacementPacket(var3)) {
                     return false;
                  }

                  if (ModuleManager.isEnabled(ModuleManager.fastPlace) && !FastPlace.shouldAllowBlockPlacement(var3)) {
                     return false;
                  }

                  if (ModuleManager.isEnabled(ModuleManager.antiKnockback)) {
                     AntiKnockback.onBlockPlacement(var3);
                  }

                  PlayerUtils.handleBlockPlacementPacket(var3);
               }
            } else {
               C07PacketPlayerDigging var4 = (C07PacketPlayerDigging)var0;
               if (ModuleManager.isEnabled(ModuleManager.noSlow) && !NoSlow.onPlayerDiggingPacket(var4)) {
                  return false;
               }

               if (ModuleManager.isEnabled(ModuleManager.bedAura) && !BedAura.allowDigPacket(var4)) {
                  return false;
               }

               if (ModuleManager.isEnabled(ModuleManager.autoPlace) && !AutoPlace.processDiggingPacket(var4)) {
                  return false;
               }

               if (ModuleManager.isEnabled(ModuleManager.test)) {
                  Test.onPlayerDigging(var4);
               }
            }
         } else {
            C09PacketHeldItemChange var5 = (C09PacketHeldItemChange)var0;
            if (ModuleManager.isEnabled(ModuleManager.bedAura) && !BedAura.allowHeldItemChangePacket(var5)) {
               return false;
            }
         }
      } else if (ModuleManager.isEnabled(ModuleManager.autoPlace)) {
         AutoPlace.recordPostPlaceDelay();
      }

      return ModuleManager.isEnabled(ModuleManager.blink) && !Blink.queuePacket(var0) ? false : postSendPacket(var0, var1);
   }

   public static void onReceivePacket(Packet var0, INetHandler var1) {
      if (ModuleManager.isEnabled(ModuleManager.viewPackets) && ViewPackets.received.getValue()) {
         ViewPackets.onPacketReceived(var0);
      }

      if (ScriptManager.scriptEventListener == null || EventHandler.onPacketReceived(var0)) {
         if (!(var0 instanceof S08PacketPlayerPosLook) || NoRotate.processSetback((S08PacketPlayerPosLook)var0)) {
            if (ModuleManager.isEnabled(ModuleManager.latencyAlerts)) {
               LatencyAlerts.onPacketReceived();
            }

            if (ModuleManager.isEnabled(ModuleManager.antiCheat)) {
               AntiCheat.onPacketReceive(var0);
            }

            if (!ModuleManager.isEnabled(ModuleManager.fakeLag) || !FakeLag.shouldCancelPacket(var0)) {
               if (!(var0 instanceof S03PacketTimeUpdate)) {
                  if (!(var0 instanceof S12PacketEntityVelocity)) {
                     if (!(var0 instanceof S23PacketBlockChange)) {
                        if (!(var0 instanceof S27PacketExplosion)) {
                           if (!(var0 instanceof S2FPacketSetSlot)) {
                              if (!(var0 instanceof S30PacketWindowItems)) {
                                 if (var0 instanceof S3EPacketTeams && ModuleManager.isEnabled(ModuleManager.duelsStats)) {
                                    DuelsStats.onTeamPacket((S3EPacketTeams)var0);
                                 }
                              } else if (ModuleManager.isEnabled(ModuleManager.killAura) && KillAura.shouldCancelWindowItems((S30PacketWindowItems)var0)) {
                                 return;
                              }
                           } else if (ModuleManager.isEnabled(ModuleManager.killAura) && KillAura.shouldCancelSetSlot((S2FPacketSetSlot)var0)) {
                              return;
                           }
                        } else {
                           S27PacketExplosion var2 = (S27PacketExplosion)var0;
                           if (ModuleManager.isEnabled(ModuleManager.longJump) && LongJump.onExplosionPacket(var2)) {
                              return;
                           }

                           if (ModuleManager.isEnabled(ModuleManager.bedAura) && BedAura.shouldCancelExplosionKnockback(var2)) {
                              return;
                           }

                           if (ModuleManager.isEnabled(ModuleManager.antiKnockback) && AntiKnockback.onExplosionPacket(var2)) {
                              return;
                           }

                           if (Scaffold.scaffolding && Scaffold.cancelKnockback.getValue() && (Tower.towering || PlayerUtils.isMoving())) {
                              return;
                           }

                           if (ModuleManager.isEnabled(ModuleManager.jumpReset)) {
                              JumpReset.onExplosionPacket(var2);
                           }
                        }
                     } else {
                        BedWars.onBlockChange((S23PacketBlockChange)var0);
                     }
                  } else {
                     S12PacketEntityVelocity var4 = (S12PacketEntityVelocity)var0;
                     if (var4.getEntityID() == mc.thePlayer.getEntityId()) {
                        if (Scaffold.scaffolding && Scaffold.cancelKnockback.getValue() && (Tower.towering || PlayerUtils.isMoving())) {
                           return;
                        }

                        if (ModuleManager.isEnabled(ModuleManager.bedAura) && BedAura.shouldCancelVelocity(var4)) {
                           return;
                        }

                        if (ModuleManager.isEnabled(ModuleManager.antiKnockback) && AntiKnockback.onVelocityPacket(var4)) {
                           return;
                        }

                        if (ModuleManager.isEnabled(ModuleManager.jumpReset) && JumpReset.onVelocityPacket(var4)) {
                           return;
                        }

                        if (ModuleManager.isEnabled(ModuleManager.killAura)) {
                           KillAura.onVelocityPacket(var4);
                        }

                        if (ModuleManager.isEnabled(ModuleManager.bhop)) {
                           Bhop.onVelocityPacket(var4);
                        }
                     }
                  }
               } else {
                  S03PacketTimeUpdate var5 = (S03PacketTimeUpdate)var0;
                  if (ModuleManager.isEnabled(ModuleManager.weather) && Weather.shouldCancelTimeUpdate(var5)) {
                     return;
                  }
               }

               try {
                  var0.processPacket(var1);
               } catch (ThreadQuickExitException var3) {
               }
            }
         }
      }
   }

   static boolean postSendPacket(Packet var0, boolean var1) {
      PacketUtils.trackOutgoingPacket(var0);
      boolean var2 = true;
      if (var0 instanceof C09PacketHeldItemChange && ModuleManager.isEnabled(ModuleManager.killAura) && !KillAura.canSendHeldItemChange()) {
         var2 = false;
      }

      if (var1 && (var2 || ViewPackets.includeCancelled.getValue())) {
         ViewPackets.onPacketSent(var0);
      }

      if (var2 && ModuleManager.isEnabled(ModuleManager.debugAc)) {
         DebugAC.checkPacket(var0);
      }

      return var2;
   }
}
