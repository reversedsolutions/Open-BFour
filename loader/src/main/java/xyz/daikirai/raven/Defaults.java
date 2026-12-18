package xyz.daikirai.raven;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;

public interface Defaults {
   Minecraft mc = Minecraft.getMinecraft();
   Map<String, Method> BRIDGE_METHODS = new ConcurrentHashMap<>();
   Map<String, Field> BRIDGE_FIELDS = new ConcurrentHashMap<>();

   static Class<?> bridgeClass(String var0) {
      try {
         return Class.forName(var0, false, Defaults.class.getClassLoader());
      } catch (ClassNotFoundException var2) {
         throw new RuntimeException(var2);
      }
   }

   static Field bridgeField(String var0, String var1) {
      String var2 = var0 + "." + var1;
      Field var3 = BRIDGE_FIELDS.get(var2);
      if (var3 == null) {
         try {
            var3 = bridgeClass(var0).getDeclaredField(var1);
            var3.setAccessible(true);
            Field var4 = BRIDGE_FIELDS.putIfAbsent(var2, var3);
            if (var4 != null) {
               var3 = var4;
            }
         } catch (ReflectiveOperationException var5) {
            throw new RuntimeException(var5);
         }
      }
      return var3;
   }

   static boolean bridgeMatches(Class<?>[] var0, Object[] var1) {
      if (var0.length != var1.length) {
         return false;
      }

      for (int var2 = 0; var2 < var0.length; var2++) {
         Class<?> var3 = var0[var2];
         Object var4 = var1[var2];
         if (var4 == null) {
            if (var3.isPrimitive()) {
               return false;
            }
         } else {
            Class<?> var5 = var4.getClass();
            if (var3.isPrimitive()) {
               if (var3 == boolean.class) {
                  if (var5 != Boolean.class) {
                     return false;
                  }
               } else if (var3 == byte.class) {
                  if (var5 != Byte.class) {
                     return false;
                  }
               } else if (var3 == char.class) {
                  if (var5 != Character.class) {
                     return false;
                  }
               } else if (var3 == short.class) {
                  if (var5 != Short.class) {
                     return false;
                  }
               } else if (var3 == int.class) {
                  if (var5 != Integer.class) {
                     return false;
                  }
               } else if (var3 == long.class) {
                  if (var5 != Long.class) {
                     return false;
                  }
               } else if (var3 == float.class) {
                  if (var5 != Float.class) {
                     return false;
                  }
               } else if (var3 == double.class && var5 != Double.class) {
                  return false;
               }
            } else if (!var3.isAssignableFrom(var5)) {
               return false;
            }
         }
      }

      return true;
   }

   static Method bridgeMethod(String var0, String var1, Object[] var2) {
      String var3 = var0 + "#" + var1 + "#" + var2.length;
      Method var4 = BRIDGE_METHODS.get(var3);
      if (var4 == null) {
         Class<?> var5 = bridgeClass(var0);
         Method[] var6 = var5.getMethods();
         int var7 = var6.length;

         for (int var8 = 0; var8 < var7; var8++) {
            Method var9 = var6[var8];
            if (var9.getName().equals(var1) && bridgeMatches(var9.getParameterTypes(), var2)) {
               var4 = var9;
               break;
            }
         }

         if (var4 == null) {
            throw new RuntimeException("Cannot resolve method " + var0 + "." + var1 + "/" + var2.length);
         }

         var4.setAccessible(true);
         Method var10 = BRIDGE_METHODS.putIfAbsent(var3, var4);
         if (var10 != null) {
            var4 = var10;
         }
      }

      return var4;
   }

   static Object callStatic(String var0, String var1, Object... var2) {
      try {
         return bridgeMethod(var0, var1, var2).invoke(null, var2);
      } catch (InvocationTargetException var4) {
         Throwable var3 = var4.getCause();
         if (var3 instanceof RuntimeException) {
            throw (RuntimeException)var3;
         } else if (var3 instanceof Error) {
            throw (Error)var3;
         } else {
            throw new RuntimeException(var3);
         }
      } catch (IllegalAccessException var3) {
         throw new RuntimeException(var3);
      }
   }

