package keystrokesmod.module.player;

import keystrokesmod.enums.AntiAfkMode;
import keystrokesmod.enums.AntiAfkSpin;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.unnamed.AntiAfkSwitchMaps;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.KeystrokesMod;
import keystrokesmod.unnamed.ModuleManager;
import keystrokesmod.unnamed.PlayerUtils;
import keystrokesmod.unnamed.RotationUtils;
import net.minecraft.client.settings.KeyBinding;

public class AntiAFK extends Module {
   public static ButtonSetting jumpOnlyWhenCollided;
   public static AntiAfkSpin spinMode = AntiAfkSpin.None;
   public static AntiAfkMode[] afkModes = AntiAfkMode.getValues();
   public static SliderSetting spin;
   public static ButtonSetting randomizeDelta;
   public static ButtonSetting jump;
   public static AntiAfkMode afkMode = AntiAfkMode.None;
   public static SliderSetting minimumDelayTicks;
   public static SliderSetting maximumDelayTicks;
   public static AntiAfkSpin[] spinModes = AntiAfkSpin.getValues();
   public static SliderSetting afk;
   public static ButtonSetting swapItem;
   public boolean directionToggle;
   public static ButtonSetting randomizePitch;
   public static ButtonSetting randomClicks;
   public int ticksUntilNextAction;

   double randomPitchDelta() {
      int var1 = !ClientUtils.getRandom().nextBoolean() ? -1 : 1;
      if (randomizeDelta.getValue()) {
         double var2 = ClientUtils.randomInt(100, 500) / 100.0;
         if (var2 % 1.0 == 0.0) {
            var2 += ClientUtils.randomInt(1, 10) / 10.0 * var1;
         }

         return var2 * var1;
      } else {
         return 2 * var1;
      }
   }

   @Override
   public void onEnable() {
      this.ticksUntilNextAction = this.getRandomDelayTicks();
      this.directionToggle = ClientUtils.getRandom().nextBoolean();
   }

   int getRandomDelayTicks() {
      return minimumDelayTicks.getValue() != maximumDelayTicks.getValue()
         ? ClientUtils.randomInt((int)minimumDelayTicks.getValue(), (int)maximumDelayTicks.getValue())
         : (int)minimumDelayTicks.getValue();
   }

   void applyRandomPitch() {
      if (randomizePitch.getValue()) {
         mc.thePlayer.rotationPitch = RotationUtils.clampPitch((float)(mc.thePlayer.rotationPitch + this.randomPitchDelta()));
      }
   }

   @Override
   public void onDisable() {
      this.resetMovementKeys(afkMode);
   }

   public static void tryJump() {
      if (jump.getValue() && (!jumpOnlyWhenCollided.getValue() || mc.thePlayer.isCollidedHorizontally)) {
         PlayerUtils.setJumpInput(true);
      }
   }

   public AntiAFK() {
      super("AntiAFK", Category.player, 0);
      this.addSetting(afk = new SliderSetting("AFK", afkModes, Enum::name, 0.0));
      this.addSetting(jump = new ButtonSetting("Jump", false));
      this.addSetting(jumpOnlyWhenCollided = new ButtonSetting("Jump only when collided", false));
      this.addSetting(randomClicks = new ButtonSetting("Random clicks", false));
      this.addSetting(swapItem = new ButtonSetting("Swap item", false));
      this.addSetting(spin = new SliderSetting("Spin", spinModes, Enum::name, 0.0));
      this.addSetting(randomizeDelta = new ButtonSetting("Randomize delta", true));
      this.addSetting(randomizePitch = new ButtonSetting("Randomize pitch", true));
      this.addSetting(minimumDelayTicks = new SliderSetting("Minimum delay ticks", 10.0, 4.0, 160.0, 2.0));
      this.addSetting(maximumDelayTicks = new SliderSetting("Maximum delay ticks", 80.0, 4.0, 160.0, 2.0));
   }

   @Override
   public void onSettingsChanged() {
      ClientUtils.sortMinMax(minimumDelayTicks, maximumDelayTicks);
      if (afkMode.ordinal() != afk.getValue()) {
         if (this.isEnabled()) {
            this.resetMovementKeys(afkMode);
         }

         afkMode = afkModes[afk.getValueInt()];
      }

      spinMode = spinModes[spin.getValueInt()];
   }

