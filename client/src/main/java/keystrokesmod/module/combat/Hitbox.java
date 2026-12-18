package keystrokesmod.module.combat;

import java.util.List;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.HypixelUtils;
import keystrokesmod.unnamed.KeystrokesMod;
import keystrokesmod.unnamed.ModuleManager;
import keystrokesmod.unnamed.PacketUtils;
import keystrokesmod.unnamed.PlayerUtils;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;

public class Hitbox extends Module {
   public static ButtonSetting showModifiedHitbox;
   public static ButtonSetting weaponOnly;
   public static EntityLivingBase targetEntity;
   public static SliderSetting multiplier;
   public static ButtonSetting playersOnly;
   public static boolean interceptedAttack;

   void renderHitbox(Entity var1) {
      double var2 = var1.lastTickPosX + (var1.posX - var1.lastTickPosX) * ClientUtils.getTimer().renderPartialTicks - mc.getRenderManager().viewerPosX;
      double var4 = var1.lastTickPosY + (var1.posY - var1.lastTickPosY) * ClientUtils.getTimer().renderPartialTicks - mc.getRenderManager().viewerPosY;
      double var6 = var1.lastTickPosZ + (var1.posZ - var1.lastTickPosZ) * ClientUtils.getTimer().renderPartialTicks - mc.getRenderManager().viewerPosZ;
      float var8 = (float)(var1.getCollisionBorderSize() * multiplier.getValue());
      AxisAlignedBB var9 = var1.getEntityBoundingBox().expand(var8, var8, var8);
      AxisAlignedBB var10 = new AxisAlignedBB(
         var9.minX - var1.posX + var2,
         var9.minY - var1.posY + var4,
         var9.minZ - var1.posZ + var6,
         var9.maxX - var1.posX + var2,
         var9.maxY - var1.posY + var4,
         var9.maxZ - var1.posZ + var6
      );
      GL11.glBlendFunc(770, 771);
      GL11.glEnable(3042);
      GL11.glDisable(3553);
      GL11.glDisable(2929);
      GL11.glDepthMask(false);
      GL11.glLineWidth(2.0F);
      GL11.glColor3d(255.0, 255.0, 255.0);
      RenderGlobal.drawSelectionBoundingBox(var10);
      GL11.glEnable(3553);
      GL11.glEnable(2929);
      GL11.glDepthMask(true);
      GL11.glDisable(3042);
   }

   EntityLivingBase findTarget() {
      double var1 = !mc.playerController.extendedReach()
         ? (!ModuleManager.isEnabled(ModuleManager.reach) ? 3.0 : ClientUtils.randomBetween(Reach.min, Reach.max, ClientUtils.getRandom()))
         : 6.0;
      Vec3 var3 = mc.thePlayer.getPositionEyes(1.0F);
      Vec3 var4 = PlayerUtils.getPlayerLookVec();
      Vec3 var5 = var3.addVector(var4.xCoord * var1, var4.yCoord * var1, var4.zCoord * var1);
      List var6 = mc.theWorld
         .getEntitiesWithinAABBExcludingEntity(
            mc.getRenderViewEntity(),
            mc.getRenderViewEntity().getEntityBoundingBox().addCoord(var4.xCoord * var1, var4.yCoord * var1, var4.zCoord * var1).expand(1.0, 1.0, 1.0)
         );

      for (int var7 = 0; var7 < var6.size(); var7++) {
         Entity var8 = (Entity)var6.get(var7);
         if (var8 instanceof EntityLivingBase && var8.canBeCollidedWith() && ((EntityLivingBase)var8).deathTime == 0) {
            float var9 = (float)(var8.getCollisionBorderSize() * multiplier.getValue());
            AxisAlignedBB var10 = var8.getEntityBoundingBox().expand(var9, var9, var9);
            MovingObjectPosition var11 = var10.calculateIntercept(var3, var5);
            if (var11 != null && ClientUtils.hasLineOfSight(var3, var11.hitVec)) {
               return (EntityLivingBase)var8;
            }
         }
      }

      return null;
   }

   public static void attackTarget() {
      interceptedAttack = false;
      if (PacketUtils.canPlaceBlock()) {
         if (HypixelUtils.isEntityValid(targetEntity) && mc.currentScreen == null && !mc.thePlayer.isBlocking()) {
            PlayerUtils.attackEntity(targetEntity, false);
            if (KeystrokesMod.debugMode) {
               ClientUtils.sendDebugMessage(ModuleManager.hitbox, "&7attacking entity: &d" + targetEntity.getName());
            }
         }
      }
   }

   public Hitbox() {
      super("Hitbox", Category.combat, 0);
      this.addSetting(multiplier = new SliderSetting("Multiplier", "x", 1.2, 1.0, 10.0, 0.1));
      this.addSetting(playersOnly = new ButtonSetting("Players only", true));
      this.addSetting(showModifiedHitbox = new ButtonSetting("Show modified hitbox", false));
      this.addSetting(weaponOnly = new ButtonSetting("Weapon only", false));
   }

   @Override
   public void onDisable() {
      interceptedAttack = false;
      targetEntity = null;
   }

   @SubscribeEvent(priority = EventPriority.LOW)
   public void onMouseEvent(MouseEvent var1) {
      if (var1.button == 0
         && var1.buttonstate
         && ClientUtils.isInGame()
         && multiplier.getValue() != 1.0
         && !mc.thePlayer.isBlocking()
         && mc.currentScreen == null) {
         if (mc.objectMouseOver != null && mc.objectMouseOver.typeOfHit != MovingObjectType.ENTITY) {
            if (!weaponOnly.getValue() || ClientUtils.isHoldingWeapon()) {
               EntityLivingBase var2 = this.findTarget();
               if (var2 != null) {
                  if (!(var2 instanceof EntityPlayer)) {
                     if (playersOnly.getValue()) {
                        return;
                     }
                  } else if (PlayerUtils.isFriendPlayer((EntityPlayer)var2)) {
                     return;
                  }

                  var1.setCanceled(true);
                  targetEntity = var2;
                  interceptedAttack = true;
               }
            }
         }
      }
   }

   @Override
   public String getInfo() {
      return multiplier.getValueString();
   }

   @SubscribeEvent
   public void onRenderWorldLast(RenderWorldLastEvent var1) {
      if (showModifiedHitbox.getValue() && ClientUtils.isInGame()) {
         for (Entity var3 : mc.theWorld.loadedEntityList) {
            if (var3 instanceof EntityLivingBase
               && var3 != mc.thePlayer
               && !(var3 instanceof EntityArmorStand)
               && !var3.isInvisible()
               && ((EntityLivingBase)var3).deathTime == 0) {
               this.renderHitbox(var3);
            }
         }
      }
   }
}
