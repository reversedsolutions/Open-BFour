package keystrokesmod.module.other;

import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.module.setting.TextSetting;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.HypixelUtils;

public class LatencyAlerts extends Module {
   public static long lastPacketTime = 0L;
   public static SliderSetting highLatency;
   public double highLatencyValue;
   public long highLatencyMs;
   public long alertCooldownTicks;
   public static ButtonSetting ignoreLimbo;
   public static SliderSetting alertInterval;
   public static TextSetting description;
   public double alertIntervalValue;
   public long alertIntervalTicks;

   @Override
   public void onSettingsChanged() {
      if (this.alertIntervalValue != alertInterval.getValue()) {
         this.alertIntervalValue = alertInterval.getValue();
         this.alertIntervalTicks = (long)(this.alertIntervalValue * 20.0);
      }

      if (this.highLatencyValue != highLatency.getValue()) {
         this.highLatencyValue = highLatency.getValue();
         this.highLatencyMs = (long)(this.highLatencyValue * 1000.0);
      }
   }

   public static void onPacketReceived() {
      lastPacketTime = System.currentTimeMillis();
   }

   @Override
   public void onUpdate() {
      if (!mc.isSingleplayer()
         && mc.getCurrentServerData() != null
         && (
            !ignoreLimbo.getValue()
               || mc.theWorld.provider.getDimensionId() != 1
               || mc.theWorld.getScoreboard() == null
               || mc.theWorld.getScoreboard().getObjectiveInDisplaySlot(1) != null
               || !HypixelUtils.isHypixel()
         )) {
         if (lastPacketTime != 0L && (this.alertCooldownTicks <= 0L || --this.alertCooldownTicks == 0L)) {
            long var1 = System.currentTimeMillis() - lastPacketTime;
            if (var1 >= this.highLatencyMs) {
               ClientUtils.sendMessage("&7Packet loss detected: &c" + var1 + "&7ms");
               this.alertCooldownTicks = this.alertIntervalTicks;
            }
         }
      } else {
         lastPacketTime = 0L;
      }
   }

   public LatencyAlerts() {
      super("Latency Alerts", Category.other, 0);
      this.addSetting(description = new TextSetting("Detects packet loss."));
      this.addSetting(alertInterval = new SliderSetting("Alert interval", " seconds", 3.0, 0.0, 5.0, 0.1));
      this.addSetting(highLatency = new SliderSetting("High latency", " seconds", 0.5, 0.1, 5.0, 0.1));
      this.addSetting(ignoreLimbo = new ButtonSetting("Ignore limbo", true));
   }

   @Override
   public void onDisable() {
      lastPacketTime = 0L;
      this.alertCooldownTicks = 0L;
   }
}
