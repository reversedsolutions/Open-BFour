import dev.jnic.adwSZn.JNICLoader;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.RenderTickEvent;

public class ModuleShiftTap extends ModuleBase {
   public static String[] stringPool;
   public static int hitCounter;
   public static DoubleSliderSetting postDelayMs;
   public static boolean comboActive;
   public static DoubleSliderSetting hitsPerAction;
   public static StringSetting description;
   public static CooldownTimer actionTimer;
   public static NumberSetting modeValue;
   public static boolean actionActive;
   public static boolean postDelayActive;
   public static DoubleSliderSetting actionTime;
   public static boolean pendingStart;
   public static String[] stringPool2;
   public static NumberSetting range;
   public static CooldownTimer postTimer;
   public static String[] nativeStrings;
   public static int hitsUntilAction;
   public static NumberSetting chance;
   public static byte[] nativeData;
   public static BooleanSetting onlyComboPlayers;

   public static native void $jnicClinit();

   static native String getDecryptedStringAt(int var0, int var1);

   public static native String decryptString(String var0, String var1, byte[] var2);

   public static native void initNativeA();

   @SubscribeEvent
   public native void onRenderTick(RenderTickEvent var1);

   static native void initNativeB();

   public static native void initNativeC();

   public ModuleShiftTap() {
      super(stringPool2[98] + stringPool2[99], ModuleCategory.combat);
      this.addSetting(onlyComboPlayers = new BooleanSetting(stringPool2[100] + stringPool2[101] + stringPool2[102], true));
      this.addSetting(actionTime = new DoubleSliderSetting(stringPool2[103] + stringPool2[104] + stringPool2[105], 25.0, 55.0, 1.0, 500.0, 1.0));
      this.addSetting(hitsPerAction = new DoubleSliderSetting(stringPool2[106] + stringPool2[107] + stringPool2[108], 1.0, 1.0, 1.0, 10.0, 1.0));
      this.addSetting(postDelayMs = new DoubleSliderSetting(stringPool2[109] + stringPool2[110] + stringPool2[111], 25.0, 55.0, 1.0, 500.0, 1.0));
      this.addSetting(chance = new NumberSetting(stringPool2[112] + stringPool2[113], 100.0, 0.0, 100.0, 1.0));
      this.addSetting(range = new NumberSetting(stringPool2[114], 3.0, 1.0, 6.0, 0.05));
      this.addSetting(modeValue = new NumberSetting(stringPool2[115], 2.0, 1.0, 2.0, 1.0));
      this.addSetting(description = new StringSetting(stringPool2[116] + stringPool2[117]));
   }

   static native void initNativeD();

   @Override
   public native void refreshSettings();

   public static native void nativeGuardCall(String var0, long var1, String var3);

   public static native void $jnicLoader();

   static {
      JNICLoader.init();
      $jnicLoader();
      $jnicClinit();
   }
}
