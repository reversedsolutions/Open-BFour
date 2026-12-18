package keystrokesmod.module.player;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Timer;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentSkipListMap;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.FakeLagTask;
import keystrokesmod.unnamed.ModuleManager;
import keystrokesmod.unnamed.PacketUtils;
import net.minecraft.network.Packet;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.ClientTickEvent;

public class FakeLag extends Module {
   public static ConcurrentSkipListMap<Long, List<Packet>> delayedPackets = new ConcurrentSkipListMap<>();
   public static SliderSetting packetDelay;
   public static long delayMs;
   public static ButtonSetting cancelServerbound;
   public static Timer flushTimer;

   public static boolean delayPacket(Packet var0) {
      if (ClientUtils.isInGame() && !mc.isSingleplayer() && delayMs != 0L) {
         long var1 = System.currentTimeMillis() + delayMs;
         List<Packet> var3 = delayedPackets.get(var1);
         if (var3 == null) {
            var3 = new ArrayList<>();
         }

         var3.add(var0);
         delayedPackets.put(var1, var3);
         return false;
      } else {
         return true;
      }
   }

   public static void flushDuePackets(boolean var0) {
      releasePackets(var0);
   }

   @SubscribeEvent
   public void onClientTick(ClientTickEvent var1) {
      if (mc.theWorld == null) {
         delayedPackets.clear();
         this.disable();
      }
   }

   static void releasePackets(boolean var0) {
      if (!delayedPackets.isEmpty()) {
         if (!var0) {
            long var1 = System.currentTimeMillis();
            Iterator<Entry<Long, List<Packet>>> var3 = delayedPackets.entrySet().iterator();

            while (var3.hasNext()) {
               Entry<Long, List<Packet>> var4 = var3.next();
               if (var1 < var4.getKey()) {
                  break;
               }

               for (Packet var6 : var4.getValue()) {
                  PacketUtils.sendClientPacket(var6);
               }

               var3.remove();
            }
         } else {
            for (Entry<Long, List<Packet>> var2 : delayedPackets.entrySet()) {
               for (Packet var9 : var2.getValue()) {
                  PacketUtils.sendClientPacket(var9);
               }
            }

            delayedPackets.clear();
         }
      }
   }

   @Override
   public String getInfo() {
      return delayMs + "ms";
   }

   @Override
   public void onSettingsChanged() {
      if (delayMs != packetDelay.getValue()) {
         if (this.isEnabled()) {
            this.onDisable();
         }

         delayMs = packetDelay.getValueInt();
      }
   }

   @Override
   public void onEnable() {
      if (!mc.isSingleplayer()) {
         if (!ModuleManager.isEnabled(ModuleManager.blink)) {
            (flushTimer = new Timer()).scheduleAtFixedRate(new FakeLagTask(this), 0L, 2L);
         } else {
            ClientUtils.sendMessage("&cCannot use fake lag with blink!");
            this.disable();
         }
      } else {
         ClientUtils.sendMessage("&cFake lag cannot be enabled in singleplayer.");
         this.disable();
      }
   }

   public static boolean shouldCancelPacket(Packet var0) {
      return ClientUtils.isInGame() && !mc.isSingleplayer() ? cancelServerbound.getValue() : false;
   }

   public FakeLag() {
      super("Fake Lag", Category.player, 0);
      this.addSetting(packetDelay = new SliderSetting("Packet delay", "ms", 0.0, 0.0, 1500.0, 20.0));
      this.addSetting(cancelServerbound = new ButtonSetting("Cancel serverbound", false));
   }

   @Override
   public void onDisable() {
      if (flushTimer != null) {
         flushTimer.cancel();
         flushTimer.purge();
         flushTimer = null;
      }

      releasePackets(true);
   }
}
