package keystrokesmod.module.player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map.Entry;
import keystrokesmod.enums.AutoSwapTarget;
import keystrokesmod.enums.FastScaffoldMode;
import keystrokesmod.enums.MovementDirection;
import keystrokesmod.enums.ScaffoldMultiPlace;
import keystrokesmod.enums.ScaffoldPrecision;
import keystrokesmod.enums.ScaffoldRotation;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.combat.KillAura;
import keystrokesmod.module.movement.Sprint;
import keystrokesmod.module.render.HUD;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.unnamed.BlockUtils;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.HypixelUtils;
import keystrokesmod.unnamed.KeystrokesMod;
import keystrokesmod.unnamed.MathUtils;
import keystrokesmod.unnamed.ModuleManager;
import keystrokesmod.unnamed.PacketUtils;
import keystrokesmod.unnamed.PlayerMotion;
import keystrokesmod.unnamed.PlayerUtils;
import keystrokesmod.unnamed.RenderHelper;
import keystrokesmod.unnamed.RenderUtils;
import keystrokesmod.unnamed.RotationUtils;
import keystrokesmod.unnamed.ScaffoldSwitchMaps;
import net.minecraft.block.Block;
import net.minecraft.block.BlockSlab;
import net.minecraft.block.BlockSlab.EnumBlockHalf;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.input.Mouse;

public class Scaffold extends Module {
   public static int placementMode;
   public static ButtonSetting fastOnRMB;
   public static long lastStopTime;
   public static float basePitch;
   public static SliderSetting precision;
   public static ButtonSetting tower;
   public static ScaffoldMultiPlace multiPlaceMode = ScaffoldMultiPlace.Disabled;
   public static ButtonSetting silentSwing;
   public static SliderSetting multiPlace;
   public static ButtonSetting slowOnEnable;
   public static ButtonSetting delayOnJump;
   public static String blockCountText;
   public static int jumpPlaceDelay;
   public static ButtonSetting highlightBlocks;
   public static int pauseTicks;
   public static long scaffoldStartTime;
   public static ScaffoldPrecision precisionMode = ScaffoldPrecision.Medium;
   public static int yawFlipTicks;
   public static boolean fastScaffoldEnabled;
   public static int fastMotionTicks;
   public static SliderSetting motion;
   public static float cachedPitch = 100.0F;
   public static FastScaffoldMode fastScaffoldMode = FastScaffoldMode.Disabled;
   public static ButtonSetting jumpFacingForward;
   public static int startY = -1;
   public static EnumFacing[] horizontalFacings = new EnumFacing[]{EnumFacing.EAST, EnumFacing.SOUTH, EnumFacing.NORTH, EnumFacing.WEST};
   public static long lastPlaceTime;
   public static SliderSetting fastScaffold;
   public static boolean scaffolding;
   public static int placeAttempts;
   public static float cachedYaw;
   public static ButtonSetting safewalk;
   public static ButtonSetting autoSwap;
   public static ScaffoldRotation rotationMode = ScaffoldRotation.Simple;
   public static HashMap<BlockPos, Long> placedBlocks = new HashMap<>();
   public static SliderSetting rotation;
   public static ButtonSetting showBlockCount;
   public static SliderSetting fastScaffoldMotion;
   public static BlockPos lastPlacedPos;
   public static ButtonSetting cancelKnockback;
   public static double yawJitter;

   public static EnumFacing findPlacementFacing(BlockPos var0, BlockPos var1) {
      BlockPos var2 = var0.down();
      if (!canPlaceAt(var2) || var1 != null && !var2.equals(var1)) {
         for (EnumFacing var6 : horizontalFacings) {
            BlockPos var7 = var0.offset(var6);
            if (canPlaceAt(var7) && (var1 == null || var7.equals(var1))) {
               return var6.getOpposite();
            }
         }

         return null;
      } else {
         return EnumFacing.UP;
      }
   }

