package keystrokesmod.sc;

import java.io.Serializable;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles.Lookup;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import keystrokesmod.Defaults;
import keystrokesmod.module.Module;
import keystrokesmod.module.combat.KillAura;
import keystrokesmod.module.player.BedAura;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.Setting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.unnamed.BlockUtils;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.HypixelUtils;
import keystrokesmod.unnamed.KeystrokesMod;
import keystrokesmod.unnamed.ModuleManager;
import keystrokesmod.unnamed.PacketUtils;
import keystrokesmod.unnamed.PlayerUtils;
import keystrokesmod.unnamed.RenderUtils;
import keystrokesmod.unnamed.RotationManager;
import keystrokesmod.unnamed.RotationUtils;
import keystrokesmod.unnamed.ScriptManager;
import keystrokesmod.unnamed.ShaderProgram;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;

public class ScriptProtected implements Defaults {
   public static String getDirection() {
      return PlayerUtils.getMoveDirection().name();
   }

   public static Map<String, Object> getSettings(String var0) {
      Module var1 = ModuleManager.getModuleByName(var0);
      if (var1 != null) {
         HashMap var2 = new HashMap();

         for (Setting var4 : var1.getSettings()) {
            Serializable var5 = null;
            if (!(var4 instanceof SliderSetting)) {
               if (var4 instanceof ButtonSetting) {
                  var5 = ((ButtonSetting)var4).getValue();
               }
            } else {
               var5 = ((SliderSetting)var4).getValue();
            }

            var2.put(var4.getName(), var5);
         }

         return var2;
      } else {
         return null;
      }
   }

   public static void invoke(String var0, Object... var1) {
      ScriptManager.invokeEvent(var0, var1);
   }

   public static double distanceToGround(Entity var0) {
      return PlayerUtils.getDistanceToGround(var0);
   }

   public static boolean getButton(String var0, String var1) {
      Module var2 = ModuleManager.getModuleByName(var0);
      if (var2 != null) {
         for (Setting var4 : var2.getSettings()) {
            if (var4 instanceof ButtonSetting && var4.getName().equals(var1)) {
               return ((ButtonSetting)var4).getValue();
            }
         }
      }

      return false;
   }

   public static boolean isFriend(String var0) {
      return PlayerUtils.isFriend(var0);
   }

   public static void prepareBloom() {
      ShaderProgram.kawaseBloom.beginBloom();
   }

   public static void applyBlur(int var0, float var1) {
      ShaderProgram.kawaseBlur.renderBloom(var0, var1);
   }

   public static Block getBlock(BlockPos var0) {
      return BlockUtils.getBlock(var0);
   }

   public static void prepareBlur() {
      ShaderProgram.kawaseBlur.prepareMask();
   }

   public static Object findMethodHandle(Object var0, Object var1, Object var2, Object var3, Object var4, Object var5) throws Throwable {
      return (Integer)var0 != 556
         ? (
            (Integer)var0 != 17474
               ? ((Lookup)var1).findSpecial((Class<?>)var2, (String)var3, (MethodType)var4, (Class<?>)var5)
               : ((Lookup)var1).findVirtual((Class<?>)var2, (String)var3, (MethodType)var4)
         )
         : ((Lookup)var1).findStatic((Class<?>)var2, (String)var3, (MethodType)var4);
   }

   public static void sendPacket(Packet var0) {
      PacketUtils.sendPacket(var0);
   }

   public static int getUID() {
      try {
         return Integer.parseInt(KeystrokesMod.userId);
      } catch (NumberFormatException var1) {
         return -1;
      }
   }

   public static Object resolveMethodHandle(Object[] var0) throws Throwable {
      try {
         return ((MethodHandle)findMethodHandle(
               Integer.parseInt((String)var0[3]),
               var0[4],
               Class.forName((String)var0[0]),
               var0[1],
               MethodType.fromMethodDescriptorString((String)var0[2], Class.forName(var0[4].toString()).getClassLoader()),
               Class.forName(var0[4].toString())
            ))
            .asType((MethodType)var0[5]);
      } catch (Throwable var2) {
         throw var2;
      }
   }

