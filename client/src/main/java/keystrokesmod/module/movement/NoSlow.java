package keystrokesmod.module.movement;

import keystrokesmod.enums.NoSlowMode;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.combat.KillAura;
import keystrokesmod.module.player.NoRotate;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.module.setting.TextSetting;
import keystrokesmod.module.world.AntiBot;
import keystrokesmod.unnamed.BlockUtils;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.HypixelUtils;
import keystrokesmod.unnamed.MathUtils;
import keystrokesmod.unnamed.ModuleManager;
import keystrokesmod.unnamed.NoSlowModeSwitchMap;
import keystrokesmod.unnamed.PacketUtils;
import keystrokesmod.unnamed.PlayerMotion;
import keystrokesmod.unnamed.PlayerUtils;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemBucketMilk;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.client.C07PacketPlayerDigging.Action;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;

public class NoSlow extends Module {
   public static float targetPitch;
   public static ButtonSetting vanillaSword;
   public static NoSlowMode currentMode = NoSlowMode.Vanilla;
   public static boolean jumpModeActive;
   public static C08PacketPlayerBlockPlacement pendingPlacementPacket;
   public static float slowFactorOverride = -1.0F;
   public static boolean interactPlaced;
   public static boolean jumpedFlag;
   public static ButtonSetting disablePotions;
   public static TextSetting description;
   public static long ticksSinceUse = 10000L;
   public static SliderSetting mode;
   public static ButtonSetting swordOnly;
   public static int interactDelayTicks;
   public static int usingTicks;
   public static float targetYaw;
   public static SliderSetting slow;
   public static ButtonSetting disableBow;

   static boolean isApplicableItem(ItemStack var0) {
      Item var1 = var0.getItem();
      return !swordOnly.getValue() && var1 instanceof ItemFood
         || !disablePotions.getValue() && (var1 instanceof ItemPotion && !ItemPotion.isSplash(var1.getMetadata(var0)) || var1 instanceof ItemBucketMilk)
         || !disableBow.getValue() && var1 instanceof ItemBow && !mc.thePlayer.getHeldItem().getDisplayName().startsWith("§aKit Select");
   }

   static MovingObjectPosition findPlacementTarget() {
      MovingObjectPosition var0 = null;

      for (float var1 = 90.0F; var1 >= -90.0F; var1 -= 15.0F) {
         float var2 = mc.thePlayer.rotationYaw;
         if (!(Math.abs(var1) >= 80.0F)) {
            for (float var3 = var2; var3 < var2 + 360.0F; var3 += 20.0F) {
               var0 = PlayerUtils.rayTraceFromPlayer(mc.playerController.getBlockReachDistance(), var3, var1);
               if (isBlockHit(var0)) {
                  targetYaw = var3;
                  targetPitch = var1;
                  return var0;
               }
            }
         } else {
            var0 = PlayerUtils.rayTraceFromPlayer(mc.playerController.getBlockReachDistance(), var2, var1);
            if (isBlockHit(var0)) {
               targetYaw = var2;
               targetPitch = var1;
               break;
            }
         }
      }

      return var0;
   }

   public static boolean onPlayerDiggingPacket(C07PacketPlayerDigging var0) {
      return currentMode != NoSlowMode.Float || pendingPlacementPacket == null || var0.getStatus() != Action.RELEASE_USE_ITEM;
   }

   static boolean shouldApplyNoSlow() {
      if (!mc.thePlayer.isUsingItem() || !PacketUtils.canUseItem()) {
         return false;
      }

      if (mc.thePlayer.inventory.currentItem == PacketUtils.currentSlot) {
         Item var0 = mc.thePlayer.getHeldItem().getItem();
         if (var0 instanceof ItemSword) {
            if (vanillaSword.getValue()) {
               return false;
            }

            if (ModuleManager.isEnabled(ModuleManager.killAura) && KillAura.activeAutoBlockMode.usesAutoBlock) {
               return false;
            }
         }

         return isApplicableItem(mc.thePlayer.getHeldItem());
      } else {
         return false;
      }
   }

   static boolean isBlockHit(MovingObjectPosition var0) {
      return var0 != null && var0.typeOfHit == MovingObjectType.BLOCK;
   }

   public static float[] getTargetRotation() {
      return new float[]{targetYaw, targetPitch};
   }

