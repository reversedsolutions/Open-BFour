package keystrokesmod.module.minigames;

import java.util.List;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.TextSetting;
import keystrokesmod.module.world.AntiBot;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.ModuleManager;
import keystrokesmod.unnamed.PlayerUtils;
import keystrokesmod.unnamed.RenderUtils;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemHoe;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;

public class Quakecraft extends Module {
   public static ButtonSetting hitboxESP;
   public static TextSetting description;
   public static int shotCooldown = 0;
   public static boolean shotPending;
   public static Object[] aimTarget;
   public static ButtonSetting aimbot;
   public static EntityPlayer lastTargetPlayer;
   public static boolean reloading;

   @SubscribeEvent
   public void onRenderWorldLast(RenderWorldLastEvent var1) {
      if (hitboxESP.getValue() && ClientUtils.isInGame()) {
         for (EntityPlayer var3 : mc.theWorld.playerEntities) {
            if (var3 != mc.thePlayer && !isInvalidTarget(var3) && !AntiBot.isBotEntity(var3)) {
               if (aimTarget != null && aimTarget[0].equals(var3)) {
                  this.renderHitbox(var3, 1.0F, 0.45F, 0.45F);
               } else {
                  this.renderHitbox(var3, 0.45F, 1.0F, 1.0F);
               }
            }
         }
      }
   }

   public static void executeShot() {
      shotPending = false;
      if (aimTarget != null) {
         PlayerUtils.rightClickMouse();
         lastTargetPlayer = null;
         shotCooldown = 10;
         ClientUtils.sendDebugMessage(
            ModuleManager.quakecraft,
            "&7Shooting target: &d"
               + ((EntityPlayer)aimTarget[0]).getName()
               + " &b"
               + aimTarget[1]
               + " &b"
               + aimTarget[2]
               + " &7existed: &d"
               + ((EntityPlayer)aimTarget[0]).ticksExisted
         );
      }
   }

   @Override
   public void onDisable() {
      reloading = false;
      shotPending = false;
      shotCooldown = 0;
      aimTarget = null;
      lastTargetPlayer = null;
   }

   static Object[] rayTraceTarget(double var0, Vec3 var2, float var3, float var4) {
      float var5 = MathHelper.cos(-var3 * (float) (Math.PI / 180.0) - (float) Math.PI);
      float var6 = MathHelper.sin(-var3 * (float) (Math.PI / 180.0) - (float) Math.PI);
      float var7 = -MathHelper.cos(-var4 * (float) (Math.PI / 180.0));
      float var8 = MathHelper.sin(-var4 * (float) (Math.PI / 180.0));
      Vec3 var9 = new Vec3(var6 * var7, var8, var5 * var7);
      Vec3 var10 = var2.addVector(var9.xCoord * var0, var9.yCoord * var0, var9.zCoord * var0);
      List<Entity> var11 = (List<Entity>)mc.theWorld
         .getEntitiesWithinAABBExcludingEntity(
            mc.getRenderViewEntity(),
            mc.getRenderViewEntity().getEntityBoundingBox().addCoord(var9.xCoord * var0, var9.yCoord * var0, var9.zCoord * var0).expand(1.0, 1.0, 1.0)
         );
      if (lastTargetPlayer != null) {
         for (Entity var13 : var11) {
            if (var13.equals(lastTargetPlayer)) {
               float var14 = (float)(var13.getCollisionBorderSize() * 1.3);
               AxisAlignedBB var15 = var13.getEntityBoundingBox().expand(var14, var14, var14);
               MovingObjectPosition var16 = var15.calculateIntercept(var2, var10);
               if (var16 != null && ClientUtils.hasLineOfSight(var2, var16.hitVec)) {
                  return new Object[]{var13, var3, var4};
               }

               lastTargetPlayer = null;
            }
         }
      }

      for (Entity var18 : var11) {
         if (var18 instanceof EntityPlayer && var18.canBeCollidedWith() && !isInvalidTarget((EntityPlayer)var18) && !AntiBot.isBotEntity(var18)) {
            float var19 = (float)(var18.getCollisionBorderSize() * 1.3);
            AxisAlignedBB var20 = var18.getEntityBoundingBox().expand(var19, var19, var19);
            MovingObjectPosition var21 = var20.calculateIntercept(var2, var10);
            if (var21 != null && ClientUtils.hasLineOfSight(var2, var21.hitVec)) {
               lastTargetPlayer = (EntityPlayer)var18;
               return new Object[]{var18, var3, var4};
            }
         }
      }

      return null;
   }

