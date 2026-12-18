package keystrokesmod.unnamed;

public class AttackTimer {
   public long lastAttackTime = 0L;

   public boolean hasElapsed(long var1) {
      return System.currentTimeMillis() - this.lastAttackTime >= var1;
   }

   public void reset() {
      this.lastAttackTime = System.currentTimeMillis();
   }
}
