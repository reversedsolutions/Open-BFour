package keystrokesmod.module.minigames;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.player.AutoTool;
import keystrokesmod.module.player.BedAura;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.module.setting.TextSetting;
import keystrokesmod.unnamed.BlockUtils;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.HypixelUtils;
import keystrokesmod.unnamed.ItemUtils;
import keystrokesmod.unnamed.KeystrokesMod;
import keystrokesmod.unnamed.ModuleManager;
import keystrokesmod.unnamed.PlayerUtils;
import keystrokesmod.unnamed.RenderUtils;
import keystrokesmod.unnamed.RotationUtils;
import net.minecraft.block.Block;
import net.minecraft.block.BlockAir;
import net.minecraft.block.BlockStairs;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.input.Mouse;

public class WoolWars extends Module {
   public static float placeYaw;
   public static SliderSetting breakSpeed;
   public static int savedSlot = -1;
   public static int delayTicks;
   public static ButtonSetting onlyVisible;
   public int placingColor;
   public static MovingObjectPosition placeTarget;
   public static ButtonSetting onlyWhileMiddleClicking;
   public int breakingColor;
   public static SliderSetting delayAfterPlacing;
   public static float placePitch;
   public static BlockPos centerPos;
   public static double rangeValue;
   public static boolean pendingSwing;
   public static TextSetting description;
   public static double rangeSq;
   public static SliderSetting delayAfterBreaking;
   public static float breakProgress;
   public static SliderSetting range;
   public static BlockPos breakingPos;
   public int centerColor = new Color(255, 153, 204).getRGB();

   static boolean isPlaceableBlock(BlockPos var0, boolean var1) {
      Block var2 = BlockUtils.getBlock(var0);
      if (var2 != Blocks.wool) {
         return var2 == Blocks.snow || var2 == Blocks.quartz_block;
      }

      if (!var1) {
         return true;
      }

      EnumDyeColor var3 = null;

      for (int var4 = 0; var4 < InventoryPlayer.getHotbarSize(); var4++) {
         ItemStack var5 = mc.thePlayer.inventory.getStackInSlot(var4);
         if (var5 != null && var5.getItem() instanceof ItemBlock && ((ItemBlock)var5.getItem()).getBlock() == Blocks.wool) {
            var3 = EnumDyeColor.byMetadata(var5.getMetadata());
            break;
         }
      }

      return BlockUtils.getDyeColor(BlockUtils.getBlockState(var0)) != var3;
   }

   @Override
   public void onDisable() {
      restoreSavedSlot();
      reset();
   }

   static boolean isRoundActive() {
      for (String var1 : ClientUtils.getScoreboardLines()) {
         String var2 = ClientUtils.stripColorCodes(var1);
         if (var2.contains("State: Active Round")) {
            return true;
         }
      }

      return false;
   }

   @SubscribeEvent
   public void onRenderWorldLast(RenderWorldLastEvent var1) {
      if (ClientUtils.isInGame()) {
         if (centerPos != null) {
            for (BlockPos var3 : getSurroundingPositions(centerPos, false)) {
               RenderUtils.drawBlockBoxAtPos(var3, this.centerColor, true, false);
            }
         }

         if (breakingPos != null) {
            RenderUtils.drawBlockBoxAtPos(breakingPos, this.breakingColor, false, true);
         } else if (placeTarget != null) {
            RenderUtils.drawBlockBoxAtPos(BlockUtils.getPlacementPos(placeTarget), this.placingColor, false, true);
         }
      }
   }

