package keystrokesmod.gui.component;

import keystrokesmod.Defaults;

public abstract class GuiComponent implements Defaults {
   public void render(int var1, int var2) {
   }

   public void keyTyped(char var1, int var2) {
   }

   public boolean mouseClicked(int var1, int var2, int var3) {
      return false;
   }

   public abstract float getHeight();

   public void setYOffset(int var1) {
   }

   public void mouseReleased(int var1, int var2, int var3) {
   }

   public void updateBounds(int var1, int var2) {
   }

   public void setYPosition(float var1) {
   }
}
