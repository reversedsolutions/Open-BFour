import dev.jnic.adwSZn.JNICLoader;

public class ModuleStringEncrypt extends ModuleBase {
   public static String messageTextA;
   public static NumberSetting value;
   public static String[] stringPool;
   public static String[] stringPool2;
   public static String[] nativeStrings;
   public boolean active = false;
   public static BooleanSetting ignoreDebug;
   public static byte[] nativeData;
   public static int selectedModeIndex;
   public static String modeName;
   public static StringSetting modeDescription;
   public static String messageTextB;
   public static BooleanSetting ignoreAllGui;
   public static String messageTextC;

   public ModuleStringEncrypt() {
      super(stringPool2[19] + stringPool2[20], ModuleCategory.other);
      this.addSetting(ignoreDebug = new BooleanSetting(stringPool2[21] + stringPool2[22], false));
      this.addSetting(ignoreAllGui = new BooleanSetting(stringPool2[23] + stringPool2[24] + stringPool2[25], false));
      this.addSetting(value = new NumberSetting(stringPool2[26], 1.0, 1.0, 4.0, 1.0));
      this.addSetting(modeDescription = new StringSetting("Mode: " + modeName));
   }

   public static native String decryptString(String var0, String var1, byte[] var2);

   static native String getDecryptedStringAt(int var0, int var1);

   public static native void initNativeA();

   public static native String getModeString(String var0);

   @Override
   public native void onEnable();

   public static native void $jnicClinit();

   @Override
   public native void refreshSettings();

   public static native void initNativeB();

   public static native void $jnicLoader();

   static {
      JNICLoader.init();
      $jnicLoader();
      $jnicClinit();
   }
}
