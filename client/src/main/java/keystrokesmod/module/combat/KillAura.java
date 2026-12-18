package keystrokesmod.module.combat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import keystrokesmod.enums.KillAuraAutoBlockMode;
import keystrokesmod.enums.KillAuraRotationMode;
import keystrokesmod.enums.KillAuraSortMode;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.movement.NoSlow;
import keystrokesmod.module.player.BedAura;
import keystrokesmod.module.player.Scaffold;
import keystrokesmod.module.render.TargetHUD;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.module.world.AntiBot;
import keystrokesmod.unnamed.AttackTimer;
import keystrokesmod.unnamed.BlockUtils;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.HypixelUtils;
import keystrokesmod.unnamed.ItemUtils;
import keystrokesmod.unnamed.KeystrokesMod;
import keystrokesmod.unnamed.KillAuraSwitchMap;
import keystrokesmod.unnamed.ModuleManager;
import keystrokesmod.unnamed.PacketUtils;
import keystrokesmod.unnamed.PlayerUtils;
import keystrokesmod.unnamed.ReflectionManager;
import keystrokesmod.unnamed.RotationManager;
import keystrokesmod.unnamed.RotationUtils;
import keystrokesmod.unnamed.SmoothTimer;
import net.minecraft.block.Block;
import net.minecraft.client.gui.GuiGameOver;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C02PacketUseEntity;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.client.C09PacketHeldItemChange;
import net.minecraft.network.play.client.C02PacketUseEntity.Action;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.network.play.server.S2FPacketSetSlot;
import net.minecraft.network.play.server.S30PacketWindowItems;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.ClientTickEvent;
import org.lwjgl.input.Mouse;

public class KillAura extends Module {
   public static boolean attacking;
   public static long targetHudStartTime = -1L;
   public static ButtonSetting silentSwingWhileBlocking;
   public static int forceAttackDelay;
   public static ButtonSetting disableInInventory;
   public static boolean pendingForceAttack;
   public static SliderSetting fov;
   public static float lastTargetHealth;
   public static SliderSetting rotationSmoothing;
   public static ButtonSetting hitThroughBlocks;
   public static SliderSetting sortMode;
   public static long lastDamageTime;
   public static SliderSetting rangeAttack;
   public static boolean attackRequested;
   public static boolean targetSwitched;
   public static ButtonSetting manualBlock;
   public static int autoBlockStage = -1;
   public static ButtonSetting weaponOnly;
   public static KillAuraRotationMode activeRotationMode = KillAuraRotationMode.Silent;
   public static List<Packet> queuedPackets = Collections.synchronizedList(new ArrayList<>());
   public static double targetHealthFraction;
   public static AttackTimer attackTimer = new AttackTimer();
   public static int blockPacketCooldown;
   public static HashMap<UUID, Long> targetSwitchTimes = new HashMap<>();
   public static SliderSetting rangeBlock;
   public static double blockRange;
   public static boolean blockKeySent;
   public static SliderSetting rangeSwing;
   public static String lastTargetName = "";
   public static double maxRangeSq;
   public static ButtonSetting requireMouseDown;
   public static boolean blocking;
   public static ButtonSetting aimInvis;
   public static double attackRange;
   public static EntityLivingBase target;
   public static boolean releasingItem;
   public static KillAuraSortMode activeSortMode = KillAuraSortMode.Distance;
   public static SliderSetting aps;
   public static SliderSetting autoblock;
   public static SliderSetting targets;
   public static SmoothTimer targetHudAnimation;
   public static long attackDelayMs;
   public static ButtonSetting ignoreTeammates;
   public static SliderSetting rotationMode;
   public static KillAuraAutoBlockMode activeAutoBlockMode = KillAuraAutoBlockMode.Manual;
   public static EntityLivingBase previousTarget;
   public static ButtonSetting disableWhileBlocking;
   public static ButtonSetting prioritizeEnemies;
   public static SliderSetting switchDelay;
   public static double swingRange;
   public static ButtonSetting disableWhileMining;

   @SubscribeEvent
   public void onMouseEvent(MouseEvent var1) {
      if (var1.button != 0) {
         if (var1.button == 1) {
            if (!var1.buttonstate) {
               blockKeySent = false;
            }

            if (activeAutoBlockMode.usesAutoBlock && ClientUtils.isHoldingSword()) {
               if (target == null && mc.objectMouseOver != null) {
                  if (mc.objectMouseOver.entityHit != null && AntiBot.isBotEntity(mc.objectMouseOver.entityHit)) {
                     return;
                  }

                  BlockPos var2 = mc.objectMouseOver.getBlockPos();
                  if (var2 != null && BlockUtils.isInteractiveBlock(BlockUtils.getBlock(var2))) {
                     return;
                  }
               }

               if (!var1.buttonstate) {
                  if (target == null) {
                     blocking = false;
                  }
               } else {
                  blocking = true;
               }

               var1.setCanceled(true);
            }
         }
      } else if (var1.buttonstate && activeAutoBlockMode.usesAutoBlock && target != null) {
         var1.setCanceled(true);
      }
   }

