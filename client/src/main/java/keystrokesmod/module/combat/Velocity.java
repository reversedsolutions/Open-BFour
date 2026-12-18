package keystrokesmod.module.combat;

import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.KeystrokesMod;
import keystrokesmod.unnamed.ModuleManager;
import keystrokesmod.unnamed.PlayerUtils;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class Velocity extends Module {
   public static ButtonSetting onlyWhileTargeting;
   public static SliderSetting vertical;
   public static SliderSetting horizontal;
   public static SliderSetting chance;
   public static ButtonSetting disableWhileHoldingS;

   boolean rollChance() {
      return chance.getValue() == 100.0 || !(Math.random() >= chance.getValue() / 100.0);
   }

   @SubscribeEvent
   public void onLivingUpdate(LivingUpdateEvent var1) {
      if (var1.entity == mc.thePlayer && ClientUtils.isInGame()) {
         if (!ModuleManager.isEnabled(ModuleManager.antiKnockback)) {
            if (mc.thePlayer.maxHurtTime > 0 && mc.thePlayer.hurtTime == mc.thePlayer.maxHurtTime) {
               if (ClientUtils.absDiff(PlayerUtils.lastFireballInteractTime, System.currentTimeMillis()) < 400L) {
                  if (KeystrokesMod.debugMode) {
                     ClientUtils.sendDebugMessage(
                        ModuleManager.velocity,
                        "&7skipping velocity, interact fireball sent &b"
                           + ClientUtils.absDiff(PlayerUtils.lastFireballInteractTime, System.currentTimeMillis())
                           + "&7ms ago"
                     );
                  }
               } else if (!onlyWhileTargeting.getValue() || mc.objectMouseOver != null && mc.objectMouseOver.entityHit instanceof EntityPlayer) {
                  if (!disableWhileHoldingS.getValue() || !GameSettings.isKeyDown(mc.gameSettings.keyBindBack)) {
                     if (this.rollChance()) {
                        if (horizontal.getValue() != 100.0) {
                           double var2 = horizontal.getValue() / 100.0;
                           mc.thePlayer.motionX *= var2;
                           mc.thePlayer.motionZ *= var2;
                        }

                        if (vertical.getValue() != 100.0) {
                           mc.thePlayer.motionY = mc.thePlayer.motionY * (vertical.getValue() / 100.0);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @Override
   public String getInfo() {
      return horizontal.getValueString() + " " + vertical.getValueString();
   }

   public Velocity() {
      super("Velocity", Category.combat, 0);
      this.addSetting(horizontal = new SliderSetting("Horizontal", "%", 100.0, 0.0, 100.0, 1.0));
      this.addSetting(vertical = new SliderSetting("Vertical", "%", 100.0, 0.0, 100.0, 1.0));
      this.addSetting(chance = new SliderSetting("Chance", "%", 100.0, 0.0, 100.0, 1.0));
      this.addSetting(onlyWhileTargeting = new ButtonSetting("Only while targeting", false));
      this.addSetting(disableWhileHoldingS = new ButtonSetting("Disable while holding S", false));
   }
}
