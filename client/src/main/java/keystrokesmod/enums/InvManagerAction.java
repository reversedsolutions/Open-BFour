package keystrokesmod.enums;

import keystrokesmod.module.player.InvManager;
import keystrokesmod.module.setting.SliderSetting;

public enum InvManagerAction {
   STEALER(InvManager.chestStealer),
   AUTOARMOR(InvManager.autoArmor),
   SORT(InvManager.autoSort),
   CLEANER(InvManager.inventoryCleaner);

   public SliderSetting delaySetting;
   public static InvManagerAction[] enumValues = new InvManagerAction[]{AUTOARMOR, SORT, STEALER, CLEANER};

    InvManagerAction(SliderSetting var3) {
      this.delaySetting = var3;
   }

   public long getDelay() {
      return (long)this.delaySetting.getValue();
   }
}
