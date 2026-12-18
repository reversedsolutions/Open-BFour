package keystrokesmod.module.other;

import keystrokesmod.enums.ReflectField;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.ItemUtils;
import keystrokesmod.unnamed.PacketUtils;
import net.minecraft.entity.Entity;
import net.minecraft.event.HoverEvent;
import net.minecraft.event.HoverEvent.Action;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C00PacketKeepAlive;
import net.minecraft.network.play.client.C01PacketChatMessage;
import net.minecraft.network.play.client.C02PacketUseEntity;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.client.C09PacketHeldItemChange;
import net.minecraft.network.play.client.C0BPacketEntityAction;
import net.minecraft.network.play.client.C0DPacketCloseWindow;
import net.minecraft.network.play.client.C0EPacketClickWindow;
import net.minecraft.network.play.client.C0FPacketConfirmTransaction;
import net.minecraft.network.play.client.C10PacketCreativeInventoryAction;
import net.minecraft.network.play.client.C14PacketTabComplete;
import net.minecraft.network.play.client.C15PacketClientSettings;
import net.minecraft.network.play.client.C16PacketClientStatus;
import net.minecraft.network.play.client.C17PacketCustomPayload;
import net.minecraft.network.play.server.S0BPacketAnimation;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.Vec3;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.ClientTickEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.Phase;
import net.minecraftforge.fml.common.network.internal.FMLProxyPacket;

public class ViewPackets extends Module {
   public static Packet lastPacket;
   public static ButtonSetting sent;
   public static ButtonSetting ignoreC00;
   public static ButtonSetting compactC03;
   public static ButtonSetting includeCancelled;
   public static ButtonSetting ignoreC03;
   public static ButtonSetting received;
   public static ButtonSetting logsOnly;
   public static long clientTicks;
   public static ButtonSetting ignoreC0F;

   public ViewPackets() {
      super("View Packets", Category.other, 0);
      this.addSetting(includeCancelled = new ButtonSetting("Include cancelled", true));
      this.addSetting(logsOnly = new ButtonSetting("Logs only", false));
      this.addSetting(sent = new ButtonSetting("Sent", false));
      this.addSetting(ignoreC00 = new ButtonSetting("Ignore C00", false));
      this.addSetting(ignoreC03 = new ButtonSetting("Ignore C03", false));
      this.addSetting(compactC03 = new ButtonSetting("Compact C03", false));
      this.addSetting(ignoreC0F = new ButtonSetting("Ignore C0F", false));
      this.addSetting(received = new ButtonSetting("Received", false));
   }

   @Override
   public void onDisable() {
      lastPacket = null;
      clientTicks = 0L;
   }

   static String formatReceivedPacket(Packet var0) {
      String var1 = "&a" + var0.getClass().getSimpleName();
      if (var0 instanceof S0BPacketAnimation) {
         Entity var2 = mc.theWorld.getEntityByID(((S0BPacketAnimation)var0).getEntityID());
         var1 = var1 + "\n&7Target: &b" + (var2 == null ? "null" : var2.getName());
         var1 = var1 + "\n&7Animation: &b" + ((S0BPacketAnimation)var0).getAnimationType();
      }

      return var1;
   }

   static double roundCoordinate(double var0) {
      return ClientUtils.round(var0, 3);
   }

   static String formatBoolean(boolean var0) {
      return !var0 ? "&cfalse" : "&atrue";
   }

   @SubscribeEvent
   public void onClientTick(ClientTickEvent var1) {
      if (var1.phase == Phase.START) {
         clientTicks++;
      }
   }

   public static void onPacketSent(Packet var0) {
      if (mc.isSingleplayer()) {
         if (var0.getClass().getSimpleName().charAt(0) == 'S') {
            return;
         }

         if (var0 instanceof FMLProxyPacket) {
            return;
         }
      }

      if (!ignoreC00.getValue() || !(var0 instanceof C00PacketKeepAlive)) {
         if (!ignoreC0F.getValue() || !(var0 instanceof C0FPacketConfirmTransaction)) {
            if (!(var0 instanceof C03PacketPlayer)
               || !ignoreC03.getValue() && (!compactC03.getValue() || lastPacket != null && !(lastPacket instanceof C03PacketPlayer))) {
               lastPacket = var0;
               logPacket(var0, true);
            }
         }
      }
   }

