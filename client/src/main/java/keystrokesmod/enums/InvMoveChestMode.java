package keystrokesmod.enums;

public enum InvMoveChestMode {
   Disabled,
   Blink,
   Vanilla;

   public static InvMoveChestMode[] values = new InvMoveChestMode[]{Disabled, InvMoveChestMode.Vanilla, InvMoveChestMode.Blink};
   public static InvMoveChestMode[] cachedValues = getValues();

   public static InvMoveChestMode[] getValues() {
      return (InvMoveChestMode[])values.clone();
   }

   public static InvMoveChestMode fromName(String var0) {
      return Enum.valueOf(InvMoveChestMode.class, var0);
   }
}
