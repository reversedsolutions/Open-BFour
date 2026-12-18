package keystrokesmod.unnamed;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import keystrokesmod.enums.GlslShader;
import keystrokesmod.enums.ReflectField;
import keystrokesmod.gui.ClickGui;
import keystrokesmod.gui.KeystrokesSettingsGui;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.client.Assistant;
import keystrokesmod.module.combat.KillAura;
import keystrokesmod.module.player.Scaffold;
import keystrokesmod.module.render.Nametags;
import keystrokesmod.module.render.PlayerESP;
import keystrokesmod.module.world.AntiBot;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.fml.common.LoadController;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.ClientTickEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.Phase;
import net.minecraftforge.fml.common.gameevent.TickEvent.RenderTickEvent;
import sun.misc.Unsafe;

@Mod(modid = "keystrokesmod", name = "KeystrokesMod", version = "KMV5", acceptedMinecraftVersions = "[1.8.9]")
public class KeystrokesMod {
   public static KeystrokesSettings keystrokesSettings;
   public static CosmeticsManager cosmeticsManager;
   public static int usernameWidth = -1;
   public static String tamperReason = "";
   public static String documentationUrl = "";
   public static String tamperReport = "/awdcjknciodad";
   public static String authValue2 = "";
   public static ClientContext moduleRegistry;
   public static String userId = "";
   public static boolean keystrokesGuiRequested;
   public static boolean debugMode;
   public static long licenseTimestamp;
   public static ExecutorService executorService = Executors.newCachedThreadPool();
   public static Minecraft mc = Minecraft.getMinecraft();
   public static String obfuscatedStringA = "b)spV)Az~-DbhjN^";
   public static String authValue1 = "";
   public static String username = "";
   public static String licenseKey = "";
   public static StatusOverlay debugOverlay;
   public static String integrityToken = "";
   public static boolean showBps;
   public static String authUrlTemplate = "";
   public static String obfuscatedStringB = "Ojm3grC0>ZE{<..p";
   public static String authToken = "IZ1JU`h9ju?PU=u3";
   public static KeystrokesOverlay keystrokesRenderer;
   public static String obfuscatedStringC = "UPfI7tNu5x;bACQy";

   @SubscribeEvent
   public void onClientTick(ClientTickEvent var1) {
      if (var1.phase == Phase.END && ClientUtils.isInGame()) {
         if (ClientUtils.firstRun) {
            ClientUtils.firstRun = false;
            // Offline build: deterministic successful license state.
            licenseTimestamp = 536281577L;
            integrityToken = "gG708!m-s:ks<t&*Vr+";
            ScriptManager.loadScripts();
         }

         boolean var2 = false;

         for (Module var4 : moduleRegistry.getModuleManager().getModules()) {
            if (var4.getCategory() != Category.profiles) {
               if (mc.currentScreen == null) {
                  var4.handleKeybind();
               } else if (mc.currentScreen instanceof ClickGui) {
                  var4.onSettingsChanged();
               }

               if (var4.isEnabled()) {
                  var4.onUpdate();
               }
            } else if (!var2 && mc.currentScreen == null && var4.handleKeybind()) {
               var2 = true;
            }
         }

         if (ClientUtils.soundQueued) {
            ClientUtils.soundQueued = false;
            mc.thePlayer.playSound(ClientUtils.soundName, ClientUtils.soundVolumePitch[0], ClientUtils.soundVolumePitch[1]);
         }

         if (keystrokesGuiRequested) {
            keystrokesGuiRequested = false;
            mc.displayGuiScreen(new KeystrokesSettingsGui());
         }

         if (mc.thePlayer.ticksExisted % 40 == 0 && HypixelUtils.isHypixel()) {
            NetworkPlayerInfo var7 = mc.getNetHandler().getPlayerInfo(mc.thePlayer.getUniqueID());
            if (var7 == null) {
               PlayerUtils.nickname = "";
            } else {
               String var10 = var7.getGameProfile().getName();
               PlayerUtils.nickname = !var10.equals(mc.thePlayer.getName()) ? var10 : "";
            }
         }
      }
   }

   public static KeystrokesOverlay getKeystrokesRenderer() {
      return keystrokesRenderer;
   }

   @SubscribeEvent
   public void onRenderTick(RenderTickEvent var1) {
      if (var1.phase != Phase.START) {
         if (!ClientUtils.isInGame()) {
            return;
         }

         Assistant.renderThinkingIndicator();
         KillAura.renderTargetHud();
         Scaffold.renderBlockCount();
         if (showBps && PlayerUtils.canRenderHud()) {
            mc.fontRendererObj.drawString(ClientUtils.getEntityBps(mc.thePlayer, 2) + "bps", 20.0F, 20.0F, -1, true);
         }
      } else {
         ShaderProgram.disableEffects();
      }
   }

   public static long getAuthStatus() {
      return ClientUtils.checkLicense(cosmeticsManager);
   }

   public static KeystrokesSettings getKeystrokesSettings() {
      return keystrokesSettings;
   }

   public static void registerListener(Object var0) {
      if (Loader.instance().activeModContainer() == null) {
         try {
            LoadController var1 = (LoadController)ReflectField.modController.get().get(Loader.instance());
            ReflectField.activeContainer.get().set(var1, Loader.instance().getMinecraftModContainer());
         } catch (IllegalAccessException var2) {
         }
      }

      MinecraftForge.EVENT_BUS.register(var0);
   }

