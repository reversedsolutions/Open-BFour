import dev.jnic.adwSZn.JNICLoader;
import java.util.List;

public class ModuleAimAssist extends ModuleBase {
   public static String[] stringPool;
   public static NumberSetting speed1;
   public static BooleanSetting aimInvis;
   public static String[] stringPool2;
   public static BooleanSetting weaponOnly;
   public static List friendsList;
   public static BooleanSetting breakBlocks;
   public static BooleanSetting blatantMode;
   public static BooleanSetting ignoreFriends;
   public static byte[] nativeData;
   public static String[] nativeStrings;
   public static NumberSetting distance;
   public static BooleanSetting clickAim;
   public static NumberSetting speed2;
   public static NumberSetting fov;

   public native Object getFriends();

   public static native void initNativeA();

   public static native boolean removeFriend(Object var0);

   public static native void addFriendEntity(Object var0);

   public static native boolean addFriendByName(String var0);

   public static native boolean isFriend(Object var0);

   public static native String decryptString(String var0, String var1, byte[] var2);

   public ModuleAimAssist() {
      super(stringPool2[54] + stringPool2[55], ModuleCategory.combat);
      this.addSetting(speed1 = new NumberSetting(stringPool2[56], 45.0, 5.0, 100.0, 1.0));
      this.addSetting(speed2 = new NumberSetting(stringPool2[57], 15.0, 2.0, 97.0, 1.0));
      this.addSetting(fov = new NumberSetting(stringPool2[58], 90.0, 15.0, 360.0, 1.0));
      this.addSetting(distance = new NumberSetting(stringPool2[59] + stringPool2[60], 4.5, 1.0, 10.0, 0.5));
      this.addSetting(clickAim = new BooleanSetting(stringPool2[61] + stringPool2[62], true));
      this.addSetting(breakBlocks = new BooleanSetting(stringPool2[63] + stringPool2[64], true));
      this.addSetting(ignoreFriends = new BooleanSetting(stringPool2[65] + stringPool2[66] + stringPool2[67], true));
      this.addSetting(weaponOnly = new BooleanSetting(stringPool2[68] + stringPool2[69], false));
      this.addSetting(aimInvis = new BooleanSetting(stringPool2[70] + stringPool2[71], false));
      this.addSetting(blatantMode = new BooleanSetting(stringPool2[72] + stringPool2[73], false));
   }

   public static native void initNativeB();

   public static native String removeFriendByName(String var0);

   static native String getDecryptedStringAt(int var0, int var1);

   @Override
   public native void onPlayerUpdate();

   public static native void $jnicClinit();

   public static native void $jnicLoader();

   static {
      JNICLoader.init();
      $jnicLoader();
      $jnicClinit();
   }
}
