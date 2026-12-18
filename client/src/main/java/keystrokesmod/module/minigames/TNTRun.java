package keystrokesmod.module.minigames;

import java.util.ArrayList;
import java.util.List;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.unnamed.BlockUtils;
import keystrokesmod.unnamed.ClientUtils;
import net.minecraft.block.Block;
import net.minecraft.block.BlockGravel;
import net.minecraft.block.BlockSand;
import net.minecraft.block.BlockTNT;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.util.BlockPos;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.ClientTickEvent;
import org.lwjgl.input.Mouse;

public class TNTRun extends Module {
   public List<Integer> layerYs;

   boolean isSandOrGravel(Block var1) {
      return var1 instanceof BlockSand || var1 instanceof BlockGravel;
   }

   @Override
   public void onEnable() {
      this.layerYs = new ArrayList<>();
      int var1 = 0;

      for (int var2 = 1; var2 < 50; var2++) {
         BlockPos var3 = new BlockPos(mc.thePlayer.posX, mc.thePlayer.posY - var2, mc.thePlayer.posZ);
         if (this.isSandOrGravel(BlockUtils.getBlock(var3))) {
            this.layerYs.add(var3.getY());
            var1++;
         }
      }

      if (var1 <= 0) {
         ClientUtils.sendMessage("&ccould not find layers");
         this.disable();
      } else {
         ClientUtils.sendMessage("&7found &b" + var1 + " &7layers");
      }
   }

   boolean isTnt(Block var1) {
      return var1 instanceof BlockTNT;
   }

   @Override
   public void onDisable() {
      this.layerYs.clear();
   }

   @SubscribeEvent
   public void onClientTick(ClientTickEvent var1) {
      if (ClientUtils.isInGame()) {
         int var2 = 30;

         for (int var3 = -var2; var3 <= var2; var3++) {
            for (int var4 = -var2; var4 <= var2; var4++) {
               for (int var6 : this.layerYs) {
                  if (var6 > mc.thePlayer.posY
                     || Mouse.isButtonDown(2)
                     || mc.thePlayer.inventory.getStackInSlot(0) != null && mc.thePlayer.inventory.getStackInSlot(0).getItem().equals(Items.compass)) {
                     BlockPos var8 = new BlockPos(mc.thePlayer.posX + var3, var6 - 1, mc.thePlayer.posZ + var4);
                     if (!this.isTnt(BlockUtils.getBlock(var8))) {
                        mc.theWorld.setBlockState(var8.up(), Blocks.air.getDefaultState());
                     }
                  } else {
                     BlockPos var7 = new BlockPos(mc.thePlayer.posX + var3, var6, mc.thePlayer.posZ + var4);
                     if (!this.isSandOrGravel(BlockUtils.getBlock(var7))) {
                        mc.theWorld.setBlockState(var7, Blocks.glass.getDefaultState());
                     }
                  }
               }
            }
         }
      }
   }

   public TNTRun() {
      super("TNTRun", Category.minigames, 0);
   }
}