   public static float[] getPlaceRotations(float var0, float var1) {
      if (placeTarget != null) {
         if (!(placePitch > 90.0F)) {
            placePitch += 300.0F;
         } else {
            if (mc.playerController
               .onPlayerRightClick(mc.thePlayer, mc.theWorld, mc.thePlayer.getHeldItem(), placeTarget.getBlockPos(), placeTarget.sideHit, placeTarget.hitVec)) {
               mc.thePlayer.swingItem();
               mc.getItemRenderer().resetEquippedProgress();
               BlockPos var5 = BlockUtils.getPlacementPos(placeTarget);
               if (KeystrokesMod.debugMode) {
                  ClientUtils.sendDebugMessage(ModuleManager.woolWars, "&7placed block at &d" + var5.getX() + " " + var5.getY() + " " + var5.getZ());
               }

               delayTicks = delayAfterPlacing.getValueInt();
               pendingSwing = false;
            }

            placeTarget = null;
         }

         return new float[]{placeYaw, placePitch - 300.0F};
      } else {
         if (breakingPos != null) {
            return RotationUtils.getRotationsToBlockFrom(breakingPos, EnumFacing.UP, var0, var1);
         }

         if (delayTicks > 0 && (!onlyWhileMiddleClicking.getValue() || Mouse.isButtonDown(2))) {
            List var2 = getSurroundingPositions(centerPos, true);
            BlockPos var3 = null;
            if (!var2.isEmpty()) {
               var3 = findClosestPos(var2, true);
            }

            if (var3 == null) {
               var2 = getSurroundingPositions(centerPos, false);
               var3 = findClosestPos(var2, false);
            }

            if (var3 != null) {
               return RotationUtils.getRotationsToBlockFrom(var3, EnumFacing.UP, var0, var1);
            }
         }

         return null;
      }
   }

   public WoolWars() {
      super("WoolWars", Category.minigames, 0);
      this.breakingColor = new Color(200, 100, 255).getRGB();
      this.placingColor = new Color(150, 70, 255).getRGB();
      this.addSetting(description = new TextSetting("Nukes and places at control point."));
      this.addSetting(breakSpeed = new SliderSetting("Break speed", 0.2, 0.0, 0.8, 0.05));
      this.addSetting(delayAfterBreaking = new SliderSetting("Delay after breaking", 3.0, 1.0, 10.0, 1.0));
      this.addSetting(delayAfterPlacing = new SliderSetting("Delay after placing", 1.0, 1.0, 10.0, 1.0));
      this.addSetting(range = new SliderSetting("Range", 5.0, 1.0, 8.0, 0.5));
      this.addSetting(onlyVisible = new ButtonSetting("Only visible", true));
      this.addSetting(onlyWhileMiddleClicking = new ButtonSetting("Only while middle clicking", true));
   }

   @SubscribeEvent
   public void onEntityJoinWorld(EntityJoinWorldEvent var1) {
      if (var1.entity == mc.thePlayer) {
         reset();
      }
   }

   static BlockPos findClosestPos(List<BlockPos> var0, boolean var1) {
      BlockPos var2 = null;
      double var3 = rangeSq + 1.0;

      for (BlockPos var6 : var0) {
         if (PlayerUtils.canSeeBlock(!var1 ? var6 : var6.down(), rangeValue) && (!onlyVisible.getValue() || BlockUtils.isBlockVisibleFromEye(var6))) {
            double var7 = mc.thePlayer.getDistanceSq(var6);
            if (var7 < var3) {
               var3 = var7;
               var2 = var6;
            }
         }
      }

      return var2;
   }

