package keystrokesmod.enums;

import java.util.HashSet;
import java.util.UUID;
import net.minecraft.util.ResourceLocation;

public enum CapeType {
   CAPE_RVN_GREEN("capes/rvn_green.png", true),
   CAPE_RVN_YELLOW("capes/rvn_yellow.png", true),
   CAPE_ANIME("capes/anime.png", true),
   CAPE_RVN_AQUA("capes/rvn_aqua.png", true),
   CAPE_RVN_PURPLE("capes/rvn_purple.png", true),
   CAPE_RVN_RED("capes/rvn_red.png", true),
   CAPE_RVN_WHITE("capes/rvn_white.png", false);

   public HashSet<UUID> cachedPlayers;
   public ResourceLocation resource;
   public boolean noOwnershipTracking;
   public boolean userOwned;
   public HashSet<String> ownedUsers;
   public static CapeType[] values = new CapeType[]{
      CapeType.CAPE_RVN_WHITE, CAPE_RVN_PURPLE, CAPE_RVN_YELLOW, CAPE_RVN_AQUA, CapeType.CAPE_RVN_RED, CAPE_RVN_GREEN, CAPE_ANIME
   };
   public static CapeType[] cachedValues = getValues();

    CapeType(String var3, boolean var4) {
      this.resource = new ResourceLocation("keystrokesmod", "textures/" + var3);
      if (!(this.noOwnershipTracking = var4)) {
         this.ownedUsers = new HashSet<>();
         this.cachedPlayers = new HashSet<>();
      }
   }

   public static CapeType fromName(String var0) {
      return Enum.valueOf(CapeType.class, var0);
   }

   public void addCache(UUID var1) {
      this.cachedPlayers.add(var1);
   }

   public boolean doesPlayerOwn(String var1) {
      return !var1.isEmpty() && this.ownedUsers.contains(var1);
   }

   public void setUserOwned(boolean var1) {
      this.userOwned = var1;
   }

   public void addOwned(String var1) {
      this.ownedUsers.add(var1);
   }

   public boolean isPlayerCached(UUID var1) {
      return this.cachedPlayers.contains(var1);
   }

   public static CapeType[] getValues() {
      return (CapeType[])values.clone();
   }

   public void clearSets() {
      this.ownedUsers.clear();
      this.cachedPlayers.clear();
   }

   public ResourceLocation getResource() {
      return this.resource;
   }

   public boolean doesUserOwn() {
      return this.userOwned;
   }
}