   double randomYawDelta(boolean var1) {
      int var2 = !var1 ? -1 : 1;
      if (randomizeDelta.getValue()) {
         double var3 = ClientUtils.randomInt(100, 1000) / 100.0;
         if (var3 % 1.0 == 0.0) {
            var3 += ClientUtils.randomInt(1, 10) / 10.0 * var2;
         }

         return var3 * var2;
      } else {
         return 3 * var2;
      }
   }

   @Override
   public void onUpdate() {
      if (!PlayerUtils.isInventoryOpen()) {
         this.ticksUntilNextAction--;
         switch (AntiAfkSwitchMaps.afkModeSwitchMap[afkMode.ordinal()]) {
            case 1:
               KeyBinding.setKeyBindState(mc.gameSettings.keyBindRight.getKeyCode(), this.directionToggle);
               KeyBinding.setKeyBindState(mc.gameSettings.keyBindLeft.getKeyCode(), !this.directionToggle);
               break;
            case 2:
               KeyBinding.setKeyBindState(mc.gameSettings.keyBindForward.getKeyCode(), true);
               break;
            case 3:
               KeyBinding.setKeyBindState(mc.gameSettings.keyBindBack.getKeyCode(), true);
               break;
            case 4:
               if (!this.directionToggle) {
                  KeyBinding.setKeyBindState(mc.gameSettings.keyBindBack.getKeyCode(), ClientUtils.getRandom().nextBoolean());
                  KeyBinding.setKeyBindState(mc.gameSettings.keyBindLeft.getKeyCode(), ClientUtils.getRandom().nextBoolean());
               } else {
                  KeyBinding.setKeyBindState(mc.gameSettings.keyBindForward.getKeyCode(), ClientUtils.getRandom().nextBoolean());
                  KeyBinding.setKeyBindState(mc.gameSettings.keyBindRight.getKeyCode(), ClientUtils.getRandom().nextBoolean());
               }
         }

         switch (AntiAfkSwitchMaps.spinSwitchMap[spinMode.ordinal()]) {
            case 1:
               mc.thePlayer.rotationYaw = (float)(mc.thePlayer.rotationYaw + this.randomYawDelta(this.directionToggle));
               this.applyRandomPitch();
               break;
            case 2:
               mc.thePlayer.rotationYaw = (float)(mc.thePlayer.rotationYaw + this.randomYawDelta(true));
               this.applyRandomPitch();
               break;
            case 3:
               mc.thePlayer.rotationYaw = (float)(mc.thePlayer.rotationYaw + this.randomYawDelta(false));
               this.applyRandomPitch();
         }

         if (this.ticksUntilNextAction == 0) {
            if (swapItem.getValue()) {
               mc.thePlayer.inventory.currentItem = ClientUtils.randomInt(0, 8);
            }

            if (randomClicks.getValue()) {
               PlayerUtils.clickMouse();
            }

            this.ticksUntilNextAction = this.getRandomDelayTicks();
            this.directionToggle = !this.directionToggle;
            if (KeystrokesMod.debugMode) {
               ClientUtils.sendDebugMessage(
                  ModuleManager.antiAfk, "&7Set next action to &b" + this.ticksUntilNextAction + " &7and boolean to &b" + this.directionToggle
               );
            }
         }
      }
   }

   @Override
   public String getInfo() {
      if (afkMode == AntiAfkMode.None) {
         if (spinMode != AntiAfkSpin.None) {
            return spin.getValueString();
         }

         if (jump.getValue()) {
            return "Jump";
         }

         if (randomClicks.getValue()) {
            return "Click";
         }

         if (swapItem.getValue()) {
            return "Swap";
         }
      }

      return afk.getValueString();
   }

   void resetMovementKeys(AntiAfkMode var1) {
      switch (AntiAfkSwitchMaps.afkModeSwitchMap[var1.ordinal()]) {
         case 1:
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindRight.getKeyCode(), false);
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindLeft.getKeyCode(), false);
            break;
         case 2:
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindForward.getKeyCode(), false);
            break;
         case 3:
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindBack.getKeyCode(), false);
            break;
         case 4:
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindForward.getKeyCode(), false);
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindBack.getKeyCode(), false);
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindRight.getKeyCode(), false);
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindLeft.getKeyCode(), false);
      }
   }
}
