package keystrokesmod.module.other;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.player.NoRotate;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.TextSetting;
import keystrokesmod.unnamed.BlockUtils;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.ItemUtils;
import keystrokesmod.unnamed.MathHelper;
import keystrokesmod.unnamed.PacketActionSwitchMaps;
import keystrokesmod.unnamed.PlayerUtils;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockSlab;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.BlockTrapDoor;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C00PacketKeepAlive;
import net.minecraft.network.play.client.C01PacketChatMessage;
import net.minecraft.network.play.client.C02PacketUseEntity;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.client.C09PacketHeldItemChange;
import net.minecraft.network.play.client.C0APacketAnimation;
import net.minecraft.network.play.client.C0BPacketEntityAction;
import net.minecraft.network.play.client.C0DPacketCloseWindow;
import net.minecraft.network.play.client.C0EPacketClickWindow;
import net.minecraft.network.play.client.C0FPacketConfirmTransaction;
import net.minecraft.network.play.client.C16PacketClientStatus;
import net.minecraft.network.play.client.C03PacketPlayer.C05PacketPlayerLook;
import net.minecraft.network.play.client.C03PacketPlayer.C06PacketPlayerPosLook;
import net.minecraft.network.play.client.C07PacketPlayerDigging.Action;
import net.minecraft.network.play.client.C16PacketClientStatus.EnumState;
import net.minecraft.network.status.client.C01PacketPing;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.internal.FMLProxyPacket;

public class DebugAC extends Module {
   public static Item heldItem;
   public static ButtonSetting missingStopSprint;
   public static String postPacketMessage;
   public static boolean stoppedDiggingLastTick;
   public static float lastYaw;
   public static int swapCount;
   public static Entity targetEntity;
   public static boolean duplicateAttack;
   public static boolean startedUseItem;
   public static boolean usingItem;
   public static double prevZ;
   public static EnumFacing placeFacing;
   public static boolean missingStopSprintFlag;
   public static boolean openedInventory;
   public static boolean sprinting;
   public static float minPitchDiff;
   public static double minHitVecXZ;
   public static boolean missingSwap;
   public static TextSetting description;
   public static boolean missingInteract;
   public static BlockPos placePos;
   public static double lastX;
   public static boolean missingPlaceOrDig;
   public static long detectionCount;
   public static boolean placeInteractDone;
   public static boolean blocking;
   public static Action lastDigAction;
   public static List<Double> validGroundOffsets;
   public static float lastPitch;
   public static boolean dugBlock;
   public static boolean startDigPending;
   public static EnumFacing lastDigFacing;
   public static List<Double> positivePlaceOffsets;
   public static Vec3 interactHitVec;
   public static double maxHitVecY;
   public static boolean chatSent;
   public static ItemStack heldItemStack;
   public static int slotChangeCount;
   public static float minYawDiff;
   public static boolean attacked;
   public static List<Double> negativePlaceOffsets;
   public static boolean placedBlockItem;
   public static boolean interactAtDone;
   public static boolean interactDone;
   public static int swingCount;
   public static boolean missingSwapOrAbort;
   public static boolean missingSwing;
   public static int[] lastClickData;
   public static boolean usedItem;
   public static float yawDiffUpperBound;
   public static boolean sneaking;
   public static ButtonSetting blink;
   public static boolean regularPlace;
   public static boolean clickedWindowWhileSprinting;
   public static double prevX;
   public static Integer lastHeldSlot;
   public static TextSetting detectedCheatsDescription;
   public static long lastPacketTime;
   public static BlockPos lastDigPos;
   public static boolean stopDigging;
   public static boolean entityActionSent;
   public static double hitVecTolerance;
   public static boolean abortedDigging;
   public static double minHitVecY;
   public static float pitchDiffUpperBound;
   public static long lastPingTime;
   public static double lastZ;
   public static boolean closingWindow;
   public static boolean entityInteracted;
   public static double lastY;
   public static int otherPacketCount;
   public static ButtonSetting shouldPing;
   public static boolean swung;
   public static boolean missingRelease;
   public static double prevY;
   public static boolean missingPlaceBlock;
   public static boolean missingPlace;
   public static long packetGapThreshold;
   public static boolean unexpectedPlace;
   public static boolean startedDigging;
   public static ButtonSetting groundSpoof;
   public static boolean missingStopSneak;
   public static long lastOtherPacketTime;
   public static boolean placedBlock;
   public static EnumFacing startDigFacing;
   public static net.minecraft.network.play.client.C0BPacketEntityAction.Action lastEntityAction;
   public static double maxHitVecXZ;
   public static boolean previousEntityAction;

