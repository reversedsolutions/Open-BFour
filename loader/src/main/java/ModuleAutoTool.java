import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemShears;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemTool;
import net.minecraft.util.BlockPos;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.RenderTickEvent;
import org.lwjgl.input.Mouse;

public class ModuleAutoTool extends ModuleBase {
   public static boolean autoToolActive;
   public static DoubleSliderSetting maxDelay;
   public BooleanSetting hotkeyBack;
   public Block currentBlock;
   public static boolean holdingTool;
   public boolean pendingSwitch;
   public static CooldownTimer delayTimer;
   public static int previousSlot;

   @SubscribeEvent
   public void onRenderTick(RenderTickEvent var1) {
      if (NativeGameApi.isInGame() && mc.currentScreen == null) {
         if (Mouse.isButtonDown(0)) {
            ModuleLeftClicker var2 = (ModuleLeftClicker)RavenClient.moduleManager.getModuleByClass(ModuleLeftClicker.class);
            if (!var2.isEnabled() || ModuleLeftClicker.breakBlocks.isEnabled()) {
               BlockPos var3 = mc.objectMouseOver.getBlockPos();
               if (var3 != null) {
                  Block var4 = mc.theWorld.getBlockState(var3).getBlock();
                  if (var4 != Blocks.air && !(var4 instanceof BlockLiquid) && var4 instanceof Block) {
                     if (maxDelay.getMaxValue() > 0.0) {
                        if (this.currentBlock != null) {
                           if (this.currentBlock == var4) {
                              if (this.pendingSwitch && delayTimer.isElapsed()) {
                                 this.pendingSwitch = false;
                                 previousSlot = NativeGameApi.getCurrentSlot();
                                 holdingTool = true;
                                 this.switchToBestTool();
                              }
                           } else {
                              this.currentBlock = var4;
                              this.pendingSwitch = true;
                              delayTimer.setDuration((long)ThreadLocalRandom.current().nextDouble(maxDelay.getMinValue(), maxDelay.getMaxValue() + 0.01));
                              delayTimer.start();
                           }
                        } else {
                           this.currentBlock = var4;
                           this.pendingSwitch = false;
                        }

                        return;
                     }

                     if (!holdingTool) {
                        previousSlot = NativeGameApi.getCurrentSlot();
                        holdingTool = true;
                     }

                     this.switchToBestTool();
                  }
               }
            }
         } else {
            if (holdingTool) {
               this.restorePreviousSlot();
            }

            if (this.pendingSwitch) {
               this.pendingSwitch = false;
            }
         }
      }
   }

   void switchToBestTool() {
      int var1 = -1;
      double var2 = 1.0;

      for (int var4 = 0; var4 <= 8; var4++) {
         ItemStack var5 = mc.thePlayer.inventory.getStackInSlot(var4);
         if (var5 != null && (var5.getItem() instanceof ItemTool || var5.getItem() instanceof ItemShears)) {
            BlockPos var6 = mc.objectMouseOver.getBlockPos();
            Block var7 = mc.theWorld.getBlockState(var6).getBlock();
            if (var5.getItem().getDigSpeed(var5, var7.getDefaultState()) > var2) {
               var2 = var5.getItem().getDigSpeed(var5, var7.getDefaultState());
               var1 = var4;
            }
         }
      }

      if (var1 != -1 && !(var2 <= 1.1) && var2 != 0.0) {
         NativeGameApi.setCurrentSlot(var1);
      }
   }

   public void restorePreviousSlot() {
      if (this.hotkeyBack.isEnabled()) {
         NativeGameApi.setCurrentSlot(previousSlot);
      }

      autoToolActive = false;
      holdingTool = false;
   }

   public ModuleAutoTool() {
      super("Auto Tool", ModuleCategory.player);
      this.addSetting(this.hotkeyBack = new BooleanSetting("Hotkey back", true));
      this.addSetting(maxDelay = new DoubleSliderSetting("Max delay", 10.0, 50.0, 0.0, 2000.0, 1.0));
      delayTimer = new CooldownTimer(0L);
   }
}
