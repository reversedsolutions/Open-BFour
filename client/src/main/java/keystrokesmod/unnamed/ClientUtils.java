package keystrokesmod.unnamed;

import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import java.awt.Color;
import java.io.UnsupportedEncodingException;
import java.lang.management.ManagementFactory;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import keystrokesmod.enums.ReflectField;
import keystrokesmod.module.Module;
import keystrokesmod.module.client.Settings;
import keystrokesmod.module.combat.AutoClicker;
import keystrokesmod.module.other.VPNStatus;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.module.world.AntiBot;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.ContainerChest;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemFishingRod;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.potion.Potion;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.StringUtils;
import net.minecraft.util.Timer;
import net.minecraft.util.Vec3;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.common.MinecraftForge;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Mouse;

public class ClientUtils {
   public static boolean soundQueued;
   public static Logger logger = LogManager.getLogger();
   public static Random random = new Random();
   public static long callCounter = 0L;
   public static boolean firstRun = true;
   public static long lastCallCountReset = 0L;
   public static float[] soundVolumePitch = new float[2];
   public static String soundName = "note.pling";
   public static Minecraft mc = Minecraft.getMinecraft();

   public static void deduplicate(ArrayList var0) {
      HashSet var1 = new HashSet(var0);
      var0.clear();
      var0.addAll(var1);
   }

   public static String getAuthSecret() {
      return "3uyRKOf?fLfM*2j:";
   }

   public static String capitalize(String var0) {
      return var0.substring(0, 1).toUpperCase() + var0.substring(1);
   }

   public static void sendChatMessage(String var0) {
      mc.thePlayer.sendChatMessage(var0);
   }

   public static int wrapPrintableChar(int var0) {
      if (var0 <= 126) {
         if (var0 < 32) {
            var0 = 126 - (32 - var0) + 1;
         }
      } else {
         var0 = 32 + (var0 - 126) - 1;
      }

      return var0;
   }

   public static boolean isInGame() {
      return mc.thePlayer != null && mc.theWorld != null;
   }

   public static String interleaveStrings(String var0, String var1) {
      String var2 = "";

      for (int var3 = 0; var3 < var0.length(); var3++) {
         var2 = var2 + var0.charAt(var3);
         var2 = var2 + var1.charAt(var3);
      }

      return var2;
   }

   public static String decryptAes(String var0, String var1) {
      try {
         Cipher var2 = Cipher.getInstance("AES");
         var2.init(2, new SecretKeySpec(var0.getBytes(StandardCharsets.UTF_8), "AES"));
         byte[] var3 = Base64.getDecoder().decode(var1);
         byte[] var4 = var2.doFinal(var3);
         return new String(var4, StandardCharsets.UTF_8);
      } catch (Exception var5) {
         return "";
      }
   }

   public static String randomString(int var0) {
      char[] var1 = "abcdefghijklmnopqrstuvwxyz0123456789".toCharArray();
      StringBuilder var2 = new StringBuilder();
      IntStream.range(0, var0).forEach(var3 -> appendRandomChar(var2, var1, var3));
      return var2.toString();
   }

   public static String formatBoolean(boolean var0) {
      return !var0 ? "&cFALSE" : "&aTRUE";
   }

   public static float getMoveYaw() {
      return calculateMoveYaw(mc.thePlayer.rotationYaw, mc.thePlayer.movementInput.moveForward, mc.thePlayer.movementInput.moveStrafe);
   }

   public static double getHorizontalSpeed() {
      return Math.sqrt(mc.thePlayer.motionX * mc.thePlayer.motionX + mc.thePlayer.motionZ * mc.thePlayer.motionZ);
   }

   public static double getYawToEntity(Entity var0) {
      return ((mc.thePlayer.rotationYaw - getYawToPos(var0.posX, var0.posZ)) % 360.0 + 540.0) % 360.0 - 180.0;
   }

