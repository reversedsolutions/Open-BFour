package keystrokesmod.module.client;

import keystrokesmod.enums.GuiScale;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.unnamed.ClientContext;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.KeystrokesMod;
import keystrokesmod.unnamed.RenderColor;
import keystrokesmod.unnamed.RenderUtils;

public class Gui extends Module {
   public static RenderColor moduleDisabledGradientStart = new RenderColor(81, 99, 149, 255);
   public static RenderColor errorTextColor = new RenderColor(255, 80, 80, 255);
   public static ButtonSetting removeWatermark;
   public static ButtonSetting darkBackground;
   public static SliderSetting scrollSpeed;
   public static ButtonSetting removePlayerModel;
   public static RenderColor greenAccentColor = new RenderColor(135, 238, 144, 255);
   public static RenderColor alternateBackgroundColor = new RenderColor(0, 0, 0, 150);
   public static GuiScale guiScaleMode = GuiScale.Normal;
   public static ButtonSetting rainbowOutlines;
   public static RenderColor rainbowOffGradient = new RenderColor(255, 255, 255, 150);
   public static RenderColor labelTextColor = new RenderColor(220, 220, 220, 255);
   public static int previousGuiScale;
   public static float blurStrength = 1.7F;
   public static SliderSetting guiScale;
   public static RenderColor redAccentColor = new RenderColor(250, 95, 85, 255);
   public static RenderColor modifiedProfileColor = new RenderColor(116, 202, 255, 255);
   public static RenderColor watermarkColor = new RenderColor(57, 146, 229, 255);
   public static RenderColor moduleDisabledGradientEnd = new RenderColor(97, 67, 133, 255);
   public static RenderColor defaultBackgroundColor = new RenderColor(0, 0, 0, 110);
   public static RenderColor backgroundColor = defaultBackgroundColor;
   public static boolean skipScaleRestore;
   public static RenderColor inactiveTextColor = new RenderColor(192, 192, 192, 255);
   public static SliderSetting backgroundBlur;
   public static RenderColor enabledGradientEndColor = new RenderColor(2L, 700L, 130);
   public static RenderColor moduleEnabledGradientEnd = enabledGradientEndColor;
   public static RenderColor activeTextColor = new RenderColor(24, 154, 255, 255);
   public static RenderColor enabledGradientStartColor = new RenderColor(2L, 0L, 130);
   public static RenderColor moduleEnabledGradientStart = Gui.enabledGradientStartColor;

   @Override
   public void onSettingsChanged() {
      guiScaleMode = GuiScale.valuesCache[guiScale.getValueInt()];
      blurStrength = (float)(3.4 * (backgroundBlur.getValue() / 100.0));
   }

   public static void cancelScaleRestore() {
      skipScaleRestore = true;
   }

   public static void restoreGuiScale() {
      if (!skipScaleRestore) {
         mc.gameSettings.guiScale = previousGuiScale;
         RenderUtils.updateScaledResolution();
      } else {
         skipScaleRestore = false;
      }
   }

   @Override
   public void onSettingToggle(ButtonSetting var1) {
      if (var1 != rainbowOutlines) {
         if (var1 == darkBackground) {
            backgroundColor = !darkBackground.getValue() ? alternateBackgroundColor : defaultBackgroundColor;
         }
      } else if (!rainbowOutlines.getValue()) {
         moduleEnabledGradientStart = moduleEnabledGradientEnd = rainbowOffGradient;
      } else {
         moduleEnabledGradientStart = enabledGradientStartColor;
         moduleEnabledGradientEnd = enabledGradientEndColor;
      }
   }

   public Gui() {
      super("Gui", Category.client, 54);
      this.addSetting(guiScale = new SliderSetting("Gui scale", GuiScale.valuesCache, Enum::name, guiScaleMode.ordinal()));
      this.addSetting(backgroundBlur = new SliderSetting("Background blur", "%", 30.0, 0.0, 100.0, 5.0));
      this.addSetting(scrollSpeed = new SliderSetting("Scroll speed", 25.0, 10.0, 80.0, 1.0));
      this.addSetting(darkBackground = new ButtonSetting("Dark background", true));
      this.addSetting(rainbowOutlines = new ButtonSetting("Rainbow outlines", true));
      this.addSetting(removePlayerModel = new ButtonSetting("Remove player model", false));
      this.addSetting(removeWatermark = new ButtonSetting("Remove watermark", false));
   }

   @Override
   public void onEnable() {
      if (ClientUtils.isInGame() && mc.currentScreen != ClientContext.clickGui && KeystrokesMod.authToken.isEmpty()) {
         applyGuiScale();
         mc.displayGuiScreen(ClientContext.clickGui);
         ClientContext.clickGui.initMain();
      }

      this.disable();
   }

   public static void applyGuiScale() {
      previousGuiScale = mc.gameSettings.guiScale;
      if (previousGuiScale != guiScaleMode.scale) {
         mc.gameSettings.guiScale = guiScaleMode.scale;
      }

      RenderUtils.updateScaledResolution();
   }
}