   static String formatSentPacket(Packet var0) {
      String var1 = (PacketUtils.sendingPacket != var0 ? "&a" : "&c") + var0.getClass().getSimpleName();
      if (!(var0 instanceof C07PacketPlayerDigging)) {
         if (!(var0 instanceof C09PacketHeldItemChange)) {
            if (!(var0 instanceof C0BPacketEntityAction)) {
               if (!(var0 instanceof C08PacketPlayerBlockPlacement)) {
                  if (!(var0 instanceof C02PacketUseEntity)) {
                     if (!(var0 instanceof C01PacketChatMessage)) {
                        if (!(var0 instanceof C14PacketTabComplete)) {
                           if (!(var0 instanceof C17PacketCustomPayload)) {
                              if (!(var0 instanceof C15PacketClientSettings)) {
                                 if (!(var0 instanceof C00PacketKeepAlive)) {
                                    if (!(var0 instanceof C16PacketClientStatus)) {
                                       if (!(var0 instanceof C10PacketCreativeInventoryAction)) {
                                          if (!(var0 instanceof C0DPacketCloseWindow)) {
                                             if (!(var0 instanceof C0EPacketClickWindow)) {
                                                if (!(var0 instanceof C0FPacketConfirmTransaction)) {
                                                   if (var0 instanceof C03PacketPlayer) {
                                                      C03PacketPlayer var2 = (C03PacketPlayer)var0;
                                                      var1 = var1 + "\n&7X: &b" + var2.getPositionX();
                                                      var1 = var1 + "\n&7Y: &b" + var2.getPositionY();
                                                      var1 = var1 + "\n&7Z: &b" + var2.getPositionZ();
                                                      var1 = var1 + "\n&7Yaw: &b" + var2.getYaw();
                                                      var1 = var1 + "\n&7Pitch: &b" + var2.getPitch();
                                                      var1 = var1 + "\n&7Ground: " + formatBoolean(var2.isOnGround());
                                                      var1 = var1 + "\n&7Moving: " + formatBoolean(var2.isMoving());
                                                      var1 = var1 + "\n&7Rotating: " + formatBoolean(var2.getRotating());
                                                   }
                                                } else {
                                                   var1 = var1 + "\n&7Window: &b" + ((C0FPacketConfirmTransaction)var0).getWindowId();
                                                   var1 = var1 + "\n&7Uid: &b" + ((C0FPacketConfirmTransaction)var0).getUid();
                                                }
                                             } else {
                                                C0EPacketClickWindow var30 = (C0EPacketClickWindow)var0;
                                                var1 = var1 + "\n&7Window: &b" + var30.getWindowId();
                                                var1 = var1 + "\n&7Slot: &b" + var30.getSlotId();
                                                var1 = var1 + "\n&7Button: &b" + var30.getUsedButton();
                                                var1 = var1 + "\n&7Mode: &b" + var30.getMode();
                                                var1 = var1 + "\n&7Action: &b" + var30.getActionNumber();
                                                var1 = var1 + "\n&7Item: &b" + ItemUtils.getItemNameFromStack(var30.getClickedItem());
                                             }
                                          } else {
                                             String var31 = "error";

                                             try {
                                                var31 = String.valueOf(ReflectField.windowId.get().getInt(var0));
                                             } catch (Exception var5) {
                                             }

                                             var1 = var1 + "\n&7Window: &b" + var31;
                                          }
                                       } else {
                                          var1 = var1 + "\n&7Slot: &b" + ((C10PacketCreativeInventoryAction)var0).getSlotId();
                                          var1 = var1 + "\n&7Item: &b" + ItemUtils.getItemNameFromStack(((C10PacketCreativeInventoryAction)var0).getStack());
                                       }
                                    } else {
                                       var1 = var1 + "\n&7Status: &b" + ((C16PacketClientStatus)var0).getStatus().name();
                                    }
                                 } else {
                                    var1 = var1 + "\n&7Key: &b" + ((C00PacketKeepAlive)var0).getKey();
                                 }
                              } else {
                                 var1 = var1 + "\n&7Language: &b" + ((C15PacketClientSettings)var0).getLang();
                                 var1 = var1 + "\n&7Chat visibility: &b" + ((C15PacketClientSettings)var0).getChatVisibility().name();
                              }
                           } else {
                              var1 = var1 + "\n&7Channel: &b" + ((C17PacketCustomPayload)var0).getChannelName();
                           }
                        } else {
                           var1 = var1 + "\n&7Message: &b" + ((C14PacketTabComplete)var0).getMessage();
                           BlockPos var32 = ((C14PacketTabComplete)var0).getTargetBlock();
                           var1 = var1 + "\n&7Target block: &b" + (var32 == null ? "null" : var32.getX() + "&7, &b" + var32.getY() + "&7, &b" + var32.getZ());
                        }
                     } else {
                        var1 = var1 + "\n&7Length: &b" + ((C01PacketChatMessage)var0).getMessage().length();
                     }
                  } else {
                     C02PacketUseEntity var33 = (C02PacketUseEntity)var0;
                     var1 = var1 + "\n&7Action: &b" + var33.getAction().name();
                     Entity var3 = var33.getEntityFromWorld(mc.theWorld);
                     var1 = var1 + "\n&7Target: &b" + (var3 == null ? "null" : var3.getName() + " " + var3.getEntityId());
                     Vec3 var4 = var33.getHitVec();
                     if (var4 == null) {
                        var1 = var1 + "\n&7Hit vec: &bnull";
                     } else {
                        var1 = var1
                           + "\n&7Hit vec: &b"
                           + roundCoordinate(var4.xCoord)
                           + "&7, &b"
                           + roundCoordinate(var4.yCoord)
                           + "&7, &b"
                           + roundCoordinate(var4.zCoord);
                     }
                  }
               } else {
                  C08PacketPlayerBlockPlacement var34 = (C08PacketPlayerBlockPlacement)var0;
                  var1 = var1 + "\n&7Item: &b" + ItemUtils.getItemNameFromStack(var34.getStack());
                  int var36 = var34.getPlacedBlockDirection();
                  var1 = var1 + "\n&7Direction: &b" + var36 + (var36 == 255 ? "" : " " + EnumFacing.getFront(var36));
                  BlockPos var38 = var34.getPosition();
                  var1 = var1 + "\n&7Position: &b" + (var38 == null ? "null" : var38.getX() + "&7, &b" + var38.getY() + "&7, &b" + var38.getZ());
                  var1 = var1
                     + "\n&7Offset: &b"
                     + roundCoordinate(var34.getPlacedBlockOffsetX())
                     + "&7, &b"
                     + roundCoordinate(var34.getPlacedBlockOffsetY())
                     + "&7, &b"
                     + roundCoordinate(var34.getPlacedBlockOffsetZ());
               }
            } else {
               var1 = var1 + "\n&7Action: &b" + ((C0BPacketEntityAction)var0).getAction().name();
               var1 = var1 + "\n&7Aux data: &b" + ((C0BPacketEntityAction)var0).getAuxData();
            }
         } else {
            var1 = var1 + "\n&7Swap to slot: &b" + ((C09PacketHeldItemChange)var0).getSlotId();
         }
      } else {
         C07PacketPlayerDigging var35 = (C07PacketPlayerDigging)var0;
         var1 = var1 + "\n&7Status: &b" + (var35.getStatus() == null ? "null" : var35.getStatus().name());
         var1 = var1 + "\n&7Facing: &b" + (var35.getFacing() == null ? "null" : var35.getFacing().ordinal() + " " + var35.getFacing().name().toLowerCase());
         BlockPos var37 = var35.getPosition();
         var1 = var1 + "\n&7Position: &b" + (var37 == null ? "null" : var37.getX() + "&7, &b" + var37.getY() + "&7, &b" + var37.getZ());
      }

      return var1 + "\n&7Client tick: &e" + clientTicks + " " + System.currentTimeMillis() % 1000000L;
   }

