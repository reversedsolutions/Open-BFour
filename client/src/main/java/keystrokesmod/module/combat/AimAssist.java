package keystrokesmod.module.combat;

import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.module.world.AntiBot;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.PlayerUtils;
import keystrokesmod.unnamed.RotationUtils;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;

public class AimAssist extends Module {
   public static ButtonSetting weaponOnly;
   public static SliderSetting speed;
   public static ButtonSetting aimInvis;
   public static ButtonSetting blatantMode;
   public static SliderSetting distance;
   public static ButtonSetting ignoreTeammates;
   public static ButtonSetting clickAim;
   public static SliderSetting fov;

   public AimAssist() {
      super("AimAssist", Category.combat, 0);
      this.addSetting(speed = new SliderSetting("Speed", 45.0, 1.0, 100.0, 1.0));
      this.addSetting(fov = new SliderSetting("FOV", 90.0, 15.0, 180.0, 1.0));
      this.addSetting(distance = new SliderSetting("Distance", 4.5, 1.0, 10.0, 0.5));
      this.addSetting(clickAim = new ButtonSetting("Click aim", true));
      this.addSetting(weaponOnly = new ButtonSetting("Weapon only", false));
      this.addSetting(aimInvis = new ButtonSetting("Aim invis", false));
      this.addSetting(blatantMode = new ButtonSetting("Blatant mode", false));
      this.addSetting(ignoreTeammates = new ButtonSetting("Ignore teammates", false));
   }

   @Override
   public void onUpdate() {
      if (mc.currentScreen == null && mc.inGameHasFocus) {
         if (!weaponOnly.getValue() || ClientUtils.isHoldingWeapon()) {
            if (!clickAim.getValue() || ClientUtils.isLeftClickHeld()) {
               Entity var1 = this.findTarget();
               if (var1 != null) {
                  if (!blatantMode.getValue()) {
                     double var2 = ClientUtils.getYawToEntity(var1);
                     if (var2 > 1.0 || var2 < -1.0) {
                        float var4 = (float)(-(var2 / (101.0 - speed.getValue())));
                        mc.thePlayer.rotationYaw += var4;
                     }
                  } else {
                     RotationUtils.setRotationsToEntity(var1);
                  }
               }
            }
         }
      }
   }

   Entity findTarget() {
      int var1 = (int)fov.getValue();

      for (EntityPlayer var3 : mc.theWorld.playerEntities) {
         if (var3 != mc.thePlayer
            && var3.deathTime == 0
            && (aimInvis.getValue() || !var3.isInvisible())
            && !(mc.thePlayer.getDistanceToEntity(var3) > distance.getValue())
            && !AntiBot.isPitSpawnPlayer(var3)
            && !AntiBot.isBotEntity(var3)
            && (!ignoreTeammates.getValue() || !PlayerUtils.isSameTeam(var3))
            && (blatantMode.getValue() || PlayerUtils.isFacingEntity(var1, var3))) {
            return var3;
         }
      }

      return null;
   }
}
