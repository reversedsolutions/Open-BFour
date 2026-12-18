import java.util.TimerTask;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;

public class XraySearchTask extends TimerTask {
   public ModuleXray xrayModule;

   @Override
   public void run() {
      ModuleXray.getBlockList(this.xrayModule).clear();
      int var1 = (int)ModuleXray.range.getValue();

      for (int var2 = var1; var2 >= -var1; var2--) {
         for (int var3 = -var1; var3 <= var1; var3++) {
            for (int var4 = -var1; var4 <= var1; var4++) {
               if (NativeGameApi.isInGame()) {
                  BlockPos var5 = new BlockPos(
                     ModuleXray.getMinecraftForX().thePlayer.posX + var3,
                     ModuleXray.getMinecraftForY().thePlayer.posY + var2,
                     ModuleXray.getMinecraftForZ().thePlayer.posZ + var4
                  );
                  Block var6 = ModuleXray.getMinecraftForBlockLookup().theWorld.getBlockState(var5).getBlock();
                  if (ModuleXray.iron.isEnabled() && var6.equals(Blocks.iron_ore)
                     || ModuleXray.gold.isEnabled() && var6.equals(Blocks.gold_ore)
                     || ModuleXray.diamond.isEnabled() && var6.equals(Blocks.diamond_ore)
                     || ModuleXray.emerald.isEnabled() && var6.equals(Blocks.emerald_ore)
                     || ModuleXray.lapis.isEnabled() && var6.equals(Blocks.lapis_ore)
                     || ModuleXray.redstone.isEnabled() && var6.equals(Blocks.redstone_ore)
                     || ModuleXray.coal.isEnabled() && var6.equals(Blocks.coal_ore)
                     || ModuleXray.spawner.isEnabled() && var6.equals(Blocks.mob_spawner)) {
                     ModuleXray.getBlockList(this.xrayModule).add(var5);
                  }
               }
            }
         }
      }
   }

   public XraySearchTask(ModuleXray var1) {
      super();
      this.xrayModule = var1;
   }
}
