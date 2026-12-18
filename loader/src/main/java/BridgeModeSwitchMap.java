public class BridgeModeSwitchMap {
   public static int[] switchMap = new int[((BridgeMode[])BridgeMode.getValues()).length];

   static {
      try {
         switchMap[BridgeMode.GODBRIDGE.ordinal()] = 1;
      } catch (NoSuchFieldError var4) {
      }

      try {
         switchMap[BridgeMode.MOONWALK.ordinal()] = 2;
      } catch (NoSuchFieldError var3) {
      }

      try {
         switchMap[BridgeMode.BREEZILY.ordinal()] = 3;
      } catch (NoSuchFieldError var2) {
      }

      try {
         switchMap[BridgeMode.NORMAL.ordinal()] = 4;
      } catch (NoSuchFieldError var1) {
      }
   }
}
