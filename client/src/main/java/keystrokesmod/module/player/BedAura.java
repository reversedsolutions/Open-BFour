package keystrokesmod.module.player;

import java.util.HashMap;
import keystrokesmod.enums.BedAuraBreakMode;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.combat.KillAura;
import keystrokesmod.module.minigames.BedWars;
import keystrokesmod.module.render.BedESP;
import keystrokesmod.module.render.HUD;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.unnamed.BlockUtils;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.EnumBedAuraModeSwitchMap;
import keystrokesmod.unnamed.HypixelUtils;
import keystrokesmod.unnamed.ItemUtils;
import keystrokesmod.unnamed.KeystrokesMod;
import keystrokesmod.unnamed.ModuleManager;
import keystrokesmod.unnamed.PacketUtils;
import keystrokesmod.unnamed.PlayerMotion;
import keystrokesmod.unnamed.PlayerUtils;
import keystrokesmod.unnamed.RenderUtils;
import keystrokesmod.unnamed.RotationUtils;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBed;
import net.minecraft.block.BlockBed.EnumPartType;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.client.C09PacketHeldItemChange;
import net.minecraft.network.play.client.C07PacketPlayerDigging.Action;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.network.play.server.S27PacketExplosion;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MovingObjectPosition;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.input.Mouse;

public class BedAura extends Module {
   public static ButtonSetting silentSwing;
   public static double lastRate;
   public static SliderSetting breakMode;
   public static BlockPos quickBreakTarget;
   public static SliderSetting range;
   public static BlockPos targetBlock;
   public static SliderSetting breakSpeed;
   public static int previousSlot = -1;
   public static ButtonSetting renderBlockOutline;
   public static boolean sendingInternalDig;
   public static double cachedRange;
   public static float damagePerTick;
   public static int lastQuickBreakDelay;
   public static ButtonSetting cancelKnockback;
   public static ButtonSetting disableBhop;
   public static int searchRadius;
   public static ButtonSetting groundSpoof;
   public static long tickCounter;
   public static Action lastDigAction;
   public static ButtonSetting allowAura;
   public static SliderSetting rate;
   public static int rotateTick = -1;
   public static ButtonSetting breakNearBlock;
   public static ButtonSetting disableBreakEffects;
   public static long scanIntervalTicks;
   public static long digCooldownTicks;
   public static int serverSlot = -1;
   public static ButtonSetting sendAnimations;
   public static BlockPos nearBlockPos;
   public static float damageProgress;
   public static float vanillaProgress;
   public static int quickBreakTicks;
   public static SliderSetting fov;
   public static boolean targetIsBed;
   public static BedAuraBreakMode currentBreakMode = BedAuraBreakMode.Legit;
   public static HashMap<Double, BlockPos> cachedBedPositions = new HashMap<>();
   public static ButtonSetting ignoreSlow;
   public static long legitCooldownTicks;
   public static BlockPos nearBedPos;
   public static ButtonSetting onlyWhileVisible;

   static void equipBestTool(BlockPos var0) {
      int var1 = ItemUtils.findBestToolSlot(BlockUtils.getBlock(var0));
      if (var1 != -1 && var1 != PlayerUtils.getCurrentSlot()) {
         previousSlot = PlayerUtils.getCurrentSlot();
         switchHeldSlot(var1);
      }
   }

   static void startQuickBreak(BlockPos var0, int var1) {
      startBreakingBlock(var0);
      quickBreakTarget = var0;
      quickBreakTicks = var1;
      lastQuickBreakDelay = var1;
      if (KeystrokesMod.debugMode) {
         ClientUtils.sendDebugMessage(
            ModuleManager.bedAura, "&7quick breaking (&b" + var1 + " &7ticks) block at &d" + var0.getX() + " " + var0.getY() + " " + var0.getZ()
         );
      }
   }

