package keystrokesmod.unnamed;

import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class ChatPingChecker {
   public static long pingStartTime = 0L;
   public static ChatPingChecker listenerInstance;
   public static boolean pingCheckActive = false;

   public static void resetPingState() {
      pingCheckActive = false;
      pingStartTime = 0L;
      listenerInstance = null;
   }

   void finishPingCheck() {
      pingCheckActive = false;
      if (listenerInstance != null) {
         MinecraftForge.EVENT_BUS.unregister(listenerInstance);
         listenerInstance = null;
      }

      int var1 = (int)(System.currentTimeMillis() - pingStartTime) - 20;
      if (var1 < 0) {
         var1 = 0;
      }

      CommandManager.addMessage("Your ping: " + var1 + "ms", 0);
      resetPingState();
   }

   @SubscribeEvent
   public void onChatReceived(ClientChatReceivedEvent var1) {
      if (pingCheckActive && var1.type != 2 && ClientUtils.isInGame()) {
         String var2 = ClientUtils.stripColorCodes(var1.message.getUnformattedText());
         if (!var2.isEmpty()) {
            if (var2.startsWith("Unknown")) {
               var1.setCanceled(true);
               this.finishPingCheck();
            }
         }
      }
   }

   public static void startPingCheck() {
      CommandManager.addMessage("&eChecking...", 1);
      if (!pingCheckActive) {
         KeystrokesMod.registerListener(listenerInstance = new ChatPingChecker());
         ClientUtils.mc.thePlayer.sendChatMessage("///");
         pingCheckActive = true;
         pingStartTime = System.currentTimeMillis();
      } else {
         CommandManager.addMessage("&cPlease wait.", 0);
      }
   }
}
