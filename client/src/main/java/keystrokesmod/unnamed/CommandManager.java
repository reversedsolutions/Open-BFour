package keystrokesmod.unnamed;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import keystrokesmod.Defaults;
import keystrokesmod.module.combat.Velocity;
import keystrokesmod.module.movement.Bhop;
import keystrokesmod.module.movement.Fly;
import keystrokesmod.module.movement.Speed;
import keystrokesmod.module.movement.Sprint;
import keystrokesmod.module.other.FakeChat;
import keystrokesmod.module.other.NameHider;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.BlockPos;
import org.lwjgl.opengl.GL11;

public class CommandManager implements Defaults {
   public static List<String> messages = new ArrayList<>();
   public static List<Integer> backgroundColors = Arrays.asList(
      new Color(170, 107, 148, 50).getRGB(), new Color(122, 158, 134, 50).getRGB(), new Color(16, 16, 16, 50).getRGB(), new Color(64, 114, 148, 50).getRGB()
   );
   public static int lastColorIndex = -1;
   public static int backgroundColor = 0;
   public static boolean welcomeShown = true;

   public static void addMessage(String var0, int var1) {
      if (var1 == 1 || var1 == 2) {
         messages.add("");
      }

      messages.add(var0);
      if (var1 == 2 || var1 == 3) {
         messages.add("");
      }

      while (messages.size() > 20) {
         messages.remove(0);
      }
   }

   public static void handleCommand(String var0) {
      if (!var0.isEmpty()) {
         String var1 = var0.toLowerCase();
         boolean var2 = var0.contains(" ");
         String[] var3 = !var2 ? new String[]{var1} : var0.split(" ");
         if (var3.length != 0) {
            if (!var1.startsWith("setkey")) {
               if (!var1.startsWith("nick")) {
                  if (!var1.startsWith("friend") && !var1.startsWith("f ")) {
                     if (!var1.startsWith("enemy") && !var1.startsWith("e ")) {
                        if (!var1.startsWith("cname")) {
                           if (!var1.startsWith("fakechat")) {
                              if (!var1.startsWith("sprint")) {
                                 if (!var1.equals("ping")) {
                                    if (!var1.startsWith("setspeed")) {
                                       executeCommand(var1, var2, var3);
                                    } else {
                                       if (!var2 || var3.length != 3) {
                                          addMessage("&cInvalid syntax.", 1);
                                          return;
                                       }

                                       double var10;
                                       try {
                                          var10 = Double.parseDouble(var3[2]);
                                       } catch (NumberFormatException var7) {
                                          addMessage("&cInvalid syntax.", 1);
                                          return;
                                       }

                                       if (var10 > 100.0 || var10 < 0.0) {
                                          addMessage("&cInvalid value. [0 - 100]", 1);
                                          return;
                                       }

                                       if (!var3[1].equalsIgnoreCase("fly")) {
                                          if (!var3[1].equalsIgnoreCase("bhop")) {
                                             if (!var3[1].equalsIgnoreCase("speed")) {
                                                addMessage("&cInvalid syntax.", 1);
                                                return;
                                             }

                                             Speed.speed.setValue(var10);
                                             addMessage("&aSet % speed to ".replace("%", "speed") + var10, 1);
                                          } else {
                                             Bhop.speed.setValue(var10);
                                             addMessage("&aSet % speed to ".replace("%", "bhop") + var10, 1);
                                          }
                                       } else {
                                          Fly.horizontalSpeed.setValue(var10);
                                          addMessage("&aSet % speed to ".replace("%", "fly") + var10, 1);
                                       }
                                    }
                                 } else {
                                    ChatPingChecker.startPingCheck();
                                 }
                              } else {
                                 if (!var2) {
                                    addMessage("&cInvalid syntax.", 1);
                                    return;
                                 }

                                 String var11 = var0.replaceFirst("sprint", "").substring(1).trim();
                                 if (var11.isEmpty()) {
                                    addMessage("&cInvalid message.", 1);
                                    return;
                                 }

                                 ProfileManager.markProfileDirty();
                                 Sprint.setHudText(var11);
                                 addMessage("&aSprint text updated!", 1);
                              }
                           } else {
                              if (!var2) {
                                 addMessage("&cInvalid syntax.", 1);
                                 return;
                              }

                              String var12 = var0.replaceFirst("fakechat", "").substring(1);
                              if (var12.isEmpty() || var12.equals("\\n")) {
                                 addMessage("&cInvalid message.", 1);
                                 return;
                              }

                              FakeChat.message = var12;
                              addMessage("&aMessage set!", 1);
                           }
                        } else {
                           if (!var2) {
                              addMessage("&cInvalid syntax.", 1);
                              return;
                           }

                           if (var3.length != 2) {
                              addMessage("&cInvalid syntax.", 1);
                              return;
                           }

                           NameHider.hiddenName = var3[1];
                           addMessage("&aName has been set to:", 1);
                           addMessage("\"" + NameHider.hiddenName + "\"", 0);
                        }
                     } else {
                        if (!var2 || var3.length != 2) {
                           addMessage("&cInvalid syntax.", 1);
                           return;
                        }

                        if (!var3[1].equalsIgnoreCase("reset")) {
                           String var9 = var3[1].toLowerCase();
                           if (!PlayerUtils.enemies.contains(var9)) {
                              PlayerUtils.enemies.add(var9);
                              addMessage("&aAdded enemy:", 1);
                           } else {
                              PlayerUtils.enemies.remove(var9);
                              addMessage("&aRemoved enemy:", 1);
                           }

                           addMessage("\"" + var3[1] + "\"", 0);
                        } else {
                           PlayerUtils.enemies.clear();
                           addMessage("&&aEnemies reset.", 1);
                        }
                     }
                  } else {
                     if (!var2 || var3.length != 2) {
                        addMessage("&cInvalid syntax.", 1);
                        return;
                     }

                     if (!var3[1].equalsIgnoreCase("reset")) {
                        String var8 = var3[1].toLowerCase();
                        if (!PlayerUtils.friends.contains(var8)) {
                           PlayerUtils.friends.add(var8);
                           addMessage("&aAdded friend:", 1);
                        } else {
                           PlayerUtils.friends.remove(var8);
                           addMessage("&aRemoved friend:", 1);
                        }

                        addMessage("\"" + var3[1] + "\"", 0);
                     } else {
                        PlayerUtils.friends.clear();
                        addMessage("&aFriends reset.", 1);
                     }
                  }
               } else {
                  if (!var2) {
                     addMessage("&cInvalid syntax.", 1);
                     return;
                  }

                  if (var3.length != 2) {
                     addMessage("&cInvalid syntax.", 1);
                     return;
                  }

                  if (!var3[1].equalsIgnoreCase("reset")) {
                     PlayerUtils.nickname = var3[1];
                     addMessage("&aNick has been set to:", 1);
                     addMessage("\"" + PlayerUtils.nickname + "\"", 0);
                  } else {
                     PlayerUtils.nickname = "";
                     addMessage("&aNick reset.", 1);
                  }
               }
            } else {
               if (!var2) {
                  addMessage("&cInvalid syntax.", 1);
                  return;
               }

               if (var3.length != 2) {
                  addMessage("&cInvalid syntax.", 1);
                  return;
               }

               addMessage("Setting...", 1);
               String var4 = var3[1];
               KeystrokesMod.getExecutorService().execute(() -> setApiKey(var4));
            }
         }
      }
   }

