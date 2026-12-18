package keystrokesmod.module.client;

import keystrokesmod.enums.CustomCape;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.module.setting.TextSetting;
import keystrokesmod.unnamed.ClientUtils;

public class Settings extends Module {
   public static ButtonSetting disableModulesOnLoad;
   public static TextSetting generalHeader;
   public static SliderSetting timeMultiplier;
   public static SliderSetting offset;
   public static ButtonSetting setRodAsWeapon;
   public static CustomCape customCapeType = CustomCape.cachedValues[ClientUtils.randomInt(1, 6)];
   public static TextSetting profilesHeader;
   public static ButtonSetting movementFix;
   public static TextSetting rotationsHeader;
   public static TextSetting themeColorsHeader;
   public static SliderSetting customCape;
   public static ButtonSetting middleClickFriends;
   public static SliderSetting randomYawFactor;
   public static ButtonSetting rotateBody;
   public static ButtonSetting setChatAsInventory;
   public static ButtonSetting fullBody;
   public static ButtonSetting setAxeAsWeapon;
   public static ButtonSetting sendMessageOnEnable;
   public static ButtonSetting setStickAsWeapon;

   public Settings() {
      super("Settings", Category.client);
      this.addSetting(generalHeader = new TextSetting("General"));
      this.addSetting(customCape = new SliderSetting("Custom cape", CustomCape.cachedValues, Enum::name, customCapeType.ordinal()));
      this.addSetting(setAxeAsWeapon = new ButtonSetting("Set axe as weapon", false));
      this.addSetting(setRodAsWeapon = new ButtonSetting("Set rod as weapon", false));
      this.addSetting(setStickAsWeapon = new ButtonSetting("Set stick as weapon", false));
      this.addSetting(middleClickFriends = new ButtonSetting("Middle click friends", false));
      this.addSetting(setChatAsInventory = new ButtonSetting("Set chat as inventory", false));
      this.addSetting(rotationsHeader = new TextSetting("Rotations"));
      this.addSetting(rotateBody = new ButtonSetting("Rotate body", true));
      this.addSetting(fullBody = new ButtonSetting("Full body", false));
      this.addSetting(movementFix = new ButtonSetting("Movement fix", false));
      this.addSetting(randomYawFactor = new SliderSetting("Random yaw factor", 0.0, 0.0, 10.0, 1.0));
      this.addSetting(profilesHeader = new TextSetting("Profiles"));
      this.addSetting(disableModulesOnLoad = new ButtonSetting("Disable modules on load", false));
      this.addSetting(sendMessageOnEnable = new ButtonSetting("Send message on enable", true));
      this.addSetting(themeColorsHeader = new TextSetting("Theme colors"));
      this.addSetting(offset = new SliderSetting("Offset", 0.5, -4.0, 4.0, 0.1));
      this.addSetting(timeMultiplier = new SliderSetting("Time multiplier", 0.5, 0.1, 4.0, 0.1));
   }

   @Override
   public void onSettingsChanged() {
      customCapeType = CustomCape.cachedValues[customCape.getValueInt()];
   }
}
