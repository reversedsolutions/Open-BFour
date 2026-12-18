package keystrokesmod.module.player;

import java.lang.reflect.Field;
import keystrokesmod.enums.ReflectField;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.KeystrokesMod;
import keystrokesmod.unnamed.ModuleManager;
import keystrokesmod.unnamed.PacketUtils;
import keystrokesmod.unnamed.ReflectionManager;
import net.minecraft.network.play.client.C03PacketPlayer.C06PacketPlayerPosLook;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;
import net.minecraft.network.play.server.S08PacketPlayerPosLook.EnumFlags;

public class NoRotate extends Module {
   public static long lastSetbackTime;
   public static long lastRotationSetbackTime;

   public static boolean hasRecentRotationSetback(long var0) {
      return ClientUtils.absDiff(lastRotationSetbackTime, System.currentTimeMillis()) < var0;
   }

   static void onSetback() {
      if (KeystrokesMod.debugMode) {
         ClientUtils.sendDebugMessage(ModuleManager.noRotate, "&7received setback, skip: " + ModuleManager.isEnabled(ModuleManager.noRotate));
      }

      if (ModuleManager.isEnabled(ModuleManager.longJump)) {
         ClientUtils.sendModuleMessage(ModuleManager.longJump, "&cReceived setback, disabling.");
         ModuleManager.longJump.disable();
      }
   }

   public static boolean hasRecentSetback(long var0) {
      return ClientUtils.absDiff(lastSetbackTime, System.currentTimeMillis()) < var0;
   }

   public NoRotate() {
      super("NoRotate", Category.player, 0);
   }

   public static boolean processSetback(S08PacketPlayerPosLook var0) {
      if (!ReflectionManager.reflectionError) {
         if (KeystrokesMod.debugMode) {
            ClientUtils.sendMessage("&es08 &7" + var0.getYaw() + " " + var0.getPitch());
            ClientUtils.sendMessage("  &7" + var0.getX() + " " + var0.getY() + " " + var0.getZ());
            ClientUtils.sendMessage("  &7dist: &b" + mc.thePlayer.getDistance(var0.getX(), var0.getY(), var0.getZ()));
         }

         lastSetbackTime = System.currentTimeMillis();
         if (var0.getPitch() != 0.0F) {
            lastRotationSetbackTime = lastSetbackTime;
            onSetback();
            if (ModuleManager.isEnabled(ModuleManager.noRotate)) {
               double var1 = var0.getX();
               double var3 = var0.getY();
               double var5 = var0.getZ();
               float var7 = var0.getYaw();
               float var8 = var0.getPitch();
               if (!var0.func_179834_f().contains(EnumFlags.X)) {
                  mc.thePlayer.motionX = 0.0;
               } else {
                  var1 += mc.thePlayer.posX;
               }

               if (!var0.func_179834_f().contains(EnumFlags.Y)) {
                  mc.thePlayer.motionY = 0.0;
               } else {
                  var3 += mc.thePlayer.posY;
               }

               if (!var0.func_179834_f().contains(EnumFlags.Z)) {
                  mc.thePlayer.motionZ = 0.0;
               } else {
                  var5 += mc.thePlayer.posZ;
               }

               if (var0.func_179834_f().contains(EnumFlags.X_ROT)) {
                  var8 += mc.thePlayer.rotationPitch;
               }

               if (var0.func_179834_f().contains(EnumFlags.Y_ROT)) {
                  var7 += mc.thePlayer.rotationYaw;
               }

               mc.thePlayer.prevPosX = var1;
               mc.thePlayer.prevPosY = var3;
               mc.thePlayer.prevPosZ = var5;
               mc.thePlayer.setPosition(var1, var3, var5);
               var7 %= 360.0F;
               var8 %= 360.0F;
               PacketUtils.sendPacket(
                  new C06PacketPlayerPosLook(mc.thePlayer.posX, mc.thePlayer.getEntityBoundingBox().minY, mc.thePlayer.posZ, var7, var8, false)
               );

               try {
                  Field var9 = ReflectField.doneLoadingTerrain.get();
                  if (!var9.getBoolean(mc.getNetHandler())) {
                     mc.thePlayer.prevPosX = mc.thePlayer.posX;
                     mc.thePlayer.prevPosY = mc.thePlayer.posY;
                     mc.thePlayer.prevPosZ = mc.thePlayer.posZ;
                     var9.set(mc.getNetHandler(), true);
                     mc.displayGuiScreen(null);
                  }
               } catch (IllegalAccessException var10) {
               }

               return false;
            } else {
               return true;
            }
         } else {
            return true;
         }
      } else {
         return true;
      }
   }
}