   public static void onTick() {
      if (!isWoolWars()) {
         reset();
      } else {
         if (centerPos == null) {
            if ((centerPos = findCenterPos()) != null && KeystrokesMod.debugMode) {
               ClientUtils.sendDebugMessage(
                  ModuleManager.woolWars, "&7found center block: &d" + centerPos.getX() + " " + centerPos.getY() + " " + centerPos.getZ()
               );
            }
         } else if (!mc.thePlayer.capabilities.allowFlying
            && mc.thePlayer.getDistanceSq(centerPos) < rangeSq
            && isRoundActive()
            && (!onlyWhileMiddleClicking.getValue() || Mouse.isButtonDown(2))) {
            if (savedSlot == -1) {
               savedSlot = mc.thePlayer.inventory.currentItem;
            }

            if (delayTicks > 0 && --delayTicks > 0) {
               if (pendingSwing) {
                  mc.thePlayer.swingItem();
               }

               return;
            }

            if (placeTarget != null) {
               return;
            }

            if (breakingPos == null) {
               List var0 = getSurroundingPositions(centerPos, true);
               if (!var0.isEmpty()) {
                  if (KeystrokesMod.debugMode) {
                     ClientUtils.sendDebugMessage(ModuleManager.woolWars, "&7blocks to place: &d" + var0.size());
                  }

                  BlockPos var1 = findClosestPos(var0, true);
                  if (var1 != null) {
                     int var2 = findWoolSlot();
                     if (var2 == -1) {
                        return;
                     }

                     PlayerUtils.setCurrentSlot(var2, true);

                     for (int var3 = 0; var3 < 360; var3 += 10) {
                        float var4 = (float)(mc.thePlayer.rotationYaw + var3 + RotationUtils.randomOffset());

                        for (int var5 = 20; var5 < 90; var5 += 5) {
                           float var6 = RotationUtils.clampPitch((float)(var5 + RotationUtils.randomOffset()));
                           MovingObjectPosition var7 = PlayerUtils.rayTraceFromPlayer(rangeValue, var4, var6);
                           if (var7 != null && var7.typeOfHit == MovingObjectType.BLOCK && BlockUtils.isSameBlockPos(BlockUtils.getPlacementPos(var7), var1)) {
                              placeTarget = var7;
                              placeYaw = var4;
                              placePitch = var6;
                              if (KeystrokesMod.debugMode) {
                                 ClientUtils.sendDebugMessage(ModuleManager.woolWars, "&7found valid mop: &b" + placeYaw + " " + placePitch);
                              }

                              return;
                           }
                        }
                     }

                     return;
                  }
               }

               var0 = getSurroundingPositions(centerPos, false);
               if (var0.isEmpty()) {
                  centerPos = null;
                  if (KeystrokesMod.debugMode) {
                     ClientUtils.sendDebugMessage(ModuleManager.woolWars, "&7all blocks filled");
                  }

                  restoreSavedSlot();
                  return;
               }

               if (KeystrokesMod.debugMode) {
                  ClientUtils.sendDebugMessage(ModuleManager.woolWars, "&7blocks to mine: &d" + var0.size());
               }

               BlockPos var9 = findClosestPos(var0, false);
               if (var9 == null) {
                  return;
               }

               breakingPos = var9;
               AutoTool.swapToSlot(ItemUtils.findBestToolSlot(BlockUtils.getBlock(var9)));
               breakingPos = var9;
               mc.thePlayer.swingItem();
               BedAura.startBreakingBlock(breakingPos);
            } else if (!PlayerUtils.canSeeBlock(breakingPos, rangeValue)) {
               BedAura.abortBreakingBlock(breakingPos);
               breakingPos = null;
               delayTicks = 0;
               breakProgress = 0;
               if (KeystrokesMod.debugMode) {
                  ClientUtils.sendDebugMessage(ModuleManager.woolWars, "&7aborted, went out of range while breaking");
               }

               return;
            }

            breakProgress = breakProgress + BlockUtils.calculateBreakSpeed(BlockUtils.getBlock(breakingPos), mc.thePlayer.getHeldItem(), false);
            if (breakProgress < breakSpeed.getValue()) {
               breakProgress = (float)breakSpeed.getValue();
            }

            if (breakProgress >= 1.0F) {
               BedAura.stopBreakingBlock(breakingPos);
               mc.playerController.onPlayerDestroyBlock(breakingPos, EnumFacing.UP);
               breakingPos = null;
               breakProgress = 0.0F;
               delayTicks = delayAfterBreaking.getValueInt();
               pendingSwing = true;
            }

            mc.theWorld.sendBlockBreakProgress(mc.thePlayer.getEntityId(), breakingPos, (int)(breakProgress * 10.0F) - 1);
            mc.thePlayer.swingItem();
         } else if (breakingPos != null) {
            BedAura.abortBreakingBlock(breakingPos);
            breakingPos = null;
            delayTicks = 0;
            breakProgress = 0;
            if (KeystrokesMod.debugMode) {
               ClientUtils.sendDebugMessage(ModuleManager.woolWars, "&7no longer breaking block");
            }

            restoreSavedSlot();
         } else if (savedSlot != -1) {
            restoreSavedSlot();
         }
      }
   }