   public static boolean shouldAllowKillAura(boolean var0) {
      if (ModuleManager.isEnabled(ModuleManager.bedAura)) {
         if (var0) {
            return allowAura.getValue() || targetBlock == null && nearBlockPos == null;
         }

         if (!allowAura.getValue()) {
            if (targetBlock != null || nearBlockPos != null) {
               if (KillAura.releaseAutoBlock(false) && currentBreakMode != BedAuraBreakMode.Swap) {
                  digCooldownTicks = 2L;
               }

               return false;
            }
         } else if (currentBreakMode == BedAuraBreakMode.Swap && (rotateTick != -1 || damageProgress > 0.0F && damageProgress + damagePerTick >= 1.0F)) {
            if (KeystrokesMod.debugMode) {
               ClientUtils.sendDebugMessage(ModuleManager.bedAura, "&7cancelling swap packets while nuking");
            }

            if (KillAura.releaseAutoBlock(true)) {
               digCooldownTicks = 2L;
            }

            return false;
         }
      }

      return true;
   }

   public static boolean shouldCancelExplosionKnockback(S27PacketExplosion var0) {
      return cancelKnockback.getValue() && targetBlock != null;
   }

   static void switchHeldSlot(int var0) {
      if (serverSlot != var0) {
         if (KeystrokesMod.debugMode) {
            ClientUtils.sendDebugMessage(
               ModuleManager.bedAura, "&7target slot: &b" + var0 + " &7client: &b" + mc.thePlayer.inventory.currentItem + " &7server: &b" + serverSlot
            );
         }

         serverSlot = var0;
         PacketUtils.sendPacket(new C09PacketHeldItemChange(var0));
         if (currentBreakMode == BedAuraBreakMode.Swap
            && mc.thePlayer.isBlocking()
            && ModuleManager.isEnabled(ModuleManager.killAura)
            && !KillAura.activeAutoBlockMode.usesAutoBlock) {
            ItemStack var1 = mc.thePlayer.inventory.getStackInSlot(var0);
            if (var1 != null && var1.getItem() instanceof ItemSword) {
               if (KeystrokesMod.debugMode) {
                  ClientUtils.sendDebugMessage(ModuleManager.bedAura, "&7set to blocking sword");
               }

               KillAura.setAutoBlock(true, true);
            }
         }
      }
   }

   public static void stopBreakingBlock(BlockPos var0) {
      mc.theWorld.sendBlockBreakProgress(mc.thePlayer.getEntityId(), var0, -1);
      EnumFacing var1 = EnumFacing.UP;
      float[] var2 = RotationUtils.getRotationsToBlockFace(var0, null);
      MovingObjectPosition var3 = PlayerUtils.rayTraceFromPlayer(cachedRange, var2[0], var2[1]);
      if (var3 != null) {
         var1 = var3.sideHit;
      }

      sendingInternalDig = true;
      PacketUtils.sendPacket(new C07PacketPlayerDigging(lastDigAction = Action.STOP_DESTROY_BLOCK, var0, var1));
      sendingInternalDig = false;
      if (!disableBreakEffects.getValue()) {
         mc.theWorld.playAuxSFX(2001, var0, Block.getStateId(BlockUtils.getBlockState(var0)));
      }

      swingHand();
   }

   static void swingHand() {
      PlayerUtils.swingItem(silentSwing.getValue(), false);
   }

   public static boolean allowDigPacket(C07PacketPlayerDigging var0) {
      if (targetBlock != null && !sendingInternalDig && var0.getStatus() != Action.RELEASE_USE_ITEM) {
         if (KeystrokesMod.debugMode) {
            ClientUtils.sendDebugMessage(ModuleManager.bedAura, "&7cancelled client dig: &b" + var0.getStatus().name());
         }

         return false;
      } else {
         return true;
      }
   }

   static void resetBreakingState() {
      quickBreakTarget = null;
      nearBlockPos = null;
      targetBlock = null;
      quickBreakTicks = 0;
      legitCooldownTicks = 0;
      vanillaProgress = 0.0F;
      damageProgress = 0.0F;
   }

   public static boolean allowPlaceBlockPacket(C08PacketPlayerBlockPlacement var0) {
      return true;
   }

   public static void startBreakingBlock(BlockPos var0) {
      if (!PacketUtils.animationSent) {
         swingHand();
      }

      EnumFacing var1 = EnumFacing.UP;
      float[] var2 = RotationUtils.getRotationsToBlockFace(var0, null);
      MovingObjectPosition var3 = PlayerUtils.rayTraceFromPlayer(cachedRange, var2[0], var2[1]);
      if (var3 != null) {
         var1 = var3.sideHit;
      }

      sendingInternalDig = true;
      PacketUtils.sendPacket(new C07PacketPlayerDigging(lastDigAction = Action.START_DESTROY_BLOCK, var0, var1));
      sendingInternalDig = false;
      if (!mc.thePlayer.capabilities.isCreativeMode) {
         swingHand();
      }
   }

