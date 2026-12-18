import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import java.awt.Color;
import java.awt.Desktop;
import java.awt.Toolkit;
import java.awt.Desktop.Action;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.util.Timer;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;
import org.lwjgl.input.Mouse;

public class ClientUtils {
   public static boolean openUrl(String var0) {
      try {
         URL var1 = null;
         var1 = new URL(var0);
         return browseUri(var1.toURI());
      } catch (URISyntaxException | MalformedURLException var2) {
         var2.printStackTrace();
         return false;
      }
   }

   public static void swapValues(NumberSetting var0, NumberSetting var1) {
      if (var0.getValue() > var1.getValue()) {
         double var2 = var0.getValue();
         var0.setValue(var1.getValue());
         var1.setValue(var2);
      }
   }

   public static double randomSettingDouble(DoubleSliderSetting var0, Random var1) {
      return var0.getMinValue() != var0.getMaxValue() ? var0.getMinValue() + var1.nextDouble() * (var0.getMaxValue() - var0.getMinValue()) : var0.getMinValue();
   }

   public static boolean copyToClipboard(String var0) {
      try {
         StringSelection var1 = new StringSelection(var0);
         Clipboard var2 = Toolkit.getDefaultToolkit().getSystemClipboard();
         var2.setContents(var1, var1);
         return true;
      } catch (Exception var3) {
         var3.printStackTrace();
         return false;
      }
   }

   public static boolean isNoGuiOpen() {
      return Minecraft.getMinecraft().currentScreen == null;
   }

   public static int rainbowColor(int var0, int var1) {
      float var2 = 6428.0F;

      float var3;
      try {
         var3 = (float)(System.currentTimeMillis() % (int)var2) + (var1 - var0) / (var0 / var1);
      } catch (ArithmeticException var5) {
         var3 = (float)(System.currentTimeMillis() % (int)var2) + (var1 - var0) / (var0 / var1 + 1 + 1);
      }

      while (var3 > var2) {
         var3 -= var2;
      }

      var3 /= var2;
      if (var3 > 2.0F) {
         var3 = 2.0F - (var3 - 2.0F);
      }

      var3 += 2.0F;
      float var4 = (float)System.currentTimeMillis() % var2 + (var0 + var1) * 9;

      while (var4 > var2) {
         var4 -= var2;
      }

      var4 /= var2;
      if (var4 > 2.0F) {
         var4 = 2.0F - (var4 - 2.0F);
      }

      var4 += 2.0F;
      return Color.HSBtoRGB(var4 / (var4 - var1) + var4, 1.0F, 1.0F);
   }

   public static boolean isHypixel() {
      if (!NativeGameApi.isInGame()) {
         return false;
      }

      try {
         return !Minecraft.getMinecraft().isSingleplayer() && Minecraft.getMinecraft().getCurrentServerData().serverIP.toLowerCase().contains("hypixel.net");
      } catch (Exception var1) {
         var1.printStackTrace();
         return false;
      }
   }

   public static void resetTimerSpeed() {
      try {
         getTimer().timerSpeed = 1.0F;
      } catch (NullPointerException var1) {
      }
   }

   public static int getPing() {
      return Minecraft.getMinecraft().getNetHandler().getPlayerInfo(Minecraft.getMinecraft().thePlayer.getUniqueID()).getResponseTime();
   }

   public static boolean isLeftClickerActive() {
      ModuleBase var0 = RavenClient.moduleManager.getModuleByClass(ModuleLeftClicker.class);
      return var0 != null && var0.isEnabled() ? var0.isEnabled() && Mouse.isButtonDown(0) : false;
   }

   public static boolean browseUri(URI var0) {
      Desktop var1 = !Desktop.isDesktopSupported() ? null : Desktop.getDesktop();
      if (var1 != null && var1.isSupported(Action.BROWSE)) {
         try {
            var1.browse(var0);
            return true;
         } catch (Exception var3) {
            var3.printStackTrace();
         }
      }

      return false;
   }

