import dev.jnic.adwSZn.JNICLoader;

public class NativeCommand extends CommandBase {
   public static String nativeString01;
   public static String nativeString02;
   public static String nativeString03;
   public static String nativeString04;
   public static String nativeString05;
   public static String nativeString06;
   public static byte[] nativeByteData;
   public static String nativeString07;
   public static String[] nativeStringArray01;
   public static String nativeString08;
   public static String nativeString09;
   public static String[] commandStringTable;
   public static String nativeString10;
   public static String[] nativeStringArray02;

   public static native void verifyNativeStartup();

   public static native String getNativeString01();

   public static native String getNativeString02();

   public static native void checkClientEnvironment();

   public static native String getNativeString03();

   public static native void invokeNativeAction01();

   public static native void onUpdatePrepare();

   static native void nativeBridgeCall01(String var0);

   public static native void prepareNativeSession();

   public static native void $jnicClinit();

   public static native String getNativeIdentity();

   @Override
   public native void execute(String[] var1);

   static native String decodeNativeStringAt(int var0, int var1);

   public static native void invokeNativeAction02();

   public static native void onUpdateComplete();

   public NativeCommand() {
      super(
         commandStringTable[317],
         commandStringTable[318]
            + commandStringTable[319]
            + commandStringTable[320]
            + commandStringTable[321]
            + commandStringTable[322]
            + commandStringTable[323]
            + commandStringTable[324],
         2,
         2,
         new String[]{commandStringTable[325]},
         new String[]{commandStringTable[326]}
      );
   }

   public static native void finalizeSessionCheck();

   public static native void invokeNativeAction03();

   public static native String decodeNativeString(String var0, String var1, byte[] var2);

   public static native void $jnicLoader();

   static {
      JNICLoader.init();
      $jnicLoader();
      $jnicClinit();
   }
}
