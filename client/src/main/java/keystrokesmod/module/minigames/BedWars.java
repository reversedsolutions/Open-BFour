package keystrokesmod.module.minigames;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import keystrokesmod.enums.BedWarsAlert;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.TextSetting;
import keystrokesmod.module.world.AntiBot;
import keystrokesmod.unnamed.BlockUtils;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.EnumBedWarsAlertSwitchMap;
import keystrokesmod.unnamed.ItemUtils;
import keystrokesmod.unnamed.KeystrokesMod;
import keystrokesmod.unnamed.ModuleManager;
import net.minecraft.block.BlockBed;
import net.minecraft.block.BlockObsidian;
import net.minecraft.block.BlockBed.EnumPartType;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.server.S23PacketBlockChange;
import net.minecraft.util.BlockPos;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class BedWars extends Module {
   public List<String> alertMessages;
   public static ButtonSetting obsidianOnBed;
   public HashSet<Integer> pearlPlayers;
   public HashSet<Integer> diamondArmorPlayers = new HashSet<>();
   public static ButtonSetting shouldPing;
   public static ButtonSetting invisiblePlayers;
   public HashSet<Integer> obsidianPlayers;
   public static long lastPingTime;
   public static ButtonSetting enderPearl;
   public int gameStatus;
   public static BlockPos ownBedPos;
   public static ButtonSetting whitelistOwnBed;
   public int tickCounter;
   public static ButtonSetting fireball;
   public static ButtonSetting diamondArmor;
   public static TextSetting description;
   public HashSet<Integer> fireballPlayers = new HashSet<>();
   public HashSet<Integer> invisiblePlayerIds = new HashSet<>();
   public static List<BlockPos> obsidianBlockPositions = new ArrayList<>();

   static void findOwnBed() {
      ownBedPos = null;
      int var0 = 25;

      for (int var1 = var0; var1 >= -var0; var1--) {
         for (int var2 = -var0; var2 <= var0; var2++) {
            for (int var3 = -var0; var3 <= var0; var3++) {
               BlockPos var4 = new BlockPos(mc.thePlayer.posX + var2, mc.thePlayer.posY + var1, mc.thePlayer.posZ + var3);
               IBlockState var5 = mc.theWorld.getBlockState(var4);
               if (var5.getBlock() == Blocks.bed && var5.getValue(BlockBed.PART) == EnumPartType.FOOT) {
                  ownBedPos = var4;
                  return;
               }
            }
         }
      }
   }

   @SubscribeEvent
   public void onEntityJoinWorld(EntityJoinWorldEvent var1) {
      if (var1.entity == mc.thePlayer) {
         this.onDisable();
      }
   }

   static void sendAlert(String var0) {
      ClientUtils.sendMessage("&eAlert: &r" + var0);
   }

   static boolean isInvisiblePlayer(EntityPlayer var0) {
      return var0.isInvisible()
         && var0.ticksExisted >= 100
         && mc.thePlayer.inventory.armorInventory[1] != null
         && !var0.getName().equals(mc.thePlayer.getName())
         && var0.getDisplayName().getUnformattedText().contains(" ");
   }

   @SubscribeEvent
   public void onChatReceived(ClientChatReceivedEvent var1) {
      if (var1.type != 2 && ClientUtils.isInGame()) {
         String var2 = ClientUtils.stripColorCodes(var1.message.getUnformattedText());
         if (!var2.isEmpty() && var2.charAt(0) == ' ') {
            for (String var4 : this.alertMessages) {
               if (var2.contains(var4)) {
                  KeystrokesMod.getExecutorService().execute(this::searchForBed);
                  break;
               }
            }
         }
      }
   }

   public static boolean isOwnBed(BlockPos var0) {
      return ModuleManager.isEnabled(ModuleManager.bedWars) && whitelistOwnBed.getValue() && ownBedPos != null && ownBedPos.equals(var0);
   }

   public BedWars() {
      super("Bed Wars", Category.minigames, 0);
      this.obsidianPlayers = new HashSet<>();
      this.pearlPlayers = new HashSet<>();
      this.alertMessages = Arrays.asList(
         "  Protect your bed", "  Select an ultimate", "  Collect Lucky Blocks", "  Become a Soul Collector", "  All generators are maxed!"
      );
      this.addSetting(whitelistOwnBed = new ButtonSetting("Whitelist own bed", true));
      this.addSetting(description = new TextSetting("Game alerts"));
      this.addSetting(diamondArmor = new ButtonSetting("Diamond armor", false));
      this.addSetting(fireball = new ButtonSetting("Fireball", false));
      this.addSetting(invisiblePlayers = new ButtonSetting("Invisible players", false));
      this.addSetting(obsidianOnBed = new ButtonSetting("Obsidian on bed", false));
      this.addSetting(enderPearl = new ButtonSetting("Ender pearl", false));
      this.addSetting(shouldPing = new ButtonSetting("Should ping", false));
   }

   @Override
   public void onDisable() {
      this.tickCounter = 0;
      lastPingTime = 0L;
      obsidianBlockPositions.clear();
   }

   void searchForBed() {
      try {
         Thread.sleep(1000L);
         findOwnBed();
         if (ownBedPos != null) {
            return;
         }

         Thread.sleep(2500L);
         findOwnBed();
      } catch (InterruptedException var2) {
      }

      if (whitelistOwnBed.getValue() && ownBedPos == null && this.gameStatus != 2) {
         ClientUtils.sendModuleMessage(ModuleManager.bedWars, "&cUnable to find bed location!");
      }
   }

   @Override
   public void onUpdate() {
      if (++this.tickCounter % 4 == 0) {
         if ((this.gameStatus = ClientUtils.getBedwarsGameState()) == 2) {
            for (EntityPlayer var2 : mc.theWorld.playerEntities) {
               if (var2 != mc.thePlayer && var2.deathTime == 0 && AntiBot.isInTabList(var2)) {
                  int var3 = var2.getEntityId();
                  ItemStack var4;
                  if (!this.diamondArmorPlayers.contains(var3) && (var4 = var2.inventory.armorInventory[1]) != null && var4.getItem() == Items.diamond_leggings
                     )
                   {
                     this.alertPlayerPurchase(var2, BedWarsAlert.DIA_ARMOR);
                  }

                  if (this.fireballPlayers.contains(var3)) {
                     if (!ItemUtils.isItem(var2.getHeldItem(), Items.fire_charge)) {
                        this.fireballPlayers.remove(var3);
                     }
                  } else if (ItemUtils.isItem(var2.getHeldItem(), Items.fire_charge)) {
                     this.alertPlayerPurchase(var2, BedWarsAlert.FIREBALL);
                  }

                  if (this.invisiblePlayerIds.contains(var3)) {
                     if (!isInvisiblePlayer(var2)) {
                        this.invisiblePlayerIds.remove(var3);
                     }
                  } else if (isInvisiblePlayer(var2)) {
                     this.alertPlayerPurchase(var2, BedWarsAlert.INVIS);
                  }

                  if (this.obsidianPlayers.contains(var3)) {
                     if (BlockUtils.getBlockFromItem(var2.getHeldItem()) != Blocks.obsidian) {
                        this.obsidianPlayers.remove(var3);
                     }
                  } else if (BlockUtils.getBlockFromItem(var2.getHeldItem()) == Blocks.obsidian) {
                     this.alertPlayerPurchase(var2, BedWarsAlert.OBBY);
                  }

                  if (this.pearlPlayers.contains(var3)) {
                     if (!ItemUtils.isItem(var2.getHeldItem(), Items.ender_pearl)) {
                        this.pearlPlayers.remove(var3);
                     }
                  } else if (ItemUtils.isItem(var2.getHeldItem(), Items.ender_pearl)) {
                     this.alertPlayerPurchase(var2, BedWarsAlert.PEARL);
                  }
               }
            }
         }
      }
   }

   void alertPlayerPurchase(EntityPlayer var1, BedWarsAlert var2) {
      int var3 = var1.getEntityId();
      String var4 = var1.getDisplayName().getUnformattedText();
      String var5 = var4 + " ";
      switch (EnumBedWarsAlertSwitchMap.switchMap[var2.ordinal()]) {
         case 1:
            this.diamondArmorPlayers.add(var3);
            if (!diamondArmor.getValue()) {
               return;
            }

            var5 = var5 + "&7has purchased &bDiamond Armor";
            break;
         case 2:
            this.fireballPlayers.add(var3);
            if (!fireball.getValue()) {
               return;
            }

            var5 = var5 + "&7is holding &6Fireball";
            break;
         case 3:
            this.invisiblePlayerIds.add(var3);
            if (!invisiblePlayers.getValue()) {
               return;
            }

            var5 = var5 + "&7is now &bInvisible";
            break;
         case 4:
            this.obsidianPlayers.add(var3);
            if (!obsidianOnBed.getValue()) {
               return;
            }

            var5 = var5 + "&7is holding &dObsidian";
            break;
         case 5:
            this.pearlPlayers.add(var3);
            if (!enderPearl.getValue()) {
               return;
            }

            var5 = var5 + "&7is holding an &3Ender Pearl";
      }

      var5 = var5 + " &7(&d" + (int)mc.thePlayer.getDistanceToEntity(var1) + "m&7)";
      sendAlert(var5);
      if (shouldPing.getValue()) {
         long var6 = System.currentTimeMillis();
         if (ClientUtils.absDiff(lastPingTime, var6) >= 1500L) {
            ClientUtils.playDefaultPling();
            lastPingTime = var6;
         }
      }
   }

   public static void onBlockChange(S23PacketBlockChange var0) {
      if (obsidianOnBed.getValue() && var0.getBlockState().getBlock() instanceof BlockObsidian && BlockUtils.isAdjacentToBed(var0.getBlockPosition())) {
         obsidianBlockPositions.add(var0.getBlockPosition());
         if (obsidianOnBed.getValue()) {
            double var1 = 36.0;
            EntityPlayer var3 = null;

            for (EntityPlayer var5 : mc.theWorld.playerEntities) {
               if (var5 != mc.thePlayer && var5.deathTime == 0) {
                  double var6 = var5.getDistanceSqToCenter(var0.getBlockPosition());
                  if (var6 < var1) {
                     var1 = var6;
                     var3 = var5;
                  }
               }
            }

            if (var3 != null) {
               sendAlert(var3.getDisplayName().getUnformattedText() + " &7placed &dObsidian");
            }
         }
      }
   }
}
