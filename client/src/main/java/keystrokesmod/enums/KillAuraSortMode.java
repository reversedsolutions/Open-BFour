package keystrokesmod.enums;

public enum KillAuraSortMode {
   Health,
   Hurttime,
   Yaw,
   Distance;

   public static KillAuraSortMode[] values = new KillAuraSortMode[]{KillAuraSortMode.Distance, Health, Hurttime, Yaw};
   public static KillAuraSortMode[] cachedValues = getValues();

   public static KillAuraSortMode fromName(String var0) {
      return Enum.valueOf(KillAuraSortMode.class, var0);
   }

   public static KillAuraSortMode[] getValues() {
      return (KillAuraSortMode[])values.clone();
   }
}
