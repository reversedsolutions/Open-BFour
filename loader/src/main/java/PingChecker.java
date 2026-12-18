import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class PingChecker {
   public static boolean awaitingPing = false;
   public static long pingStartTime = 0L;

   void finishPingCheck() {
      int var1 = (int)(System.currentTimeMillis() - pingStartTime) - 20;
      if (var1 < 0) {
         var1 = 0;
      }

      Terminal.addOutput("Your ping: " + var1 + "ms");
      resetPingCheck();
   }

   public static void resetPingCheck() {
      awaitingPing = false;
      pingStartTime = 0L;
   }

   public static void startPingCheck() {
      Terminal.addOutput("Checking...");
      if (!awaitingPing) {
         Minecraft.getMinecraft().thePlayer.sendChatMessage("/...");
         awaitingPing = true;
         pingStartTime = System.currentTimeMillis();
      } else {
         Terminal.addOutput("Please wait.");
      }
   }

   @SubscribeEvent
   public void onClientChatReceived(ClientChatReceivedEvent var1) {
      if (awaitingPing && NativeGameApi.isInGame() && MiscUtils.stripFormattingChars(var1.message.getUnformattedText()).startsWith("Unknown")) {
         var1.setCanceled(true);
         awaitingPing = false;
         this.finishPingCheck();
      }
   }
}
