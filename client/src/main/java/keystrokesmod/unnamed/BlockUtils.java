package keystrokesmod.unnamed;

import keystrokesmod.Defaults;
import net.minecraft.block.Block;
import net.minecraft.block.BlockAir;
import net.minecraft.block.BlockBed;
import net.minecraft.block.BlockChest;
import net.minecraft.block.BlockColored;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockFenceGate;
import net.minecraft.block.BlockFire;
import net.minecraft.block.BlockLever;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.BlockSlab;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.BlockTrapDoor;
import net.minecraft.block.BlockWall;
import net.minecraft.block.BlockBed.EnumPartType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.init.Blocks;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;

public class BlockUtils implements Defaults {
   public static float calculateBreakSpeed(Block var0, ItemStack var1, boolean var2) {
      float var3 = var0.getBlockHardness(mc.theWorld, null);
      if (var3 < 0.0F) {
         return 0.0F;
      }

      boolean var4 = var0.getMaterial().isToolNotRequired() || var1 != null && var1.canHarvestBlock(var0);
      return !var4 ? getToolBreakSpeed(var1, var0, var2) / var3 / 100.0F : getToolBreakSpeed(var1, var0, var2) / var3 / 30.0F;
   }

   public static Block getBlock(BlockPos var0) {
      return getBlockState(var0).getBlock();
   }

   public static boolean canPlaceBlockOnSide(MovingObjectPosition var0, ItemStack var1) {
      return ((ItemBlock)var1.getItem()).canPlaceBlockOnSide(mc.theWorld, var0.getBlockPos(), var0.sideHit, mc.thePlayer, var1);
   }

   public static BlockPos getPlacementPos(MovingObjectPosition var0) {
      return var0.getBlockPos().offset(var0.sideHit);
   }

   public static boolean isEitherBlockExposed(BlockPos var0, BlockPos var1) {
      return isBlockExposed(var0) || isBlockExposed(var1);
   }

   public static boolean isInteractiveBlock(Block var0) {
      return var0 instanceof BlockContainer
         || var0 == Blocks.crafting_table
         || var0 == Blocks.anvil
         || var0 instanceof BlockDoor
         || var0 instanceof BlockTrapDoor
         || var0 instanceof BlockBed
         || var0 instanceof BlockFence
         || var0 instanceof BlockFenceGate
         || var0 instanceof BlockLever;
   }

   public static BlockPos findBestBreakableBlock(BlockPos[] var0, double var1) {
      BlockPos var3 = null;
      float var4 = -1.0F;

      for (BlockPos var8 : var0) {
         for (int var9 = 0; var9 < 6; var9++) {
            if (var9 != 1) {
               BlockPos var10 = offsetByDirection(var9, var8);
               Block var11 = getBlock(var10);
               if (var11 != Blocks.bed && PlayerUtils.canSeeBlock(var10, var1)) {
                  int var12 = ItemUtils.findBestToolSlot(var11);
                  float var13 = calculateBreakSpeed(var11, mc.thePlayer.inventory.getStackInSlot(var12 != -1 ? var12 : PlayerUtils.getCurrentSlot()), true);
                  if (!(var13 > var4)) {
                     if (var13 == var4) {
                        var3 = PlayerUtils.getCloserPos(var3, var10);
                     }
                  } else {
                     var4 = var13;
                     var3 = var10;
                  }
               }
            }
         }
      }

      return var3;
   }

   public static boolean isReplaceable(BlockPos var0) {
      Block var1 = getBlock(var0);
      return var1 == Blocks.air || var1 == Blocks.fire || var1 instanceof BlockLiquid || var1.getMaterial().isReplaceable();
   }

   public static BlockPos getPlayerBlockPosBelow(double var0) {
      return new BlockPos(mc.thePlayer.posX, mc.thePlayer.posY - var0, mc.thePlayer.posZ);
   }

   public static Block getBlockFromItem(ItemStack var0) {
      return !isBlockItem(var0) ? null : ((ItemBlock)var0.getItem()).getBlock();
   }

