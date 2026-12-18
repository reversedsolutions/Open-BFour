package keystrokesmod.module.combat;

import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.module.world.AntiBot;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.PlayerUtils;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class TPAura extends Module {
   public double offsetX = 0.0;
   public static ButtonSetting weaponOnly;
   public double offsetZ;
   public double offsetY = 0.0;
   public static SliderSetting range;

   void randomizeOffsets() {
      this.offsetX = ClientUtils.randomInt(-15, 15) / 10.0;
      this.offsetY = ClientUtils.randomInt(10, 15) / 10.0;
      this.offsetZ = ClientUtils.randomInt(-15, 15) / 10.0;
   }

   @Override
   public void onEnable() {
      if (range.getValue() != 0.0) {
         this.randomizeOffsets();
      } else {
         ClientUtils.sendMessage("&cTPAura range values are set to 0.");
         this.disable();
      }
   }

   public TPAura() {
      super("TPAura", Category.combat, 0);
      this.offsetZ = 0.0;
      this.addSetting(range = new SliderSetting("Range", 0.0, 0.0, 50.0, 1.0));
      this.addSetting(weaponOnly = new ButtonSetting("Weapon only", false));
   }

   @SubscribeEvent
   public void onLivingUpdate(LivingUpdateEvent var1) {
      if (ClientUtils.isInGame() && mc.thePlayer.maxHurtTime > 0 && mc.thePlayer.hurtTime == mc.thePlayer.maxHurtTime) {
         this.randomizeOffsets();
      }
   }

   @Override
   public void onUpdate() {
      if (!weaponOnly.getValue() || ClientUtils.isHoldingWeapon()) {
         for (EntityPlayer var2 : mc.theWorld.playerEntities) {
            if (var2 != mc.thePlayer
               && var2.deathTime == 0
               && !(mc.thePlayer.getDistanceToEntity(var2) > range.getValue())
               && !AntiBot.isPitSpawnPlayer(var2)
               && !AntiBot.isBotEntity(var2)) {
               mc.thePlayer.setPosition(var2.posX + this.offsetX, var2.posY + this.offsetY, var2.posZ + this.offsetZ);
               PlayerUtils.attackEntity(var2, false);
               break;
            }
         }
      }
   }
}