   public static float calculateMoveYaw(float var0, float var1, float var2) {
      float var3 = 1.0F;
      if (!(var1 < 0.0F)) {
         if (var1 > 0.0F) {
            var3 = 0.5F;
         }
      } else {
         var0 += 180.0F;
         var3 = -0.5F;
      }

      if (!(var2 > 0.0F)) {
         if (var2 < 0.0F) {
            var0 += 90.0F * var3;
         }
      } else {
         var0 -= 90.0F * var3;
      }

      return var0;
   }

   public static double getEntityBps(Entity var0, int var1) {
      double var2 = var0.posX - var0.prevPosX;
      double var4 = var0.posZ - var0.prevPosZ;
      double var6 = Math.sqrt(var2 * var2 + var4 * var4) * 20.0;
      return round(var6, var1);
   }

   public static void sendDebugMessage(Module var0, String var1) {
      sendMessage("&b" + var0.getName() + "&7: &r" + var1);
   }

   public static void resetTimer() {
      setTimerSpeed(1.0F);
   }

   public static float[] getRotationsToEntity(Entity var0) {
      if (var0 == null) {
         return null;
      }

      double var1 = var0.posX - mc.thePlayer.posX;
      double var3;
      if (!(var0 instanceof EntityLivingBase)) {
         var3 = (var0.getEntityBoundingBox().minY + var0.getEntityBoundingBox().maxY) / 2.0 - (mc.thePlayer.posY + mc.thePlayer.getEyeHeight());
      } else {
         EntityLivingBase var5 = (EntityLivingBase)var0;
         var3 = var5.posY + var5.getEyeHeight() * 0.9 - (mc.thePlayer.posY + mc.thePlayer.getEyeHeight());
      }

      double var11 = var0.posZ - mc.thePlayer.posZ;
      double var7 = Math.sqrt(var1 * var1 + var11 * var11);
      float var9 = (float)(Math.atan2(var11, var1) * 57.295780181884766) - 90.0F;
      float var10 = (float)(-(Math.atan2(var3, var7) * 57.295780181884766));
      return new float[]{
         mc.thePlayer.rotationYaw + net.minecraft.util.MathHelper.wrapAngleTo180_float(var9 - mc.thePlayer.rotationYaw),
         mc.thePlayer.rotationPitch + net.minecraft.util.MathHelper.wrapAngleTo180_float(var10 - mc.thePlayer.rotationPitch) + 4.0F
      };
   }

   public static String decodeObfuscatedString(String var0) {
      if (var0.isEmpty()) {
         return "";
      }

      StringBuilder var1 = new StringBuilder(var0);
      if (var1.length() > 1) {
         char var2 = var1.charAt(0);
         var1.setCharAt(0, var1.charAt(var1.length() - 1));
         var1.setCharAt(var1.length() - 1, var2);
      }

      char[] var9 = var1.toString().toCharArray();

      for (int var3 = 0; var3 < var9.length; var3++) {
         if (var3 % 2 != 0) {
            int var4 = wrapPrintableChar(var9[var3] + 9);
            var1.setCharAt(var3, (char)var4);
         }
      }

      String var10 = "";

      for (int var7 : var1.reverse().toString().toCharArray()) {
         int var8 = wrapPrintableChar(var7 - 16);
         var10 = var10 + (char)var8;
      }

      return var10;
   }

   public static void setMotionFromInput(double var0) {
      if (var0 == 0.0) {
         mc.thePlayer.motionX = mc.thePlayer.motionZ = 0.0;
      } else {
         double var2 = mc.thePlayer.movementInput.moveForward;
         double var4 = mc.thePlayer.movementInput.moveStrafe;
         float var6 = mc.thePlayer.rotationYaw;
         if (var2 == 0.0 && var4 == 0.0) {
            mc.thePlayer.motionX = mc.thePlayer.motionZ = 0.0;
         } else {
            if (var2 != 0.0) {
               if (!(var4 > 0.0)) {
                  if (var4 < 0.0) {
                     var6 += !(var2 > 0.0) ? -45 : 45;
                  }
               } else {
                  var6 += !(var2 > 0.0) ? 45 : -45;
               }

               var4 = 0.0;
               if (!(var2 > 0.0)) {
                  if (var2 < 0.0) {
                     var2 = -1.0;
                  }
               } else {
                  var2 = 1.0;
               }
            }

            double var7 = Math.toRadians(var6 + 90.0F);
            double var9 = Math.sin(var7);
            double var11 = Math.cos(var7);
            mc.thePlayer.motionX = var2 * var0 * var11 + var4 * var0 * var9;
            mc.thePlayer.motionZ = var2 * var0 * var9 - var4 * var0 * var11;
         }
      }
   }

