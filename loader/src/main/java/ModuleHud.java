import java.util.ArrayList;
import java.util.List;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.Phase;
import net.minecraftforge.fml.common.gameevent.TickEvent.RenderTickEvent;

public class ModuleHud extends ModuleBase {
   public static HudCorner hudCorner;
   public static int hudX = 5;
   public static BooleanSetting editPosition;
   public static StringSetting modeDescription;
   public static NumberSetting modeValue;
   public static BooleanSetting alphabeticalSort;
   public static boolean unusedFlag;
   public static int hudY = 70;
   public static BooleanSetting dropShadow;

   public static int getHudX() {
      return hudX;
   }

   @Override
   public void onSettingClick(BooleanSetting var1) {
      if (var1 != editPosition) {
         if (var1 == alphabeticalSort) {
            RavenClient.moduleManager.sortModules();
         }
      } else {
         editPosition.disable();
         mc.displayGuiScreen(new HudPositionScreen());
      }
   }

   public ModuleHud() {
      super("HUD", ModuleCategory.render);
      this.addSetting(editPosition = new BooleanSetting("Edit position", false));
      this.addSetting(dropShadow = new BooleanSetting("Drop shadow", true));
      this.addSetting(alphabeticalSort = new BooleanSetting("Alphabetical sort", false));
      this.addSetting(modeValue = new NumberSetting("Value: ", 1.0, 1.0, 5.0, 1.0));
      this.addSetting(modeDescription = new StringSetting("Mode: RAVEN"));
      unusedFlag = false;
   }

   public static void setHudY(int var0) {
      hudY = var0;
   }

   static int getHudYForEditor() {
      return hudY;
   }