   public static void checkPacket(Packet var0) {
      if (!mc.isSingleplayer() || var0.getClass().getSimpleName().charAt(0) != 'S') {
         if (var0 instanceof C03PacketPlayer) {
            long var25 = System.currentTimeMillis();
            long var30 = var25 - lastPacketTime;
            if (var30 > 5L) {
               if (postPacketMessage != null) {
                  reportDetection(postPacketMessage);
               }
            } else if (blink.getValue() && !isExempt()) {
               reportDetection("blink " + formatValue(var30) + "ms");
            }

            lastPacketTime = var25;
            C03PacketPlayer var33 = (C03PacketPlayer)var0;
            double var8;
            double var10;
            double var34;
            if (var33.isMoving()) {
               var34 = prevX = lastX;
               var8 = prevY = lastY;
               var10 = prevZ = lastZ;
               lastX = var33.getPositionX();
               lastY = var33.getPositionY();
               lastZ = var33.getPositionZ();
               if (groundSpoof.getValue()) {
                  if (var33.isOnGround()) {
                     boolean var12 = validGroundOffsets.contains(lastY % 1.0);
                     if (!var12) {
                        reportDetection("ground spoof, expected " + formatValue(var12) + " with " + formatValue(lastY));
                     }
                  } else if (!mc.thePlayer.capabilities.isFlying && !isExempt()) {
                     IBlockState var35 = BlockUtils.getBlockState(BlockUtils.getPlayerBlockPosBelow(0.5));
                     Block var13 = var35.getBlock();
                     if (!(var13 instanceof BlockStairs) && !(var13 instanceof BlockSlab)) {
                        IBlockState var14 = BlockUtils.getBlockState(BlockUtils.getPlayerBlockPosBelow(1.0));
                        var13 = var14.getBlock();
                        if (!(var13 instanceof BlockStairs) && !(var13 instanceof BlockSlab)) {
                           var13 = null;
                        }
                     }

                     if (var13 == null) {
                        boolean var44 = validGroundOffsets.contains(lastY % 1.0);
                        if (var44) {
                           reportDetection("ground spoof, expected " + formatValue(var44) + " with " + formatValue(lastY));
                        }
                     }
                  }
               }
            } else {
               var34 = lastX;
               var8 = lastY;
               var10 = lastZ;
            }

            if (var33.getRotating()) {
               float var36 = var33.getYaw();
               float var40 = var33.getPitch();
               float var45 = var36 - lastYaw;
               float var15 = var40 - lastPitch;
               float var16 = Math.abs(var45);
               float var17 = Math.abs(var15);
               if (!isExempt()) {
                  if (var16 > 0.0F) {
                     if (var16 < yawDiffUpperBound && var16 > minYawDiff) {
                        reportDetection("too small yaw diff " + formatValue(var45));
                     }

                     if (var45 % 10.0F == 0.0F) {
                        reportDetection("very robotic yaw diff " + formatValue(var45));
                     } else if (var16 > 10.0F && var45 % 1.0F == 0.0F) {
                        reportDetection("robotic yaw diff " + formatValue(var45));
                     }

                     if (var16 > 400.0F) {
                        reportDetection("unlikely fast yaw diff " + formatValue(var45));
                     }
                  }

                  if (var17 > 0.0F) {
                     if (var17 < pitchDiffUpperBound && var17 > minPitchDiff) {
                        reportDetection("too small pitch diff " + formatValue(var15));
                     }

                     if (var17 != 180.0F && var15 % 1.0F == 0.0F) {
                        reportDetection("robotic pitch diff " + formatValue(var15));
                     }

                     if (var17 > 155.0F) {
                        reportDetection("unlikely fast pitch diff " + formatValue(var15));
                     }
                  }
               }

               lastYaw = var36;
               lastPitch = var40;
               if (lastPitch > 90.0F || lastPitch < -90.0F) {
                  reportDetection("invalid pitch " + formatValue(lastPitch));
               }
            }

            if (missingSwing) {
               reportDetection("missing swing");
            }

            if (missingInteract) {
               reportDetection("missing interact");
            }

            if (missingPlace) {
               reportDetection("missing place");
            }

            if (missingPlaceBlock) {
               reportDetection("missing place 255");
            }

            if (missingPlaceOrDig) {
               reportDetection("missing place or dig");
            }

            if (missingRelease) {
               reportDetection("missing release");
            }

            if (missingSwap) {
               reportDetection("missing swap");
            }

            if (missingSwapOrAbort) {
               reportDetection("missing swap or abort");
            }

            if (missingStopSprintFlag && missingStopSprint.getValue()) {
               reportDetection("missing stop sprint");
            }

            if (missingStopSneak) {
               reportDetection("missing stop sneak");
            }

            if (startedDigging && !swung) {
               reportDetection("start break without swinging");
            }

            if (targetEntity != null && interactAtDone) {
               MovingObjectPosition var37 = PlayerUtils.rayTraceEntities(
                  targetEntity, PlayerUtils.getEffectiveReachDistance() + 0.2, var34, var8, var10, lastYaw, lastPitch
               );
               if (var37 != null && var37.typeOfHit == MovingObjectType.ENTITY) {
                  Vec3 var41 = new Vec3(
                     var37.hitVec.xCoord - var37.entityHit.posX, var37.hitVec.yCoord - var37.entityHit.posY, var37.hitVec.zCoord - var37.entityHit.posZ
                  );
                  if (MathHelper.exceedsThreshold(var41.xCoord, interactHitVec.xCoord, hitVecTolerance)
                     || MathHelper.exceedsThreshold(var41.yCoord, interactHitVec.yCoord, hitVecTolerance)
                     || MathHelper.exceedsThreshold(var41.zCoord, interactHitVec.zCoord, hitVecTolerance)) {
                     reportDetection(
                        "incorrect hit vec "
                           + formatValue(
                              Math.abs(var41.xCoord - interactHitVec.xCoord)
                                 + " "
                                 + Math.abs(var41.yCoord - interactHitVec.yCoord)
                                 + " "
                                 + Math.abs(var41.zCoord - interactHitVec.zCoord)
                           )
                     );
                  }
               } else {
                  reportDetection(
                     "interact unexpected target "
                        + formatValue(var37 == null ? "null" : var37.typeOfHit.name())
                        + " expected "
                        + formatValue(targetEntity.getName())
                  );
               }
            }

            if (placeInteractDone && !placedBlockItem) {
               Object var38 = checkBlockTarget(placePos, placeFacing, var34, var8, var10, lastYaw, lastPitch);
               if (var38 == null) {
                  reportDetection("place interact unexpected target");
               } else if (var38 instanceof BlockPos) {
                  reportDetection("place interact incorrect position");
               } else if (var38 instanceof EnumFacing) {
                  EnumFacing var42 = (EnumFacing)var38;
                  reportDetection(
                     "place interact incorrect facing, expected "
                        + formatValue(placeFacing == null ? "null" : placeFacing.name())
                        + " got "
                        + formatValue(var42.name())
                  );
               }
            }

            if (startDigPending && startedDigging && !PlayerUtils.isCreativeMode()) {
               Object var39 = checkBlockTarget(lastDigPos, startDigFacing, var34, var8, var10, lastYaw, lastPitch);
               if (var39 == null) {
                  reportDetection("start dig unexpected target");
               } else if (var39 instanceof BlockPos) {
                  reportDetection("start dig incorrect position");
               } else if (var39 instanceof EnumFacing) {
                  EnumFacing var43 = (EnumFacing)var39;
                  reportDetection(
                     "start dig incorrect facing, expected "
                        + formatValue(startDigFacing == null ? "null" : startDigFacing.name())
                        + " got "
                        + formatValue(var43.name())
                  );
               }
            }

            if (chatSent && otherPacketCount > 1) {
               reportDetection("impossible chat");
            }

            if (clickedWindowWhileSprinting && sprinting) {
               reportDetection("clicked window while sprinting");
            }

            if (closingWindow) {
               if (swung || entityInteracted || placedBlock || dugBlock || swapCount > 0) {
                  reportDetection("impossible packets while closing window");
                  ClientUtils.sendMessage(swung + " " + entityInteracted + " " + placedBlock + " " + dugBlock + " " + swapCount);
               }

               if (var0 instanceof C05PacketPlayerLook || var0 instanceof C06PacketPlayerPosLook) {
                  reportDetection("rotated while closing window");
               }
            }

            trackStopDigging();
            resetTickFlags();
            updateHeldItem(lastHeldSlot);
         } else {
            if (!(var0 instanceof C0FPacketConfirmTransaction)
               && !(var0 instanceof C00PacketKeepAlive)
               && !(var0 instanceof C01PacketPing)
               && !(var0 instanceof FMLProxyPacket)) {
               otherPacketCount++;
               lastOtherPacketTime = System.currentTimeMillis();
               if (!isExempt()) {
                  long var1 = lastOtherPacketTime - lastPacketTime;
                  if (var1 < packetGapThreshold) {
                     postPacketMessage = "post packet " + formatValue(var1) + "ms " + formatValue(var0.getClass().getSimpleName());
                  }
               }
            }

            if (var0 instanceof C0APacketAnimation) {
               swung = true;
               missingSwing = false;
               swingCount++;
               if (swingCount > 3) {
                  reportDetection("too many swings " + formatValue(swingCount));
               }

               if (blocking) {
                  reportDetection("swing while blocking");
               }

               if (placeInteractDone && !regularPlace && !startedDigging && !PlayerUtils.isCreativeMode()) {
                  reportDetection("swing after regular place");
               }
            } else if (var0 instanceof C0BPacketEntityAction) {
               C0BPacketEntityAction var18 = (C0BPacketEntityAction)var0;
               if (previousEntityAction) {
                  reportDetection("unexpected entity action");
               }

               if (entityActionSent) {
                  previousEntityAction = true;
               }

               switch (PacketActionSwitchMaps.entityActionMap[var18.getAction().ordinal()]) {
                  case 1:
                     if (sprinting) {
                        reportDetection("started sprinting while sprinting");
                     }

                     if (entityActionSent && lastEntityAction == net.minecraft.network.play.client.C0BPacketEntityAction.Action.STOP_SPRINTING) {
                        reportDetection("instant start sprint");
                     }

                     if (usedItem && missingStopSprint.getValue()) {
                        reportDetection("start sprint after using item");
                     }

                     if (sneaking) {
                        missingStopSneak = true;
                     }

                     sprinting = true;
                     break;
                  case 2:
                     if (!sprinting) {
                        reportDetection("stopped sprinting while not sprinting");
                     }

                     if (entityActionSent && lastEntityAction == net.minecraft.network.play.client.C0BPacketEntityAction.Action.START_SPRINTING) {
                        reportDetection("instant stop sprint");
                     }

                     missingStopSprintFlag = false;
                     sprinting = false;
                     break;
                  case 3:
                     if (sneaking) {
                        reportDetection("started sneaking while sneaking");
                     }

                     if (entityActionSent && lastEntityAction == net.minecraft.network.play.client.C0BPacketEntityAction.Action.STOP_SNEAKING) {
                        reportDetection("instant start sneak");
                     }

                     if (sprinting) {
                        reportDetection("started sprinting while sneaking");
                     }

                     sneaking = true;
                     break;
                  case 4:
                     if (!sneaking) {
                        reportDetection("stopped sneaking while sneaking");
                     }

                     if (entityActionSent && lastEntityAction == net.minecraft.network.play.client.C0BPacketEntityAction.Action.START_SNEAKING) {
                        reportDetection("instant stop sneak");
                     }

                     missingStopSneak = false;
                     sneaking = false;
               }

               entityActionSent = true;
               lastEntityAction = var18.getAction();
            } else if (var0 instanceof C0DPacketCloseWindow) {
               if (openedInventory) {
                  reportDetection("closed window too soon");
               }

               if (closingWindow) {
                  reportDetection("duplicate close window");
               }

               closingWindow = true;
               blocking = false;
               usingItem = false;
            } else if (var0 instanceof C0EPacketClickWindow) {
               C0EPacketClickWindow var19 = (C0EPacketClickWindow)var0;
               if (openedInventory) {
                  reportDetection("clicked window too soon");
               }

               clickedWindowWhileSprinting = true;
               if (lastClickData != null) {
                  if (var19.getSlotId() != lastClickData[0]) {
                     if (var19.getMode() != 0 && var19.getMode() != 3 && var19.getMode() != 5 && (var19.getMode() != 1 || var19.getSlotId() < lastClickData[0])
                        )
                      {
                        reportDetection("impossible slot order " + formatValue(lastClickData[0]) + " -> " + formatValue(var19.getSlotId()));
                     }
                  } else if (var19.getUsedButton() == lastClickData[1] && var19.getMode() == lastClickData[2] && var19.getMode() != 0 && var19.getMode() != 3) {
                     reportDetection("duplicate window click mode " + formatValue(var19.getMode()) + " button " + formatValue(var19.getUsedButton()));
                  }
               }

               lastClickData = new int[]{var19.getSlotId(), var19.getUsedButton(), var19.getMode()};
            } else if (var0 instanceof C01PacketChatMessage) {
               if (chatSent) {
                  reportDetection("duplicate chat");
               }

               chatSent = true;
            } else if (var0 instanceof C02PacketUseEntity) {
               C02PacketUseEntity var20 = (C02PacketUseEntity)var0;
               Entity var2 = var20.getEntityFromWorld(mc.theWorld);
               entityInteracted = true;
               if (blocking) {
                  reportDetection("interact while blocking");
               }

               if (placedBlock) {
                  reportDetection("interact after placing");
               }

               if (dugBlock) {
                  reportDetection("interact after digging");
               }

               switch (PacketActionSwitchMaps.useEntityActionMap[var20.getAction().ordinal()]) {
                  case 1:
                     if (duplicateAttack) {
                        reportDetection("unexpected attack");
                     }

                     if (attacked) {
                        duplicateAttack = true;
                        if (targetEntity != var2) {
                           reportDetection("duplicate attack on different target");
                        }
                     }

                     attacked = true;
                     if (!swung) {
                        reportDetection("attack without swing");
                     }

                     targetEntity = var2;
                     break;
                  case 2:
                     if (interactAtDone) {
                        reportDetection("duplicate interact_at");
                     }

                     interactAtDone = true;
                     if (attacked) {
                        if (targetEntity == null) {
                           reportDetection("invalid target on interact_at");
                        } else if (targetEntity != var2) {
                           reportDetection("incorrect target on interact_at");
                        }
                     } else {
                        targetEntity = var2;
                     }

                     interactHitVec = var20.getHitVec();
                     if (targetEntity instanceof EntityPlayer) {
                        if (interactHitVec.yCoord < minHitVecY) {
                           reportDetection("invalid y hit vec " + formatValue(interactHitVec.yCoord));
                        } else if (interactHitVec.yCoord > maxHitVecY) {
                           reportDetection("incorrect y hit vec " + formatValue(interactHitVec.yCoord));
                        }

                        if (interactHitVec.xCoord < minHitVecXZ || interactHitVec.xCoord > maxHitVecXZ) {
                           reportDetection("incorrect x hit vec " + formatValue(interactHitVec.xCoord));
                        }

                        if (interactHitVec.zCoord < minHitVecXZ || interactHitVec.zCoord > maxHitVecXZ) {
                           reportDetection("incorrect z hit vec " + formatValue(interactHitVec.zCoord));
                        }
                     }

                     if (!(targetEntity instanceof EntityArmorStand)) {
                        missingInteract = true;
                     }
                     break;
                  case 3:
                     if (interactDone) {
                        reportDetection("duplicate interact");
                     }

                     interactDone = true;
                     missingInteract = false;
                     if (interactAtDone) {
                        if (targetEntity == null) {
                           reportDetection("invalid target on interact");
                        } else if (targetEntity != var2) {
                           reportDetection("incorrect target on interact");
                        }
                     }

                     if (!interactAtDone) {
                        reportDetection("missing interact_at before interact");
                     }

                     if (heldItemStack != null
                        && heldItem != Items.spawn_egg
                        && !(var2 instanceof EntityItemFrame)
                        && (mc.thePlayer.isSneaking() || !(var2 instanceof EntityVillager) && !(var2 instanceof EntityArmorStand))) {
                        missingPlaceBlock = true;
                     } else {
                        unexpectedPlace = true;
                     }
               }

               if (targetEntity == null) {
                  reportDetection("null target on interact");
               } else if (targetEntity == mc.thePlayer) {
                  reportDetection("interacted with self");
               }
            } else if (var0 instanceof C07PacketPlayerDigging) {
               C07PacketPlayerDigging var21 = (C07PacketPlayerDigging)var0;
               Action var26 = var21.getStatus();
               EnumFacing var3 = var21.getFacing();
               BlockPos var4 = var21.getPosition();
               switch (PacketActionSwitchMaps.diggingActionMap[var26.ordinal()]) {
                  case 1:
                     if (!usingItem && swapCount == 0) {
                        reportDetection("released while not using");
                     }

                     blocking = false;
                     usingItem = false;
                     missingRelease = false;
                     if (var3 != EnumFacing.DOWN) {
                        reportDetection("incorrect facing on release " + formatValue(var3.name()));
                     }

                     if (var4.getX() != 0 || var4.getY() != 0 || var4.getZ() != 0) {
                        reportDetection("incorrect position on release " + formatValue(var4.getX() + " " + var4.getY() + " " + var4.getZ()));
                     }
                     break;
                  case 2:
                     startedDigging = true;
                     startDigFacing = var3;
                     if (lastDigAction == Action.START_DESTROY_BLOCK && !PlayerUtils.isCreativeMode()) {
                     }

                     if (abortedDigging) {
                        if (var3 != lastDigFacing) {
                           reportDetection("incorrect facing on start break, expected " + formatValue(lastDigFacing) + " got " + formatValue(var3));
                        }

                        if (swapCount == 0 && var4.equals(lastDigPos)) {
                           missingSwapOrAbort = true;
                        }
                     }
                     break;
                  case 3:
                     stopDigging = true;
                     if (PlayerUtils.isCreativeMode()) {
                        reportDetection("stop break in creative mode");
                     }

                     if (startedDigging) {
                        reportDetection("instant break");
                     }

                     if (lastDigAction == Action.STOP_DESTROY_BLOCK) {
                        reportDetection("duplicate stop break");
                     } else if (lastDigAction == Action.START_DESTROY_BLOCK && !var4.equals(lastDigPos)) {
                        reportDetection("incorrect last position on stop break " + formatValue(var4.getX() + " " + var4.getY() + " " + var4.getZ()));
                     }

                     Object var5 = checkBlockTarget(var4, var3, lastX, lastY, lastZ, lastYaw, lastPitch);
                     if (var5 == null) {
                        reportDetection("stop dig unexpected target");
                     } else if (var5 instanceof BlockPos) {
                        reportDetection("stop dig incorrect position");
                     }
                     break;
                  case 4:
                     abortedDigging = true;
                     missingSwapOrAbort = false;
                     if (PlayerUtils.isCreativeMode()) {
                     }

                     if (lastDigAction == Action.ABORT_DESTROY_BLOCK) {
                        reportDetection("duplicate abort break");
                     }
               }

               if (var26 != Action.DROP_ITEM && var26 != Action.DROP_ALL_ITEMS) {
                  if (var26.ordinal() <= 2) {
                     missingPlaceOrDig = false;
                     startDigPending = true;
                     lastDigAction = var26;
                     lastDigFacing = var3;
                     lastDigPos = var4;
                     if (PlayerUtils.cannotEditBlocks()) {
                        reportDetection("dig in adventure mode");
                     }
                  }

                  dugBlock = true;
               }
            } else if (var0 instanceof C08PacketPlayerBlockPlacement) {
               C08PacketPlayerBlockPlacement var22 = (C08PacketPlayerBlockPlacement)var0;
               int var27 = var22.getPlacedBlockDirection();
               Item var29 = var22.getStack() == null ? null : var22.getStack().getItem();
               BlockPos var31 = var22.getPosition();
               Vec3 var32 = new Vec3(var22.getPlacedBlockOffsetX(), var22.getPlacedBlockOffsetY(), var22.getPlacedBlockOffsetZ());
               placedBlock = true;
               if (unexpectedPlace) {
                  reportDetection("unexpected place");
               }

               if (missingPlaceBlock && var27 != 255) {
                  reportDetection("expected place was wrong direction");
               }

               if (attacked && (!interactAtDone || !interactDone)) {
                  reportDetection("placed while attacking without interact");
               }

               if (dugBlock && !PlayerUtils.isCreativeMode() && (!startedDigging || var27 != 255)) {
                  reportDetection("placed after dig");
               }

               if (slotChangeCount > 0 && var29 != heldItem && var29 != Items.glass_bottle) {
                  reportDetection(
                     "incorrect item, expected " + formatValue(ItemUtils.getItemName(heldItem)) + " got " + formatValue(ItemUtils.getItemName(var29))
                  );
               }

               if (var27 == 255) {
                  missingPlaceBlock = false;
                  if (startedUseItem) {
                  }

                  startedUseItem = true;
                  if (var29 != null) {
                     EnumAction var6 = var29.getItemUseAction(var22.getStack());
                     if (var6 != EnumAction.NONE) {
                        if (var6 == EnumAction.BLOCK) {
                           if (blocking && !PlayerUtils.isCreativeMode()) {
                              reportDetection("blocked sword while blocked");
                           }

                           blocking = true;
                        }

                        usedItem = true;
                        usingItem = true;
                        if (sprinting && !PlayerUtils.isCreativeMode()) {
                           missingStopSprintFlag = true;
                        }
                     }
                  }

                  if (var29 == null) {
                     reportDetection("invalid item on place " + formatValue(ItemUtils.getItemName(var29)));
                  }

                  if (var31.getX() != -1 || var31.getY() != -1 || var31.getZ() != -1) {
                     reportDetection("invalid position on place " + formatValue(var31.getX() + " " + var31.getY() + " " + var31.getZ()));
                  }

                  if (var32.xCoord != 0.0 || var32.yCoord != 0.0 || var32.zCoord != 0.0) {
                     reportDetection("invalid offset on place " + formatValue(var32.xCoord + " " + var32.yCoord + " " + var32.zCoord));
                  }
               } else if (var27 >= 0 && var27 <= 5) {
                  if (missingPlace && swapCount == 2) {
                  }

                  if (placeInteractDone) {
                     reportDetection("duplicate place interact");
                  }

                  placeInteractDone = true;
                  placePos = var31;
                  placeFacing = EnumFacing.getFront(var27);
                  if (heldItem instanceof ItemBlock) {
                     placedBlockItem = true;
                  }

                  if (placedBlockItem || ItemUtils.isPlaceableItem(heldItem) || BlockUtils.isInteractiveBlock(BlockUtils.getBlock(var31))) {
                     regularPlace = true;
                     if (!stoppedDiggingLastTick && !mc.thePlayer.isSneaking() && !PlayerUtils.cannotEditBlocks()) {
                        missingSwing = true;
                     }
                  } else if (heldItem == null) {
                     unexpectedPlace = true;
                  } else {
                     missingPlaceBlock = true;
                  }

                  if (var31.getY() < 0 || var31.getY() > 255) {
                     reportDetection("invalid position y " + formatValue(var31.getY()));
                  }

                  if (var27 == 4 && !positivePlaceOffsets.contains(var32.xCoord)
                     || var27 == 5 && !negativePlaceOffsets.contains(var32.xCoord)
                     || var32.xCoord < 0.0
                     || var32.xCoord > 1.0) {
                     reportDetection("incorrect offset x " + formatValue(var32.xCoord));
                  }

                  if (var27 == 0 && !positivePlaceOffsets.contains(var32.yCoord)
                     || var27 == 1 && !negativePlaceOffsets.contains(var32.yCoord)
                     || var32.yCoord < 0.0
                     || var32.yCoord > 1.0) {
                     reportDetection("incorrect offset y " + formatValue(var32.yCoord));
                  }

                  if (var27 == 2 && !positivePlaceOffsets.contains(var32.zCoord)
                     || var27 == 3 && !negativePlaceOffsets.contains(var32.zCoord)
                     || var32.zCoord < 0.0
                     || var32.zCoord > 1.0) {
                     reportDetection("incorrect offset z " + formatValue(var32.zCoord));
                  }
               } else {
                  reportDetection("invalid facing " + formatValue(var27));
               }

               missingPlaceOrDig = false;
               missingPlace = false;
            } else if (var0 instanceof C09PacketHeldItemChange) {
               C09PacketHeldItemChange var23 = (C09PacketHeldItemChange)var0;
               int var28 = var23.getSlotId();
               if (var28 < 0 || var28 > 8) {
                  reportDetection("invalid swap slot " + formatValue(var28));
               }

               if (lastHeldSlot != null && var28 == lastHeldSlot) {
                  reportDetection("duplicate swap slot " + formatValue(var28));
               }

               blocking = false;
               usingItem = false;
               missingSwapOrAbort = false;
               missingSwap = false;
               swapCount++;
               slotChangeCount++;
               if (swapCount > 2) {
                  reportDetection("too many swaps " + formatValue(swapCount));
               } else if (swapCount == 2) {
                  if (startedDigging) {
                     missingSwing = true;
                  } else {
                     missingPlaceOrDig = true;
                  }
               }

               if (placedBlock) {
                  reportDetection("swapped to " + formatValue(var28) + " after place");
               }

               updateHeldItem(lastHeldSlot = var28);
            } else if (var0 instanceof C16PacketClientStatus) {
               C16PacketClientStatus var24 = (C16PacketClientStatus)var0;
               if (var24.getStatus() == EnumState.OPEN_INVENTORY_ACHIEVEMENT) {
                  if (openedInventory) {
                     reportDetection("duplicate open inventory");
                  }

                  openedInventory = true;
               }
            }
         }
      }
   }

