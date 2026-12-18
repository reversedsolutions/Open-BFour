package keystrokesmod.module.movement;

import java.util.Arrays;
import java.util.List;
import keystrokesmod.enums.InvMoveChestMode;
import keystrokesmod.enums.InvMoveInventoryMode;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.player.Blink;
import keystrokesmod.module.player.InvManager;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.ModuleManager;
import keystrokesmod.unnamed.PacketUtils;
import keystrokesmod.unnamed.PlayerMotion;
import keystrokesmod.unnamed.PlayerUtils;
import keystrokesmod.unnamed.RotationManager;
import keystrokesmod.unnamed.RotationUtils;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.inventory.GuiBeacon;
import net.minecraft.client.gui.inventory.GuiBrewingStand;
import net.minecraft.client.gui.inventory.GuiChest;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.client.gui.inventory.GuiCrafting;
import net.minecraft.client.gui.inventory.GuiDispenser;
import net.minecraft.client.gui.inventory.GuiFurnace;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.network.play.client.C0DPacketCloseWindow;
import net.minecraft.network.play.client.C0EPacketClickWindow;
import net.minecraft.network.play.client.C16PacketClientStatus;
import net.minecraft.network.play.client.C16PacketClientStatus.EnumState;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.Phase;
import net.minecraftforge.fml.common.gameevent.TickEvent.RenderTickEvent;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;

public class InvMove extends Module {
   public static ButtonSetting slowMotionWhenNecessary;
   public static ButtonSetting modifyMotionAfterClick;
   public static SliderSetting chestOthers;
   public static ButtonSetting allowJumping;
   public static boolean windowClicked;
   public static boolean pendingRotationReset;
   public static C0DPacketCloseWindow pendingClosePacket;
   public static ButtonSetting onlyWithInventoryManager;
   public static int blinkCloseTicks;
   public static InvMoveChestMode chestMode = InvMoveChestMode.Vanilla;
   public static boolean blinkActive;
   public static List<KeyBinding> movementKeys = Arrays.asList(
      mc.gameSettings.keyBindForward,
      mc.gameSettings.keyBindBack,
      mc.gameSettings.keyBindRight,
      mc.gameSettings.keyBindLeft,
      mc.gameSettings.keyBindJump,
      mc.gameSettings.keyBindSneak
   );
   public static InvMoveInventoryMode inventoryMode = InvMoveInventoryMode.Vanilla;
   public static SliderSetting motion;
   public static SliderSetting inventory;
   public static ButtonSetting allowRotating;
   public static boolean mouseLookActive;
   public static ButtonSetting allowSprinting;
   public static float[] savedRotation = new float[]{0.0F, 100.0F};
   public static boolean pendingInventoryClose;

   public static float[] getSavedRotation() {
      return savedRotation[1] == 100.0F ? null : savedRotation;
   }

   public static boolean onClientStatusPacket(C16PacketClientStatus var0) {
      if (var0.getStatus() == EnumState.OPEN_INVENTORY_ACHIEVEMENT) {
         if (inventoryMode != InvMoveInventoryMode.Blink) {
            if (inventoryMode == InvMoveInventoryMode.Close) {
               return false;
            }
         } else if (!blinkActive) {
            blinkActive = true;
            Blink.enableBlink();
         }
      }

      return true;
   }

   public static boolean isInventoryOpen() {
      return mc.currentScreen instanceof GuiInventory;
   }

   @SubscribeEvent
   public void onGuiOpen(GuiOpenEvent var1) {
      if (var1.gui == null && (isInventoryOpen() || isContainerOpen() || isCreativeInventoryOpen())) {
         pendingRotationReset = true;
         updateMovementKeys(true, false);
      }
   }

   static void updateMovementKeys(boolean var0, boolean var1) {
      for (KeyBinding var3 : movementKeys) {
         if (var0 || !var1 || var3 != mc.gameSettings.keyBindSneak && (var3 != mc.gameSettings.keyBindJump || allowJumping.getValue())) {
            KeyBinding.setKeyBindState(var3.getKeyCode(), GameSettings.isKeyDown(var3));
         }
      }
   }

