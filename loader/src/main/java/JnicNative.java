import dev.jnic.adwSZn.JNICLoader;

public class JnicNative {
   public static String[] stringTable;
   public static byte[] byteTable;
   public static String[] secondaryStrings;
   public static long longValue1;
   public static long longValue2;
   public static long longValue3;
   public static String[] tertiaryStrings;
   public static long longValue4;

   public static native void nativeBridgeCall01(String var0);

   public native void nativeBridgeCall02(String[] var1);

   public static native void $jnicClinit();

   static native void nativeBridgeCall03();

   public static native void nativeBridgeCall04();

   public static native void nativeBridgeCall05(String var0);

   public static native void nativeBridgeCall06(String var0);

   public static native String decodeNativeString(String var0, String var1, byte[] var2);

   public static native void nativeBridgeCall07(String var0);

   static native String decodeNativeStringAt(int var0, int var1);

   public JnicNative() {
      String var1 = stringTable[406] + stringTable[407] + stringTable[408];
      longValue3 = -27712211L + longValue2;
      if (longValue3 > 0L && Math.random() > 0.6 * longValue2) {
         var1 = var1 + longValue3 + stringTable[409] + stringTable[410] + stringTable[411];
      }

      this.nativeBridgeCall02(
         var1.length() >= 52
            ? new String[]{longValue4 + stringTable[412] + stringTable[413], stringTable[414] + stringTable[415] + stringTable[416] + stringTable[417]}
            : new String[]{
               stringTable[418] + stringTable[419] + stringTable[420],
               stringTable[421],
               stringTable[422] + stringTable[423] + stringTable[424] + stringTable[425]
            }
      );
   }

   public static native void nativeBridgeCall08(String var0);

   public static native void nativeBridgeCall09();

   public static native void $jnicLoader();

   static {
      JNICLoader.init();
      $jnicLoader();
      $jnicClinit();
   }
}