   @Override
   public String getInfo() {
      return mode.getValueString();
   }

   public static void applySlowdown() {
      boolean var0 = !ModuleManager.isEnabled(ModuleManager.noSlow);
      if (!var0) {
         if (mc.thePlayer.getHeldItem() == null) {
            if (swordOnly.getValue()) {
               var0 = true;
            }
         } else {
            Item var1 = mc.thePlayer.getHeldItem().getItem();
            if (swordOnly.getValue() && !(var1 instanceof ItemSword)) {
               var0 = true;
            } else if (disableBow.getValue() && var1 instanceof ItemBow) {
               var0 = true;
            } else if (disablePotions.getValue() && (var1 instanceof ItemPotion || var1 instanceof ItemBucketMilk)) {
               var0 = true;
            }
         }
      }

      if (!var0) {
         float var2 = (100.0F - (float)slow.getValue()) / 100.0F;
         if (slowFactorOverride != -1.0F) {
            if (usingTicks > 0) {
               var2 = slowFactorOverride;
            }

            slowFactorOverride = -1.0F;
         }

         mc.thePlayer.movementInput.moveStrafe *= var2;
         mc.thePlayer.movementInput.moveForward *= var2;
      } else {
         mc.thePlayer.movementInput.moveStrafe *= 0.2F;
         mc.thePlayer.movementInput.moveForward *= 0.2F;
      }

      if (ModuleManager.isEnabled(ModuleManager.sprint)) {
         mc.thePlayer.setSprinting(true);
      }
   }

   public static boolean onBlockPlacementPacket(C08PacketPlayerBlockPlacement var0) {
      switch (NoSlowModeSwitchMap.modeSwitchMap[currentMode.ordinal()]) {
         case 1:
         case 2:
            if (mc.thePlayer.onGround && !PlayerUtils.isInLiquid() && var0.getStack() != null && isApplicableItem(var0.getStack())) {
               boolean var5 = true;
               MovingObjectPosition var2 = PlayerUtils.rayTracePlayerLook(mc.playerController.getBlockReachDistance());
               if (var2 != null && var2.typeOfHit == MovingObjectType.BLOCK) {
                  Block var3 = BlockUtils.getBlock(var2.getBlockPos());
                  if (BlockUtils.isInteractiveBlock(var3)) {
                     var5 = false;
                  }
               }

               if (var5 && HypixelUtils.isHypixel()) {
                  EntityLivingBase var6 = PlayerUtils.getEntityInSight(3.0);
                  if (var6 instanceof EntityPlayer && AntiBot.isBot(var6, false)) {
                     var5 = false;
                  }
               }

               if (var5) {
                  if (var0.getPlacedBlockDirection() == 255) {
                     if (ticksSinceUse > 3L) {
                        PlayerUtils.jump();
                        if (PlayerUtils.isMoving()) {
                           ClientUtils.setMotionByMovement(0.48 + MathUtils.randomDouble(0.001));
                        }

                        jumpedFlag = true;
                     }

                     pendingPlacementPacket = var0;
                  }

                  return false;
               }

               return true;
            }
            break;
         case 3:
            if (var0.getStack() != null && isApplicableItem(var0.getStack())) {
               if (var0.getPlacedBlockDirection() >= 255) {
                  if (!interactPlaced) {
                     MovingObjectPosition var1 = mc.objectMouseOver;
                     if (!isBlockHit(var1)) {
                        var1 = findPlacementTarget();
                        if (var1 == null) {
                           return true;
                        }

                        interactDelayTicks = 1;
                     } else {
                        PlayerUtils.sendPlacePacket(var1, var0.getStack());
                     }
                  }

                  return false;
               }

               interactPlaced = true;
            }
      }

      return true;
   }

