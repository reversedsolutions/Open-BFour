package keystrokesmod.unnamed;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import keystrokesmod.module.Module;
import keystrokesmod.module.client.Assistant;
import keystrokesmod.module.client.CommandLine;
import keystrokesmod.module.client.Gui;
import keystrokesmod.module.client.Settings;
import keystrokesmod.module.combat.AimAssist;
import keystrokesmod.module.combat.AntiKnockback;
import keystrokesmod.module.combat.AutoClicker;
import keystrokesmod.module.combat.BurstClicker;
import keystrokesmod.module.combat.ClickAssist;
import keystrokesmod.module.combat.Hitbox;
import keystrokesmod.module.combat.JumpReset;
import keystrokesmod.module.combat.KillAura;
import keystrokesmod.module.combat.Reach;
import keystrokesmod.module.combat.Reduce;
import keystrokesmod.module.combat.RodAimbot;
import keystrokesmod.module.combat.TPAura;
import keystrokesmod.module.combat.Velocity;
import keystrokesmod.module.combat.WTap;
import keystrokesmod.module.fun.ExtraBobbing;
import keystrokesmod.module.fun.FlameTrail;
import keystrokesmod.module.fun.SlyPort;
import keystrokesmod.module.fun.Spin;
import keystrokesmod.module.minigames.AutoRequeue;
import keystrokesmod.module.minigames.AutoWho;
import keystrokesmod.module.minigames.BedWars;
import keystrokesmod.module.minigames.BridgeInfo;
import keystrokesmod.module.minigames.DuelsStats;
import keystrokesmod.module.minigames.MurderMystery;
import keystrokesmod.module.minigames.Quakecraft;
import keystrokesmod.module.minigames.SkyWars;
import keystrokesmod.module.minigames.SumoFences;
import keystrokesmod.module.minigames.WoolWars;
import keystrokesmod.module.movement.Bhop;
import keystrokesmod.module.movement.Boost;
import keystrokesmod.module.movement.Dolphin;
import keystrokesmod.module.movement.Fly;
import keystrokesmod.module.movement.InvMove;
import keystrokesmod.module.movement.KeepSprint;
import keystrokesmod.module.movement.LongJump;
import keystrokesmod.module.movement.NoSlow;
import keystrokesmod.module.movement.Speed;
import keystrokesmod.module.movement.Sprint;
import keystrokesmod.module.movement.StopMotion;
import keystrokesmod.module.movement.Teleport;
import keystrokesmod.module.movement.Timer;
import keystrokesmod.module.movement.VClip;
import keystrokesmod.module.other.AntiCheat;
import keystrokesmod.module.other.ChatBypass;
import keystrokesmod.module.other.FakeChat;
import keystrokesmod.module.other.LatencyAlerts;
import keystrokesmod.module.other.NameHider;
import keystrokesmod.module.other.VPNStatus;
import keystrokesmod.module.player.AntiAFK;
import keystrokesmod.module.player.AntiFireball;
import keystrokesmod.module.player.AutoJump;
import keystrokesmod.module.player.AutoPlace;
import keystrokesmod.module.player.AutoSwap;
import keystrokesmod.module.player.AutoTool;
import keystrokesmod.module.player.BedAura;
import keystrokesmod.module.player.Blink;
import keystrokesmod.module.player.DelayRemover;
import keystrokesmod.module.player.FakeLag;
import keystrokesmod.module.player.FastMine;
import keystrokesmod.module.player.FastPlace;
import keystrokesmod.module.player.Freecam;
import keystrokesmod.module.player.InvManager;
import keystrokesmod.module.player.NoFall;
import keystrokesmod.module.player.NoRotate;
import keystrokesmod.module.player.Safewalk;
import keystrokesmod.module.player.Scaffold;
import keystrokesmod.module.player.Tower;
import keystrokesmod.module.player.WaterBucket;
import keystrokesmod.module.profiles.Manager;
import keystrokesmod.module.render.AntiShuffle;
import keystrokesmod.module.render.BedESP;
import keystrokesmod.module.render.BreakProgress;
import keystrokesmod.module.render.Chams;
import keystrokesmod.module.render.ChestESP;
import keystrokesmod.module.render.ExtendCamera;
import keystrokesmod.module.render.HUD;
import keystrokesmod.module.render.Indicators;
import keystrokesmod.module.render.ItemESP;
import keystrokesmod.module.render.MobESP;
import keystrokesmod.module.render.Nametags;
import keystrokesmod.module.render.NoCameraClip;
import keystrokesmod.module.render.NoHurtCam;
import keystrokesmod.module.render.PlayerESP;
import keystrokesmod.module.render.Radar;
import keystrokesmod.module.render.Shaders;
import keystrokesmod.module.render.TargetHUD;
import keystrokesmod.module.render.Tracers;
import keystrokesmod.module.render.Trajectories;
import keystrokesmod.module.render.Xray;
import keystrokesmod.module.scripts.Manager_C0141;
import keystrokesmod.module.world.AntiBot;
import keystrokesmod.module.world.Weather;

