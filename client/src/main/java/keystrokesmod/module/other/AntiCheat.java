package keystrokesmod.module.other;

import java.util.HashMap;
import java.util.HashSet;
import java.util.UUID;
import keystrokesmod.enums.AntiCheatCheck;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.module.setting.TextSetting;
import keystrokesmod.module.world.AntiBot;
import keystrokesmod.unnamed.AntiCheatPlayerData;
import keystrokesmod.unnamed.BlockUtils;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.HypixelUtils;
import keystrokesmod.unnamed.ItemUtils;
import keystrokesmod.unnamed.ModuleManager;
import keystrokesmod.unnamed.PlayerMotion;
import keystrokesmod.unnamed.PlayerUtils;
import keystrokesmod.unnamed.ReflectionManager;
import keystrokesmod.unnamed.ScriptManager;
import net.minecraft.block.Block;
import net.minecraft.block.BlockAir;
import net.minecraft.block.BlockBed;
import net.minecraft.block.BlockLadder;
import net.minecraft.block.BlockLeaves;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.event.ClickEvent;
import net.minecraft.event.HoverEvent;
import net.minecraft.event.HoverEvent.Action;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S22PacketMultiBlockChange;
import net.minecraft.network.play.server.S23PacketBlockChange;
import net.minecraft.network.play.server.S25PacketBlockBreakAnim;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.Vec3;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class AntiCheat extends Module {
   public static ButtonSetting shouldPing;
   public static TextSetting description;
   public static HashMap<UUID, HashMap<AntiCheatCheck, Long>> flagTimes = new HashMap<>();
   public static HashSet<String> reportedPlayers = new HashSet<>();
   public static long lastPingTime;
   public static ButtonSetting ignoreTeammates;
   public static TextSetting detectedCheatsHeader;
   public static HashMap<BlockPos, S25PacketBlockBreakAnim> blockBreakAnims = new HashMap<>();
   public static TextSetting experimentalHeader;
   public static ButtonSetting addCheatersAsEnemy;
   public static ButtonSetting showFlagDetails;
   public static HashMap<UUID, S25PacketBlockBreakAnim> playerBreakAnims = new HashMap<>();
   public static SliderSetting flagInterval;
   public static String pendingReportName;
   public static ButtonSetting autoReport;
   public static ButtonSetting showDebug;
   public static HashMap<UUID, AntiCheatPlayerData> playerTrackers = new HashMap<>();

   public static HashMap getPlayerBreakAnims() {
      return playerBreakAnims;
   }

   public static boolean isIgnoredPlayer(EntityPlayer var0) {
      return var0 == mc.thePlayer || var0.deathTime != 0 || AntiBot.isBotEntity(var0);
   }

   public static void checkPlayer(EntityPlayer var0, AntiCheatPlayerData var1) {
      int var2 = var0.ticksExisted;
      if (AntiCheatCheck.AimAssist.enabled()
         && var0.rotationPitch > -80.0F
         && var0.rotationPitch < 80.0F
         && var1.yawChangeTicks >= 25
         && var2 - var1.lastPitchChangeTick >= 25) {
         flagCheat(var0, AntiCheatCheck.AimAssist, "&b" + var1.yawChangeTicks + " " + (var2 - var1.lastPitchChangeTick));
      } else {
         if (AntiCheatCheck.AutoClicker.enabled()
            && !PlayerUtils.cannotEditBlocks()
            && var1.instantSwingTicks >= 10
            && mc.thePlayer.getDistanceSqToEntity(var0) < 700.0) {
            ItemStack var3 = var0.getHeldItem();
            if (var3 == null || var3.getItem() != Items.fishing_rod) {
               flagCheat(var0, AntiCheatCheck.AutoClicker, "&b" + var1.instantSwingTicks);
               return;
            }
         }

         if (AntiCheatCheck.AutoBlock.enabled() && var1.swingBlockTicks >= 15) {
            flagCheat(var0, AntiCheatCheck.AutoBlock, "&b" + var1.swingBlockTicks);
         } else if (AntiCheatCheck.LegitScaffold.enabled() && var1.legitScaffoldTicks >= 3) {
            flagCheat(var0, AntiCheatCheck.LegitScaffold, "&b" + var1.legitScaffoldTicks);
         } else {
            if (AntiCheatCheck.NoFall.enabled() && HypixelUtils.getDuelState() != 1 && HypixelUtils.getSkywarsState() < 3) {
               if (var1.idleTicks == 10 && var1.blockBelow == Blocks.air) {
                  var1.fallStartPos = new Vec3(var0.posX, var0.posY, var0.posZ);
               }

               if (var1.fallStartPos != null) {
                  if (var0.hurtTime == 0) {
                     if (var1.previousAirTicks > 0
                        && var1.previousAirTicks < 6
                        && var1.blockBelow != Blocks.air
                        && !ItemUtils.isItem(var0.getHeldItem(), Item.getItemFromBlock(Blocks.ladder))) {
                        double var11 = var0.posX - var1.fallStartPos.xCoord;
                        double var5 = var0.posZ - var1.fallStartPos.zCoord;
                        double var7 = var11 * var11 + var5 * var5;
                        double var9 = var0.posY - var1.fallStartPos.yCoord;
                        var1.fallStartPos = null;
                        if (var7 < 144.0 && var9 <= -4.0) {
                           flagCheat(var0, AntiCheatCheck.NoFall, "&b" + var9 + "m");
                           return;
                        }
                     }
                  } else {
                     var1.fallStartPos = null;
                  }
               }
            }

            if (AntiCheatCheck.NoSlow.enabled() && var1.sprintUseItemTicks >= 11 && var1.horizontalSpeed >= 0.08 && var2 - var1.itemUseEndTick >= 35) {
               flagCheat(var0, AntiCheatCheck.NoSlow, "&b" + var1.sprintUseItemTicks + " " + (var2 - var1.itemUseEndTick));
            } else {
               if (AntiCheatCheck.Scaffold.enabled()
                  && var0.isSwingInProgress
                  && var0.rotationPitch >= 65.0F
                  && ItemUtils.isBlockItem(var0.getHeldItem())
                  && var1.movingTicks >= 20
                  && var2 - var1.lastSneakTick >= 30
                  && var2 - var1.lastVerticalMoveTick >= 20) {
                  boolean var12 = true;
                  BlockPos var4 = var0.getPosition().down(2);

                  for (int var13 = 0; var13 < 4; var13++) {
                     if (!(BlockUtils.getBlock(var4) instanceof BlockAir)) {
                        var12 = false;
                        break;
                     }

                     var4 = var4.down();
                  }

                  if (var12) {
                     flagCheat(var0, AntiCheatCheck.Scaffold, "&b" + (var2 - var1.lastSneakTick));
                     return;
                  }
               }

               if (AntiCheatCheck.Protocol.enabled() && Math.abs(var0.rotationPitch) >= 92.0F) {
                  flagCheat(var0, AntiCheatCheck.Protocol, "&bp:" + var0.rotationPitch);
               }
            }
         }
      }
   }

   public AntiCheat() {
      super("AntiCheat", Category.other, 0);
      this.addSetting(description = new TextSetting("Tries to detect cheaters."));
      this.addSetting(flagInterval = new SliderSetting("Flag interval", " seconds", 5.0, 0.0, 60.0, 1.0));
      this.addSetting(addCheatersAsEnemy = new ButtonSetting("Add cheaters as enemy", false));
      this.addSetting(autoReport = new ButtonSetting("Auto report", false));
      this.addSetting(ignoreTeammates = new ButtonSetting("Ignore teammates", false));
      this.addSetting(shouldPing = new ButtonSetting("Should ping", false));
      this.addSetting(detectedCheatsHeader = new TextSetting("Detected cheats"));
      boolean var1 = false;

      for (AntiCheatCheck var5 : AntiCheatCheck.getValues()) {
         if (var5 != AntiCheatCheck.BedNuker) {
            if (!var1 && var5.experimental) {
               var1 = true;
               this.addSetting(experimentalHeader = new TextSetting("Experimental"));
            }

            this.addSetting(var5.setButton(new ButtonSetting(var5.displayName, true)));
         }
      }
   }

   @SubscribeEvent
   public void onEntityJoinWorld(EntityJoinWorldEvent var1) {
      if (var1.entity == mc.thePlayer) {
         this.onDisable();
      }
   }

   @Override
   public void onDisable() {
      playerTrackers.clear();
      flagTimes.clear();
      playerBreakAnims.clear();
      blockBreakAnims.clear();
      reportedPlayers.clear();
      pendingReportName = null;
      lastPingTime = 0L;
   }

   public static void updatePlayers(PlayerMotion var0) {
      if (!mc.isSingleplayer()) {
         if (pendingReportName != null) {
            ClientUtils.sendChatMessage("/report " + pendingReportName + " cheating");
            pendingReportName = null;
         }

         if (showDebug != null && showDebug.getValue()) {
            for (EntityPlayer var2 : mc.theWorld.playerEntities) {
               if (!isIgnoredPlayer(var2)) {
                  int var3 = var2.ticksExisted;
                  String var4 = "&7tick: &d"
                     + var3
                     + "\n&7yaw: &d"
                     + var2.rotationYaw
                     + "\n&7yaw diff: &d"
                     + Math.abs(var2.rotationYaw - var2.prevRotationYaw)
                     + "\n&7yaw head: &d"
                     + var2.rotationYawHead
                     + "\n&7pitch: &d"
                     + var2.rotationPitch
                     + "\n&7hurt time: &d"
                     + var2.hurtTime
                     + "\n&7swing int: &d"
                     + var2.swingProgressInt
                     + "\n&7swinging: &d"
                     + var2.isSwingInProgress
                     + "\n&7using item: &d"
                     + var2.isUsingItem()
                     + "\n&7item: &d"
                     + (var2.getHeldItem() == null ? "null" : var2.getHeldItem().getItem().getRegistryName().replace("minecraft:", ""))
                     + "\n&7eating: &d"
                     + var2.isEating()
                     + "\n&7sprint: &d"
                     + var2.isSprinting()
                     + "\n&7sneak: &d"
                     + var2.isSneaking();
                  AntiCheatPlayerData var5 = playerTrackers.get(var2.getUniqueID());
                  if (var5 != null) {
                     var4 = var4
                        + "\n\n&7motionX: &d"
                        + var5.deltaXHistory[0]
                        + "\n&7motionY: &d"
                        + var5.deltaYHistory[0]
                        + "\n&7motionZ: &d"
                        + var5.deltaZHistory[0]
                        + "\n&7lastDeltaYTick: &d"
                        + var5.lastVerticalMoveTick
                        + " "
                        + (var3 - var5.lastVerticalMoveTick)
                        + "\n&7lastDeltaPitchTick: &d"
                        + var5.lastPitchChangeTick
                        + " "
                        + (var3 - var5.lastPitchChangeTick)
                        + "\n&7lastSneakTick: &d"
                        + var5.lastSneakTick
                        + " "
                        + (var3 - var5.lastSneakTick)
                        + "\n&7lastStopUsingTick: &d"
                        + var5.itemUseEndTick
                        + " "
                        + (var3 - var5.itemUseEndTick)
                        + "\n&7swingingAndBlocking: &d"
                        + var5.swingBlockTicks
                        + "\n&7usingAndSprinting: &d"
                        + var5.sprintUseItemTicks
                        + "\n&7sprintingAndSneaking: &d"
                        + var5.sprintSneakTicks
                        + "\n&7consecutiveDeltaYaw: &d"
                        + var5.yawChangeTicks
                        + "\n&7consecutivePerfectSneak: &d"
                        + var5.legitScaffoldTicks
                        + "\n&7quickSwingCount: &d"
                        + var5.instantSwingTicks
                        + "\n&7lastBreakAnim: &d"
                        + var5.blockBreakProgress
                        + "\n&7fallingTicks: &d"
                        + var5.airTicks
                        + " "
                        + var5.previousAirTicks;
                  }

                  ChatComponentText var6 = new ChatComponentText(
                     ClientUtils.translateColors("&7[&dR&7]&r " + "&b" + var2.ticksExisted + " &3" + var2.getName())
                  );
                  ChatStyle var7 = new ChatStyle();
                  var7.setChatHoverEvent(new HoverEvent(Action.SHOW_TEXT, new ChatComponentText(ClientUtils.translateColors(var4))));
                  mc.thePlayer.addChatMessage(var6.setChatStyle(var7));
               }
            }
         }

         for (EntityPlayer var9 : mc.theWorld.playerEntities) {
            if (!isIgnoredPlayer(var9)) {
               AntiCheatPlayerData var10 = playerTrackers.get(var9.getUniqueID());
               if (var10 == null) {
                  var10 = new AntiCheatPlayerData();
               }

               var10.updateData(var9);
               checkPlayer(var9, var10);
               var10.updatePreviousState(var9);
               playerTrackers.put(var9.getUniqueID(), var10);
            }
         }
      }
   }

   public static void flagCheat(EntityPlayer var0, AntiCheatCheck var1, String var2) {
      if (!PlayerUtils.isFriendPlayer(var0) && (!ignoreTeammates.getValue() || !PlayerUtils.isSameTeam(var0))) {
         if (addCheatersAsEnemy.getValue()) {
            PlayerUtils.addEnemy(var0.getName());
         }

         long var3 = System.currentTimeMillis();
         if (flagInterval.getValue() > 0.0) {
            HashMap var5 = flagTimes.get(var0.getUniqueID());
            if (var5 == null) {
               var5 = new HashMap();
            } else {
               Long var6 = (Long)var5.get(var1);
               if (var6 != null && ClientUtils.absDiff(var6, var3) <= flagInterval.getValue() * 1000.0) {
                  return;
               }
            }

            var5.put(var1, var3);
            flagTimes.put(var0.getUniqueID(), var5);
         }

         boolean var10 = HypixelUtils.isHypixel();
         String var11 = var0.getName();
         if (var10) {
            if (var11.contains("§") && !var11.contains(" ")) {
               var11 = ClientUtils.stripColorCodes(var0.getDisplayName().getUnformattedText());
            }

            if (autoReport.getValue() && !reportedPlayers.contains(var11) && !PlayerUtils.isInventoryOpen()) {
               pendingReportName = var11;
               reportedPlayers.add(var11);
            }
         }

         String var7 = var0.getDisplayName().getUnformattedText() + " &7detected for &d" + var1.displayName;
         if (!var2.isEmpty() && showFlagDetails != null && showFlagDetails.getValue()) {
            var7 = var7 + " &7(&r" + var2 + "&7)";
         }

         ChatComponentText var8 = new ChatComponentText(ClientUtils.translateColors("&7[&dR&7]&r " + var7));
         if (var10) {
            ChatStyle var9 = new ChatStyle();
            var9.setChatHoverEvent(new HoverEvent(Action.SHOW_TEXT, new ChatComponentText(ClientUtils.translateColors("&7/report &c" + var11 + " &7cheating"))));
            var9.setChatClickEvent(new ClickEvent(net.minecraft.event.ClickEvent.Action.RUN_COMMAND, "/report " + var11 + " cheating"));
            var8.appendSibling(new ChatComponentText(ClientUtils.translateColors(" &7[&cWDR&7]")).setChatStyle(var9));
         }

         mc.thePlayer.addChatMessage(var8);
         if (shouldPing.getValue() && ClientUtils.absDiff(lastPingTime, var3) >= 1500L) {
            ClientUtils.playDefaultPling();
            lastPingTime = var3;
         }

         if (ScriptManager.scriptEventListener != null) {
            ReflectionManager.invokeStaticMethod(ScriptManager.scriptHookClass, "onAntiCheatFlag", void.class, var1.displayName, var0);
         }
      }
   }

   public static HashMap getBlockBreakAnims() {
      return blockBreakAnims;
   }

   public static void onPacketReceive(Packet var0) {
      if (!mc.isSingleplayer()) {
         if (var0 instanceof S25PacketBlockBreakAnim && (AntiCheatCheck.AutoClicker.enabled() || AntiCheatCheck.FastMine.enabled())) {
            S25PacketBlockBreakAnim var1 = (S25PacketBlockBreakAnim)var0;
            Entity var2 = mc.theWorld.getEntityByID(var1.getBreakerId());
            if (var2 instanceof EntityPlayer) {
               AntiCheatPlayerData var3 = playerTrackers.get(var2.getUniqueID());
               if (var3 != null) {
                  var3.handleBlockBreakAnim((EntityPlayer)var2, var1);
               }

               if (showDebug != null && showDebug.getValue()) {
                  ClientUtils.sendMessage(
                     "&7break anim: &3"
                        + var2.getName()
                        + " &7progress: &d"
                        + var1.getProgress()
                        + " &7block: &d"
                        + BlockUtils.getBlock(var1.getPosition()).getRegistryName().replace("minecraft:", "")
                  );
               }
            }
         }

         if (!(var0 instanceof S23PacketBlockChange)) {
            if (var0 instanceof S22PacketMultiBlockChange && AntiCheatCheck.Nuker.enabled()) {
               S22PacketMultiBlockChange var12 = (S22PacketMultiBlockChange)var0;
               if (var12.getChangedBlocks().length != 2) {
                  return;
               }

               if (!(var12.getChangedBlocks()[0].getBlockState().getBlock() instanceof BlockAir)) {
                  return;
               }

               BlockPos var14 = var12.getChangedBlocks()[0].getPos();
               BlockPos var16 = var12.getChangedBlocks()[1].getPos();
               if (BlockUtils.isEitherBlockExposed(var14, var16)) {
                  return;
               }

               EntityPlayer var4 = null;

               for (EntityPlayer var6 : mc.theWorld.playerEntities) {
                  if (var6 == mc.thePlayer
                     && ModuleManager.isEnabled(ModuleManager.bedAura)
                     && (var6.getDistanceSqToCenter(var14) <= 36.0 || var6.getDistanceSqToCenter(var16) <= 36.0)) {
                     break;
                  }

                  if (!isIgnoredPlayer(var6) && (!(var6.getDistanceSqToCenter(var14) > 36.0) || !(var6.getDistanceSqToCenter(var16) > 36.0))) {
                     var4 = var6;
                     break;
                  }
               }

               if (var4 != null) {
                  flagCheat(var4, AntiCheatCheck.BedNuker, "");
               }
            }
         } else {
            S23PacketBlockChange var13 = (S23PacketBlockChange)var0;
            if (var13.getBlockState().getBlock() instanceof BlockAir) {
               BlockPos var15 = var13.getBlockPosition();
               Block var17 = BlockUtils.getBlock(var15);
               if (var17 instanceof BlockAir || var17 instanceof BlockBed || var17 instanceof BlockLeaves || var17 instanceof BlockLadder) {
                  return;
               }

               EntityPlayer var18 = null;
               S25PacketBlockBreakAnim var19 = blockBreakAnims.get(var15);
               if (var19 != null) {
                  Entity var20 = mc.theWorld.getEntityByID(var19.getBreakerId());
                  if (var20 instanceof EntityPlayer) {
                     var18 = (EntityPlayer)var20;
                     if (var19.getProgress() > 4 && var19.getProgress() < 10) {
                        flagCheat(var18, AntiCheatCheck.FastMine, "&b" + var19.getProgress());
                     }
                  }

                  blockBreakAnims.remove(var19);
               }

               if (AntiCheatCheck.Nuker.enabled()) {
                  if (BlockUtils.isBlockExposed(var15)) {
                     return;
                  }

                  if (var18 == null && (!ModuleManager.isEnabled(ModuleManager.bedAura) || !(mc.thePlayer.getDistanceSqToCenter(var15) <= 36.0))) {
                     double var21 = -1.0;

                     for (EntityPlayer var9 : mc.theWorld.playerEntities) {
                        if (!isIgnoredPlayer(var9)) {
                           double var10 = var9.getDistanceSqToCenter(var15);
                           if (var21 == -1.0 || var10 < var21) {
                              var21 = var10;
                              var18 = var9;
                           }
                        }
                     }
                  }

                  if (var18 != null) {
                     flagCheat(var18, AntiCheatCheck.Nuker, "&b" + var17.getRegistryName() + " " + var15.getX() + "," + var15.getY() + "," + var15.getZ());
                  }
               }
            }
         }
      }
   }
}
