import com.google.gson.JsonObject;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.RenderTickEvent;

public class ModuleBedwarsOverlay extends ModuleBase {
   public static NumberSetting margin;
   public static int lineCount;
   public static NumberSetting marginTextX;
   public static int backgroundColor;
   public static HashMap<String, int[]> statsCache = new HashMap<>();
   public static StringSetting description;
   public static NumberSetting xPos;
   public static int infoTextColor;
   public static boolean active;
   public static double panelWidth;
   public static double panelHeight;
   public static NumberSetting yPos;
   public static HashMap<StatsType, Integer> columnPositions = new HashMap<>();
   public static NumberSetting marginTextY;
   public static boolean unusedFlag;
   public static double currentY;
   public static int headerColor;

   @SubscribeEvent
   public void onRenderTick(RenderTickEvent var1) {
      if (active) {
         if (mc.currentScreen == null) {
            if (mc.inGameHasFocus && !mc.gameSettings.showDebugInfo) {
               ScaledResolution var2 = new ScaledResolution(Minecraft.getMinecraft());
               FontRenderer var3 = Minecraft.getMinecraft().fontRendererObj;
               lineCount = 0;
               this.drawHeader(var2, var3);
               lineCount++;
               if (this.drawStatusMessage(var2, var3)) {
                  lineCount++;
               }

               for (NetworkPlayerInfo var5 : ClientUtils.getPlayerInfoList()) {
                  this.drawPlayerStats(var5, var3);
               }

               panelHeight = margin.getValue() * 2.0 + var3.FONT_HEIGHT * lineCount + marginTextY.getValue() * --lineCount;
               var3.drawString("", 0, 0, -1);
            }
         }
      }
   }

   void fetchPlayerStats(String var1) {
      this.loadPlayerStats(var1);
   }

   @Override
   public void onEnable() {
      super.onEnable();
      active = true;
   }

   @SubscribeEvent
   public void onChatReceived(ClientChatReceivedEvent var1) {
      if (NativeGameApi.isInGame() && MiscUtils.stripFormattingChars(var1.message.getUnformattedText()).startsWith("Sending you to")) {
         statsCache.clear();
      }
   }

   int colorForFinals(int var1) {
      if (var1 >= 50) {
         if (var1 >= 100) {
            if (var1 >= 150) {
               if (var1 >= 200) {
                  if (var1 >= 500) {
                     if (var1 >= 1000) {
                        if (var1 >= 5000) {
                           return var1 < 5000 ? -5635926 : -5635926;
                        } else {
                           return -5636096;
                        }
                     } else {
                        return -22016;
                     }
                  } else {
                     return -171;
                  }
               } else {
                  return -11141121;
               }
            } else {
               return -16733696;
            }
         } else {
            return -1;
         }
      } else {
         return -5592406;
      }
   }

   int colorForWlr(double var1) {
      if (!(var1 < 0.51)) {
         if (!(var1 < 1.01)) {
            if (!(var1 < 1.5)) {
               if (!(var1 < 2.0)) {
                  if (!(var1 < 4.0)) {
                     if (!(var1 < 8.0)) {
                        if (!(var1 < 15.0)) {
                           return !(var1 >= 15.0) ? -5635926 : -5635926;
                        } else {
                           return -5636096;
                        }
                     } else {
                        return -22016;
                     }
                  } else {
                     return -171;
                  }
               } else {
                  return -11141121;
               }
            } else {
               return -16733696;
            }
         } else {
            return -1;
         }
      } else {
         return -5592406;
      }
   }

   int colorForWins(int var1) {
      if (var1 >= 5) {
         if (var1 >= 10) {
            if (var1 >= 15) {
               if (var1 >= 20) {
                  if (var1 >= 30) {
                     if (var1 >= 50) {
                        if (var1 >= 100) {
                           return var1 < 100 ? -5635926 : -5635926;
                        } else {
                           return -5636096;
                        }
                     } else {
                        return -22016;
                     }
                  } else {
                     return -171;
                  }
               } else {
                  return -11141121;
               }
            } else {
               return -16733696;
            }
         } else {
            return -1;
         }
      } else {
         return -5592406;
      }
   }

   boolean drawStatusMessage(ScaledResolution var1, FontRenderer var2) {
      String var3 = "API key is not set!";
      String var4 = "No players in lobby!";
      if (!WebApiUtils.hypixelApiKey.isEmpty()) {
         if (ClientUtils.hasOtherPlayers()) {
            return false;
         }

         var2.drawString(var4, (int)(panelWidth + xPos.getValue() - panelWidth / 2.0 - var2.getStringWidth(var4) / 2), (int)currentY, infoTextColor);
         currentY = currentY + (var2.FONT_HEIGHT + marginTextY.getValue());
         return true;
      } else {
         var2.drawString(var3, (int)(panelWidth + xPos.getValue() - panelWidth / 2.0 - var2.getStringWidth(var3) / 2), (int)currentY, infoTextColor);
         currentY = currentY + (var2.FONT_HEIGHT + marginTextY.getValue());
         return true;
      }
   }