   public static boolean releaseAutoBlock(boolean var0) {
      if (autoBlockStage == -1) {
         return false;
      }

      stopAutoBlock(autoBlockStage);
      autoBlockStage = -1;
      blocking = var0;
      if (KeystrokesMod.debugMode) {
         ClientUtils.sendDebugMessage(ModuleManager.killAura, "&7fully releasing autoblock");
      }

      return true;
   }

   static boolean isOutOfRange(EntityLivingBase var0) {
      return !PlayerUtils.canSeeEntity(var0, swingRange);
   }

   static void flushQueuedPackets(boolean var0) {
      if (!queuedPackets.isEmpty()) {
         synchronized (queuedPackets) {
            for (Packet var3 : queuedPackets) {
               if (!var0 || !(var3 instanceof C02PacketUseEntity)) {
                  PacketUtils.sendClientPacket(var3);
               }
            }
         }

         queuedPackets.clear();
      }
   }

   @Override
   public void onSettingsChanged() {
      ClientUtils.sortMinMax(rangeAttack, rangeSwing);
      ClientUtils.sortMinMax(rangeSwing, rangeBlock);
      if (attackRange != rangeAttack.getValue()) {
         attackRange = rangeAttack.getValue();
      }

      if (swingRange != rangeSwing.getValue()) {
         swingRange = rangeSwing.getValue();
      }

      if (blockRange != rangeBlock.getValue()) {
         blockRange = rangeBlock.getValue();
      }

      double var1 = Math.max(Math.max(attackRange, swingRange), blockRange);
      maxRangeSq = var1 * var1 + var1 * 3.0;
      activeAutoBlockMode = KillAuraAutoBlockMode.valuesCache[autoblock.getValueInt()];
      activeRotationMode = KillAuraRotationMode.valuesCache[rotationMode.getValueInt()];
      activeSortMode = KillAuraSortMode.cachedValues[sortMode.getValueInt()];
      if (!activeRotationMode.silent || !this.isEnabled() || !ReflectionManager.checkError(this)) {
         ;
      }
   }

   static double getHurtTime(EntityLivingBase var0) {
      return var0.hurtTime;
   }

   static boolean canAutoBlock(boolean var0) {
      return Scaffold.canUseKillAura() && BedAura.shouldAllowKillAura(var0);
   }

   @SubscribeEvent
   public void onClientTick(ClientTickEvent var1) {
      if (activeAutoBlockMode.cancelsPackets && autoBlockStage != -1 && (mc.theWorld == null || mc.currentScreen instanceof GuiGameOver)) {
         autoBlockStage = -1;
         queuedPackets.clear();
      }
   }

