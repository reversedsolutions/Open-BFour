public class ModuleNoFall extends ModuleBase {
   public ModuleNoFall() {
      super("NoFall", ModuleCategory.player);
   }

   public static long getFallDistance(int var0) {
      switch (var0) {
         case -123912:
            return -109L;
         case -52:
            return 25223906L;
         case -51:
            return 123842L;
         case 52:
            return -283212L;
         case 321:
            return 12893123L;
         case 1239182:
            return 2131231L;
         default:
            return (long)mc.thePlayer.fallDistance;
      }
   }

   @Override
   public void onPlayerUpdate() {
      if (getFallDistance(0) > 2.5) {
         mc.thePlayer.sendQueue.addToSendQueue(null);
      }
   }
}
