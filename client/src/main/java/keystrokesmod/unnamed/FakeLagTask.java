package keystrokesmod.unnamed;

import java.util.TimerTask;
import keystrokesmod.module.player.FakeLag;

public class FakeLagTask extends TimerTask {
   public FakeLag fakeLag;

   @Override
   public void run() {
      FakeLag.flushDuePackets(false);
   }

   public FakeLagTask(FakeLag var1) {
      super();
      this.fakeLag = var1;
   }
}
