package keystrokesmod.unnamed;

import keystrokesmod.enums.AntiCheatCheck;
import keystrokesmod.module.other.AntiCheat;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemBlock;
import net.minecraft.network.play.server.S25PacketBlockBreakAnim;
import net.minecraft.util.Vec3;

public class AntiCheatPlayerData {
   public double[] deltaZHistory;
   public int previousSwingProgress;
   public float[] yawHistory;
   public int airTicks;
   public int lastVerticalMoveTick;
   public int movingTicks;
   public int sprintUseItemTicks;
   public double[] deltaYHistory;
   public int lastSneakTick;
   public int legitScaffoldTicks;
   public Block blockBelow;
   public int idleTicks;
   public int lastPitchChangeTick;
   public int swingBlockTicks;
   public Vec3 fallStartPos;
   public int itemUseEndTick;
   public double[] deltaXHistory = new double[5];
   public int lastMoveTick;
   public boolean wasSneaking;
   public int sprintSneakTicks;
   public int yawChangeTicks;
   public int blockBreakProgress;
   public boolean wasUsingItem;
   public int instantSwingTicks;
   public double horizontalSpeed;
   public int previousAirTicks;

   void updateHistory(EntityPlayer var1) {
      for (int var2 = this.deltaXHistory.length - 1; var2 > 0; var2--) {
         this.deltaXHistory[var2] = this.deltaXHistory[var2 - 1];
         this.deltaYHistory[var2] = this.deltaYHistory[var2 - 1];
         this.deltaZHistory[var2] = this.deltaZHistory[var2 - 1];
      }

      this.deltaXHistory[0] = var1.posX - var1.lastTickPosX;
      this.deltaYHistory[0] = var1.posY - var1.lastTickPosY;
      this.deltaZHistory[0] = var1.posZ - var1.lastTickPosZ;

      for (int var3 = this.yawHistory.length - 1; var3 > 0; var3--) {
         this.yawHistory[var3] = this.yawHistory[var3 - 1];
      }

      this.yawHistory[0] = var1.rotationYaw;
   }

   public void updateData(EntityPlayer var1) {
      int var2 = var1.ticksExisted;
      this.updateHistory(var1);
      this.blockBelow = BlockUtils.getBlockAt(var1.posX, var1.posY - 1.0, var1.posZ);
      this.horizontalSpeed = Math.max(Math.abs(this.deltaXHistory[0]), Math.abs(this.deltaZHistory[0]));
      if (!(this.horizontalSpeed >= 0.07)) {
         this.movingTicks = 0;
      } else {
         this.movingTicks++;
         this.lastMoveTick = var2;
      }

      if (Math.abs(this.deltaYHistory[0]) >= 0.1) {
         this.lastVerticalMoveTick = var2;
      }

      if (this.deltaYHistory[0] < 0.0 && this.blockBelow == Blocks.air) {
         this.airTicks++;
      } else {
         this.airTicks = 0;
      }

      if (var1.isSneaking()) {
         this.lastSneakTick = var2;
      }

      if (var1.rotationPitch != var1.prevRotationPitch) {
         this.lastPitchChangeTick = var2;
      }

      if (!var1.isUsingItem() && this.wasUsingItem) {
         this.itemUseEndTick = var2;
      }

      if (!(Math.abs(var1.rotationYaw - var1.prevRotationYaw) >= 1.0F)) {
         this.yawChangeTicks = 0;
      } else {
         this.yawChangeTicks++;
      }

      if (var1.isSwingInProgress && var1.isBlocking()) {
         this.swingBlockTicks++;
      } else {
         this.swingBlockTicks = 0;
      }

      if (var1.isSprinting() && var1.isUsingItem() && !var1.isRiding() && !var1.isInWater()) {
         this.sprintUseItemTicks++;
      } else {
         this.sprintUseItemTicks = 0;
      }

      if (var1.isSprinting() && var1.isSneaking()) {
         this.sprintSneakTicks++;
      } else {
         this.sprintSneakTicks = 0;
      }

      if (!(var1.rotationPitch >= 70.0F) || var1.getHeldItem() == null || !(var1.getHeldItem().getItem() instanceof ItemBlock)) {
         this.legitScaffoldTicks = 0;
      } else if (var1.swingProgressInt == 1) {
         if (!this.wasSneaking && var1.isSneaking()) {
            this.legitScaffoldTicks++;
         } else {
            this.legitScaffoldTicks = 0;
         }
      }

      if (var1.isSwingInProgress && (this.blockBreakProgress == -1 || this.blockBreakProgress == 255)) {
         if (var1.swingProgressInt == 0) {
            if (this.previousSwingProgress != 3) {
               this.instantSwingTicks = 0;
            } else {
               this.instantSwingTicks++;
            }
         }
      } else {
         this.instantSwingTicks = 0;
      }

      if (!var1.isSneaking()
         && !var1.isSwingInProgress
         && this.horizontalSpeed == 0.0
         && this.deltaYHistory[0] == 0.0
         && var1.rotationYaw == var1.prevRotationYaw
         && var1.rotationPitch == var1.prevRotationPitch) {
         this.idleTicks++;
      } else {
         this.idleTicks = 0;
      }
   }

   public AntiCheatPlayerData() {
      this.deltaYHistory = new double[5];
      this.deltaZHistory = new double[5];
      this.yawHistory = new float[5];
      this.blockBreakProgress = -1;
   }

   public void updatePreviousState(EntityPlayer var1) {
      this.previousAirTicks = this.airTicks;
      this.wasSneaking = var1.isSneaking();
      this.previousSwingProgress = var1.swingProgressInt;
      this.wasUsingItem = var1.isUsingItem();
   }

   public void handleBlockBreakAnim(EntityPlayer var1, S25PacketBlockBreakAnim var2) {
      this.blockBreakProgress = var2.getProgress();
      if (AntiCheatCheck.FastMine.enabled()) {
         S25PacketBlockBreakAnim var3 = (S25PacketBlockBreakAnim)AntiCheat.getPlayerBreakAnims().get(var1.getUniqueID());
         if (var3 != null && var2.getProgress() == 255) {
            AntiCheat.getBlockBreakAnims().put(var2.getPosition(), var3);
         }

         AntiCheat.getPlayerBreakAnims().put(var1.getUniqueID(), var2);
      }
   }
}
