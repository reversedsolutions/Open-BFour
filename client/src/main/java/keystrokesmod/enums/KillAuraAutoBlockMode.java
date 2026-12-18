package keystrokesmod.enums;

public enum KillAuraAutoBlockMode {
   Damage,
   Fake,
   Interact_A(true, true, true),
   Manual,
   Swap(true, true, false),
   Partial(true, false, true),
   Vanilla,
   Interact_B(true, true, true);

   public static KillAuraAutoBlockMode[] enumValues = new KillAuraAutoBlockMode[]{
      KillAuraAutoBlockMode.Manual,
      KillAuraAutoBlockMode.Vanilla,
      Damage,
      KillAuraAutoBlockMode.Fake,
      KillAuraAutoBlockMode.Partial,
      KillAuraAutoBlockMode.Swap,
      KillAuraAutoBlockMode.Interact_A,
      KillAuraAutoBlockMode.Interact_B
   };
   public boolean usesAutoBlock;
   public boolean usesInteract;
   public boolean cancelsPackets;
   public static KillAuraAutoBlockMode[] valuesCache = values();

    KillAuraAutoBlockMode(boolean var3, boolean var4, boolean var5) {
      this.usesAutoBlock = var3;
      this.cancelsPackets = var4;
      this.usesInteract = var5;
   }

    KillAuraAutoBlockMode() {
   }
}
