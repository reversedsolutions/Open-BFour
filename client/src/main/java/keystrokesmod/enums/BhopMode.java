package keystrokesmod.enums;

public enum BhopMode {
   Damage,
   Strafe,
   _8_tick,
   _9_tick,
   _9_tick_strafe,
   _11_tick_strafe,
   Ground,
   Glide;

   public static BhopMode[] valuesCache = values();
   public static BhopMode[] enumValues = new BhopMode[]{
      Strafe, BhopMode.Ground, BhopMode.Glide, _8_tick, BhopMode._9_tick, BhopMode._9_tick_strafe, BhopMode._11_tick_strafe, Damage
   };
   public int glideBlocked;
   public boolean stateFlag;

    BhopMode(boolean var3) {
      this.stateFlag = var3;
   }

   public void onDisable() {
      this.glideBlocked = 0;
   }

    BhopMode() {
   }
}
