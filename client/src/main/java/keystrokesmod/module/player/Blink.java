package keystrokesmod.module.player;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.render.HUD;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.MathUtils;
import keystrokesmod.unnamed.ModuleManager;
import keystrokesmod.unnamed.PacketUtils;
import keystrokesmod.unnamed.RenderUtils;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.client.gui.GuiGameOver;
import net.minecraft.network.Packet;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.ClientTickEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.Phase;

public class Blink extends Module {
   public static ButtonSetting showInitialPosition;
   public static int blinkTicks;
   public static EntityOtherPlayerMP initialPositionEntity;
   public static boolean initialPositionSuppressed;
   public static List<Packet> queuedPackets = new ArrayList<>();

   public static boolean queuePacket(Packet var0) {
      if (ClientUtils.isInGame() && !mc.isSingleplayer()) {
         queuedPackets.add(var0);
         return false;
      } else {
         return true;
      }
   }

   @SubscribeEvent
   public void onClientTick(ClientTickEvent var1) {
      if (var1.phase == Phase.END) {
         if (mc.theWorld != null && !(mc.currentScreen instanceof GuiGameOver)) {
            blinkTicks++;
            if (ModuleManager.isEnabled(ModuleManager.hud)
               && HUD.showModuleInfo.getValue()
               && MathUtils.getDigitCount(blinkTicks - 1) < MathUtils.getDigitCount(blinkTicks)) {
               HUD.sortModules();
            }
         } else {
            queuedPackets.clear();
            this.disable();
         }
      }
   }

   @Override
   public void onDisable() {
      flushQueuedPackets();
      blinkTicks = 0;
      initialPositionEntity = null;
   }

   @SubscribeEvent
   public void onRenderWorldLast(RenderWorldLastEvent var1) {
      if (ClientUtils.isInGame() && initialPositionEntity != null) {
         RenderUtils.drawEntityESP(initialPositionEntity, 2, Color.green.getRGB(), var1.partialTicks);
      }
   }

   public static void disableBlink() {
      if (initialPositionSuppressed) {
         initialPositionSuppressed = false;
         showInitialPosition.enable();
      }

      ModuleManager.blink.disable();
   }

   static void flushQueuedPackets() {
      if (!queuedPackets.isEmpty()) {
         queuedPackets.forEach(PacketUtils::sendClientPacket);
         queuedPackets.clear();
      }
   }

   public Blink() {
      super("Blink", Category.player, 0);
      this.addSetting(showInitialPosition = new ButtonSetting("Show initial position", true));
   }

   @Override
   public void onEnable() {
      if (!mc.isSingleplayer() && !ModuleManager.isEnabled(ModuleManager.fakeLag)) {
         if (showInitialPosition.getValue()) {
            initialPositionEntity = new EntityOtherPlayerMP(mc.theWorld, mc.thePlayer.getGameProfile());
            initialPositionEntity.copyLocationAndAnglesFrom(mc.thePlayer);
         }
      } else {
         this.disable();
      }
   }

   public static void enableBlink() {
      if (showInitialPosition.getValue()) {
         initialPositionSuppressed = true;
         showInitialPosition.disable();
      }

      ModuleManager.blink.enable();
   }

   @Override
   public String getInfo() {
      return String.valueOf(blinkTicks);
   }

   @SubscribeEvent
   public void onEntityJoinWorld(EntityJoinWorldEvent var1) {
      if (var1.entity == ClientUtils.mc.thePlayer && !queuedPackets.isEmpty()) {
         queuedPackets.clear();
      }
   }
}
