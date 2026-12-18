package keystrokesmod.module.fun;

import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.unnamed.RotationUtils;

public class Spin extends Module {
   public static SliderSetting rotationYaw;
   public float startYaw;
   public static SliderSetting speed;

   @Override
   public void onEnable() {
      this.startYaw = mc.thePlayer.rotationYaw;
   }

   public Spin() {
      super("Spin", Category.fun, 0);
      this.addSetting(rotationYaw = new SliderSetting("Rotation yaw", 360.0, 30.0, 360.0, 1.0));
      this.addSetting(speed = new SliderSetting("Speed", 25.0, 1.0, 80.0, 1.0));
   }

   @Override
   public void onUpdate() {
      double var1 = this.startYaw + rotationYaw.getValue() - mc.thePlayer.rotationYaw;
      if (!(var1 < speed.getValue())) {
         mc.thePlayer.rotationYaw = (float)(mc.thePlayer.rotationYaw + (speed.getValue() + RotationUtils.randomOffset()));
         if (mc.thePlayer.rotationYaw >= this.startYaw + rotationYaw.getValue()) {
            this.disable();
         }
      } else {
         mc.thePlayer.rotationYaw = (float)(mc.thePlayer.rotationYaw + (var1 + RotationUtils.randomOffset()));
         this.disable();
      }
   }
}