   @SubscribeEvent
   public void onRenderTick(RenderTickEvent var1) {
      if (var1.phase == Phase.END && NativeGameApi.isInGame()) {
         if (mc.currentScreen != null || mc.gameSettings.showDebugInfo) {
            return;
         }

         int var2 = 2;
         int var3 = hudY;
         int var4 = 0;
         if (!alphabeticalSort.isEnabled()) {
            if (hudCorner == HudCorner.UPLEFT || hudCorner == HudCorner.UPRIGHT) {
               RavenClient.moduleManager.sortByWidthDescending();
            } else if (hudCorner == HudCorner.DOWNLEFT || hudCorner == HudCorner.DOWNRIGHT) {
               RavenClient.moduleManager.sortByWidthAscending();
            }
         }

         List<ModuleBase> var5 = new ArrayList<>(RavenClient.moduleManager.getModules());
         if (var5.isEmpty()) {
            return;
         }

         int var6 = RavenClient.moduleManager.getMaxEnabledWidth(mc.fontRendererObj);
         int var7 = RavenClient.moduleManager.getEnabledModulesHeight(mc.fontRendererObj, var2);
         if (hudX < 0) {
            hudX = var2;
         }

         if (hudY < 0) {
            hudY = var2;
         }

         if (hudX + var6 > mc.displayWidth / 2) {
            hudX = mc.displayWidth / 2 - var6 - var2;
         }

         if (hudY + var7 > mc.displayHeight / 2) {
            hudY = mc.displayHeight / 2 - var7;
         }

         for (ModuleBase var9 : var5) {
            if (var9.isEnabled() && var9 != this) {
               if (hudCorner != HudCorner.DOWNRIGHT && hudCorner != HudCorner.UPRIGHT) {
                  if (HudMode.getValues()[(int)modeValue.getValue() - 1] != HudMode.RAVEN) {
                     if (HudMode.getValues()[(int)modeValue.getValue() - 1] != HudMode.RAVEN2) {
                        if (HudMode.getValues()[(int)modeValue.getValue() - 1] != HudMode.ASTOLFO) {
                           if (HudMode.getValues()[(int)modeValue.getValue() - 1] != HudMode.ASTOLFO2) {
                              if (HudMode.getValues()[(int)modeValue.getValue() - 1] == HudMode.ASTOLFO3) {
                                 mc.fontRendererObj.drawString(var9.getName(), hudX, var3, ClientUtils.getRainbowColor(10, var4), dropShadow.isEnabled());
                                 var3 += mc.fontRendererObj.FONT_HEIGHT + var2;
                                 var4 -= 10;
                              }
                           } else {
                              mc.fontRendererObj.drawString(var9.getName(), hudX, var3, ClientUtils.getRainbowColor(10, var4), dropShadow.isEnabled());
                              var3 += mc.fontRendererObj.FONT_HEIGHT + var2;
                              var4 -= 120;
                           }
                        } else {
                           mc.fontRendererObj.drawString(var9.getName(), hudX, var3, ClientUtils.getRainbowColor(10, 14), dropShadow.isEnabled());
                           var3 += mc.fontRendererObj.FONT_HEIGHT + var2;
                           var4 -= 120;
                        }
                     } else {
                        mc.fontRendererObj.drawString(var9.getName(), hudX, var3, ClientUtils.rainbowColorWithOffset(2L, var4), dropShadow.isEnabled());
                        var3 += mc.fontRendererObj.FONT_HEIGHT + var2;
                        var4 -= 10;
                     }
                  } else {
                     mc.fontRendererObj.drawString(var9.getName(), hudX, var3, ClientUtils.rainbowColorWithOffset(2L, var4), dropShadow.isEnabled());
                     var3 += mc.fontRendererObj.FONT_HEIGHT + var2;
                     var4 -= 120;
                  }
               } else if (HudMode.getValues()[(int)modeValue.getValue() - 1] != HudMode.RAVEN) {
                  if (HudMode.getValues()[(int)modeValue.getValue() - 1] != HudMode.RAVEN2) {
                     if (HudMode.getValues()[(int)modeValue.getValue() - 1] != HudMode.ASTOLFO) {
                        if (HudMode.getValues()[(int)modeValue.getValue() - 1] != HudMode.ASTOLFO2) {
                           if (HudMode.getValues()[(int)modeValue.getValue() - 1] == HudMode.ASTOLFO3) {
                              mc.fontRendererObj
                                 .drawString(
                                    var9.getName(),
                                    (float)hudX + (var6 - mc.fontRendererObj.getStringWidth(var9.getName())),
                                    var3,
                                    ClientUtils.getRainbowColor(10, var4),
                                    dropShadow.isEnabled()
                                 );
                              var3 += mc.fontRendererObj.FONT_HEIGHT + var2;
                              var4 -= 10;
                           }
                        } else {
                           mc.fontRendererObj
                              .drawString(
                                 var9.getName(),
                                 (float)hudX + (var6 - mc.fontRendererObj.getStringWidth(var9.getName())),
                                 var3,
                                 ClientUtils.getRainbowColor(10, var4),
                                 dropShadow.isEnabled()
                              );
                           var3 += mc.fontRendererObj.FONT_HEIGHT + var2;
                           var4 -= 120;
                        }
                     } else {
                        mc.fontRendererObj
                           .drawString(
                              var9.getName(),
                              (float)hudX + (var6 - mc.fontRendererObj.getStringWidth(var9.getName())),
                              var3,
                              ClientUtils.getRainbowColor(10, 14),
                              dropShadow.isEnabled()
                           );
                        var3 += mc.fontRendererObj.FONT_HEIGHT + var2;
                        var4 -= 120;
                     }
                  } else {
                     mc.fontRendererObj
                        .drawString(
                           var9.getName(),
                           (float)hudX + (var6 - mc.fontRendererObj.getStringWidth(var9.getName())),
                           var3,
                           ClientUtils.rainbowColorWithOffset(2L, var4),
                           dropShadow.isEnabled()
                        );
                     var3 += mc.fontRendererObj.FONT_HEIGHT + var2;
                     var4 -= 10;
                  }
               } else {
                  mc.fontRendererObj
                     .drawString(
                        var9.getName(),
                        (float)hudX + (var6 - mc.fontRendererObj.getStringWidth(var9.getName())),
                        var3,
                        ClientUtils.rainbowColorWithOffset(2L, var4),
                        dropShadow.isEnabled()
                     );
                  var3 += mc.fontRendererObj.FONT_HEIGHT + var2;
                  var4 -= 120;
               }
            }
         }
      }
   }

   @Override
   public void onEnable() {
      RavenClient.moduleManager.sortModules();
   }

   @Override
   public void refreshSettings() {
      modeDescription.setValue("Mode: " + HudMode.getValues()[(int)modeValue.getValue() - 1]);
   }

   public static void setHudX(int var0) {
      hudX = var0;
   }

   public static int getHudY() {
      return hudY;
   }

   static int getHudXForEditor() {
      return hudX;
   }

   static int setHudYForEditor(int var0) {
      hudY = var0;
      return var0;
   }

   static int setHudXForEditor(int var0) {
      hudX = var0;
      return var0;
   }
}
