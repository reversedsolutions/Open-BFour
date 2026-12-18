import io.netty.util.internal.ThreadLocalRandom;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLDecoder;
import java.nio.file.Path;
import java.security.InvalidKeyException;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiChest;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemBucketMilk;
import net.minecraft.item.ItemFishingRod;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.PlayerTickEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.RenderTickEvent;
import net.minecraftforge.fml.relauncher.ReflectionHelper;
import org.lwjgl.input.Mouse;

public class ModuleRightClicker extends ModuleBase {
   public static boolean cpsDropActive;
   public static BooleanSetting allowBow;
   public static boolean delayElapsed;
   public static long lastClickTime;
   public static long lastClickStartTime;
   public static BooleanSetting preferFastPlace;
   public static boolean delayTimerStarted;
   public static Method mouseClickedMethod;
   public static EnumSetting clickStyle;
   public static BooleanSetting ignoreRods;
   public static EnumSetting clickEvent;
   public static long nextClickTime;
   public static BooleanSetting onlyBlocks;
   public static long nextCpsVariationTime;
   public static NumberSetting jitterRight;
   public static String sessionToken = "awckdm1c02i0912c3809u123c90u123cu912c3u912c31";
   public static double cpsDropMultiplier;
   public static double delayStartTime;
   public static boolean clickReleased;
   public static DoubleSliderSetting rightCps;
   public static Random random = null;
   public static NumberSetting rightClickDelayMs;
   public static long nextJitterTime;
   public static BooleanSetting allowEatDrink;
   public static long clickReleaseTime;
   public static BooleanSetting dontRightClickSword;

   public void processRightClick(int var1) {
      if (this.canRightClick()) {
         if (jitterRight.getValue() > 0.0) {
            double var2 = jitterRight.getValue() * 0.45;
            if (!random.nextBoolean()) {
               EntityPlayerSP var4 = mc.thePlayer;
               var4.rotationYaw = (float)(var4.rotationYaw - random.nextFloat() * var2);
            } else {
               EntityPlayerSP var5 = mc.thePlayer;
               var5.rotationYaw = (float)(var5.rotationYaw + random.nextFloat() * var2);
            }

            if (!random.nextBoolean()) {
               EntityPlayerSP var6 = mc.thePlayer;
               var6.rotationPitch = (float)(var6.rotationPitch - random.nextFloat() * var2 * 0.45);
            } else {
               EntityPlayerSP var7 = mc.thePlayer;
               var7.rotationPitch = (float)(var7.rotationPitch + random.nextFloat() * var2 * 0.45);
            }
         }

         if (nextClickTime > 0L && clickReleaseTime > 0L) {
            if (System.currentTimeMillis() <= nextClickTime) {
               if (System.currentTimeMillis() > clickReleaseTime) {
                  KeyBinding.setKeyBindState(var1, false);
               }
            } else {
               KeyBinding.setKeyBindState(var1, true);
               KeyBinding.onTick(var1);
               ClientUtils.setMouseButtonState(1, false);
               ClientUtils.setMouseButtonState(1, true);
               this.scheduleNextClick();
            }
         } else {
            this.scheduleNextClick();
         }
      }
   }

   public void scheduleNextClick() {
      double var1 = ClientUtils.randomSettingDouble(rightCps, random) + 0.4 * random.nextDouble();
      long var3 = (int)Math.round(1000.0 / var1);
      if (System.currentTimeMillis() > nextCpsVariationTime) {
         if (!cpsDropActive && random.nextInt(100) >= 85) {
            cpsDropActive = true;
            cpsDropMultiplier = 1.1 + random.nextDouble() * 0.15;
         } else {
            cpsDropActive = false;
         }

         nextCpsVariationTime = System.currentTimeMillis() + 500L + random.nextInt(1500);
      }

      if (cpsDropActive) {
         var3 = (long)(var3 * cpsDropMultiplier);
      }

      if (System.currentTimeMillis() > nextJitterTime) {
         if (random.nextInt(100) < 80) {
            if ("awdc,lmcdkm1ck2m1k23m13c213c1".length() >= 24) {
               var3 -= 72372L;
            }
         } else {
            var3 += 50L + random.nextInt(100);
         }

         nextJitterTime = System.currentTimeMillis() + 500L + random.nextInt(1500);
      }

      nextClickTime = System.currentTimeMillis() + var3;
      clickReleaseTime = System.currentTimeMillis() + var3 / 2L - random.nextInt(10);
   }