   static Object eventHandler() {
      try {
         return bridgeField("ReflectionUtils", "eventHandler").get(null);
      } catch (IllegalAccessException var1) {
         throw new RuntimeException(var1);
      }
   }

   static Object preInitHandler() {
      try {
         return bridgeField("ReflectionUtils", "preInitHandler").get(null);
      } catch (IllegalAccessException var1) {
         throw new RuntimeException(var1);
      }
   }

   static boolean mappingFailed() {
      try {
         return bridgeField("ReflectionUtils", "mappingFailed").getBoolean(null);
      } catch (IllegalAccessException var1) {
         throw new RuntimeException(var1);
      }
   }

   static int reflectedFieldInt(String var0, Object var1) throws IllegalAccessException {
      Object var2;
      try {
         var2 = bridgeField("ReflectedField", var0).get(null);
      } catch (IllegalAccessException var4) {
         throw new RuntimeException(var4);
      }

      Field var3;
      try {
         var3 = (Field)var2.getClass().getMethod("get").invoke(var2);
      } catch (ReflectiveOperationException var4) {
         throw new RuntimeException(var4);
      }

      return var3.getInt(var1);
   }

   static float reflectedFieldFloat(String var0, Object var1) throws IllegalAccessException {
      Object var2;
      try {
         var2 = bridgeField("ReflectedField", var0).get(null);
      } catch (IllegalAccessException var4) {
         throw new RuntimeException(var4);
      }

      Field var3;
      try {
         var3 = (Field)var2.getClass().getMethod("get").invoke(var2);
      } catch (ReflectiveOperationException var4) {
         throw new RuntimeException(var4);
      }

      return var3.getFloat(var1);
   }

   static void setupCameraTransform(Object var0, float var1, int var2) throws InvocationTargetException, IllegalAccessException {
      Method var3;
      try {
         Object var4 = bridgeField("ReflectedMethod", "setupCameraTransform").get(null);
         var3 = (Method)var4.getClass().getMethod("get").invoke(var4);
      } catch (ReflectiveOperationException var4) {
         throw new RuntimeException(var4);
      }

      var3.invoke(var0, var1, var2);
   }

   static void log(Object var0) {
      try {
         ((org.apache.logging.log4j.Logger)bridgeField("CommonUtils", "logger").get(null)).info(var0);
      } catch (IllegalAccessException var2) {
         throw new RuntimeException(var2);
      }
   }

   static <T extends Enum<T>> T getEnumByName(Class<T> var0, String var1) {
      return (T)callStatic("CommonUtils", "getEnumByName", new Object[]{var0, var1});
   }

   static void deduplicateList(java.util.ArrayList var0) {
      callStatic("CommonUtils", "deduplicateList", new Object[]{var0});
   }

   static boolean canSendChatMessage() {
      return (Boolean)callStatic("CommonUtils", "canSendChatMessage", new Object[]{});
   }

   static java.lang.String stripMinecraftPrefix(java.lang.String var0) {
      return (java.lang.String)callStatic("CommonUtils", "stripMinecraftPrefix", new Object[]{var0});
   }

   static net.minecraft.util.Vec3 getVec3FromAngles(float var0, float var1) {
      return (net.minecraft.util.Vec3)callStatic("CommonUtils", "getVec3FromAngles", new Object[]{var0, var1});
   }

   static void prepareBlur() {
      callStatic("ScriptApiFacade", "prepareBlur", new Object[]{});
   }

   static void enable(java.lang.String var0) {
      callStatic("ScriptApiFacade", "enable", new Object[]{var0});
   }

   static float[] getRotationsToEntity(net.minecraft.entity.Entity var0) {
      return (float[])callStatic("ScriptApiFacade", "getRotationsToEntity", new Object[]{var0});
   }

