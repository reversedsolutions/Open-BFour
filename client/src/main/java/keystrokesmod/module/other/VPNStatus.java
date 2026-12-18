package keystrokesmod.module.other;

import java.util.HashMap;
import java.util.Map;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.TextSetting;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.HttpUtils;
import keystrokesmod.unnamed.KeystrokesMod;

public class VPNStatus extends Module {
   public Map<String, Boolean> vpnCache;
   public static String vpnResponseKey = "";
   public static String vpnCheckUrl = "";
   public long cacheDurationMs;
   public long lastCheckTime;
   public String ipServiceUrl = "https://checkip.amazonaws.com/";
   public static TextSetting description;

   public VPNStatus() {
      super("VPN Status", Category.other, 0);
      this.vpnCache = new HashMap<>();
      this.cacheDurationMs = 5000L;
      this.lastCheckTime = 0L;
      this.addSetting(description = new TextSetting("Checks your VPN connection."));
   }

   void checkVpnStatus() {
      String var1 = HttpUtils.httpGet(this.ipServiceUrl);
      boolean var2 = this.isVpn(var1);
      ClientUtils.sendMessage("&7Address: &d" + this.maskAddress(var1));
      ClientUtils.sendMessage("&7VPN: " + (!var2 ? "&cFALSE" : "&aTRUE"));
   }

   String maskAddress(String var1) {
      String var2 = "";
      int var3 = 0;

      for (int var7 : var1.toCharArray()) {
         char var8 = (char)var7;
         if (Character.isDigit(var8) && ++var3 > 3) {
            var8 = '*';
         }

         var2 = var2 + var8;
      }

      return var2;
   }

   boolean isVpn(String var1) {
      if (!var1.equals("127.0.0.1") && !var1.startsWith("192.168")) {
         Boolean var2 = this.vpnCache.get(var1);
         if (var2 == null) {
            var2 = HttpUtils.httpGet(vpnCheckUrl.replace("%ip", var1)).contains(vpnResponseKey);
            this.vpnCache.put(var1, var2);
         }

         return var2;
      } else {
         return false;
      }
   }

   @Override
   public void onEnable() {
      if (!vpnCheckUrl.isEmpty() && !vpnResponseKey.isEmpty()) {
         long var1 = System.currentTimeMillis();
         if (ClientUtils.absDiff(this.lastCheckTime, var1) > 5000L) {
            this.lastCheckTime = var1;
            ClientUtils.sendMessage("&7Checking...");
            KeystrokesMod.getExecutorService().execute(this::checkVpnStatus);
         } else {
            ClientUtils.sendMessage("&cYou are on cooldown.");
         }
      } else {
         ClientUtils.sendMessage("&cThere was an error, relaunch the game.");
      }

      this.disable();
   }
}
