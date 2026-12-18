package keystrokesmod.module.combat;

import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.module.setting.TextSetting;
import keystrokesmod.unnamed.PlayerUtils;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.network.play.server.S27PacketExplosion;
import net.minecraft.potion.Potion;

public class JumpReset extends Module {
   public static SliderSetting chance;
   public static TextSetting description;
   public static boolean recentExplosion;
   public static SliderSetting jumpMotion;

   @Override
   public void onUpdate() {
      recentExplosion = false;
   }

   public static void onExplosionPacket(S27PacketExplosion var0) {
      if (!(mc.thePlayer.getDistanceSq(var0.getX(), var0.getY(), var0.getZ()) > 36.0)) {
         recentExplosion = true;
      }
   }

   static boolean rollChance() {
      if (chance.getValue() != 100.0) {
         double var0 = Math.random();
         if (var0 >= chance.getValue() / 100.0) {
            return false;
         }
      }

      return true;
   }

   public static boolean onVelocityPacket(S12PacketEntityVelocity var0) {
      if (!recentExplosion
         && mc.thePlayer.onGround
         && !PlayerUtils.isInLiquid()
         && mc.thePlayer.isSprinting()
         && mc.thePlayer.hurtTime <= 1
         && var0.getMotionY() > 0
         && !mc.thePlayer.isPotionActive(Potion.jump)
         && rollChance()) {
         mc.thePlayer.setVelocity(var0.getMotionX() / 8000.0, var0.getMotionY() / 8000.0, var0.getMotionZ() / 8000.0);
         PlayerUtils.jump();
         if (jumpMotion.isModified()) {
            mc.thePlayer.motionY = jumpMotion.getValue();
         }

         return true;
      } else {
         return false;
      }
   }

   public JumpReset() {
      super("Jump Reset", Category.combat, 0);
      this.addSetting(description = new TextSetting("Vanilla is 0.42 motion."));
      this.addSetting(chance = new SliderSetting("Chance", "%", 80.0, 0.0, 100.0, 1.0));
      this.addSetting(jumpMotion = new SliderSetting("Jump motion", 0.42, 0.0, 0.6, 0.01));
   }

   @Override
   public String getInfo() {
      return chance.getValueString();
   }

   @Override
   public void onDisable() {
      recentExplosion = false;
   }
}