   public static boolean isBlockVisibleFromEye(BlockPos var0) {
      Vec3 var1 = new Vec3(mc.thePlayer.posX, mc.thePlayer.posY + mc.thePlayer.getEyeHeight(), mc.thePlayer.posZ);

      for (double var2 = 0.0; var2 <= 0.5; var2 += 0.5) {
         double var4 = var0.getY() + var2;
         Vec3 var6 = new Vec3(var0.getX() + 1, var4, var0.getZ() + 0.5);
         if (rayTraceTargetsBlock(var0, var1, var6)) {
            return true;
         }

         var6 = new Vec3(var0.getX(), var4, var0.getZ() + 0.5);
         if (rayTraceTargetsBlock(var0, var1, var6)) {
            return true;
         }

         var6 = new Vec3(var0.getX() + 0.5, var4, var0.getZ() + 1);
         if (rayTraceTargetsBlock(var0, var1, var6)) {
            return true;
         }

         var6 = new Vec3(var0.getX() + 0.5, var4, var0.getZ());
         if (rayTraceTargetsBlock(var0, var1, var6)) {
            return true;
         }
      }

      return false;
   }

   public static EnumDyeColor getDyeColor(IBlockState var0) {
      return (EnumDyeColor)var0.getProperties().get(BlockColored.COLOR);
   }

   public static boolean isAdjacentToBed(BlockPos var0) {
      for (int var1 = 0; var1 < 6; var1++) {
         BlockPos var2 = offsetByDirection(var1, var0);
         if (isBlockAt(var2, Blocks.bed)) {
            return true;
         }
      }

      return false;
   }

   public static boolean rayTraceTargetsBlock(BlockPos var0, Vec3 var1, Vec3 var2) {
      MovingObjectPosition var3 = mc.theWorld.rayTraceBlocks(var1, var2, false, false, false);
      if (var3 == null) {
         return true;
      }

      if (var3.typeOfHit == MovingObjectType.BLOCK) {
         BlockPos var4 = var3.getBlockPos();
         if (var4.getX() == var0.getX() && var4.getY() == var0.getY() && var4.getZ() == var0.getZ()) {
            return true;
         }
      }

      return false;
   }

   public static boolean isPlaceableBlock(Block var0) {
      return var0 == Blocks.glass
         || var0.isFullBlock()
            && var0 != Blocks.gravel
            && var0 != Blocks.sand
            && var0 != Blocks.soul_sand
            && var0 != Blocks.tnt
            && var0 != Blocks.crafting_table
            && var0 != Blocks.furnace
            && var0 != Blocks.dispenser
            && var0 != Blocks.dropper
            && var0 != Blocks.noteblock
            && var0 != Blocks.command_block;
   }

   public static BlockPos getOtherBedPart(BlockPos var0) {
      IBlockState var2 = getBlockState(var0);
      BlockPos var1;
      if (var2.getValue(BlockBed.PART) != EnumPartType.FOOT) {
         var1 = var0.offset(((EnumFacing)var2.getValue(BlockBed.FACING)).getOpposite());
      } else {
         var1 = var0.offset((EnumFacing)var2.getValue(BlockBed.FACING));
      }

      return var1;
   }

   public static IBlockState getStateAtPlacementPos(MovingObjectPosition var0) {
      return getBlockState(getPlacementPos(var0));
   }

   public static boolean isBlockItem(ItemStack var0) {
      return var0 != null && var0.getItem() instanceof ItemBlock;
   }

   public static BlockPos getBlockCenter(BlockPos var0) {
      return var0.add(0.5, 0.5, 0.5);
   }

   public static Block getBlockAt(double var0, double var2, double var4) {
      return getBlock(toBlockPos(var0, var2, var4));
   }

   public static boolean isBlockAt(BlockPos var0, Block var1) {
      return var0 != null && getBlock(var0) == var1;
   }

   public static boolean isSameBlockPos(BlockPos var0, BlockPos var1) {
      return var0 == var1 || var0.getX() == var1.getX() && var0.getY() == var1.getY() && var0.getZ() == var1.getZ();
   }

