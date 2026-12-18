package keystrokesmod.module.minigames;

import java.util.HashMap;
import java.util.HashSet;
import keystrokesmod.enums.ClientTheme;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.HypixelUtils;
import keystrokesmod.unnamed.RenderUtils;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class SkyWars extends Module {
   public long fadeDurationMs = 150L;
   public int playerCount;
   public static HashMap<String, Long> strengthEndTimes = new HashMap<>();
   public static ButtonSetting strengthIndicator;
   public int tickCounter;

   public SkyWars() {
      super("Sky Wars", Category.minigames, 0);
      this.addSetting(strengthIndicator = new ButtonSetting("Strength indicator", false));
   }

   @Override
   public void onUpdate() {
      if (++this.tickCounter % 4 == 0) {
         this.playerCount = HypixelUtils.getSkywarsState();
      }
   }

   @SubscribeEvent
   public void onChatReceived(ClientChatReceivedEvent var1) {
      if (var1.type != 2 && ClientUtils.isInGame() && this.playerCount >= 3) {
         String var2 = ClientUtils.stripColorCodes(var1.message.getUnformattedText());
         if (!var2.isEmpty()) {
            if (var2.endsWith(".")) {
               HashSet var3 = new HashSet();

               for (NetworkPlayerInfo var5 : ClientUtils.getOtherPlayers()) {
                  var3.add(var5.getGameProfile().getName());
               }

               String[] var9 = var2.split(" ");
               if (var9.length > 2) {
                  for (int var10 = var9.length - 1; var10 >= 1; var10--) {
                     String var6 = var9[var10];
                     if (!var6.endsWith(".")) {
                        if (var6.endsWith("'s")) {
                           var6 = var6.replace("'s", "");
                        }
                     } else {
                        var6 = var6.replace(".", "");
                     }

                     if (var3.contains(var6)) {
                        long var7 = this.playerCount != 3 ? 2000L : 5000L;
                        strengthEndTimes.put(var6, System.currentTimeMillis() + var7);
                        break;
                     }
                  }
               }
            }
         }
      }
   }

   @SubscribeEvent
   public void onRenderWorldLast(RenderWorldLastEvent var1) {
      if (strengthIndicator.getValue() && !strengthEndTimes.isEmpty() && ClientUtils.isInGame()) {
         for (EntityPlayer var3 : mc.theWorld.playerEntities) {
            if (var3 != mc.thePlayer && var3.deathTime == 0) {
               Long var4 = strengthEndTimes.get(var3.getName());
               if (var4 != null) {
                  long var5 = var4 - System.currentTimeMillis();
                  if (var5 > 0L) {
                     int var7;
                     if (var5 <= this.fadeDurationMs) {
                        var7 = (int)((double)var5 / this.fadeDurationMs * 64.0);
                     } else {
                        var7 = 64;
                     }

                     RenderUtils.drawEntityBox(var3, RenderUtils.withAlpha(ClientTheme.FLARE.primaryRgb, var7), var1.partialTicks);
                  } else {
                     strengthEndTimes.remove(var3.getName());
                  }
               }
            }
         }
      }
   }

   @Override
   public void onDisable() {
      this.tickCounter = 0;
      strengthEndTimes.clear();
   }

   @SubscribeEvent
   public void onEntityJoinWorld(EntityJoinWorldEvent var1) {
      if (var1.entity == mc.thePlayer) {
         this.onDisable();
      }
   }
}
