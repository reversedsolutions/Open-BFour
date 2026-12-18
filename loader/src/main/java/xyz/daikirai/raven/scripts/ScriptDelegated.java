package xyz.daikirai.raven.scripts;

import net.minecraft.network.Packet;
import xyz.daikirai.raven.Defaults;

public class ScriptDelegated extends ScriptDefaults {
   public static int refreshEntityCache;

   public static void onAnticheatFlag(String var0, net.minecraft.entity.Entity var1) {
      Defaults.invokeVoid("onAnticheatFlag", var0, ScriptDefaults.Entity.protected_of(var1));
   }

   public static void onPreUpdate() {
      if (++refreshEntityCache >= 800) {
         refreshEntityCache = 0;
         protected_resetCache(true);
      }
   }

   public static boolean onPacketReceived(Packet var0) {
      ScriptDefaults.SPacket var1 = Defaults.wrapServerPacket(var0);
      return var1 == null || Defaults.invokeInt("onPacketReceived", var1) != 0;
   }

   public static Object[] onPreMotion(Object[] var0) {
      ScriptDefaults.PlayerState var1 = new ScriptDefaults.PlayerState(var0);
      Defaults.invokeVoid("onPreMotion", var1);
      return var1.asArray();
   }

   public static boolean onPacketSent(Packet var0) {
      ScriptDefaults.CPacket var1 = Defaults.wrapClientPacket(var0);
      return var1 == null || Defaults.invokeInt("onPacketSent", var1) != 0;
   }

   public static void onWorldJoin(net.minecraft.entity.Entity var0) {
      if (var0 == mc.thePlayer) {
         protected_resetCache(false);
      }

      Defaults.invokeVoid("onWorldJoin", ScriptDefaults.Entity.protected_of(var0));
   }
}
