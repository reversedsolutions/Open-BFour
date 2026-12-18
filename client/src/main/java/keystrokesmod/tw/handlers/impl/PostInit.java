package keystrokesmod.tw.handlers.impl;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles.Lookup;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import keystrokesmod.Defaults;
import keystrokesmod.enums.AutoSwapTarget;
import keystrokesmod.enums.ReflectField;
import keystrokesmod.enums.ReflectionMethod;
import keystrokesmod.module.combat.AutoClicker;
import keystrokesmod.module.combat.KillAura;
import keystrokesmod.module.combat.Reach;
import keystrokesmod.module.combat.Reduce;
import keystrokesmod.module.movement.Bhop;
import keystrokesmod.module.movement.Dolphin;
import keystrokesmod.module.movement.KeepSprint;
import keystrokesmod.module.movement.NoSlow;
import keystrokesmod.module.player.AntiAFK;
import keystrokesmod.module.player.AutoSwap;
import keystrokesmod.module.player.AutoTool;
import keystrokesmod.module.player.Freecam;
import keystrokesmod.module.player.Safewalk;
import keystrokesmod.module.player.Scaffold;
import keystrokesmod.module.player.Tower;
import keystrokesmod.module.render.NoHurtCam;
import keystrokesmod.module.render.PlayerESP;
import keystrokesmod.unnamed.CapeRenderer;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.EventHandler;
import keystrokesmod.unnamed.ModuleDispatcher;
import keystrokesmod.unnamed.ModuleManager;
import keystrokesmod.unnamed.PacketManager;
import keystrokesmod.unnamed.PlayerMotion;
import keystrokesmod.unnamed.ReflectionManager;
import keystrokesmod.unnamed.RenderHelper;
import keystrokesmod.unnamed.RenderUtils;
import keystrokesmod.unnamed.RotationManager;
import keystrokesmod.unnamed.RotationUtils;
import keystrokesmod.unnamed.ScriptManager;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.client.renderer.entity.layers.LayerCape;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.client.shader.ShaderGroup;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.client.C0BPacketEntityAction;
import net.minecraft.network.play.client.C03PacketPlayer.C04PacketPlayerPosition;
import net.minecraft.network.play.client.C03PacketPlayer.C05PacketPlayerLook;
import net.minecraft.network.play.client.C03PacketPlayer.C06PacketPlayerPosLook;
import net.minecraft.network.play.client.C0BPacketEntityAction.Action;
import net.minecraft.util.MathHelper;
import org.lwjgl.input.Mouse;

public class PostInit implements Defaults {
   public static boolean isRenderEntityOutlines(boolean var0) {
      return PlayerESP.isOutlineEnabled(var0) ? true : !var0 && mc.thePlayer.isSpectator() && mc.gameSettings.keyBindSpectatorOutlines.isKeyDown();
   }

   public static Object getItemToRender(ItemStack var0) {
      if (AutoSwap.spoofItem.getValue() && AutoSwapTarget.Scaffold.slotIndex != -1 && Scaffold.scaffolding) {
         if (AutoSwapTarget.Scaffold.slotIndex != mc.thePlayer.inventory.currentItem) {
            ItemStack var2 = AutoSwapTarget.Scaffold.getItemStack();
            return var2 == null ? 0 : var2;
         } else {
            return null;
         }
      } else if (AutoTool.previousSlot != -1 && AutoTool.spoofItem.getValue()) {
         ItemStack var1 = mc.thePlayer.inventory.getStackInSlot(AutoTool.previousSlot);
         return var1 == null ? 0 : var1;
      } else {
         return null;
      }
   }

   public static boolean isBlocking(EntityPlayer var0) {
      return var0 == mc.thePlayer && KillAura.blocking && ClientUtils.isHoldingSword()
         ? true
         : var0.isUsingItem() && var0.getItemInUse().getItem().getItemUseAction(var0.getItemInUse()) == EnumAction.BLOCK;
   }

   public static float getCustomYaw(Entity var0) {
      return var0 == mc.thePlayer && RotationManager.rotating && RotationManager.rotationSource.fix() ? RotationManager.rotationYaw : var0.rotationYaw;
   }

   public static <E extends EntityLivingBase> void doRenderLayer(
      RendererLivingEntity var0, LayerRenderer var1, E var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9
   ) {
      if (var2 instanceof AbstractClientPlayer && var1 instanceof LayerCape) {
         CapeRenderer.renderCape((RenderPlayer)var0, (AbstractClientPlayer)var2, var5);
      } else {
         var1.doRenderLayer(var2, var3, var4, var5, var6, var7, var8, var9);
      }
   }

   public static float getHurtCam() {
      return NoHurtCam.multiplier.getValueInt();
   }