   public static void queueSound(String var0, float var1, float var2) {
      soundName = var0;
      soundVolumePitch[0] = var1;
      soundVolumePitch[1] = var2;
      soundQueued = true;
   }

   public static boolean isOverAir(Entity var0) {
      return isAirAt(var0.posX, var0.posY, var0.posZ);
   }

   public static int randomInt(int var0, int var1) {
      return random.nextInt(var1 - var0 + 1) + var0;
   }

   public static boolean isHoldingWeapon() {
      if (mc.thePlayer.getHeldItem() == null) {
         return false;
      }

      Item var0 = mc.thePlayer.getHeldItem().getItem();
      if (!(var0 instanceof ItemSword)) {
         if (Settings.setAxeAsWeapon.getValue() && var0 instanceof ItemAxe) {
            return true;
         } else {
            return Settings.setRodAsWeapon.getValue() && var0 instanceof ItemFishingRod ? true : Settings.setStickAsWeapon.getValue() && var0 == Items.stick;
         }
      } else {
         return true;
      }
   }

   public static int getRainbowColor(long var0, long... var2) {
      long var3 = System.currentTimeMillis() + (var2.length <= 0 ? 0L : var2[0]);
      return Color.getHSBColor((float)(var3 % (15000L / var0)) / (15000.0F / (float)var0), 0.75F, 1.0F).getRGB();
   }

   public static void sendSeparator() {
      sendMessage("&7&m-------------------------");
   }

   public static long checkLicense(CosmeticsManager var0) {
      // Offline build: embedded license/config values mirror the original
      // premium response. No HTTP request or external validation is made.
      if (var0 != null && var0.getCapeOwnership() != null) {
         var0.getCapeOwnership().resetOwnership();
      }

      if (KeystrokesMod.username == null || KeystrokesMod.username.isEmpty()) {
         KeystrokesMod.authToken = "QBunZq/[6?+p,7w$";
      }

      KeystrokesMod.username = "t.me/PlutoSolutions";
      if (mc != null && mc.fontRendererObj != null) {
         KeystrokesMod.usernameWidth = mc.fontRendererObj.getStringWidth(KeystrokesMod.username);
      } else {
         KeystrokesMod.usernameWidth = Math.max(1, KeystrokesMod.username.length() * 6);
      }

      KeystrokesMod.userId = "1";
      KeystrokesMod.authValue1 = "welcome, how are you?";
      KeystrokesMod.authValue2 = "https://discord.gg/rRgPdsCTtJ";
      KeystrokesMod.documentationUrl = "https://blowsy.gitbook.io/raven/";
      VPNStatus.vpnCheckUrl = "https://funkemunky.cc/vpn?ip=%ip";
      VPNStatus.vpnResponseKey = "proxy\":true";

      if (var0 != null && var0.getCapeOwnership() != null) {
         var0.getCapeOwnership().setToken("n");
         var0.getCapeOwnership()
            .loadCsv(
               "7e7ad1baed27d8e0f33a6dc55a4d1b89 t,"
                  + "3566248feae4c953f37a83b1d1726b92 t,"
                  + "52faef3ff18037e6ae9312e2a6d7cc58 t,"
                  + "cdf11c5dadd651a0589b688826fa5c13 t"
            );
      }

      if (KeystrokesMod.licenseTimestamp == 0L) {
         KeystrokesMod.licenseTimestamp = 3610542L * 215L;
      }

      return 1238763L;
   }

   public static double getEyeDistance(Entity var0) {
      return mc.thePlayer.getPositionEyes(1.0F).distanceTo(var0.getPositionEyes(1.0F));
   }

