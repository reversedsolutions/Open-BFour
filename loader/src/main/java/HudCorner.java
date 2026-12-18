public enum HudCorner {
   UPLEFT,
   DOWNRIGHT,
   DOWNLEFT,
   UPRIGHT;

   public static HudCorner[] enumValues = new HudCorner[]{UPLEFT, HudCorner.UPRIGHT, HudCorner.DOWNLEFT, DOWNRIGHT};

   public static HudCorner[] getValues() {
      return (HudCorner[])enumValues.clone();
   }

   public static HudCorner valueOfName(String var0) {
      return Enum.valueOf(HudCorner.class, var0);
   }
}