   public static void onPacketReceived(Packet var0) {
      if (!mc.isSingleplayer() || var0.getClass().getSimpleName().charAt(0) != 'C') {
         logPacket(var0, false);
      }
   }

   static void logPacket(Packet var0, boolean var1) {
      String var2 = "&7" + (!var1 ? "Received" : "Sent") + " packet (t:&b" + clientTicks + "&7): ";
      String var3 = !var1 ? formatReceivedPacket(var0) : formatSentPacket(var0);
      String var4 = (!(var0 instanceof C03PacketPlayer) ? "&d" : "&6") + var0.getClass().getSimpleName();
      ChatComponentText var5 = new ChatComponentText(ClientUtils.translateColors("&7[&dR&7]&r " + var2));
      if (ClientUtils.isInGame() && !logsOnly.getValue()) {
         ChatStyle var9 = new ChatStyle();
         var9.setChatHoverEvent(new HoverEvent(Action.SHOW_TEXT, new ChatComponentText(ClientUtils.translateColors(var3))));
         var5.appendSibling(new ChatComponentText(ClientUtils.translateColors(var4)).setChatStyle(var9));
         mc.thePlayer.addChatMessage(var5);
      } else {
         String[] var6 = var3.split("\n");

         for (int var7 = 0; var7 < var6.length; var7++) {
            String var8 = ClientUtils.stripColorCodes(ClientUtils.translateColors(var6[var7]));
            if (var7 != 0) {
               if (var7 == var6.length - 1) {
                  var8 = var8 + " " + (PacketUtils.sendingPacket != var0 ? "Vanilla" : "Client");
               }

               ClientUtils.logger.info("  " + var8);
            } else {
               ClientUtils.logger.info(ClientUtils.stripColorCodes(ClientUtils.translateColors(var2)) + var8);
            }
         }
      }
   }
}
