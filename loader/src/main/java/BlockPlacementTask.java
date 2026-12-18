import java.util.Collections;
import java.util.TimerTask;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;

public class BlockPlacementTask extends TimerTask {
   public ModuleSumoFences module;

   public BlockPlacementTask(ModuleSumoFences var1) {
      super();
      this.module = var1;
   }

   @Override
   public void run() {
      if (ModuleSumoFences.isFencePlacementEnabled(this.module)) {
         for (Object var2 : Collections.emptyList()) {
            for (int var3 = 0; var3 < ModuleSumoFences.fenceHeight.getValue(); var3++) {
               BlockPos var4 = (BlockPos)var2;
               BlockPos var5 = new BlockPos(var4.getX(), var4.getY() + var3, var4.getZ());
               if (ModuleSumoFences.getMinecraft().theWorld.getBlockState(var5).getBlock() == Blocks.air) {
                  ModuleSumoFences.getMinecraftForPlacement().theWorld.setBlockState(var5, ModuleSumoFences.getSelectedBlockState(this.module));
               }
            }
         }
      }
   }
}