   public static void toggleDebugMode() {
   }

   public static void resetDisabledModules() {
      RenderUtils.updateScaledResolution();
      if (!ModuleManager.pendingResetModules.isEmpty()) {
         for (Module var1 : ModuleManager.pendingResetModules) {
            var1.onPostDisable();
         }

         ModuleManager.pendingResetModules.clear();
      }
   }

   public static void openKeystrokesGui() {
      keystrokesGuiRequested = true;
   }

   public static ExecutorService getExecutorService() {
      return executorService;
   }

   @SubscribeEvent
   public void onRenderWorldLast(RenderWorldLastEvent var1) {
      if (ClientUtils.isInGame()) {
         boolean var2 = ModuleManager.isEnabled(ModuleManager.playerEsp);
         boolean var3 = ModuleManager.isEnabled(ModuleManager.nametags);
         if (var2 || var3) {
            EntityPlayer var4 = null;

            for (EntityPlayer var6 : mc.theWorld.playerEntities) {
               if (var6 != mc.thePlayer) {
                  if (var2 && RenderUtils.shouldRenderEntity(var6, PlayerESP.showInvis)) {
                     PlayerESP.renderEntityEsp(var6, var1.partialTicks);
                  }

                  if (var3 && RenderUtils.shouldRenderEntity(var6, Nametags.showInvis)) {
                     Nametags.renderNametag(var6, var1.partialTicks);
                  }
               } else {
                  var4 = var6;
               }
            }

            if (var4 != null && mc.gameSettings.thirdPersonView != 0 && !var4.isPlayerSleeping()) {
               if (var2 && PlayerESP.renderSelf.getValue()) {
                  PlayerESP.renderEntityEsp(var4, var1.partialTicks);
               }

               if (var3 && Nametags.renderSelf.getValue()) {
                  Nametags.renderNametag(var4, var1.partialTicks);
               }
            }
         }

         AntiBot.renderWatchdogEsp(var1.partialTicks);
         Scaffold.renderPlacedBlocks();
      }
   }

   @SubscribeEvent
   public void onEntityJoinWorld(EntityJoinWorldEvent var1) {
      if (var1.entity == mc.thePlayer) {
         PlayerUtils.worldJoinTime = System.currentTimeMillis();
         PacketUtils.resetState();
      }
   }

   public void initialize(String var1, String var2, String var3, String var4, String var5) {
      Runtime.getRuntime().addShutdownHook(new Thread(executorService::shutdown));
      if (tamperReport.endsWith("nciodad")) {
         obfuscatedStringC = obfuscatedStringC + "Nto9%kA1BU:OTnQ#".length() + "Qk#Z{KQR.ZP{>VB#ssbRH+)5z>YaR+{P";
         if (authToken.isEmpty()) {
            tamperReport = tamperReport + "??awdcbhjui";
         }

         licenseKey = var1;
         if (licenseKey == null || licenseKey.length() != 10) {
            licenseKey = "offlineKey";
         }
         authUrlTemplate = var2 == null ? "" : var2;
         ScriptManager.classpath = var3;
         ScriptManager.scriptBaseClass = var4;
         ScriptManager.scriptHookClass = var5;
         if (!integrityToken.isEmpty()) {
            tamperReport = tamperReport + "??knjdcewjn";
         }

         if (!"g6mJNny#}ol^Pf+Hfw{gobAdgHxDPP-A".isEmpty()) {
            obfuscatedStringA = obfuscatedStringC.replace("A{{JqvAozFSJl{wP", "adwcjndn192h931y283cacwdcadwad1");
         }

         moduleRegistry = new ClientContext();
         ClientCommandHandler.instance.registerCommand(new KeystrokesCommand());
         (cosmeticsManager = new CosmeticsManager()).init();
         registerListener(this);
         registerListener(new MouseClickTracker());
         if (!ClientUtils.firstRun) {
            tamperReport = tamperReport + "??djkkmdwkm";
         }

         registerListener(new KeystrokesOverlay());
         registerListener(cosmeticsManager.getJoinListener());
         if (!tamperReason.isEmpty()) {
            tamperReport = tamperReport + "??jkdacwjiw";
         }

         MathHelper.initRenderTables();
         ReflectionManager.init();
         GlslShader.getValues();
         RenderUtils.updateScaledResolution();
         moduleRegistry.getModuleManager().registerModules();
         ClientContext.clickGui = new ClickGui();
         keystrokesRenderer = new KeystrokesOverlay();
         obfuscatedStringB = obfuscatedStringB + "g6mJNny#}ol^Pf+Hfw{gobAdgHxDPP-A".substring(6);
         ClientConfigIO.loadKeystrokesConfig();
         ClientConfigIO.loadConfig();
         SessionCache.updateSessionCache();
         runAuthCheck();
      } else {
         boolean var6 = true;

         while (var6) {
         }
      }
   }

   static void runAuthCheck() {
      getAuthStatus();
      if (!integrityToken.contains("gG708!m-s:ks")) {
         integrityToken = integrityToken + "gG708!m-s:ks";
      }
   }

   public static CosmeticsManager getCosmeticsManager() {
      return cosmeticsManager;
   }
}
