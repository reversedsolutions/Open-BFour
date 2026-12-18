package keystrokesmod.module.fun;

import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.SliderSetting;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.Vec3;

public class FlameTrail extends Module {
   public static SliderSetting flameLevel;

   public FlameTrail() {
      super("Flame trail", Category.fun, 0);
   }

   @Override
   public void onUpdate() {
      Vec3 var1 = mc.thePlayer.getLookVec();
      double var2 = mc.thePlayer.posX - var1.xCoord * 2.0;
      double var4 = mc.thePlayer.posY + (mc.thePlayer.getEyeHeight() - 0.2);
      double var6 = mc.thePlayer.posZ - var1.zCoord * 2.0;
      mc.thePlayer.worldObj.spawnParticle(EnumParticleTypes.FLAME, var2, var4, var6, 0.0, 0.0, 0.0, new int[]{0});
   }
}
