package keystrokesmod.module.other;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.movement.Teleport;
import keystrokesmod.module.player.BedAura;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.KeystrokesMod;
import keystrokesmod.unnamed.PacketUtils;
import keystrokesmod.unnamed.PlayerUtils;
import keystrokesmod.unnamed.RenderUtils;
import keystrokesmod.unnamed.RotationUtils;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.multiplayer.GuiConnecting;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.event.ClickEvent;
import net.minecraft.event.HoverEvent;
import net.minecraft.init.Blocks;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.network.play.client.C09PacketHeldItemChange;
import net.minecraft.network.play.client.C03PacketPlayer.C04PacketPlayerPosition;
import net.minecraft.network.play.client.C07PacketPlayerDigging.Action;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class Test extends Module {
   public static BlockPos targetBlock;
   public static ButtonSetting entityInfo;
   public static ButtonSetting blockBreakTest;
   public static ButtonSetting rejoin;
   public static ButtonSetting antiDcbot;
   public static ButtonSetting printTicks;
   public static ButtonSetting bedwarsLobbyTP;
   public boolean unusedFlag;
   public static long lastKillCountTime;
   public static BlockPos selectedBlock;
   public static SliderSetting limboType;
   public static ButtonSetting bedwarsTP;
   public static ButtonSetting killCounter;
   public int unusedCounter = 0;
   public static ButtonSetting killCounterCheck;
   public static ButtonSetting limboPacket;
   public static long breakStartTime;
   public static SliderSetting bedwarsTPDelay;
   public static ButtonSetting breakTime;
   public static BlockPos breakingBlock;

   public Test() {
      super("Test", Category.other, 0);
      this.unusedFlag = false;
      this.addSetting(blockBreakTest = new ButtonSetting("Block break test", false));
      this.addSetting(breakTime = new ButtonSetting("Break time", false));
      this.addSetting(limboPacket = new ButtonSetting("Limbo packet", false));
      this.addSetting(limboType = new SliderSetting("Limbo type", 0.0, 0.0, 2.0, 1.0));
      this.addSetting(printTicks = new ButtonSetting("Print ticks", false));
      this.addSetting(bedwarsTP = new ButtonSetting("Bedwars TP", false));
      this.addSetting(bedwarsTPDelay = new SliderSetting("Bedwars TP delay", 0.0, 0.0, 1000.0, 50.0));
      this.addSetting(bedwarsLobbyTP = new ButtonSetting("Bedwars lobby TP", false));
      this.addSetting(killCounter = new ButtonSetting("Kill counter", false));
      this.addSetting(killCounterCheck = new ButtonSetting("Kill counter check", false));
      this.addSetting(antiDcbot = new ButtonSetting("Anti dcbot", false));
      this.addSetting(entityInfo = new ButtonSetting("Entity info", false));
      this.addSetting(rejoin = new ButtonSetting("Rejoin", false));
   }

   public static void onPlayerDigging(C07PacketPlayerDigging var0) {
      if (breakTime.getValue() && var0.getStatus() == Action.START_DESTROY_BLOCK) {
         breakStartTime = System.currentTimeMillis();
         breakingBlock = var0.getPosition();
      }
   }

   @SubscribeEvent
   public void onChatReceived(ClientChatReceivedEvent var1) {
      if (var1.type != 2 && ClientUtils.isInGame()) {
         String var2 = ClientUtils.stripColorCodes(var1.message.getUnformattedText());
         if (!var2.isEmpty()) {
            if (bedwarsTP.getValue()) {
               if (!var2.equals("You have respawned!") && (targetBlock == null || var2.charAt(0) != ' ' || !var2.contains("Protect your bed"))) {
                  if (targetBlock != null && var2.equals("You will respawn because you still have a bed!")) {
                     RotationUtils.setPlayerRotations(RotationUtils.getRotationsToBlock(targetBlock));
                     ClientUtils.sendMessage(
                        "&7updated rotations, distance: &d"
                           + ClientUtils.round(mc.thePlayer.getDistance(targetBlock.getX(), targetBlock.getY(), targetBlock.getZ()), 1)
                     );
                  }
               } else {
                  KeystrokesMod.getExecutorService().execute(this::teleportBedwars);
               }
            }

            if (bedwarsLobbyTP.getValue() && var2.startsWith(mc.thePlayer.getName() + " has joined")) {
               KeystrokesMod.getExecutorService().execute(Test::teleportLobby);
            }

            if (killCounterCheck.getValue() && var2.contains("current kills: ")) {
               lastKillCountTime = System.currentTimeMillis();
            }
         }
      }
   }

   @Override
   public void onUpdate() {
      if (breakTime.getValue() && breakingBlock != null) {
         long var1 = System.currentTimeMillis();
         if (mc.theWorld.getBlockState(breakingBlock).getBlock() != Blocks.air) {
            if (ClientUtils.absDiff(breakStartTime, var1) >= 10000L) {
               ClientUtils.sendMessage("&7timed out, break took too long");
               breakingBlock = null;
            }
         } else {
            ClientUtils.sendMessage("&7block break took &b" + (var1 - breakStartTime) + "ms");
            breakingBlock = null;
         }
      }

      if (printTicks.getValue()) {
         ClientUtils.sendMessage("&7ticks existed: &b" + mc.thePlayer.ticksExisted);
      }

      if (killCounter.getValue() && mc.thePlayer.ticksExisted % 60 == 0) {
         String var7 = "unknown";

         for (String var3 : ClientUtils.getScoreboardLines()) {
            String var4 = ClientUtils.stripColorCodes(var3);
            if (var4.startsWith("Kills: ")) {
               try {
                  var7 = var4.split("Kills: ")[1];
               } catch (Exception var6) {
                  var7 = "error";
               }
            }
         }

         mc.thePlayer.sendChatMessage("/pc current kills: " + var7 + " (" + Math.round(1000.0 * Math.random()) + ")");
      }

      if (killCounterCheck.getValue() && lastKillCountTime != 0L) {
         switch (ClientUtils.getBedwarsGameState()) {
            case 0:
            case 1:
               lastKillCountTime = 0L;
               ClientUtils.sendMessage("&7not in game, reset last received kill count");
               break;
            case 2:
               long var8 = ClientUtils.absDiff(lastKillCountTime, System.currentTimeMillis());
               if (var8 >= 5000L) {
                  ClientUtils.sendMessage("&d" + var8 + "&7ms since last message, sending win message");
                  mc.thePlayer.sendChatMessage("/shout gg! " + ClientUtils.randomString(10));
                  lastKillCountTime = 0L;
               }
         }
      }
   }

   static void teleportLobby() {
      try {
         Thread.sleep(200L);
         Teleport.teleportTo(new BlockPos(mc.thePlayer.posX, mc.thePlayer.posY + 50.0, mc.thePlayer.posZ), true);
      } catch (Exception var1) {
         ClientUtils.sendMessage("&7error teleporting");
      }
   }

   @SubscribeEvent
   public void onRenderWorldLast(RenderWorldLastEvent var1) {
      if (ClientUtils.isInGame()) {
         if (blockBreakTest.getValue() && selectedBlock != null) {
            RenderUtils.drawBlockBoxAtPos(selectedBlock, Color.orange.getRGB(), false, true);
         }

         if (bedwarsTP.getValue() && targetBlock != null) {
            for (int var2 = 0; var2 < 10; var2++) {
               RenderUtils.drawBlockBoxAtPos(targetBlock.up(var2), var2 != 0 ? Color.yellow.getRGB() : Color.orange.getRGB(), false, true);
            }
         }
      }
   }

   void teleportBedwars() {
      if (bedwarsTPDelay.getValue() != 0.0) {
         try {
            Thread.sleep((long)bedwarsTPDelay.getValue());
         } catch (Exception var2) {
            return;
         }
      }

      mc.getNetHandler().addToSendQueue(new C03PacketPlayer(false));
      mc.getNetHandler().addToSendQueue(new C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.posY - 20.0, mc.thePlayer.posZ, true));
      mc.getNetHandler().addToSendQueue(new C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ, mc.thePlayer.onGround));
      ClientUtils.sendMessage("&7teleported, disabling");
      this.disable();
   }

   @SubscribeEvent
   public void onMouseEvent(MouseEvent var1) {
      if (var1.buttonstate && ClientUtils.isInGame()) {
         if (!blockBreakTest.getValue()) {
            if (bedwarsTP.getValue() && var1.button == 1) {
               MovingObjectPosition var2 = PlayerUtils.rayTracePlayerLook(150.0);
               if (var2 == null || var2.typeOfHit != MovingObjectType.BLOCK) {
                  return;
               }

               targetBlock = var2.getBlockPos();
               ClientUtils.sendMessage("&7set target block: &d" + targetBlock.getX() + " " + targetBlock.getY() + " " + targetBlock.getZ());
            }
         } else if (var1.button != 0) {
            if (var1.button == 1) {
               if (selectedBlock != null) {
                  var1.setCanceled(true);
                  BedAura.stopBreakingBlock(selectedBlock);
                  selectedBlock = null;
               } else {
                  ClientUtils.sendMessage("&cno block selected");
               }
            }
         } else {
            MovingObjectPosition var3 = PlayerUtils.rayTracePlayerLook(25.0);
            if (var3 == null || var3.typeOfHit != MovingObjectType.BLOCK) {
               return;
            }

            var1.setCanceled(true);
            if (selectedBlock != null) {
               BedAura.abortBreakingBlock(selectedBlock);
            }

            BedAura.startBreakingBlock(selectedBlock = var3.getBlockPos());
         }
      }
   }

   @Override
   public void onDisable() {
      targetBlock = null;
      breakingBlock = null;
      selectedBlock = null;
      lastKillCountTime = 0L;
      breakStartTime = 0L;
   }

   @Override
   public void onEnable() {
      if (!rejoin.getValue()) {
         if (limboPacket.getValue()) {
            switch ((int)limboType.getValue()) {
               case 0:
                  PacketUtils.sendClientPacket(new C09PacketHeldItemChange(-1));
                  break;
               case 1:
                  PacketUtils.sendClientPacket(new C07PacketPlayerDigging());
                  break;
               case 2:
                  C04PacketPlayerPosition var11 = new C04PacketPlayerPosition(
                     Double.NaN, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY, !mc.thePlayer.onGround
                  );
                  PacketUtils.sendClientPacket(var11);
            }

            this.disable();
         }

         if (antiDcbot.getValue()) {
            if ("".isEmpty()) {
               ClientUtils.sendMessage("&7dcname not set, use &ddcname [name]");
            } else {
               EntityPlayer var12 = null;

               for (EntityPlayer var3 : mc.theWorld.playerEntities) {
                  if (var3 != mc.thePlayer && var3.getName().equalsIgnoreCase("")) {
                     var12 = var3;
                     break;
                  }
               }

               if (var12 == null) {
                  ClientUtils.sendMessage("&7target not found: &d");
               } else {
                  ClientUtils.sendMessage("&7players within &b20 &7blocks of &d");

                  for (EntityPlayer var17 : mc.theWorld.playerEntities) {
                     if (var17 != mc.thePlayer && !var17.getName().equalsIgnoreCase("") && !(var12.getDistanceSqToEntity(var17) > 400.0)) {
                        ChatComponentText var4 = new ChatComponentText(ClientUtils.translateColors("&7[&dR&7]&r  &7- "));
                        ChatStyle var5 = new ChatStyle();
                        var5.setChatHoverEvent(
                           new HoverEvent(
                              net.minecraft.event.HoverEvent.Action.SHOW_TEXT, new ChatComponentText(ClientUtils.translateColors("&7click to paste username"))
                           )
                        );
                        var5.setChatClickEvent(new ClickEvent(net.minecraft.event.ClickEvent.Action.SUGGEST_COMMAND, var17.getName()));
                        var4.appendSibling(new ChatComponentText(ClientUtils.translateColors("&d" + var17.getName())).setChatStyle(var5));
                        mc.thePlayer.addChatMessage(var4);
                     }
                  }
               }
            }

            this.disable();
         }

         if (entityInfo.getValue()) {
            ClientUtils.sendMessage("entity players");
            List var13 = ClientUtils.mc.theWorld.playerEntities;

            for (int var15 = 0; var15 < var13.size(); var15++) {
               EntityPlayer var18 = (EntityPlayer)var13.get(var15);
               ChatComponentText var21 = new ChatComponentText(ClientUtils.translateColors("&7[&dR&7]&r " + "&7" + var18.getName()));
               ChatStyle var24 = new ChatStyle();
               var24.setChatHoverEvent(
                  new HoverEvent(
                     net.minecraft.event.HoverEvent.Action.SHOW_TEXT, new ChatComponentText(ClientUtils.translateColors("&7uuid: &r" + var18.getUniqueID()))
                  )
               );
               var21.setChatStyle(var24);
               mc.thePlayer.addChatMessage(var21);
            }

            ClientUtils.sendMessage("network players");
            ArrayList<NetworkPlayerInfo> var16 = new ArrayList<>(mc.getNetHandler().getPlayerInfoMap());
            ClientUtils.deduplicate(var16);

            for (NetworkPlayerInfo var22 : var16) {
               ScorePlayerTeam var25 = var22.getPlayerTeam();
               ChatComponentText var6 = new ChatComponentText(ClientUtils.translateColors("&7[&dR&7]&r " + "&7" + var22.getGameProfile().getName()));
               ChatStyle var7 = new ChatStyle();
               var7.setChatHoverEvent(
                  new HoverEvent(
                     net.minecraft.event.HoverEvent.Action.SHOW_TEXT,
                     new ChatComponentText(
                        ClientUtils.translateColors(
                           "&7uuid: &r"
                              + var22.getGameProfile().getId()
                              + (
                                 var25 == null
                                    ? "&7no team found"
                                    : "\n&7team name: &r" + var25.getTeamName() + "\n&7registered: &r" + var25.getRegisteredName()
                              )
                        )
                     )
                  )
               );
               var6.setChatStyle(var7);
               mc.thePlayer.addChatMessage(var6);
            }

            Scoreboard var20 = mc.theWorld.getScoreboard();
            if (var20 != null) {
               ClientUtils.sendMessage("scoreboard (score teams)");

               for (ScorePlayerTeam var27 : var20.getTeams()) {
                  String var28 = "&emembers";

                  for (String var10 : var27.getMembershipCollection()) {
                     var28 = var28 + "\n&r" + var10;
                  }

                  ChatComponentText var29 = new ChatComponentText(ClientUtils.translateColors("&7[&dR&7]&r " + "&7" + var27.getTeamName()));
                  ChatStyle var30 = new ChatStyle();
                  var30.setChatHoverEvent(
                     new HoverEvent(net.minecraft.event.HoverEvent.Action.SHOW_TEXT, new ChatComponentText(ClientUtils.translateColors(var28)))
                  );
                  var29.setChatStyle(var30);
                  mc.thePlayer.addChatMessage(var29);
               }
            }

            this.disable();
         }
      } else {
         ServerData var1 = new ServerData("hypixel", "hypixel.net", false);
         mc.displayGuiScreen(new GuiConnecting(new GuiMainMenu(), mc, var1));
         this.disable();
      }
   }
}