   public static boolean hasBlockInRadius(int var0) {
      for (int var1 = -var0; var1 <= var0; var1++) {
         for (int var2 = -var0; var2 <= var0; var2++) {
            for (int var3 = -var0; var3 <= var0; var3++) {
               BlockPos var4 = new BlockPos(mc.thePlayer.posX + var1, mc.thePlayer.posY + var2, mc.thePlayer.posZ + var3);
               if (!(getBlock(var4) instanceof BlockAir)) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   public static float getToolBreakSpeed(ItemStack var0, Block var1, boolean var2) {
      float var3 = var0 == null ? 1.0F : var0.getItem().getStrVsBlock(var0, var1);
      if (var3 > 1.0F) {
         int var4 = EnchantmentHelper.getEnchantmentLevel(Enchantment.efficiency.effectId, var0);
         if (var4 > 0 && var0 != null) {
            var3 += var4 * var4 + 1;
         }
      }

      if (mc.thePlayer.isPotionActive(Potion.digSpeed)) {
         var3 *= 1.0F + (mc.thePlayer.getActivePotionEffect(Potion.digSpeed).getAmplifier() + 1) * 0.2F;
      }

      if (!var2) {
         if (mc.thePlayer.isPotionActive(Potion.digSlowdown)) {
            float var5;
            switch (mc.thePlayer.getActivePotionEffect(Potion.digSlowdown).getAmplifier()) {
               case 0:
                  var5 = 0.3F;
                  break;
               case 1:
                  var5 = 0.09F;
                  break;
               case 2:
                  var5 = 0.0027F;
                  break;
               default:
                  var5 = 8.1E-4F;
            }

            var3 *= var5;
         }

         if (mc.thePlayer.isInsideOfMaterial(Material.water) && !EnchantmentHelper.getAquaAffinityModifier(mc.thePlayer)) {
            var3 /= 5.0F;
         }

         if (!mc.thePlayer.onGround) {
            var3 /= 5.0F;
         }
      }

      return var3;
   }

   public static boolean isBlockExposed(BlockPos var0) {
      boolean var1 = isBlockAt(var0, Blocks.bed);

      for (int var2 = 0; var2 < 6; var2++) {
         BlockPos var3 = offsetByDirection(var2, var0);
         Block var4 = getBlock(var3);
         if (var4 == Blocks.air
            || var4 instanceof BlockLiquid
            || var4 instanceof BlockFire
            || var4 == Blocks.ladder
            || var4 == Blocks.iron_bars
            || var4 == Blocks.ender_chest
            || var4 == Blocks.enchanting_table
            || var4 == Blocks.skull
            || var4 == Blocks.anvil
            || var4 == Blocks.tripwire
            || var4 == Blocks.vine
            || var4 == Blocks.flower_pot
            || var4 instanceof BlockChest
            || var4 instanceof BlockDoor
            || var4 instanceof BlockTrapDoor
            || var4 instanceof BlockFence
            || var4 instanceof BlockFenceGate
            || var4 instanceof BlockWall
            || var4 instanceof BlockStairs) {
            return true;
         }

         if (var2 != 1 && var4 instanceof BlockSlab) {
            return true;
         }

         if (var2 >= 2 && !var1 && var4 instanceof BlockBed) {
            return true;
         }
      }

      return false;
   }

   public static IBlockState getBlockState(BlockPos var0) {
      return mc.theWorld.getBlockState(var0);
   }

   static BlockPos offsetByDirection(int var0, BlockPos var1) {
      if (var0 != 0) {
         if (var0 != 1) {
            if (var0 != 2) {
               if (var0 != 3) {
                  return var0 != 4 ? var1.west() : var1.east();
               } else {
                  return var1.south();
               }
            } else {
               return var1.north();
            }
         } else {
            return var1.down();
         }
      } else {
         return var1.up();
      }
   }

   public static BlockPos toBlockPos(double var0, double var2, double var4) {
      return new BlockPos(var0, var2, var4);
   }
}