   public static void executeCommand(String var0, boolean var1, String[] var2) {
      if (!var0.startsWith("setvelocity")) {
         if (!var2[0].equalsIgnoreCase("profiles") && !var2[0].equalsIgnoreCase("p")) {
            if (!var0.startsWith("clear")) {
               if (var0.startsWith("help") || var0.startsWith("?")) {
                  addMessage("&eAvailable commands", 1);
                  addMessage("1 setkey [key]", 0);
                  addMessage("2 nick [name/reset]", 0);
                  addMessage("3 friend/enemy [name]", 0);
                  addMessage("4 ping", 0);
                  addMessage("&eProfiles (p)", 0);
                  addMessage("1 profiles", 0);
                  addMessage("2 profiles rename [profile]", 0);
                  addMessage("&eModule-specific", 0);
                  addMessage("1 cname [name]", 0);
                  addMessage("2 fakechat [text]", 0);
                  addMessage("3 setspeed [fly/bhop/speed] [value]", 0);
                  addMessage("4 setvelocity [h/v] [value]", 0);
                  addMessage("5 sprint [text]", 0);
               } else if (var0.equals("shoutout") || var0.equals("credits")) {
                  addMessage("&eshout out", 1);
                  addMessage("- charlie", 0);
                  addMessage("- pug", 0);
                  addMessage("- jc", 0);
                  addMessage("- alan", 0);
                  addMessage("- mic", 0);
                  addMessage("- syuto", 0);
               } else if (!var0.equals("bps")) {
                  if (!var0.equals("tcosm")) {
                     if (!var0.equals("debug")) {
                        if (!var0.equals("entities")) {
                           if (!var0.startsWith("coords")) {
                              addMessage("&cInvalid command." + " (" + (var0.length() <= 5 ? var0 : var0.substring(0, 5) + "...") + ")", 1);
                           } else {
                              ClientUtils.sendMessage("&7pX: &d" + mc.thePlayer.posX + " &7pY: &d" + mc.thePlayer.posY + " &7pZ: &d" + mc.thePlayer.posZ);
                              BlockPos var3 = mc.thePlayer.getPosition();
                              ClientUtils.sendMessage("&7bpX: &d" + var3.getX() + " &7bpY: &d" + var3.getY() + " &7bpZ: &d" + var3.getZ());
                              addMessage("Printed coordinates.", 1);
                           }
                        } else {
                           String var8 = "";
                           List var4 = ClientUtils.mc.theWorld.loadedEntityList;

                           for (int var5 = 0; var5 < var4.size(); var5++) {
                              Entity var6 = (Entity)var4.get(var5);
                              var8 = var8 + "&7" + var6.getClass().getSimpleName() + ":&r" + var6.getName();
                              if (var5 != var4.size() - 1) {
                                 var8 = var8 + ", ";
                              }
                           }

                           if (!var8.isEmpty()) {
                              ClientUtils.sendMessage(var8);
                           }

                           addMessage("Printed " + var4.size() + " entities.", 1);
                        }
                     } else {
                        KeystrokesMod.toggleDebugMode();
                        addMessage("Debug " + (!KeystrokesMod.debugMode ? "disabled" : "enabled"), 1);
                     }
                  } else {
                     KeystrokesMod.getCosmeticsManager().toggleCosmetics();
                     addMessage("Cosmetics " + (!KeystrokesMod.getCosmeticsManager().isCosmeticsEnabled() ? "disabled" : "enabled"), 1);
                  }
               } else {
                  KeystrokesMod.showBps = !KeystrokesMod.showBps;
                  addMessage("BPS " + (!KeystrokesMod.showBps ? "disabled" : "enabled"), 1);
               }
            } else {
               messages.clear();
            }
         } else if (var1) {
            if (var2.length != 3) {
               addMessage("&cInvalid syntax.", 1);
               return;
            }

            ProfileManager.handleProfileCommand(var2);
         } else {
            ProfileManager.listProfiles();
         }
      } else {
         if (!var1 || var2.length != 3) {
            addMessage("&cInvalid syntax.", 1);
            return;
         }

         double var9;
         try {
            var9 = Double.parseDouble(var2[2]);
         } catch (NumberFormatException var7) {
            addMessage("&cInvalid syntax.", 1);
            return;
         }

         if (var9 > 300.0 || var9 < -100.0) {
            addMessage("&cInvalid value. [-100 - 300]", 1);
            return;
         }

         if (!var2[1].equalsIgnoreCase("h")) {
            if (!var2[1].equalsIgnoreCase("v")) {
               addMessage("&cInvalid syntax.", 1);
               return;
            }

            Velocity.vertical.setValue(var9);
            addMessage("&aSet % velocity to ".replace("%", "v") + var9, 1);
         } else {
            Velocity.horizontal.setValue(var9);
            addMessage("&aSet % velocity to ".replace("%", "h") + var9, 1);
         }
      }
   }

