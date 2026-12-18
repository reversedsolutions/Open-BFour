package keystrokesmod.module.player;

import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.module.setting.TextSetting;
import keystrokesmod.unnamed.BlockUtils;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.ModuleManager;
import keystrokesmod.unnamed.PacketUtils;
import keystrokesmod.unnamed.PlayerMotion;
import keystrokesmod.unnamed.PlayerUtils;
import keystrokesmod.unnamed.ReflectionManager;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.client.C07PacketPlayerDigging.Action;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraftforge.client.event.DrawBlockHighlightEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.input.Mouse;

public class AutoPlace extends Module {
   public static ButtonSetting holdRight;
   public static boolean placingBlock;
   public static ButtonSetting disableLeft;
   public static SliderSetting minPlaceDelay;
   public static MovingObjectPosition currentTarget;
   public int frameTicks;
   public static SliderSetting minPostDelay;
   public static long lastPlaceTime;
   public double lastFrameDelay;
   public static long lastPostTime;
   public static ButtonSetting fastPlaceOnJump;
   public static ButtonSetting silentSwing;
   public static boolean breakingBlock;
   public static ButtonSetting pitchCheck;
   public static SliderSetting motion;
   public static TextSetting description;
   public static C08PacketPlayerBlockPlacement pendingPlacePacket;
   public static SliderSetting frameDelay;
   public BlockPos lastPlacedPos;
   public static ButtonSetting delayUntilPre;
   public static boolean cancelNextPlacePacket;

   @Override
   public void onEnable() {
      if (ReflectionManager.checkError(this)) {
         ;
      }
   }

   public void applyMotionAndFastPlace() {
      if (mc.currentScreen == null && !mc.thePlayer.capabilities.isFlying) {
         ItemStack var1 = mc.thePlayer.getHeldItem();
         if (var1 != null && var1.getItem() instanceof ItemBlock) {
            if (fastPlaceOnJump.getValue() && !ModuleManager.isEnabled(ModuleManager.fastPlace) && Mouse.isButtonDown(1)) {
               if (!(mc.thePlayer.motionY > 0.0)) {
                  if (!pitchCheck.getValue()) {
                     setRightClickDelay(1000);
                  }
               } else {
                  setRightClickDelay(1);
               }
            }

            if (motion.getValue() != 1.0 && mc.thePlayer.onGround && PlayerUtils.isMoving() && (!pitchCheck.getValue() || mc.thePlayer.rotationPitch >= 70.0F)) {
               PlayerUtils.scaleHorizontalMotion(motion.getValue());
            }
         }
      }
   }

   public AutoPlace() {
      super("AutoPlace", Category.player, 0);
      this.addSetting(description = new TextSetting("Best with safewalk."));
      this.addSetting(frameDelay = new SliderSetting("Frame delay", 6.0, 0.0, 30.0, 1.0));
      this.addSetting(minPlaceDelay = new SliderSetting("Min place delay", "ms", 60.0, 25.0, 500.0, 5.0));
      this.addSetting(minPostDelay = new SliderSetting("Min post delay", "ms", 0.0, 0.0, 50.0, 1.0));
      this.addSetting(motion = new SliderSetting("Motion", "x", 1.0, 0.5, 1.2, 0.01));
      this.addSetting(delayUntilPre = new ButtonSetting("Delay until pre", false));
      this.addSetting(disableLeft = new ButtonSetting("Disable left", false));
      this.addSetting(holdRight = new ButtonSetting("Hold right", true));
      this.addSetting(fastPlaceOnJump = new ButtonSetting("Fast place on jump", true));
      this.addSetting(pitchCheck = new ButtonSetting("Pitch check", false));
      this.addSetting(silentSwing = new ButtonSetting("Silent swing", false));
   }

   public static boolean consumePlacementSkip() {
      if (!cancelNextPlacePacket) {
         return true;
      }

      cancelNextPlacePacket = false;
      return false;
   }

   static boolean canAutoPlace() {
      if (!ClientUtils.isInGame() || mc.currentScreen != null || mc.thePlayer.capabilities.isFlying) {
         return false;
      } else if (!PlayerUtils.isHoldingBlock()) {
         return false;
      } else if (delayUntilPre.getValue() && placingBlock) {
         return false;
      } else if (disableLeft.getValue() && Mouse.isButtonDown(0)) {
         return false;
      } else {
         return holdRight.getValue() && !Mouse.isButtonDown(1) ? false : !pitchCheck.getValue() || !(mc.thePlayer.rotationPitch < 70.0F);
      }
   }

   public static boolean allowPlacementPacket(C08PacketPlayerBlockPlacement var0) {
      if (var0.getStack() != null && var0.getStack().getItem() instanceof ItemBlock) {
         if (var0.getPlacedBlockDirection() != 255) {
            if (placingBlock && delayUntilPre.getValue()) {
               pendingPlacePacket = var0;
               return false;
            }
         } else if (System.currentTimeMillis() - lastPlaceTime <= 50L || Math.random() >= 0.5) {
            return false;
         }
      }

      return true;
   }