   static Object checkBlockTarget(BlockPos var0, EnumFacing var1, double var2, double var4, double var6, float var8, float var9) {
      MovingObjectPosition var10 = PlayerUtils.rayTraceBlocks(PlayerUtils.getBlockReachDistance(), var2, var4, var6, var8, var9);
      if (var10 != null && var10.typeOfHit == MovingObjectType.BLOCK) {
         if (BlockUtils.isSameBlockPos(var10.getBlockPos(), var0)) {
            if (var10.sideHit != var1) {
               Block var11 = BlockUtils.getBlock(var0);
               if (!(var11 instanceof BlockDoor) && !(var11 instanceof BlockTrapDoor)) {
                  return var10.sideHit;
               }
            }

            return 0;
         } else {
            return var10.getBlockPos();
         }
      } else {
         return null;
      }
   }

   static void trackStopDigging() {
      stoppedDiggingLastTick = stopDigging;
   }

   static void resetTickFlags() {
      openedInventory = false;
      closingWindow = false;
      clickedWindowWhileSprinting = false;
      entityActionSent = false;
      chatSent = false;
      stopDigging = false;
      abortedDigging = false;
      startedDigging = false;
      startDigPending = false;
      dugBlock = false;
      usedItem = false;
      regularPlace = false;
      placedBlockItem = false;
      placeInteractDone = false;
      startedUseItem = false;
      placedBlock = false;
      interactDone = false;
      interactAtDone = false;
      attacked = false;
      entityInteracted = false;
      swung = false;
      missingStopSneak = false;
      missingStopSprintFlag = false;
      missingSwapOrAbort = false;
      missingSwap = false;
      missingRelease = false;
      missingPlaceOrDig = false;
      missingPlaceBlock = false;
      missingPlace = false;
      missingInteract = false;
      missingSwing = false;
      previousEntityAction = false;
      unexpectedPlace = false;
      duplicateAttack = false;
      swapCount = 0;
      swingCount = 0;
      otherPacketCount = 0;
      lastClickData = null;
      targetEntity = null;
      interactHitVec = null;
      postPacketMessage = null;
   }

