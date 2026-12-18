import java.io.IOException;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

public class KeystrokesConfigGui extends GuiScreen {
   public int dragLastX;
   public GuiButton modToggleButton;
   public int dragLastY;
   public GuiButton mouseButtonsButton;
   public GuiButton textColorButton;
   public boolean dragging = false;
   public static String[] colorNames = new String[]{"White", "Red", "Green", "Blue", "Yellow", "Purple", "Rainbow"};
   public GuiButton outlineButton;

   public void mouseClickMove(int var1, int var2, int var3, long var4) {
      super.mouseClickMove(var1, var2, var3, var4);
      if (this.dragging) {
         KeystrokesConfig var6 = ClientBootstrap.getKeystrokesConfig();
         KeystrokesConfig.hudX = KeystrokesConfig.hudX + var1 - this.dragLastX;
         KeystrokesConfig.hudY = KeystrokesConfig.hudY + var2 - this.dragLastY;
         this.dragLastX = var1;
         this.dragLastY = var2;
      }
   }

   public void mouseReleased(int var1, int var2, int var3) {
      super.mouseReleased(var1, var2, var3);
      this.dragging = false;
   }

   public void initGui() {
      KeystrokesConfig var1 = ClientBootstrap.getKeystrokesConfig();
      this.buttonList
         .add(
            this.modToggleButton = new GuiButton(
               0, this.width / 2 - 70, this.height / 2 - 28, 140, 20, "Mod: " + (!KeystrokesConfig.enabled ? "Disabled" : "Enabled")
            )
         );
      this.buttonList
         .add(
            this.textColorButton = new GuiButton(
               1, this.width / 2 - 70, this.height / 2 - 6, 140, 20, "Text color: " + colorNames[KeystrokesConfig.textColorIndex]
            )
         );
      this.buttonList
         .add(
            this.mouseButtonsButton = new GuiButton(
               2, this.width / 2 - 70, this.height / 2 + 16, 140, 20, "Show mouse buttons: " + (!KeystrokesConfig.showMouseButtons ? "Off" : "On")
            )
         );
      this.buttonList
         .add(
            this.outlineButton = new GuiButton(3, this.width / 2 - 70, this.height / 2 + 38, 140, 20, "Outline: " + (!KeystrokesConfig.outline ? "Off" : "On"))
         );
   }

   public void drawScreen(int var1, int var2, float var3) {
      ClientBootstrap.getKeystrokesRenderer().renderKeystrokes();
      super.drawScreen(var1, var2, var3);
   }

   public void mouseClicked(int var1, int var2, int var3) {
      try {
         super.mouseClicked(var1, var2, var3);
      } catch (IOException var9) {
      }

      if (var3 != 0) {
         if (var3 == 1) {
            CpsTracker.recordRightClick();
         }
      } else {
         CpsTracker.recordLeftClick();
         KeystrokesConfig var4 = ClientBootstrap.getKeystrokesConfig();
         int var5 = KeystrokesConfig.hudX;
         int var6 = KeystrokesConfig.hudY;
         int var7 = var5 + 74;
         int var8 = var6 + (!KeystrokesConfig.showMouseButtons ? 50 : 74);
         if (var1 >= var5 && var1 <= var7 && var2 >= var6 && var2 <= var8) {
            this.dragging = true;
            this.dragLastX = var1;
            this.dragLastY = var2;
         }
      }
   }

   public void actionPerformed(GuiButton var1) {
      KeystrokesConfig var2 = ClientBootstrap.getKeystrokesConfig();
      if (var1 != this.modToggleButton) {
         if (var1 != this.textColorButton) {
            if (var1 != this.mouseButtonsButton) {
               if (var1 == this.outlineButton) {
                  KeystrokesConfig.outline = !KeystrokesConfig.outline;
                  this.outlineButton.displayString = "Outline: " + (!KeystrokesConfig.outline ? "Off" : "On");
               }
            } else {
               KeystrokesConfig.showMouseButtons = !KeystrokesConfig.showMouseButtons;
               this.mouseButtonsButton.displayString = "Show mouse buttons: " + (!KeystrokesConfig.showMouseButtons ? "Off" : "On");
            }
         } else {
            KeystrokesConfig.textColorIndex = KeystrokesConfig.textColorIndex != 6 ? KeystrokesConfig.textColorIndex + 1 : 0;
            this.textColorButton.displayString = "Text color: " + colorNames[KeystrokesConfig.textColorIndex];
         }
      } else {
         KeystrokesConfig.enabled = !KeystrokesConfig.enabled;
         this.modToggleButton.displayString = "Mod: " + (!KeystrokesConfig.enabled ? "Disabled" : "Enabled");
      }
   }

   public boolean doesGuiPauseGame() {
      return false;
   }
}
