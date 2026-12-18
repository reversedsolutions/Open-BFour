package keystrokesmod.gui;

import java.io.IOException;
import keystrokesmod.module.client.Gui;
import keystrokesmod.unnamed.ModuleManager;
import keystrokesmod.unnamed.ProfileManager;
import keystrokesmod.unnamed.Render2DUtils;
import keystrokesmod.unnamed.RenderUtils;
import keystrokesmod.unnamed.ShaderProgram;
import net.minecraft.client.gui.GuiScreen;

public class PositionEditorGui extends GuiScreen {
   public int initialY;
   public int initialX;

   public void drawScreen(int var1, int var2, float var3) {
      if (Gui.darkBackground.getValue()) {
         drawRect(0, 0, this.width, this.height, -1089466352);
      }

      if (Gui.backgroundBlur.getValue() > 0.0) {
         ShaderProgram.kawaseBlur.prepareMask();
         net.minecraft.client.gui.Gui.drawRect(0, 0, RenderUtils.scaledWidth, RenderUtils.scaledHeight, -1);
         ShaderProgram.kawaseBlur.renderBloom(2, Gui.blurStrength);
      }

      try {
         this.handleInput();
      } catch (IOException var5) {
      }

      int var4 = this.height + 18 - 30;
      Render2DUtils.drawWatermark(4, var4, false);
      super.drawScreen(var1, var2, var3);
   }

   public void keyTyped(char var1, int var2) {
      if (var2 == 1 || var2 == ModuleManager.gui.getKeybind()) {
         this.mc.displayGuiScreen(null);
      }
   }

   public boolean doesGuiPauseGame() {
      return false;
   }

   public void initPos(int var1, int var2) {
      this.initialX = var1;
      this.initialY = var2;
   }

   public void updateScreen() {
   }

   public void closed(int var1, int var2) {
      if (var1 != this.initialX || var2 != this.initialY) {
         ProfileManager.markProfileDirty();
      }
   }
}
