package keystrokesmod.module.combat;

import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.module.setting.TextSetting;
import net.minecraft.entity.Entity;

public class Reduce extends Module {
   public static SliderSetting chance;
   public static TextSetting description;
   public static SliderSetting attackReduction;

   public static void onAttackSlowdown(Entity var0) {
      if (chance.getValue() != 100.0) {
         double var1 = Math.random();
         if (var1 >= chance.getValue() / 100.0) {
            mc.thePlayer.motionX *= 0.6;
            mc.thePlayer.motionZ *= 0.6;
            return;
         }
      }

      double var3 = (100.0 - (float)attackReduction.getValue()) / 100.0;
      mc.thePlayer.motionX *= var3;
      mc.thePlayer.motionZ *= var3;
      mc.thePlayer.setSprinting(false);
   }

   public Reduce() {
      super("Reduce", Category.combat, 0);
      this.addSetting(description = new TextSetting("Overrides KeepSprint."));
      this.addSetting(attackReduction = new SliderSetting("Attack reduction", "%", 60.0, 60.0, 100.0, 0.5));
      this.addSetting(chance = new SliderSetting("Chance", "%", 100.0, 0.0, 100.0, 1.0));
   }
}
