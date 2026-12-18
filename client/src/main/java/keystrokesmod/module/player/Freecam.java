package keystrokesmod.module.player;

import java.util.ArrayList;
import java.util.List;
import keystrokesmod.enums.ClientTheme;
import keystrokesmod.enums.FreecamMode;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.PacketUtils;
import keystrokesmod.unnamed.PlayerMotion;
import keystrokesmod.unnamed.PlayerUtils;
import keystrokesmod.unnamed.RenderUtils;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiGameOver;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C00PacketKeepAlive;
import net.minecraft.network.play.client.C01PacketChatMessage;
import net.minecraft.network.play.client.C02PacketUseEntity;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.client.C09PacketHeldItemChange;
import net.minecraft.network.play.client.C0APacketAnimation;
import net.minecraft.network.play.client.C0BPacketEntityAction;
import net.minecraft.network.play.client.C0DPacketCloseWindow;
import net.minecraft.network.play.client.C0EPacketClickWindow;
import net.minecraft.network.play.client.C0FPacketConfirmTransaction;
import net.minecraft.network.play.client.C16PacketClientStatus;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.ClientTickEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.Phase;

public class Freecam extends Module {
   public static FreecamMode freecamMode = FreecamMode.Spoof;
   public static ButtonSetting showArm;
   public static ButtonSetting disableOnDamage;
   public static SliderSetting speed;
   public static List<C0FPacketConfirmTransaction> queuedTransactions = new ArrayList<>();
   public boolean wasInvisible;
   public static List<C00PacketKeepAlive> queuedKeepAlives = new ArrayList<>();
   public static ButtonSetting allowChatting;
   public static SliderSetting mode;
   public static EntityOtherPlayerMP originalPositionEntity;
   public static ButtonSetting allowPlacing;
   public static ButtonSetting allowDigging;
   public static EntityOtherPlayerMP cameraEntity;
   public static ButtonSetting allowInteracting;
   public double[] lastChunkCoords = new double[2];

   @Override
   public void onSettingsChanged() {
      freecamMode = FreecamMode.cachedValues[mode.getValueInt()];
   }

   public Freecam() {
      super("Freecam", Category.player, 0);
      this.addSetting(mode = new SliderSetting("Mode", FreecamMode.cachedValues, Enum::name, freecamMode.ordinal()));
      this.addSetting(speed = new SliderSetting("Speed", 3.0, 0.1, 8.0, 0.1));
      this.addSetting(allowChatting = new ButtonSetting("Allow chatting", false));
      this.addSetting(allowDigging = new ButtonSetting("Allow digging", false));
      this.addSetting(allowInteracting = new ButtonSetting("Allow interacting", false));
      this.addSetting(allowPlacing = new ButtonSetting("Allow placing", false));
      this.addSetting(disableOnDamage = new ButtonSetting("Disable on damage", true));
      this.addSetting(showArm = new ButtonSetting("Show arm", false));
   }

   public static void applySpoofInput(PlayerMotion var0) {
      if (freecamMode == FreecamMode.Spoof) {
         var0.sprinting = false;
         var0.sneaking = false;
      }
   }

   public static boolean allowPacket(Packet var0) {
      if (freecamMode == FreecamMode.Freeze) {
         if (var0 instanceof C0BPacketEntityAction
            || var0 instanceof C09PacketHeldItemChange
            || var0 instanceof C16PacketClientStatus
            || var0 instanceof C0EPacketClickWindow
            || var0 instanceof C0DPacketCloseWindow) {
            return false;
         }

         if (var0 instanceof C00PacketKeepAlive) {
            queuedKeepAlives.add((C00PacketKeepAlive)var0);
            return false;
         }

         if (var0 instanceof C0FPacketConfirmTransaction) {
            queuedTransactions.add((C0FPacketConfirmTransaction)var0);
            return false;
         }
      }

      if (var0 instanceof C01PacketChatMessage && !allowChatting.getValue()) {
         ClientUtils.sendMessage("&cCannot send messages while using freecam!");
         return false;
      } else if (var0 instanceof C07PacketPlayerDigging && !allowDigging.getValue()) {
         return false;
      } else if (var0 instanceof C02PacketUseEntity && !allowInteracting.getValue()) {
         return false;
      } else {
         return var0 instanceof C08PacketPlayerBlockPlacement && !allowPlacing.getValue()
            ? false
            : !(var0 instanceof C0APacketAnimation) || allowDigging.getValue() || allowInteracting.getValue();
      }
   }

