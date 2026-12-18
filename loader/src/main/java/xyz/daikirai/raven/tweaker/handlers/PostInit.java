package xyz.daikirai.raven.tweaker.handlers;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import xyz.daikirai.raven.Defaults;

public class PostInit implements Defaults {
   public static void processPacketReceived(Packet var0, INetHandler var1) {
      if (Defaults.eventHandler() == null) {
         if (var0 != null) {
            var0.processPacket(var1);
         }
      } else {
         Defaults.invokeMethod(Defaults.eventHandler(), "processPacketReceived", void.class, var0, var1);
      }
   }

   public static void getMouseOver() {
      Defaults.invokeMethod(Defaults.eventHandler(), "getMouseOver", void.class);
   }

   public static void onUpdate() {
      Defaults.invokeMethod(Defaults.eventHandler(), "onUpdate", void.class);
   }

   public static void postPlayerInput() {
      Defaults.invokeMethod(Defaults.eventHandler(), "postPlayerInput", void.class);
   }

   public static boolean processPacketSent(Packet var0) {
      Object var1 = Defaults.eventHandler();
      if (var1 == null) {
         return true;
      }
      Object var2 = Defaults.invokeMethod(var1, "processPacketSent", boolean.class, var0);
      return var2 instanceof Boolean ? (Boolean)var2 : true;
   }

   public static void onUpdateWalkingPlayer() {
      Defaults.invokeMethod(Defaults.eventHandler(), "onUpdateWalkingPlayer", void.class);
   }

   public static void onPlayerSlowdown() {
      if (Defaults.eventHandler() == null) {
         if (mc != null && mc.thePlayer != null && mc.thePlayer.movementInput != null) {
            mc.thePlayer.movementInput.moveStrafe *= 0.2F;
            mc.thePlayer.movementInput.moveForward *= 0.2F;
         }
      } else {
         Defaults.invokeMethod(Defaults.eventHandler(), "onPlayerSlowdown", void.class);
      }
   }

   public static float getHurtCam() {
      Object var0 = Defaults.eventHandler();
      if (var0 == null) {
         return 1.0F;
      }
      Object var1 = Defaults.invokeMethod(var0, "getHurtCam", float.class);
      return var1 instanceof Float ? (Float)var1 : 1.0F;
   }

   public static boolean stopOnEdge(Entity var0) {
      boolean var1 = var0 != null && var0.isSneaking();
      Object var2 = Defaults.eventHandler();
      if (var2 == null) {
         return var1;
      }
      Object var3 = Defaults.invokeMethod(var2, "stopOnEdge", boolean.class, var0);
      return var3 instanceof Boolean ? (Boolean)var3 : var1;
   }

   public static float getCustomYaw(Entity var0) {
      float var1 = var0 == null ? 0.0F : var0.rotationYaw;
      Object var2 = Defaults.eventHandler();
      if (var2 == null) {
         return var1;
      }
      Object var3 = Defaults.invokeMethod(var2, "getCustomYaw", float.class, var0);
      return var3 instanceof Float ? (Float)var3 : var1;
   }

   public static boolean isBlocking(EntityPlayer var0) {
      boolean var1 = false;
      if (var0 != null && var0.isUsingItem()) {
         ItemStack var2 = var0.getItemInUse();
         if (var2 != null && var2.getItem() != null) {
            var1 = var2.getItem().getItemUseAction(var2) == EnumAction.BLOCK;
         }
      }
      Object var3 = Defaults.eventHandler();
      if (var3 == null) {
         return var1;
      }
      Object var4 = Defaults.invokeMethod(var3, "isBlocking", boolean.class, var0);
      return var4 instanceof Boolean ? (Boolean)var4 : var1;
   }

   public static void onAttackSlowdown(Entity var0) {
      if (Defaults.eventHandler() == null) {
         if (mc != null && mc.thePlayer != null) {
            mc.thePlayer.motionX *= 0.6;
            mc.thePlayer.motionZ *= 0.6;
            mc.thePlayer.setSprinting(false);
         }
      } else {
         Defaults.invokeMethod(Defaults.eventHandler(), "onAttackSlowdown", void.class, var0);
      }
   }
}