   public static void onUpdateWalkingPlayer() {
      Field var0 = ReflectField.serverSprintState.get();
      Field var1 = ReflectField.serverSneakState.get();
      Field var2 = ReflectField.lastReportedPosX.get();
      Field var3 = ReflectField.lastReportedPosY.get();
      Field var4 = ReflectField.lastReportedPosZ.get();
      Field var5 = ReflectField.lastReportedYaw.get();
      Field var6 = ReflectField.lastReportedPitch.get();
      Field var7 = ReflectField.positionUpdateTicks.get();

      try {
         float var8;
         float var9;
         if (!RotationManager.rotating) {
            if (!RotationManager.wasRotating) {
               var8 = mc.thePlayer.rotationYaw;
               var9 = mc.thePlayer.rotationPitch;
            } else {
               var8 = RotationManager.rotationYaw - RotationManager.rotationYaw % 360.0F + mc.thePlayer.rotationYaw % 360.0F;
               var9 = mc.thePlayer.rotationPitch;
               mc.thePlayer.rotationYaw = mc.thePlayer.prevRotationYaw = mc.thePlayer.renderArmYaw = mc.thePlayer.prevRenderArmYaw = var8;
            }
         } else {
            var8 = RotationManager.rotationYaw;
            var9 = RotationManager.rotationPitch;
         }

         PlayerMotion var10 = new PlayerMotion(
            mc.thePlayer.posX,
            mc.thePlayer.getEntityBoundingBox().minY,
            mc.thePlayer.posZ,
            var8,
            var9,
            mc.thePlayer.onGround,
            mc.thePlayer.isSprinting(),
            mc.thePlayer.isSneaking()
         );
         ModuleDispatcher.dispatchPreMotion(var10);
         if (var8 != var10.yaw || var9 != var10.pitch) {
            var8 = var10.yaw;
            RotationManager.rotationYaw = var10.yaw;
            var9 = var10.pitch;
            RotationManager.rotationPitch = var10.pitch;
            RotationManager.rotating = true;
         }

         boolean var11 = var10.sprinting;
         if (var11 != var0.getBoolean(mc.thePlayer)) {
            if (!var11) {
               mc.getNetHandler().addToSendQueue(new C0BPacketEntityAction(mc.thePlayer, Action.STOP_SPRINTING));
            } else {
               mc.getNetHandler().addToSendQueue(new C0BPacketEntityAction(mc.thePlayer, Action.START_SPRINTING));
            }

            var0.setBoolean(mc.thePlayer, var11);
         }

         boolean var12 = var10.sneaking;
         if (var12 != var1.getBoolean(mc.thePlayer)) {
            if (!var12) {
               mc.getNetHandler().addToSendQueue(new C0BPacketEntityAction(mc.thePlayer, Action.STOP_SNEAKING));
            } else {
               mc.getNetHandler().addToSendQueue(new C0BPacketEntityAction(mc.thePlayer, Action.START_SNEAKING));
            }

            var1.setBoolean(mc.thePlayer, var12);
         }

         if (mc.getRenderViewEntity() == mc.thePlayer || Freecam.isSpoofModeActive()) {
            float var13 = var5.getFloat(mc.thePlayer);
            float var14 = var6.getFloat(mc.thePlayer);
            if (RotationManager.rotating) {
               RotationUtils.rotateBody(var8);
            }

            RotationManager.wasRotating = RotationManager.rotating;
            RotationManager.setLastRotation(var8, var9, var14);
            double var15 = var10.x - var2.getDouble(mc.thePlayer);
            double var17 = var10.y - var3.getDouble(mc.thePlayer);
            double var19 = var10.z - var4.getDouble(mc.thePlayer);
            double var21 = var8 - var13;
            double var23 = var9 - var14;
            int var25 = var7.getInt(mc.thePlayer);
            boolean var26 = var15 * var15 + var17 * var17 + var19 * var19 > 9.0E-4 || var25 >= 20;
            boolean var27 = var21 != 0.0 || var23 != 0.0;
            if (mc.thePlayer.ridingEntity == null) {
               if (var26 && var27) {
                  mc.thePlayer.sendQueue.addToSendQueue(new C06PacketPlayerPosLook(var10.x, var10.y, var10.z, var8, var9, var10.onGround));
               } else if (!var26) {
                  if (!var27) {
                     mc.thePlayer.sendQueue.addToSendQueue(new C03PacketPlayer(var10.onGround));
                  } else {
                     mc.thePlayer.sendQueue.addToSendQueue(new C05PacketPlayerLook(var8, var9, var10.onGround));
                  }
               } else {
                  mc.thePlayer.sendQueue.addToSendQueue(new C04PacketPlayerPosition(var10.x, var10.y, var10.z, var10.onGround));
               }
            } else {
               mc.thePlayer
                  .sendQueue
                  .addToSendQueue(new C06PacketPlayerPosLook(mc.thePlayer.motionX, -999.0, mc.thePlayer.motionZ, var8, var9, var10.onGround));
               var26 = false;
            }

            if (!var26) {
               var7.setInt(mc.thePlayer, var25 + 1);
            } else {
               var2.setDouble(mc.thePlayer, var10.x);
               var3.setDouble(mc.thePlayer, var10.y);
               var4.setDouble(mc.thePlayer, var10.z);
               var7.setInt(mc.thePlayer, 0);
            }

            if (var27) {
               var5.setFloat(mc.thePlayer, var8);
               var6.setFloat(mc.thePlayer, var9);
            }

            ModuleDispatcher.dispatchPostMotion();
         }
      } catch (Exception var28) {
      }
   }