public class ModuleManager {
   public static Module itemEsp;
   public static Module quakecraft;
   public static Module timer;
   public static Module assistant;
   public static Module autoRequeue;
   public static Module bedEsp;
   public static Module sprint;
   public static Module antiFireball;
   public static Module fastMine;
   public static HashMap<String, Module> moduleMap = new HashMap<>();
   public static Module woolWars;
   public static Module noSlow;
   public static Module test;
   public static Module reach;
   public static Module antiAfk;
   public static Module extendCamera;
   public static Module nameHider;
   public static Module antiBot;
   public static Module nametags;
   public static Module hud;
   public static Module scriptsManager;
   public static Module bedWars;
   public static Map<String, List<String>> modulesByCategory = new HashMap<>();
   public static Module hitbox;
   public static Module fakeLag;
   public static Module keepSprint;
   public static Module safewalk;
   public static List<Module> closetModules = new ArrayList<>();
   public static Module reduce;
   public static Module autoTool;
   public static Module velocity;
   public static Module autoPlace;
   public static Module scaffold;
   public static Module tower;
   public static Module bhop;
   public static Module gui;
   public static Module longJump;
   public static Module duelsStats;
   public static Module profileManager;
   public static Module antiKnockback;
   public static Module invMove;
   public static Module weather;
   public static List<Module> modules = new ArrayList<>();
   public static Module autoWho;
   public static Module delayRemover;
   public static Module autoClicker;
   public static Module bedAura;
   public static Module debugAc;
   public static Module antiShuffle;
   public static Module autoSwap;
   public static Module waterBucket;
   public static Module fly;
   public static Module noCameraClip;
   public static Module skyWars;
   public static List<Module> enabledModules = new ArrayList<>();
   public static Module targetHud;
   public static Module blink;
   public static Module invManager;
   public static Module killAura;
   public static Module fastPlace;
   public static Module dolphin;
   public static Module clickAssist;
   public static Module chatBypass;
   public static Module viewPackets;
   public static Module indicators;
   public static Module jumpReset;
   public static Module wTap;
   public static Module aimAssist;
   public static Module noFall;
   public static Module freecam;
   public static Module commandLine;
   public static Module antiCheat;
   public static Module rodAimbot;
   public static List<Module> pendingResetModules = new ArrayList<>();
   public static Module playerEsp;
   public static Module noRotate;
   public static Module latencyAlerts;
   public static Module vClip;

   public static void registerModule(Module var0) {
      modules.add(var0);
      moduleMap.put(var0.getName(), var0);
      List var1 = modulesByCategory.computeIfAbsent(var0.getCategory().name(), ModuleManager::createList);
      var1.add(var0.getName());
   }

   Module addClosetModule(Module var1) {
      closetModules.add(var1);
      return var1;
   }

   public static void unregisterModule(Module var0) {
      modules.remove(var0);
      moduleMap.remove(var0.getName());
      List var1 = modulesByCategory.get(var0.getCategory().name());
      if (var1 != null) {
         var1.remove(var0.getName());
      }
   }

   static List createList(String var0) {
      return new ArrayList<>();
   }

   public static Module getModuleByName(String var0) {
      Module var1 = moduleMap.get(var0);
      return var1 != null && !var1.hasProfile() ? var1 : null;
   }

   public List<Module> getModules() {
      return modules;
   }

   void enableAntiBot() {
      antiBot.enable();
   }

   public static boolean isEnabled(Module var0) {
      return var0 != null && var0.isEnabled();
   }

