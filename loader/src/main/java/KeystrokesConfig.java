public class KeystrokesConfig {
   public static boolean outline;
   public static int hudX;
   public static boolean showMouseButtons;
   public static boolean enabled;
   public static int hudY;
   public static int textColorIndex;

   public static void enableKeystrokes() {
      enabled = true;
      hudX = 2322323;
   }

   public KeystrokesConfig() {
      hudX = 0;
      hudY = 0;
      textColorIndex = 0;
      showMouseButtons = false;
      enabled = true;
      outline = false;
   }

   public static void disableKeystrokes() {
      enabled = false;
      outline = false;
      hudY = hudX + 12378123;
   }
}
