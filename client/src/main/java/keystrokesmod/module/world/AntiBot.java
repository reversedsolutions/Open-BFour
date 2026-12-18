package keystrokesmod.module.world;

import java.awt.Color;
import java.util.HashMap;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.HypixelUtils;
import keystrokesmod.unnamed.KeystrokesMod;
import keystrokesmod.unnamed.ModuleManager;
import keystrokesmod.unnamed.RenderUtils;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.EntityGolem;
import net.minecraft.entity.monster.EntitySilverfish;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.event.HoverEvent;
import net.minecraft.event.HoverEvent.Action;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Team;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatStyle;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class AntiBot extends Module {
   public static ButtonSetting printWorldJoin;
   public static int watchdogEntityId;
   public static ButtonSetting tabList;
   public static SliderSetting delay;
   public static HashMap<EntityPlayer, Long> joinTimes = new HashMap<>();
   public static SliderSetting pitSpawn;
   public static ButtonSetting filterWatchdog;
   public static long lastWatchdogAlert;
   public static String[] watchdogMessages = new String[]{
      "&cWatchdog just arrived. Staff is watching you RIGHT NOW!",
      "&cYo, Watchdog bot just rolled up. You're totally screwed, bro.",
      "&cWatchdog boutta spin da block on you. It's wraps fam.",
      "&cOh no, Watchdog just showed up. Time to say goodbye :/",
      "&cWatchdog's here and it's not looking good. RIP :(",
      "&cOh snap, Watchdog's here. Looks like the ban screen's coming up >_<"
   };

   public static boolean isBot(Entity var0, boolean var1) {
      if (!(var0 instanceof EntityPlayer) || var0.isDead) {
         return true;
      }

      if (HypixelUtils.isFreecamOrBlinkEntity(var0)) {
         return true;
      }

      if (ModuleManager.isEnabled(ModuleManager.antiBot)) {
         EntityPlayer var2 = (EntityPlayer)var0;
         if (var1 && delay.isModified() && !joinTimes.isEmpty() && joinTimes.containsKey(var2)) {
            return true;
         }

         if (tabList.getValue() && !isInTabList(var2)) {
            return true;
         }

         if (!HypixelUtils.isHypixel()) {
            return false;
         }

         if (!var2.getName().isEmpty()) {
            if (var2.getHealth() != 20.0F && var2.getName().startsWith("§c")) {
               return true;
            }

            String var3 = var2.getDisplayName().getUnformattedText();
            if (var2.maxHurtTime == 0) {
               if (var2.getHealth() != 20.0F) {
                  if (var3.length() >= 3) {
                     if (var2.isInvisible() && var3.charAt(0) == 167 && var3.charAt(1) == 'c') {
                        return true;
                     }

                     if (var3.charAt(0) != 167) {
                        return true;
                     }
                  }
               } else {
                  int var4 = var3.length();
                  if (var3.charAt(0) != 167) {
                     if (var4 == 10) {
                        return true;
                     }

                     if (var4 >= 4 && var3.charAt(0) == 'c' && var3.charAt(1) == 'p' && var3.charAt(2) == '_') {
                        return true;
                     }
                  }

                  if (var4 == 12 && var2.isPlayerSleeping() && var3.charAt(0) == 167) {
                     return true;
                  }

                  if (var4 >= 7 && var3.charAt(2) == '[' && var3.charAt(3) == 'N' && var3.charAt(6) == ']') {
                     return true;
                  }

                  if (var2.getName().contains(" ")) {
                     return true;
                  }
               }
            }

            if (filterWatchdog.getValue() && var3.startsWith("§c")) {
               NetworkPlayerInfo var8 = mc.getNetHandler().getPlayerInfo(var2.getUniqueID());
               if (var8 != null) {
                  ScorePlayerTeam var5 = var8.getPlayerTeam();
                  if (var5 != null && var5.getTeamName().isEmpty()) {
                     long var6 = System.currentTimeMillis();
                     if (var2.getHeldItem() != null && ClientUtils.absDiff(lastWatchdogAlert, var6) >= 1000L) {
                        lastWatchdogAlert = var6;
                        if (watchdogEntityId == 0) {
                           ClientUtils.playDefaultPling();
                           ClientUtils.sendMessage(watchdogMessages[ClientUtils.getRandom().nextInt(watchdogMessages.length)]);
                        }

                        watchdogEntityId = var2.getEntityId();
                     }

                     return true;
                  }
               }
            }

            return false;
         } else {
            return true;
         }
      } else {
         return false;
      }
   }

   public AntiBot() {
      super("AntiBot", Category.world, 0);
      HashMap var1 = new HashMap();
      var1.put(0.0, "§cDisabled");
      this.addSetting(delay = new SliderSetting("Delay", " seconds", 0.0, 0.0, 10.0, 0.2, var1));
      HashMap var2 = new HashMap();
      var2.put(79.0, "§cDisabled");
      this.addSetting(pitSpawn = new SliderSetting("Pit spawn", " y", 79.0, 79.0, 140.0, 1.0, var2));
      this.addSetting(filterWatchdog = new ButtonSetting("Filter watchdog", true));
      this.addSetting(tabList = new ButtonSetting("Tab list", false));
      this.addSetting(printWorldJoin = new ButtonSetting("Print world join", false));
   }

   @SubscribeEvent
   public void onEntityJoinWorld(EntityJoinWorldEvent var1) {
      if (var1.entity != mc.thePlayer && var1.entity instanceof EntityPlayer) {
         EntityPlayer var2 = (EntityPlayer)var1.entity;
         if (delay.isModified()) {
            joinTimes.put(var2, System.currentTimeMillis());
         }

         if (printWorldJoin.getValue() || KeystrokesMod.debugMode) {
            printEntityInfo(var2, false);
         }
      }
   }

   public static boolean isInTabList(EntityPlayer var0) {
      return mc.getNetHandler().getPlayerInfo(var0.getUniqueID()) != null;
   }

   @Override
   public void onDisable() {
      joinTimes.clear();
      watchdogEntityId = 0;
   }

   @Override
   public void onUpdate() {
      if (!joinTimes.isEmpty()) {
         long var1 = System.currentTimeMillis();
         joinTimes.values().removeIf(entry -> isExpiredEntry(var1, entry));
      }
   }

   static void printEntityInfo(EntityPlayer var0, boolean var1) {
      String var2 = "&7Entity &b" + var0.getEntityId() + " &7joined: &r" + var0.getDisplayName().getUnformattedText() + (!var1 ? "" : " &7(&cwatchdog&7)");

      try {
         ChatComponentText var3 = new ChatComponentText(ClientUtils.translateColors("&7[&dR&7]&r " + var2));
         String var4 = "&ename: &r"
            + var0.getName()
            + "\n&edisplay name: &r"
            + var0.getDisplayName().getUnformattedText()
            + "\n&estripped: &r"
            + ClientUtils.stripColorCodes(var0.getDisplayName().getUnformattedText())
            + "\n&euuid: &7"
            + var0.getUniqueID()
            + "\n&ex: &7"
            + var0.posX
            + "\n&ey: &7"
            + var0.posY
            + "\n&ez: &7"
            + var0.posZ
            + "\n&eyaw: &7"
            + var0.rotationYaw
            + "\n&epitch: &7"
            + var0.rotationPitch
            + "\n&ehealth: &7"
            + var0.getHealth()
            + "\n&ehurt time: &7"
            + var0.hurtTime
            + "/"
            + var0.maxHurtTime
            + "\n&einvisible: &7"
            + var0.isInvisible()
            + "\n&eitem: &7"
            + (var0.getHeldItem() == null ? "null" : var0.getHeldItem().getDisplayName())
            + (!var1 ? "\n&ebot: &7" + isBot(var0, false) : "");
         Team var5 = var0.getTeam();
         if (var5 != null) {
            var4 = var4 + "\n&eteam: &7" + var5.getRegisteredName();
         } else {
            var4 = var4 + "\n&eteam: &7null";
         }

         if (!isInTabList(var0)) {
            var4 = var4 + "\ntablist: false";
         } else {
            var4 = var4 + "\n&etablist: &7true";
            NetworkPlayerInfo var6 = mc.getNetHandler().getPlayerInfo(var0.getUniqueID());
            if (var6 != null) {
               ScorePlayerTeam var7 = var6.getPlayerTeam();
               var4 = var4 + "\n&enetwork team: &7" + (var7 == null ? "null" : var7.getTeamName()) + "\n&eping: &7" + var6.getResponseTime();
            } else {
               var4 = var4 + "\n&enetwork info: &7null";
            }
         }

         ChatStyle var12 = new ChatStyle();
         var12.setChatHoverEvent(new HoverEvent(Action.SHOW_TEXT, new ChatComponentText(ClientUtils.translateColors(var4))));
         var3.setChatStyle(var12);
         mc.thePlayer.addChatMessage(var3);
      } catch (Exception var8) {
         ClientUtils.sendModuleMessage(ModuleManager.antiBot, var2 + " &7(&c" + var8.getClass().getSimpleName() + "&7)");
      }
   }

   static boolean isExpiredEntry(long var0, Long var2) {
      return var2.longValue() < var0 - delay.getValue() * 1000.0;
   }

   public static boolean isBotEntity(Entity var0) {
      return isBot(var0, true);
   }

   public static boolean isPitSpawnPlayer(EntityPlayer var0) {
      return ModuleManager.antiBot.isEnabled() && pitSpawn.isModified() && var0.posY >= pitSpawn.getValue();
   }

   public static boolean isGolemOrSilverfish(Entity var0) {
      return var0 instanceof EntityGolem || var0 instanceof EntitySilverfish;
   }

   public static void renderWatchdogEsp(float var0) {
      if (watchdogEntityId != 0) {
         Entity var1 = mc.theWorld.getEntityByID(watchdogEntityId);
         if (var1 == null) {
            if (KeystrokesMod.debugMode) {
               ClientUtils.sendDebugMessage(ModuleManager.antiBot, "&7watchdog bot id &b" + watchdogEntityId + " &7despawned");
            }

            watchdogEntityId = 0;
         } else {
            RenderUtils.drawEntityESP(var1, 2, Color.red.getRGB(), var0);
         }
      }
   }
}