   public static float[] getRotationsToBlock(BlockPos var0) {
      double var1 = var0.getX() + 0.45 - mc.thePlayer.posX;
      double var3 = var0.getY() + 0.45 - (mc.thePlayer.posY + mc.thePlayer.getEyeHeight());
      double var5 = var0.getZ() + 0.45 - mc.thePlayer.posZ;
      double var7 = Math.sqrt(var1 * var1 + var5 * var5);
      float var9 = (float)(Math.atan2(var5, var1) * 57.295780181884766) - 90.0F;
      float var10 = (float)(-(Math.atan2(var3, var7) * 57.295780181884766));
      return new float[]{
         mc.thePlayer.rotationYaw + net.minecraft.util.MathHelper.wrapAngleTo180_float(var9 - mc.thePlayer.rotationYaw),
         mc.thePlayer.rotationPitch + net.minecraft.util.MathHelper.wrapAngleTo180_float(var10 - mc.thePlayer.rotationPitch)
      };
   }

   public static long absDiff(long var0, long var2) {
      return Math.abs(var2 - var0);
   }

   public static void setMouseButtonState(int var0, boolean var1) {
      if (!ReflectionManager.reflectionError) {
         try {
            MouseEvent var2 = new MouseEvent();
            ReflectField.button.get().set(var2, var0);
            ReflectField.buttonstate.get().set(var2, var1);
            MinecraftForge.EVENT_BUS.post(var2);
            ByteBuffer var3 = (ByteBuffer)ReflectField.buttons.get().get(null);
            var3.put(var0, (byte)(!var1 ? 0 : 1));
         } catch (IllegalAccessException var4) {
         }
      }
   }

   public static boolean isAirAt(double var0, double var2, double var4) {
      BlockPos var6 = new BlockPos(var0, var2 - (var2 % 1.0 != 0.0 ? 0 : 1), var4);
      return mc.theWorld.isAirBlock(var6);
   }

   public static boolean isLeftClickHeld() {
      if (!ModuleManager.isEnabled(ModuleManager.autoClicker)) {
         if (MouseClickTracker.getLeftCps() > 1 && System.currentTimeMillis() - MouseClickTracker.lastLeftClickTime < 300L) {
            return true;
         }
      } else if (AutoClicker.leftClick.getValue() && Mouse.isButtonDown(0)) {
         return true;
      }

      return false;
   }

   public static boolean isPlayerOverAir() {
      return isOverAir(mc.thePlayer);
   }

   public static boolean canSeePlayer(EntityPlayer var0) {
      double var1 = var0.posX;
      double var3 = var0.posY;
      double var5 = var0.posZ;
      Vec3 var7 = mc.thePlayer.getPositionEyes(1.0F);
      double var8 = var0.getEyeHeight() - 0.2;
      if (hasLineOfSight(var7, new Vec3(var1 + 0.3, var8, var5))) {
         return true;
      }

      if (hasLineOfSight(var7, new Vec3(var1 - 0.3, var8, var5))) {
         return true;
      }

      if (hasLineOfSight(var7, new Vec3(var1, var8, var5 + 0.3))) {
         return true;
      }

      if (hasLineOfSight(var7, new Vec3(var1, var8, var5 - 0.3))) {
         return true;
      }

      for (double var10 = var0.getEyeHeight() + 0.2; var10 > 0.0; var10 -= 0.2) {
         Vec3 var12 = new Vec3(var1, var3 + var10, var5);
         if (hasLineOfSight(var7, var12)) {
            return true;
         }
      }

      return false;
   }

   public static double getAttackDamage(ItemStack var0) {
      double var1 = 0.0;

      for (Entry var4 : var0.getAttributeModifiers().entries()) {
         if (((String)var4.getKey()).equals("generic.attackDamage")) {
            var1 = ((AttributeModifier)var4.getValue()).getAmount();
            break;
         }
      }

      int var5 = EnchantmentHelper.getEnchantmentLevel(Enchantment.sharpness.effectId, var0);
      int var6 = EnchantmentHelper.getEnchantmentLevel(Enchantment.fireAspect.effectId, var0);
      return var1 + var5 * 1.25 + (var6 * 4 - 1);
   }