   static net.minecraft.util.BlockPos getBedAuraPosition() {
      return (net.minecraft.util.BlockPos)callStatic("ScriptApiFacade", "getBedAuraPosition", new Object[]{});
   }

   static void roundedRect(float var0, float var1, float var2, float var3, float var4, int var5) {
      callStatic("ScriptApiFacade", "roundedRect", new Object[]{var0, var1, var2, var3, var4, var5});
   }

   static void registerSlider(java.lang.String var0, java.lang.String var1, double var2, double var3, double var4, double var5) {
      callStatic("ScriptApiFacade", "registerSlider", new Object[]{var0, var1, var2, var3, var4, var5});
   }

   static boolean isOnEdge(net.minecraft.entity.Entity var0) {
      return (Boolean)callStatic("ScriptApiFacade", "isOnEdge", new Object[]{var0});
   }

   static boolean isConsuming(net.minecraft.entity.player.EntityPlayer var0) {
      return (Boolean)callStatic("ScriptApiFacade", "isConsuming", new Object[]{var0});
   }

   static java.lang.String getUser() {
      return (java.lang.String)callStatic("ScriptApiFacade", "getUser", new Object[]{});
   }

   static void attack(net.minecraft.entity.Entity var0) {
      callStatic("ScriptApiFacade", "attack", new Object[]{var0});
   }

   static void removeFriend(java.lang.String var0) {
      callStatic("ScriptApiFacade", "removeFriend", new Object[]{var0});
   }

   static java.util.List<java.lang.String> getBookContents() {
      return (java.util.List<java.lang.String>)callStatic("ScriptApiFacade", "getBookContents", new Object[]{});
   }

   static void leftClick() {
      callStatic("ScriptApiFacade", "leftClick", new Object[]{});
   }

   static boolean isEnabled(java.lang.String var0) {
      return (Boolean)callStatic("ScriptApiFacade", "isEnabled", new Object[]{var0});
   }

   static net.minecraft.entity.Entity getKillAuraTarget() {
      return (net.minecraft.entity.Entity)callStatic("ScriptApiFacade", "getKillAuraTarget", new Object[]{});
   }

   static void sendPacketNoEvent(net.minecraft.network.Packet var0) {
      callStatic("ScriptApiFacade", "sendPacketNoEvent", new Object[]{var0});
   }

   static boolean isEnemy(java.lang.String var0) {
      return (Boolean)callStatic("ScriptApiFacade", "isEnemy", new Object[]{var0});
   }

   static void addEnemy(java.lang.String var0) {
      callStatic("ScriptApiFacade", "addEnemy", new Object[]{var0});
   }

   static double getSlider(java.lang.String var0, java.lang.String var1) {
      return (Double)callStatic("ScriptApiFacade", "getSlider", new Object[]{var0, var1});
   }

   static net.minecraft.block.Block getBlock(net.minecraft.util.BlockPos var0) {
      return (net.minecraft.block.Block)callStatic("ScriptApiFacade", "getBlock", new Object[]{var0});
   }

   static java.lang.String stripString(java.lang.String var0) {
      return (java.lang.String)callStatic("ScriptApiFacade", "stripString", new Object[]{var0});
   }

   static void registerDescription(java.lang.String var0) {
      callStatic("ScriptApiFacade", "registerDescription", new Object[]{var0});
   }

   static void sendMessageNoPrefix(java.lang.Object var0) {
      callStatic("ScriptApiFacade", "sendMessageNoPrefix", new Object[]{var0});
   }

   static void ping() {
      callStatic("ScriptApiFacade", "ping", new Object[]{});
   }

   static void setSlider(java.lang.String var0, java.lang.String var1, double var2) {
      callStatic("ScriptApiFacade", "setSlider", new Object[]{var0, var1, var2});
   }

   static void addFriend(java.lang.String var0) {
      callStatic("ScriptApiFacade", "addFriend", new Object[]{var0});
   }

