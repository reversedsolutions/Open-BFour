package keystrokesmod.module.setting;

import keystrokesmod.unnamed.ProfileManager;

public class ButtonSetting extends Setting {
   public boolean value;
   public String settingName;
   public String displayName;
   public long lastDisabledClickTime;
   public long lastEnabledTime;
   public long lastDisabledTime;
   public boolean disabled;

   public void enable() {
      this.value = true;
      this.updateDisplayName();
   }

   public void setValue(boolean var1) {
      if (!var1) {
         this.disable();
      } else {
         this.enable();
      }
   }

   public ButtonSetting(char[] var1, boolean var2) {
      super(new String(var1));
      this.settingName = new String(var1);
      this.value = var2;
      this.updateDisplayName();
   }

   public ButtonSetting(String var1, boolean var2) {
      super(var1);
      this.settingName = var1;
      this.value = var2;
      this.updateDisplayName();
   }

   public void onClick() {
      if (!this.isDisabled()) {
         if (!(this.value = !this.value)) {
            this.lastDisabledTime = System.currentTimeMillis();
         } else {
            this.lastEnabledTime = System.currentTimeMillis();
         }

         this.updateDisplayName();
         ProfileManager.markProfileDirty();
      } else {
         this.lastDisabledClickTime = System.currentTimeMillis();
      }
   }

   public String getDisplayName() {
      return this.displayName;
   }

   void updateDisplayName() {
      this.displayName = (!this.isDisabled() ? (!this.getValue() ? "[-]  " : "[+]  ") : "[=]  ") + this.getName();
   }

   public boolean isDisabled() {
      return this.disabled;
   }

   public ButtonSetting(String var1) {
      super(var1);
      this.settingName = var1;
      this.disabled = true;
      this.updateDisplayName();
   }

   public void disable() {
      this.value = false;
      this.updateDisplayName();
   }

   public boolean getValue() {
      return this.value;
   }

   @Override
   public String getName() {
      return this.settingName;
   }
}
