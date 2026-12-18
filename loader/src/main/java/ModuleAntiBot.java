import java.util.HashMap;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class ModuleAntiBot extends ModuleBase {
   public static BooleanSetting wait80Ticks;
   public long retentionMs = 4000L;
   public static HashMap<EntityPlayer, Long> recentPlayers = new HashMap<>();

   static boolean isExpired(long var0, Long var2) {
      return var2 < var0 - 4000L;
   }

   @Override
   public void onDisable() {
      recentPlayers.clear();
   }

   public static boolean isBot(Entity var0) {
      if (!NativeGameApi.isInGame() || mc.currentScreen != null) {
         return false;
      }

      if (ModuleFreecam.cameraEntity != null && ModuleFreecam.cameraEntity == var0) {
         return true;
      }

      ModuleBase var1 = RavenClient.moduleManager.getModuleByClass(ModuleAntiBot.class);
      if (var1 != null && !var1.isEnabled()) {
         return false;
      }

      if (!ClientUtils.isHypixel()) {
         return false;
      }

      if (wait80Ticks.isEnabled() && !recentPlayers.isEmpty() && recentPlayers.containsKey(var0)) {
         return true;
      }

      if (var0.getName().startsWith("Â§c")) {
         return true;
      }

      String var2 = var0.getDisplayName().getUnformattedText();
      if (var2.contains("Â§")) {
         return var2.contains("[NPC] ");
      }

      if (var2.isEmpty() && var0.getName().isEmpty()) {
         return true;
      }

      if (var2.length() != 10) {
         return false;
      }

      int var3 = 0;
      int var4 = 0;
      char[] var5 = var2.toCharArray();

      for (char var9 : var5) {
         if (!Character.isLetter(var9)) {
            if (!Character.isDigit(var9)) {
               return false;
            }

            var3++;
         } else {
            if (Character.isUpperCase(var9)) {
               return false;
            }

            var4++;
         }
      }

      return var3 >= 2 && var4 >= 2;
   }

   public ModuleAntiBot() {
      super("AntiBot", ModuleCategory.world);
      this.setDefaultEnabled(true);
      this.addSetting(wait80Ticks = new BooleanSetting("Wait 80 ticks", false));
   }

   @Override
   public void onPlayerUpdate() {
      if (wait80Ticks.isEnabled() && !recentPlayers.isEmpty()) {
         long var1 = System.currentTimeMillis();
         recentPlayers.values().removeIf(time -> isExpired(var1, time));
      }
   }

   @SubscribeEvent
   public void onEntityJoinWorld(EntityJoinWorldEvent var1) {
      if (NativeGameApi.isInGame()) {
         if (wait80Ticks.isEnabled() && var1.entity instanceof EntityPlayer && var1.entity != mc.thePlayer) {
            recentPlayers.put((EntityPlayer)var1.entity, System.currentTimeMillis());
         }
      }
   }
}
