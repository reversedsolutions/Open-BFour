package keystrokesmod.module.render;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import keystrokesmod.enums.ClientTheme;
import keystrokesmod.enums.HudOutlineMode;
import keystrokesmod.gui.HudPositionGui;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.client.Settings;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.module.setting.TextSetting;
import keystrokesmod.unnamed.ModuleManager;
import keystrokesmod.unnamed.PlayerUtils;
import keystrokesmod.unnamed.RenderHelper;
import keystrokesmod.unnamed.RenderUtils;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.Phase;
import net.minecraftforge.fml.common.gameevent.TickEvent.RenderTickEvent;

public class HUD extends Module {
   public static ButtonSetting alphabeticalSort;
   public static SliderSetting outline;
   public static ClientTheme themeColor = ClientTheme.RAINBOW;
   public static ButtonSetting drawBackground;
   public static int posX = 5;
   public static ButtonSetting removeRenderModules;
   public static SliderSetting theme;
   public static ButtonSetting editPosition;
   public static ButtonSetting alignRight;
   public static ButtonSetting lowercase;
   public static TextSetting description;
   public static ButtonSetting removeClosetModules;
   public static int posY = 70;
   public static HudOutlineMode outlineMode = HudOutlineMode.None;
   public static ButtonSetting removeScripts;
   public static ButtonSetting showModuleInfo;

   @SubscribeEvent
   public void onRenderTick(RenderTickEvent var1) {
      if (var1.phase == Phase.END && PlayerUtils.canRenderHud()) {
         renderModuleList();
      }
   }

   public HUD() {
      super("HUD", Category.render, 0);
      this.addSetting(description = new TextSetting("Right click bind to hide modules."));
      this.addSetting(theme = new SliderSetting("Theme", ClientTheme.displayNames, themeColor.ordinal()));
      this.addSetting(outline = new SliderSetting("Outline", HudOutlineMode.cachedValues, Enum::name, outlineMode.ordinal()));
      this.addSetting(editPosition = new ButtonSetting("Edit position"));
      this.addSetting(alignRight = new ButtonSetting("Align right", false));
      this.addSetting(alphabeticalSort = new ButtonSetting("Alphabetical sort", false));
      this.addSetting(drawBackground = new ButtonSetting("Draw background", false));
      this.addSetting(lowercase = new ButtonSetting("Lowercase", false));
      this.addSetting(removeClosetModules = new ButtonSetting("Remove closet modules", false));
      this.addSetting(removeRenderModules = new ButtonSetting("Remove render modules", false));
      this.addSetting(removeScripts = new ButtonSetting("Remove scripts", false));
      this.addSetting(showModuleInfo = new ButtonSetting("Show module info", true));
   }

   @Override
   public void onSettingToggle(ButtonSetting var1) {
      if (var1 != editPosition) {
         if (var1 == alphabeticalSort || var1 == showModuleInfo) {
            sortModules();
         }
      } else {
         mc.displayGuiScreen(new HudPositionGui());
      }
   }

   public static void renderModuleList() {
      int var0 = posY;
      int var1 = 1;
      int var2 = 0;
      double var3 = 0.0;
      ArrayList var5 = new ArrayList<>(ModuleManager.enabledModules);
      Iterator var6 = var5.iterator();

      while (var6.hasNext()) {
         Module var7 = (Module)var6.next();
         if (var7.isHidden() || var7 == ModuleManager.hud || var7 == ModuleManager.commandLine) {
            var6.remove();
         } else if (removeClosetModules.getValue() && var7.isClosetModule()) {
            var6.remove();
         } else if (removeRenderModules.getValue() && var7.getCategory() == Category.render) {
            var6.remove();
         } else if (removeScripts.getValue() && var7.hasScript()) {
            var6.remove();
         } else if (var7 == ModuleManager.velocity && ModuleManager.isEnabled(ModuleManager.antiKnockback)) {
            var6.remove();
         }
      }

      GlStateManager.pushMatrix();

      for (int var14 = 0; var14 < var5.size(); var14++) {
         Module var15 = (Module)var5.get(var14);
         int var8 = themeColor.getRGB(var3);
         if (themeColor != ClientTheme.RAINBOW) {
            var3 -= Settings.offset.getValue();
         } else {
            var3 -= 120.0;
         }

         String var9 = !showModuleInfo.getValue() ? var15.getName() : var15.getDisplayName();
         if (lowercase.getValue()) {
            var9 = var9.toLowerCase();
         }

         int var10 = posX;
         int var11 = mc.fontRendererObj.getStringWidth(var9);
         if (alignRight.getValue()) {
            var10 -= var11;
         }

         if (drawBackground.getValue()) {
            float var12 = var10 - 1;
            float var13 = var10 + var11;
            if (outlineMode != HudOutlineMode.Right) {
               if (outlineMode != HudOutlineMode.Left) {
                  if (outlineMode == HudOutlineMode.Full) {
                     var13 += 0.5F;
                     var12 -= 0.5F;
                  }
               } else {
                  var12 -= 0.5F;
               }
            } else {
               var13 += 0.5F;
            }

            RenderHelper.drawRect(var12, var0 + mc.fontRendererObj.FONT_HEIGHT, var13, var0 - var1, RenderUtils.lightBackgroundColor);
         }

         if (outline.isModified()) {
            if (outlineMode != HudOutlineMode.Right) {
               if (outlineMode != HudOutlineMode.Left) {
                  if (outlineMode == HudOutlineMode.Full) {
                     RenderHelper.drawHudBackground(var14, var10, var0, var11, var2, var1, var8, var5.size() - 1);
                  }
               } else {
                  RenderHelper.drawHudLeftBackground(var14, var10, var0, var11, var2, var1, var8);
               }
            } else {
               RenderHelper.drawHudRightBackground(var14, var10, var0, var11, var2, var1, var8);
            }
         }

         mc.fontRendererObj.drawString(var9, var10, var0, var8, true);
         var0 += mc.fontRendererObj.FONT_HEIGHT + var1;
         var2 = var11;
      }

      GlStateManager.popMatrix();
   }

   public static void sortModules() {
      if (!alphabeticalSort.getValue()) {
         Collections.sort(ModuleManager.enabledModules, HUD::compareModuleWidths);
      } else {
         Collections.sort(ModuleManager.enabledModules, Comparator.comparing(Module::getName));
      }
   }

   static int compareModuleWidths(Module var0, Module var1) {
      String var2;
      String var3;
      if (!showModuleInfo.getValue()) {
         var2 = var0.getName();
         var3 = var1.getName();
      } else {
         var2 = var0.getDisplayName();
         var3 = var1.getDisplayName();
      }

      if (lowercase.getValue()) {
         var2 = var2.toLowerCase();
         var3 = var3.toLowerCase();
      }

      return mc.fontRendererObj.getStringWidth(var3) - mc.fontRendererObj.getStringWidth(var2);
   }

   @Override
   public void onSettingsChanged() {
      themeColor = ClientTheme.cachedValues[theme.getValueInt()];
      outlineMode = HudOutlineMode.cachedValues[outline.getValueInt()];
   }

   @Override
   public void onEnable() {
      sortModules();
   }
}
