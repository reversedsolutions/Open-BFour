public enum BridgeMode {
   MOONWALK,
   BREEZILY,
   NORMAL,
   GODBRIDGE;

   public static BridgeMode[] enumValues = new BridgeMode[]{BridgeMode.GODBRIDGE, BridgeMode.MOONWALK, BridgeMode.BREEZILY, BridgeMode.NORMAL};

   public static BridgeMode[] getValues() {
      return (BridgeMode[])enumValues.clone();
   }

   public static BridgeMode valueOfName(String var0) {
      return Enum.valueOf(BridgeMode.class, var0);
   }
}
