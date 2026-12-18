import net.minecraft.client.Minecraft;
import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.ClientTickEvent;

public class ClientBootstrap {
   public static boolean openConfigGuiNextTick = false;
   public static KeystrokesConfig keystrokesConfig;
   public static KeystrokesHud keystrokesRenderer = new KeystrokesHud();

   @SubscribeEvent
   public void onClientTick(ClientTickEvent var1) {
      if (openConfigGuiNextTick) {
         openConfigGuiNextTick = false;
         Minecraft.getMinecraft().displayGuiScreen(new KeystrokesConfigGui());
      }
   }

   public static KeystrokesConfig getKeystrokesConfig() {
      return keystrokesConfig;
   }

   public static void openConfigGui() {
      openConfigGuiNextTick = true;
   }

   public static KeystrokesHud getKeystrokesRenderer() {
      return keystrokesRenderer;
   }

   public void onInit(FMLInitializationEvent var1) {
      ClientCommandHandler.instance.registerCommand(new KeystrokesModCommand());
      MinecraftForge.EVENT_BUS.register(new KeystrokesHud());
      MinecraftForge.EVENT_BUS.register(this);
      ClientConfig.loadKeystrokesConfig();
      RavenClient.initializeClient();
   }
}