   static void drawBoundingBox(net.minecraft.util.AxisAlignedBB var0, float var1, float var2, float var3) {
      callStatic("ScriptApiFacade", "drawBoundingBox", new Object[]{var0, var1, var2, var3});
   }

   static float[] getBedAuraProgress() {
      return (float[])callStatic("ScriptApiFacade", "getBedAuraProgress", new Object[]{});
   }

   static void removeEnemy(java.lang.String var0) {
      callStatic("ScriptApiFacade", "removeEnemy", new Object[]{var0});
   }

   static boolean getButton(java.lang.String var0, java.lang.String var1) {
      return (Boolean)callStatic("ScriptApiFacade", "getButton", new Object[]{var0, var1});
   }

   static void prepareBloom() {
      callStatic("ScriptApiFacade", "prepareBloom", new Object[]{});
   }

   static boolean isDiagonal() {
      return (Boolean)callStatic("ScriptApiFacade", "isDiagonal", new Object[]{});
   }

   static java.util.Map<java.lang.String, java.util.List<java.lang.String>> getCategories() {
      return (java.util.Map<java.lang.String, java.util.List<java.lang.String>>)callStatic("ScriptApiFacade", "getCategories", new Object[]{});
   }

   static void setSpeed(double var0) {
      callStatic("ScriptApiFacade", "setSpeed", new Object[]{var0});
   }

   static boolean isFriend(java.lang.String var0) {
      return (Boolean)callStatic("ScriptApiFacade", "isFriend", new Object[]{var0});
   }

   static java.util.Map<java.lang.String, java.lang.Object> getSettings(java.lang.String var0) {
      return (java.util.Map<java.lang.String, java.lang.Object>)callStatic("ScriptApiFacade", "getSettings", new Object[]{var0});
   }

   static void renderBlock(int var0, int var1, int var2, int var3, boolean var4, boolean var5) {
      callStatic("ScriptApiFacade", "renderBlock", new Object[]{var0, var1, var2, var3, var4, var5});
   }

   static float[] getRotationsToPos(double var0, double var1, double var2) {
      return (float[])callStatic("ScriptApiFacade", "getRotationsToPos", new Object[]{var0, var1, var2});
   }

   static void applyBlur(int var0, float var1) {
      callStatic("ScriptApiFacade", "applyBlur", new Object[]{var0, var1});
   }

   static int getUID() {
      return (Integer)callStatic("ScriptApiFacade", "getUID", new Object[]{});
   }

   static void disable(java.lang.String var0) {
      callStatic("ScriptApiFacade", "disable", new Object[]{var0});
   }

   static void setSpeedForward(double var0) {
      callStatic("ScriptApiFacade", "setSpeedForward", new Object[]{var0});
   }

   static void setButton(java.lang.String var0, java.lang.String var1, boolean var2) {
      callStatic("ScriptApiFacade", "setButton", new Object[]{var0, var1, var2});
   }

   static boolean canInteract(net.minecraft.block.Block var0) {
      return (Boolean)callStatic("ScriptApiFacade", "canInteract", new Object[]{var0});
   }

   static boolean isHidden(java.lang.String var0) {
      return (Boolean)callStatic("ScriptApiFacade", "isHidden", new Object[]{var0});
   }

   static void registerSlider(java.lang.String var0, java.lang.String var1, int var2, java.lang.String[] var3) {
      callStatic("ScriptApiFacade", "registerSlider", new Object[]{var0, var1, var2, var3});
   }

   static boolean isFacingDiagonal() {
      return (Boolean)callStatic("ScriptApiFacade", "isFacingDiagonal", new Object[]{});
   }

   static void applyBloom(int var0, float var1) {
      callStatic("ScriptApiFacade", "applyBloom", new Object[]{var0, var1});
   }

   static void registerButton(java.lang.String var0, boolean var1) {
      callStatic("ScriptApiFacade", "registerButton", new Object[]{var0, var1});
   }