   public static float[] getAimRotations() {
      if (!aimbot.getValue() || aimTarget == null) {
         return null;
      } else {
         return mc.thePlayer.getCurrentEquippedItem() != null && mc.thePlayer.getCurrentEquippedItem().getItem() instanceof ItemHoe
            ? new float[]{(Float)aimTarget[1], (Float)aimTarget[2]}
            : null;
      }
   }

   void renderHitbox(Entity var1, float var2, float var3, float var4) {
      double var5 = var1.lastTickPosX + (var1.posX - var1.lastTickPosX) * ClientUtils.getTimer().renderPartialTicks - mc.getRenderManager().viewerPosX;
      double var7 = var1.lastTickPosY + (var1.posY - var1.lastTickPosY) * ClientUtils.getTimer().renderPartialTicks - mc.getRenderManager().viewerPosY;
      double var9 = var1.lastTickPosZ + (var1.posZ - var1.lastTickPosZ) * ClientUtils.getTimer().renderPartialTicks - mc.getRenderManager().viewerPosZ;
      float var11 = (float)(var1.getCollisionBorderSize() * 3.5);
      AxisAlignedBB var12 = var1.getEntityBoundingBox().expand(var11, var11, var11);
      AxisAlignedBB var13 = new AxisAlignedBB(
         var12.minX - var1.posX + var5,
         var12.minY - var1.posY + var7,
         var12.minZ - var1.posZ + var9,
         var12.maxX - var1.posX + var5,
         var12.maxY - var1.posY + var7,
         var12.maxZ - var1.posZ + var9
      );
      GL11.glBlendFunc(770, 771);
      GL11.glEnable(3042);
      GL11.glDisable(3553);
      GL11.glLineWidth(2.0F);
      RenderUtils.drawFilledBoxDefaultAlpha(var13, var2, var3, var4);
      GL11.glEnable(3553);
      GL11.glDisable(3042);
   }

   static Object[] findTarget() {
      double var0 = 75.0;
      Vec3 var2 = mc.thePlayer.getPositionEyes(1.0F);

      for (int var3 = 0; var3 < 360; var3 += 3) {
         float var4 = mc.thePlayer.rotationYaw + var3;

         for (int var5 = 20; var5 < 90; var5 += 3) {
            float var6 = var5;
            Object[] var7 = rayTraceTarget(75.0, var2, var4, var6);
            if (var7 != null) {
               return var7;
            }
         }

         for (int var8 = 0; var8 < 110; var8 += 3) {
            float var9 = -var8;
            Object[] var10 = rayTraceTarget(75.0, var2, var4, var9);
            if (var10 != null) {
               return var10;
            }
         }
      }

      return null;
   }

   public static void updateTarget() {
      if (aimbot.getValue() && mc.thePlayer.getCurrentEquippedItem() != null && mc.thePlayer.getCurrentEquippedItem().getItem() instanceof ItemHoe) {
         if (shotCooldown <= 0 || --shotCooldown == 0 || shotCooldown <= 7) {
            if ((aimTarget = findTarget()) != null && !reloading && shotCooldown == 0) {
               shotPending = true;
            }
         }
      }
   }

   public Quakecraft() {
      super("Quakecraft", Category.minigames, 0);
      this.addSetting(description = new TextSetting("For Hypixel Quakecraft."));
      this.addSetting(aimbot = new ButtonSetting("Aimbot", false));
      this.addSetting(hitboxESP = new ButtonSetting("Hitbox ESP", false));
   }

   static boolean isInvalidTarget(EntityPlayer var0) {
      return var0.deathTime != 0 || var0.isInvisible() || var0.ticksExisted < 30;
   }

   @SubscribeEvent
   public void onChatReceived(ClientChatReceivedEvent var1) {
      if (var1.type == 2 && ClientUtils.isInGame()) {
         String var2 = ClientUtils.stripColorCodes(var1.message.getUnformattedText());
         if (!var2.isEmpty()) {
            if (var2.contains("seconds")) {
               try {
                  double var3 = Double.parseDouble(var2.split(" ")[1]);
                  reloading = var3 != 0.0;
               } catch (Exception var5) {
                  ClientUtils.sendMessage("&cError parsing reload time.");
               }
            }
         }
      }
   }
}
