package keystrokesmod.module.minigames;

import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.TextSetting;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.ItemUtils;
import keystrokesmod.unnamed.PlayerUtils;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.init.Items;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class AutoWho extends Module {
   public static boolean pendingWhoCheck;
   public static ButtonSetting artificial;
   public static TextSetting description;
   public static ButtonSetting hideMessage;

   @SubscribeEvent
   public void onEntityJoinWorld(EntityJoinWorldEvent var1) {
      if (var1.entity == mc.thePlayer) {
         pendingWhoCheck = true;
      }
   }

   @SubscribeEvent
   public void onChatReceived(ClientChatReceivedEvent var1) {
      if (var1.type != 2 && ClientUtils.isInGame()) {
         String var2 = ClientUtils.stripColorCodes(var1.message.getUnformattedText());
         if (!var2.isEmpty()) {
            if (hideMessage.getValue() && var2.startsWith("ONLINE: ")) {
               var1.setCanceled(true);
               ClientUtils.logger.info("[CHAT] " + var2);
            }
         }
      }
   }

   public static void onTick() {
      if (pendingWhoCheck && ClientUtils.elapsedSince(PlayerUtils.worldJoinTime) > 500L) {
         pendingWhoCheck = false;
         if (ItemUtils.isItem(mc.thePlayer.inventory.getStackInSlot(8), Items.bed)) {
            sendWho();
         }
      }
   }

   static void sendWho() {
      if (!artificial.getValue()) {
         ClientUtils.sendChatMessage("/who");
      } else {
         String var0 = !hideMessage.getValue() ? "&b&lONLINE: &r" : "ONLINE: ";

         for (NetworkPlayerInfo var2 : ClientUtils.getOtherPlayers()) {
            ScorePlayerTeam var3 = var2.getPlayerTeam();
            if (var3 == null || !var3.getTeamName().isEmpty() || !var3.getColorPrefix().startsWith("§c")) {
               if (!hideMessage.getValue()) {
                  var0 = var0 + ScorePlayerTeam.formatPlayerName(var2.getPlayerTeam(), var2.getGameProfile().getName()) + "§" + "7, ";
               } else {
                  var0 = var0 + var2.getGameProfile().getName() + ", ";
               }
            }
         }

         if (hideMessage.getValue()) {
            var0 = var0 + mc.thePlayer.getName();
            ClientUtils.logger.info("[CHAT] " + var0);
            return;
         }

         var0 = var0 + mc.thePlayer.getDisplayName().getFormattedText();
         ClientUtils.sendRawMessage(var0);
      }
   }

   @Override
   public void onDisable() {
      pendingWhoCheck = false;
   }

   public AutoWho() {
      super("AutoWho", Category.minigames, 0);
      this.addSetting(description = new TextSetting("Automatically execute /who."));
      this.addSetting(artificial = new ButtonSetting("Artificial", false));
      this.addSetting(hideMessage = new ButtonSetting("Hide message", false));
   }
}