   static void rotateWithArrowKeys() {
      float var0 = 0.0F;
      float var1 = 0.0F;
      if (Keyboard.isKeyDown(205)) {
         var0 += 8.0F;
      }

      if (Keyboard.isKeyDown(203)) {
         var0 -= 8.0F;
      }

      if (Keyboard.isKeyDown(200)) {
         var1 -= 5.0F;
      }

      if (Keyboard.isKeyDown(208)) {
         var1 += 5.0F;
      }

      if (var0 != 0.0F) {
         var0 = (float)(var0 + (Math.random() - 0.5));
         mc.thePlayer.rotationYaw += var0;
      }

      if (var1 != 0.0F) {
         var1 = (float)(var1 + (Math.random() - 0.5));
         mc.thePlayer.rotationPitch = RotationUtils.clampPitch(mc.thePlayer.rotationPitch + var1);
      }
   }

   public static boolean isContainerOpen() {
      return isChestOpen()
         || mc.currentScreen instanceof GuiCrafting
         || mc.currentScreen instanceof GuiFurnace
         || mc.currentScreen instanceof GuiBeacon
         || mc.currentScreen instanceof GuiBrewingStand
         || mc.currentScreen instanceof GuiDispenser;
   }

   @Override
   public void onDisable() {
      if (blinkActive) {
         blinkActive = false;
         Blink.disableBlink();
      }

      mouseLookActive = false;
      pendingInventoryClose = false;
      pendingRotationReset = false;
      windowClicked = false;
      blinkCloseTicks = 0;
      savedRotation[1] = 100.0F;
      pendingClosePacket = null;
   }

   @SubscribeEvent
   public void onRenderTick(RenderTickEvent var1) {
      if (var1.phase == Phase.END && mouseLookActive) {
         if (Display.isActive()) {
            int var2 = Mouse.getX();
            int var3 = Mouse.getY();
            int var4 = mc.displayWidth / 2;
            int var5 = mc.displayHeight / 2;
            int var6 = var2 - var4;
            int var7 = var3 - var5;
            double var8 = mc.gameSettings.mouseSensitivity * 0.6 + 0.2;
            double var10 = var8 * var8 * var8 * 1.2;
            mc.thePlayer.rotationYaw = (float)(mc.thePlayer.rotationYaw + var6 * var10);
            mc.thePlayer.rotationPitch = (float)(mc.thePlayer.rotationPitch - var7 * var10);
            Mouse.setCursorPosition(var4, var5);
         }
      }
   }

   @SubscribeEvent
   public void onEntityJoinWorld(EntityJoinWorldEvent var1) {
      if (var1.entity == mc.thePlayer) {
         this.onDisable();
      }
   }

   static boolean isCreativeInventoryOpen() {
      return mc.currentScreen instanceof GuiContainerCreative;
   }

   public static boolean onCloseWindowPacket(C0DPacketCloseWindow var0) {
      windowClicked = false;
      if (inventoryMode != InvMoveInventoryMode.Blink && chestMode != InvMoveChestMode.Blink) {
         if (inventoryMode == InvMoveInventoryMode.Close && isInventoryOpen() && var0 != pendingClosePacket) {
            return false;
         }
      } else if (blinkActive) {
         blinkCloseTicks = 2;
      }

      return true;
   }

   public InvMove() {
      super("InvMove", Category.movement, 0);
      this.addSetting(inventory = new SliderSetting("Inventory", InvMoveInventoryMode.valuesCache, Enum::name, inventoryMode.ordinal()));
      this.addSetting(chestOthers = new SliderSetting("Chest & others", InvMoveChestMode.cachedValues, Enum::name, chestMode.ordinal()));
      this.addSetting(motion = new SliderSetting("Motion", "x", 1.0, 0.0, 1.0, 0.02));
      this.addSetting(modifyMotionAfterClick = new ButtonSetting("Modify motion after click", false));
      this.addSetting(slowMotionWhenNecessary = new ButtonSetting("Slow motion when necessary", false));
      this.addSetting(allowJumping = new ButtonSetting("Allow jumping", true));
      this.addSetting(allowRotating = new ButtonSetting("Allow rotating", true));
      this.addSetting(allowSprinting = new ButtonSetting("Allow sprinting", true));
      this.addSetting(onlyWithInventoryManager = new ButtonSetting("Only with inventory manager", false));
   }

