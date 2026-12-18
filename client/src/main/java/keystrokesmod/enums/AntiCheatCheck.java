package keystrokesmod.enums;

import keystrokesmod.module.setting.ButtonSetting;

public enum AntiCheatCheck {
   BedNuker("Bed Nuker", false),
   AutoClicker("AutoClicker", true),
   Scaffold("Scaffold", false),
   LegitScaffold("Legit Scaffold", true),
   Nuker("Nuker", false),
   AutoBlock("AutoBlock", false),
   NoSlow("NoSlow", false),
   Protocol("Protocol", true),
   AimAssist("AimAssist", true),
   NoFall("NoFall", false),
   FastMine("FastMine", true);

   public boolean experimental;
   public String displayName;
   public ButtonSetting button;
   public static AntiCheatCheck[] values = new AntiCheatCheck[]{
      AutoBlock,
      AntiCheatCheck.NoFall,
      NoSlow,
      Nuker,
      BedNuker,
      Scaffold,
      AntiCheatCheck.AimAssist,
      AutoClicker,
      AntiCheatCheck.FastMine,
      LegitScaffold,
      AntiCheatCheck.Protocol
   };

   public static AntiCheatCheck[] getValues() {
      return (AntiCheatCheck[])values.clone();
   }

   public ButtonSetting setButton(ButtonSetting var1) {
      return this.button = var1;
   }

   public boolean enabled() {
      return this.button.getValue();
   }

    AntiCheatCheck(String var3, boolean var4) {
      this.displayName = var3;
      this.experimental = var4;
   }

   public static AntiCheatCheck fromName(String var0) {
      return Enum.valueOf(AntiCheatCheck.class, var0);
   }
}
