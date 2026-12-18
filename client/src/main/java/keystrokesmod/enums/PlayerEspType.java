package keystrokesmod.enums;

public enum PlayerEspType {
   Box(1),
   Shaded(2),
   None(0),
   Outline(0),
   _2D(3),
   Ring(6);

   public static PlayerEspType[] values = new PlayerEspType[]{
      PlayerEspType.None, PlayerEspType.Outline, PlayerEspType.Box, PlayerEspType.Shaded, PlayerEspType._2D, PlayerEspType.Ring
   };
   public static PlayerEspType[] cachedValues = getValues();
   public int renderMode;

   public static PlayerEspType fromName(String var0) {
      return Enum.valueOf(PlayerEspType.class, var0);
   }

   public static PlayerEspType[] getValues() {
      return (PlayerEspType[])values.clone();
   }

    PlayerEspType(int var3) {
      this.renderMode = var3;
   }
}