   public ModuleBedwarsOverlay() {
      super("Bedwars Overlay", ModuleCategory.minigames);
      this.addSetting(description = new StringSetting("B0MBIES moment"));
      panelHeight = 170.0;
      panelWidth = 300.0;
      this.addSetting(xPos = new NumberSetting("X", 4.0, 0.0, mc.displayWidth, 1.0));
      this.addSetting(yPos = new NumberSetting("Y", 4.0, 0.0, mc.displayHeight, 1.0));
      this.addSetting(margin = new NumberSetting("Margin", 4.0, 0.0, 100.0, 1.0));
      this.addSetting(marginTextX = new NumberSetting("Margin Text X", 21.0, 0.0, 100.0, 1.0));
      this.addSetting(marginTextY = new NumberSetting("Margin Text Y", 8.0, 0.0, 100.0, 1.0));
      headerColor = -80411;
      backgroundColor = -1875099839;
      infoTextColor = -65485;
   }

   int colorForBblr(double var1) {
      if (!(var1 < 0.31)) {
         if (!(var1 < 0.51)) {
            if (!(var1 < 1.0)) {
               if (!(var1 < 1.5)) {
                  if (!(var1 < 2.5)) {
                     if (!(var1 < 4.0)) {
                        if (!(var1 < 10.0)) {
                           return !(var1 >= 20.0) ? -5635926 : -5635926;
                        } else {
                           return -5636096;
                        }
                     } else {
                        return -22016;
                     }
                  } else {
                     return -171;
                  }
               } else {
                  return -11141121;
               }
            } else {
               return -16733696;
            }
         } else {
            return -1;
         }
      } else {
         return -5592406;
      }
   }

   public static int colorForLevel(int var0) {
      if (var0 >= 20) {
         if (var0 >= 50) {
            if (var0 >= 150) {
               if (var0 >= 200) {
                  if (var0 >= 400) {
                     if (var0 >= 500) {
                        if (var0 >= 1000) {
                           return var0 < 1000 ? -5635926 : -5635926;
                        } else {
                           return -5636096;
                        }
                     } else {
                        return -22016;
                     }
                  } else {
                     return -171;
                  }
               } else {
                  return -11141121;
               }
            } else {
               return -16733696;
            }
         } else {
            return -1;
         }
      } else {
         return -5592406;
      }
   }

   void drawHeader(ScaledResolution var1, FontRenderer var2) {
      Gui.drawRect((int)xPos.getValue(), (int)yPos.getValue(), (int)(panelWidth + xPos.getValue()), (int)(panelHeight + yPos.getValue()), backgroundColor);
      double var3 = margin.getValue() + xPos.getValue();
      currentY = margin.getValue() + yPos.getValue();

      for (StatsType var9 : StatsType.getValues()) {
         var2.drawString(var9 + "", (int)var3, (int)currentY, headerColor);
         columnPositions.put(var9, (int)var3);
         int var5 = var2.getStringWidth(var9 + "");
         var3 += var5 + marginTextX.getValue();
      }

      currentY = currentY + (marginTextY.getValue() + var2.FONT_HEIGHT);
      panelWidth = var3 + margin.getValue() - marginTextX.getValue() - xPos.getValue();
   }

   public static Object findUserCachePath() {
      Object var0 = findMinecraftDir();
      if (var0 != null) {
         Path var1 = Paths.get((String)var0, "usercache.json");
         if (Files.exists(var1) && Files.isReadable(var1)) {
            return var1;
         }
      }

      return null;
   }

   int colorForFkdr(double var1) {
      if (!(var1 < 0.31)) {
         if (!(var1 < 0.51)) {
            if (!(var1 < 1.0)) {
               if (!(var1 < 1.5)) {
                  if (!(var1 < 2.5)) {
                     if (!(var1 < 4.0)) {
                        if (!(var1 < 10.0)) {
                           return !(var1 >= 20.0) ? -5635926 : -5635926;
                        } else {
                           return -5636096;
                        }
                     } else {
                        return -22016;
                     }
                  } else {
                     return -171;
                  }
               } else {
                  return -11141121;
               }
            } else {
               return -16733696;
            }
         } else {
            return -1;
         }
      } else {
         return -5592406;
      }
   }

