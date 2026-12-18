package keystrokesmod.module.combat;

import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.module.world.AntiBot;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.ItemUtils;
import keystrokesmod.unnamed.KeystrokesMod;
import keystrokesmod.unnamed.ModuleManager;
import keystrokesmod.unnamed.PlayerUtils;
import keystrokesmod.unnamed.RotationUtils;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class RodAimbot extends Module {
   public static SliderSetting predictedTicks;
   public static SliderSetting fov;
   public static ButtonSetting aimInvis;
   public static boolean rodCastPending;
   public static EntityPlayer targetPlayer;
   public double rangeSq;
   public static boolean aimRequested;
   public static SliderSetting range;
   public double rangeValue;
   public static ButtonSetting ignoreTeammates;

   @Override
   public void onSettingsChanged() {
      if (this.rangeValue != range.getValue()) {
         this.rangeValue = range.getValue();
         this.rangeSq = this.rangeValue * this.rangeValue;
      }
   }

   public static float[] getRodRotations() {
      if (!aimRequested) {
         return null;
      } else {
         aimRequested = false;
         if (ItemUtils.isItem(mc.thePlayer.getHeldItem(), Items.fishing_rod)) {
            rodCastPending = true;
            return RotationUtils.getRotationsToEntityPredicted(targetPlayer, (int)predictedTicks.getValue());
         } else {
            return null;
         }
      }
   }

   public static void executeRodCast() {
      if (rodCastPending) {
         rodCastPending = false;
         if (ItemUtils.isItem(mc.thePlayer.getHeldItem(), Items.fishing_rod)) {
            PlayerUtils.rightClickMouse();
            if (KeystrokesMod.debugMode) {
               ClientUtils.sendDebugMessage(ModuleManager.quakecraft, "&7Rodding: &d" + targetPlayer.getName());
            }
         }
      }
   }

   EntityPlayer findTarget() {
      for (EntityPlayer var2 : mc.theWorld.playerEntities) {
         if (var2 != mc.thePlayer
            && var2.deathTime == 0
            && (aimInvis.getValue() || !var2.isInvisible())
            && !(mc.thePlayer.getDistanceSqToEntity(var2) > this.rangeSq)
            && !PlayerUtils.isFriendPlayer(var2)) {
            float var3 = (float)fov.getValue();
            if ((var3 == 360.0F || PlayerUtils.isFacingEntity(var3, var2))
               && !AntiBot.isPitSpawnPlayer(var2)
               && !AntiBot.isBotEntity(var2)
               && (!ignoreTeammates.getValue() || !PlayerUtils.isSameTeam(var2))
               && ClientUtils.canSeePlayer(var2)) {
               return var2;
            }
         }
      }

      return null;
   }

   @Override
   public String getInfo() {
      return fov.getValueString();
   }

   @Override
   public void onDisable() {
      rodCastPending = false;
      aimRequested = false;
      targetPlayer = null;
   }

   @SubscribeEvent
   public void onMouseEvent(MouseEvent var1) {
      if (var1.button == 1 && var1.buttonstate && ClientUtils.isInGame() && mc.currentScreen == null) {
         if (ItemUtils.isItem(mc.thePlayer.getHeldItem(), Items.fishing_rod) && mc.thePlayer.fishEntity == null) {
            targetPlayer = this.findTarget();
            if (targetPlayer != null) {
               var1.setCanceled(true);
               aimRequested = true;
            }
         }
      }
   }

   public RodAimbot() {
      super("RodAimbot", Category.combat, 0);
      this.addSetting(fov = new SliderSetting("FOV", 180.0, 30.0, 360.0, 4.0));
      this.addSetting(predictedTicks = new SliderSetting("Predicted ticks", 5.0, 0.0, 20.0, 1.0));
      this.addSetting(range = new SliderSetting("Range", 6.0, 3.0, 30.0, 0.5));
      this.addSetting(aimInvis = new ButtonSetting("Aim invis", false));
      this.addSetting(ignoreTeammates = new ButtonSetting("Ignore teammates", false));
   }
}