   public static void resetPingCheck() {
      ChatPingChecker.resetPingState();
   }

   public static void renderCommandOutput(int var0, int var1, int var2, FontRenderer var3) {
      int var4 = var1 - 195;
      int var5 = var0 - 130;
      int var6 = var0 - 360;
      int var7 = 245;
      GL11.glEnable(3089);
      int var8 = var1 * var2;
      GL11.glScissor(0, mc.displayHeight - (var6 + var7) * var2, var8 - (var8 >= 2 ? 2 : 0), var7 * var2 - 2);
      RenderUtils.drawBackgroundRect(1000, 1000, backgroundColor);
      drawMessages(messages, var4, var5, var3);
      GL11.glDisable(3089);
   }

   public static void randomizeBackgroundColor() {
      int var0 = ClientUtils.getRandom().nextInt(backgroundColors.size());
      if (var0 == lastColorIndex) {
         var0 += var0 != backgroundColors.size() - 1 ? 1 : -(backgroundColors.size() - 1);
      }

      lastColorIndex = var0;
      backgroundColor = backgroundColors.get(var0);
   }

   static void drawMessages(List<String> var0, int var1, int var2, FontRenderer var3) {
      if (welcomeShown) {
         welcomeShown = false;
         addMessage("Welcome,", 0);
         addMessage("Use \"help\" for help.", 0);
      }

      if (!var0.isEmpty()) {
         for (int var4 = var0.size() - 1; var4 >= 0; var4--) {
            String var5 = (String)var0.get(var4);
            int var6 = -1;
            if (!var5.contains("&a")) {
               if (!var5.contains("&c")) {
                  if (var5.contains("&e")) {
                     var5 = var5.replace("&e", "");
                     var6 = Color.yellow.getRGB();
                  }
               } else {
                  var5 = var5.replace("&c", "");
                  var6 = Color.red.getRGB();
               }
            } else {
               var5 = var5.replace("&a", "");
               var6 = Color.green.getRGB();
            }

            var3.drawString(var5, var1, var2, var6);
            var2 -= var3.FONT_HEIGHT + 5;
         }
      }
   }

   static void setApiKey(String var0) {
      if (!HttpUtils.isValidApiKey(var0)) {
         addMessage("&cInvalid key.", 0);
      } else {
         HttpUtils.apiKey = var0;
         addMessage("&aSuccess!", 0);
         ClientConfigIO.saveApiConfig();
      }
   }
}
