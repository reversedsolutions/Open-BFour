import java.util.Timer;
import java.util.TimerTask;
import net.minecraft.client.Minecraft;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.network.play.client.C07PacketPlayerDigging.Action;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;

public class ModuleBedAura extends ModuleBase {
   public static NumberSetting range;
   public long taskIntervalMs;
   public BlockPos targetPos = null;
   public Timer timer;

   static void startBreaking(ModuleBedAura var0, BlockPos var1) {
      var0.breakBed(var1);
   }

   static Minecraft getMinecraftForX() {
      return mc;
   }

   static Minecraft getMinecraftForZ() {
      return mc;
   }

   @Override
   public void onDisable() {
      if (this.timer != null) {
         this.timer.cancel();
         this.timer.purge();
         this.timer = null;
      }

      this.targetPos = null;
   }

   public TimerTask createBedTask() {
      return new BedAuraTask(this);
   }

   void breakBed(BlockPos var1) {
      mc.thePlayer.sendQueue.addToSendQueue(new C07PacketPlayerDigging(Action.START_DESTROY_BLOCK, var1, EnumFacing.NORTH));
      mc.thePlayer.sendQueue.addToSendQueue(new C07PacketPlayerDigging(Action.STOP_DESTROY_BLOCK, var1, EnumFacing.NORTH));
   }

   static BlockPos setTargetPos(ModuleBedAura var0, BlockPos var1) {
      return var0.targetPos = var1;
   }

   static Minecraft getMinecraftForY() {
      return mc;
   }

   public ModuleBedAura() {
      super("BedAura", ModuleCategory.player);
      this.taskIntervalMs = 600L;
      this.addSetting(range = new NumberSetting("Range", 5.0, 2.0, 10.0, 1.0));
   }

   @Override
   public void onEnable() {
      (this.timer = new Timer()).scheduleAtFixedRate(this.createBedTask(), 0L, 600L);
   }

   static Minecraft getMinecraftForBlockCheck() {
      return mc;
   }

   static BlockPos getTargetPos(ModuleBedAura var0) {
      return var0.targetPos;
   }
}