   public static void onMoveInput(PlayerMotion var0) {
      boolean var1 = shouldApplyNoSlow();
      if (!var1) {
         usingTicks = 0;
         ticksSinceUse++;
      } else {
         usingTicks++;
         ticksSinceUse = 0L;
      }

      switch (NoSlowModeSwitchMap.modeSwitchMap[currentMode.ordinal()]) {
         case 1:
            if (usingTicks > 1 && pendingPlacementPacket != null) {
               PacketUtils.sendClientPacket(pendingPlacementPacket);
               pendingPlacementPacket = null;
            }

            if (mc.thePlayer.onGround && ticksSinceUse <= 3L) {
               if (HypixelUtils.isHypixel()) {
                  var0.y += 1.0E-14;
               }

               if (PlayerUtils.isMoving() && !mc.thePlayer.isSneaking() && !NoRotate.hasRecentRotationSetback(3000L)) {
                  double var6 = 0.2 + PlayerUtils.getSpeedBoost(0.04);
                  ClientUtils.setMotionByMovement(var6);
               }
            }
            break;
         case 2:
            if (usingTicks > 1) {
               if (pendingPlacementPacket != null) {
                  PacketUtils.sendClientPacket(pendingPlacementPacket);
                  pendingPlacementPacket = null;
               }

               if (mc.thePlayer.onGround) {
                  slowFactorOverride = 0.3F;
               }
            }
            break;
         case 3:
            if (interactDelayTicks > 0 && ++interactDelayTicks >= 3) {
               interactDelayTicks = 0;
               if (mc.thePlayer.isUsingItem()) {
                  MovingObjectPosition var5 = PlayerUtils.rayTraceFromPlayer(mc.playerController.getBlockReachDistance(), mc.thePlayer.rotationYaw, 90.0F);
                  if (var5 != null && var5.typeOfHit == MovingObjectType.BLOCK) {
                     PlayerUtils.sendPlacePacket(var5, mc.thePlayer.getHeldItem());
                  }
               }
            }
            break;
         case 4:
            if (var1 && PacketUtils.canPlaceBlock() && mc.thePlayer.ticksExisted % 3 == 0) {
               if (!HypixelUtils.isHypixel()) {
                  PacketUtils.sendScriptPacket(new C08PacketPlayerBlockPlacement(mc.thePlayer.getHeldItem()));
               } else {
                  Object var4 = null;
                  PacketUtils.sendScriptPacket(new C08PacketPlayerBlockPlacement(new BlockPos(-1, -1, -1), 1, (ItemStack)var4, 0.0F, 0.0F, 0.0F));
               }
            }
            break;
         case 5:
            if (!var1) {
               jumpModeActive = false;
            } else {
               jumpModeActive = true;
               if (mc.thePlayer.onGround && !PlayerUtils.isInLiquid()) {
                  PlayerUtils.jump();
                  double var2 = 0.4 + PlayerUtils.getSpeedBoost(0.03);
                  ClientUtils.setMotionByMovement(var2);
               }
            }

            if (jumpModeActive) {
               var0.sprinting = false;
               var0.sneaking = true;
            }
      }
   }

   public static void resetInteractState() {
      if (currentMode == NoSlowMode.Interact && interactPlaced) {
         interactPlaced = false;
      }
   }

   @Override
   public void onSettingsChanged() {
      if (currentMode.ordinal() != mode.getValueInt()) {
         if (this.isEnabled()) {
            this.onDisable();
         }

         currentMode = NoSlowMode.cachedValues[mode.getValueInt()];
      }
   }

   public NoSlow() {
      super("NoSlow", Category.movement, 0);
      this.addSetting(description = new TextSetting("Vanilla is 80% motion reduction."));
      this.addSetting(mode = new SliderSetting("Mode", NoSlowMode.cachedValues, Enum::name, currentMode.ordinal()));
      this.addSetting(slow = new SliderSetting("Slow", "%", 80.0, 0.0, 80.0, 1.0));
      this.addSetting(disableBow = new ButtonSetting("Disable bow", false));
      this.addSetting(disablePotions = new ButtonSetting("Disable potions", false));
      this.addSetting(swordOnly = new ButtonSetting("Sword only", false));
      this.addSetting(vanillaSword = new ButtonSetting("Vanilla sword", true));
   }

   public static void resetJumpState() {
      if (!jumpedFlag) {
         if (currentMode == NoSlowMode.Jump && usingTicks > 1 && mc.thePlayer.onGround) {
            PlayerUtils.setJumpInput(false);
         }
      } else {
         jumpedFlag = false;
         PlayerUtils.setJumpInput(false);
      }
   }

   @Override
   public void onDisable() {
      interactDelayTicks = 0;
      usingTicks = 0;
      jumpedFlag = false;
      jumpModeActive = false;
      interactPlaced = false;
      targetPitch = 0.0F;
      targetYaw = 0.0F;
      pendingPlacementPacket = null;
   }
}