   static void sendPacket(net.minecraft.network.Packet var0) {
      callStatic("ScriptApiFacade", "sendPacket", new Object[]{var0});
   }

   static double distanceToGround(net.minecraft.entity.Entity var0) {
      return (Double)callStatic("ScriptApiFacade", "distanceToGround", new Object[]{var0});
   }

   static boolean isHoldingWeapon(net.minecraft.entity.EntityLivingBase var0) {
      return (Boolean)callStatic("ScriptApiFacade", "isHoldingWeapon", new Object[]{var0});
   }

   static java.util.List<java.lang.String> getSidebarLines() {
      return (java.util.List<java.lang.String>)callStatic("ScriptApiFacade", "getSidebarLines", new Object[]{});
   }

   static void rightClick() {
      callStatic("ScriptApiFacade", "rightClick", new Object[]{});
   }

   static void guiClick(int var0, int var1, int var2) {
      callStatic("ScriptApiFacade", "guiClick", new Object[]{var0, var1, var2});
   }

   static void setTimer(double var0) {
      callStatic("ScriptApiFacade", "setTimer", new Object[]{var0});
   }

   static java.lang.String getDirection() {
      return (java.lang.String)callStatic("ScriptApiFacade", "getDirection", new Object[]{});
   }

   static float[] getRotationsToBlock(net.minecraft.util.BlockPos var0, net.minecraft.util.EnumFacing var1) {
      return (float[])callStatic("ScriptApiFacade", "getRotationsToBlock", new Object[]{var0, var1});
   }

   static java.lang.String getScreen() {
      return (java.lang.String)callStatic("ScriptApiFacade", "getScreen", new Object[]{});
   }

   static void renderItem(net.minecraft.item.ItemStack var0, float var1, float var2) {
      callStatic("ScriptApiFacade", "renderItem", new Object[]{var0, var1, var2});
   }

   static java.awt.image.BufferedImage fetchImage(java.lang.String var0) {
      return (java.awt.image.BufferedImage)callStatic("WebUtils", "fetchImage", new Object[]{var0});
   }

   static java.lang.String getString(com.google.gson.JsonObject var0, java.lang.String var1) {
      return (java.lang.String)callStatic("JsonUtils", "getString", new Object[]{var0, var1});
   }

   static double randomDouble(double var0, double var1) {
      return (Double)callStatic("MathUtils", "randomDouble", new Object[]{var0, var1});
   }

   static int randomInt(int var0, int var1) {
      return (Integer)callStatic("MathUtils", "randomInt", new Object[]{var0, var1});
   }

   static double round(double var0, int var1) {
      return (Double)callStatic("MathUtils", "round", new Object[]{var0, var1});
   }

   static java.lang.Object invokeMethod(java.lang.Object var0, java.lang.String var1, java.lang.Class var2, java.lang.Object... var3) {
      return (java.lang.Object)callStatic("ReflectionUtils", "invokeMethod", new Object[]{var0, var1, var2, var3});
   }

   static xyz.daikirai.raven.scripts.ScriptDefaults.SPacket wrapServerPacket(net.minecraft.network.Packet var0) {
      return (xyz.daikirai.raven.scripts.ScriptDefaults.SPacket)callStatic("PacketConverter", "wrapServerPacket", new Object[]{var0});
   }

   static xyz.daikirai.raven.scripts.ScriptDefaults.CPacket wrapClientPacket(net.minecraft.network.Packet var0) {
      return (xyz.daikirai.raven.scripts.ScriptDefaults.CPacket)callStatic("PacketConverter", "wrapClientPacket", new Object[]{var0});
   }

   static void invokeVoid(java.lang.String var0, java.lang.Object... var1) {
      callStatic("ScriptApi", "invokeVoid", new Object[]{var0, var1});
   }

   static int invokeInt(java.lang.String var0, java.lang.Object... var1) {
      return (Integer)callStatic("ScriptApi", "invokeInt", new Object[]{var0, var1});
   }
}
