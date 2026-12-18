package keystrokesmod.module.other;

import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.unnamed.BlockUtils;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.ModuleManager;
import keystrokesmod.unnamed.PlayerUtils;
import net.minecraft.block.BlockStone;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.Phase;
import net.minecraftforge.fml.common.gameevent.TickEvent.RenderTickEvent;

public class Testing extends Module {
   public ItemStack savedStack;
   public int stage;

   @Override
   public void onDisable() {
      ClientUtils.resetTimer();
   }

   @SubscribeEvent
   public void onRenderTick(RenderTickEvent var1) {
      if (var1.phase == Phase.END) {
         mc.thePlayer.inventory.setInventorySlotContents(1, this.savedStack);
         int var2 = 7;

         for (int var3 = -var2; var3 <= var2; var3++) {
            for (int var4 = -var2; var4 <= var2; var4++) {
               BlockPos var5 = new BlockPos(mc.thePlayer.posX + var3, mc.thePlayer.posY - 1.0, mc.thePlayer.posZ + var4);
               if (BlockUtils.getBlock(var5) instanceof BlockStone) {
                  mc.theWorld.setBlockState(var5, Blocks.barrier.getDefaultState());
               }
            }
         }
      }
   }

   @Override
   public void onEnable() {
      ItemStack var1 = mc.thePlayer.inventory.getStackInSlot(1);
      if (var1 == null || !(var1.getItem() instanceof ItemBlock)) {
         ClientUtils.sendMessage("&cbruh");
         this.disable();
      } else if (!mc.thePlayer.onGround) {
         ClientUtils.sendMessage("&cnot on ground");
         this.disable();
      } else {
         PlayerUtils.jump();
         this.stage = 0;
         this.savedStack = new ItemStack(var1.getItem(), var1.stackSize);
      }
   }

   @Override
   public void onUpdate() {
      if (this.stage <= 0) {
         if (PlayerUtils.getPosYFraction() != 2492) {
            mc.thePlayer.motionX = mc.thePlayer.motionZ = 0.0;
         } else {
            mc.thePlayer.motionY--;
            this.stage = 1;
            ModuleManager.blink.disable();
         }
      } else {
         mc.thePlayer.motionY = 0.0;
         switch (++this.stage) {
            case 2:
               ClientUtils.setTimerSpeed(0.9F);
               break;
            case 12:
               ClientUtils.setTimerSpeed(0.4F);
               break;
            case 13:
               this.stage = 1;
         }
      }
   }

   public Testing() {
      super("testing", Category.other, 0);
   }
}