   public static void updateKillAura() {
      findTarget();
      EntityLivingBase var0 = target;
      boolean var1 = true;
      if (forceAttackDelay > 0) {
         forceAttackDelay--;
         if (forceAttackDelay == 0 && HypixelUtils.isEntityValid(previousTarget) && PacketUtils.canPlaceBlock()) {
            var0 = previousTarget;
            attackRequested = true;
            if (KeystrokesMod.debugMode) {
               ClientUtils.sendDebugMessage(ModuleManager.killAura, "&7force attacking after cancel ticks");
            }
         }
      }

      if (blockPacketCooldown > 0) {
         blockPacketCooldown--;
      }

      if (HypixelUtils.isEntityValid(var0)) {
         if (!disableInInventory.getValue() || !PacketUtils.closeWindowSent && !PlayerUtils.isInventoryOpen()) {
            if (disableWhileBlocking.getValue() && mc.thePlayer.isBlocking()) {
               var1 = false;
            }
         } else {
            var1 = false;
         }
      } else {
         var1 = false;
      }

      if (target != null) {
         if (targetSwitched) {
            targetHudAnimation = null;
            targetHudStartTime = System.currentTimeMillis();
         }

         if (activeRotationMode != KillAuraRotationMode.None) {
            if (target != previousTarget) {
               double var2 = RotationUtils.getAbsYawDiffToEntity(target, true);
               if (var2 >= 80.0) {
                  pendingForceAttack = true;
               }
            }

            if (pendingForceAttack) {
               pendingForceAttack = false;
               forceAttackDelay = 1;
            }
         }

         if (activeAutoBlockMode.usesAutoBlock) {
            if (shouldAutoBlock() && PlayerUtils.isHoldingSword()) {
               if (autoBlockStage == 0) {
                  setAutoBlock(false, false);
               }

               label264:
               switch (KillAuraSwitchMap.autoblockSwitchMap[activeAutoBlockMode.ordinal()]) {
                  case 1:
                     if (!canAutoBlock(false)) {
                        if (BedAura.allowAura.getValue()) {
                           var1 = false;
                        }

                        autoBlockStage = -1;
                     } else {
                        switch (autoBlockStage) {
                           case -1:
                           case 1:
                              if (autoBlockStage == -1 || aps.getValue() >= 10.0) {
                                 attackRequested = true;
                              }

                              autoBlockStage = 0;
                              PlayerUtils.sendFakeSlotChange();
                              if (activeAutoBlockMode == KillAuraAutoBlockMode.Partial) {
                                 blocking = false;
                              }
                              break label264;
                           case 0:
                              setAutoBlock(true, true);
                              autoBlockStage++;
                        }
                     }
                     break;
                  case 2:
                  case 3:
                  case 4:
                     if (!canAutoBlock(false)) {
                        if (BedAura.allowAura.getValue()) {
                           var1 = false;
                        }

                        autoBlockStage = -1;
                     } else {
                        switch (autoBlockStage) {
                           case -1:
                           case 1:
                              if (autoBlockStage == 1 || PacketUtils.lastAction == 1) {
                                 if (activeAutoBlockMode != KillAuraAutoBlockMode.Interact_B) {
                                    setAutoBlock(false, true);
                                    if (activeAutoBlockMode == KillAuraAutoBlockMode.Interact_A) {
                                       blocking = true;
                                    }
                                 } else {
                                    int var8 = PlayerUtils.getRandomHotbarSlot();
                                    PlayerUtils.sendHeldItemChange(var8);
                                 }
                              }

                              autoBlockStage = 0;
                              var1 = false;
                              break;
                           case 0:
                              if (aps.getValue() >= 10.0) {
                                 attackRequested = true;
                              }

                              if (attackRequested) {
                                 autoBlockStage++;
                                 if (activeAutoBlockMode == KillAuraAutoBlockMode.Interact_B && PacketUtils.lastAction != -1) {
                                    PlayerUtils.sendHeldItemChange(mc.thePlayer.inventory.currentItem);
                                 }
                              }
                        }
                     }
               }
            } else if (autoBlockStage != -1) {
               stopAutoBlock(autoBlockStage);
               autoBlockStage = -1;
               blocking = false;
               var1 = false;
            }
         }
      }

      if (!canAutoBlock(true)) {
         var1 = false;
      }

      if (attackRequested && PacketUtils.canPlaceBlock()) {
         attackRequested = false;
         if (var1) {
            boolean var9 = swingRange == blockRange || PlayerUtils.canSeeEntity(var0, swingRange);
            boolean var3 = var9
               && (attackRange == swingRange || PlayerUtils.canSeeEntity(var0, attackRange))
               && (!rotationSmoothing.isModified() || PlayerUtils.rayTraceEntity(var0, RotationManager.rotationYaw, RotationManager.rotationPitch, attackRange));
            if (var9) {
               if (forceAttackDelay <= 0 && var3) {
                  attacking = true;
                  PlayerUtils.attackEntity(var0, silentSwingWhileBlocking.getValue() && blocking);
                  attacking = false;
               } else {
                  PlayerUtils.swingItem(silentSwingWhileBlocking.getValue() && blocking, false);
               }
            }

            if (shouldAutoBlock() && autoBlockStage == 1 && activeAutoBlockMode.usesInteract) {
               boolean var4 = true;
               if (!ItemUtils.isSword(mc.thePlayer.inventory.getStackInSlot(PacketUtils.currentSlot))) {
                  var4 = false;
               }

               if (var3) {
                  float[] var5 = RotationUtils.getRotationsToEntity(var0);
                  MovingObjectPosition var6 = PlayerUtils.rayTraceEntityFromPlayer(var0, attackRange + 0.2, var5[0], var5[1]);
                  if (var6 != null) {
                     Vec3 var7 = new Vec3(var6.hitVec.xCoord - var0.posX, var6.hitVec.yCoord - var0.posY, var6.hitVec.zCoord - var0.posZ);
                     PacketUtils.sendPacket(new C02PacketUseEntity(var0, var7));
                     PacketUtils.sendPacket(new C02PacketUseEntity(var0, Action.INTERACT));
                  } else {
                     var4 = false;
                     ClientUtils.sendModuleMessage(
                        ModuleManager.killAura, "&cautoblock error, report to dev: " + attackRange + " " + PlayerUtils.canSeeEntity(var0, attackRange + 0.2)
                     );
                  }
               }

               if (var4) {
                  setAutoBlock(true, true);
               }
            }
         }
      }
   }

