package keystrokesmod.module.render;

import java.util.ArrayList;
import java.util.List;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.world.AntiBot;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.TrajectoriesFacingSwitch;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemEgg;
import net.minecraft.item.ItemEnderPearl;
import net.minecraft.item.ItemSnowball;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;

public class Trajectories extends Module {
   public static ButtonSetting shortenLine;
   public static ButtonSetting highlightOnEntity;
   public static ButtonSetting autoScale;
   public static ButtonSetting disableUnchargedBow;

   @SubscribeEvent
   public void onRenderWorldLast(RenderWorldLastEvent var1) {
      if (ClientUtils.isInGame() && mc.thePlayer.getHeldItem() != null) {
         Item var2 = mc.thePlayer.getHeldItem().getItem();
         boolean var3 = var2 instanceof ItemBow;
         if (var3 || var2 instanceof ItemSnowball || var2 instanceof ItemEgg || var2 instanceof ItemEnderPearl) {
            if (!var3 || !disableUnchargedBow.getValue() || mc.thePlayer.isUsingItem()) {
               float var4 = (float)Math.toRadians(mc.thePlayer.rotationYaw);
               float var5 = (float)Math.toRadians(mc.thePlayer.rotationPitch);
               double var6 = mc.getRenderManager().viewerPosX - MathHelper.cos(var4) * 0.16F;
               double var8 = mc.getRenderManager().viewerPosY + mc.thePlayer.getEyeHeight() - 0.1;
               double var10 = mc.getRenderManager().viewerPosZ - MathHelper.sin(var4) * 0.16F;
               float var12 = !var3 ? 0.4F : 1.0F;
               float var13 = -MathHelper.sin(var4) * MathHelper.cos(var5) * var12;
               float var14 = -MathHelper.sin(var5) * var12;
               float var15 = MathHelper.cos(var4) * MathHelper.cos(var5) * var12;
               double var16 = Math.sqrt(var13 * var13 + var14 * var14 + var15 * var15);
               var13 = (float)(var13 / var16);
               var14 = (float)(var14 / var16);
               var15 = (float)(var15 / var16);
               if (!var3) {
                  var13 = (float)(var13 * 1.5);
                  var14 = (float)(var14 * 1.5);
                  var15 = (float)(var15 * 1.5);
               } else {
                  float var18 = (72000 - mc.thePlayer.getItemInUseCount()) / 20.0F;
                  var18 = (var18 * var18 + var18 * 2.0F) / 3.0F;
                  if (var18 > 1.0F) {
                     var18 = 1.0F;
                  }

                  var18 *= 3.0F;
                  var13 *= var18;
                  var14 *= var18;
                  var15 *= var18;
               }

               GL11.glPushMatrix();
               GL11.glEnable(2848);
               GL11.glBlendFunc(770, 771);
               GL11.glEnable(3042);
               GL11.glDisable(3553);
               GL11.glDisable(2929);
               GL11.glEnable(32925);
               GL11.glDepthMask(false);
               double var49 = !var3 ? 0.03 : 0.05;
               ArrayList var20 = new ArrayList();
               MovingObjectPosition var21 = null;
               Entity var22 = null;
               EnumFacing var23 = null;
               EnumFacing var24 = null;

               for (int var25 = 0; var25 < 750; var25++) {
                  var20.add(
                     new double[]{var6 - mc.getRenderManager().viewerPosX, var8 - mc.getRenderManager().viewerPosY, var10 - mc.getRenderManager().viewerPosZ}
                  );
                  Vec3 var26 = new Vec3(var6, var8, var10);
                  Vec3 var27 = new Vec3(var6 + var13, var8 + var14, var10 + var15);
                  var6 = var27.xCoord;
                  var8 = var27.yCoord;
                  var10 = var27.zCoord;
                  var13 = (float)(var13 * 0.99);
                  float var44 = (float)(var14 * 0.99);
                  var15 = (float)(var15 * 0.99);
                  var14 = (float)(var44 - var49);
                  double var28 = 0.5;
                  AxisAlignedBB var30 = new AxisAlignedBB(var6 - var28, var8 - var28, var10 - var28, var6 + var28, var8 + var28, var10 + var28)
                     .addCoord(var13, var14, var15)
                     .expand(1.0, 1.0, 1.0);
                  List<Entity> var31 = (List<Entity>)mc.theWorld.getEntitiesWithinAABBExcludingEntity(mc.getRenderViewEntity(), var30);
                  double var32 = 0.0;

                  for (Entity var35 : var31) {
                     if (var35 instanceof EntityLivingBase
                        && !(var35 instanceof EntityArmorStand)
                        && var35.canBeCollidedWith()
                        && ((EntityLivingBase)var35).deathTime == 0
                        && (!(var35 instanceof EntityPlayer) || !AntiBot.isBot(var35, false))) {
                        AxisAlignedBB var36 = var35.getEntityBoundingBox().expand(0.30000001192092896, 0.30000001192092896, 0.30000001192092896);
                        MovingObjectPosition var37 = var36.calculateIntercept(var26, var27);
                        if (var37 != null) {
                           if (var32 != 0.0) {
                              double var38 = var26.squareDistanceTo(var37.hitVec);
                              if (var38 < var32) {
                                 var22 = var35;
                                 var23 = var37.sideHit;
                                 var32 = var38;
                              }
                           } else {
                              var22 = var35;
                              var23 = var37.sideHit;
                           }
                        }
                     }
                  }

                  var21 = mc.theWorld.rayTraceBlocks(var26, var27);
                  if (var21 != null) {
                     var24 = var21.sideHit;
                  }

                  if (var22 != null || var21 != null) {
                     break;
                  }
               }

               if (var22 != null && var21 != null) {
                  if (!(mc.thePlayer.getDistanceSqToEntity(var22) >= mc.thePlayer.getDistanceSqToCenter(var21.getBlockPos()))) {
                     var21 = null;
                     var24 = null;
                  } else {
                     var22 = null;
                     var23 = null;
                  }
               }

               EnumFacing var50 = var23 == null ? var24 : var23;
               if (var22 != null && highlightOnEntity.getValue()) {
                  GL11.glColor3d(1.0, 0.0, 0.0);
                  GL11.glLineWidth(1.8F);
               } else {
                  if (var50 != EnumFacing.UP) {
                     GL11.glColor3d(1.0, 1.0, 1.0);
                  } else {
                     GL11.glColor3d(0.0, 1.0, 0.0);
                  }

                  GL11.glLineWidth(1.8F);
               }

               GL11.glBegin(3);

               for (int var51 = 0; var51 < var20.size(); var51++) {
                  if (var51 != 0 || !shortenLine.getValue()) {
                     double[] var53 = (double[])var20.get(var51);
                     GL11.glVertex3d(var53[0], var53[1], var53[2]);
                  }
               }

               double var52 = var6 - mc.getRenderManager().viewerPosX;
               double var54 = var8 - mc.getRenderManager().viewerPosY;
               double var55 = var10 - mc.getRenderManager().viewerPosZ;
               double var56 = 0.0;
               if (var22 != null) {
                  var56 = mc.thePlayer.getDistanceSq(var22.getPosition());
               } else if (var21 != null) {
                  var56 = mc.thePlayer.getDistanceSq(var21.getBlockPos());
               }

               if (var50 != null) {
                  double var57 = !autoScale.getValue() ? 0.1 : Math.min(0.1 * (1.0 + var56 / 500.0), 0.5);
                  switch (TrajectoriesFacingSwitch.switchMap[var50.ordinal()]) {
                     case 1:
                     case 2:
                        GL11.glVertex3d(var52, var54, var55);
                        GL11.glVertex3d(var52, var54 - var57, var55 - var57);
                        GL11.glVertex3d(var52, var54 + var57, var55 + var57);
                        GL11.glVertex3d(var52, var54, var55);
                        GL11.glVertex3d(var52, var54 - var57, var55 + var57);
                        GL11.glVertex3d(var52, var54 + var57, var55 - var57);
                        break;
                     case 3:
                     case 4:
                        GL11.glVertex3d(var52, var54, var55);
                        GL11.glVertex3d(var52 - var57, var54 - var57, var55);
                        GL11.glVertex3d(var52 + var57, var54 + var57, var55);
                        GL11.glVertex3d(var52, var54, var55);
                        GL11.glVertex3d(var52 + var57, var54 - var57, var55);
                        GL11.glVertex3d(var52 - var57, var54 + var57, var55);
                        break;
                     case 5:
                     case 6:
                        GL11.glVertex3d(var52, var54, var55);
                        GL11.glVertex3d(var52 - var57, var54, var55 - var57);
                        GL11.glVertex3d(var52 + var57, var54, var55 + var57);
                        GL11.glVertex3d(var52, var54, var55);
                        GL11.glVertex3d(var52 + var57, var54, var55 - var57);
                        GL11.glVertex3d(var52 - var57, var54, var55 + var57);
                  }
               }

               GL11.glEnd();
               GL11.glDisable(3042);
               GL11.glEnable(3553);
               GL11.glEnable(2929);
               GL11.glDisable(32925);
               GL11.glDepthMask(true);
               GL11.glDisable(2848);
               GL11.glPopMatrix();
            }
         }
      }
   }

   public Trajectories() {
      super("Trajectories", Category.render, 0);
      this.addSetting(autoScale = new ButtonSetting("Auto-scale", true));
      this.addSetting(disableUnchargedBow = new ButtonSetting("Disable uncharged bow", true));
      this.addSetting(highlightOnEntity = new ButtonSetting("Highlight on entity", true));
      this.addSetting(shortenLine = new ButtonSetting("Shorten line", false));
   }
}