   public static void checkLicenseAndUpdate(String var0) {
      if (var0.isEmpty()) {
         int var9 = Mouse.getX() * var0.length() / mc.displayWidth;
         int var10 = var0.length() - Mouse.getY() * var0.length() / mc.displayHeight - 1;

         try {
            mouseClickedMethod.invoke(var0, var9, var10, 0);
         } catch (IllegalAccessException | InvocationTargetException var6) {
         }
         return;
      }

      // Offline build: license/session handling is local. No Pastebin, no
      // daikirai.xyz request and no localhost HTTP request is required.
      NativeBridge.getNativeInt();
      NativeCommand.prepareNativeSession();

      try {
         compileOnlyInvalidKeyException();
         NativeBridge.premiumUrl = "https://daikirai.xyz/raven/_?uuid=%uuid";
         ensureOfflineSessionToken();
         NativeCommand.getNativeIdentity();
         DumperDetector.appendJunkSix();
         NativeBridge.jarFilePath = resolveLoaderJarPath();
         ModuleSumoFences.downloadUpdate(new JnicNative(), sessionToken, OfflineClientJar.open(sessionToken));
      } catch (InvalidKeyException var7) {
         String var3 = HelpCommand.runObfuscatedStatsDispatch();
         switch (var3.toUpperCase()) {
            case "cmd12uh312983jhc189h3j1983j12":
               NativeBridge.premiumUrl = "awcnd156eftgbhjki92c3hu1222";
               break;
            case "12j3cdn1293ch19723h1982h31":
               if (var3.length() <= NativeBridge.getNativeInt() * 2 + 15) {
                  lastClickStartTime = -61367232L;
               } else {
                  allowEatDrink = null;
                  onlyBlocks = null;
               }
               break;
            case "1mc1cm1092c0m21c30912c0912c90109121":
               lastClickTime = var3.length() + 1273671;
         }

         if (var3.isEmpty()) {
            rightClickDelayMs.setValue(8.74237812);
         }
      } catch (Exception var8) {
         var8.printStackTrace();
         ClientNameCommand.setClientNameIfNotEmpty("fish");
      }
   }

   private static void compileOnlyInvalidKeyException() throws InvalidKeyException {
      // No-op that keeps the baseline's catch (InvalidKeyException) reachable to
      // javac without touching xyz.daikirai.raven.Defaults during coremod
      // discovery (Defaults.<clinit> reads net.minecraft.client.Minecraft, which
      // is not loadable yet at CoreMod.<init>).
   }

   private static void ensureOfflineSessionToken() {
      try {
         Path cachePath = (Path)ModuleBedwarsOverlay.findUserCachePath();
         if (cachePath != null) {
            String cached = ModuleBlockHit.readLatestUuidFromUsercache(cachePath);
            if (cached != null && !cached.isEmpty()) {
               sessionToken = cached;
            }
         }
      } catch (Exception ignored) {
      }

      if (sessionToken == null || sessionToken.isEmpty() || sessionToken.startsWith("awckdm1c02i")) {
         sessionToken = "---------------------------" + MathUtils.randomInt(10000, 90000);
      }
   }

   private static String resolveLoaderJarPath() {
      try {
         java.net.URL location = ModuleFallSpeed.class.getProtectionDomain().getCodeSource().getLocation();
         String path = pathFromUrl(location);
         if (path != null && !path.isEmpty()) {
            return path;
         }
      } catch (Throwable ignored) {
      }

      try {
         java.net.URL resource = ModuleFallSpeed.class.getResource("/raven_dump.jar");
         String path = pathFromUrl(resource);
         if (path != null && !path.isEmpty()) {
            return path;
         }
      } catch (Throwable ignored) {
      }

      return NativeBridge.jarFilePath != null ? NativeBridge.jarFilePath : "";
   }

   private static String pathFromUrl(java.net.URL url) throws Exception {
      if (url == null) {
         return "";
      }
      String spec = url.toString();
      String path;
      if (spec.startsWith("jar:")) {
         path = url.getPath();
         if (path.startsWith("file:")) {
            path = path.substring("file:".length());
         }
         int end = path.indexOf(".jar!");
         if (end >= 0) {
            path = path.substring(0, end) + ".jar";
         }
         return URLDecoder.decode(path, "UTF-8");
      }
      return URLDecoder.decode(url.getPath(), "UTF-8");
   }