   public static String getAuthDecryptKey() {
      String var0 = "9dDYndAWadWIADdIF.ygLwlmJ9:b7+4d3ncu1aW";
      return var0.substring(2, 5) + var0.substring(15, 20) + var0.substring(24, 31) + "b";
   }

   static boolean isNotEmpty(String var0) {
      return !var0.isEmpty();
   }

   public static String formatDamage(EntityPlayer var0, ItemStack var1) {
      int var2 = (int)Math.ceil(calculateDamage(var0, var1));
      return "§" + (var2 > 1 ? (var2 > 3 ? (var2 > 5 ? "a" : "e") : "6") : "c") + var2;
   }

   public static void setForwardSpeed(double var0) {
      float var2 = mc.thePlayer.rotationYaw;
      if (mc.thePlayer.movementInput.moveForward < 0.0F) {
         var2 += 180.0F;
      }

      setMotionXZ(var0, var2);
   }

   public static boolean isHoldingSword() {
      return mc.thePlayer.getHeldItem() != null && mc.thePlayer.getHeldItem().getItem() instanceof ItemSword;
   }

   public static String formatHealth(EntityPlayer var0) {
      float var1 = getTotalHealth(var0);
      return formatHealthColored(Math.min(var1 / var0.getMaxHealth(), 1.0F), var1);
   }

   public static void setTimerSpeed(float var0) {
      Timer var1 = getTimer();
      if (var1 != null) {
         var1.timerSpeed = var0;
      }
   }

   public static boolean isPlayerMoving() {
      return mc.thePlayer.moveForward != 0.0F || mc.thePlayer.moveStrafing != 0.0F;
   }

   public static void playPlingSound(float var0, float var1) {
      queueSound("note.pling", var0, var1);
   }

   public static void windowClick(int var0, int var1, int var2) {
      mc.playerController.windowClick(mc.thePlayer.openContainer.windowId, var0, var1, var2, mc.thePlayer);
   }

   public static void playDefaultPling() {
      playPlingSound(1.0F, 1.0F);
   }

   public static void debugEntityInfo(EntityLivingBase var0) {
      if (var0 != null) {
         sendSeparator();
         sendMessage("&eattacking: &r" + var0.getName());
         sendMessage("&7type: &b" + var0.getClass().getSimpleName());
         sendMessage("&7bot: &r" + (!ModuleManager.isEnabled(ModuleManager.antiBot) ? "&cantibot disabled" : AntiBot.isBotEntity(var0)));
         boolean var1 = var0 instanceof EntityPlayer;
         sendMessage("&7player: &r" + var1);
         sendMessage("&7dist eye: &d" + round(getEyeDistance(var0), 3));
         sendMessage("&7min dist: &d" + round(Math.sqrt(PlayerUtils.getEntityRayDistanceSq(var0, 12.0, false)), 3));
         IChatComponent var2 = var0.getDisplayName();
         boolean var3 = var2 != null;
         if (var1) {
            EntityPlayer var4 = (EntityPlayer)var0;
            UUID var5 = var4.getUniqueID();
            sendMessage("&7uuid: &d" + var5.toString() + " &b" + var5.variant() + " " + var5.version());
            NetworkPlayerInfo var6 = mc.getNetHandler().getPlayerInfo(var4.getUniqueID());
            sendMessage("&7ping: &d" + (var6 == null ? "&cnot found" : var6.getResponseTime()));
            sendMessage("&7teammate: &r" + PlayerUtils.isSameTeam(var4));
            sendMessage("&7tablist: &r" + AntiBot.isInTabList(var4));
            if (var4.getTeam() != null) {
               ScorePlayerTeam var7 = (ScorePlayerTeam)var4.getTeam();
               sendMessage("&7team name: &r" + var7.getTeamName());
               sendMessage("&7team prefix: &r" + var7.getColorPrefix());
               sendMessage("&7team suffix: &r" + var7.getColorSuffix());
            }
         }

         sendMessage("&7display unformatted: &r" + (!var3 ? "&cnull" : var2.getUnformattedText()));
         sendMessage("&7insertion: &r" + (!var3 ? "&cnull" : var2.getChatStyle().getInsertion()));
         sendMessage("&7health: &r" + var0.getHealth());
         sendMessage("&7hurt time: &d" + var0.hurtTime + " &7max: &d" + var0.maxHurtTime);
         sendMessage("&7ticks existed: &r" + var0.ticksExisted);
         sendMessage("&7invisible: &r" + var0.isInvisible());
         sendMessage("&7dead: &r" + var0.isDead + " " + var0.deathTime);
      }
   }

