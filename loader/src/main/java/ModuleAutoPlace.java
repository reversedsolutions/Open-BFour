import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraftforge.client.event.DrawBlockHighlightEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.input.Mouse;

public class ModuleAutoPlace extends ModuleBase {
   public static NumberSetting frameDelay;
   public BlockPos lastPlacedPos;
   public int frameCounter;
   public MovingObjectPosition lastMouseOver;
   public static BooleanSetting holdRight;
   public static StringSetting description;
   public double lastFrameDelay = 0.0;
   public int unusedInt = 25;
   public static BooleanSetting unusedToggle;
   public long lastPlaceTime = 0L;

   @Override
   public void refreshSettings() {
      if (this.lastFrameDelay != frameDelay.getValue()) {
         this.resetState();
      }

      this.lastFrameDelay = frameDelay.getValue();
   }

   void resetState() {
      this.lastPlacedPos = null;
      this.lastMouseOver = null;
      this.frameCounter = 0;
   }

   @SubscribeEvent
   public void onDrawBlockHighlight(DrawBlockHighlightEvent var1) {
      if (NativeGameApi.isInGame() && mc.currentScreen == null && !mc.thePlayer.capabilities.isFlying) {
         ItemStack var2 = mc.thePlayer.getHeldItem();
         if (var2 != null && var2.getItem() instanceof ItemBlock) {
            MovingObjectPosition var3 = mc.objectMouseOver;
            if (var3 != null && var3.typeOfHit == MovingObjectType.BLOCK && var3.sideHit != EnumFacing.UP && var3.sideHit != EnumFacing.DOWN) {
               if (this.lastMouseOver != null && this.frameCounter < frameDelay.getValue()) {
                  this.frameCounter++;
               } else {
                  this.lastMouseOver = var3;
                  BlockPos var4 = var3.getBlockPos();
                  if (this.lastPlacedPos == null
                     || var4.getX() != this.lastPlacedPos.getX()
                     || var4.getY() != this.lastPlacedPos.getY()
                     || var4.getZ() != this.lastPlacedPos.getZ()) {
                     Block var5 = mc.theWorld.getBlockState(var4).getBlock();
                     if (var5 != null && var5 != Blocks.air && !(var5 instanceof BlockLiquid) && (!holdRight.isEnabled() || Mouse.isButtonDown(1))) {
                        long var6 = System.currentTimeMillis();
                        if (var6 - this.lastPlaceTime >= 25L) {
                           this.lastPlaceTime = var6;
                           if (mc.playerController.onPlayerRightClick(mc.thePlayer, mc.theWorld, var2, var4, var3.sideHit, var3.hitVec)) {
                              ClientUtils.setMouseButtonState(1, true);
                              mc.thePlayer.swingItem();
                              mc.getItemRenderer().resetEquippedProgress();
                              ClientUtils.setMouseButtonState(1, false);
                              this.lastPlacedPos = var4;
                              this.frameCounter = 0;
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public ModuleAutoPlace() {
      super("AutoPlace", ModuleCategory.player);
      this.frameCounter = 0;
      this.lastMouseOver = null;
      this.lastPlacedPos = null;
      this.addSetting(description = new StringSetting("FD: FPS/80"));
      this.addSetting(frameDelay = new NumberSetting("Frame delay", 8.0, 0.0, 30.0, 1.0));
      this.addSetting(holdRight = new BooleanSetting("Hold right", true));
   }

   void setRightClickDelay(int var1) {
      try {
         if (ModuleFastPlace.rightClickDelayField != null) {
            ModuleFastPlace.rightClickDelayField.set(mc, var1);
         }
      } catch (IllegalAccessException | IndexOutOfBoundsException var3) {
      }
   }

   @Override
   public void onDisable() {
      if (holdRight.isEnabled()) {
         this.setRightClickDelay(4);
      }

      this.resetState();
   }

   @Override
   public void onPlayerUpdate() {
      ModuleBase var1 = RavenClient.moduleManager.getModuleByClass(ModuleFastPlace.class);
      if (holdRight.isEnabled() && Mouse.isButtonDown(1) && !mc.thePlayer.capabilities.isFlying && var1 != null && !var1.isEnabled()) {
         ItemStack var2 = mc.thePlayer.getHeldItem();
         if (var2 == null || !(var2.getItem() instanceof ItemBlock)) {
            return;
         }

         this.setRightClickDelay(!(mc.thePlayer.motionY > 0.0) ? 1000 : 1);
      }
   }
}