   static void findTarget() {
      if (!disableInInventory.getValue() || !PacketUtils.closeWindowSent && !PlayerUtils.isInventoryOpen()) {
         if (weaponOnly.getValue() && !ClientUtils.isHoldingWeapon()) {
            setTarget(null);
         } else if (!KeystrokesMod.integrityToken.contains(":ks<t&*")) {
            setTarget(null);
         } else if (requireMouseDown.getValue() && !Mouse.isButtonDown(0)) {
            setTarget(null);
         } else if (disableWhileMining.getValue()
            && Mouse.isButtonDown(0)
            && mc.objectMouseOver != null
            && mc.objectMouseOver.typeOfHit == MovingObjectType.BLOCK) {
            setTarget(null);
         } else if (Scaffold.scaffolding && Scaffold.autoSwap.getValue() && PacketUtils.heldItemSlot != mc.thePlayer.inventory.currentItem) {
            setTarget(null);
         } else {
            boolean var0 = false;
            double var1 = -1.0;
            EntityPlayer var3 = null;
            ArrayList<EntityLivingBase> var4 = new ArrayList<>();
            HashSet var5 = new HashSet();

            for (EntityPlayer var7 : mc.theWorld.playerEntities) {
               if (var7 != mc.thePlayer && var7.deathTime == 0 && (aimInvis.getValue() || !var7.isInvisible()) && !var5.contains(var7.getUniqueID())) {
                  double var8 = mc.thePlayer.getDistanceSqToEntity(var7);
                  if (!(var8 > maxRangeSq) && !PlayerUtils.isFriendPlayer(var7)) {
                     float var10 = (float)fov.getValue();
                     if ((var10 == 360.0F || PlayerUtils.isFacingEntity(var10, var7))
                        && !AntiBot.isPitSpawnPlayer(var7)
                        && !AntiBot.isBotEntity(var7)
                        && (!ignoreTeammates.getValue() || !PlayerUtils.isSameTeam(var7))
                        && (hitThroughBlocks.getValue() || ClientUtils.canSeePlayer(var7))) {
                        var5.add(var7.getUniqueID());
                        if (prioritizeEnemies.getValue()) {
                           if (!PlayerUtils.isEnemyPlayer(var7)) {
                              if (var0) {
                                 continue;
                              }
                           } else if (!var0) {
                              var0 = true;
                              var4.clear();
                           }
                        }

                        if (var1 == -1.0 || var1 > var8) {
                           var1 = var8;
                           var3 = var7;
                        }

                        var4.add(var7);
                     }
                  }
               }
            }

            var4.removeIf(KillAura::isOutOfRange);
            if (!var4.isEmpty()) {
               Comparator var18 = null;
               switch (KillAuraSwitchMap.sortModeSwitchMap[activeSortMode.ordinal()]) {
                  case 1:
                     var18 = Comparator.comparingDouble(KillAura::getDistanceSq);
                     break;
                  case 2:
                     var18 = Comparator.comparingDouble(EntityLivingBase::getHealth);
                     break;
                  case 3:
                     var18 = Comparator.comparingDouble(KillAura::getHurtTime);
                     break;
                  case 4:
                     var18 = Comparator.comparingDouble(KillAura::getTargetAngle);
               }

               var4.sort(var18);
               long var19;
               if (switchDelay.getValue() < 100.0 && forceAttackDelay > 0) {
                  var19 = 100L;
               } else {
                  var19 = (long)switchDelay.getValue();
               }

               long var9 = System.currentTimeMillis();
               long var11 = (long)Math.min(var4.size(), targets.getValue()) * var19;
               EntityLivingBase var13 = null;

               for (EntityLivingBase var15 : var4) {
                  UUID var16 = var15.getUniqueID();
                  Long var17 = targetSwitchTimes.get(var16);
                  if (var17 != null) {
                     if (var17 <= 0L) {
                        if (ClientUtils.absDiff(-var17, var9) >= var11) {
                           targetSwitchTimes.remove(var16);
                        }
                     } else {
                        if (ClientUtils.absDiff(var17, var9) < var19) {
                           var13 = var15;
                           break;
                        }

                        if (var11 == var19) {
                           targetSwitchTimes.remove(var16);
                        } else {
                           targetSwitchTimes.put(var16, -var17);
                        }
                     }
                  }
               }

               if (var13 == null) {
                  for (EntityLivingBase var21 : var4) {
                     Long var22 = targetSwitchTimes.get(var21.getUniqueID());
                     if (var22 == null) {
                        targetSwitchTimes.put(var21.getUniqueID(), var9);
                        var13 = var21;
                        break;
                     }
                  }

                  if (var13 == null && HypixelUtils.isEntityValid(previousTarget)) {
                     var13 = previousTarget;
                  }
               }

               targetSwitched = true;
               setTarget(var13);
            } else if (var3 != null && blockRange > swingRange && PlayerUtils.canSeeEntity(var3, blockRange)) {
               targetSwitched = false;
               setTarget(var3);
            } else {
               setTarget(null);
            }
         }
      } else {
         setTarget(null);
      }
   }

