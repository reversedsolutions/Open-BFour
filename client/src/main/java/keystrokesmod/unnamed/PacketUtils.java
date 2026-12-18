package keystrokesmod.unnamed;

import keystrokesmod.Defaults;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C02PacketUseEntity;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.client.C09PacketHeldItemChange;
import net.minecraft.network.play.client.C0APacketAnimation;
import net.minecraft.network.play.client.C0DPacketCloseWindow;
import net.minecraft.network.play.client.C0EPacketClickWindow;
import net.minecraft.network.play.client.C16PacketClientStatus;
import net.minecraft.network.play.client.C07PacketPlayerDigging.Action;
import net.minecraft.network.play.client.C16PacketClientStatus.EnumState;

public class PacketUtils implements Defaults {
   public static Packet scriptPacket;
   public static boolean closeWindowSent;
   public static Packet sendingPacket;
   public static int heldItemSlot;
   public static Packet clientPacket;
   public static int slotSwapCount;
   public static boolean blockPlacementSent;
   public static int slotChangesSinceMove;
   public static int previousHeldItemSlot;
   public static int previousSlot;
   public static boolean blockPlacementQueued;
   public static int lastAction = -1;
   public static int currentSlot;
   public static boolean openInventorySent;
   public static boolean playerDiggingSent;
   public static boolean animationSent;
   public static boolean useEntitySent;
   public static boolean clickWindowSent;

   public static boolean canUseItem() {
      return !useEntitySent && !playerDiggingSent;
   }

   public static void sendScriptPacket(Packet var0) {
      scriptPacket = var0;
      sendPacket(var0);
      scriptPacket = null;
   }

   public static void sendPacket(Packet var0) {
      NetHandlerPlayClient netHandler = mc.getNetHandler();
      sendingPacket = var0;
      netHandler.addToSendQueue(var0);
      sendingPacket = null;
   }

   public static boolean canPlaceBlock() {
      return !blockPlacementSent && !playerDiggingSent;
   }

   public static void onPacketSend(Packet var0) {
      if (!(var0 instanceof C03PacketPlayer)) {
         if (!(var0 instanceof C0APacketAnimation)) {
            if (!(var0 instanceof C02PacketUseEntity)) {
               if (!(var0 instanceof C08PacketPlayerBlockPlacement)) {
                  if (!(var0 instanceof C07PacketPlayerDigging)) {
                     if (!(var0 instanceof C09PacketHeldItemChange)) {
                        if (!(var0 instanceof C0DPacketCloseWindow)) {
                           if (!(var0 instanceof C0EPacketClickWindow)) {
                              if (var0 instanceof C16PacketClientStatus) {
                                 C16PacketClientStatus var1 = (C16PacketClientStatus)var0;
                                 if (var1.getStatus() == EnumState.OPEN_INVENTORY_ACHIEVEMENT) {
                                    openInventorySent = true;
                                 }
                              }
                           } else {
                              clickWindowSent = true;
                           }
                        } else {
                           closeWindowSent = true;
                        }
                     } else {
                        previousHeldItemSlot = currentSlot;
                        currentSlot = ((C09PacketHeldItemChange)var0).getSlotId();
                        lastAction = 3;
                        slotChangesSinceMove++;
                     }
                  } else {
                     playerDiggingSent = true;
                     C07PacketPlayerDigging var2 = (C07PacketPlayerDigging)var0;
                     if (var2.getStatus() == Action.RELEASE_USE_ITEM) {
                        lastAction = 2;
                     }
                  }
               } else {
                  blockPlacementSent = true;
                  C08PacketPlayerBlockPlacement var3 = (C08PacketPlayerBlockPlacement)var0;
                  if (var3.getPlacedBlockDirection() == 255) {
                     lastAction = 1;
                  }
               }
            } else {
               useEntitySent = true;
            }
         } else {
            animationSent = true;
         }
      } else {
         closeWindowSent = false;
         openInventorySent = false;
         clickWindowSent = false;
         playerDiggingSent = false;
         blockPlacementSent = false;
         useEntitySent = false;
         animationSent = false;
         blockPlacementQueued = false;
         slotChangesSinceMove = 0;
      }
   }

   public static void resetState() {
      slotSwapCount = 0;
      lastAction = -1;
   }

   public static boolean isInteractionIdle() {
      return !useEntitySent && !blockPlacementSent && !playerDiggingSent;
   }

   public static void sendClientPacket(Packet var0) {
      clientPacket = var0;
      sendPacket(var0);
      clientPacket = null;
   }

   public static void trackOutgoingPacket(Packet var0) {
      if (!(var0 instanceof C08PacketPlayerBlockPlacement)) {
         if (var0 instanceof C09PacketHeldItemChange) {
            previousSlot = heldItemSlot;
            heldItemSlot = ((C09PacketHeldItemChange)var0).getSlotId();
            slotSwapCount++;
         }
      } else {
         blockPlacementQueued = true;
      }
   }
}
