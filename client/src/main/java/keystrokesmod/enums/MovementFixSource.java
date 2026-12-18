package keystrokesmod.enums;

import keystrokesmod.module.client.Settings;

public enum MovementFixSource {
   INVMANAGER(true),
   RODAIMBOT(true),
   BEDAURA(true),
   LONGJUMP(false),
   SCRIPT(false),
   FREECAM(false),
   NOSLOW(false),
   WOOLWARS(true),
   KILLAURA(true),
   SCAFFOLD(true),
   QUAKECRAFT(true),
   ANTIFIREBALL(true),
   WATERBUCKET(false);

   public boolean supportsMovementFix;
   public static MovementFixSource[] values = new MovementFixSource[]{
      MovementFixSource.SCAFFOLD,
      LONGJUMP,
      MovementFixSource.WATERBUCKET,
      MovementFixSource.NOSLOW,
      MovementFixSource.FREECAM,
      SCRIPT,
      BEDAURA,
      MovementFixSource.KILLAURA,
      MovementFixSource.ANTIFIREBALL,
      MovementFixSource.QUAKECRAFT,
      RODAIMBOT,
      MovementFixSource.WOOLWARS,
      INVMANAGER
   };

    MovementFixSource(boolean var3) {
      this.supportsMovementFix = var3;
   }

   public boolean fix() {
      return this.supportsMovementFix && Settings.movementFix.getValue();
   }

   public static MovementFixSource fromName(String var0) {
      return Enum.valueOf(MovementFixSource.class, var0);
   }

   public static MovementFixSource[] getValues() {
      return (MovementFixSource[])values.clone();
   }
}