   @SubscribeEvent
   public void onClientTick(ClientTickEvent var1) {
      if (var1.phase == Phase.END && cameraEntity != null) {
         if (mc.theWorld == null || mc.currentScreen instanceof GuiGameOver) {
            this.disable();
         } else if (disableOnDamage.getValue() && mc.thePlayer.hurtTime > 0) {
            this.disable();
         } else {
            mc.thePlayer.setInvisible(true);
            mc.thePlayer.moveForward = mc.thePlayer.moveStrafing = 0.0F;
            double var2 = 0.215 * speed.getValue();
            if (!(mc.currentScreen instanceof GuiChat)) {
               if (GameSettings.isKeyDown(mc.gameSettings.keyBindForward)) {
                  double var4 = cameraEntity.rotationYaw * (float) (Math.PI / 180.0);
                  cameraEntity.posX = cameraEntity.posX + -1.0 * Math.sin(var4) * var2;
                  cameraEntity.posZ = cameraEntity.posZ + Math.cos(var4) * var2;
               }

               if (GameSettings.isKeyDown(mc.gameSettings.keyBindBack)) {
                  double var6 = cameraEntity.rotationYaw * (float) (Math.PI / 180.0);
                  cameraEntity.posX = cameraEntity.posX - -1.0 * Math.sin(var6) * var2;
                  cameraEntity.posZ = cameraEntity.posZ - Math.cos(var6) * var2;
               }

               if (GameSettings.isKeyDown(mc.gameSettings.keyBindLeft)) {
                  double var7 = (cameraEntity.rotationYaw - 90.0F) * (float) (Math.PI / 180.0);
                  cameraEntity.posX = cameraEntity.posX + -1.0 * Math.sin(var7) * var2;
                  cameraEntity.posZ = cameraEntity.posZ + Math.cos(var7) * var2;
               }

               if (GameSettings.isKeyDown(mc.gameSettings.keyBindRight)) {
                  double var8 = (cameraEntity.rotationYaw + 90.0F) * (float) (Math.PI / 180.0);
                  cameraEntity.posX = cameraEntity.posX + -1.0 * Math.sin(var8) * var2;
                  cameraEntity.posZ = cameraEntity.posZ + Math.cos(var8) * var2;
               }

               if (PlayerUtils.isJumpKeyDown()) {
                  cameraEntity.posY += 0.8 * var2;
               }

               if (GameSettings.isKeyDown(mc.gameSettings.keyBindSneak)) {
                  cameraEntity.posY -= 0.8 * var2;
               }
            }

            int var9 = cameraEntity.chunkCoordX;
            int var5 = cameraEntity.chunkCoordZ;
            if (this.lastChunkCoords[0] != var9 || this.lastChunkCoords[1] != var5) {
               mc.theWorld.markBlockRangeForRenderUpdate(var9 * 16, 0, var5 * 16, var9 * 16 + 15, 256, var5 * 16 + 15);
            }

            this.lastChunkCoords[0] = var9;
            this.lastChunkCoords[1] = var5;
         }
      }
   }

   public static void resetFreezeSneak() {
      if (freecamMode == FreecamMode.Freeze) {
         mc.thePlayer.movementInput.sneak = false;
      }
   }

