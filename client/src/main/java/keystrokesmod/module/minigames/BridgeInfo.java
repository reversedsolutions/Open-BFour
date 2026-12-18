package keystrokesmod.module.minigames;

import java.awt.Color;
import keystrokesmod.gui.BridgeInfoPositionGui;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.TextSetting;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.HypixelUtils;
import keystrokesmod.unnamed.PlayerUtils;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.Phase;
import net.minecraftforge.fml.common.gameevent.TickEvent.RenderTickEvent;

public class BridgeInfo extends Module {
   public boolean awaitingOpponent;
   public String blocksLabel;
   public static int posX = 5;
   public int blockCount;
   public static int posY = 70;
   public static int textColor = new Color(0, 200, 200).getRGB();
   public String defendText;
   public double distanceToGoal;
   public static ButtonSetting editPosition;
   public String enemyDistanceLabel;
   public BlockPos defendGoalPos;
   public String modeSubstring = "the brid";
   public String gameStartText;
   public static TextSetting description;
   public String distanceLabel;
   public String scoreText;
   public BlockPos scoreGoalPos;
   public double enemyDistanceToGoal;
   public String enemyLabel;
   public String enemyName;

   @Override
   public void onDisable() {
      this.reset();
   }

   @SubscribeEvent
   public void onChatReceived(ClientChatReceivedEvent var1) {
      if (var1.type != 2 && ClientUtils.isInGame()) {
         String var2 = ClientUtils.stripColorCodes(var1.message.getUnformattedText());
         if (!var2.isEmpty()) {
            if (var2.charAt(0) == ' ') {
               if (!var2.contains(this.gameStartText)) {
                  if (this.awaitingOpponent && var2.contains("Opponent:")) {
                     String var3 = var2.split(":")[1].trim();
                     if (var3.contains("[")) {
                        var3 = var3.split("] ")[1];
                     }

                     this.enemyName = var3;
                     this.awaitingOpponent = false;
                  }
               } else {
                  this.awaitingOpponent = true;
               }
            }
         }
      }
   }

   public void reset() {
      this.enemyName = "";
      this.awaitingOpponent = false;
      this.defendGoalPos = null;
      this.scoreGoalPos = null;
      this.distanceToGoal = 0.0;
      this.enemyDistanceToGoal = 0.0;
      this.blockCount = 0;
   }

   public static int setPosX(int var0) {
      posX = var0;
      return var0;
   }

   @Override
   public void onSettingToggle(ButtonSetting var1) {
      if (var1 == editPosition) {
         mc.displayGuiScreen(new BridgeInfoPositionGui());
      }
   }

   public boolean isBridgeGame() {
      if (HypixelUtils.isHypixel()) {
         for (String var2 : ClientUtils.getScoreboardLines()) {
            String var3 = var2.toLowerCase();
            if (var3.contains("mode") && var3.contains(this.modeSubstring)) {
               return true;
            }
         }
      }

      return false;
   }

   public static int setPosY(int var0) {
      posY = var0;
      return var0;
   }

   @SubscribeEvent
   public void onEntityJoinWorld(EntityJoinWorldEvent var1) {
      if (var1.entity == mc.thePlayer) {
         this.reset();
      }
   }

   public BridgeInfo() {
      super(new char[]{'B', 'r', 'i', 'd', 'g', 'e', ' ', 'I', 'n', 'f', 'o'}, Category.minigames, 0);
      this.defendText = "Defend!";
      this.scoreText = "Jump in to score!";
      this.gameStartText = "First player to score 5 goals wins";
      this.enemyLabel = "Enemy: ";
      this.distanceLabel = "Distance to goal: ";
      this.enemyDistanceLabel = "Enemy distance to goal: ";
      this.blocksLabel = "Blocks: ";
      this.enemyName = "";
      this.defendGoalPos = null;
      this.scoreGoalPos = null;
      this.awaitingOpponent = false;
      this.distanceToGoal = 0.0;
      this.enemyDistanceToGoal = 0.0;
      this.blockCount = 0;
      this.addSetting(description = new TextSetting("Only for solos."));
      this.addSetting(editPosition = new ButtonSetting("Edit position"));
   }

   @SubscribeEvent
   public void onRenderTick(RenderTickEvent var1) {
      if (var1.phase == Phase.END && PlayerUtils.canRenderHud() && this.isBridgeGame()) {
         mc.fontRendererObj.drawString(this.enemyLabel + this.enemyName, posX, posY, textColor, true);
         mc.fontRendererObj.drawString(this.distanceLabel + this.distanceToGoal, posX, posY + 11, textColor, true);
         mc.fontRendererObj.drawString(this.enemyDistanceLabel + this.enemyDistanceToGoal, posX, posY + 22, textColor, true);
         mc.fontRendererObj.drawString(this.blocksLabel + this.blockCount, posX, posY + 33, textColor, true);
      }
   }

   public static int getPosX() {
      return posX;
   }

   public static int getTextColor() {
      return textColor;
   }

   public static int getPosY() {
      return posY;
   }

   @Override
   public void onUpdate() {
      if (!this.enemyName.isEmpty() && this.isBridgeGame()) {
         EntityPlayer var1 = null;

         for (Entity var3 : mc.theWorld.loadedEntityList) {
            if (!(var3 instanceof EntityPlayer)) {
               if (var3 instanceof EntityArmorStand) {
                  if (!var3.getName().contains(this.defendText)) {
                     if (var3.getName().contains(this.scoreText)) {
                        this.scoreGoalPos = var3.getPosition();
                     }
                  } else {
                     this.defendGoalPos = var3.getPosition();
                  }
               }
            } else if (var3.getName().equals(this.enemyName)) {
               var1 = (EntityPlayer)var3;
            }
         }

         if (this.defendGoalPos != null && this.scoreGoalPos != null) {
            this.distanceToGoal = ClientUtils.round(
               mc.thePlayer.getDistance(this.scoreGoalPos.getX(), this.scoreGoalPos.getY(), this.scoreGoalPos.getZ()) - 1.4, 1
            );
            if (this.distanceToGoal < 0.0) {
               this.distanceToGoal = 0.0;
            }

            this.enemyDistanceToGoal = var1 == null
               ? 0.0
               : ClientUtils.round(var1.getDistance(this.defendGoalPos.getX(), this.defendGoalPos.getY(), this.defendGoalPos.getZ()) - 1.4, 1);
            if (this.enemyDistanceToGoal < 0.0) {
               this.enemyDistanceToGoal = 0.0;
            }
         }

         int var5 = 0;

         for (int var6 = 0; var6 < 9; var6++) {
            ItemStack var4 = mc.thePlayer.inventory.getStackInSlot(var6);
            if (var4 != null && var4.getItem() instanceof ItemBlock && ((ItemBlock)var4.getItem()).block.equals(Blocks.stained_hardened_clay)) {
               var5 += var4.stackSize;
            }
         }

         this.blockCount = var5;
      }
   }
}