   @Override
   public void onSettingsChanged() {
      rotationMode = ScaffoldRotation.valuesCache[rotation.getValueInt()];
      fastScaffoldMode = FastScaffoldMode.cachedValues[fastScaffold.getValueInt()];
      precisionMode = ScaffoldPrecision.valuesCache[precision.getValueInt()];
      multiPlaceMode = ScaffoldMultiPlace.valuesCache[multiPlace.getValueInt()];
      Tower.updateTowerSetting(tower);
   }

   static BlockPos tryPlaceBlock(BlockPos var0, ItemStack var1) {
      BlockPos var2 = findPlacementPosition(null);
      if (var2 == null) {
         return null;
      }

      EnumFacing var3 = findPlacementFacing(var2, null);
      if (var3 == null) {
         return null;
      }

      BlockPos var4 = var2.offset(var3.getOpposite());
      int var5 = 0;
      if (delayOnJump.getValue()
         && !Tower.towering
         && !mc.thePlayer.onGround
         && var3 == EnumFacing.UP
         && (
            fastScaffoldMode != FastScaffoldMode.Jump_B && fastScaffoldMode != FastScaffoldMode.Jump_C && fastScaffoldMode != FastScaffoldMode.Jump_D
               || !fastScaffoldMode.canFastScaffold()
         )) {
         var5 = 1;
      }

      PlayerUtils.syncCurrentPlayItem();
      if (placeAttempts <= var5) {
         if (PlayerUtils.isMoving() && Math.random() > 0.8) {
            PacketUtils.sendPacket(new C08PacketPlayerBlockPlacement(var1));
         }
      } else {
         float var6 = cachedYaw;
         float var7 = cachedPitch;
         MovingObjectPosition var8 = rayTracePlacement(var4, var3, -170.0F);
         if (var8 == null) {
            return null;
         }

         switch (ScaffoldSwitchMaps.swingModeSwitch[rotationMode.ordinal()]) {
            case 1:
               float var9 = PlayerUtils.getMoveYaw();
               if (PlayerUtils.rayTraceSpecificBlock(var4, null, mc.playerController.getBlockReachDistance(), var9, cachedPitch) != null) {
                  cachedYaw = var9;
               }
               break;
            case 2:
               if (var7 != 100.0F && PlayerUtils.rayTraceSpecificBlock(var4, null, mc.playerController.getBlockReachDistance(), var6, var7) != null) {
                  cachedYaw = var6;
                  cachedPitch = var7;
               }
         }

         Vec3 var10 = var8.hitVec;
         if (mc.playerController.onPlayerRightClick(mc.thePlayer, mc.theWorld, var1, var4, var3, var10)) {
            PlayerUtils.swingItem(silentSwing.getValue(), true);
            if (placementMode == 1) {
               fastScaffoldMode.modeState = mc.thePlayer.ticksExisted;
            }

            lastPlacedPos = var2;
            placedBlocks.put(var2, lastPlaceTime = System.currentTimeMillis());
            placeAttempts = 0;
            if (KeystrokesMod.debugMode) {
               ClientUtils.sendDebugMessage(
                  ModuleManager.scaffold, "&7placed block at &d" + var2.getX() + " " + var2.getY() + " " + var2.getZ() + " &7on &b" + var3.name()
               );
            }

            return var2;
         }
      }

      return null;
   }

   @Override
   public void onEnable() {
      if (autoSwap.getValue()) {
         AutoSwap.saveCurrentSlot(AutoSwapTarget.Scaffold);
      }

      basePitch = MathUtils.randomRangeFloat(84.5F, 87.5F);
      yawJitter = RotationUtils.randomOffset();
   }