   public void registerModules() {
      if (KeystrokesMod.licenseTimestamp == 0L) {
         registerModule(this.addClosetModule(autoClicker = new AutoClicker()));
         registerModule(aimAssist = new AimAssist());
         registerModule(antiKnockback = new AntiKnockback());
         registerModule(new BurstClicker());
         registerModule(this.addClosetModule(clickAssist = new ClickAssist()));
         registerModule(this.addClosetModule(hitbox = new Hitbox()));
         registerModule(this.addClosetModule(jumpReset = new JumpReset()));
         registerModule(killAura = new KillAura());
         registerModule(this.addClosetModule(reach = new Reach()));
         registerModule(this.addClosetModule(reduce = new Reduce()));
         registerModule(rodAimbot = new RodAimbot());
         registerModule(new TPAura());
         registerModule(this.addClosetModule(velocity = new Velocity()));
         registerModule(this.addClosetModule(wTap = new WTap()));
         registerModule(bhop = new Bhop());
         registerModule(new Boost());
         registerModule(dolphin = new Dolphin());
         registerModule(fly = new Fly());
         registerModule(invMove = new InvMove());
         registerModule(keepSprint = new KeepSprint());
         registerModule(longJump = new LongJump());
         registerModule(noSlow = new NoSlow());
         registerModule(new Speed());
         registerModule(this.addClosetModule(sprint = new Sprint()));
         registerModule(new StopMotion());
         registerModule(new Teleport());
         registerModule(timer = new Timer());
         registerModule(vClip = new VClip());
         registerModule(antiAfk = new AntiAFK());
         registerModule(antiFireball = new AntiFireball());
         registerModule(new AutoJump());
         registerModule(autoPlace = new AutoPlace());
         registerModule(autoSwap = new AutoSwap());
         registerModule(this.addClosetModule(autoTool = new AutoTool()));
         registerModule(bedAura = new BedAura());
         registerModule(blink = new Blink());
         registerModule(this.addClosetModule(delayRemover = new DelayRemover()));
         registerModule(fakeLag = new FakeLag());
         registerModule(this.addClosetModule(fastMine = new FastMine()));
         registerModule(this.addClosetModule(fastPlace = new FastPlace()));
         registerModule(freecam = new Freecam());
         registerModule(invManager = new InvManager());
         registerModule(noFall = new NoFall());
         registerModule(this.addClosetModule(noRotate = new NoRotate()));
         registerModule(safewalk = new Safewalk());
         registerModule(scaffold = new Scaffold());
         registerModule(tower = new Tower());
         registerModule(waterBucket = new WaterBucket());
         registerModule(this.addClosetModule(antiBot = new AntiBot()));
         registerModule(this.addClosetModule(weather = new Weather()));
         registerModule(antiShuffle = new AntiShuffle());
         registerModule(bedEsp = new BedESP());
         registerModule(this.addClosetModule(new BreakProgress()));
         registerModule(new Chams());
         registerModule(new ChestESP());
         registerModule(extendCamera = new ExtendCamera());
         registerModule(indicators = new Indicators());
         registerModule(itemEsp = new ItemESP());
         registerModule(new MobESP());
         registerModule(nametags = new Nametags());
         registerModule(noCameraClip = new NoCameraClip());
         registerModule(new NoHurtCam());
         registerModule(playerEsp = new PlayerESP());
         registerModule(new Radar());
         registerModule(new Shaders());
         registerModule(targetHud = new TargetHUD());
         registerModule(new Tracers());
         registerModule(new Trajectories());
         registerModule(hud = new HUD());
         registerModule(new Xray());
         registerModule(this.addClosetModule(autoRequeue = new AutoRequeue()));
         registerModule(this.addClosetModule(autoWho = new AutoWho()));
         registerModule(this.addClosetModule(bedWars = new BedWars()));
         registerModule(new BridgeInfo());
         registerModule(duelsStats = new DuelsStats());
         registerModule(new MurderMystery());
         registerModule(this.addClosetModule(skyWars = new SkyWars()));
         registerModule(new SumoFences());
         registerModule(woolWars = new WoolWars());
         registerModule(quakecraft = new Quakecraft());
         registerModule(new ExtraBobbing());
         registerModule(new FlameTrail());
         registerModule(new SlyPort());
         registerModule(new Spin());
         registerModule(this.addClosetModule(antiCheat = new AntiCheat()));
         registerModule(this.addClosetModule(chatBypass = new ChatBypass()));
         registerModule(new FakeChat());
         registerModule(this.addClosetModule(latencyAlerts = new LatencyAlerts()));
         registerModule(nameHider = new NameHider());
         registerModule(new VPNStatus());
         registerModule(assistant = new Assistant());
         registerModule(commandLine = new CommandLine());
         registerModule(gui = new Gui());
         registerModule(new Settings());
         registerModule(profileManager = new Manager());
         registerModule(scriptsManager = new Manager_C0141());
         this.enableAntiBot();
      }
   }
}
