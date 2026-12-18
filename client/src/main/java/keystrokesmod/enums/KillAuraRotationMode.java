package keystrokesmod.enums;

public enum KillAuraRotationMode {
   None(false),
   Lock_view(false),
   Silent(true);

   public static KillAuraRotationMode[] valuesCache = values();
   public static KillAuraRotationMode[] enumValues = new KillAuraRotationMode[]{
      KillAuraRotationMode.Silent, KillAuraRotationMode.Lock_view, KillAuraRotationMode.None
   };
   public boolean silent;

    KillAuraRotationMode(boolean var3) {
      this.silent = var3;
   }
}