   public static void enable(String var0) {
      Module var1 = ModuleManager.getModuleByName(var0);
      if (var1 != null && !var1.isEnabled()) {
         var1.enable();
      }
   }

   public static boolean isHoldingWeapon(EntityLivingBase var0) {
      return PlayerUtils.isHoldingWeapon(var0);
   }

   public static void registerSlider(String var0, String var1, int var2, String[] var3) {
      ScriptManager.pendingSettings.add(new Object[]{3, var0, var1, var2, var3});
   }

   public static void roundedRect(float var0, float var1, float var2, float var3, float var4, int var5) {
      ShaderProgram.ellipseShader.drawEllipse(var0, var1, var2, var3, var4, var5);
   }

   public static void sendPacketNoEvent(Packet var0) {
      PacketUtils.sendClientPacket(var0);
   }

   public static String getScreen() {
      return PlayerUtils.getGuiName(mc.currentScreen);
   }

   public static boolean isEnemy(String var0) {
      return PlayerUtils.isEnemy(var0);
   }

   public static Map<String, List<String>> getCategories() {
      HashMap var0 = new HashMap();

      for (Entry var2 : ModuleManager.modulesByCategory.entrySet()) {
         var0.put(var2.getKey(), new ArrayList((Collection)var2.getValue()));
      }

      return Collections.unmodifiableMap(var0);
   }

   public static float[] getRotationsToEntity(Entity var0) {
      return RotationUtils.getRotationsToEntityFrom(var0, RotationManager.lastYaw, RotationManager.lastPitch);
   }

   public static void applyBloom(int var0, float var1) {
      ShaderProgram.kawaseBloom.renderBloom(var0, var1);
   }

   public static void renderItem(ItemStack var0, float var1, float var2) {
      RenderUtils.drawItemStack(var0, var1, var2);
   }

   public static BlockPos getBedAuraPosition() {
      return BedAura.targetBlock;
   }

   public static void ping() {
      ClientUtils.playDefaultPling();
   }

   public static void leftClick() {
      PlayerUtils.clickMouse();
   }

   public static float[] getRotationsToPos(double var0, double var2, double var4) {
      return RotationUtils.getRotationsToCoordsFrom(var0, var2, var4, RotationManager.lastYaw, RotationManager.lastPitch);
   }

   public static void registerSlider(String var0, String var1, double var2, double var4, double var6, double var8) {
      ScriptManager.pendingSettings.add(new Object[]{2, var0, var1, var2, var4, var6, var8});
   }

   public static void disable(String var0) {
      Module var1 = ModuleManager.getModuleByName(var0);
      if (var1 != null && var1.isEnabled()) {
         var1.disable();
      }
   }

   public static float[] getRotationsToBlock(BlockPos var0, EnumFacing var1) {
      return RotationUtils.getRotationsToBlockFrom(var0, var1, RotationManager.lastYaw, RotationManager.lastPitch);
   }

   public static void addFriend(String var0) {
      PlayerUtils.addFriend(var0);
   }

   public static void guiClick(int var0, int var1, int var2) {
      ClientUtils.windowClick(var0, var1, var2);
   }

   public static void removeFriend(String var0) {
      PlayerUtils.removeFriend(var0);
   }

   public static void setTimer(float var0) {
      ClientUtils.setTimerSpeed(var0);
   }

   public static double getSlider(String var0, String var1) {
      Module var2 = ModuleManager.getModuleByName(var0);
      if (var2 != null) {
         for (Setting var4 : var2.getSettings()) {
            if (var4 instanceof SliderSetting && var4.getName().equals(var1)) {
               return ((SliderSetting)var4).getValue();
            }
         }
      }

      return 0.0;
   }

   public static boolean isFacingDiagonal() {
      return PlayerUtils.isDiagonalYaw();
   }

