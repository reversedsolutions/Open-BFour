package keystrokesmod.unnamed;

import java.util.TimerTask;
import keystrokesmod.gui.ClickGui;

public class ClickGuiTimerTask extends TimerTask {
   public ClickGui clickGui;

   @Override
   public void run() {
      (this.clickGui.watermarkLineAnimation = new SmoothTimer(650.0F)).reset();
      ClickGui.getDelayedTimer(this.clickGui).cancel();
      ClickGui.getDelayedTimer(this.clickGui).purge();
      ClickGui.setDelayedTimer(this.clickGui, null);
   }

   public ClickGuiTimerTask(ClickGui var1) {
      super();
      this.clickGui = var1;
   }
}