   public static void updateOutlineRender(
      RendererLivingEntity var0, EntityLivingBase var1, float var2, float var3, float var4, float var5, float var6, float var7
   ) {
      if (!ReflectionManager.reflectionError) {
         try {
            boolean var8 = PlayerESP.isOutlineEnabled(false);
            if (!var8) {
               int var9 = RenderUtils.getEntityTeamColor(var1);
               float var10 = (var9 >> 16 & 0xFF) / 255.0F;
               float var11 = (var9 >> 8 & 0xFF) / 255.0F;
               float var12 = (var9 & 0xFF) / 255.0F;
               GlStateManager.disableLighting();
               GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
               GlStateManager.color(var10, var11, var12, 1.0F);
               GlStateManager.disableTexture2D();
               GlStateManager.setActiveTexture(OpenGlHelper.lightmapTexUnit);
               GlStateManager.disableTexture2D();
               GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
            } else {
               int var14 = PlayerESP.getEntityColor(var1);
               if (var14 == 0) {
                  var14 = ClientUtils.getRainbowColor(2L, 0L);
               }

               RenderUtils.setTextureEnvColor(var14);
            }

            ReflectionMethod.renderModel.get().invoke(var0, var1, var2, var3, var4, var5, var6, 0.0625F);
            if (!var8) {
               GlStateManager.enableLighting();
               GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
               GlStateManager.enableTexture2D();
               GlStateManager.setActiveTexture(OpenGlHelper.lightmapTexUnit);
               GlStateManager.enableTexture2D();
               GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
            } else {
               ReflectionMethod.renderLayers.get().invoke(var0, var1, var2, var3, var7, var4, var5, var6, 0.0625F);
               RenderUtils.resetTextureEnv();
            }
         } catch (IllegalAccessException | InvocationTargetException var13) {
         }
      }
   }

   public static void getMouseOver() {
      if (!ModuleManager.isEnabled(ModuleManager.autoClicker)
         || !AutoClicker.leftClick.getValue()
         || !ClientUtils.isInGame()
         || !Mouse.isButtonDown(0)
         || !Reach.performReach()) {
         mc.entityRenderer.getMouseOver(1.0F);
      }
   }

   public static Object findMethodHandle(Object var0, Object var1, Object var2, Object var3, Object var4, Object var5) throws Throwable {
      return (Integer)var0 != 351
         ? (
            (Integer)var0 != 15433
               ? ((Lookup)var1).findSpecial((Class<?>)var2, (String)var3, (MethodType)var4, (Class<?>)var5)
               : ((Lookup)var1).findVirtual((Class<?>)var2, (String)var3, (MethodType)var4)
         )
         : ((Lookup)var1).findStatic((Class<?>)var2, (String)var3, (MethodType)var4);
   }

   public static float getRotationPitchHead(EntityLivingBase var0, float var1) {
      return RotationManager.getInterpolatedPitch(var0, var1);
   }

   public static boolean modifyBlock() {
      return false;
   }

   public static void onPlayerSlowdown() {
      NoSlow.applySlowdown();
   }

   public static void onAttackSlowdown(Entity var0) {
      if (!ModuleManager.isEnabled(ModuleManager.reduce)) {
         if (!ModuleManager.isEnabled(ModuleManager.keepSprint)) {
            mc.thePlayer.motionX *= 0.6;
            mc.thePlayer.motionZ *= 0.6;
            mc.thePlayer.setSprinting(false);
         } else {
            KeepSprint.handleAttackSlowdown(var0);
         }
      } else {
         Reduce.onAttackSlowdown(var0);
      }
   }

   public static void renderOutline(Framebuffer var0, ShaderGroup var1, ICamera var2, float var3) {
      RenderHelper.renderPlayerOutlines(var0, var1, var2, var3);
   }