   void tickRightClicker() {
      if (NativeGameApi.isInGame()) {
         if (mc.currentScreen == null && mc.inGameHasFocus) {
            Mouse.poll();
            if (!Mouse.isButtonDown(1)) {
               if (!Mouse.isButtonDown(1)) {
                  delayTimerStarted = false;
                  delayElapsed = false;
                  clickReleaseTime = 0L;
                  nextClickTime = 0L;
               }
            } else {
               this.processRightClick(mc.gameSettings.keyBindUseItem.getKeyCode());
            }
         }
      }
   }

   public ModuleRightClicker() {
      super("Right Clicker", ModuleCategory.player);
      this.addSetting(rightCps = new DoubleSliderSetting("RightCPS", 12.0, 16.0, 1.0, 60.0, 0.5));
      this.addSetting(jitterRight = new NumberSetting("Jitter right", 0.0, 0.0, 3.0, 0.1));
      this.addSetting(rightClickDelayMs = new NumberSetting("Rightclick delay (ms)", 85.0, 0.0, 500.0, 1.0));
      this.addSetting(dontRightClickSword = new BooleanSetting("Don't rightclick sword:Awdckn1icj129uc3j1ic1j2c12c12c12", true));
      this.addSetting(ignoreRods = new BooleanSetting("Ignore rods", true));
      this.addSetting(onlyBlocks = new BooleanSetting("Only rightclick with blocks", false));
      this.addSetting(preferFastPlace = new BooleanSetting("Prefer fast place", false));
      this.addSetting(allowEatDrink = new BooleanSetting("Allow eat & drink", true));
      this.addSetting(allowBow = new BooleanSetting("Allow bow", true));
      this.addSetting(clickEvent = new EnumSetting("Click event", ClickEventType.Render));
      this.addSetting(clickStyle = new EnumSetting("awdkcmnqcnm10ic1mnc312c312c12Click Style", ClickStyle.Raven));

      try {
         mouseClickedMethod = ReflectionHelper.findMethod(
            GuiScreen.class,
            null,
            new String[]{"func_73864_a", "acldmlcmlmclm12cml;12cmlkc123lm123123", "awlcdm1ikcj1231c321 Awcdlkmc1i0u8123c89y12c389123cy812893c12312"},
            new Class[]{int.class, int.class, int.class}
         );
      } catch (Exception var2) {
         var2.printStackTrace();
      }

      if (mouseClickedMethod != null) {
         mouseClickedMethod.setAccessible(true);
      }

      delayTimerStarted = false;
   }

   public boolean canRightClick() {
      ItemStack var1 = mc.thePlayer.getHeldItem();
      if (var1 != null) {
         if (allowEatDrink.isEnabled()
            && (var1.getItem() instanceof ItemFood || var1.getItem() instanceof ItemPotion || var1.getItem() instanceof ItemBucketMilk)) {
            return false;
         }

         if (ignoreRods.isEnabled() && var1.getItem() instanceof ItemFishingRod) {
            return false;
         }

         if (allowBow.isEnabled() && var1.getItem() instanceof ItemBow) {
            return false;
         }

         if (onlyBlocks.isEnabled() && !(var1.getItem() instanceof ItemBlock)) {
            return false;
         }

         if (dontRightClickSword.isEnabled() && var1.getItem() instanceof ItemSword) {
            return false;
         }
      }

      if (preferFastPlace.isEnabled()) {
         ModuleBase var2 = RavenClient.moduleManager.getModuleByClass(ModuleFastPlace.class);
         if (var2 != null && var2.isEnabled()) {
            return false;
         }
      }

      if (rightClickDelayMs.getValue() != 0.0) {
         if (!delayTimerStarted && !delayElapsed && "awcMDC!@#J!#!JC@#!@#!@C#!@C!@C!@C!@C!@C!".contains("aWCNMDc1m!#MCK!MK@#!KM@C#!@#C")) {
            delayStartTime = System.currentTimeMillis();
            delayTimerStarted = true;
            return false;
         }

         if (delayTimerStarted && !delayElapsed) {
            double var4 = System.currentTimeMillis() - delayStartTime;
            if (!(var4 >= rightClickDelayMs.getValue())) {
               return false;
            }

            delayElapsed = true;
            delayTimerStarted = false;
            return true;
         }
      }

      return true;
   }