   @Override
   public void onSettingsChanged() {
      inventoryMode = InvMoveInventoryMode.valuesCache[inventory.getValueInt()];
      chestMode = InvMoveChestMode.cachedValues[chestOthers.getValueInt()];
   }

   public static void onMoveInput(PlayerMotion var0) {
      if (blinkCloseTicks > 0 && --blinkCloseTicks == 0) {
         blinkActive = false;
         Blink.disableBlink();
      }

      if (pendingRotationReset) {
         pendingRotationReset = false;
         savedRotation[1] = 100.0F;
      }

      if (pendingInventoryClose) {
         pendingInventoryClose = false;
         PacketUtils.sendPacket(pendingClosePacket = new C0DPacketCloseWindow(0));
         var0.yaw = RotationManager.lastYaw;
         var0.pitch = RotationManager.lastPitch;
      }

      mouseLookActive = false;
      if (mc.currentScreen != null && !(mc.currentScreen instanceof GuiChat)) {
         if (PlayerUtils.isRavenGuiOpen()
            || !onlyWithInventoryManager.getValue()
            || ModuleManager.isEnabled(ModuleManager.invManager) && !InvManager.isInLobby()) {
            boolean var1 = true;
            if (!isInventoryOpen()) {
               if (!isContainerOpen()) {
                  if (isCreativeInventoryOpen()) {
                     return;
                  }

                  var1 = false;
               } else {
                  if (chestMode == InvMoveChestMode.Disabled) {
                     return;
                  }

                  if (onlyWithInventoryManager.getValue() && !InvManager.chestStealer.isModified()) {
                     return;
                  }

                  if (chestMode == InvMoveChestMode.Blink && !blinkActive) {
                     blinkActive = true;
                     Blink.enableBlink();
                  }
               }
            } else {
               if (inventoryMode == InvMoveInventoryMode.Disabled) {
                  return;
               }

               if (onlyWithInventoryManager.getValue()
                  && !InvManager.autoArmor.isModified()
                  && !InvManager.autoSort.isModified()
                  && !InvManager.inventoryCleaner.isModified()) {
                  return;
               }
            }

            if (var1) {
               if (savedRotation[1] == 100.0F) {
                  savedRotation[0] = mc.thePlayer.rotationYaw;
                  savedRotation[1] = mc.thePlayer.rotationPitch;
               }

               if (!allowSprinting.getValue()) {
                  PlayerUtils.resetSprintToggleTimer();
               }

               if (motion.isModified() && (!modifyMotionAfterClick.getValue() || windowClicked) && PlayerUtils.isMoving()) {
                  double var2 = motion.getValue();
                  if (slowMotionWhenNecessary.getValue()) {
                     if (!mc.thePlayer.onGround) {
                        var2 -= 0.2;
                        if (!allowSprinting.getValue()) {
                           var2 -= 0.05;
                        }
                     }

                     var2 -= PlayerUtils.getSpeedBoost(0.25);
                     var2 = Math.max(0.0, var2);
                  }

                  PlayerUtils.scaleHorizontalMotion(var2);
               }
            }

            updateMovementKeys(false, var1);
            if (allowRotating.getValue()) {
               rotateWithArrowKeys();
               if (ModuleManager.isEnabled(ModuleManager.invManager)
                  && isChestOpen()
                  && InvManager.chestStealer.isModified()
                  && InvManager.closeChest.getValue()
                  && (InvManager.stealFromCustomChests.getValue() || ClientUtils.getChestInventory().getName().contains("Chest"))) {
                  mouseLookActive = true;
               }
            }
         }
      }
   }

   public static boolean onClickWindowPacket(C0EPacketClickWindow var0) {
      if (inventoryMode == InvMoveInventoryMode.Close && !isContainerOpen()) {
         pendingInventoryClose = true;
         if (!blinkActive) {
            blinkActive = true;
            Blink.enableBlink();
            blinkCloseTicks = 3;
         }
      }

      windowClicked = true;
      return true;
   }

   static boolean isChestOpen() {
      return mc.currentScreen instanceof GuiChest;
   }
}
