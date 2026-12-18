import java.awt.Color;
import java.util.List;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.RenderTickEvent;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public class ModuleHitBox extends ModuleBase {
   public static MovingObjectPosition hitboxRayTrace;
   public static NumberSetting multiplier;
   public static BooleanSetting showNewHitbox;

   @SubscribeEvent
   public void onRenderWorldLast(RenderWorldLastEvent var1) {
      if (showNewHitbox.isEnabled() && NativeGameApi.isInGame()) {
         for (Entity var3 : mc.theWorld.loadedEntityList) {
            if (var3 != mc.thePlayer
               && var3 instanceof EntityLivingBase
               && ((EntityLivingBase)var3).deathTime == 0
               && !(var3 instanceof EntityArmorStand)
               && !var3.isInvisible()) {
               this.renderEntityHitbox(var3, Color.WHITE);
            }
         }
      }
   }

   public ModuleHitBox() {
      super("HitBox", ModuleCategory.combat);
      this.addSetting(multiplier = new NumberSetting("Multiplier", 1.2, 1.0, 5.0, 0.05));
      this.addSetting(showNewHitbox = new BooleanSetting("Show new hitbox", false));
   }

   @SubscribeEvent
   public void onMouseClick(MouseEvent var1) {
      if (NativeGameApi.isInGame()) {
         if (var1.button == 0 && var1.buttonstate && hitboxRayTrace != null) {
            mc.objectMouseOver = hitboxRayTrace;
         }
      }
   }

   @SubscribeEvent
   public void onRenderTick(RenderTickEvent var1) {
      if (NativeGameApi.isInGame()) {
         ModuleBase var2 = RavenClient.moduleManager.getModuleByClass(ModuleLeftClicker.class);
         if (var2 == null || var2.isEnabled()) {
            if (var2 != null && var2.isEnabled() && Mouse.isButtonDown(0) && hitboxRayTrace != null) {
               mc.objectMouseOver = hitboxRayTrace;
            }
         }
      }
   }

   public static void updateHitboxRayTrace(float var0) {
      if (mc.getRenderViewEntity() != null && mc.theWorld != null) {
         mc.pointedEntity = null;
         Entity var1 = null;
         double var2 = 3.0;
         hitboxRayTrace = mc.getRenderViewEntity().rayTrace(var2, var0);
         double var4 = var2;
         Vec3 var6 = mc.getRenderViewEntity().getPositionEyes(var0);
         if (hitboxRayTrace != null) {
            var4 = hitboxRayTrace.hitVec.distanceTo(var6);
         }

         Vec3 var7 = mc.getRenderViewEntity().getLook(var0);
         Vec3 var8 = var6.addVector(var7.xCoord * var2, var7.yCoord * var2, var7.zCoord * var2);
         Vec3 var9 = null;
         float var10 = 1.0F;
         List var11 = mc.theWorld
            .getEntitiesWithinAABBExcludingEntity(
               mc.getRenderViewEntity(),
               mc.getRenderViewEntity().getEntityBoundingBox().addCoord(var7.xCoord * var2, var7.yCoord * var2, var7.zCoord * var2).expand(var10, var10, var10)
            );
         double var12 = var4;

         for (Object var15 : var11) {
            Entity var16 = (Entity)var15;
            if (var16.canBeCollidedWith()) {
               float var17 = (float)(var16.getCollisionBorderSize() * getHitboxMultiplier(var16));
               AxisAlignedBB var18 = var16.getEntityBoundingBox().expand(var17, var17, var17);
               MovingObjectPosition var19 = var18.calculateIntercept(var6, var8);
               if (!var18.isVecInside(var6)) {
                  if (var19 != null) {
                     double var20 = var6.distanceTo(var19.hitVec);
                     if (var20 < var12 || var12 == 0.0) {
                        if (var16 != mc.getRenderViewEntity().ridingEntity || var16.canRiderInteract()) {
                           var1 = var16;
                           var9 = var19.hitVec;
                           var12 = var20;
                        } else if (var12 == 0.0) {
                           var1 = var16;
                           var9 = var19.hitVec;
                        }
                     }
                  }
               } else if (0.0 < var12 || var12 == 0.0) {
                  var1 = var16;
                  var9 = var19 == null ? var6 : var19.hitVec;
                  var12 = 0.0;
               }
            }
         }

         if (var1 != null && (var12 < var4 || hitboxRayTrace == null)) {
            hitboxRayTrace = new MovingObjectPosition(var1, var9);
            if (var1 instanceof EntityLivingBase || var1 instanceof EntityItemFrame) {
               mc.pointedEntity = var1;
            }
         }
      }
   }

   @Override
   public void onPlayerUpdate() {
      updateHitboxRayTrace(1.0F);
   }

   void renderEntityHitbox(Entity var1, Color var2) {
      if (var1 instanceof EntityLivingBase) {
         double var3 = var1.lastTickPosX + (var1.posX - var1.lastTickPosX) * ClientUtils.getTimer().renderPartialTicks - mc.getRenderManager().viewerPosX;
         double var5 = var1.lastTickPosY + (var1.posY - var1.lastTickPosY) * ClientUtils.getTimer().renderPartialTicks - mc.getRenderManager().viewerPosY;
         double var7 = var1.lastTickPosZ + (var1.posZ - var1.lastTickPosZ) * ClientUtils.getTimer().renderPartialTicks - mc.getRenderManager().viewerPosZ;
         float var9 = (float)(var1.getCollisionBorderSize() * multiplier.getValue());
         AxisAlignedBB var10 = var1.getEntityBoundingBox().expand(var9, var9, var9);
         AxisAlignedBB var11 = new AxisAlignedBB(
            var10.minX - var1.posX + var3,
            var10.minY - var1.posY + var5,
            var10.minZ - var1.posZ + var7,
            var10.maxX - var1.posX + var3,
            var10.maxY - var1.posY + var5,
            var10.maxZ - var1.posZ + var7
         );
         GL11.glBlendFunc(770, 771);
         GL11.glEnable(3042);
         GL11.glDisable(3553);
         GL11.glDisable(2929);
         GL11.glDepthMask(false);
         GL11.glLineWidth(2.0F);
         GL11.glColor3d(var2.getRed(), var2.getGreen(), var2.getBlue());
         RenderGlobal.drawSelectionBoundingBox(var11);
         GL11.glEnable(3553);
         GL11.glEnable(2929);
         GL11.glDepthMask(true);
         GL11.glDisable(3042);
      }
   }

   public static double getHitboxMultiplier(Entity var0) {
      ModuleBase var1 = RavenClient.moduleManager.getModuleByClass(ModuleHitBox.class);
      return var1 != null && var1.isEnabled() && !ModuleAntiBot.isBot(var0) ? multiplier.getValue() : 1.0;
   }
}
