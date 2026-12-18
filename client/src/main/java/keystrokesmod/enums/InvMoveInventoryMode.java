package keystrokesmod.enums;

public enum InvMoveInventoryMode {
   Disabled,
   Vanilla,
   Close,
   Blink;

   public static InvMoveInventoryMode[] valuesCache = values();
   public static InvMoveInventoryMode[] enumValues = new InvMoveInventoryMode[]{Disabled, Vanilla, Blink, Close};
}
