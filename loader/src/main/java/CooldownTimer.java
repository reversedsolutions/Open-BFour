public class CooldownTimer {
   public long durationMs;
   public long startTime;

   public CooldownTimer(long var1) {
      this.durationMs = var1;
   }

   public void setDuration(long var1) {
      this.durationMs = var1;
   }

   public long getRemaining() {
      return this.durationMs - (System.currentTimeMillis() - this.startTime);
   }

   public void start() {
      this.startTime = System.currentTimeMillis();
   }

   public long getElapsed() {
      return System.currentTimeMillis() - this.startTime;
   }

   public boolean isElapsed() {
      return System.currentTimeMillis() >= this.startTime + this.durationMs;
   }
}
