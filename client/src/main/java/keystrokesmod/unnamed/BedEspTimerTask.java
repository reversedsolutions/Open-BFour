package keystrokesmod.unnamed;

import java.util.TimerTask;
import keystrokesmod.module.render.BedESP;

public class BedEspTimerTask extends TimerTask {
   public long lastUpdateTime;
   public BedESP bedEsp;

   public BedEspTimerTask(BedESP var1) {
      super();
      this.bedEsp = var1;
      this.lastUpdateTime = 0L;
   }

   @Override
   public void run() {
      if (ClientUtils.isInGame()) {
         long var1 = System.currentTimeMillis();
         long var3 = ClientUtils.absDiff(this.lastUpdateTime, var1);
         if (var3 >= BedESP.getScanDelayMs(this.bedEsp)) {
            BedESP.runScan(this.bedEsp);
            BedESP.lastScanTimeMs = ClientUtils.absDiff(var1, System.currentTimeMillis());
            BedESP.lastScanIntervalMs = this.lastUpdateTime != 0L ? var3 : 0L;
            this.lastUpdateTime = var1;
         }
      }
   }
}
