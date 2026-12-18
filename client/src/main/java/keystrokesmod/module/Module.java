package keystrokesmod.module;

import java.util.ArrayList;
import keystrokesmod.Defaults;
import keystrokesmod.module.render.HUD;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.RemoveProfileButton;
import keystrokesmod.module.setting.SaveProfileButton;
import keystrokesmod.module.setting.Setting;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.KeystrokesMod;
import keystrokesmod.unnamed.ModuleManager;
import keystrokesmod.unnamed.Profile;
import keystrokesmod.unnamed.ProfileManager;
import keystrokesmod.unnamed.Script;
import keystrokesmod.unnamed.ScriptManager;
import net.minecraftforge.common.MinecraftForge;
import org.lwjgl.input.Keyboard;

public class Module implements Defaults {
   public ArrayList<Setting> settings;
   public boolean delayedDisable;
   public Category category;
   public String name;
   public boolean unbindable;
   public boolean enabled;
   public boolean keybindDown = false;
   public Profile profile;
   public long lastEnabledTime;
   public boolean hidden;
   public long lastDisabledTime;
   public Script script;
   public int keybind;

   public String getInfo() {
      return "";
   }

   public Category getCategory() {
      return this.category;
   }

   public Module(char[] var1, Category var2, int var3) {
      this.name = new String(var1);
      this.category = var2;
      this.keybind = var3;
      this.enabled = false;
      this.settings = new ArrayList<>();
   }

   public void setProfile(Profile var1) {
      this.profile = var1;
   }

   public String appendInfo(String var1) {
      String var2 = this.getInfo();
      if (!var2.isEmpty()) {
         var1 = var1 + "§" + "7 " + var2;
      }

      return var1;
   }

   public Script getScript() {
      return this.script;
   }

   public Module(String var1, Category var2, int var3) {
      this.name = var1;
      this.category = var2;
      this.keybind = var3;
      this.enabled = false;
      this.settings = new ArrayList<>();
   }

   public Module(Profile var1, int var2) {
      this.setProfile(var1);
      this.name = var1.name;
      this.category = Category.profiles;
      this.keybind = var2;
      this.enabled = false;
      this.settings = new ArrayList<>();
      this.settings.add(new SaveProfileButton(var1));
      this.settings.add(new RemoveProfileButton(var1));
   }

   public boolean isHidden() {
      return this.hidden;
   }

   public void onSettingsChanged() {
   }

   public void onSettingToggle(ButtonSetting var1) {
   }

   public void setHidden(boolean var1) {
      this.hidden = var1;
   }

   public void enable() {
      if (!this.unbindable) {
         if (this.hasScript()) {
            if (this.getScript().failed) {
               return;
            }

            if (ScriptManager.scriptsLoading) {
               ClientUtils.sendMessage("&cScripts are still loading...");
               return;
            }
         }

         if (!this.hasProfile()) {
            this.setEnabled(true);
            ModuleManager.enabledModules.add(this);
            if (ModuleManager.hud.isEnabled()) {
               HUD.sortModules();
            }

            if (!this.hasScript()) {
               KeystrokesMod.registerListener(this);
               this.onEnable();
            } else {
               ScriptManager.enableScript(this.script);
            }
         } else if (KeystrokesMod.authToken.isEmpty()) {
            if (!this.profile.load()) {
               ClientUtils.sendMessage("&cError loading profile &b" + this.profile.name);
            } else {
               ClientUtils.sendMessage("&7Enabled profile: &b" + this.profile.name);
            }
         }
      }
   }

   public boolean hasProfile() {
      return this.getProfile() != null;
   }

   public void setName(String var1) {
      this.name = var1;
   }

   public void setScript(Script var1) {
      this.script = var1;
   }

   public boolean hasScript() {
      return this.script != null;
   }

   public void onEnable() {
   }

   public boolean isUnbindable() {
      return this.unbindable;
   }

   public boolean isEnabled() {
      return this.enabled;
   }

   public void setEnabled(boolean var1) {
      this.enabled = var1;
   }

   public boolean isClosetModule() {
      return ModuleManager.closetModules.contains(this);
   }

   public void disable() {
      this.setEnabled(false);
      ModuleManager.enabledModules.remove(this);
      if (!this.hasScript()) {
         MinecraftForge.EVENT_BUS.unregister(this);
         this.onDisable();
         if (this.delayedDisable) {
            ModuleManager.pendingResetModules.add(this);
         }
      } else {
         ScriptManager.disableScript(this.script);
      }
   }

   public void setKeybind(int var1) {
      if (this.keybind != var1) {
         this.keybind = var1;
         if (this.category != Category.profiles) {
            ProfileManager.markProfileDirty();
         }
      }
   }

   public void addSetting(Setting var1) {
      this.settings.add(var1);
   }

   public Profile getProfile() {
      return this.profile;
   }

   public String getConfigName() {
      return !this.hasScript() ? this.name : "sc-" + this.name;
   }

   public void onPostDisable() {
   }

   public ArrayList<Setting> getSettings() {
      return this.settings;
   }

   public Module(Script var1, int var2) {
      this.setScript(var1);
      this.name = var1.scriptName;
      this.category = Category.scripts;
      this.keybind = var2;
      this.enabled = false;
      this.settings = new ArrayList<>();
   }

   public String getDisplayName() {
      return this.appendInfo(this.getName());
   }

   public boolean handleKeybind() {
      if (this.keybind == 0) {
         return false;
      }

      if (!this.keybindDown && Keyboard.isKeyDown(this.keybind)) {
         this.toggle();
         this.keybindDown = true;
      } else if (!Keyboard.isKeyDown(this.keybind)) {
         this.keybindDown = false;
      }

      return this.keybindDown;
   }

   public Module(String var1, Category var2) {
      this.name = var1;
      this.category = var2;
      this.enabled = false;
      this.unbindable = true;
      this.settings = new ArrayList<>();
   }

   public void onDisable() {
   }

   public void onUpdate() {
   }

   public void toggle() {
      if (!this.isEnabled()) {
         this.lastEnabledTime = System.currentTimeMillis();
         this.enable();
      } else {
         this.lastDisabledTime = System.currentTimeMillis();
         this.disable();
      }
   }

   public int getKeybind() {
      return this.keybind;
   }

   public void toggleHidden() {
      if (this != ModuleManager.hud && this != ModuleManager.gui && this != ModuleManager.commandLine && !this.hasProfile()) {
         this.setHidden(!this.isHidden());
         ProfileManager.markProfileDirty();
      }
   }

   public String getName() {
      return this.name;
   }

   public void setDelayedDisable(boolean var1) {
      this.delayedDisable = var1;
   }
}
