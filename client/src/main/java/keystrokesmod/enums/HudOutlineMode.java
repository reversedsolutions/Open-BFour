package keystrokesmod.enums;

public enum HudOutlineMode {
   Full,
   Left,
   None,
   Right;

   public static HudOutlineMode[] values = new HudOutlineMode[]{HudOutlineMode.None, HudOutlineMode.Right, Left, Full};
   public static HudOutlineMode[] cachedValues = getValues();

   public static HudOutlineMode fromName(String var0) {
      return Enum.valueOf(HudOutlineMode.class, var0);
   }

   public static HudOutlineMode[] getValues() {
      return (HudOutlineMode[])values.clone();
   }
}
