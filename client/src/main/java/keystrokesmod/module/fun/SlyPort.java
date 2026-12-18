package keystrokesmod.module.fun;

import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.module.setting.TextSetting;
import keystrokesmod.module.world.AntiBot;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.RotationUtils;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.Vec3;

public class SlyPort extends Module {
   public static ButtonSetting aim;
   public static ButtonSetting playersOnly;
   public static TextSetting description;
   public static ButtonSetting playSound;
   public static SliderSetting range;

   @Override
   public void onEnable() {
      Entity var1 = this.findTarget();
      if (var1 != null) {
         this.teleportBehind(var1);
      }

      this.disable();
   }

   void teleportBehind(Entity var1) {
      if (playSound.getValue()) {
         ClientUtils.queueSound("mob.endermen.portal", 1.0F, 1.0F);
      }

      Vec3 var2 = var1.getLookVec();
      double var3 = var1.posX - var2.xCoord * 2.5;
      double var5 = var1.posZ - var2.zCoord * 2.5;
      mc.thePlayer.setPosition(var3, mc.thePlayer.posY, var5);
      if (aim.getValue()) {
         RotationUtils.setRotationsToEntityCurrent(var1);
      }
   }

   public SlyPort() {
      super(new char[]{'S', 'l', 'y', 'P', 'o', 'r', 't'}, Category.fun, 0);
      this.addSetting(description = new TextSetting("Teleport behind enemies."));
      this.addSetting(range = new SliderSetting("Range", 6.0, 2.0, 15.0, 1.0));
      this.addSetting(aim = new ButtonSetting("Aim", true));
      this.addSetting(playSound = new ButtonSetting("Play sound", true));
      this.addSetting(playersOnly = new ButtonSetting("Players only", true));
   }

   Entity findTarget() {
      Entity var1 = null;
      double var2 = Math.pow(range.getValue(), 2.0);
      double var4 = var2 + 1.0;

      for (Entity var7 : mc.theWorld.loadedEntityList) {
         if (var7 != mc.thePlayer
            && var7 instanceof EntityLivingBase
            && ((EntityLivingBase)var7).deathTime == 0
            && (!playersOnly.getValue() || var7 instanceof EntityPlayer)
            && !AntiBot.isBotEntity(var7)) {
            double var8 = mc.thePlayer.getDistanceSqToEntity(var7);
            if (!(var8 > var2) && !(var4 < var8)) {
               var4 = var8;
               var1 = var7;
            }
         }
      }

      return var1;
   }
}
