import dev.jnic.adwSZn.JNICLoader;
import java.util.List;

public class MouseButtonsRenderer {
   public static String[] stringTableA;
   public static boolean stateFlag;
   public static int buttonIndex;
   public static long nativeTimestamp;
   public static int offsetX;
   public static String[] stringTableB;
   public static byte[] byteData;
   public static String[] stringTableC;
   public static int offsetY;
   public static String[] stringTableD;
   public static List<Long> longList;

   static native String decodeNativeStringAt(int var0, int var1);

   public static native String decodeNativeStringA(int var0, int var1, int var2);

   public MouseButtonsRenderer(int var1, int var2, int var3) {
      buttonIndex = var1;
      offsetX = var2;
      offsetY = var3;
   }

   public static native String decodeNativeStringB(int var0, int var1, int var2);

   public static native void invokeNativeActionA();

   public static native String renderMouseButtons(int var0, int var1, int var2);

   public static native String getNativeString();

   public static native void $jnicClinit();

   public static native String decodeNativeStringWithKey(String var0, String var1, byte[] var2);

   public static native void invokeNativeActionB();

   public static native void $jnicLoader();

   static {
      JNICLoader.init();
      $jnicLoader();
      $jnicClinit();
   }
}