   static void performExtraPlacements(BlockPos var0, ItemStack var1) {
      if (fastScaffoldMode == FastScaffoldMode.Side
         && fastScaffoldMode.canFastScaffold()
         && (fastScaffoldMode.modeState == -1 || ++fastScaffoldMode.modeState == 2 || fastScaffoldMode.modeState >= 5)) {
         if (fastScaffoldMode.modeState >= 5) {
            fastScaffoldMode.modeState = 0;
         }

         double var2 = var0.getX() + 0.5;
         double var4 = var0.getZ() + 0.5;
         EnumFacing var6 = null;
         switch (ScaffoldSwitchMaps.facingSwitch[PlayerUtils.getHorizontalFacing().ordinal()]) {
            case 1:
            case 2:
               var6 = !(mc.thePlayer.posX > var2) ? EnumFacing.WEST : EnumFacing.EAST;
               break;
            case 3:
            case 4:
               var6 = !(mc.thePlayer.posZ > var4) ? EnumFacing.NORTH : EnumFacing.SOUTH;
         }

         Vec3 var7 = getPlacementHitVec(var0, var6);
         MovingObjectPosition var8 = new MovingObjectPosition(MovingObjectType.BLOCK, var7, var6, var0);
         if (BlockUtils.isReplaceable(BlockUtils.getPlacementPos(var8))) {
            PlayerUtils.placeBlock(var8, var1);
            PlayerUtils.swingItem(silentSwing.getValue(), true);
            placedBlocks.put(var0, lastPlaceTime = System.currentTimeMillis());
            if (fastScaffoldMode.modeState == -1) {
               fastScaffoldMode.modeState = 0;
            }

            return;
         }

         fastScaffoldMode.modeState = -1;
      }

      if (multiPlaceMode != ScaffoldMultiPlace.Disabled
         && var1.stackSize > 0
         && (Tower.towering || fastScaffoldMode.canFastScaffold())
         && tryMultiPlace(var1)
         && multiPlaceMode == ScaffoldMultiPlace._2_extra
         && var1.stackSize > 0) {
         tryMultiPlace(var1);
      }
   }

   public static boolean shouldStopOnEdge() {
      if (scaffolding) {
         if (safewalk.getValue()) {
            if (!fastScaffoldMode.isJumpMode) {
               return true;
            }

            return !fastScaffoldMode.canFastScaffold();
         }

         if (fastScaffoldMode == FastScaffoldMode.Float && fastScaffoldMode.canFastScaffold()) {
            return true;
         }
      }

      return false;
   }

   @SubscribeEvent
   public void onMouseEvent(MouseEvent var1) {
      if (var1.buttonstate && scaffolding) {
         var1.setCanceled(true);
      }
   }

   public static void renderPlacedBlocks() {
      if (!placedBlocks.isEmpty()) {
         long var0 = System.currentTimeMillis();
         Iterator var2 = placedBlocks.entrySet().iterator();

         while (var2.hasNext()) {
            Entry var3 = (Entry)var2.next();
            long var4 = var0 - Math.abs((Long)var3.getValue());
            float var6 = (float)var4 / 500.0F;
            if (!(var6 >= 1.0F)) {
               if (highlightBlocks.getValue()) {
                  float var7 = 255.0F - Math.min(var6 * 255.0F, 255.0F);
                  RenderUtils.drawBlockBoxAtPos((BlockPos)var3.getKey(), RenderUtils.withAlpha(HUD.themeColor.getRGB(0.0), (int)var7), true, false);
               }
            } else {
               var2.remove();
            }
         }
      }
   }

   static long getTimeSincePlace() {
      return ClientUtils.elapsedSince(lastPlaceTime);
   }

   static void stopScaffolding() {
      if (scaffolding) {
         lastStopTime = System.currentTimeMillis();
         if (!PlayerUtils.isInventoryOpen()) {
            AutoSwap.restorePreviousSlot(AutoSwapTarget.Scaffold, autoSwap.getValue());
         }

         if (fastScaffoldEnabled) {
            fastScaffoldMode.onDisable(true);
            fastScaffoldEnabled = false;
         }

         Tower.stopTower();
         if (!fastOnRMB.getValue() && Mouse.isButtonDown(1)) {
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindUseItem.getKeyCode(), true);
         }

         scaffolding = false;
      }

