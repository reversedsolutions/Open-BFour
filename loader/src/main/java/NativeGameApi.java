import dev.jnic.adwSZn.JNICLoader;
import java.util.ArrayList;
import net.minecraft.entity.Entity;

public class NativeGameApi {
   public static String[] stringTableA;
   public static String[] stringTableB;
   public static String[] stringTableC;
   public static byte[] byteData;

   public static native void sendChatMessage(String var0);

   public static native void lookAtEntity(Entity var0, float var1, boolean var2);

   public static native double getEntityBps(Entity var0, int var1);

   public static native int getBestWeaponSlot();

   public static native void invokeNativeActionA();

   public static native boolean isBlockAbove();

   public static native void applyMoveSpeed(double var0, boolean var2);

   public static native float getEntityFloat(Entity var0);

   public static native void $jnicClinit();

   public static native void setCurrentSlot(int var0);

   public static native void applyBhopSpeed(double var0);

   public static native boolean isSneaking();

   public static native boolean isInGame();

   public static native void invokeNativeActionB();

   public static native boolean isHoldingWeapon();

   public static native float getGlobalFloat();

   static native String decodeNativeString(int var0, int var1);

   public static native float[] getEntityFloatArray(Entity var0);

   public static native ArrayList<Integer> getIntegerList();

   public static native double getBaseSpeed();

   public static native int getCurrentSlot();

   public static native double getEntityDouble(Entity var0);

   public static native int countBlocksInSlot(int var0);

   public static native void invokeNativeActionC();

   public static native String decodeNativeStringWithKey(String var0, String var1, byte[] var2);

   public static native boolean isBlocking();

   public static native boolean isMovingForward();

   public static native boolean isEntityInRange(Entity var0, float var1);

   public static native double getWeaponScore(int var0);

   public static native void $jnicLoader();

   static {
      JNICLoader.init();
      $jnicLoader();
      $jnicClinit();
   }
}