   public DebugAC() {
      super("Debug AC", Category.other, 0);
      this.addSetting(description = new TextSetting("Breaks with limbo packets!"));
      this.addSetting(shouldPing = new ButtonSetting("Should ping", false));
      this.addSetting(detectedCheatsDescription = new TextSetting("Detected cheats"));
      this.addSetting(blink = new ButtonSetting("Blink", true));
      this.addSetting(groundSpoof = new ButtonSetting("Ground spoof", true));
      this.addSetting(missingStopSprint = new ButtonSetting("Missing stop sprint", true));
      positivePlaceOffsets = Arrays.stream(
            new Double[]{
               0.0,
               0.0625,
               0.09999999403953552,
               0.25,
               0.28125,
               0.3125,
               0.3499999940395355,
               0.375,
               0.4000000059604645,
               0.4375,
               0.5,
               0.625,
               0.699999988079071,
               0.8125,
               0.875,
               0.9375
            }
         )
         .collect(Collectors.toList());
      negativePlaceOffsets = Arrays.stream(
            new Double[]{
               1.0,
               0.0625,
               0.125,
               0.1875,
               0.30000001192092896,
               0.375,
               0.5,
               0.5625,
               0.6000000238418579,
               0.625,
               0.6499999761581421,
               0.6875,
               0.75,
               0.78125,
               0.800000011920929,
               0.8125,
               0.875,
               0.8999999761581421,
               0.9375
            }
         )
         .collect(Collectors.toList());
      validGroundOffsets = Arrays.stream(new Double[]{0.0, 0.015625, 0.0625, 0.125, 0.25, 0.1875, 0.3125, 0.375, 0.5, 0.5625, 0.625, 0.75, 0.8125, 0.875})
         .collect(Collectors.toList());
      hitVecTolerance = 0.028;
      minHitVecY = -0.10000000149011612;
      maxHitVecY = 1.9;
      minHitVecXZ = -0.4000000134110453;
      maxHitVecXZ = -minHitVecXZ;
      yawDiffUpperBound = 0.009521484F;
      minYawDiff = 1.5E-4F;
      pitchDiffUpperBound = 0.0096001625F;
      minPitchDiff = 1.2E-5F;
      packetGapThreshold = 30L;
   }

