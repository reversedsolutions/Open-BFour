package keystrokesmod.unnamed;

import java.util.TimerTask;
import keystrokesmod.Defaults;
import keystrokesmod.module.minigames.SumoFences;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;

public class SumoFencesTask extends TimerTask {
   public SumoFences sumoFences;

   @Override
   public void run() {
      if (SumoFences.isInSumoGame(this.sumoFences)) {
         for (BlockPos var2 : SumoFences.getFencePositions()) {
            for (int var3 = 0; var3 < SumoFences.fenceHeight.getValue(); var3++) {
               BlockPos var4 = new BlockPos(var2.getX(), var2.getY() + var3, var2.getZ());
               if (Defaults.mc.theWorld.getBlockState(var4).getBlock() == Blocks.air) {
                  Defaults.mc.theWorld.setBlockState(var4, SumoFences.getFenceBlockState(this.sumoFences));
               }
            }
         }
      }
   }

   public SumoFencesTask(SumoFences var1) {
      super();
      this.sumoFences = var1;
   }
}
