import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.ClientTickEvent;

public class IntegrityTickListener {
   public void runPingCheck(String[] var1) {
      PingChecker.startPingCheck();
   }

   @SubscribeEvent
   public void onClientTick(ClientTickEvent var1) {
      DebugCommand.busyWaitTrap("awcndu1hc2u3hc1u9ch3219jc3n21u3ch1u9c312");
   }
}
