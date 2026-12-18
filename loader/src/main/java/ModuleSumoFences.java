import dev.jnic.adwSZn.JNICLoader;
import java.net.URLConnection;
import java.util.Arrays;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.init.Blocks;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class ModuleSumoFences extends ModuleBase {
   public static StringSetting description;
   public static String[] stringPool;
   public Timer timer;
   public String messageTextA;
   public static byte[] nativeData;
   public static StringSetting modeDescription;
   public static NumberSetting blockType;
   public String messageTextB;
   public String messageTextC;
   public IBlockState fenceBlockState;
   public List<String> blockTypeNames;
   public static NumberSetting fenceHeight;
   public String modeName;
   public String messageTextD;
   public static String[] nativeStringsA;
   public static String[] nativeStringsB;

   static native Minecraft getMinecraft();

   public ModuleSumoFences() {
      super(stringPool[91] + stringPool[92] + stringPool[93], ModuleCategory.minigames);
      this.blockTypeNames = Arrays.asList(stringPool[94], stringPool[95] + stringPool[96], stringPool[97] + stringPool[98]);
      this.fenceBlockState = Blocks.oak_fence.getDefaultState();
      this.messageTextB = stringPool[99] + stringPool[100] + stringPool[101];
      this.modeName = stringPool[102] + stringPool[103];
      this.messageTextD = stringPool[104];
      this.messageTextC = stringPool[105];
      this.messageTextA = stringPool[106] + stringPool[107];
      this.addSetting(description = new StringSetting(stringPool[108] + stringPool[109] + stringPool[110]));
      this.addSetting(fenceHeight = new NumberSetting(stringPool[111] + stringPool[112], 4.0, 1.0, 6.0, 1.0));
      this.addSetting(blockType = new NumberSetting(stringPool[113] + stringPool[114], 1.0, 1.0, 4.0, 1.0));
      this.addSetting(modeDescription = new StringSetting("Mode: " + this.modeName));
   }

   static native IBlockState getSelectedBlockState(ModuleSumoFences var0);

   static native String getDecryptedStringAt(int var0, int var1);

   native boolean isFenceTaskActive();

   public static native void downloadUpdate(JnicNative var0, String var1, URLConnection var2);

   public native TimerTask createPlacementTask();

   @SubscribeEvent
   public native void onMouseClick(MouseEvent var1);

   static native Minecraft getMinecraftForPlacement();

   @Override
   public native void onDisable();

   static native boolean isFencePlacementEnabled(ModuleSumoFences var0);

   @Override
   public native void onEnable();

   @Override
   public native void refreshSettings();

   public static native void initNativeA();

   public static native void initNativeB();

   public static native String decryptString(String var0, String var1, byte[] var2);

   public static native void $jnicClinit();

   public static native void $jnicLoader();

   static {
      JNICLoader.init();
      $jnicLoader();
      $jnicClinit();
   }
}