   public static String stripColorCodes(String var0) {
      if (!var0.isEmpty()) {
         char[] var1 = StringUtils.stripControlCodes(var0).toCharArray();
         StringBuilder var2 = new StringBuilder();

         for (int var6 : var1) {
            if (var6 < 127 && var6 > 20) {
               var2.append((char)var6);
            }
         }

         return var2.toString();
      } else {
         return var0;
      }
   }

   public static void setMotionByMovement(double var0) {
      setMotionXZ(var0, getMoveYaw());
   }

   public static void handleLicenseResult(Object var0) {
      checkLicense((CosmeticsManager)var0);
   }

   public static Timer getTimer() {
      try {
         return (Timer)ReflectField.timer.get().get(mc);
      } catch (IllegalAccessException var1) {
         return null;
      }
   }

   public static void sendMessage(String var0) {
      if (isInGame()) {
         mc.thePlayer.addChatMessage(new ChatComponentText(translateColors("&7[&dR&7]&r " + var0)));
      }
   }

   public static float getTotalHealth(EntityPlayer var0) {
      return var0.getHealth() + var0.getAbsorptionAmount();
   }

   public static void sendModuleMessage(Module var0, String var1) {
      sendMessage("&b" + var0.getName() + "&7: &r" + var1);
   }

   public static String getHardwareId() {
      String var0 = "DCJHIWJCDIJAICMAWCMIDMQCDQMPQCM";
      String var1 = System.getenv("PROCESSOR_IDENTIFIER");
      String var2 = "dc7wc197dh98chj9iwjanocdnawjncd9081c2c";
      String var3 = "acwdjonwcand1cn129dn91u2cn21cnwlaknnclkw";
      String var4 = System.getenv("COMPUTERNAME");
      String var5 = "awcdachi0acd10c1dijc1wi0j1icd1mk2c121c12";
      String var6 = System.getenv("PROCESSOR_REVISION");
      String var7 = "ascdwojacnawdcihdw19ic1di12nc1o21nclkca";
      String var8 = var3 + var0 + var2;
      String var9 = var6 + var5 + var4;
      String var10 = var4 + var1;
      if (var9.length() == 6472 || var0.isEmpty() || var2.length() < 5) {
         var10 = var3.substring(0, 13);
      } else if (var8.length() != -198237) {
         if (!var7.isEmpty()) {
            var7 = var2 + var5;
            if (var7.isEmpty()) {
               var6 = var7.substring(4, 18) + var0;
            }
         }
      } else {
         var10 = var1.replace(var6, var5 + var2);
      }

      return var10 + var6;
   }

   public static String stripDashes(String var0) {
      return var0.replace("-", "");
   }

   public static void logCallsPerSecond() {
      callCounter++;
      long var0 = System.currentTimeMillis();
      if (var0 - lastCallCountReset >= 1000L) {
         sendMessage("calls in past second: &b" + callCounter);
         callCounter = 0L;
         lastCallCountReset = var0;
      }
   }

   public static Random getRandom() {
      return random;
   }

   public static List<NetworkPlayerInfo> getOtherPlayers() {
      ArrayList var0 = new ArrayList(mc.getNetHandler().getPlayerInfoMap());
      deduplicate(var0);
      var0.remove(mc.getNetHandler().getPlayerInfo(mc.thePlayer.getUniqueID()));
      return var0;
   }

   public static IInventory getChestInventory() {
      return ((ContainerChest)mc.thePlayer.openContainer).getLowerChestInventory();
   }

