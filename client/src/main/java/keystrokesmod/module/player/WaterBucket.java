package keystrokesmod.module.player;

import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.KeystrokesMod;
import keystrokesmod.unnamed.ModuleManager;
import keystrokesmod.unnamed.PlayerUtils;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class WaterBucket extends Module {
   public static long lastPlaceTime;
   public static ButtonSetting switchToItem;
   public static ButtonSetting pickupWater;
   public static ButtonSetting silentAim;
   public int previousSlot = -1;
   public static boolean pickupPending;

   static boolean shouldPlaceWater() {
      return !mc.thePlayer.onGround && mc.thePlayer.fallDistance >= 3.3;
   }

   @SubscribeEvent
   public void onRenderWorldLast(RenderWorldLastEvent var1) {
      if (ClientUtils.isInGame() && !mc.isGamePaused() && !mc.thePlayer.capabilities.isFlying && !mc.thePlayer.capabilities.isCreativeMode) {
         if (shouldPlaceWater()) {
            MovingObjectPosition var2 = PlayerUtils.rayTraceFromPlayer(
               mc.playerController.getBlockReachDistance(), mc.thePlayer.rotationYaw, !silentAim.getValue() ? mc.thePlayer.rotationPitch : 90.0F
            );
            if (var2 != null && var2.typeOfHit == MovingObjectType.BLOCK && var2.sideHit == EnumFacing.UP) {
               long var3 = System.currentTimeMillis();
               if (ClientUtils.absDiff(lastPlaceTime, var3) >= 500L) {
                  if (!isItem(mc.thePlayer.getHeldItem(), Items.water_bucket) && switchToItem.getValue()) {
                     this.switchToWaterBucket();
                  }

                  if (silentAim.getValue() || !(mc.thePlayer.rotationPitch < 80.0F)) {
                     lastPlaceTime = var3;
                     this.placeItemPacket();
                     if (!(pickupPending = pickupWater.getValue())) {
                        this.previousSlot = -1;
                     }

                     if (KeystrokesMod.debugMode) {
                        ClientUtils.sendDebugMessage(
                           ModuleManager.waterBucket,
                           "&7Placed with motionY &d"
                              + ClientUtils.round(mc.thePlayer.motionY, 2)
                              + " &7and fall distance &d"
                              + ClientUtils.round(mc.thePlayer.fallDistance, 2)
                        );
                     }
                  }
               }
            }
         }
      }
   }

   static boolean isItem(ItemStack var0, Item var1) {
      return var0 != null && var0.getItem() == var1;
   }

   public static float[] getSilentAimRotations() {
      return silentAim.getValue()
            && (shouldPlaceWater() || ClientUtils.absDiff(lastPlaceTime, System.currentTimeMillis()) < 500L)
            && findWaterBucketSlot() != -1
         ? new float[]{mc.thePlayer.rotationYaw, 90.0F}
         : null;
   }

   void switchToWaterBucket() {
      int var1 = findWaterBucketSlot();
      if (var1 != -1) {
         this.previousSlot = mc.thePlayer.inventory.currentItem;
         PlayerUtils.setCurrentSlot(var1, true);
      }
   }

   public WaterBucket() {
      super("Water Bucket", Category.player, 0);
      this.addSetting(pickupWater = new ButtonSetting("Pickup water", true));
      this.addSetting(silentAim = new ButtonSetting("Silent aim", true));
      this.addSetting(switchToItem = new ButtonSetting("Switch to item", true));
   }

   static int findWaterBucketSlot() {
      for (int var0 = 0; var0 < InventoryPlayer.getHotbarSize(); var0++) {
         if (isItem(mc.thePlayer.inventory.getStackInSlot(var0), Items.water_bucket)) {
            return var0;
         }
      }

      return -1;
   }

   @Override
   public void onDisable() {
      lastPlaceTime = 0L;
      pickupPending = false;
      this.previousSlot = -1;
   }

   void placeItemPacket() {
      mc.getNetHandler().addToSendQueue(new C08PacketPlayerBlockPlacement(mc.thePlayer.getHeldItem()));
   }

   @Override
   public void onUpdate() {
      if (!mc.isGamePaused()) {
         if (pickupPending && ClientUtils.absDiff(lastPlaceTime, System.currentTimeMillis()) > 150L && isItem(mc.thePlayer.getHeldItem(), Items.bucket)) {
            pickupPending = false;
            this.placeItemPacket();
            if (this.previousSlot != -1) {
               PlayerUtils.setCurrentSlot(this.previousSlot, true);
               this.previousSlot = -1;
            }
         }
      }
   }
}