      startY = -1;
      lastPlacedPos = null;
      cachedPitch = 100.0F;
   }

   public Scaffold() {
      super("Scaffold", Category.player, 0);
      this.addSetting(motion = new SliderSetting("Motion", "x", 1.0, 0.5, 1.2, 0.01));
      this.addSetting(rotation = new SliderSetting("Rotation", ScaffoldRotation.valuesCache, Enum::name, rotationMode.ordinal()));
      this.addSetting(fastScaffold = new SliderSetting("Fast scaffold", FastScaffoldMode.cachedValues, Enum::name, fastScaffoldMode.ordinal()));
      this.addSetting(fastScaffoldMotion = new SliderSetting("Fast scaffold motion", "x", 1.0, 0.5, 1.2, 0.01));
      this.addSetting(precision = new SliderSetting("Precision", ScaffoldPrecision.valuesCache, Enum::name, precisionMode.ordinal()));
      this.addSetting(multiPlace = new SliderSetting("Multi-place", ScaffoldMultiPlace.valuesCache, Enum::name, multiPlaceMode.ordinal()));
      this.addSetting(autoSwap = new ButtonSetting("Auto swap", false));
      this.addSetting(cancelKnockback = new ButtonSetting("Cancel knockback", false));
      this.addSetting(delayOnJump = new ButtonSetting("Delay on jump", true));
      this.addSetting(fastOnRMB = new ButtonSetting("Fast on RMB", false));
      this.addSetting(highlightBlocks = new ButtonSetting("Highlight blocks", true));
      this.addSetting(jumpFacingForward = new ButtonSetting("Jump facing forward", false));
      this.addSetting(safewalk = new ButtonSetting("Safewalk", true));
      this.addSetting(showBlockCount = new ButtonSetting("Show block count", true));
      this.addSetting(silentSwing = new ButtonSetting("Silent swing", false));
      this.addSetting(slowOnEnable = new ButtonSetting("Slow on enable", false));
      this.addSetting(tower = new ButtonSetting("Tower", false));
   }

   public static void updateScaffold() {
      if (showBlockCount.getValue()) {
         updateBlockCountText();
      }

      if (pauseTicks > 0 && --pauseTicks != 0) {
         stopScaffolding();
      } else if (!PacketUtils.closeWindowSent && !PlayerUtils.isInventoryOpen() && KeystrokesMod.integrityToken.length() == 19) {
         if (autoSwap.getValue()) {
            AutoSwap.swapToBestBlockSlot(AutoSwapTarget.Scaffold);
         }

         ItemStack var0 = mc.thePlayer.getHeldItem();
         if (AutoSwap.isPlaceableBlockStack(var0)) {
            if (!scaffolding) {
               scaffoldStartTime = System.currentTimeMillis();
               if (slowOnEnable.getValue()) {
                  PlayerUtils.scaleHorizontalMotion(0.2);
               }
            }

            scaffolding = true;
            updateFastScaffold();
            if (PacketUtils.canUseItem()) {
               if (jumpPlaceDelay <= 0 || --jumpPlaceDelay == 0) {
                  BlockPos var1 = BlockUtils.getPlayerBlockPosBelow(1.0);
                  if (!BlockUtils.isReplaceable(var1)) {
                     placeAttempts = 0;
                  } else {
                     placeAttempts++;
                  }

                  BlockPos var2 = tryPlaceBlock(var1, var0);
                  if (var2 != null && var0.stackSize > 0) {
                     performExtraPlacements(var2, var0);
                  }
               }
            }
         } else {
            if (!autoSwap.getValue() || AutoSwap.countAvailableBlocks() == 0) {
               stopScaffolding();
            }
         }
      } else {
         stopScaffolding();
      }
   }

   static boolean tryMultiPlace(ItemStack var0) {
      BlockPos var1 = findPlacementPosition(lastPlacedPos);
      if (var1 == null) {
         return false;
      }

      EnumFacing var2 = findPlacementFacing(var1, lastPlacedPos);
      if (var2 == null) {
         return false;
      }

      BlockPos var3 = var1.offset(var2.getOpposite());
      float[] var4 = getPlacementRotations(var3, var2, -170.0F);
      if (var4 == null) {
         return false;
      }

      MovingObjectPosition var5 = PlayerUtils.rayTraceSpecificBlock(var3, null, mc.playerController.getBlockReachDistance(), var4[0], var4[1]);
      if (var5 == null) {
         return false;
      }

      PlayerUtils.placeBlock(var5, var0);
      PlayerUtils.swingItem(silentSwing.getValue(), true);
      lastPlacedPos = var1;
      placedBlocks.put(var1, lastPlaceTime = System.currentTimeMillis());
      if (KeystrokesMod.debugMode) {
         ClientUtils.sendDebugMessage(
            ModuleManager.scaffold, "&7multi-placed block at &d" + var1.getX() + " " + var1.getY() + " " + var1.getZ() + " &7on &b" + var2.name()
         );
      }

      return true;
   }

   static BlockPos findPlacementPosition(BlockPos var0) {
      ArrayList var1 = new ArrayList();
      placementMode = 0;
      if (startY != -1 && fastScaffoldMode.canFastScaffold()) {
         int var2 = PlayerUtils.getPosYFraction();
         if (fastScaffoldMode != FastScaffoldMode.Jump_A) {
            if (fastScaffoldMode == FastScaffoldMode.Jump_B || fastScaffoldMode == FastScaffoldMode.Jump_C || fastScaffoldMode == FastScaffoldMode.Jump_D) {
               if (mc.thePlayer.ticksExisted - fastScaffoldMode.modeState > 4
                  && mc.thePlayer.posY - startY < fastScaffoldMode.jumpHeightThreshold
                  && mc.thePlayer.motionY < -0.1) {
                  placementMode = 1;
                  if (fastScaffoldMode.modeState == 0) {
                     PlayerUtils.scaleHorizontalMotion(!(PlayerUtils.getSpeedBoost(1.0) > 0.0) ? 0.6 : 0.4);
                  }
               } else {
                  placementMode = 2;
               }
            }
         } else if (var2 != 1661 && (var2 != 2492 || !(mc.thePlayer.motionY > 0.0))) {
            placementMode = 2;
         } else {
            placementMode = 1;
         }
      }

      return RenderHelper.collectPlacementPositions(var1, placementMode, startY) ? RenderHelper.findPlaceableBlock(var1, var0) : null;
   }

   public static void renderBlockCount() {
      if (showBlockCount.getValue() && blockCountText != null && PlayerUtils.canRenderHud()) {
         long var1 = System.currentTimeMillis();
         int var0;
         if (!scaffolding) {
            long var3 = var1 - lastStopTime;
            if (var3 >= 100L) {
               var0 = 0;
               blockCountText = null;
            } else {
               var0 = (int)(240.0F - (float)var3 / 100.0F * 240.0F);
            }
         } else {
            long var5 = var1 - scaffoldStartTime;
            if (var5 >= 100L) {
               var0 = 240;
            } else {
               var0 = (int)((float)var5 / 100.0F * 240.0F);
            }
         }

         if (var0 > 0) {
            int var6 = RenderUtils.scaledWidth / 2 + 8;
            int var4 = RenderUtils.scaledHeight / 2 + 8;
            GlStateManager.pushMatrix();
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
            mc.fontRendererObj.drawString(blockCountText, var6, var4, RenderUtils.withAlpha(-1, RenderUtils.clampAlpha(var0)), true);
            GlStateManager.disableBlend();
            GlStateManager.popMatrix();
         }
      }
   }

   static void updateBlockCountText() {
      int var0 = AutoSwap.countAvailableBlocks();
      String var1 = null;
      if (var0 > 5) {
         if (var0 > 15) {
            if (var0 <= 25) {
               var1 = "§e";
            }
         } else {
            var1 = "§6";
         }
      } else {
         var1 = "§c";
      }

      if (var1 == null) {
         blockCountText = var0 + " blocks";
      } else {
         blockCountText = var1 + var0 + "§" + "f blocks";
      }
   }

   static Vec3 getPlacementHitVec(BlockPos var0, EnumFacing var1) {
      double var2 = 0.1;
      double var4 = 0.9;
      double var6 = 0.05;
      double var8 = 0.95;
      double var10 = 1.0;
      double var12 = var0.getX() + MathUtils.randomRangeDouble(var2, var4);
      double var14 = var0.getY() + MathUtils.randomRangeDouble(var6, var8);
      double var16 = var0.getZ() + MathUtils.randomRangeDouble(var2, var4);
      IBlockState var18 = BlockUtils.getBlockState(var0);
      Block var19 = var18.getBlock();
      if (!var19.isFullBlock() && var19 instanceof BlockSlab) {
         if (var18.getValue(BlockSlab.HALF) != EnumBlockHalf.TOP) {
            if (var1 != EnumFacing.UP) {
               var8 = 0.495;
            } else {
               var10 = 0.5;
            }
         } else {
            var6 = 0.505;
         }

         var14 = var0.getY() + MathUtils.randomRangeDouble(var6, var8);
      }

      switch (ScaffoldSwitchMaps.facingSwitch[var1.ordinal()]) {
         case 1:
            var16 = var0.getZ();
            break;
         case 2:
            var16 = var0.getZ() + 1;
            break;
         case 3:
            var12 = var0.getX() + 1;
            break;
         case 4:
            var12 = var0.getX();
            break;
         case 5:
            var14 = var0.getY() + var10;
            break;
         case 6:
            var14 = var0.getY();
      }

      return new Vec3(var12, var14, var16);
   }

   public static float[] getRotations(float var0, float var1) {
      if (!scaffolding) {
         return null;
      }

      long var4 = getTimeSincePlace();
      float var2;
      float var3;
      if (cachedPitch != 100.0F && var4 < 300L) {
         var2 = cachedYaw;
         var3 = cachedPitch;
         if (var4 > 5L && PlayerUtils.isMoving() && Math.random() > 0.3) {
            var2 = (float)(var2 + MathUtils.randomRangeDouble(0.05, 0.5) * (!(Math.random() < 0.5) ? 1 : -1));
            var3 = (float)(var3 + RotationUtils.randomOffset());
         }

         float[] var11 = RotationUtils.applyMouseGcd(var2, var3, var0, var1);
         var2 = var11[0];
         var3 = var11[1];
      } else {
         if (cachedPitch != 100.0F) {
            cachedPitch = 100.0F;
         }

         var2 = PlayerUtils.getMoveYaw() + (float)yawJitter;
         if (var2 != var0) {
            if ((var2 - var0) % 1.0F == 0.0F) {
               var2 = (float)(var2 + (yawJitter = RotationUtils.randomOffset()));
            }

            var3 = RotationUtils.applyMouseGcd(var2, (float)(basePitch + RotationUtils.randomOffset()), var0, var1)[1];
         } else {
            var3 = var1;
         }

         long var6 = System.currentTimeMillis() - scaffoldStartTime;
         if (var6 < 140L) {
            float var8 = var6 >= 10L ? (var6 >= 60L ? (var6 >= 110L ? 0.9F : 0.8F) : 0.55F) : 0.3F;
            var8 = (float)(var8 + MathUtils.randomDouble(0.02));
            var2 = var0 + var8 * (var2 - var0);
            var3 = var1 + var8 * (var3 - var1);
         }
      }

      return new float[]{var2, var3};
   }

   @Override
   public String getInfo() {
      return fastScaffoldMode != FastScaffoldMode.Disabled ? fastScaffold.getValueString() : rotation.getValueString();
   }

   static void updateFastScaffold() {
      KeyBinding.setKeyBindState(mc.gameSettings.keyBindUseItem.getKeyCode(), false);
      boolean var0 = PlayerUtils.isMoving();
      boolean var1 = mc.thePlayer.onGround && var0;
      boolean var2 = false;
      boolean var3 = fastScaffoldMode.canFastScaffold();
      boolean var4 = fastScaffoldMode.requiresForwardInput && PlayerUtils.getMoveDirection().forward;
      Sprint.setSprintKey(false);
      PlayerUtils.resetSprintToggleTimer();
      mc.thePlayer.setSprinting(var0 && var4 && var3);
      if (!var3) {
         if (fastScaffoldEnabled) {
            fastScaffoldEnabled = false;
            fastScaffoldMode.onDisable(false);
         }
      } else {
         if (!fastScaffoldEnabled) {
            fastScaffoldEnabled = true;
            fastScaffoldMode.onEnable();
         }

         label157:
         switch (ScaffoldSwitchMaps.towerModeSwitch[fastScaffoldMode.ordinal()]) {
            case 1:
               if (mc.thePlayer.onGround) {
                  var2 = true;
                  MovementDirection var10 = PlayerUtils.getMoveDirection();
                  ClientUtils.setMotionByMovement(var10.forward && var10.diagonal ? 0.179 : 0.181);
               }
               break;
            case 2:
               var2 = true;
               if (ClientUtils.isPlayerOverAir()) {
                  fastMotionTicks = 2;
               }

               double var5 = fastMotionTicks > 0 && --fastMotionTicks >= 0 ? 0.097 : 0.18;
               ClientUtils.setMotionByMovement(var5);
               break;
            case 3:
               var2 = true;
               break;
            case 4:
            case 5:
            case 6:
            case 7:
               if (!mc.thePlayer.onGround) {
                  if (fastScaffoldMode == FastScaffoldMode.Jump_D) {
                     switch (PlayerUtils.getMotionYFraction()) {
                        case -3920:
                           mc.thePlayer.motionY -= 0.0049;
                           break label157;
                        case -1050:
                           mc.thePlayer.motionY -= 0.215;
                           break label157;
                        case -262:
                           mc.thePlayer.motionY -= 9.0E-4;
                           break label157;
                        case 682:
                           mc.thePlayer.motionY -= 0.015;
                           break label157;
                        case 1648:
                           double var7 = !HypixelUtils.isHypixel() ? 0.13 : 0.015158;
                           mc.thePlayer.motionY = mc.thePlayer.motionY - (var7 + MathUtils.randomDouble(1.0E-6));
                     }
                  }
               } else {
                  boolean var12 = false;
                  if (mc.thePlayer.ticksExisted - fastScaffoldMode.modeState > 10) {
                     startY = (int)Math.floor(mc.thePlayer.posY) - 1;
                     var12 = true;
                  }

                  double var8;
                  if (fastScaffoldMode != FastScaffoldMode.Jump_A) {
                     if (!var4) {
                        var8 = !var12 ? 0.545 : 0.4;
                     } else {
                        var8 = !var12 ? 0.3 : 0.25;
                     }
                  } else {
                     var8 = !PlayerUtils.isMovingDiagonally() ? 0.53 : 0.37;
                  }

                  var8 += PlayerUtils.getSpeedBoost(0.053);
                  var8 += MathUtils.randomDouble(1.0E-4);
                  if (jumpFacingForward.getValue()) {
                     jumpPlaceDelay = 3;
                     if (var12) {
                        mc.thePlayer.setSprinting(false);
                        var8 = 0.1;
                     }
                  }

                  PlayerUtils.jumpWithMotion(var8);
               }
               break;
            case 8:
               if (fastScaffoldMode.modeState != -1) {
                  var2 = true;
                  PlayerUtils.scaleHorizontalMotion(0.995);
               } else {
                  mc.thePlayer.setSprinting(false);
               }
         }

         if (fastScaffoldMotion.isModified() && var1) {
            PlayerUtils.scaleHorizontalMotion(fastScaffoldMotion.getValue());
         }
      }

      if (!var2 && motion.isModified() && var1) {
         double var11 = motion.getValue() - PlayerUtils.getSpeedBoost(0.04);
         PlayerUtils.scaleHorizontalMotion(var11);
      }
   }

   public static void modifyMovementPacket(PlayerMotion var0) {
      FastScaffoldMode.Float.floatJumpTriggered = 0;
      if (fastScaffoldMode.canFastScaffold()) {
         if (fastScaffoldMode != FastScaffoldMode.Float) {
            if (fastScaffoldMode.isJumpMode && jumpFacingForward.getValue() && mc.thePlayer.onGround) {
               yawFlipTicks = 1;
            }
         } else if (var0.y % 1.0 == 0.0 && mc.thePlayer.motionY == -0.0784000015258789) {
            if (mc.thePlayer.ticksExisted % 2 == 0 && HypixelUtils.isHypixel()) {
               var0.y += 1.0E-14;
               FastScaffoldMode.Float.floatJumpTriggered = 1;
            }

            if (PlayerUtils.isMoving()) {
               double var1 = PlayerUtils.getSpeedBoost(1.0);
               MovementDirection var3 = PlayerUtils.getMoveDirection();
               if (var1 != 0.0) {
                  if (var1 == 2.0) {
                     ClientUtils.setMotionByMovement(var3.forward && var3.diagonal ? 0.205 : 0.21);
                  }
               } else {
                  ClientUtils.setMotionByMovement(var3.forward && var3.diagonal ? 0.149 : 0.152);
               }
            }
         }
      }

      if (yawFlipTicks > 0) {
         yawFlipTicks--;
         if (scaffolding) {
            var0.yaw += 180.0F;
         }
      }
   }

   public static boolean canTower() {
      if (tower.getValue() && scaffolding) {
         long var0 = getTimeSincePlace();
         if (var0 < 400L || var0 > 700L) {
            return true;
         }
      }

      return false;
   }

   public static boolean canUseKillAura() {
      if (ModuleManager.isEnabled(ModuleManager.scaffold) && AutoSwap.countAvailableBlocks() > 0) {
         if (KillAura.releaseAutoBlock(false)) {
            pauseTicks = 2;
         }

         return false;
      } else {
         return true;
      }
   }

   static float[] getPlacementRotations(BlockPos var0, EnumFacing var1, float var2) {
      return RenderHelper.findPlaceRotation(var0, var1, var2, precisionMode.searchStep);
   }

   public static void resetStartY() {
      startY = -1;
   }

   public static void resetFloatMode() {
      if (fastScaffoldMode == FastScaffoldMode.Float && (!scaffolding || !fastScaffoldMode.canFastScaffold()) && fastScaffoldMode.floatJumpTriggered == 1) {
         PlayerUtils.setJumpInput(false);
         fastScaffoldMode.floatJumpTriggered = 0;
      }
   }

   @Override
   public void onDisable() {
      stopScaffolding();
      fastMotionTicks = 0;
      yawFlipTicks = 0;
      jumpPlaceDelay = 0;
      placeAttempts = 0;
      pauseTicks = 0;
      lastPlaceTime = 0;
      if (ModuleManager.isEnabled(ModuleManager.sprint)) {
         Sprint.setSprintKey(true);
      }

      double var1 = ClientUtils.getHorizontalSpeed();
      if (var1 > 0.34) {
         PlayerUtils.scaleHorizontalMotion((0.29 + MathUtils.randomDouble(0.02)) / var1);
      }
   }

   static boolean canPlaceAt(BlockPos var0) {
      if (!placedBlocks.isEmpty() && !placedBlocks.containsKey(var0) && getTimeSincePlace() < 250L) {
         boolean var1 = false;

         for (Entry var3 : placedBlocks.entrySet()) {
            if (mc.thePlayer.getDistanceSq((BlockPos)var3.getKey()) < 12.0) {
               var1 = true;
               break;
            }
         }

         if (var1) {
            return false;
         }
      }

      return !BlockUtils.isReplaceable(var0) && !BlockUtils.isInteractiveBlock(BlockUtils.getBlock(var0));
   }

   static MovingObjectPosition rayTracePlacement(BlockPos var0, EnumFacing var1, float var2) {
      float[] var3 = getPlacementRotations(var0, var1, var2);
      if (var3 == null) {
         return null;
      }

      cachedYaw = var3[0];
      cachedPitch = var3[1];
      return PlayerUtils.rayTraceSpecificBlock(var0, null, mc.playerController.getBlockReachDistance(), cachedYaw, cachedPitch);
   }
}
