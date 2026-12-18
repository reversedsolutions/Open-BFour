package keystrokesmod.unnamed;

import java.util.Collections;
import java.util.UUID;
import keystrokesmod.enums.CapeType;
import keystrokesmod.module.world.AntiBot;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class PlayerJoinHandler {
   public CosmeticsManager playerManager;

   void reloadCache() {
      ClientUtils.handleLicenseResult(this.playerManager);
   }

   public PlayerJoinHandler(CosmeticsManager var1) {
      this.playerManager = var1;
   }

   @SubscribeEvent
   public void onEntityJoinWorld(EntityJoinWorldEvent var1) {
      if (var1.entity instanceof EntityPlayer) {
         if (var1.entity != ClientUtils.mc.thePlayer) {
            if (!this.playerManager.isPlayerCached(var1.entity.getUniqueID()) && !AntiBot.isBot(var1.entity, false)) {
               UUID var2 = var1.entity.getUniqueID();
               String var3 = this.playerManager.getCapeOwnership().hashUuid(var2);

               for (CapeType var7 : CapeType.cachedValues) {
                  if (!var7.noOwnershipTracking && !var7.isPlayerCached(var2) && var7.doesPlayerOwn(var3)) {
                     var7.addCache(var2);
                  }
               }

               this.playerManager.cachePlayer(var2);
            }
         } else {
            KeystrokesMod.authToken = "";
            this.playerManager.clearCachedPlayers();
            if (!SessionCache.isSamePlayerId()) {
               SessionCache.updateSessionCache();
               KeystrokesMod.getExecutorService().execute(this::reloadCache);
            }
         }
      }
   }
}
