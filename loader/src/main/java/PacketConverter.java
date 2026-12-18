import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C01PacketChatMessage;
import net.minecraft.network.play.client.C02PacketUseEntity;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.client.C09PacketHeldItemChange;
import net.minecraft.network.play.client.C0APacketAnimation;
import net.minecraft.network.play.client.C0BPacketEntityAction;
import net.minecraft.network.play.client.C0DPacketCloseWindow;
import net.minecraft.network.play.client.C0EPacketClickWindow;
import net.minecraft.network.play.client.C0FPacketConfirmTransaction;
import net.minecraft.network.play.client.C10PacketCreativeInventoryAction;
import net.minecraft.network.play.client.C13PacketPlayerAbilities;
import net.minecraft.network.play.client.C16PacketClientStatus;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.network.play.server.S23PacketBlockChange;
import net.minecraft.network.play.server.S27PacketExplosion;
import net.minecraft.network.play.server.S3EPacketTeams;
import xyz.daikirai.raven.scripts.ScriptDefaults;

public class PacketConverter extends ScriptDefaults {
   public static ScriptDefaults.SPacket wrapServerPacket(Packet var0) {
      ScriptDefaults.SPacket var1;
      try {
         if (!(var0 instanceof S08PacketPlayerPosLook)) {
            if (!(var0 instanceof S12PacketEntityVelocity)) {
               if (!(var0 instanceof S23PacketBlockChange)) {
                  if (!(var0 instanceof S27PacketExplosion)) {
                     if (!(var0 instanceof S3EPacketTeams)) {
                        var1 = new ScriptDefaults.SPacket(var0);
                     } else {
                        var1 = new ScriptDefaults.S3E((S3EPacketTeams)var0);
                     }
                  } else {
                     var1 = new ScriptDefaults.S27((S27PacketExplosion)var0);
                  }
               } else {
                  var1 = new ScriptDefaults.S23((S23PacketBlockChange)var0);
               }
            } else {
               var1 = new ScriptDefaults.S12((S12PacketEntityVelocity)var0);
            }
         } else {
            var1 = new ScriptDefaults.S08((S08PacketPlayerPosLook)var0);
         }
      } catch (Exception var3) {
         var1 = null;
      }

      return var1;
   }

   public static ScriptDefaults.CPacket wrapClientPacket(Packet var0) {
      ScriptDefaults.CPacket var1;
      try {
         byte var2 = 0;
         if (!(var0 instanceof C0APacketAnimation)) {
            if (!(var0 instanceof C0BPacketEntityAction)) {
               if (!(var0 instanceof C0DPacketCloseWindow)) {
                  if (!(var0 instanceof C0EPacketClickWindow)) {
                     if (!(var0 instanceof C0FPacketConfirmTransaction)) {
                        if (!(var0 instanceof C01PacketChatMessage)) {
                           if (!(var0 instanceof C02PacketUseEntity)) {
                              if (!(var0 instanceof C03PacketPlayer)) {
                                 if (!(var0 instanceof C07PacketPlayerDigging)) {
                                    if (!(var0 instanceof C08PacketPlayerBlockPlacement)) {
                                       if (!(var0 instanceof C09PacketHeldItemChange)) {
                                          if (!(var0 instanceof C10PacketCreativeInventoryAction)) {
                                             if (!(var0 instanceof C13PacketPlayerAbilities)) {
                                                if (!(var0 instanceof C16PacketClientStatus)) {
                                                   var1 = new ScriptDefaults.CPacket(var0);
                                                } else {
                                                   var1 = new ScriptDefaults.C16(var2, (C16PacketClientStatus)var0);
                                                }
                                             } else {
                                                var1 = new ScriptDefaults.C13(var2, (C13PacketPlayerAbilities)var0);
                                             }
                                          } else {
                                             var1 = new ScriptDefaults.C10(var2, (C10PacketCreativeInventoryAction)var0);
                                          }
                                       } else {
                                          var1 = new ScriptDefaults.C09(var2, (C09PacketHeldItemChange)var0);
                                       }
                                    } else {
                                       var1 = new ScriptDefaults.C08(var2, (C08PacketPlayerBlockPlacement)var0);
                                    }
                                 } else {
                                    var1 = new ScriptDefaults.C07(var2, (C07PacketPlayerDigging)var0);
                                 }
                              } else {
                                 var1 = new ScriptDefaults.C03(var2, (C03PacketPlayer)var0);
                              }
                           } else {
                              var1 = new ScriptDefaults.C02(var2, (C02PacketUseEntity)var0);
                           }
                        } else {
                           var1 = new ScriptDefaults.C01(var2, (C01PacketChatMessage)var0);
                        }
                     } else {
                        var1 = new ScriptDefaults.C0F(var2, (C0FPacketConfirmTransaction)var0);
                     }
                  } else {
                     var1 = new ScriptDefaults.C0E(var2, (C0EPacketClickWindow)var0);
                  }
               } else {
                  var1 = new ScriptDefaults.C0D(var2, (C0DPacketCloseWindow)var0);
               }
            } else {
               var1 = new ScriptDefaults.C0B(var2, (C0BPacketEntityAction)var0);
            }
         } else {
            var1 = new ScriptDefaults.C0A(var2, (C0APacketAnimation)var0);
         }
      } catch (Exception var3) {
         var1 = null;
      }

      return var1;
   }
}