   void resetState() {
      this.lastPlacedPos = null;
      currentTarget = null;
      lastPlaceTime = 0L;
      this.frameTicks = 0;
      lastPostTime = 0L;
      cancelNextPlacePacket = false;
      breakingBlock = false;
      placingBlock = false;
      pendingPlacePacket = null;
   }

   @Override
   public void onSettingsChanged() {
      if (this.lastFrameDelay != frameDelay.getValue()) {
         this.resetState();
         this.lastFrameDelay = frameDelay.getValue();
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public void onDrawBlockHighlight(DrawBlockHighlightEvent var1) {
      if (canAutoPlace()) {
         MovingObjectPosition var2 = mc.objectMouseOver;
         if (var2 != null && var2.typeOfHit == MovingObjectType.BLOCK && var2.sideHit != EnumFacing.UP && var2.sideHit != EnumFacing.DOWN) {
            long var3 = System.currentTimeMillis();
            if (!(var3 - lastPostTime < minPostDelay.getValue())) {
               if (currentTarget != null && this.frameTicks < frameDelay.getValue()) {
                  this.frameTicks++;
               } else {
                  currentTarget = var2;
                  if (!(var3 - lastPlaceTime < minPlaceDelay.getValue())) {
                     BlockPos var5 = var2.getBlockPos();
                     if (this.lastPlacedPos == null || !BlockUtils.isSameBlockPos(var5, this.lastPlacedPos)) {
                        if (mc.thePlayer.isSneaking() || !BlockUtils.isInteractiveBlock(BlockUtils.getBlock(var5))) {
                           lastPlaceTime = var3;
                           placingBlock = true;
                           if (mc.playerController.onPlayerRightClick(mc.thePlayer, mc.theWorld, mc.thePlayer.getHeldItem(), var5, var2.sideHit, var2.hitVec)) {
                              ClientUtils.setMouseButtonState(1, true);
                              if (!delayUntilPre.getValue()) {
                                 PlayerUtils.swingItem(silentSwing.getValue(), true);
                              }

                              ClientUtils.setMouseButtonState(1, false);
                              this.lastPlacedPos = var5;
                              this.frameTicks = 0;
                           }

                           placingBlock = false;
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public static void updateAutoPlace(PlayerMotion var0) {
      if (mc.currentScreen == null && !mc.thePlayer.capabilities.isFlying) {
         if (PlayerUtils.isHoldingBlock()) {
            if (delayUntilPre.getValue() && pendingPlacePacket != null) {
               if (PacketUtils.canUseItem()) {
                  PacketUtils.sendClientPacket(pendingPlacePacket);
                  PlayerUtils.swingItem(silentSwing.getValue(), true);
               }

               pendingPlacePacket = null;
            }

            if (fastPlaceOnJump.getValue() && !ModuleManager.isEnabled(ModuleManager.fastPlace) && Mouse.isButtonDown(1)) {
               if (!(mc.thePlayer.motionY > 0.0)) {
                  if (!pitchCheck.getValue()) {
                     setRightClickDelay(1000);
                  }
               } else {
                  setRightClickDelay(1);
               }
            }

            if (motion.isModified() && mc.thePlayer.onGround && PlayerUtils.isMoving() && (!pitchCheck.getValue() || mc.thePlayer.rotationPitch >= 70.0F)) {
               PlayerUtils.scaleHorizontalMotion(motion.getValue());
            }
         }
      }
   }

   static void setRightClickDelay(int var0) {
      if (FastPlace.rightClickDelayTimerField != null) {
         try {
            FastPlace.rightClickDelayTimerField.set(mc, var0);
         } catch (IllegalAccessException | IndexOutOfBoundsException var2) {
         }
      }
   }

   public static boolean processDiggingPacket(C07PacketPlayerDigging var0) {
      if (!disableLeft.getValue()) {
         if (canAutoPlace() && Mouse.isButtonDown(0)) {
            if (var0.getStatus() == Action.START_DESTROY_BLOCK) {
               cancelNextPlacePacket = true;
               breakingBlock = true;
               return false;
            }

            if (var0.getStatus() == Action.STOP_DESTROY_BLOCK || var0.getStatus() == Action.ABORT_DESTROY_BLOCK) {
               breakingBlock = false;
               return false;
            }
         } else if (breakingBlock && var0.getStatus() == Action.ABORT_DESTROY_BLOCK) {
            breakingBlock = false;
            return false;
         }
      }

      return true;
   }

   @Override
   public void onDisable() {
      if (holdRight.getValue()) {
         setRightClickDelay(4);
      }

      this.resetState();
   }

   public static void recordPostPlaceDelay() {
      if (minPostDelay.getValue() > 0.0) {
         lastPostTime = System.currentTimeMillis();
      }
   }
}
