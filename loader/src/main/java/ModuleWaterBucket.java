import net.minecraft.block.Block;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.ClientTickEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.Phase;

public class ModuleWaterBucket extends ModuleBase {
   public static StringSetting description;
   public boolean clutching;

   boolean shouldClutch() {
      if (mc.thePlayer.motionY < -0.6
         && !mc.thePlayer.onGround
         && !mc.thePlayer.capabilities.isFlying
         && !mc.thePlayer.capabilities.isCreativeMode
         && !this.clutching) {
         BlockPos var1 = mc.thePlayer.getPosition();

         for (int var2 = 1; var2 < 3; var2++) {
            BlockPos var3 = var1.down(var2);
            Block var4 = mc.theWorld.getBlockState(var3).getBlock();
            if (var4.isBlockSolid(mc.theWorld, var3, EnumFacing.UP)) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   void finishClutch() {
      ItemStack var1 = mc.thePlayer.getHeldItem();
      if (this.isItemEqual(var1, Items.bucket)) {
         mc.playerController.sendUseItem(mc.thePlayer, mc.theWorld, var1);
      }

      this.clutching = false;
   }

   @SubscribeEvent
   public void onClientTick(ClientTickEvent var1) {
      if (var1.phase != Phase.END && NativeGameApi.isInGame() && !mc.isGamePaused()) {
         if (DimensionUtils.isInNether()) {
            this.disable();
         }

         if (this.shouldClutch() && this.selectWaterBucket()) {
            this.clutching = true;
         }

         if (this.clutching) {
            this.placeWater();
            if (mc.thePlayer.onGround || mc.thePlayer.motionY > 0.0) {
               this.finishClutch();
            }
         }
      }
   }

   void placeWater() {
      ItemStack var1 = mc.thePlayer.getHeldItem();
      if (this.isItemEqual(var1, Items.water_bucket) && mc.thePlayer.rotationPitch >= 70.0F) {
         MovingObjectPosition var2 = mc.objectMouseOver;
         if (var2.typeOfHit == MovingObjectType.BLOCK && var2.sideHit == EnumFacing.UP) {
            mc.playerController.sendUseItem(mc.thePlayer, mc.theWorld, var1);
         }
      }
   }

   boolean isItemEqual(ItemStack var1, Item var2) {
      return var1 != null && var1.getItem() == var2;
   }

   public ModuleWaterBucket() {
      super("Water bucket", ModuleCategory.other);
      this.addSetting(description = new StringSetting("Credits: aycy"));
      this.addSetting(description = new StringSetting("Disabled in the Nether"));
   }

   @Override
   public boolean canEnable() {
      return !DimensionUtils.isInNether();
   }

   boolean selectWaterBucket() {
      if (this.isItemEqual(mc.thePlayer.getHeldItem(), Items.water_bucket)) {
         return true;
      }

      for (int var1 = 0; var1 < InventoryPlayer.getHotbarSize(); var1++) {
         if (this.isItemEqual(mc.thePlayer.inventory.mainInventory[var1], Items.water_bucket)) {
            mc.thePlayer.inventory.currentItem = var1;
            return true;
         }
      }

      return false;
   }
}