   @SubscribeEvent
   public void onRenderWorldLast(RenderWorldLastEvent var1) {
      if (ClientUtils.isInGame()) {
         if (cameraEntity != null) {
            cameraEntity.rotationYaw = mc.thePlayer.rotationYaw;
            cameraEntity.prevRotationYaw = mc.thePlayer.prevRotationYaw;
            cameraEntity.prevRotationPitch = mc.thePlayer.prevRotationPitch;
            cameraEntity.rotationPitch = mc.thePlayer.rotationPitch;
            if (!showArm.getValue()) {
               mc.thePlayer.renderArmPitch = mc.thePlayer.prevRenderArmPitch = 700.0F;
            } else {
               mc.thePlayer.renderArmYaw = mc.thePlayer.prevRenderArmYaw = cameraEntity.rotationYaw;
            }
         }

         if (originalPositionEntity != null) {
            RenderUtils.drawEntityESP(originalPositionEntity, 2, ClientTheme.VINE.getRGB(0.0), var1.partialTicks);
         }
      }
   }

   public static boolean isSpoofModeActive() {
      return originalPositionEntity != null && freecamMode == FreecamMode.Spoof;
   }

   @Override
   public void onEnable() {
      this.wasInvisible = mc.thePlayer.isInvisible();
      mc.thePlayer.setInvisible(true);
      cameraEntity = new EntityOtherPlayerMP(mc.theWorld, mc.thePlayer.getGameProfile());
      cameraEntity.copyLocationAndAnglesFrom(mc.thePlayer);
      cameraEntity.setInvisible(true);
      originalPositionEntity = new EntityOtherPlayerMP(mc.theWorld, mc.thePlayer.getGameProfile());
      originalPositionEntity.copyLocationAndAnglesFrom(mc.thePlayer);
      originalPositionEntity.rotationYawHead = mc.thePlayer.rotationYawHead;
      mc.theWorld.addEntityToWorld(cameraEntity.getEntityId(), cameraEntity);
      mc.theWorld.addEntityToWorld(originalPositionEntity.getEntityId(), originalPositionEntity);
      mc.setRenderViewEntity(cameraEntity);
   }

   public static float[] getSpoofRotations() {
      return new float[]{originalPositionEntity.rotationYaw, originalPositionEntity.rotationPitch};
   }

   @Override
   public void onDisable() {
      if (mc.thePlayer != null) {
         mc.thePlayer.setInvisible(this.wasInvisible);
      }

      if (cameraEntity != null) {
         mc.setRenderViewEntity(mc.thePlayer);
         if (mc.theWorld != null) {
            mc.theWorld.removeEntity(cameraEntity);
            int var1 = 1;

            for (int var2 = -var1; var2 <= var1; var2++) {
               for (int var3 = -var1; var3 <= var1; var3++) {
                  int var4 = mc.thePlayer.chunkCoordX + var2;
                  int var5 = mc.thePlayer.chunkCoordZ + var3;
                  mc.theWorld.markBlockRangeForRenderUpdate(var4 * 16, 0, var5 * 16, var4 * 16 + 15, 256, var5 * 16 + 15);
               }
            }
         }

         cameraEntity = null;
      }

      if (originalPositionEntity != null) {
         if (mc.thePlayer != null) {
            mc.thePlayer.rotationYaw = originalPositionEntity.rotationYaw;
            mc.thePlayer.rotationPitch = originalPositionEntity.rotationPitch;
         }

         if (mc.theWorld != null) {
            mc.theWorld.removeEntity(originalPositionEntity);
         }

         originalPositionEntity = null;
      }

      if (ClientUtils.isInGame() && freecamMode == FreecamMode.Freeze) {
         for (C00PacketKeepAlive var8 : queuedKeepAlives) {
            PacketUtils.sendClientPacket(var8);
         }

         for (C0FPacketConfirmTransaction var9 : queuedTransactions) {
            PacketUtils.sendClientPacket(var9);
         }
      }

      queuedKeepAlives.clear();
      queuedTransactions.clear();
   }
}