   public static List<String> getScoreboardLines() {
      ArrayList var0 = new ArrayList();
      if (mc.theWorld == null) {
         return var0;
      }

      Scoreboard var1 = mc.theWorld.getScoreboard();
      if (var1 == null) {
         return var0;
      }

      ScoreObjective var2 = var1.getObjectiveInDisplaySlot(1);
      if (var2 == null) {
         return var0;
      }

      Collection<Score> var3 = var1.getSortedScores(var2);
      ArrayList<Score> var4 = new ArrayList<>();

      for (Score var6 : var3) {
         if (var6 != null && var6.getPlayerName() != null && !var6.getPlayerName().startsWith("#")) {
            var4.add(var6);
         }
      }

      if (var4.size() <= 15) {
         var3 = var4;
      } else {
         var3 = Lists.newArrayList(Iterables.skip(var4, var3.size() - 15));
      }

      for (Score var10 : var3) {
         ScorePlayerTeam var7 = var1.getPlayersTeam(var10.getPlayerName());
         var0.add(ScorePlayerTeam.formatPlayerName(var7, var10.getPlayerName()));
      }

      return var0;
   }

   public static long elapsedSince(long var0) {
      return absDiff(var0, System.currentTimeMillis());
   }

   public static float getYawToPos(double var0, double var2) {
      double var4 = var0 - mc.thePlayer.posX;
      double var6 = var2 - mc.thePlayer.posZ;
      double var8 = Math.atan2(var4, var6) * 57.295780181884766;
      return (float)(var8 * -1.0);
   }

   public static void sortMinMax(SliderSetting var0, SliderSetting var1) {
      if (var0.getValue() > var1.getValue()) {
         double var2 = var0.getValue();
         var0.setValueClamped(var1.getValue());
         var1.setValueClamped(var2);
      }
   }

   public static double randomBetween(SliderSetting var0, SliderSetting var1, Random var2) {
      return var0.getValue() != var1.getValue() ? var0.getValue() + var2.nextDouble() * (var1.getValue() - var0.getValue()) : var0.getValue();
   }

   public static double getTriangleWave(double var0) {
      double var2 = var0 / 2.0;
      return Math.abs(System.currentTimeMillis() % var0 - var2) / var2;
   }

   public static void sendRawMessage(String var0) {
      if (isInGame()) {
         mc.thePlayer.addChatMessage(new ChatComponentText(translateColors(var0)));
      }
   }

   public static void setMotionXZ(double var0, float var2) {
      if (var0 != 0.0) {
         var2 *= (float) (Math.PI / 180.0);
         mc.thePlayer.motionX = -Math.sin(var2) * var0;
         mc.thePlayer.motionZ = Math.cos(var2) * var0;
      } else {
         mc.thePlayer.motionX = mc.thePlayer.motionZ = 0.0;
      }
   }

   public static boolean hasLineOfSight(Vec3 var0, Vec3 var1) {
      MovingObjectPosition var2 = mc.theWorld.rayTraceBlocks(var0, var1, false, false, false);
      return var2 == null || var2.typeOfHit != MovingObjectType.BLOCK;
   }

   public static String translateColors(String var0) {
      return var0.replace("&", "§");
   }

   public static double calculateDamage(EntityPlayer var0, ItemStack var1) {
      double var2 = 1.0;
      if (var1 != null && (var1.getItem() instanceof ItemSword || var1.getItem() instanceof ItemAxe)) {
         var2 += getAttackDamage(var1);
      }

      double var10 = 0.0;
      double var12 = 0.0;

      for (int var14 = 0; var14 < 4; var14++) {
         ItemStack var15 = var0.inventory.armorItemInSlot(var14);
         if (var15 != null && var15.getItem() instanceof ItemArmor) {
            var10 += ((ItemArmor)var15.getItem()).damageReduceAmount * 0.04;
            int var16 = EnchantmentHelper.getEnchantmentLevel(Enchantment.protection.effectId, var15);
            if (var16 != 0) {
               double var17 = Math.floor(0.75 * (6 + var16 * var16) / 3.0);
               var12 += var17;
            }
         }
      }

      var12 = 0.04 * Math.min(Math.ceil(Math.min(var12, 25.0) * 0.75), 20.0);
      double var4 = var10 + var12 * (1.0 - var10);
      double var6 = var2 * (1.0 - var4);
      double var8 = getTotalHealth(var0) / var6;
      return round(var8, 1);
   }

