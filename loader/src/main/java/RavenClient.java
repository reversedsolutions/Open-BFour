import dev.jnic.adwSZn.JNICLoader;
import java.util.concurrent.ScheduledExecutorService;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.ClientTickEvent;

public class RavenClient {
   public static ClickGuiScreen clickGui;
   public static String textState1;
   public static String downloadUrl;
   public static ClientConfig clientConfig;
   public static CommandManager commandManager;
   public static String textState2;
   public static boolean debugEnabled;
   public static String[] textArray1;
   public static ConfigManager configFileManager;
   public static boolean clientInitialized;
   public static String[] textArray2;
   public static ScheduledExecutorService executor;
   public static String updateUrl;
   public static String[] splashLines;
   public static String textState3;
   public static ResourceLocation resourceLocation;
   public static ModuleRegistry moduleManager;
   public static byte[] byteData;
   public static String[] textArray3;

   @SubscribeEvent
   public native void onClientChatReceived(ClientChatReceivedEvent var1);

   public static native void $jnicClinit();

   public static native void initializeClient();

   @SubscribeEvent
   public native void onClientTick(ClientTickEvent var1);

   public static native String decryptString(String var0, String var1, byte[] var2);

   static native String decodeString(int var0, int var1);

   public static native void nativeCallback1();

   public static native void nativeCallback2();

   public static native ScheduledExecutorService getExecutor();

   public static native void $jnicLoader();

   static {
      JNICLoader.init();
      $jnicLoader();
      $jnicClinit();
   }
}