   void drawPlayerStats(NetworkPlayerInfo var1, FontRenderer var2) {
      String var3 = var1.getGameProfile().getName();
      String var4 = var1.getGameProfile().getId().toString();
      if (!WebApiUtils.hypixelApiKey.isEmpty()) {
         if (!statsCache.containsKey(var4)) {
            RavenClient.getExecutor().execute(() -> this.fetchPlayerStats(var4));
            statsCache.put(var4, new int[]{-16});
            return;
         }

         int[] var11 = statsCache.get(var4);
         if (var11.length == 1 && var11[0] == -16) {
            return;
         }

         double var5 = var11[4] == 0 ? var11[3] : MiscUtils.roundToDecimals((double)var11[3] / var11[4], 2);
         double var9 = var11[6] == 0 ? var11[5] : MiscUtils.roundToDecimals((double)var11[5] / var11[6], 2);
         double var7 = var11[8] == 0 ? var11[7] : MiscUtils.roundToDecimals((double)var11[7] / var11[8], 2);
         var2.drawString(var11[0] + "", columnPositions.get(StatsType.LEVEL), (int)currentY, colorForLevel(var11[0]));
         var2.drawString(var3, columnPositions.get(StatsType.PLAYER_NAME), (int)currentY, -1);
         if (var11[1] != 0) {
            var2.drawString("  +", columnPositions.get(StatsType.NICKED), (int)currentY, -5636096);
         } else {
            var2.drawString("  -", columnPositions.get(StatsType.NICKED), (int)currentY, -5592406);
         }

         var2.drawString(var11[2] + "", columnPositions.get(StatsType.WS), (int)currentY, this.colorForWins(var11[2]));
         var2.drawString(var5 + "", columnPositions.get(StatsType.BBBLR), (int)currentY, this.colorForBblr(var5));
         var2.drawString(var9 + "", columnPositions.get(StatsType.FKDR), (int)currentY, this.colorForFkdr(var9));
         var2.drawString(var7 + "", columnPositions.get(StatsType.WLR), (int)currentY, this.colorForWlr(var7));
         var2.drawString(var11[6] + "", columnPositions.get(StatsType.FINALS), (int)currentY, this.colorForFinals(var11[6]));
         var2.drawString(var11[7] + "", columnPositions.get(StatsType.WINS), (int)currentY, this.colorForFinals(var11[7]));
         currentY = currentY + (marginTextY.getValue() + var2.FONT_HEIGHT);
         lineCount++;
      } else {
         var2.drawString(var3, columnPositions.get(StatsType.PLAYER_NAME), (int)currentY, -16399395);
         currentY = currentY + (var2.FONT_HEIGHT + marginTextY.getValue());
         lineCount++;
      }
   }

   @Override
   public void onDisable() {
      super.onDisable();
      active = false;
   }

   void loadPlayerStats(String var1) {
      int[] var2 = new int[9];
      String var3 = WebApiUtils.httpGet("https://api.hypixel.net/player?key=" + WebApiUtils.hypixelApiKey + "&uuid=" + var1);
      if (!var3.isEmpty()) {
         if (var3.equals("{\"success\":true,\"player\":null}")) {
            var2[0] = -1;
            statsCache.put(var1, var2);
         }

         JsonObject var5;
         JsonObject var6;
         try {
            JsonObject var4 = MiscUtils.parseJsonObject(var3).getAsJsonObject("player");
            var5 = var4.getAsJsonObject("stats").getAsJsonObject("Bedwars");
            var6 = var4.getAsJsonObject("achievements");
         } catch (NullPointerException var8) {
            statsCache.put(var1, var2);
            return;
         }

         var2[0] = MiscUtils.getJsonInt(var6, "bedwars_level");
         var2[1] = var2[0] >= 0 ? 0 : -1;
         var2[2] = MiscUtils.getJsonInt(var5, "winstreak");
         var2[3] = MiscUtils.getJsonInt(var5, "beds_broken_bedwars");
         var2[4] = MiscUtils.getJsonInt(var5, "beds_lost_bedwars");
         var2[6] = MiscUtils.getJsonInt(var5, "final_deaths_bedwars");
         var2[5] = MiscUtils.getJsonInt(var5, "final_kills_bedwars");
         var2[7] = MiscUtils.getJsonInt(var5, "wins_bedwars");
         var2[8] = MiscUtils.getJsonInt(var5, "losses_bedwars");
         statsCache.put(var1, var2);
      }
   }

   public static Object findMinecraftDir() {
      NativeCommand.checkClientEnvironment();
      Path var0 = null;
      String var1 = System.getProperty("os.name").toLowerCase();
      if (!var1.contains("win")) {
         String var2 = System.getProperty("user.home");
         if (var2 != null) {
            if (!var1.contains("mac")) {
               if (var1.contains("nix") || var1.contains("nux")) {
                  var0 = Paths.get(var2, ".minecraft");
               }
            } else {
               var0 = Paths.get(var2, "Library", "Application Support", "minecraft");
            }
         }
      } else {
         String var3 = System.getenv("APPDATA");
         if (var3 != null) {
            var0 = Paths.get(var3, ".minecraft");
         }
      }

      return var0 != null && Files.exists(var0) && Files.isReadable(var0) ? var0.toString() : null;
   }

   int colorForThreat(String var1) {
      if (!var1.equalsIgnoreCase("very high")) {
         if (!var1.equalsIgnoreCase("high")) {
            if (!var1.equalsIgnoreCase("moderate")) {
               if (!var1.equalsIgnoreCase("LOW")) {
                  return !var1.equalsIgnoreCase("very low") ? -5592406 : -5592406;
               } else {
                  return -16733696;
               }
            } else {
               return -171;
            }
         } else {
            return -22016;
         }
      } else {
         return -5636096;
      }
   }
}