   static void reset() {
      breakingPos = null;
      centerPos = null;
      placeTarget = null;
      delayTicks = 0;
      breakProgress = 0;
      savedSlot = -1;
   }

   static List<BlockPos> getSurroundingPositions(BlockPos var0, boolean var1) {
      ArrayList var2 = new ArrayList();

      for (int var3 = -1; var3 <= 1; var3++) {
         for (int var4 = -1; var4 <= 1; var4++) {
            BlockPos var5 = new BlockPos(var0.getX() + var4, var0.getY(), var0.getZ() + var3);
            if (!var1 ? isPlaceableBlock(var5, true) : BlockUtils.getBlock(var5) instanceof BlockAir) {
               var2.add(var5);
            }
         }
      }

      return var2;
   }

   static boolean isWoolWars() {
      if (ClientUtils.isInGame() && HypixelUtils.isHypixel()) {
         Scoreboard var0 = mc.theWorld.getScoreboard();
         if (var0 == null) {
            return false;
         }

         ScoreObjective var1 = var0.getObjectiveInDisplaySlot(1);
         return var1 != null && ClientUtils.stripColorCodes(var1.getDisplayName()).contains("WOOL WARS");
      } else {
         return false;
      }
   }

   @SubscribeEvent
   public void onMouseEvent(MouseEvent var1) {
      if (var1.button != 0) {
         if (var1.button == 1 && (breakingPos != null || placeTarget != null)) {
            var1.setCanceled(true);
         }
      } else if (var1.buttonstate && (breakingPos != null || placeTarget != null)) {
         var1.setCanceled(true);
      }
   }

   @Override
   public void onSettingsChanged() {
      if (rangeValue != range.getValue()) {
         rangeValue = range.getValue();
         rangeSq = Math.pow(rangeValue + 2.0, 2.0);
      }
   }

   static BlockPos findCenterPos() {
      BlockPos var0 = null;
      int var1 = (int)Math.floor(mc.thePlayer.posY + 20.0);

      for (int var2 = var1; var2 > -1; var2--) {
         BlockPos var3 = BlockUtils.toBlockPos(0.0, var2, 0.0);
         if (BlockUtils.getBlock(var3.add(0, 0, 2)) instanceof BlockStairs || isPlaceableBlock(var3, false)) {
            var0 = var3;
            break;
         }
      }

      if (var0 == null) {
         for (int var4 = var1; var4 > -1; var4--) {
            BlockPos var5 = BlockUtils.toBlockPos(0.0, var4, 6.0);
            if (BlockUtils.getBlock(var5.add(0, 0, 2)) instanceof BlockStairs || isPlaceableBlock(var5, false)) {
               var0 = var5;
               break;
            }
         }
      }

      return var0;
   }

   public static int findWoolSlot() {
      for (int var0 = 0; var0 < InventoryPlayer.getHotbarSize(); var0++) {
         ItemStack var1 = mc.thePlayer.inventory.getStackInSlot(var0);
         if (var1 != null && var1.getItem() instanceof ItemBlock) {
            Block var2 = ((ItemBlock)var1.getItem()).getBlock();
            if (BlockUtils.isPlaceableBlock(var2)) {
               return var0;
            }
         }
      }

      return -1;
   }

   static void restoreSavedSlot() {
      if (savedSlot != -1) {
         mc.thePlayer.inventory.currentItem = savedSlot;
         savedSlot = -1;
      }
   }
}
