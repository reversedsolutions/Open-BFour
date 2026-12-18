package keystrokesmod.module.minigames;

import java.util.Iterator;
import java.util.concurrent.atomic.AtomicBoolean;
import keystrokesmod.enums.DuelsStatsMode;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.unnamed.ApiUtils;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.KeystrokesMod;
import keystrokesmod.unnamed.PlayerUtils;
import net.minecraft.network.play.server.S3EPacketTeams;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class DuelsStats extends Module {
   public static int teamEntryCount;
   public static ButtonSetting threatLevel;
   public static DuelsStatsMode selectedMode = DuelsStatsMode.OVERALL;
   public static String[] threatLevelStrings = new String[]{"&4VERY HIGH", "&cHIGH", "&6MODERATE", "&aLOW", "&2VERY LOW"};
   public static ButtonSetting sendOnJoin;
   public static AtomicBoolean clearChatPending = new AtomicBoolean();
   public static SliderSetting mode;

   static void onOpponentFound(String var0) {
      if (sendOnJoin.getValue()) {
         ClientUtils.sendMessage("&7Opponent found: &b" + var0);
      }

      String var1 = var0;
      KeystrokesMod.getExecutorService().execute(() -> displayStats(var1));
   }

   @SubscribeEvent
   public void onChatReceived(ClientChatReceivedEvent var1) {
      if (var1.type != 2 && ClientUtils.isInGame()) {
         if (clearChatPending.compareAndSet(true, false)) {
            ClientUtils.sendRawMessage("");
         }
      }
   }

   public DuelsStats() {
      super("Duels Stats", Category.minigames, 0);
      this.addSetting(mode = new SliderSetting("Mode", ApiUtils.duelModes, Enum::name, 0.0));
      this.addSetting(sendOnJoin = new ButtonSetting("Send on join", false));
      this.addSetting(threatLevel = new ButtonSetting("Threat level", true));
   }

   static void displayStats(String var0) {
      Object[] var1 = ApiUtils.fetchSk1erDuelsStats(var0, selectedMode);
      ClientUtils.sendRawMessage("");
      if (var1 == null) {
         ClientUtils.sendMessage("&b" + var0 + " &7is nicked!");
      } else {
         String var2 = (String)var1[0];
         int[] var3 = (int[])var1[1];
         double var4 = var3[1] != 0 ? ClientUtils.round((double)var3[0] / var3[1], 2) : var3[0];
         if (selectedMode != DuelsStatsMode.OVERALL) {
            ClientUtils.sendMessage("&7Mode: &b" + selectedMode.name());
         }

         ClientUtils.sendMessage("&r" + var2);
         ClientUtils.sendMessage("&7W/L: &b" + var4 + " &7(&b" + var3[0] + " &7W &b" + var3[1] + " &7L)");
         ClientUtils.sendMessage("&7WS: &b" + var3[2] + " &7BWS: &b" + var3[3]);
         if (threatLevel.getValue()) {
            ClientUtils.sendMessage("&7Threat: &r" + getThreatLevel(var3[0], var3[1], var4, var3[2], var3[3]));
         }
      }

      clearChatPending.set(true);
   }

   @Override
   public void onDisable() {
      teamEntryCount = 0;
      clearChatPending.set(false);
   }

   @Override
   public void onSettingsChanged() {
      selectedMode = ApiUtils.duelModes[(int)mode.getValue()];
   }

   public static String getThreatLevel(int var0, int var1, double var2, int var4, int var5) {
      int var7 = 0;
      int var8 = var0 + var1;
      if (var8 <= 13) {
         var7 += 2;
      }

      if (var4 < 30) {
         if (var4 < 15) {
            if (var4 < 8) {
               if (var4 >= 4) {
                  var7 += 2;
               }
            } else {
               var7 += 3;
            }
         } else {
            var7 += 4;
         }
      } else {
         var7 += 6;
      }

      if (var5 >= 400) {
         var7 += 5;
      }

      if (var5 < 200) {
         if (var5 < 100) {
            if (var5 >= 50) {
               var7 += 2;
            }
         } else {
            var7 += 3;
         }
      } else {
         var7 += 4;
      }

      if (!(var2 >= 20.0)) {
         if (!(var2 >= 10.0)) {
            if (!(var2 >= 5.0)) {
               if (!(var2 >= 3.0)) {
                  if (var2 >= 0.8) {
                     var7++;
                  }
               } else {
                  var7 += 2;
               }
            } else {
               var7 += 4;
            }
         } else {
            var7 += 5;
         }
      } else {
         var7 += 8;
      }

      if (var0 < 20000) {
         if (var0 < 10000) {
            if (var0 < 5000) {
               if (var0 >= 1000) {
                  var7++;
               }
            } else {
               var7 += 2;
            }
         } else {
            var7 += 3;
         }
      } else {
         var7 += 4;
      }

      if (var1 != 0) {
         if (var1 <= 10 && var2 >= 4.0) {
            var7 += 2;
         }
      } else if (var0 != 0) {
         var7 += 4;
      } else {
         var7 += 3;
      }

      String var6;
      if (var7 != 0) {
         if (var7 > 3) {
            if (var7 > 6) {
               if (var7 > 10) {
                  var6 = threatLevelStrings[0];
               } else {
                  var6 = threatLevelStrings[1];
               }
            } else {
               var6 = threatLevelStrings[2];
            }
         } else {
            var6 = threatLevelStrings[3];
         }
      } else {
         var6 = threatLevelStrings[4];
      }

      return var6;
   }

   public static void onTeamPacket(S3EPacketTeams var0) {
      if (var0.getName().equals("§7§k") && !var0.getPlayers().isEmpty()) {
         Iterator var1 = var0.getPlayers().iterator();
         if (var1.hasNext()) {
            String var2 = (String)var1.next();
            if (++teamEntryCount % 2 == 0 && !var2.equals(PlayerUtils.getPlayerName())) {
               onOpponentFound(var2);
            }
         }
      }
   }
}
