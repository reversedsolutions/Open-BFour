import java.util.List;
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
import net.minecraftforge.fml.common.gameevent.TickEvent.RenderTickEvent;
import org.lwjgl.input.Mouse;

public class ModuleReach extends ModuleBase {
   public static DoubleSliderSetting reach;
   public static BooleanSetting movingOnly;
   public static BooleanSetting hitThroughBlocks;
   public static BooleanSetting sprintOnly;
   public static BooleanSetting weaponOnly;

   @SubscribeEvent
   public void onRenderTick(RenderTickEvent var1) {
      if (NativeGameApi.isInGame()) {
         ModuleBase var2 = RavenClient.moduleManager.getModuleByClass(ModuleLeftClicker.class);
         if (var2 != null && var2.isEnabled()) {
            if (var2.isEnabled() && Mouse.isButtonDown(0)) {
               tryExtendedReach();
            }
         }
      }
   }

   public ModuleReach() {
      super("Reach", ModuleCategory.combat);
      this.addSetting(reach = new DoubleSliderSetting("Reach (Blocks)", 3.1, 3.3, 3.0, 6.0, 0.05));
      this.addSetting(weaponOnly = new BooleanSetting("Weapon only", false));
      this.addSetting(movingOnly = new BooleanSetting("Moving only", false));
      this.addSetting(sprintOnly = new BooleanSetting("Sprint only", false));
      this.addSetting(hitThroughBlocks = new BooleanSetting("Hit through blocks", false));
   }

   public static boolean tryExtendedReach() {
      if (NativeGameApi.isInGame()) {
         if (weaponOnly.isEnabled() && !NativeGameApi.isHoldingWeapon()) {
            return false;
         }

         if (movingOnly.isEnabled() && mc.thePlayer.moveForward == 0.0 && mc.thePlayer.moveStrafing == 0.0) {
            return false;
         }

         if (sprintOnly.isEnabled() && !mc.thePlayer.isSprinting()) {
            return false;
         }

         if (!hitThroughBlocks.isEnabled() && mc.objectMouseOver != null) {
            BlockPos var0 = mc.objectMouseOver.getBlockPos();
            if (var0 != null && mc.theWorld.getBlockState(var0).getBlock() != Blocks.air) {
               return false;
            }
         }

         double var4 = ClientUtils.randomSettingDouble(reach, MiscUtils.getRandom());
         Object[] var2 = findEntityInReach(var4, 0.0);
         if (var2 == null) {
            return false;
         }

         Entity var3 = (Entity)var2[0];
         mc.objectMouseOver = new MovingObjectPosition(var3, (Vec3)var2[1]);
         mc.pointedEntity = var3;
         return true;
      } else {
         return false;
      }
   }

   static Object[] findEntityInReach(double var0, double var2) {
      ModuleBase var4 = RavenClient.moduleManager.getModuleByClass(ModuleReach.class);
      if (var4 != null && !var4.isEnabled()) {
         var0 = !mc.playerController.extendedReach() ? 3.0 : 6.0;
      }

      Entity var5 = mc.getRenderViewEntity();
      Entity var6 = null;
      if (var5 == null) {
         return null;
      }

      mc.mcProfiler.startSection("pick");
      Vec3 var7 = var5.getPositionEyes(1.0F);
      Vec3 var8 = var5.getLook(1.0F);
      Vec3 var9 = var7.addVector(var8.xCoord * var0, var8.yCoord * var0, var8.zCoord * var0);
      Vec3 var10 = null;
      List<Entity> var11 = mc.theWorld
         .getEntitiesWithinAABBExcludingEntity(
            var5, var5.getEntityBoundingBox().addCoord(var8.xCoord * var0, var8.yCoord * var0, var8.zCoord * var0).expand(1.0, 1.0, 1.0)
         );
      double var12 = var0;

      for (Entity var15 : var11) {
         if (var15.canBeCollidedWith()) {
            float var16 = (float)(var15.getCollisionBorderSize() * ModuleHitBox.getHitboxMultiplier(var15));
            AxisAlignedBB var17 = var15.getEntityBoundingBox().expand(var16, var16, var16);
            var17 = var17.expand(var2, var2, var2);
            MovingObjectPosition var18 = var17.calculateIntercept(var7, var9);
            if (!var17.isVecInside(var7)) {
               if (var18 != null) {
                  double var19 = var7.distanceTo(var18.hitVec);
                  if (var19 < var12 || var12 == 0.0) {
                     if (var15 != var5.ridingEntity) {
                        var6 = var15;
                        var10 = var18.hitVec;
                        var12 = var19;
                     } else if (var12 == 0.0) {
                        var6 = var15;
                        var10 = var18.hitVec;
                     }
                  }
               }
            } else if (0.0 < var12 || var12 == 0.0) {
               var6 = var15;
               var10 = var18 == null ? var7 : var18.hitVec;
               var12 = 0.0;
            }
         }
      }

      if (var12 < var0 && !(var6 instanceof EntityLivingBase) && !(var6 instanceof EntityItemFrame)) {
         var6 = null;
      }

      mc.mcProfiler.endSection();
      return var6 != null && var10 != null ? new Object[]{var6, var10} : null;
   }

   @SubscribeEvent
   public void onMouseClick(MouseEvent var1) {
      if (NativeGameApi.isInGame()) {
         ModuleBase var2 = RavenClient.moduleManager.getModuleByClass(ModuleLeftClicker.class);
         if (var2 == null || !var2.isEnabled() || !Mouse.isButtonDown(0)) {
            if (var1.button >= 0 && var1.buttonstate) {
               tryExtendedReach();
            }
         }
      }
   }
}
