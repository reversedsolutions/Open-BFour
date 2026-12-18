package keystrokesmod.module.render;

import keystrokesmod.enums.ReflectField;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.module.setting.TextSetting;
import keystrokesmod.unnamed.ModuleManager;

public class ExtendCamera extends Module {
   public static TextSetting vanillaDistanceNote;
   public static TextSetting description;
   public static SliderSetting distance;

   public static double getCameraDistance() {
      return !ModuleManager.extendCamera.isEnabled() ? 4.0 : distance.getValue();
   }

   public ExtendCamera() {
      super("ExtendCamera", Category.render, 0);
      this.addSetting(description = new TextSetting("Extends camera in third person."));
      this.addSetting(vanillaDistanceNote = new TextSetting("Vanilla is " + 4 + " blocks."));
      this.addSetting(distance = new SliderSetting("Distance", " blocks", 4.0, 1.0, 40.0, 0.5));
   }

   @Override
   public void onUpdate() {
      this.setThirdPersonDistance(distance.getValue());
   }

   @Override
   public void onDisable() {
      this.setThirdPersonDistance(4.0);
   }

   boolean setThirdPersonDistance(double var1) {
      try {
         ReflectField.thirdPersonDistance.get().setFloat(mc.entityRenderer, (float)var1);
         return true;
      } catch (Exception var4) {
         return false;
      }
   }
}
