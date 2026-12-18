import java.util.List;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import xyz.daikirai.raven.Defaults;

public class ScriptApiFacade implements Defaults {
   private static Object scriptCall(String var0, Class var1, Object... var2) {
      return ReflectionUtils.scriptHandler == null
         ? null
         : ReflectionUtils.invokeMethod(ReflectionUtils.scriptHandler, var0, var1, var2);
   }

   private static boolean scriptBoolean(String var0, Object... var1) {
      Object var2 = scriptCall(var0, boolean.class, var1);
      return var2 instanceof Boolean && (Boolean)var2;
   }

   private static double scriptDouble(String var0, Object... var1) {
      Object var2 = scriptCall(var0, double.class, var1);
      return var2 instanceof Double ? (Double)var2 : 0.0;
   }

   private static int scriptInt(String var0, Object... var1) {
      Object var2 = scriptCall(var0, int.class, var1);
      return var2 instanceof Integer ? (Integer)var2 : -1;
   }

   public static void prepareBlur() {
      scriptCall("prepareBlur", void.class);
   }

   public static void enable(String var0) {
      scriptCall("enable", void.class, var0);
   }

   public static float[] getRotationsToEntity(Entity var0) {
      Object var1 = scriptCall("getRotationsToEntity", float[].class, var0);
      return var1 instanceof float[] ? (float[])var1 : null;
   }

   public static BlockPos getBedAuraPosition() {
      Object var0 = scriptCall("getBedAuraPosition", BlockPos.class);
      return var0 instanceof BlockPos ? (BlockPos)var0 : null;
   }

   public static void roundedRect(float var0, float var1, float var2, float var3, float var4, int var5) {
      scriptCall("roundedRect", void.class, var0, var1, var2, var3, var4, var5);
   }

   public static void registerSlider(String var0, String var1, double var2, double var4, double var6, double var8) {
      scriptCall("registerSlider", void.class, var0, var1, var2, var4, var6, var8);
   }

   public static boolean isOnEdge(Entity var0) {
      return scriptBoolean("isOnEdge", var0);
   }

   public static boolean isConsuming(EntityPlayer var0) {
      return scriptBoolean("isConsuming", var0);
   }

   public static String getUser() {
      Object var0 = scriptCall("getUser", String.class);
      return var0 instanceof String ? (String)var0 : null;
   }

   public static void attack(Entity var0) {
      scriptCall("attack", void.class, var0);
   }

   public static void removeFriend(String var0) {
      scriptCall("removeFriend", void.class, var0);
   }

   public static List<String> getBookContents() {
      Object var0 = scriptCall("getBookContents", List.class);
      return var0 instanceof List ? (List<String>)var0 : null;
   }

   public static void leftClick() {
      scriptCall("leftClick", void.class);
   }

   public static boolean isEnabled(String var0) {
      return scriptBoolean("isEnabled", var0);
   }

   public static Entity getKillAuraTarget() {
      Object var0 = scriptCall("getKillAuraTarget", Entity.class);
      return var0 instanceof Entity ? (Entity)var0 : null;
   }

   public static void sendPacketNoEvent(Packet var0) {
      scriptCall("sendPacketNoEvent", void.class, var0);
   }

   public static boolean isEnemy(String var0) {
      return scriptBoolean("isEnemy", var0);
   }

   public static void addEnemy(String var0) {
      scriptCall("addEnemy", void.class, var0);
   }

   public static double getSlider(String var0, String var1) {
      return scriptDouble("getSlider", var0, var1);
   }

   public static Block getBlock(BlockPos var0) {
      Object var1 = scriptCall("getBlock", Block.class, var0);
      return var1 instanceof Block ? (Block)var1 : null;
   }

   public static String stripString(String var0) {
      Object var1 = scriptCall("stripString", String.class, var0);
      return var1 instanceof String ? (String)var1 : null;
   }

   public static void registerDescription(String var0) {
      scriptCall("registerDescription", void.class, var0);
   }

   public static void sendMessageNoPrefix(Object var0) {
      scriptCall("sendMessageNoPrefix", void.class, var0);
   }

   public static void ping() {
      scriptCall("ping", void.class);
   }

   public static void setSlider(String var0, String var1, double var2) {
      scriptCall("setSlider", void.class, var0, var1, var2);
   }

   public static void addFriend(String var0) {
      scriptCall("addFriend", void.class, var0);
   }