   @Override
   public String getInfo() {
      return breakMode.getValueString();
   }

   public static void updateBedAura(PlayerMotion var0) {
      if (mc.thePlayer.capabilities.allowEdit && !HypixelUtils.isBedwars()) {
         if (!PlayerUtils.isInventoryOpen() && !Scaffold.scaffolding) {
            if (quickBreakTarget != null) {
               if (!mc.thePlayer.capabilities.isCreativeMode) {
                  if (quickBreakTicks <= 0) {
                     stopBreakingBlock(quickBreakTarget);
                     quickBreakTarget = null;
                     if (groundSpoof.getValue()) {
                        var0.onGround = true;
                        if (KeystrokesMod.debugMode) {
                           ClientUtils.sendDebugMessage(ModuleManager.bedAura, "&7ground spoofing at &b" + ClientUtils.round(damageProgress, 3));
                        }
                     }

                     if (currentBreakMode != BedAuraBreakMode.Swap) {
                        digCooldownTicks = 2L;
                     } else {
                        if (KeystrokesMod.debugMode) {
                           ClientUtils.sendDebugMessage(ModuleManager.bedAura, "&7reset rotate tick (from &b" + rotateTick + "&7)");
                        }

                        rotateTick = -1;
                     }
                  } else {
                     quickBreakTicks--;
                     if (sendAnimations.getValue()) {
                        swingHand();
                     }

                     if (currentBreakMode == BedAuraBreakMode.Swap && quickBreakTicks == 1) {
                        rotateTick = 6;
                        if (KeystrokesMod.debugMode) {
                           ClientUtils.sendDebugMessage(ModuleManager.bedAura, "&7setting rotate tick to &b" + rotateTick + " &7(quick)");
                        }
                     }
                  }

                  return;
               }

               quickBreakTarget = null;
            }

            updateBedNuker(var0);
            updateSwapMode(var0);
         } else {
            if (targetBlock != null) {
               if (damageProgress != 0.0F) {
                  abortBreakingBlock(targetBlock);
               }

               resetBreakingState();
            }
         }
      }
   }

   public static float[] getBedAuraRotations(float var0, float var1) {
      switch (EnumBedAuraModeSwitchMap.switchMap[currentBreakMode.ordinal()]) {
         case 1:
            if (legitCooldownTicks <= 2L) {
               if (nearBlockPos != null) {
                  return RotationUtils.getRotationsToBlockFrom(nearBlockPos, null, var0, var1);
               }

               if (targetBlock != null) {
                  return RotationUtils.getRotationsToBlockFrom(targetBlock, null, var0, var1);
               }
            }
            break;
         case 2:
            if (rotateTick != -1) {
               if (rotateTick != 0) {
                  if (rotateTick == 1 && quickBreakTarget != null) {
                     return RotationUtils.getRotationsToBlockFrom(quickBreakTarget, null, var0, var1);
                  }
               } else if (targetBlock != null) {
                  return RotationUtils.getRotationsToBlockFrom(targetBlock, null, var0, var1);
               }

               if (KeystrokesMod.debugMode) {
                  ClientUtils.sendDebugMessage(ModuleManager.bedAura, "&7reset instant rotate tick on &b" + rotateTick);
               }

               rotateTick = -1;
            }
            break;
         case 3:
            if (rotateTick != -1) {
               rotateTick += 2;
               if (KeystrokesMod.debugMode) {
                  ClientUtils.sendDebugMessage(ModuleManager.bedAura, "&7added to rotate tick: &b" + rotateTick);
               }

               return targetBlock == null ? null : RotationUtils.getRotationsToBlockFrom(targetBlock, null, var0, var1);
            }
      }

      return null;
   }

