import java.util.TimerTask;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;

public class BedAuraTask extends TimerTask {
   public ModuleBedAura bedAuraModule;

   public BedAuraTask(ModuleBedAura var1) {
      super();
      this.bedAuraModule = var1;
   }

   @Override
   public void run() {
      int var1 = (int)ModuleBedAura.range.getValue();

      for (int var2 = var1; var2 >= -var1; var2--) {
         for (int var3 = -var1; var3 <= var1; var3++) {
            for (int var4 = -var1; var4 <= var1; var4++) {
               if (NativeGameApi.isInGame()) {
                  BlockPos var5 = new BlockPos(
                     ModuleBedAura.getMinecraftForX().thePlayer.posX + var3,
                     ModuleBedAura.getMinecraftForY().thePlayer.posY + var2,
                     ModuleBedAura.getMinecraftForZ().thePlayer.posZ + var4
                  );
                  boolean var6 = ModuleBedAura.getMinecraftForBlockCheck().theWorld.getBlockState(var5).getBlock() == Blocks.bed;
                  if (ModuleBedAura.getTargetPos(this.bedAuraModule) != var5) {
                     if (var6) {
                        ModuleBedAura.startBreaking(this.bedAuraModule, var5);
                        ModuleBedAura.setTargetPos(this.bedAuraModule, var5);
                        break;
                     }
                  } else if (!var6) {
                     ModuleBedAura.setTargetPos(this.bedAuraModule, null);
                  }
               }
            }
         }
      }
   }
}
