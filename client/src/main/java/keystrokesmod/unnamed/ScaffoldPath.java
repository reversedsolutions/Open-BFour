package keystrokesmod.unnamed;

import java.util.ArrayList;
import net.minecraft.block.Block;
import net.minecraft.block.BlockCactus;
import net.minecraft.block.BlockChest;
import net.minecraft.block.BlockEnderChest;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockGlass;
import net.minecraft.block.BlockPane;
import net.minecraft.block.BlockPistonBase;
import net.minecraft.block.BlockPistonExtension;
import net.minecraft.block.BlockPistonMoving;
import net.minecraft.block.BlockSkull;
import net.minecraft.block.BlockSlab;
import net.minecraft.block.BlockStainedGlass;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.BlockTrapDoor;
import net.minecraft.block.BlockWall;
import net.minecraft.util.BlockPos;
import net.minecraft.util.Vec3;

public class ScaffoldPath {
   public ArrayList path;
   public ArrayList openNodes;
   public Vec3d goal;
   public ArrayList closedNodes = new ArrayList();
   public static Vec3d[] directions = new Vec3d[]{new Vec3d(1.0, 0.0, 0.0), new Vec3d(-1.0, 0.0, 0.0), new Vec3d(0.0, 0.0, 1.0), new Vec3d(0.0, 0.0, -1.0)};
   public Vec3d start;

   public static boolean isValidPosition(Vec3d var0) {
      return isOpenPosition(var0);
   }

   public void calculatePath() {
      this.findPath(1000, 4);
   }

   public ScaffoldPath(Vec3d var1, Vec3d var2) {
      this.openNodes = new ArrayList();
      this.path = new ArrayList();
      this.start = var1.add(0.0, 0.0, 0.0).floor();
      this.goal = var2.add(0.0, 0.0, 0.0).floor();
   }

   public static boolean isSolidBlock(BlockPos var0) {
      Block var1 = ClientUtils.mc.theWorld.getBlockState(var0).getBlock();
      return var1.isFullBlock()
         || var1 instanceof BlockSlab
         || var1 instanceof BlockStairs
         || var1 instanceof BlockCactus
         || var1 instanceof BlockChest
         || var1 instanceof BlockEnderChest
         || var1 instanceof BlockSkull
         || var1 instanceof BlockPane
         || var1 instanceof BlockFence
         || var1 instanceof BlockWall
         || var1 instanceof BlockGlass
         || var1 instanceof BlockPistonBase
         || var1 instanceof BlockPistonExtension
         || var1 instanceof BlockPistonMoving
         || var1 instanceof BlockStainedGlass
         || var1 instanceof BlockTrapDoor;
   }

   public ArrayList getPath() {
      return this.path;
   }

   public static boolean isOpenPosition(Vec3d var0) {
      BlockPos var1 = new BlockPos(new Vec3(var0.getX(), var0.getY(), var0.getZ()));
      return !isSolidBlock(var1) && !isSolidBlock(var1.add(0, 1, 0)) && isNotFenceOrWall(var1.add(0, -1, 0));
   }

   public static boolean isNotFenceOrWall(BlockPos var0) {
      Block var1 = ClientUtils.mc.theWorld.getBlockState(var0).getBlock();
      return !(var1 instanceof BlockFence) && !(var1 instanceof BlockWall);
   }

   public PathNode getNode(Vec3d var1) {
      ArrayList var2 = this.closedNodes;

      for (int var3 = var2.size(); var3 < var3; var3++) {
         PathNode var4 = (PathNode)var2.get(var3);
         Vec3d var5 = var4.getPosition();
         if (var5.getX() == var1.getX() && var5.getY() == var1.getY() && var5.getZ() == var1.getZ()) {
            return var4;
         }
      }

      ArrayList var9 = this.openNodes;
      int var8 = 0;

      for (int var10 = var9.size(); var8 < var10; var8++) {
         PathNode var6 = (PathNode)var9.get(var8);
         Vec3d var7 = var6.getPosition();
         if (var7.getX() == var1.getX() && var7.getY() == var1.getY() && var7.getZ() == var1.getZ()) {
            return var6;
         }
      }

      return null;
   }

   public boolean addOrUpdateNode(PathNode var1, Vec3d var2, double var3) {
      PathNode var5 = this.getNode(var2);
      double var6 = var3;
      if (var1 != null) {
         var6 = var3 + var1.getFCost();
      }

      Vec3d var8 = this.goal;
      ArrayList var9 = var1.getPath();
      if (var5 == null) {
         if (var2.getX() == var8.getX() && var2.getY() == var8.getY() && var2.getZ() == var8.getZ()) {
            this.path.clear();
            this.path = var9;
            this.path.add(var2);
            return true;
         }

         var9.add(var2);
         this.openNodes.add(new PathNode(var2, var1, var9, var2.distanceSqTo(var8), var3, var6));
      } else if (var5.getGCost() > var3) {
         var9.add(var2);
         var5.setPosition(var2);
         var5.setParent(var1);
         var5.setPath(var9);
         var5.setHCost(var2.distanceSqTo(var8));
         var5.setGCost(var3);
         var5.setFCost(var6);
      }

      return false;
   }

   public void findPath(int var1, int var2) {
      this.path.clear();
      this.openNodes.clear();
      ArrayList var3 = new ArrayList();
      Vec3d var4 = this.start;
      var3.add(var4);
      Vec3d[] var5 = directions;
      this.openNodes.add(new PathNode(var4, null, var3, var4.distanceSqTo(this.goal), 0.0, 0.0));

      label63:
      for (int var6 = 0; var6 < var1; var6++) {
         ArrayList var7 = this.openNodes;
         int var8 = var7.size();
         var7.sort(new PathNodeComparator(null));
         int var9 = 0;
         if (var8 == 0) {
            break;
         }

         for (int var10 = 0; var10 < var8; var10++) {
            PathNode var11 = (PathNode)var7.get(var10);
            if (++var9 <= var2) {
               var7.remove(var11);
               this.closedNodes.add(var11);
               Vec3d var12 = var11.getPosition();
               int var13 = 0;

               for (int var14 = var5.length; var13 < var14; var13++) {
                  Vec3d var15 = var12.addVec(var5[var13]).floor();
                  if (isOpenPosition(var15) && this.addOrUpdateNode(var11, var15, 0.0)) {
                     break label63;
                  }
               }

               Vec3d var16 = var12.add(0.0, 1.0, 0.0).floor();
               if (isOpenPosition(var16) && this.addOrUpdateNode(var11, var16, 0.0)) {
                  break label63;
               }

               Vec3d var17 = var12.add(0.0, -1.0, 0.0).floor();
               if (isOpenPosition(var17) && this.addOrUpdateNode(var11, var17, 0.0)) {
                  break label63;
               }
               continue;
            }
         }
      }

      this.closedNodes.sort(new PathNodeComparator(null));
      this.path = ((PathNode)this.closedNodes.get(0)).getPath();
   }
}