   public static void postPlayerInput() {
      Scaffold.resetFloatMode();
      if (Tower.towerEnabled) {
         Tower.updateTower();
      }

      if (ModuleManager.isEnabled(ModuleManager.freecam)) {
         Freecam.resetFreezeSneak();
      }

      if (ModuleManager.isEnabled(ModuleManager.killAura)) {
         KillAura.applyBlockSlowdown();
      }

      if (ModuleManager.isEnabled(ModuleManager.bhop)) {
         Bhop.resetJumpInput();
      }

      if (ModuleManager.isEnabled(ModuleManager.noSlow)) {
         NoSlow.resetJumpState();
      }

      if (ModuleManager.isEnabled(ModuleManager.dolphin)) {
         Dolphin.onWaterTick();
      }

      if (ModuleManager.isEnabled(ModuleManager.antiAfk)) {
         AntiAFK.tryJump();
      }

      if (ScriptManager.scriptEventListener != null) {
         EventHandler.onPostPlayerInput();
      }

      if (RotationManager.rotating && RotationManager.rotationSource.fix()) {
         if (mc.thePlayer.movementInput.moveForward != 0.0F || mc.thePlayer.movementInput.moveStrafe != 0.0F) {
            double var0 = MathHelper.wrapAngleTo180_double(ClientUtils.getMoveYaw());
            double var2 = 0.0;
            double var4 = 0.0;
            double var6 = -1.0;

            for (float var8 = -1.0F; var8 <= 1.0F; var8++) {
               for (float var9 = -1.0F; var9 <= 1.0F; var9++) {
                  if (var8 != 0.0F || var9 != 0.0F) {
                     double var10 = MathHelper.wrapAngleTo180_double(ClientUtils.calculateMoveYaw(RotationManager.rotationYaw, var8, var9));
                     double var12 = Math.abs(var0 - var10);
                     if (var6 == -1.0 || var12 < var6) {
                        var6 = var12;
                        var2 = var8;
                        var4 = var9;
                     }
                  }
               }
            }

            if (mc.thePlayer.isSneaking()) {
               var2 *= 0.3;
               var4 *= 0.3;
            }

            mc.thePlayer.movementInput.moveForward = (float)var2;
            mc.thePlayer.movementInput.moveStrafe = (float)var4;
         }
      }
   }

   public static boolean shouldOutlineEntity(Entity var0) {
      return !PlayerESP.isOutlineEnabled(false) ? true : PlayerESP.shouldRenderEntity(var0);
   }

   public static int getItemInUseCount(EntityPlayer var0, int var1) {
      return var0 == mc.thePlayer && KillAura.blocking && ClientUtils.isHoldingSword() ? 1 : var1;
   }

   public static boolean shouldCameraClip() {
      return !ModuleManager.isEnabled(ModuleManager.noCameraClip);
   }

   public static void processPacketReceived(Packet var0, INetHandler var1) {
      PacketManager.onReceivePacket(var0, var1);
   }

   public static void onUpdate() {
      ModuleDispatcher.dispatchUpdate();
      float[] var0 = RotationManager.getModuleRotation(RotationManager.lastYaw, RotationManager.lastPitch);
      if (var0 == null) {
         RotationManager.rotating = false;
      } else {
         RotationManager.setRotation(var0);
         RotationManager.rotating = true;
      }
   }

   public static boolean processPacketSent(Packet var0) {
      return PacketManager.onSendPacket(var0);
   }

   public static Object resolveMethodHandle(Object[] var0) throws Throwable {
      try {
         return ((MethodHandle)findMethodHandle(
               Integer.parseInt((String)var0[3]),
               var0[4],
               Class.forName((String)var0[0]),
               var0[1],
               MethodType.fromMethodDescriptorString((String)var0[2], Class.forName(var0[4].toString()).getClassLoader()),
               Class.forName(var0[4].toString())
            ))
            .asType((MethodType)var0[5]);
      } catch (Throwable var2) {
         throw var2;
      }
   }

   public static boolean stopOnEdge(Entity var0) {
      if (var0 != mc.thePlayer || !mc.thePlayer.onGround) {
         return false;
      }

      if (Scaffold.shouldStopOnEdge()) {
         return true;
      }

      if (!ModuleManager.isEnabled(ModuleManager.safewalk)) {
         return mc.thePlayer.isSneaking();
      }

      if (!Safewalk.shift.getValue() && Safewalk.blocksOnly.getValue()) {
         ItemStack var1 = mc.thePlayer.getHeldItem();
         if (var1 == null || !(var1.getItem() instanceof ItemBlock)) {
            return mc.thePlayer.isSneaking();
         }
      }

      if (Safewalk.disableOnForward.getValue() && GameSettings.isKeyDown(mc.gameSettings.keyBindForward)) {
         return mc.thePlayer.isSneaking();
      } else {
         return Safewalk.pitchCheck.getValue() && mc.thePlayer.rotationPitch < 70.0F ? mc.thePlayer.isSneaking() : true;
      }
   }
}