   public static void addEnemy(String var0) {
      PlayerUtils.addEnemy(var0);
   }

   public static void removeEnemy(String var0) {
      PlayerUtils.removeEnemy(var0);
   }

   public static boolean isDiagonal() {
      return PlayerUtils.isMovingDiagonally();
   }

   public static boolean canInteract(Block var0) {
      return BlockUtils.isInteractiveBlock(var0);
   }

   public static int invokeBoolean(String var0, Object... var1) {
      return ScriptManager.invokeCancelableEvent(var0, var1);
   }

   public static boolean isConsuming(EntityPlayer var0) {
      return PlayerUtils.isConsumingItem(var0);
   }

   public static List<String> getSidebarLines() {
      return HypixelUtils.getScoreboardLines();
   }

   public static void drawBoundingBox(AxisAlignedBB var0, float var1, float var2, float var3) {
      RenderUtils.drawFilledBoxDefaultAlpha(var0, var1, var2, var3);
   }

   public static boolean isHidden(String var0) {
      Module var1 = ModuleManager.getModuleByName(var0);
      return var1 == null ? false : var1.isHidden();
   }

   public static String getUser() {
      return KeystrokesMod.username;
   }

   public static List<String> getBookContents() {
      return PlayerUtils.getBookPages();
   }

   public static void setSpeed(double var0) {
      ClientUtils.setMotionByMovement(var0);
   }

   public static void rightClick() {
      PlayerUtils.rightClickMouse();
   }

   public static boolean isOnEdge(Entity var0) {
      return ClientUtils.isOverAir(var0);
   }

   public static void setButton(String var0, String var1, boolean var2) {
      Module var3 = ModuleManager.getModuleByName(var0);
      if (var3 != null) {
         for (Setting var5 : var3.getSettings()) {
            if (var5 instanceof ButtonSetting && var5.getName().equals(var1) && !((ButtonSetting)var5).isDisabled()) {
               ((ButtonSetting)var5).setValue(var2);
               break;
            }
         }
      }
   }

   public static void registerButton(String var0, boolean var1) {
      ScriptManager.pendingSettings.add(new Object[]{1, var0, var1});
   }

   public static void sendMessageNoPrefix(Object var0) {
      ClientUtils.sendRawMessage(String.valueOf(var0));
   }

   public static boolean isEnabled(String var0) {
      Module var1 = ModuleManager.getModuleByName(var0);
      return var1 == null ? false : var1.isEnabled();
   }

   public static void setSlider(String var0, String var1, double var2) {
      Module var4 = ModuleManager.getModuleByName(var0);
      if (var4 != null) {
         for (Setting var6 : var4.getSettings()) {
            if (var6 instanceof SliderSetting && var6.getName().equals(var1)) {
               SliderSetting var7 = (SliderSetting)var6;
               if (!var7.hasValueNames()) {
                  var7.setValue(var2);
               } else {
                  var7.setValueClamped(var2);
               }

               var4.onSettingsChanged();
               break;
            }
         }
      }
   }

   public static Entity getKillAuraTarget() {
      return KillAura.target;
   }

   public static void renderBlock(int var0, int var1, int var2, int var3, boolean var4, boolean var5) {
      RenderUtils.drawBlockBoxAtCoords(var0, var1, var2, 1.0F, var3, var4, var5);
   }

   public static float[] invokeFloatArray(String var0, Object... var1) {
      return ScriptManager.invokeFloatArray(var0, var1);
   }

   public static float[] getBedAuraProgress() {
      return new float[]{BedAura.damageProgress, BedAura.vanillaProgress};
   }

   public static String stripString(String var0) {
      return ClientUtils.stripColorCodes(var0);
   }

   public static void setSpeedForward(double var0) {
      ClientUtils.setForwardSpeed(var0);
   }

   public static void registerDescription(String var0) {
      ScriptManager.pendingSettings.add(new Object[]{0, var0});
   }

   public static void attack(Entity var0) {
      PlayerUtils.attackEntity(var0, false);
   }
}