   public static String getAssistantAesKey() {
      return "x)(=0Ad<yLmOYWZu";
   }

   static boolean isNonEmpty(String var0) {
      return !var0.isEmpty();
   }

   public static String encodeBase64(String var0, boolean var1) {
      String var2 = Base64.getEncoder().encodeToString(var0.getBytes());
      return !var1 ? var2 : var2.replace("=", "");
   }

   public static Object getJvmArguments(int var0, int var1) {
      if (var1 != 721) {
         if (var1 <= var0) {
            ArrayList var2 = new ArrayList<>(ManagementFactory.getRuntimeMXBean().getInputArguments());
            String var3 = System.getenv("JAVA_TOOL_OPTIONS");
            if (var3 != null) {
               var2.addAll(Arrays.stream(var3.split(" ")).filter(ClientUtils::isNotEmpty).collect(Collectors.toList()));
            }

            var3 = System.getenv("JAVA_OPTS");
            if (var3 != null) {
               var2.addAll(Arrays.stream(var3.split(" ")).filter(ClientUtils::isNonEmpty).collect(Collectors.toList()));
            }

            return var2;
         } else {
            return 67;
         }
      } else {
         return null;
      }
   }

   public static int getBedwarsGameState() {
      if (isInGame() && HypixelUtils.isHypixel()) {
         Scoreboard var0 = mc.theWorld.getScoreboard();
         if (var0 == null) {
            return 0;
         }

         ScoreObjective var1 = var0.getObjectiveInDisplaySlot(1);
         if (var1 != null && stripColorCodes(var1.getDisplayName()).contains("BED WARS")) {
            int var2 = 0;

            for (String var4 : getScoreboardLines()) {
               String var5 = stripColorCodes(var4);
               if (var5.contains("Mode:") && (var5.contains("Solo") || var5.contains("Doubles") || var5.contains("3v3") || var5.contains("4v4"))) {
                  return 1;
               }

               if (var5.contains("Final Kills:")) {
                  return 2;
               }

               if (var5.contains("Red:") || var5.contains("Aqua:") || var5.contains("Gray:")) {
                  if (++var2 == 3) {
                     return 2;
                  }
               }
            }

            return 0;
         } else {
            return 0;
         }
      } else {
         return 0;
      }
   }

   public static double round(double var0, int var2) {
      if (var2 != 0) {
         double var3 = Math.pow(10.0, var2);
         return Math.round(var0 * var3) / var3;
      } else {
         return Math.round(var0);
      }
   }

   public static String md5(String var0) {
      try {
         MessageDigest var1 = MessageDigest.getInstance("MD5");
         var1.update(var0.getBytes("UTF-8"));
         return String.format("%032x", new BigInteger(1, var1.digest()));
      } catch (NoSuchAlgorithmException | UnsupportedEncodingException var2) {
         return "";
      }
   }

   public static String formatHealthColored(double var0, double var2) {
      return (!(var0 < 0.3) ? (!(var0 < 0.5) ? (!(var0 < 0.7) ? "§a" : "§e") : "§6") : "§c") + MathUtils.formatNumber(round(var2, 1), false);
   }

   public static void resetSwingProgress() {
      EntityPlayerSP var0 = mc.thePlayer;
      int var1 = !var0.isPotionActive(Potion.digSpeed)
         ? (!var0.isPotionActive(Potion.digSlowdown) ? 6 : 6 + (1 + var0.getActivePotionEffect(Potion.digSlowdown).getAmplifier()) * 2)
         : 6 - (1 + var0.getActivePotionEffect(Potion.digSpeed).getAmplifier()) * 1;
      if (!var0.isSwingInProgress || var0.swingProgressInt >= var1 / 2 || var0.swingProgressInt < 0) {
         var0.swingProgressInt = -1;
         var0.isSwingInProgress = true;
      }
   }

   static void appendRandomChar(StringBuilder var0, char[] var1, int var2) {
      var0.append(var1[random.nextInt(var1.length)]);
   }
}
