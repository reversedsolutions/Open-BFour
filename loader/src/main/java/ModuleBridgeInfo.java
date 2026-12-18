import java.awt.Color;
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

public class ModuleBridgeInfo extends ModuleBase {
   public static StringSetting description;
   public double distanceToGoal;
   public int blocks;
   public String enemyName = "";
   public static int textColor = new Color(0, 200, 200).getRGB();
   public static int xPos = 5;
   public BlockPos scorePos;
   public double enemyDistanceToGoal;
   public BlockPos defendPos = null;
   public static int yPos = 70;
   public static BooleanSetting editPosition;
   public boolean waitingForOpponent;

   static int setYPos(int var0) {
      yPos = var0;
      return var0;
   }

   @SubscribeEvent
   public void onEntityJoinWorld(EntityJoinWorldEvent var1) {
      if (var1.entity == mc.thePlayer) {
         this.resetInfo();
      }
   }

   @Override
   public void onDisable() {
      this.resetInfo();
   }

   public ModuleBridgeInfo() {
      super("Bridge Info", ModuleCategory.minigames);
      this.scorePos = null;
      this.waitingForOpponent = false;
      this.distanceToGoal = 0.0;
      this.enemyDistanceToGoal = 0.0;
      this.blocks = 0;
      this.addSetting(description = new StringSetting("Only for solos."));
      this.addSetting(editPosition = new BooleanSetting("Edit position", false));
   }

   @SubscribeEvent
   public void onRenderTick(RenderTickEvent var1) {
      if (var1.phase == Phase.END && NativeGameApi.isInGame() && this.isBridgeScoreboard()) {
         if (mc.currentScreen != null || mc.gameSettings.showDebugInfo) {
            return;
         }

         String var2 = "Enemy: ";
         mc.fontRendererObj.drawString(var2 + this.enemyName, xPos, yPos, textColor, true);
         String var3 = "Distance to goal: ";
         mc.fontRendererObj.drawString(var3 + this.distanceToGoal, xPos, yPos + 11, textColor, true);
         String var4 = "Enemy distance to goal: ";
         mc.fontRendererObj.drawString(var4 + this.enemyDistanceToGoal, xPos, yPos + 22, textColor, true);
         String var5 = "Blocks: ";
         mc.fontRendererObj.drawString(var5 + this.blocks, xPos, yPos + 33, textColor, true);
      }
   }

   void resetInfo() {
      this.enemyName = "";
      this.waitingForOpponent = false;
      this.defendPos = null;
      this.scorePos = null;
      this.distanceToGoal = 0.0;
      this.enemyDistanceToGoal = 0.0;
      this.blocks = 0;
   }

   @Override
   public void onPlayerUpdate() {
      if (!this.enemyName.isEmpty() && this.isBridgeScoreboard()) {
         EntityPlayer var1 = null;

         for (Entity var3 : mc.theWorld.loadedEntityList) {
            if (!(var3 instanceof EntityPlayer)) {
               if (var3 instanceof EntityArmorStand) {
                  String var4 = "Jump in to score!";
                  String var5 = "Defend!";
                  if (!var3.getName().contains(var5)) {
                     if (var3.getName().contains(var4)) {
                        this.scorePos = var3.getPosition();
                     }
                  } else {
                     this.defendPos = var3.getPosition();
                  }
               }
            } else if (var3.getName().equals(this.enemyName)) {
               var1 = (EntityPlayer)var3;
            }
         }

         if (this.defendPos != null && this.scorePos != null) {
            this.distanceToGoal = MiscUtils.roundToDecimals(mc.thePlayer.getDistance(this.scorePos.getX(), this.scorePos.getY(), this.scorePos.getZ()) - 1.4, 1);
            if (this.distanceToGoal < 0.0) {
               this.distanceToGoal = 0.0;
            }

            this.enemyDistanceToGoal = var1 == null
               ? 0.0
               : MiscUtils.roundToDecimals(var1.getDistance(this.defendPos.getX(), this.defendPos.getY(), this.defendPos.getZ()) - 1.4, 1);
            if (this.enemyDistanceToGoal < 0.0) {
               this.enemyDistanceToGoal = 0.0;
            }
         }

         int var6 = 0;

         for (int var7 = 0; var7 < 9; var7++) {
            ItemStack var8 = mc.thePlayer.inventory.getStackInSlot(var7);
            if (var8 != null && var8.getItem() instanceof ItemBlock && ((ItemBlock)var8.getItem()).block.equals(Blocks.stained_hardened_clay)) {
               var6 += var8.stackSize;
            }
         }

         this.blocks = var6;
      }
   }

   boolean isBridgeScoreboard() {
      if (ClientUtils.isHypixel()) {
         for (String var2 : ClientUtils.getScoreboardLines()) {
            String var3 = var2.toLowerCase();
            String var4 = "the brid";
            if (var3.contains("mode") && var3.contains(var4)) {
               return true;
            }
         }
      }

      return false;
   }

   @SubscribeEvent
   public void onChatReceived(ClientChatReceivedEvent var1) {
      if (NativeGameApi.isInGame()) {
         String var2 = MiscUtils.stripFormattingChars(var1.message.getUnformattedText());
         if (var2.startsWith(" ")) {
            String var3 = "First player to score 5 goals wins";
            if (!var2.contains(var3)) {
               if (this.waitingForOpponent && var2.contains("Opponent:")) {
                  String var4 = var2.split(":")[1].trim();
                  if (var4.contains("[")) {
                     var4 = var4.split("] ")[1];
                  }

                  this.enemyName = var4;
                  this.waitingForOpponent = false;
               }
            } else {
               this.waitingForOpponent = true;
            }
         }
      }
   }

   static int getYPos() {
      return yPos;
   }

   static int getTextColor() {
      return textColor;
   }

   @Override
   public void onSettingClick(BooleanSetting var1) {
      if (var1 == editPosition) {
         editPosition.disable();
         mc.displayGuiScreen(new BridgeInfoPositionScreen());
      }
   }

   static int setXPos(int var0) {
      xPos = var0;
      return var0;
   }

   static int getXPos() {
      return xPos;
   }
}
