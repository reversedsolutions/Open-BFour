package keystrokesmod.module.render;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map.Entry;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.HypixelUtils;
import keystrokesmod.unnamed.RenderUtils;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;

public class ItemESP extends Module {
   public static ButtonSetting disableIron;

   public static void renderItemHighlight(int var0, int var1, int var2, double var3, double var5, double var7, double var9) {
      var3 -= mc.getRenderManager().viewerPosX;
      var5 -= mc.getRenderManager().viewerPosY;
      var7 -= mc.getRenderManager().viewerPosZ;
      GL11.glPushMatrix();
      GL11.glBlendFunc(770, 771);
      GL11.glEnable(3042);
      GL11.glLineWidth(2.0F);
      GL11.glDisable(3553);
      GL11.glDisable(2929);
      GL11.glDepthMask(false);
      float var11 = (var0 >> 16 & 0xFF) / 255.0F;
      float var12 = (var0 >> 8 & 0xFF) / 255.0F;
      float var13 = (var0 & 0xFF) / 255.0F;
      float var14 = Math.min(Math.max(0.2F, (float)(0.009999999776482582 * var9)), 0.4F);
      AxisAlignedBB var15 = new AxisAlignedBB(var3 - var14, var5, var7 - var14, var3 + var14, var5 + var14 * 2.0F, var7 + var14);
      RenderUtils.drawFilledBox(var15, var11, var12, var13, 0.35F);
      GL11.glEnable(3553);
      GL11.glEnable(2929);
      GL11.glDepthMask(true);
      GL11.glDisable(3042);
      GL11.glPopMatrix();
      GlStateManager.pushMatrix();
      GlStateManager.translate((float)var3, (float)var5 + 0.3, (float)var7);
      GlStateManager.rotate(-mc.getRenderManager().playerViewY, 0.0F, 1.0F, 0.0F);
      GlStateManager.rotate(mc.getRenderManager().playerViewX, 1.0F, 0.0F, 0.0F);
      float var16 = Math.min(Math.max(0.02266667F, (float)(0.001500000013038516 * var9)), 0.07F);
      GlStateManager.scale(-var16, -var16, -var16);
      GlStateManager.depthMask(false);
      GlStateManager.disableDepth();
      String var17 = String.valueOf(var2);
      int var18 = mc.fontRendererObj.getStringWidth(var17) / 2;
      float var19 = -var18 + var16 * 3.5F;
      float var20 = -(123.805F * var16 - 2.47494F);
      mc.fontRendererObj.drawString(var17, var19, var20, var1, true);
      GlStateManager.enableDepth();
      GlStateManager.depthMask(true);
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      GlStateManager.popMatrix();
   }

   static double getAdjustedDistance(Item var0, double var1, double var3, double var5) {
      double var7 = HypixelUtils.hashPosition(var1, var3, var5);
      if (var0 != Items.iron_ingot) {
         if (var0 != Items.gold_ingot) {
            if (var0 != Items.diamond) {
               if (var0 == Items.emerald) {
                  var7 += 0.455;
               }
            } else {
               var7 += 0.355;
            }
         } else {
            var7 += 0.255;
         }
      } else {
         var7 += 0.155;
      }

      return var7;
   }

   public ItemESP() {
      super("ItemESP", Category.render, 0);
      this.addSetting(disableIron = new ButtonSetting("Disable iron", false));
   }

   @SubscribeEvent
   public void onRenderWorldLast(RenderWorldLastEvent var1) {
      if (ClientUtils.isInGame()) {
         HashMap var2 = new HashMap();
         HashMap var3 = new HashMap();

         for (Entity var5 : mc.theWorld.loadedEntityList) {
            if (var5 instanceof EntityItem && var5.ticksExisted >= 3) {
               EntityItem var6 = (EntityItem)var5;
               if (var6.getEntityItem().stackSize != 0) {
                  Item var7 = var6.getEntityItem().getItem();
                  if (isTrackedItem(var7)) {
                     int var8 = var6.getEntityItem().stackSize;
                     double var9 = getAdjustedDistance(var7, var5.posX, var5.posY, var5.posZ);
                     Integer var11 = (Integer)var3.get(var9);
                     if (var11 == null) {
                        var11 = var8;
                        List var12 = (List)var2.get(var7);
                        if (var12 == null) {
                           var12 = new ArrayList();
                        }

                        var12.add(var6);
                        var2.put(var7, var12);
                     } else {
                        var11 = var11 + var8;
                     }

                     var3.put(var9, var11);
                  }
               }
            }
         }

         if (!var2.isEmpty()) {
            float var28 = ClientUtils.getTimer().renderPartialTicks;
            for (Object entryObj : var2.entrySet()) {
               Entry var30 = (Entry)entryObj;
               Item var31 = (Item)var30.getKey();
               int var32;
               int var33;
               if (var31 == Items.iron_ingot) {
                  var33 = -1;
                  var32 = -1;
               } else if (var31 == Items.gold_ingot) {
                  var32 = -331703;
                  var33 = -152;
               } else if (var31 == Items.diamond) {
                  var32 = -10362113;
                  var33 = -7667713;
               } else if (var31 == Items.emerald) {
                  var32 = -15216030;
                  var33 = -14614644;
               } else {
                  continue;
               }

               for (EntityItem var35 : (List<EntityItem>)var30.getValue()) {
                  double var36 = getAdjustedDistance(var31, var35.posX, var35.posY, var35.posZ);
                  double var14 = var35.lastTickPosX + (var35.posX - var35.lastTickPosX) * var28;
                  double var16 = var35.lastTickPosY + (var35.posY - var35.lastTickPosY) * var28;
                  double var18 = var35.lastTickPosZ + (var35.posZ - var35.lastTickPosZ) * var28;
                  double var20 = mc.thePlayer.lastTickPosX + (mc.thePlayer.posX - mc.thePlayer.lastTickPosX) * var28 - var14;
                  double var22 = mc.thePlayer.lastTickPosY + (mc.thePlayer.posY - mc.thePlayer.lastTickPosY) * var28 - var16;
                  double var24 = mc.thePlayer.lastTickPosZ + (mc.thePlayer.posZ - mc.thePlayer.lastTickPosZ) * var28 - var18;
                  double var26 = Math.sqrt(var20 * var20 + var22 * var22 + var24 * var24);
                  renderItemHighlight(var32, var33, (Integer)var3.get(var36), var14, var16, var18, var26);
               }
            }
         }
      }
   }

   static boolean isTrackedItem(Item var0) {
      return !disableIron.getValue() && var0 == Items.iron_ingot || var0 == Items.gold_ingot || var0 == Items.diamond || var0 == Items.emerald;
   }
}
