package keystrokesmod.gui;

import java.io.IOException;
import keystrokesmod.unnamed.ClientConfigIO;
import keystrokesmod.unnamed.KeystrokesMod;
import keystrokesmod.unnamed.KeystrokesSettings;
import keystrokesmod.unnamed.MouseClickTracker;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

public class KeystrokesSettingsGui extends GuiScreen {
   public boolean dragging = false;
   public static String[] colorNames = new String[]{"White", "Red", "Green", "Blue", "Yellow", "Purple", "Rainbow"};
   public int lastMouseY;
   public GuiButton outlineButton;
   public GuiButton textColorButton;
   public GuiButton showMouseButtonsButton;
   public GuiButton modButton;
   public int lastMouseX;

   public void mouseReleased(int var1, int var2, int var3) {
      super.mouseReleased(var1, var2, var3);
      this.dragging = false;
   }

   public boolean doesGuiPauseGame() {
      return false;
   }

   public void onGuiClosed() {
      ClientConfigIO.saveKeystrokesConfig();
   }

   public void actionPerformed(GuiButton var1) {
      KeystrokesSettings var2 = KeystrokesMod.getKeystrokesSettings();
      if (var1 != this.modButton) {
         if (var1 != this.textColorButton) {
            if (var1 != this.showMouseButtonsButton) {
               if (var1 == this.outlineButton) {
                  KeystrokesSettings.outline = !KeystrokesSettings.outline;
                  this.outlineButton.displayString = "Outline: " + (!KeystrokesSettings.outline ? "Off" : "On");
               }
            } else {
               KeystrokesSettings.showMouseButtons = !KeystrokesSettings.showMouseButtons;
               this.showMouseButtonsButton.displayString = "Show mouse buttons: " + (!KeystrokesSettings.showMouseButtons ? "Off" : "On");
            }
         } else {
            KeystrokesSettings.colorIndex = KeystrokesSettings.colorIndex != 6 ? KeystrokesSettings.colorIndex + 1 : 0;
            this.textColorButton.displayString = "Text color: " + colorNames[KeystrokesSettings.colorIndex];
         }
      } else {
         KeystrokesSettings.enabled = !KeystrokesSettings.enabled;
         this.modButton.displayString = "Mod: " + (!KeystrokesSettings.enabled ? "Disabled" : "Enabled");
      }
   }

   public void mouseClicked(int var1, int var2, int var3) throws IOException {
      super.mouseClicked(var1, var2, var3);
      if (var3 != 0) {
         if (var3 == 1) {
            MouseClickTracker.recordRightClick();
         }
      } else {
         MouseClickTracker.recordLeftClick();
         KeystrokesSettings var4 = KeystrokesMod.getKeystrokesSettings();
         int var5 = KeystrokesSettings.x;
         int var6 = KeystrokesSettings.y;
         int var7 = var5 + 74;
         int var8 = var6 + (!KeystrokesSettings.showMouseButtons ? 50 : 74);
         if (var1 >= var5 && var1 <= var7 && var2 >= var6 && var2 <= var8) {
            this.dragging = true;
            this.lastMouseX = var1;
            this.lastMouseY = var2;
         }
      }
   }

   public void initGui() {
      KeystrokesSettings var1 = KeystrokesMod.getKeystrokesSettings();
      this.buttonList
         .add(
            this.modButton = new GuiButton(
               0, this.width / 2 - 70, this.height / 2 - 28, 140, 20, "Mod: " + (!KeystrokesSettings.enabled ? "Disabled" : "Enabled")
            )
         );
      this.buttonList
         .add(
            this.textColorButton = new GuiButton(
               1, this.width / 2 - 70, this.height / 2 - 6, 140, 20, "Text color: " + colorNames[KeystrokesSettings.colorIndex]
            )
         );
      this.buttonList
         .add(
            this.showMouseButtonsButton = new GuiButton(
               2, this.width / 2 - 70, this.height / 2 + 16, 140, 20, "Show mouse buttons: " + (!KeystrokesSettings.showMouseButtons ? "Off" : "On")
            )
         );
      this.buttonList
         .add(
            this.outlineButton = new GuiButton(
               3, this.width / 2 - 70, this.height / 2 + 38, 140, 20, "Outline: " + (!KeystrokesSettings.outline ? "Off" : "On")
            )
         );
   }

   public void drawScreen(int var1, int var2, float var3) {
      KeystrokesMod.getKeystrokesRenderer().render();
      super.drawScreen(var1, var2, var3);
   }

   public void mouseClickMove(int var1, int var2, int var3, long var4) {
      super.mouseClickMove(var1, var2, var3, var4);
      if (this.dragging) {
         KeystrokesSettings var6 = KeystrokesMod.getKeystrokesSettings();
         KeystrokesSettings.x = KeystrokesSettings.x + var1 - this.lastMouseX;
         KeystrokesSettings.y = KeystrokesSettings.y + var2 - this.lastMouseY;
         this.lastMouseX = var1;
         this.lastMouseY = var2;
      }
   }
}
