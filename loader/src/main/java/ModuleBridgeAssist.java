import dev.jnic.adwSZn.JNICLoader;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.RenderTickEvent;

public class ModuleBridgeAssist extends ModuleBase {
   public float[] rotationTableA;
   public BooleanSetting workOnlySneaking;
   public StringSetting description;
   public BooleanSetting workWithSafeWalk;
   public double rotationStateA;
   public static byte[] nativeData;
   public long lastActionTime;
   public BooleanSetting setLookPos;
   public float[] rotationTableB = new float[]{75.6F, -315.0F, -225.0F, -135.0F, -45.0F, 0.0F, 45.0F, 135.0F, 225.0F, 315.0F};
   public NumberSetting modeValue;
   public float rotationStateC;
   public NumberSetting glideSpeed;
   public NumberSetting assistRange;
   public static String[] stringPool;
   public float[] rotationTableD = new float[]{
      79.6F, -340.0F, -290.0F, -250.0F, -200.0F, -160.0F, -110.0F, -70.0F, -20.0F, 0.0F, 20.0F, 70.0F, 110.0F, 160.0F, 200.0F, 250.0F, 290.0F, 340.0F
   };
   public static String[] stringPool2;
   public float[] rotationTableC;
   public NumberSetting waitTimeMs;
   public float rotationStateD;
   public static String[] nativeStrings;
   public boolean stateFlagA;
   public double rotationStateB;
   public boolean stateFlagB;

   static native boolean isSupportedMode(String var0);

   public static native void initNativeA();

   @Override
   public native void onEnable();

   public static native Object nativeObjectLookup(String var0, String var1);

   public static native void processDownloadedClasses(float var0, float var1, float var2, float var3, Object var4);

   public static native String decryptString(String var0, String var1, byte[] var2);

   public static native void $jnicClinit();

   static native boolean isValidModeName(String var0);

   @SubscribeEvent
   public native void onRenderTick(RenderTickEvent var1);

   @Override
   public native void refreshSettings();

   public ModuleBridgeAssist() {
      super(nativeStrings[44] + nativeStrings[45], ModuleCategory.player);
      this.rotationTableA = new float[]{79.9F, -360.0F, -270.0F, -180.0F, -90.0F, 0.0F, 90.0F, 180.0F, 270.0F, 360.0F};
      this.rotationTableC = new float[]{78.0F, -315.0F, -225.0F, -135.0F, -45.0F, 0.0F, 45.0F, 135.0F, 225.0F, 315.0F};
      this.addSetting(new StringSetting(nativeStrings[46] + nativeStrings[47] + nativeStrings[48] + nativeStrings[49]));
      this.addSetting(this.waitTimeMs = new NumberSetting(nativeStrings[50] + nativeStrings[51] + nativeStrings[52], 500.0, 0.0, 5000.0, 25.0));
      this.addSetting(this.setLookPos = new BooleanSetting(nativeStrings[53] + nativeStrings[54] + nativeStrings[55], true));
      this.addSetting(this.workOnlySneaking = new BooleanSetting(nativeStrings[56] + nativeStrings[57] + nativeStrings[58] + nativeStrings[59], true));
      this.addSetting(this.workWithSafeWalk = new BooleanSetting(nativeStrings[60] + nativeStrings[61] + nativeStrings[62], false));
      this.addSetting(this.assistRange = new NumberSetting(nativeStrings[63] + nativeStrings[64], 10.0, 1.0, 40.0, 1.0));
      this.addSetting(this.glideSpeed = new NumberSetting(nativeStrings[65] + nativeStrings[66], 500.0, 1.0, 201.0, 5.0));
      this.addSetting(this.modeValue = new NumberSetting(nativeStrings[67], 1.0, 1.0, 4.0, 1.0));
      this.addSetting(this.description = new StringSetting(nativeStrings[68] + nativeStrings[69]));
   }

   static native String getDecryptedStringAt(int var0, int var1);

   public static native void initNativeB();

   public static native void $jnicLoader();

   static {
      JNICLoader.init();
      $jnicLoader();
      $jnicClinit();
   }
}
