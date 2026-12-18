package keystrokesmod.unnamed;

import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import keystrokesmod.Defaults;
import keystrokesmod.enums.ReflectField;
import keystrokesmod.module.player.Blink;
import keystrokesmod.module.player.Freecam;
import net.minecraft.entity.Entity;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.util.BlockPos;
import net.minecraft.util.IChatComponent;

public class HypixelUtils implements Defaults {
   public static double hashPosition(double var0, double var2, double var4) {
      if (!(var2 < 1.0)) {
         var2 = Math.floor(var2);
      } else {
         var2 = 1.0;
      }

      return 0.0174 * Double.hashCode(var0) + 0.023 * Double.hashCode(var2) + 0.039 * Double.hashCode(var4);
   }

   public static List<String> getScoreboardLines() {
      if (mc.theWorld != null && mc.theWorld.getScoreboard() != null) {
         ScoreObjective var0 = mc.theWorld.getScoreboard().getObjectiveInDisplaySlot(1);
         if (var0 == null) {
            return null;
         }

         ArrayList<String> var1 = new ArrayList<>();
         ArrayList<Score> var2 = new ArrayList<>();
         Collection<Score> var3 = mc.theWorld.getScoreboard().getSortedScores(var0);

         for (Score var5 : var3) {
            if (var5 != null && var5.getPlayerName() != null && !var5.getPlayerName().startsWith("#")) {
               var2.add(var5);
            }
         }

         if (var2.size() <= 15) {
            var3 = var2;
         } else {
            var3 = Lists.newArrayList(Iterables.skip(var2, var3.size() - 15));
         }

         for (Score var9 : var3) {
            ScorePlayerTeam var6 = mc.theWorld.getScoreboard().getPlayersTeam(var9.getPlayerName());
            var1.add(ScorePlayerTeam.formatPlayerName(var6, var9.getPlayerName()));
         }

         var1.add(var0.getDisplayName());
         Collections.reverse(var1);
         return var1;
      } else {
         return null;
      }
   }

   public static int getDuelState() {
      if (ClientUtils.isInGame() && isHypixel()) {
         List<String> var0 = getScoreboardLines();
         if (var0 == null) {
            return 0;
         }

         for (String var2 : var0) {
            if (var2.length() > 20) {
               if (var2.contains("  §8L")) {
                  return 1;
               }

               if (var2.contains("You can chall")) {
                  return 1;
               }
            }
         }

         return 2;
      } else {
         return 0;
      }
   }

   public static String getTabHeader() {
      try {
         Object var0 = ReflectField.header.get().get(mc.ingameGUI.getTabList());
         if (var0 != null) {
            return ((IChatComponent)var0).getUnformattedText();
         }
      } catch (Exception var1) {
      }

      return "";
   }

   public static int getSkywarsState() {
      if (isHypixel()) {
         List<String> var0 = getScoreboardLines();
         if (var0 != null && var0.size() > 6 && ClientUtils.stripColorCodes((String)var0.get(0)).contains("SKYWARS")) {
            boolean var1 = false;

            for (String var3 : var0) {
               if (!var1 && var3.contains("Players:")) {
                  return 2;
               }

               if (!var3.contains("Players")) {
                  if (var1) {
                     return !var3.contains("Teams") ? 3 : 4;
                  }
               } else {
                  var1 = true;
               }
            }

            return 1;
         }
      }

      return 0;
   }

   public static double hashBlockPos(BlockPos var0) {
      return hashPosition(var0.getX(), var0.getY(), var0.getZ());
   }

   public static boolean isBedwars() {
      if (mc.theWorld.getScoreboard() != null && isHypixel()) {
         ScoreObjective var0 = mc.theWorld.getScoreboard().getObjectiveInDisplaySlot(1);
         if (var0 != null) {
            String var1 = var0.getDisplayName();
            return var1 != null && var1.length() == 21 && var1.charAt(4) == 'B';
         }
      }

      return false;
   }

   public static void removeInvalidEntities(HashSet<Entity> var0) {
      if (!var0.isEmpty()) {
         Iterator var1 = var0.iterator();

         while (var1.hasNext()) {
            if (!isEntityValid((Entity)var1.next())) {
               var1.remove();
            }
         }
      }
   }

   public static boolean isEntityValid(Entity var0) {
      return var0 != null && mc.theWorld.getEntityByID(var0.getEntityId()) != null;
   }

   public static boolean isHypixel() {
      if (!mc.isSingleplayer() && mc.getCurrentServerData() != null) {
         return !mc.getCurrentServerData().serverIP.toLowerCase().endsWith("hypixel.net") ? getTabHeader().toLowerCase().contains("hypixel.net") : true;
      } else {
         return false;
      }
   }

   public static boolean isFreecamOrBlinkEntity(Entity var0) {
      return var0 == Freecam.cameraEntity || var0 == Freecam.originalPositionEntity || var0 == Blink.initialPositionEntity;
   }
}