   public static void drawBoundingBox(AxisAlignedBB var0, float var1, float var2, float var3) {
      scriptCall("drawBoundingBox", void.class, var0, var1, var2, var3);
   }

   public static float[] getBedAuraProgress() {
      Object var0 = scriptCall("getBedAuraProgress", float[].class);
      return var0 instanceof float[] ? (float[])var0 : null;
   }

   public static void removeEnemy(String var0) {
      scriptCall("removeEnemy", void.class, var0);
   }

   public static boolean getButton(String var0, String var1) {
      return scriptBoolean("getButton", var0, var1);
   }

   public static void prepareBloom() {
      scriptCall("prepareBloom", void.class);
   }

   public static boolean isDiagonal() {
      return scriptBoolean("isDiagonal");
   }

   public static Map<String, List<String>> getCategories() {
      Object var0 = scriptCall("getCategories", Map.class);
      return var0 instanceof Map ? (Map<String, List<String>>)var0 : null;
   }

   public static void setSpeed(double var0) {
      scriptCall("setSpeed", void.class, var0);
   }

   public static boolean isFriend(String var0) {
      return scriptBoolean("isFriend", var0);
   }

   public static Map<String, Object> getSettings(String var0) {
      Object var1 = scriptCall("getSettings", Map.class, var0);
      return var1 instanceof Map ? (Map<String, Object>)var1 : null;
   }

   public static void renderBlock(int var0, int var1, int var2, int var3, boolean var4, boolean var5) {
      scriptCall("renderBlock", void.class, var0, var1, var2, var3, var4, var5);
   }

   public static float[] getRotationsToPos(double var0, double var2, double var4) {
      Object var6 = scriptCall("getRotationsToPos", float[].class, var0, var2, var4);
      return var6 instanceof float[] ? (float[])var6 : null;
   }

   public static void applyBlur(int var0, float var1) {
      scriptCall("applyBlur", void.class, var0, var1);
   }

   public static int getUID() {
      return scriptInt("getUID");
   }

   public static void disable(String var0) {
      scriptCall("disable", void.class, var0);
   }

   public static void setSpeedForward(double var0) {
      scriptCall("setSpeedForward", void.class, var0);
   }

   public static void setButton(String var0, String var1, boolean var2) {
      scriptCall("setButton", void.class, var0, var1, var2);
   }

   public static boolean canInteract(Block var0) {
      return scriptBoolean("canInteract", var0);
   }

   public static boolean isHidden(String var0) {
      return scriptBoolean("isHidden", var0);
   }

   public static void registerSlider(String var0, String var1, int var2, String[] var3) {
      scriptCall("registerSlider", void.class, var0, var1, var2, var3);
   }

   public static boolean isFacingDiagonal() {
      return scriptBoolean("isFacingDiagonal");
   }

   public static void applyBloom(int var0, float var1) {
      scriptCall("applyBloom", void.class, var0, var1);
   }

   public static void registerButton(String var0, boolean var1) {
      scriptCall("registerButton", void.class, var0, var1);
   }

   public static void sendPacket(Packet var0) {
      scriptCall("sendPacket", void.class, var0);
   }

   public static double distanceToGround(Entity var0) {
      return scriptDouble("distanceToGround", var0);
   }

   public static boolean isHoldingWeapon(EntityLivingBase var0) {
      return scriptBoolean("isHoldingWeapon", var0);
   }

   public static List<String> getSidebarLines() {
      Object var0 = scriptCall("getSidebarLines", List.class);
      return var0 instanceof List ? (List<String>)var0 : null;
   }

   public static void rightClick() {
      scriptCall("rightClick", void.class);
   }

   public static void guiClick(int var0, int var1, int var2) {
      scriptCall("guiClick", void.class, var0, var1, var2);
   }

   public static void setTimer(double var0) {
      scriptCall("setTimer", void.class, (float)var0);
   }

   public static String getDirection() {
      Object var0 = scriptCall("getDirection", String.class);
      return var0 instanceof String ? (String)var0 : null;
   }

   public static float[] getRotationsToBlock(BlockPos var0, EnumFacing var1) {
      Object var2 = scriptCall("getRotationsToBlock", float[].class, var0, var1);
      return var2 instanceof float[] ? (float[])var2 : null;
   }

   public static String getScreen() {
      Object var0 = scriptCall("getScreen", String.class);
      return var0 instanceof String ? (String)var0 : null;
   }

   public static void renderItem(ItemStack var0, float var1, float var2) {
      scriptCall("renderItem", void.class, var0, var1, var2);
   }
}
