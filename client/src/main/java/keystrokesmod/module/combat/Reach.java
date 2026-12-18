package keystrokesmod.module.combat;

import java.util.List;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.MathUtils;
import keystrokesmod.unnamed.ModuleManager;
import keystrokesmod.unnamed.PlayerUtils;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.input.Mouse;

public class Reach extends Module {
   public static SliderSetting max;
   public static ButtonSetting movingOnly;
   public static ButtonSetting weaponOnly;
   public static SliderSetting min;
   public static ButtonSetting sprintOnly;
   public static ButtonSetting hitThroughBlocks;

   @Override
   public void onSettingsChanged() {
      ClientUtils.sortMinMax(min, max);
   }

   public static boolean performReach() {
      if (weaponOnly.getValue() && !ClientUtils.isHoldingWeapon()) {
         return false;
      }

      if (movingOnly.getValue() && mc.thePlayer.moveForward == 0.0 && mc.thePlayer.moveStrafing == 0.0) {
         return false;
      }

      if (sprintOnly.getValue() && !mc.thePlayer.isSprinting()) {
         return false;
      }

      if (!hitThroughBlocks.getValue() && mc.objectMouseOver != null) {
         BlockPos var0 = mc.objectMouseOver.getBlockPos();
         if (var0 != null && mc.theWorld.getBlockState(var0).getBlock() != Blocks.air) {
            return false;
         }
      }

      double var4 = ClientUtils.randomBetween(min, max, ClientUtils.getRandom());
      Object[] var2 = rayTraceEntities(var4, 0.0);
      if (var2 == null) {
         return false;
      }

      Entity var3 = (Entity)var2[0];
      mc.objectMouseOver = new MovingObjectPosition(var3, (Vec3)var2[1]);
      mc.pointedEntity = var3;
      return true;
   }

   @SubscribeEvent
   public void onMouseEvent(MouseEvent var1) {
      if (var1.button >= 0
         && var1.buttonstate
         && ClientUtils.isInGame()
         && (!ModuleManager.autoClicker.isEnabled() || !AutoClicker.leftClick.getValue() || !Mouse.isButtonDown(0))) {
         performReach();
      }
   }

   static Object[] rayTraceEntities(double var0, double var2) {
      if (!ModuleManager.isEnabled(ModuleManager.reach)) {
         var0 = !mc.playerController.extendedReach() ? 3.0 : 6.0;
      }

      Entity var4 = mc.getRenderViewEntity();
      Entity var5 = null;
      if (var4 == null) {
         return null;
      }

      mc.mcProfiler.startSection("pick");
      Vec3 var6 = var4.getPositionEyes(1.0F);
      Vec3 var7 = PlayerUtils.getPlayerLookVec();
      Vec3 var8 = var6.addVector(var7.xCoord * var0, var7.yCoord * var0, var7.zCoord * var0);
      Vec3 var9 = null;
      List var10 = mc.theWorld
         .getEntitiesWithinAABBExcludingEntity(
            var4, var4.getEntityBoundingBox().addCoord(var7.xCoord * var0, var7.yCoord * var0, var7.zCoord * var0).expand(1.0, 1.0, 1.0)
         );
      double var11 = var0;

      for (int var13 = 0; var13 < var10.size(); var13++) {
         Entity var14 = (Entity)var10.get(var13);
         if (var14.canBeCollidedWith()) {
            float var15 = var14.getCollisionBorderSize();
            AxisAlignedBB var16 = var14.getEntityBoundingBox().expand(var15, var15, var15);
            var16 = var16.expand(var2, var2, var2);
            MovingObjectPosition var17 = var16.calculateIntercept(var6, var8);
            if (!var16.isVecInside(var6)) {
               if (var17 != null) {
                  double var18 = var6.distanceTo(var17.hitVec);
                  if (var18 < var11 || var11 == 0.0) {
                     if (var14 != var4.ridingEntity) {
                        var5 = var14;
                        var9 = var17.hitVec;
                        var11 = var18;
                     } else if (var11 == 0.0) {
                        var5 = var14;
                        var9 = var17.hitVec;
                     }
                  }
               }
            } else if (0.0 < var11 || var11 == 0.0) {
               var5 = var14;
               var9 = var17 == null ? var6 : var17.hitVec;
               var11 = 0.0;
            }
         }
      }

      if (var11 < var0 && !(var5 instanceof EntityLivingBase) && !(var5 instanceof EntityItemFrame)) {
         var5 = null;
      }

      mc.mcProfiler.endSection();
      return var5 != null && var9 != null ? new Object[]{var5, var9} : null;
   }

   @Override
   public String getInfo() {
      double var1 = Math.abs(max.getValue() - min.getValue()) / 2.0;
      return MathUtils.formatNumber(ClientUtils.round(min.getValue() + var1, 2), false);
   }

   public Reach() {
      super("Reach", Category.combat, 0);
      this.addSetting(min = new SliderSetting("Min", 3.1, 3.0, 6.0, 0.05));
      this.addSetting(max = new SliderSetting("Max", 3.3, 3.0, 6.0, 0.05));
      this.addSetting(weaponOnly = new ButtonSetting("Weapon only", false));
      this.addSetting(movingOnly = new ButtonSetting("Moving only", false));
      this.addSetting(sprintOnly = new ButtonSetting("Sprint only", false));
      this.addSetting(hitThroughBlocks = new ButtonSetting("Hit through blocks", false));
   }
}
