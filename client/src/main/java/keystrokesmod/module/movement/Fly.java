package keystrokesmod.module.movement;

import keystrokesmod.enums.FlyMode;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.player.Freecam;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.FlyModeSwitchMap;
import keystrokesmod.unnamed.PlayerUtils;
import keystrokesmod.unnamed.RenderUtils;
import net.minecraft.client.settings.GameSettings;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.Phase;
import net.minecraftforge.fml.common.gameevent.TickEvent.RenderTickEvent;

public class Fly extends Module {
   public static FlyMode flyMode = FlyMode.Vanilla;
   public static SliderSetting horizontalSpeed;
   public static SliderSetting fly;
   public float vanillaFlySpeed = 0.05F;
   public static ButtonSetting stopMotion;
   public static SliderSetting verticalSpeed;
   public boolean wasFlying;
   public static ButtonSetting showBPS;

   public Fly() {
      super("Fly", Category.movement, 0);
      this.addSetting(fly = new SliderSetting("Fly", FlyMode.valuesCache, Enum::name, flyMode.ordinal()));
      this.addSetting(horizontalSpeed = new SliderSetting("Horizontal speed", 2.0, 1.0, 9.0, 0.1));
      this.addSetting(verticalSpeed = new SliderSetting("Vertical speed", 2.0, 1.0, 9.0, 0.1));
      this.addSetting(showBPS = new ButtonSetting("Show BPS", false));
      this.addSetting(stopMotion = new ButtonSetting("Stop motion", false));
   }

   @Override
   public void onSettingsChanged() {
      flyMode = FlyMode.valuesCache[fly.getValueInt()];
   }

   @Override
   public void onDisable() {
      if (!mc.thePlayer.capabilities.allowFlying) {
         mc.thePlayer.capabilities.isFlying = false;
      } else {
         mc.thePlayer.capabilities.isFlying = this.wasFlying;
      }

      this.wasFlying = false;
      if (flyMode == FlyMode.Vanilla) {
         mc.thePlayer.capabilities.setFlySpeed(this.vanillaFlySpeed);
      }

      if (stopMotion.getValue()) {
         mc.thePlayer.motionX = mc.thePlayer.motionY = mc.thePlayer.motionZ = 0.0;
      }
   }

   @Override
   public void onEnable() {
      if (Freecam.cameraEntity != null) {
         ClientUtils.sendMessage("&cCannot enable while using Freecam!");
         this.disable();
      } else {
         this.wasFlying = mc.thePlayer.capabilities.isFlying;
      }
   }

   @Override
   public void onUpdate() {
      switch (FlyModeSwitchMap.flyModeMap[flyMode.ordinal()]) {
         case 1:
            mc.thePlayer.capabilities.setFlySpeed((float)(this.vanillaFlySpeed * horizontalSpeed.getValue()));
            mc.thePlayer.capabilities.isFlying = true;
            break;
         case 2:
            mc.thePlayer.motionY = 0.0;
            if (PlayerUtils.isJumpKeyDown()) {
               mc.thePlayer.motionY = mc.thePlayer.motionY + 0.5 * verticalSpeed.getValue();
            }

            if (GameSettings.isKeyDown(mc.gameSettings.keyBindSneak)) {
               mc.thePlayer.motionY = mc.thePlayer.motionY - 0.5 * verticalSpeed.getValue();
            }

            if (!PlayerUtils.isMoving()) {
               mc.thePlayer.motionX = mc.thePlayer.motionZ = 0.0;
            } else {
               ClientUtils.setMotionByMovement(0.7 * horizontalSpeed.getValue());
            }
      }
   }

   @SubscribeEvent
   public void onRenderTick(RenderTickEvent var1) {
      if (showBPS.getValue() && var1.phase == Phase.END && PlayerUtils.canRenderHud()) {
         RenderUtils.drawSpeedHud(true, false);
      }
   }
}
