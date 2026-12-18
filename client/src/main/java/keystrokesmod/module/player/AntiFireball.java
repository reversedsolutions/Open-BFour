package keystrokesmod.module.player;

import java.util.HashSet;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.combat.KillAura;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.HypixelUtils;
import keystrokesmod.unnamed.KeystrokesMod;
import keystrokesmod.unnamed.ModuleManager;
import keystrokesmod.unnamed.PacketUtils;
import keystrokesmod.unnamed.PlayerUtils;
import keystrokesmod.unnamed.RotationUtils;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.entity.projectile.EntityLargeFireball;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemEgg;
import net.minecraft.item.ItemEnderPearl;
import net.minecraft.item.ItemFireball;
import net.minecraft.item.ItemSnowball;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class AntiFireball extends Module {
   public HashSet<Entity> trackedFireballs;
   public double lastRange;
   public static EntityFireball targetFireball;
   public static ButtonSetting silentSwing;
   public double rangeSquared;
   public static SliderSetting fov;
   public static ButtonSetting disableWhileScaffold;
   public static ButtonSetting disableWhileFlying;
   public static int tickCounter;
   public static SliderSetting range;
   public double defaultRange = 20.0;
   public static boolean hasTarget;
   public static ButtonSetting rotateWithBlocks;
   public static ButtonSetting rotateWithProjectiles;

   @Override
   public void onSettingsChanged() {
      if (this.lastRange != range.getValue()) {
         this.lastRange = range.getValue();
         this.rangeSquared = this.lastRange * this.lastRange;
      }
   }

   public AntiFireball() {
      super("AntiFireball", Category.player, 0);
      this.trackedFireballs = new HashSet<>();
      this.addSetting(fov = new SliderSetting("FOV", 360.0, 30.0, 360.0, 4.0));
      this.addSetting(range = new SliderSetting("Range", 10.0, 3.0, 20.0, 0.5));
      this.addSetting(disableWhileFlying = new ButtonSetting("Disable while flying", true));
      this.addSetting(disableWhileScaffold = new ButtonSetting("Disable while scaffold", false));
      this.addSetting(rotateWithBlocks = new ButtonSetting("Rotate with blocks", false));
      this.addSetting(rotateWithProjectiles = new ButtonSetting("Rotate with projectiles", false));
      this.addSetting(silentSwing = new ButtonSetting("Silent swing", false));
   }

   @Override
   public void onUpdate() {
      if (++tickCounter >= 1200) {
         tickCounter = 0;
         HypixelUtils.removeInvalidEntities(this.trackedFireballs);
      }

      if (!PlayerUtils.isInventoryOpen()
         && (!disableWhileFlying.getValue() || !mc.thePlayer.capabilities.isFlying)
         && (!disableWhileScaffold.getValue() || !Scaffold.scaffolding)
         && (KillAura.target == null || !KillAura.activeAutoBlockMode.cancelsPackets)) {
         targetFireball = this.findTargetFireball();
         if (targetFireball != null) {
            hasTarget = true;
         }
      } else {
         hasTarget = false;
         targetFireball = null;
      }
   }

   EntityFireball findTargetFireball() {
      for (Entity var2 : mc.theWorld.loadedEntityList) {
         if (var2 instanceof EntityLargeFireball && this.trackedFireballs.contains(var2) && !(mc.thePlayer.getDistanceSqToEntity(var2) > this.rangeSquared)) {
            float var3 = (float)fov.getValue();
            if (var3 == 360.0F || PlayerUtils.isFacingEntity(var3, var2)) {
               return (EntityFireball)var2;
            }
         }
      }

      return null;
   }

   public static void attackFireball() {
      hasTarget = false;
      if (PacketUtils.canPlaceBlock() && HypixelUtils.isEntityValid(targetFireball)) {
         PlayerUtils.attackEntity(targetFireball, silentSwing.getValue());
         if (KeystrokesMod.debugMode) {
            ClientUtils.sendDebugMessage(
               ModuleManager.antiFireball,
               "&7attacking fireball at &d"
                  + ClientUtils.round(targetFireball.posX, 2)
                  + " "
                  + ClientUtils.round(targetFireball.posY, 2)
                  + " "
                  + ClientUtils.round(targetFireball.posZ, 2)
            );
         }
      }
   }

   @Override
   public void onDisable() {
      hasTarget = false;
      tickCounter = 0;
      this.trackedFireballs.clear();
      targetFireball = null;
   }

   public static float[] getFireballRotations(float var0, float var1) {
      if (targetFireball == null) {
         return null;
      }

      ItemStack var2 = mc.thePlayer.getHeldItem();
      if (var2 != null) {
         if (!rotateWithBlocks.getValue() && var2.getItem() instanceof ItemBlock) {
            return null;
         }

         if (!rotateWithProjectiles.getValue()
            && (
               var2.getItem() instanceof ItemSnowball
                  || var2.getItem() instanceof ItemEgg
                  || var2.getItem() instanceof ItemEnderPearl
                  || var2.getItem() instanceof ItemFireball
                  || var2.getItem() instanceof ItemBow
            )) {
            return null;
         }
      }

      return RotationUtils.getRotationsToEntityFrom(targetFireball, var0, var1);
   }

   @SubscribeEvent
   public void onEntityJoinWorld(EntityJoinWorldEvent var1) {
      if (var1.entity != mc.thePlayer) {
         if (var1.entity instanceof EntityLargeFireball) {
            double var2 = mc.thePlayer.getDistanceSqToEntity(var1.entity);
            if (var2 > 20.0) {
               this.trackedFireballs.add(var1.entity);
               if (KeystrokesMod.debugMode) {
                  ClientUtils.sendDebugMessage(ModuleManager.antiFireball, "&7fireball spawned &b" + ClientUtils.round(var2, 2));
               }
            }
         }
      } else {
         this.trackedFireballs.clear();
      }
   }
}
