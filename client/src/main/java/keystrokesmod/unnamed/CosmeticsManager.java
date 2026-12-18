package keystrokesmod.unnamed;

import java.util.HashSet;
import java.util.UUID;

public class CosmeticsManager {
   public HashSet<UUID> cachedPlayers;
   public CapeOwnershipManager capeOwnership;
   public PlayerJoinHandler joinListener;
   public boolean cosmeticsEnabled = true;

   public CapeOwnershipManager getCapeOwnership() {
      return this.capeOwnership;
   }

   public PlayerJoinHandler getJoinListener() {
      return this.joinListener;
   }

   public void toggleCosmetics() {
      this.cosmeticsEnabled = !this.cosmeticsEnabled;
   }

   public boolean isCosmeticsEnabled() {
      return this.cosmeticsEnabled;
   }

   public boolean isPlayerCached(UUID var1) {
      return this.cachedPlayers.contains(var1);
   }

   public void cachePlayer(UUID var1) {
      this.cachedPlayers.add(var1);
   }

   public void clearCachedPlayers() {
      this.cachedPlayers.clear();
   }

   public CosmeticsManager() {
      this.cachedPlayers = new HashSet<>();
   }

   public void init() {
      this.joinListener = new PlayerJoinHandler(this);
      this.capeOwnership = new CapeOwnershipManager();
   }
}
