package keystrokesmod.unnamed;

public class SessionCache {
   public static String username = "";
   public static String playerId = "";

   public static void updateSessionCache() {
      username = getCurrentUsername();
      playerId = getCurrentPlayerId();
   }

   public static boolean isSamePlayerId() {
      return getCurrentPlayerId().equals(getPlayerId());
   }

   public static String getPlayerId() {
      return playerId;
   }

   public static String getUsername() {
      return username;
   }

   public static String getCurrentPlayerId() {
      return ClientUtils.mc.getSession().getPlayerID();
   }

   public static String getCurrentUsername() {
      return ClientUtils.mc.getSession().getUsername();
   }
}