   static boolean isExempt() {
      return mc.thePlayer != null && mc.thePlayer.ticksExisted <= 5 || NoRotate.hasRecentSetback(100L);
   }

   static void updateHeldItem(int var0) {
      try {
         heldItemStack = mc.thePlayer.inventory.getStackInSlot(var0);
      } catch (ArrayIndexOutOfBoundsException var2) {
         heldItemStack = null;
      }

      heldItem = heldItemStack == null ? null : heldItemStack.getItem();
   }

   static void reset() {
      resetTickFlags();
      stoppedDiggingLastTick = false;
      sneaking = false;
      sprinting = false;
      blocking = false;
      usingItem = false;
      slotChangeCount = 0;
      lastDigAction = null;
      startDigFacing = null;
      lastDigFacing = null;
      placeFacing = null;
      lastDigPos = null;
      placePos = null;
      lastEntityAction = null;
      updateHeldItem(lastHeldSlot = mc.thePlayer.inventory.currentItem);
   }

   static void reportDetection(String var0) {
      ClientUtils.sendMessage("&7Detected #&b" + ++detectionCount + " &7(t:&b" + mc.thePlayer.ticksExisted + "&7): &d" + var0);
      long var1 = System.currentTimeMillis();
      if (shouldPing.getValue() && ClientUtils.absDiff(lastPingTime, var1) >= 1000L) {
         ClientUtils.playDefaultPling();
         lastPingTime = var1;
      }
   }

   @SubscribeEvent
   public void onEntityJoinWorld(EntityJoinWorldEvent var1) {
      if (var1.entity == mc.thePlayer) {
         reset();
      }
   }

   static String formatValue(Object var0) {
      return "&b" + var0 + "&d";
   }

   @Override
   public void onEnable() {
      detectionCount = 0L;
      reset();
   }
}
