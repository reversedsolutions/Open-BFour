package xyz.daikirai.raven.tweaker.handlers;

import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.client.shader.ShaderGroup;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import xyz.daikirai.raven.Defaults;

public class PostInitRender implements Defaults {
   public static boolean spoofingItem;
   public static int stopSpoofTick;
   public static boolean resetAnimationProgress;
   public static int extraSpoofTicks;

   public static float setAnimationProgress(float var0) {
      if (resetAnimationProgress) {
         resetAnimationProgress = false;
         return 0.0F;
      } else {
         return var0;
      }
   }

   public static boolean shouldCameraClip() {
      Object var0 = Defaults.eventHandler();
      if (var0 == null) {
         return true;
      }
      Object var1 = Defaults.invokeMethod(var0, "shouldCameraClip", boolean.class);
      return var1 instanceof Boolean ? (Boolean)var1 : true;
   }

   public static boolean modifyBlock() {
      Object var0 = Defaults.eventHandler();
      if (var0 == null) {
         return false;
      }
      Object var1 = Defaults.invokeMethod(var0, "modifyBlock", boolean.class);
      return var1 instanceof Boolean && (Boolean)var1;
   }

   public static void renderOutline(Framebuffer var0, ShaderGroup var1, ICamera var2, float var3) {
      Defaults.invokeMethod(Defaults.eventHandler(), "renderOutline", void.class, var0, var1, var2, var3);
   }

   public static float getRotationPitchHead(EntityLivingBase var0, float var1) {
      float var2 = var0 == null ? 0.0F : var0.prevRotationPitch + (var0.rotationPitch - var0.prevRotationPitch) * var1;
      Object var3 = Defaults.eventHandler();
      if (var3 == null) {
         return var2;
      }
      Object var4 = Defaults.invokeMethod(var3, "getRotationPitchHead", float.class, var0, var1);
      return var4 instanceof Float ? (Float)var4 : var2;
   }

   public static boolean isRenderEntityOutlines(boolean var0, Framebuffer var1, ShaderGroup var2) {
      if (var1 == null || var2 == null || mc == null || mc.thePlayer == null) {
         return false;
      }
      Object var3 = Defaults.eventHandler();
      if (var3 == null) {
         return var0;
      }
      Object var4 = Defaults.invokeMethod(var3, "isRenderEntityOutlines", boolean.class, var0);
      return var4 instanceof Boolean ? (Boolean)var4 : var0;
   }

   public static void updateOutlineRender(
      RendererLivingEntity var0, EntityLivingBase var1, float var2, float var3, float var4, float var5, float var6, float var7
   ) {
      Defaults.invokeMethod(Defaults.eventHandler(), "updateOutlineRender", void.class, var0, var1, var2, var3, var4, var5, var6, var7);
   }

   public static <E extends EntityLivingBase> void doRenderLayer(
      RendererLivingEntity var0, LayerRenderer var1, E var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9
   ) {
      Defaults.invokeMethod(Defaults.eventHandler(), "doRenderLayer", void.class, var0, var1, var2, var3, var4, var5, var6, var7, var8, var9);
   }

   public static ItemStack getItemToRender(ItemStack var0) {
      Object var1 = Defaults.eventHandler() == null
         ? null
         : Defaults.invokeMethod(Defaults.eventHandler(), "getItemToRender", Object.class, var0);
      if (var1 != null) {
         if (var1.equals(0)) {
            var0 = null;
         } else if (var1 instanceof ItemStack) {
            var0 = (ItemStack)var1;
         }
         resetAnimationProgress = true;
         spoofingItem = true;
      } else {
         EntityPlayer var2 = mc == null ? null : mc.thePlayer;
         if (spoofingItem && var2 != null) {
            var0 = var2.getHeldItem();
            stopSpoofTick = var2.ticksExisted;
            extraSpoofTicks = 5;
         }

         if (extraSpoofTicks > 0) {
            if (var2 != null) {
               resetAnimationProgress = true;
               if (var2.ticksExisted != stopSpoofTick) {
                  stopSpoofTick++;
                  extraSpoofTicks--;
               }
            } else {
               extraSpoofTicks = 0;
            }
         }

         spoofingItem = false;
      }

      return var0;
   }

   public static int getItemInUseCount(EntityPlayer var0, int var1) {
      Object var2 = Defaults.eventHandler();
      if (var2 == null) {
         return var1;
      }
      Object var3 = Defaults.invokeMethod(var2, "getItemInUseCount", int.class, var0, var1);
      return var3 instanceof Integer ? (Integer)var3 : var1;
   }
}
