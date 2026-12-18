import dev.jnic.adwSZn.JNICLoader;

public class ModuleArmour extends ModuleBase {
   public static BooleanSetting ignoreIfAlreadyEquipped;
   public static String[] stringPool;
   public static String[] stringPool2;
   public static String[] nativeStrings;
   public static byte[] nativeData;

   public static native void initNativeA();

   @Override
   public native void onEnable();

   public static native void $jnicClinit();

   public ModuleArmour() {
      super(stringPool2[6], ModuleCategory.hotkey);
      this.addSetting(ignoreIfAlreadyEquipped = new BooleanSetting(stringPool2[7] + stringPool2[8] + stringPool2[9] + stringPool2[10] + stringPool2[11], true));
   }

   static native String getDecryptedStringAt(int var0, int var1);

   public static native void initNativeB();

   public static native String decryptString(String var0, String var1, byte[] var2);

   public static native void $jnicLoader();

   static {
      JNICLoader.init();
      $jnicLoader();
      $jnicClinit();
   }
}