   public static double randomBetweenSettings(NumberSetting var0, NumberSetting var1, Random var2) {
      return var0.getValue() != var1.getValue() ? var0.getValue() + var2.nextDouble() * (var1.getValue() - var0.getValue()) : var0.getValue();
   }

   public static boolean browseUrl(URL var0) {
      try {
         return browseUri(var0.toURI());
      } catch (URISyntaxException var2) {
         var2.printStackTrace();
         return false;
      }
   }

   public static void setMouseButtonState(int var0, boolean var1) {
      MouseEvent var2 = new MouseEvent();
      ObfuscationReflectionHelper.setPrivateValue(MouseEvent.class, var2, var0, new String[]{"button"});
      ObfuscationReflectionHelper.setPrivateValue(MouseEvent.class, var2, var1, new String[]{"buttonstate"});
      MinecraftForge.EVENT_BUS.post(var2);
      ByteBuffer var3 = (ByteBuffer)ObfuscationReflectionHelper.getPrivateValue(Mouse.class, null, new String[]{"buttons"});
      var3.put(var0, (byte)(!var1 ? 0 : (int)(-1538446024 ^ -1538446023)));
      ObfuscationReflectionHelper.setPrivateValue(Mouse.class, null, var3, new String[]{"buttons"});
   }

   public static List<NetworkPlayerInfo> getPlayerInfoList() {
      ArrayList<NetworkPlayerInfo> var0 = new ArrayList<>();
      ArrayList<NetworkPlayerInfo> var1 = new ArrayList<>();

      try {
         var0.addAll(Minecraft.getMinecraft().getNetHandler().getPlayerInfoMap());
      } catch (NullPointerException var4) {
         return var0;
      }

      for (NetworkPlayerInfo var3 : var0) {
         if (!var1.contains(var3)) {
            var1.add(var3);
         }
      }

      return var1;
   }

   public static Timer getTimer() {
      return (Timer)ObfuscationReflectionHelper.getPrivateValue(Minecraft.class, Minecraft.getMinecraft(), new String[]{"timer", "field_71428_T"});
   }

   public static List<String> getScoreboardLines() {
      ArrayList<String> var0 = new ArrayList<>();
      if (Minecraft.getMinecraft().theWorld == null) {
         return var0;
      }

      Scoreboard var1 = Minecraft.getMinecraft().theWorld.getScoreboard();
      if (var1 != null) {
         ScoreObjective var2 = var1.getObjectiveInDisplaySlot(1);
         if (var2 != null) {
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
         }
      }

      return var0;
   }

   public static int rainbowColorWithOffset(long var0, long... var2) {
      long var3 = System.currentTimeMillis() + (var2.length <= 0 ? 0L : var2[0]);
      return Color.getHSBColor((float)(var3 % (15000L / var0)) / (15000.0F / (float)var0), 1.0F, 1.0F).getRGB();
   }

   public static int rainbowHsbColor(int var0, int var1, float var2) {
      float var3 = (float)(System.currentTimeMillis() % (int)var2) + (var1 - var0) * 9;

      while (var3 > var2) {
         var3 -= var2;
      }

      var3 /= var2;
      if (var3 > 0.5) {
         var3 = 0.5F - (var3 - 0.5F);
      }

      var3 += 0.5F;
      return Color.HSBtoRGB(var3, 0.5F, 1.0F);
   }

   public static String formatColorCodes(String var0) {
      return var0.replace("&", "Â§");
   }

   public static int getRainbowColor(int var0, int var1) {
      return rainbowHsbColor(var0, var1, 2900.0F);
   }

   public static boolean hasOtherPlayers() {
      for (Entity var1 : Minecraft.getMinecraft().theWorld.getLoadedEntityList()) {
         if (var1 instanceof EntityPlayer) {
            return true;
         }
      }

      return false;
   }
}