   public static void updateRotation() {
      if (target != null) {
         if (targetSwitched && activeRotationMode == KillAuraRotationMode.Lock_view) {
            float[] var0 = RotationUtils.getRotationsToEntity(target);
            if (rotationSmoothing.isModified()) {
               smoothRotation(var0, RotationManager.lastYaw, RotationManager.lastPitch);
            }

            RotationUtils.setPlayerRotations(var0);
         }

         if (shouldAutoBlock() && !activeAutoBlockMode.usesAutoBlock) {
            switch (KillAuraSwitchMap.autoblockSwitchMap[activeAutoBlockMode.ordinal()]) {
               case 5:
                  setAutoBlock(true, false);
                  break;
               case 6:
                  if (System.currentTimeMillis() - lastDamageTime > 800L) {
                     if (!isRightMouseDown()) {
                        setAutoBlock(false, false);
                     }
                  } else {
                     setAutoBlock(true, false);
                  }
                  break;
               case 7:
                  blocking = true;
            }
         }
      }

      if (activeAutoBlockMode.usesAutoBlock
         && !blockKeySent
         && target == null
         && mc.currentScreen == null
         && mc.objectMouseOver != null
         && ClientUtils.isHoldingSword()
         && isRightMouseDown()) {
         boolean var2 = mc.objectMouseOver.entityHit != null && AntiBot.isBotEntity(mc.objectMouseOver.entityHit);
         if (!var2) {
            BlockPos var1 = mc.objectMouseOver.getBlockPos();
            if (var1 != null && BlockUtils.isInteractiveBlock(BlockUtils.getBlock(var1))) {
               var2 = true;
            }
         }

         if (var2) {
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindUseItem.getKeyCode(), true);
            KeyBinding.onTick(mc.gameSettings.keyBindUseItem.getKeyCode());
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindUseItem.getKeyCode(), false);
            blockKeySent = true;
         }
      }
   }

   @Override
   public String getInfo() {
      return activeRotationMode != KillAuraRotationMode.None ? rotationMode.getValueString() : fov.getValueString();
   }

   @Override
   public void onDisable() {
      if (activeAutoBlockMode != KillAuraAutoBlockMode.Manual && !isRightMouseDown() && mc.thePlayer.isUsingItem()) {
         setAutoBlock(false, false);
      }

      pendingForceAttack = false;
      blockKeySent = false;
      attacking = false;
      targetSwitched = false;
      attackRequested = false;
      previousTarget = null;
      target = null;
      targetSwitchTimes.clear();
      blockPacketCooldown = 0;
      forceAttackDelay = 0;
      lastDamageTime = 0L;
      attackDelayMs = 0L;
      flushQueuedPackets(true);
   }

   public static boolean shouldCancelWindowItems(S30PacketWindowItems var0) {
      return target != null
         && !PlayerUtils.isInventoryOpen()
         && var0.getItemStacks().length == 45
         && ClientUtils.isHoldingSword()
         && ItemUtils.isSameItem(var0.getItemStacks()[mc.thePlayer.inventory.currentItem + 36], mc.thePlayer.getHeldItem())
         && HypixelUtils.getSkywarsState() > 2;
   }

   public static void stopAutoBlock(int var0) {
      boolean var1 = true;
      if (var0 == 0 && (activeAutoBlockMode.cancelsPackets || activeAutoBlockMode == KillAuraAutoBlockMode.Partial)) {
         var1 = false;
         if (activeAutoBlockMode == KillAuraAutoBlockMode.Interact_B) {
            PlayerUtils.sendHeldItemChange(mc.thePlayer.inventory.currentItem);
         }
      }

      if (var1) {
         setAutoBlock(false, true);
      }
   }

   @Override
   public void onPostDisable() {
      if (blocking && activeAutoBlockMode.usesAutoBlock) {
         stopAutoBlock(autoBlockStage);
      }

      autoBlockStage = -1;
      blocking = false;
   }

   @SubscribeEvent
   public void onEntityJoinWorld(EntityJoinWorldEvent var1) {
      if (var1.entity == mc.thePlayer) {
         setTarget(null);
         queuedPackets.clear();
      }
   }

   static boolean shouldAutoBlock() {
      return !manualBlock.getValue() || Mouse.isButtonDown(1);
   }

   public static void setAutoBlock(boolean var0, boolean var1) {
      if (!var0 && !var1 || ClientUtils.isHoldingSword()) {
         if (!var1) {
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindUseItem.getKeyCode(), var0);
         } else {
            blocking = var0;
            if (!var0) {
               releasingItem = true;
               PacketUtils.sendPacket(
                  new C07PacketPlayerDigging(net.minecraft.network.play.client.C07PacketPlayerDigging.Action.RELEASE_USE_ITEM, BlockPos.ORIGIN, EnumFacing.DOWN)
               );
               releasingItem = false;
            } else {
               PacketUtils.sendPacket(new C08PacketPlayerBlockPlacement(mc.thePlayer.getHeldItem()));
            }
         }
      }
   }

   public static void onVelocityPacket(S12PacketEntityVelocity var0) {
      if (activeAutoBlockMode == KillAuraAutoBlockMode.Damage) {
         if (var0.getMotionY() == -627) {
            if (KeystrokesMod.debugMode) {
               ClientUtils.sendDebugMessage(ModuleManager.killAura, "&7fall damage taken: &d" + var0.getMotionY());
            }
         } else {
            lastDamageTime = System.currentTimeMillis();
            if (KeystrokesMod.debugMode) {
               ClientUtils.sendDebugMessage(ModuleManager.killAura, "&7damage taken by player: &d" + var0.getMotionY());
            }
         }
      }
   }

   public static void applyBlockSlowdown() {
      if (activeAutoBlockMode.usesAutoBlock && blocking) {
         NoSlow.applySlowdown();
      }
   }

   static double getDistanceSq(EntityLivingBase var0) {
      return mc.thePlayer.getDistanceSqToEntity(var0);
   }

   static boolean isRightMouseDown() {
      return Mouse.isButtonDown(1);
   }

   static void setTarget(EntityLivingBase var0) {
      if (var0 == null) {
         targetSwitchTimes.clear();
         if (!activeAutoBlockMode.usesAutoBlock || !Mouse.isButtonDown(1)) {
            blocking = false;
         }

         if (target != null && ClientUtils.isHoldingSword()) {
            if (shouldAutoBlock() && activeAutoBlockMode.usesAutoBlock) {
               stopAutoBlock(autoBlockStage);
            }
         } else if (activeAutoBlockMode != KillAuraAutoBlockMode.Manual && !isRightMouseDown()) {
            setAutoBlock(false, false);
         }

         autoBlockStage = -1;
      }

      previousTarget = target;
      target = var0;
   }

   public static boolean shouldCancelSetSlot(S2FPacketSetSlot var0) {
      return target != null
         && !PlayerUtils.isInventoryOpen()
         && mc.thePlayer.inventory.currentItem == var0.func_149173_d() - 36
         && ClientUtils.isHoldingSword()
         && HypixelUtils.getSkywarsState() > 2;
   }

   public static boolean canSendHeldItemChange() {
      if (activeAutoBlockMode.usesAutoBlock && PacketUtils.slotSwapCount > 1 && PacketUtils.heldItemSlot == PacketUtils.previousSlot) {
         if (KeystrokesMod.debugMode) {
            ClientUtils.sendDebugMessage(ModuleManager.killAura, "&7cancelled bad packet - swap " + PacketUtils.heldItemSlot);
         }

         return false;
      } else {
         return true;
      }
   }

   static void smoothRotation(float[] var0, float var1, float var2) {
      float var3 = 7.0F;
      float var4 = 3.0F;
      float var5 = (float)(1.0 - rotationSmoothing.getValue() / 10.0);
      float var6 = var0[0] - var1;
      float var7 = Math.abs(var6);
      float var8 = var0[1] - var2;
      float var9 = Math.abs(var8);
      if (var7 > var3) {
         float var10 = var7 - var3;
         float var11 = var10 * var5;
         var6 = Math.signum(var6) * (var11 + var3);
      }

      if (var9 > var4) {
         float var12 = var9 - var4;
         float var13 = var12 * var5;
         var8 = Math.signum(var8) * (var13 + var4);
      }

      var0[0] = var1 + var6;
      var0[1] = var2 + var8;
   }

   static void updateAttackDelay() {
      attackDelayMs = (long)(1000.0 / aps.getValue() + ClientUtils.randomInt(-4, 4));
   }

   public static boolean allowOutgoingPacket(Packet var0) {
      if (!(var0 instanceof C09PacketHeldItemChange)) {
         if (!(var0 instanceof C08PacketPlayerBlockPlacement)) {
            if (!(var0 instanceof C07PacketPlayerDigging)) {
               if (var0 instanceof C02PacketUseEntity) {
                  C02PacketUseEntity var1 = (C02PacketUseEntity)var0;
                  if (activeAutoBlockMode.usesAutoBlock && target != null) {
                     if (var1.getAction() != Action.ATTACK) {
                        if (!activeAutoBlockMode.usesInteract) {
                           blockPacketCooldown = 1;
                           if (KeystrokesMod.debugMode) {
                              ClientUtils.sendDebugMessage(ModuleManager.killAura, "&7cancelled bad packet - interact");
                           }

                           return false;
                        }
                     } else if (!attacking) {
                        if (KeystrokesMod.debugMode) {
                           ClientUtils.sendDebugMessage(ModuleManager.killAura, "&7cancelled bad packet - attack");
                        }

                        return false;
                     }
                  }
               }
            } else {
               C07PacketPlayerDigging var3 = (C07PacketPlayerDigging)var0;
               if (var3.getStatus() == net.minecraft.network.play.client.C07PacketPlayerDigging.Action.RELEASE_USE_ITEM
                  && !releasingItem
                  && activeAutoBlockMode.usesAutoBlock
                  && ClientUtils.isHoldingSword()) {
                  PacketUtils.lastAction = 0;
                  if (KeystrokesMod.debugMode) {
                     ClientUtils.sendDebugMessage(ModuleManager.killAura, "&7cancelled bad packet - release item");
                  }

                  return false;
               }
            }
         } else {
            if (blockPacketCooldown > 0) {
               PacketUtils.lastAction = 3;
               if (KeystrokesMod.debugMode) {
                  ClientUtils.sendDebugMessage(ModuleManager.killAura, "&7cancelled bad packet - block " + blockPacketCooldown);
               }

               return false;
            }

            C08PacketPlayerBlockPlacement var4 = (C08PacketPlayerBlockPlacement)var0;
            if (var4.getPlacedBlockDirection() != 255 && var4.getStack() != null && var4.getStack().getItem() instanceof ItemSword) {
               Block var2 = BlockUtils.getBlock(var4.getPosition());
               if (!BlockUtils.isInteractiveBlock(var2)) {
                  if (KeystrokesMod.debugMode) {
                     ClientUtils.sendDebugMessage(ModuleManager.killAura, "&7cancelled bad packet - block interact");
                  }

                  return false;
               }
            }
         }
      } else if (activeAutoBlockMode.usesAutoBlock && !PlayerUtils.sendingSlotChange) {
         C09PacketHeldItemChange var5 = (C09PacketHeldItemChange)var0;
         if (!ItemUtils.isSword(mc.thePlayer.inventory.getStackInSlot(var5.getSlotId()))) {
            if (isRightMouseDown()) {
               ItemStack var7 = mc.thePlayer.inventory.getStackInSlot(PacketUtils.previousHeldItemSlot);
               if (var7 != null && var7.getItem() instanceof ItemSword) {
                  KeyBinding.setKeyBindState(mc.gameSettings.keyBindUseItem.getKeyCode(), true);
               }
            }
         } else {
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindUseItem.getKeyCode(), false);
            blockPacketCooldown = 1;
         }
      }

      if (activeAutoBlockMode.cancelsPackets) {
         if (autoBlockStage != -1 && var0 instanceof C08PacketPlayerBlockPlacement && var0 != PacketUtils.sendingPacket) {
            C08PacketPlayerBlockPlacement var6 = (C08PacketPlayerBlockPlacement)var0;
            if (!ItemUtils.isSword(var6.getStack())) {
            }
         } else {
            switch (autoBlockStage) {
               case -1:
                  if (var0 instanceof C03PacketPlayer) {
                     flushQueuedPackets(true);
                  }

                  return true;
               case 0:
                  queuedPackets.add(var0);
                  return false;
               case 1:
                  queuedPackets.add(var0);
                  if (var0 instanceof C03PacketPlayer) {
                     flushQueuedPackets(false);
                  }

                  return false;
            }
         }
      }

      return true;
   }

   public KillAura() {
      super("KillAura", Category.combat, 0);
      this.setDelayedDisable(true);
      this.addSetting(aps = new SliderSetting("APS", 16.0, 1.0, 20.0, 0.5));
      this.addSetting(autoblock = new SliderSetting("Autoblock", KillAuraAutoBlockMode.valuesCache, Enum::name, activeAutoBlockMode.ordinal()));
      this.addSetting(fov = new SliderSetting("FOV", 360.0, 30.0, 360.0, 4.0));
      this.addSetting(rangeAttack = new SliderSetting("Range (attack)", 4.5, 3.0, 10.0, 0.1));
      this.addSetting(rangeSwing = new SliderSetting("Range (swing)", 4.5, 3.0, 10.0, 0.1));
      this.addSetting(rangeBlock = new SliderSetting("Range (block)", 4.5, 3.0, 10.0, 0.1));
      this.addSetting(rotationMode = new SliderSetting("Rotation mode", KillAuraRotationMode.valuesCache, Enum::name, activeRotationMode.ordinal()));
      this.addSetting(rotationSmoothing = new SliderSetting("Rotation smoothing", 0.0, 0.0, 9.0, 0.1));
      this.addSetting(sortMode = new SliderSetting("Sort mode", KillAuraSortMode.cachedValues, Enum::name, activeSortMode.ordinal()));
      this.addSetting(switchDelay = new SliderSetting("Switch delay", "ms", 150.0, 50.0, 1000.0, 50.0));
      this.addSetting(targets = new SliderSetting("Targets", 3.0, 1.0, 10.0, 1.0));
      this.addSetting(aimInvis = new ButtonSetting("Aim invis", true));
      this.addSetting(disableInInventory = new ButtonSetting("Disable in inventory", true));
      this.addSetting(disableWhileBlocking = new ButtonSetting("Disable while blocking", false));
      this.addSetting(disableWhileMining = new ButtonSetting("Disable while mining", false));
      this.addSetting(hitThroughBlocks = new ButtonSetting("Hit through blocks", true));
      this.addSetting(ignoreTeammates = new ButtonSetting("Ignore teammates", false));
      this.addSetting(manualBlock = new ButtonSetting("Manual block", true));
      this.addSetting(prioritizeEnemies = new ButtonSetting("Prioritize enemies", false));
      this.addSetting(requireMouseDown = new ButtonSetting("Require mouse down", false));
      this.addSetting(silentSwingWhileBlocking = new ButtonSetting("Silent swing while blocking", false));
      this.addSetting(weaponOnly = new ButtonSetting("Weapon only", false));
   }

   public static void renderTargetHud() {
      if (ModuleManager.isEnabled(ModuleManager.killAura)
         && aps.getValue() > 0.0
         && (attackTimer.hasElapsed(attackDelayMs) || previousTarget == null && target != null)) {
         attackTimer.reset();
         updateAttackDelay();
         if (target != null) {
            attackRequested = true;
         }
      }

      if (ModuleManager.isEnabled(ModuleManager.targetHud) && targetHudStartTime != -1L) {
         long var0 = System.currentTimeMillis() - targetHudStartTime;
         if (var0 >= 650L) {
            targetHudAnimation = null;
            targetHudStartTime = -1L;
            return;
         }

         if (var0 >= 250L && targetHudAnimation == null) {
            (targetHudAnimation = new SmoothTimer(400.0F)).reset();
         }

         if (!PlayerUtils.canRenderHud()) {
            return;
         }

         double var2;
         if (target == null) {
            var2 = targetHealthFraction;
         } else {
            lastTargetName = target.getDisplayName().getUnformattedText();
            lastTargetHealth = !HypixelUtils.isEntityValid(target) ? 0.0F : target.getHealth();
            targetHealthFraction = var2 = Math.min(lastTargetHealth / target.getMaxHealth(), 1.0F);
         }

         String var4 = ClientUtils.formatHealthColored(var2, lastTargetHealth);
         TargetHUD.renderTargetHud(targetHudAnimation, lastTargetName + " " + var4, var2);
      }
   }

   static double getTargetAngle(EntityLivingBase var0) {
      return RotationUtils.getAbsYawDiffToEntity(var0, false);
   }

   public static float[] getTargetRotations(float var0, float var1) {
      if (target != null && targetSwitched) {
         float[] var2 = RotationUtils.getRotationsToEntity(target);
         if (rotationSmoothing.isModified()) {
            smoothRotation(var2, var0, var1);
         }

         return RotationUtils.applyMouseGcd(var2[0], var2[1], var0, var1);
      } else {
         return null;
      }
   }

   @Override
   public void onEnable() {
      targetHudAnimation = null;
      targetHudStartTime = -1L;
   }
}
