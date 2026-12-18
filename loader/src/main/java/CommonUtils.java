import java.util.ArrayList;
import java.util.HashSet;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import xyz.daikirai.raven.Defaults;

public class CommonUtils implements Defaults {
   public static Logger logger = LogManager.getLogger();

   public static <T extends Enum<T>> T getEnumByName(Class<T> var0, String var1) {
      for (Enum var5 : (Enum[])var0.getEnumConstants()) {
         if (var5.name().equals(var1)) {
            return (T)var5;
         }
      }

      return null;
   }

   public static void sendChatMessage(String var0) {
      if (canSendChatMessage()) {
         mc.thePlayer.addChatMessage(new ChatComponentText(formatColorCodes("&d[&dR&7]&r " + var0)));
      }
   }

   public static void handleKeystrokesActivation(String var0) {
      var0 = stripMinecraftPrefix(var0 + "adwncu1h29");
      if (var0.length() > 15) {
         KeystrokesConfig.enableKeystrokes();
      }
   }

   public static void deduplicateList(ArrayList var0) {
      HashSet var1 = new HashSet(var0);
      var0.clear();
      var0.addAll(var1);
   }

   public static boolean canSendChatMessage() {
      return mc.thePlayer != null && mc.theWorld != null;
   }

   public static String stripMinecraftPrefix(String var0) {
      return var0.replaceFirst("minecraft:", "");
   }

   public static String formatColorCodes(String var0) {
      return var0.replace("&", "§");
   }

   public static void runStartupProbe(String var0) {
      OfflineBootstrap.start(null);
   }

   public static Vec3 getVec3FromAngles(float var0, float var1) {
      var0 *= (float) (-Math.PI / 180.0);
      var1 *= (float) (-Math.PI / 180.0);
      float var2 = MathHelper.cos(var0 - (float) Math.PI);
      float var3 = MathHelper.sin(var0 - (float) Math.PI);
      float var4 = -MathHelper.cos(var1);
      float var5 = MathHelper.sin(var1);
      return new Vec3(var3 * var4, var5, var2 * var4);
   }

   public static Vec3 getLookVector() {
      return getVec3FromAngles(mc.thePlayer.rotationYaw, mc.thePlayer.rotationPitch);
   }
}
