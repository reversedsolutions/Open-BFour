import dev.jnic.adwSZn.JNICLoader;
import java.awt.Robot;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class ModuleClickAssist extends ModuleBase {
   public Robot robot;
   public static String[] stringPool;
   public static String[] stringPool2;
   public static BooleanSetting rightClick;
   public boolean clickStateA;
   public static BooleanSetting blocksOnly;
   public static BooleanSetting leftClick;
   public static byte[] nativeData;
   public static String[] nativeStrings;
   public static BooleanSetting above5Cps;
   public static NumberSetting chance;
   public static BooleanSetting onlyWhileTargeting;
   public static BooleanSetting weaponOnly;
   public boolean clickStateB = false;
   public static StringSetting description;

   static native String getDecryptedStringAt(int var0, int var1);

   public ModuleClickAssist() {
      super(stringPool2[22] + stringPool2[23], ModuleCategory.combat);
      this.clickStateA = false;
      this.addSetting(description = new StringSetting(stringPool2[24] + stringPool2[25] + stringPool2[26]));
      this.addSetting(chance = new NumberSetting(stringPool2[27], 80.0, 0.0, 100.0, 1.0));
      this.addSetting(leftClick = new BooleanSetting(stringPool2[28] + stringPool2[29], true));
      this.addSetting(weaponOnly = new BooleanSetting(stringPool2[30] + stringPool2[31] + stringPool2[32], true));
      this.addSetting(onlyWhileTargeting = new BooleanSetting(stringPool2[33] + stringPool2[34] + stringPool2[35] + stringPool2[36], false));
      this.addSetting(rightClick = new BooleanSetting(stringPool2[37] + stringPool2[38], false));
      this.addSetting(blocksOnly = new BooleanSetting(stringPool2[39] + stringPool2[40] + stringPool2[41], true));
      this.addSetting(above5Cps = new BooleanSetting(stringPool2[42] + stringPool2[43], false));
   }

   public static native void initNativeA();

   @Override
   public native void onEnable();

   @Override
   public native void onDisable();

   public static native void $jnicClinit();

   @SubscribeEvent
   public native void onMouseClick(MouseEvent var1);

   public static native String decryptString(String var0, String var1, byte[] var2);

   native void handleClick(int var1);

   public static native void initNativeB();

   public static native void $jnicLoader();

   static {
      JNICLoader.init();
      $jnicLoader();
      $jnicClinit();
   }
}