   @Override
   public void onSettingsChanged() {
      if (cachedRange != range.getValue()) {
         cachedRange = range.getValue();
         searchRadius = (int)(Math.ceil(cachedRange) + 2.0);
      }

      if (lastRate != rate.getValue()) {
         lastRate = rate.getValue();
         scanIntervalTicks = (long)(lastRate * 20.0);
      }

      if (nearBlockPos != null && !breakNearBlock.getValue()) {
         nearBlockPos = null;
      }

      if (currentBreakMode.ordinal() != breakMode.getValueInt()) {
         if (this.isEnabled()) {
            this.onDisable();
         }

         currentBreakMode = BedAuraBreakMode.cachedValues[breakMode.getValueInt()];
      }
   }

   static void updateBedNuker(PlayerMotion var0) {
      if (digCooldownTicks > 0L && --digCooldownTicks != 0L) {
         if (digCooldownTicks == 1L && currentBreakMode == BedAuraBreakMode.Instant && lastDigAction == Action.STOP_DESTROY_BLOCK) {
            restorePreviousSlot();
         }
      } else {
         BlockPos var1 = targetBlock;
         if (targetBlock != null) {
            boolean var2 = BlockUtils.isBlockAt(var1, Blocks.air);
            if (breakNearBlock.getValue() && !var2 && !BlockUtils.isBlockAt(var1, Blocks.bed) && BlockUtils.isBlockAt(nearBedPos, Blocks.bed)) {
               BlockPos var3 = BlockUtils.getOtherBedPart(nearBedPos);
               if (BlockUtils.isEitherBlockExposed(nearBedPos, var3)) {
                  if (KeystrokesMod.debugMode) {
                     ClientUtils.sendDebugMessage(ModuleManager.bedAura, "&7bed was opened, cancelling break above");
                  }

                  restorePreviousSlot();
                  if (damageProgress != 0.0F) {
                     abortBreakingBlock(targetBlock);
                  }

                  resetBreakingState();
                  return;
               }
            }

            if (!var2 && PlayerUtils.canSeeBlock(var1, cachedRange)) {
               if (currentBreakMode == BedAuraBreakMode.Legit) {
                  if (legitCooldownTicks < 2L) {
                     boolean var15 = false;
                     if (damageProgress != 0.0F) {
                        if (onlyWhileVisible.getValue() && !BlockUtils.isBlockVisibleFromEye(var1)) {
                           abortBreakingBlock(targetBlock);
                           resetBreakingState();
                           return;
                        }
                     } else {
                        if (Mouse.isButtonDown(0) && mc.objectMouseOver != null && BlockUtils.isBlockAt(mc.objectMouseOver.getBlockPos(), Blocks.bed)) {
                           abortBreakingBlock(targetBlock);
                        }

                        var15 = true;
                        equipBestTool(targetBlock);
                        startBreakingBlock(targetBlock);
                        if (KeystrokesMod.debugMode) {
                           ClientUtils.sendDebugMessage(
                              ModuleManager.bedAura, "&7legit breaking block at &d" + targetBlock.getX() + " " + targetBlock.getY() + " " + targetBlock.getZ()
                           );
                        }
                     }

                     damagePerTick = BlockUtils.calculateBreakSpeed(
                        BlockUtils.getBlock(var1),
                        mc.thePlayer.inventory.getStackInSlot(serverSlot != -1 ? serverSlot : mc.thePlayer.inventory.currentItem),
                        ignoreSlow.getValue()
                     );
                     damageProgress = damageProgress + damagePerTick;
                     double var17 = breakSpeed.getValue();
                     if (var17 != 1.0) {
                        var17 = 1.0 - (2.0 - var17);
                        if (damageProgress < var17) {
                           damageProgress = (float)var17;
                        }
                     }

                     if (!(damageProgress >= 1.0F)) {
                        if (!var15 && sendAnimations.getValue() && !PacketUtils.animationSent) {
                           swingHand();
                        }

                        mc.theWorld.sendBlockBreakProgress(mc.thePlayer.getEntityId(), targetBlock, (int)(damageProgress * 10.0F) - 1);
                        return;
                     }

                     stopBreakingBlock(targetBlock);
                     if (groundSpoof.getValue()) {
                        var0.onGround = true;
                        if (KeystrokesMod.debugMode) {
                           ClientUtils.sendDebugMessage(ModuleManager.bedAura, "&7ground spoofing at &b" + ClientUtils.round(damageProgress, 3));
                        }
                     }

                     digCooldownTicks = 2L;
                     legitCooldownTicks = 2L;
                     return;
                  }

                  if (++legitCooldownTicks >= 10L) {
                     resetBreakingState();
                  }

                  return;
               }

               if (currentBreakMode == BedAuraBreakMode.Instant) {
                  if (rotateTick != 0) {
                     resetBreakingState();
                  } else {
                     rotateTick = 1;
                     if (KeystrokesMod.debugMode) {
                        ClientUtils.sendDebugMessage(ModuleManager.bedAura, "&7setting rotate tick to &b" + rotateTick + " &7(instant)");
                     }

                     equipBestTool(targetBlock);
                     startQuickBreak(targetBlock, 4);
                  }

                  return;
               }

               if (currentBreakMode == BedAuraBreakMode.Swap) {
                  if (!BlockUtils.isBlockAt(var1, Blocks.bed)) {
                     int var14 = ItemUtils.findBestToolSlot(BlockUtils.getBlock(var1));
                     Block var16 = BlockUtils.getBlock(var1);
                     ItemStack var19 = mc.thePlayer.inventory.getStackInSlot(var14 != -1 ? var14 : PlayerUtils.getCurrentSlot());
                     double var20 = 1.0 - (2.0 - breakSpeed.getValue());
                     double var21 = (1.0 - var20) / 2.0 - 0.01;
                     damagePerTick = (float)Math.min(BlockUtils.calculateBreakSpeed(var16, var19, ignoreSlow.getValue()), var21);
                     float var10 = (float)Math.min(BlockUtils.calculateBreakSpeed(var16, var19, false), var21);
                     float var23 = applyIgnoreSlowMultiplier(var16, damagePerTick);
                     if (damagePerTick != var23) {
                        damagePerTick = var23;
                     } else if (damageProgress < var20) {
                        if (damageProgress == 0.0F) {
                           vanillaProgress = 0.0F;
                        }

                        damageProgress = (float)var20;
                     }

                     if (damageProgress < 1.0F && damageProgress + damagePerTick >= 1.0F) {
                        if (var14 != -1 && var14 != PlayerUtils.getCurrentSlot()) {
                           previousSlot = PlayerUtils.getCurrentSlot();
                           if (KeystrokesMod.debugMode) {
                              ClientUtils.sendDebugMessage(ModuleManager.bedAura, "&7swapping to best slot: &b" + var14);
                           }

                           switchHeldSlot(var14);
                        }

                        rotateTick = 1;
                        if (KeystrokesMod.debugMode) {
                           ClientUtils.sendDebugMessage(ModuleManager.bedAura, "&7setting rotate tick to &b" + rotateTick + " &7(tick)");
                        }
                     } else if (groundSpoof.getValue() && rotateTick == 3) {
                        var0.onGround = true;
                        if (KeystrokesMod.debugMode) {
                           ClientUtils.sendDebugMessage(ModuleManager.bedAura, "&7ground spoofing at &b" + ClientUtils.round(damageProgress, 3));
                        }
                     } else if (vanillaProgress >= 1.1F && mc.thePlayer.onGround && lastDigAction == Action.STOP_DESTROY_BLOCK) {
                        if (KeystrokesMod.debugMode) {
                           ClientUtils.sendDebugMessage(
                              ModuleManager.bedAura,
                              "&7block damage exceeded limit &b"
                                 + ClientUtils.round(damageProgress, 3)
                                 + " "
                                 + ClientUtils.round(vanillaProgress, 3)
                                 + " "
                                 + rotateTick
                           );
                        }

                        resetBreakingState();
                        restorePreviousSlot();
                        return;
                     }

                     damageProgress = damageProgress + damagePerTick;
                     vanillaProgress += var10;
                     if (sendAnimations.getValue() && !PacketUtils.animationSent && lastDigAction == Action.START_DESTROY_BLOCK && rotateTick != 5) {
                        swingHand();
                        if (KeystrokesMod.debugMode) {
                           ClientUtils.sendDebugMessage(ModuleManager.bedAura, "&7swing from nuker on rotate tick &b" + rotateTick);
                        }
                     }

                     if (KeystrokesMod.debugMode) {
                        ClientUtils.sendDebugMessage(
                           ModuleManager.bedAura,
                           "&7block damage: &b"
                              + ClientUtils.round(damageProgress, 3)
                              + " &7(+&b"
                              + damagePerTick
                              + "&7) vanilla: &b"
                              + ClientUtils.round(vanillaProgress, 3)
                        );
                     }
                  } else if (++legitCooldownTicks % 10L == 0L) {
                     if (KeystrokesMod.debugMode) {
                        ClientUtils.sendDebugMessage(ModuleManager.bedAura, "&7failed to break bed, abandoning");
                     }

                     targetBlock = null;
                     legitCooldownTicks = 0L;
                  }

                  return;
               }
            } else {
               restorePreviousSlot();
               if (damageProgress != 0.0F && lastDigAction == Action.START_DESTROY_BLOCK) {
                  abortBreakingBlock(targetBlock);
               }

               resetBreakingState();
            }
         }

         if (++tickCounter % scanIntervalTicks == 0L && targetBlock == null) {
            for (int var12 = searchRadius; var12 >= -searchRadius; var12--) {
               for (int var13 = -searchRadius; var13 <= searchRadius; var13++) {
                  for (int var4 = -searchRadius; var4 <= searchRadius; var4++) {
                     BlockPos var5 = new BlockPos(mc.thePlayer.posX + var13, mc.thePlayer.posY + var12, mc.thePlayer.posZ + var4);
                     IBlockState var6 = BlockUtils.getBlockState(var5);
                     if (var6.getBlock() == Blocks.bed && var6.getValue(BlockBed.PART) == EnumPartType.FOOT && !BedWars.isOwnBed(var5)) {
                        BlockPos[] var7 = new BlockPos[]{var5, var5.offset((EnumFacing)var6.getValue(BlockBed.FACING))};
                        if (PlayerUtils.canSeeBlock(var7[0], cachedRange) || PlayerUtils.canSeeBlock(var7[1], cachedRange)) {
                           float var8 = (float)fov.getValue();
                           if (var8 == 360.0F || PlayerUtils.isFacingBlock(var8, var7[0]) || PlayerUtils.isFacingBlock(var8, var7[1])) {
                              if (onlyWhileVisible.getValue()) {
                                 BlockPos var22 = null;
                                 if (BlockUtils.isBlockVisibleFromEye(var7[0])) {
                                    var22 = var7[0];
                                 }

                                 if (BlockUtils.isBlockVisibleFromEye(var7[1])) {
                                    if (var22 == null) {
                                       var22 = var7[1];
                                    } else {
                                       var22 = PlayerUtils.getCloserPos(var7[0], var7[1]);
                                    }
                                 }

                                 if (var22 != null) {
                                    setTargetBlock(var22);
                                 }

                                 return;
                              }

                              double var9 = HypixelUtils.hashBlockPos(var7[0]) * HypixelUtils.hashBlockPos(var7[1]);
                              BlockPos var11 = cachedBedPositions.get(var9);
                              if (var11 == null || !PlayerUtils.canSeeBlock(var11, cachedRange)) {
                                 var11 = PlayerUtils.getCloserPos(var7[0], var7[1]);
                                 cachedBedPositions.put(var9, var11);
                              } else if (KeystrokesMod.debugMode) {
                                 ClientUtils.sendDebugMessage(
                                    ModuleManager.bedAura, "&7returning saved position at &d" + var11.getX() + " " + var11.getY() + " " + var11.getZ()
                                 );
                              }

                              if (breakNearBlock.getValue() && nearBlockPos == null) {
                                 if (!BlockUtils.isEitherBlockExposed(var7[0], var7[1])) {
                                    nearBedPos = var11;
                                    nearBlockPos = BlockUtils.findBestBreakableBlock(var7, cachedRange);
                                    setTargetBlock(nearBlockPos);
                                 } else {
                                    setTargetBlock(var11);
                                 }

                                 return;
                              }

                              setTargetBlock(var11);
                              return;
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @Override
   public void onDisable() {
      legitCooldownTicks = 0L;
      digCooldownTicks = 0L;
      tickCounter = 0L;
      quickBreakTarget = null;
      nearBedPos = null;
      nearBlockPos = null;
      rotateTick = -1;
      serverSlot = -1;
      lastQuickBreakDelay = 0;
      quickBreakTicks = 0;
      damageProgress = vanillaProgress = 0;
      sendingInternalDig = false;
      cachedBedPositions.clear();
   }

   @Override
   public void onPostDisable() {
      if (targetBlock != null) {
         restorePreviousSlot();
         if (lastDigAction == Action.START_DESTROY_BLOCK) {
            abortBreakingBlock(targetBlock);
         }
      }

      targetBlock = null;
      targetIsBed = false;
      lastDigAction = null;
      previousSlot = -1;
   }

   @SubscribeEvent
   public void onEntityJoinWorld(EntityJoinWorldEvent var1) {
      if (var1.entity == mc.thePlayer) {
         cachedBedPositions.clear();
         resetBreakingState();
      }
   }

   public BedAura() {
      super("BedAura", Category.player, 0);
      this.setDelayedDisable(true);
      this.addSetting(breakMode = new SliderSetting("Break mode", BedAuraBreakMode.cachedValues, Enum::name, currentBreakMode.ordinal()));
      this.addSetting(breakSpeed = new SliderSetting("Break speed", "x", 1.18, 1.0, 1.5, 0.01));
      this.addSetting(fov = new SliderSetting("FOV", 360.0, 30.0, 360.0, 4.0));
      this.addSetting(range = new SliderSetting("Range", 4.5, 1.0, 8.0, 0.5));
      this.addSetting(rate = new SliderSetting("Rate", " seconds", 0.2, 0.05, 3.0, 0.05));
      this.addSetting(allowAura = new ButtonSetting("Allow aura", true));
      this.addSetting(breakNearBlock = new ButtonSetting("Break near block", false));
      this.addSetting(cancelKnockback = new ButtonSetting("Cancel knockback", false));
      this.addSetting(disableBhop = new ButtonSetting("Disable bhop", false));
      this.addSetting(disableBreakEffects = new ButtonSetting("Disable break effects", false));
      this.addSetting(groundSpoof = new ButtonSetting("Ground spoof", false));
      this.addSetting(ignoreSlow = new ButtonSetting("Ignore slow", false));
      this.addSetting(onlyWhileVisible = new ButtonSetting("Only while visible", false));
      this.addSetting(renderBlockOutline = new ButtonSetting("Render block outline", true));
      this.addSetting(sendAnimations = new ButtonSetting("Send animations", true));
      this.addSetting(silentSwing = new ButtonSetting("Silent swing", false));
   }

   static void updateSwapMode(PlayerMotion var0) {
      if (currentBreakMode == BedAuraBreakMode.Swap) {
         if (rotateTick != 4) {
            if (rotateTick == 5) {
               rotateTick = -1;
               if (KeystrokesMod.debugMode) {
                  ClientUtils.sendDebugMessage(ModuleManager.bedAura, "&7reset rotate tick &7(from &b5&7)");
               }

               if (ModuleManager.isEnabled(ModuleManager.killAura)) {
                  KillAura.pendingForceAttack = true;
               }

               if (targetBlock != null) {
                  if (KeystrokesMod.debugMode) {
                     ClientUtils.sendDebugMessage(
                        ModuleManager.bedAura, "&7stop break: &d" + targetBlock.getX() + " " + targetBlock.getY() + " " + targetBlock.getZ()
                     );
                  }

                  stopBreakingBlock(targetBlock);
               }
            }
         } else {
            rotateTick = -1;
            if (KeystrokesMod.debugMode) {
               ClientUtils.sendDebugMessage(ModuleManager.bedAura, "&7reset rotate tick &7(from &b4&)");
            }

            if (ModuleManager.isEnabled(ModuleManager.killAura)) {
               KillAura.pendingForceAttack = true;
            }

            if (targetBlock != null) {
               if (!BlockUtils.isBlockAt(targetBlock, Blocks.bed)) {
                  if (KeystrokesMod.debugMode) {
                     ClientUtils.sendDebugMessage(
                        ModuleManager.bedAura, "&7start break: &d" + targetBlock.getX() + " " + targetBlock.getY() + " " + targetBlock.getZ()
                     );
                  }

                  startBreakingBlock(targetBlock);
               } else {
                  startQuickBreak(targetBlock, PlayerUtils.getMiningFatigueLevel() != 0 ? 17 : 4);
               }
            }
         }
      }
   }

   @SubscribeEvent
   public void onMouseInput(MouseEvent var1) {
      if (var1.button == 1 && var1.buttonstate && ClientUtils.isInGame() && mc.currentScreen == null) {
         if (currentBreakMode == BedAuraBreakMode.Legit && targetBlock != null) {
            var1.setCanceled(true);
            if (KeystrokesMod.debugMode) {
               ClientUtils.sendDebugMessage(ModuleManager.bedAura, "&7cancelled right click while bed nuking");
            }
         }
      }
   }

   public static void abortBreakingBlock(BlockPos var0) {
      mc.theWorld.sendBlockBreakProgress(mc.thePlayer.getEntityId(), var0, -1);
      if (!mc.thePlayer.capabilities.isCreativeMode) {
         if (KeystrokesMod.debugMode) {
            ClientUtils.sendDebugMessage(ModuleManager.bedAura, "&7abort breaking block at &d" + var0.getX() + " " + var0.getY() + " " + var0.getZ());
         }

         sendingInternalDig = true;
         PacketUtils.sendPacket(new C07PacketPlayerDigging(lastDigAction = Action.ABORT_DESTROY_BLOCK, var0, EnumFacing.DOWN));
         sendingInternalDig = false;
      }
   }

   public static boolean allowHeldItemChangePacket(C09PacketHeldItemChange var0) {
      return true;
   }

   static float applyIgnoreSlowMultiplier(Block var0, float var1) {
      if (ignoreSlow.getValue()) {
         double var2 = 1.0;
         if (PlayerUtils.getMiningFatigueLevel() <= 0) {
            if (var0 == Blocks.obsidian && var1 == 0.012F) {
               var2 = 0.999;
            }
         } else if (var0 != Blocks.end_stone) {
            if (var0 != Blocks.hardened_clay && var0 != Blocks.stained_hardened_clay) {
               if ((var0 == Blocks.planks || var0 == Blocks.log || var0 == Blocks.log2) && var1 == 0.06666667F) {
                  var2 = 0.6;
               }
            } else if (var1 == 0.10666667F) {
               var2 = 0.3;
            }
         } else if (var1 == 0.044444446F) {
            var2 = 0.4;
         }

         if (var2 != 1.0) {
            var1 = (float)(var1 * var2);
            if (KeystrokesMod.debugMode) {
               ClientUtils.sendDebugMessage(ModuleManager.bedAura, "&7applying slow multiplier &b" + var2);
            }
         }
      }

      return var1;
   }

   @SubscribeEvent
   public void onRenderWorldLast(RenderWorldLastEvent var1) {
      if (renderBlockOutline.getValue() && targetBlock != null && ClientUtils.isInGame()) {
         float var2 = !targetIsBed || ModuleManager.isEnabled(ModuleManager.bedEsp) && BedESP.renderFullBlock.getValue() ? 1.0F : 0.5625F;
         RenderUtils.drawBlockBoxAtPosWithHeight(targetBlock, var2, HUD.themeColor.getRGB(0.0), true, false);
      }
   }

   static void setTargetBlock(BlockPos var0) {
      targetBlock = var0;
      targetIsBed = BlockUtils.getBlock(var0) == Blocks.bed;
      switch (EnumBedAuraModeSwitchMap.switchMap[currentBreakMode.ordinal()]) {
         case 2:
            rotateTick = 0;
            if (KeystrokesMod.debugMode) {
               ClientUtils.sendDebugMessage(ModuleManager.bedAura, "&7setting instant rotate tick to &b" + rotateTick + " &7(mine)");
            }
            break;
         case 3:
            rotateTick = 0;
            if (KeystrokesMod.debugMode) {
               ClientUtils.sendDebugMessage(ModuleManager.bedAura, "&7setting swap rotate tick to &b" + rotateTick + " &7(mine)");
            }
      }
   }

   public static boolean shouldCancelVelocity(S12PacketEntityVelocity var0) {
      return cancelKnockback.getValue() && targetBlock != null;
   }

   static void restorePreviousSlot() {
      if (previousSlot != -1) {
         if (KeystrokesMod.debugMode) {
            ClientUtils.sendDebugMessage(ModuleManager.bedAura, "&7swapping back to slot &b" + previousSlot);
         }

         switchHeldSlot(previousSlot);
         previousSlot = -1;
      }
   }
}
