package keystrokesmod.module.combat;

import java.util.HashMap;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.movement.Sprint;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.module.setting.TextSetting;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.KeystrokesMod;
import keystrokesmod.unnamed.ModuleManager;
import keystrokesmod.unnamed.PlayerMotion;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class WTap extends Module {
   public static ButtonSetting playersOnly;
   public static TextSetting description;
   public long cooldownMs = 200L;
   public static ButtonSetting resetSprintMotion;
   public static boolean sprintReset = false;
   public HashMap<Integer, Long> lastTapTimes = new HashMap<>();
   public static SliderSetting chance;

   @SubscribeEvent
   public void onAttackEntity(AttackEntityEvent var1) {
      if (ClientUtils.isInGame() && var1.entityPlayer == mc.thePlayer && mc.thePlayer.isSprinting()) {
         if (!playersOnly.getValue()) {
            if (!(var1.target instanceof EntityLivingBase)) {
               return;
            }
         } else {
            if (!(var1.target instanceof EntityPlayer)) {
               return;
            }

            EntityPlayer var2 = (EntityPlayer)var1.target;
            if (var2.maxHurtTime == 0 || var2.hurtTime > 3) {
               return;
            }
         }

         if (((EntityLivingBase)var1.target).deathTime == 0) {
            long var5 = System.currentTimeMillis();
            Long var4 = this.lastTapTimes.get(var1.target.getEntityId());
            if (var4 == null || ClientUtils.absDiff(var4, var5) > 200L) {
               if (this.rollChance()) {
                  this.lastTapTimes.put(var1.target.getEntityId(), var5);
                  sprintReset = true;
                  if (resetSprintMotion.getValue()) {
                     Sprint.setSprintKey(false);
                     mc.thePlayer.setSprinting(false);
                  }

                  if (KeystrokesMod.debugMode) {
                     ClientUtils.sendDebugMessage(ModuleManager.wTap, "&7setting sprint state for target: &d" + var1.target.getEntityId());
                  }
               }
            }
         }
      }
   }

   public WTap() {
      super("WTap", Category.combat, 0);
      this.addSetting(description = new TextSetting("Requires toggle sprint."));
      this.addSetting(chance = new SliderSetting("Chance", "%", 80.0, 0.0, 100.0, 1.0));
      this.addSetting(playersOnly = new ButtonSetting("Players only", true));
      this.addSetting(resetSprintMotion = new ButtonSetting("Reset sprint motion", true));
   }

   public static void clearSprintInput(PlayerMotion var0) {
      if (sprintReset) {
         sprintReset = false;
         var0.sprinting = false;
      }
   }

   @Override
   public void onDisable() {
      sprintReset = false;
      this.lastTapTimes.clear();
   }

   @Override
   public String getInfo() {
      return chance.getValueString();
   }

   boolean rollChance() {
      if (chance.getValue() != 100.0) {
         double var1 = Math.random();
         if (var1 >= chance.getValue() / 100.0) {
            return false;
         }
      }

      return true;
   }
}