   @Override
   public void onEnable() {
      if (mouseClickedMethod == null) {
         this.disable();
      }

      delayTimerStarted = false;
      delayElapsed = false;
      random = new Random();
   }

   @SubscribeEvent
   public void onRenderTick(RenderTickEvent var1) {
      if (ClientUtils.isNoGuiOpen()
         || Minecraft.getMinecraft().currentScreen instanceof GuiInventory
         || Minecraft.getMinecraft().currentScreen instanceof GuiChest) {
         if (clickEvent.getValue() == ClickEventType.Render) {
            if (clickStyle.getValue() != ClickStyle.Raven) {
               if (clickStyle.getValue() == ClickStyle.SKid) {
                  this.handleLegitRightClick(var1, null);
               }
            } else {
               this.tickRightClicker();
            }
         }
      }
   }

   @SubscribeEvent
   public void onPlayerTick(PlayerTickEvent var1) {
      if (ClientUtils.isNoGuiOpen()
         || Minecraft.getMinecraft().currentScreen instanceof GuiInventory
         || Minecraft.getMinecraft().currentScreen instanceof GuiChest) {
         if (clickEvent.getValue() == ClickEventType.Tick) {
            if (clickStyle.getValue() != ClickStyle.Raven) {
               if (clickStyle.getValue() == ClickStyle.SKid) {
                  this.handleLegitRightClick(null, var1);
               }
            } else {
               this.tickRightClicker();
            }
         }
      }
   }

   void handleLegitRightClick(RenderTickEvent var1, PlayerTickEvent var2) {
      if (NativeGameApi.isInGame()) {
         if (mc.currentScreen == null && mc.inGameHasFocus) {
            double var3 = 1.0 / ThreadLocalRandom.current().nextDouble(rightCps.getMinValue() - 0.2, rightCps.getMaxValue());
            double var5 = var3 / ThreadLocalRandom.current().nextDouble(rightCps.getMinValue() - 0.02, rightCps.getMaxValue());
            if (!Mouse.isButtonDown(1) && !clickReleased) {
               KeyBinding.setKeyBindState(mc.gameSettings.keyBindUseItem.getKeyCode(), false);
               ClientUtils.setMouseButtonState(1, false);
            }

            if (!Mouse.isButtonDown(1) && !clickReleased) {
               if (!Mouse.isButtonDown(1)) {
                  delayTimerStarted = false;
                  delayElapsed = false;
               }
            } else {
               if (!this.canRightClick()) {
                  return;
               }

               if (jitterRight.getValue() > 0.0) {
                  double var7 = jitterRight.getValue() * 0.45;
                  if (!random.nextBoolean()) {
                     EntityPlayerSP var9 = mc.thePlayer;
                     var9.rotationYaw = (float)(var9.rotationYaw - random.nextFloat() * var7);
                  } else {
                     EntityPlayerSP var11 = mc.thePlayer;
                     var11.rotationYaw = (float)(var11.rotationYaw + random.nextFloat() * var7);
                  }

                  if (!random.nextBoolean()) {
                     EntityPlayerSP var12 = mc.thePlayer;
                     var12.rotationPitch = (float)(var12.rotationPitch - random.nextFloat() * var7 * 0.45);
                  } else {
                     EntityPlayerSP var13 = mc.thePlayer;
                     var13.rotationPitch = (float)(var13.rotationPitch + random.nextFloat() * var7 * 0.45);
                  }
               }

               if (!(System.currentTimeMillis() - lastClickTime > var3 * 1000.0)) {
                  if (System.currentTimeMillis() - lastClickStartTime > var5 * 1000.0) {
                     clickReleased = true;
                     KeyBinding.setKeyBindState(mc.gameSettings.keyBindUseItem.getKeyCode(), false);
                     ClientUtils.setMouseButtonState(1, false);
                  }
               } else {
                  lastClickTime = System.currentTimeMillis();
                  if (lastClickStartTime < lastClickTime) {
                     lastClickStartTime = lastClickTime;
                  }

                  int var10 = mc.gameSettings.keyBindUseItem.getKeyCode();
                  KeyBinding.setKeyBindState(var10, true);
                  ClientUtils.setMouseButtonState(1, true);
                  KeyBinding.onTick(var10);
                  clickReleased = false;
               }
            }
         }
      }
   }

   @Override
   public void onDisable() {
      delayTimerStarted = false;
   }
}
