package keystrokesmod.module.movement;

import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.combat.KillAura;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.module.setting.TextSetting;
import keystrokesmod.unnamed.ModuleManager;
import net.minecraft.entity.Entity;
import net.minecraft.util.Vec3;

public class KeepSprint extends Module {
   public static ButtonSetting disableWhileJumping;
   public static SliderSetting slow;
   public static ButtonSetting onlyReduceReachHits;
   public static TextSetting description;

   public static void handleAttackSlowdown(Entity var0) {
      boolean var1 = false;
      boolean var2 = false;
      if (disableWhileJumping.getValue() && !mc.thePlayer.onGround) {
         var1 = true;
      } else if (onlyReduceReachHits.getValue() && !mc.thePlayer.capabilities.isCreativeMode) {
         double var3 = -1.0;
         Vec3 var5 = mc.thePlayer.getPositionEyes(1.0F);
         if (ModuleManager.isEnabled(ModuleManager.killAura) && KillAura.target != null) {
            var3 = var5.distanceTo(KillAura.target.getPositionEyes(1.0F));
         } else if (ModuleManager.isEnabled(ModuleManager.reach)) {
            var3 = var5.distanceTo(mc.objectMouseOver.hitVec);
         }

         if (var3 != -1.0 && var3 <= 3.0) {
            var1 = true;
         }
      }

      if (!var1) {
         float var6 = (100.0F - (float)slow.getValue()) / 100.0F;
         mc.thePlayer.motionX *= var6;
         mc.thePlayer.motionZ *= var6;
         if (var6 == 1.0F && ModuleManager.isEnabled(ModuleManager.sprint)) {
            var2 = true;
         }
      } else {
         mc.thePlayer.motionX *= 0.6;
         mc.thePlayer.motionZ *= 0.6;
      }

      mc.thePlayer.setSprinting(var2);
   }

   public KeepSprint() {
      super("KeepSprint", Category.movement, 0);
      this.addSetting(description = new TextSetting("Vanilla is 40% motion reduction."));
      this.addSetting(slow = new SliderSetting("Slow", "%", 40.0, 0.0, 40.0, 0.5));
      this.addSetting(disableWhileJumping = new ButtonSetting("Disable while jumping", false));
      this.addSetting(onlyReduceReachHits = new ButtonSetting("Only reduce reach hits", false));
   }
}
