package keystrokesmod.gui;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Timer;
import keystrokesmod.gui.component.GuiComponent;
import keystrokesmod.gui.component.ModuleBindComponent;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.client.CommandLine;
import keystrokesmod.module.client.Gui;
import keystrokesmod.module.render.HUD;
import keystrokesmod.unnamed.CategoryPanel;
import keystrokesmod.unnamed.ClickGuiTimerTask;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.CommandManager;
import keystrokesmod.unnamed.ModuleManager;
import keystrokesmod.unnamed.Render2DUtils;
import keystrokesmod.unnamed.RenderUtils;
import keystrokesmod.unnamed.ShaderProgram;
import keystrokesmod.unnamed.SmoothTimer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraftforge.fml.client.config.GuiButtonExt;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public class ClickGui extends GuiScreen {
   public static ArrayList<CategoryPanel> categoryPanels;
   public GuiTextField commandInput;
   public Timer delayedTimer;
   public ScaledResolution scaledResolution;
   public SmoothTimer backgroundAnimation;
   public static long openTime;
   public SmoothTimer watermarkAnimation;
   public SmoothTimer footerAnimation;
   public SmoothTimer watermarkLineAnimation;
   public GuiButtonExt sendButton;

   public void mouseReleased(int var1, int var2, int var3) {
      if (var3 == 0) {
         for (CategoryPanel var5 : categoryPanels) {
            var5.setDragging(false);
         }

         for (CategoryPanel var9 : categoryPanels) {
            if (var9.expanded && !var9.getComponents().isEmpty()) {
               for (GuiComponent var7 : var9.getComponents()) {
                  var7.mouseReleased(var1, var2, var3);
               }
            }
         }
      }
   }

   public void drawScreen(int var1, int var2, float var3) {
      if (ModuleManager.isEnabled(ModuleManager.hud)) {
         HUD.renderModuleList();
      }

      int var4 = (int)(this.backgroundAnimation.interpolate(0.0F, 0.75F, 2) * 255.0F);
      if (Gui.darkBackground.getValue()) {
         int var5 = 1052688 | var4 << 24;
         drawRect(0, 0, this.width, this.height, var5);
      }

      if (Gui.backgroundBlur.getValue() > 0.0) {
         ShaderProgram.kawaseBlur.prepareMask();
         net.minecraft.client.gui.Gui.drawRect(0, 0, RenderUtils.scaledWidth, RenderUtils.scaledHeight, -1);
         ShaderProgram.kawaseBlur.renderBloom(2, Gui.blurStrength * (var4 / 191.0F));
      }

      int var12 = this.width / 2;
      if (!Gui.removeWatermark.getValue()) {
         int var6 = this.height / 4;
         int var7 = 30 - this.backgroundAnimation.interpolateInt(0, 30, 3);
         int var8 = this.watermarkAnimation.interpolateInt(0, 800, 0);
         int var9 = this.getWatermarkLetterColor(1, var8);
         GlStateManager.pushMatrix();
         GL11.glEnable(3042);
         GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
         this.drawCenteredString(this.fontRendererObj, "r", var12 - var7 + 1, var6 - 25, RenderUtils.withAlpha(ClientUtils.getRainbowColor(2L, 1500L), var9));
         this.drawCenteredString(
            this.fontRendererObj,
            "a",
            var12 - var7,
            var6 - 15,
            RenderUtils.withAlpha(ClientUtils.getRainbowColor(2L, 1200L), this.getWatermarkLetterColor(2, var8))
         );
         this.drawCenteredString(
            this.fontRendererObj,
            "v",
            var12 - var7,
            var6 - 5,
            RenderUtils.withAlpha(ClientUtils.getRainbowColor(2L, 900L), this.getWatermarkLetterColor(3, var8))
         );
         this.drawCenteredString(
            this.fontRendererObj,
            "e",
            var12 - var7,
            var6 + 5,
            RenderUtils.withAlpha(ClientUtils.getRainbowColor(2L, 600L), this.getWatermarkLetterColor(4, var8))
         );
         this.drawCenteredString(
            this.fontRendererObj,
            "n",
            var12 - var7,
            var6 + 15,
            RenderUtils.withAlpha(ClientUtils.getRainbowColor(2L, 300L), this.getWatermarkLetterColor(5, var8))
         );
         this.drawCenteredString(
            this.fontRendererObj,
            "b4",
            var12 + var7 + 1,
            var6 + 30,
            RenderUtils.withAlpha(ClientUtils.getRainbowColor(2L), this.getWatermarkLetterColor(6, var8))
         );
         GL11.glDisable(3042);
         GlStateManager.popMatrix();
         int var10 = 16777215 | var9 << 24;
         this.drawVerticalLine(var12 - 10 - var7, var6 - 30, var6 + 43, var10);
         this.drawVerticalLine(var12 + 10 + var7, var6 - 30, var6 + 43, var10);
         if (this.watermarkLineAnimation != null) {
            int var11 = this.watermarkLineAnimation.interpolateInt(0, 20, 2);
            this.drawHorizontalLine(var12 - 10, var12 - 10 + var11, var6 - 29, -1);
            this.drawHorizontalLine(var12 + 10, var12 + 10 - var11, var6 + 42, -1);
         }
      }

      for (CategoryPanel var16 : categoryPanels) {
         var16.render(this.fontRendererObj, var1, var2);
         var16.onMouseDrag(var1, var2);

         for (GuiComponent var19 : var16.getComponents()) {
            var19.updateBounds(var1, var2);
         }
      }

      GL11.glColor3f(1.0F, 1.0F, 1.0F);
      if (!Gui.removePlayerModel.getValue() && this.mc.thePlayer != null) {
         GuiInventory.drawEntityOnScreen(
            this.width + 15 - this.backgroundAnimation.interpolateInt(0, 40, 2),
            this.height - 10,
            40,
            this.width - 25 - var1,
            this.height - 50 - var2,
            this.mc.thePlayer
         );
      }

      if (!CommandLine.visible) {
         if (CommandLine.closing) {
            CommandLine.closing = false;
         }
      } else {
         if (!this.sendButton.visible) {
            this.sendButton.visible = true;
         }

         int var14 = !CommandLine.animate.getValue() ? 200 : CommandLine.animation.interpolateInt(0, 200, 2);
         if (CommandLine.closing) {
            var14 = 200 - var14;
            if (var14 == 0) {
               CommandLine.closing = CommandLine.visible = this.sendButton.visible = false;
            }
         }

         drawRect(0, 0, var14, this.height, RenderUtils.darkBackgroundColor);
         this.drawHorizontalLine(0, var14 - 1, this.height - 360, -1);
         this.drawHorizontalLine(0, var14 - 1, this.height - 115, -1);
         drawRect(var14 - 1, 0, var14, this.height, -1);
         CommandManager.renderCommandOutput(this.height, var14, this.scaledResolution.getScaleFactor(), this.fontRendererObj);
         int var17 = var14 - 178;
         this.commandInput.xPosition = var17;
         this.sendButton.xPosition = var17;
         this.commandInput.drawTextBox();
         super.drawScreen(var1, var2, var3);
      }

      int var15 = this.height + 18 - this.footerAnimation.interpolateInt(0, 30, 2);
      Render2DUtils.drawWatermark(4, var15, true);
   }

   int getWatermarkLetterColor(int var1, int var2) {
      if (var1 != 1) {
         int var3 = var1 * 30;
         if (var2 <= var3) {
            return 4;
         }

         var2 -= var3;
      }

      return RenderUtils.clampAlpha(var2);
   }

   public static Timer getDelayedTimer(ClickGui var0) {
      return var0.delayedTimer;
   }

   public void actionPerformed(GuiButton var1) {
      if (var1 == this.sendButton) {
         CommandManager.handleCommand(this.commandInput.getText());
         this.commandInput.setText("");
      }
   }

   public void mouseClicked(int var1, int var2, int var3) throws IOException {
      for (CategoryPanel var5 : categoryPanels) {
         if (var3 != 0) {
            if ((var3 == 1 || var3 == 2) && var5.isHovered(var1, var2)) {
               var5.setExpanded(!var5.expanded);
               return;
            }
         } else {
            if (var5.isHoveredExpandButton(var1, var2)) {
               var5.setExpanded(!var5.expanded);
               return;
            }

            if (var5.isHovered(var1, var2)) {
               var5.setDragging(true);
               var5.dragOffsetX = var1 - var5.getX();
               var5.dragOffsetY = var2 - var5.getY();
               return;
            }
         }

         if (var5.expanded && !var5.getComponents().isEmpty()) {
            for (GuiComponent var7 : var5.getComponents()) {
               if (var7.mouseClicked(var1, var2, var3)) {
                  return;
               }
            }
         }
      }

      if (CommandLine.visible) {
         this.commandInput.mouseClicked(var1, var2, var3);
         super.mouseClicked(var1, var2, var3);
      }
   }

   public void onGuiClosed() {
      Gui.restoreGuiScale();
      this.backgroundAnimation = this.watermarkAnimation = this.watermarkLineAnimation = this.footerAnimation = null;
      if (this.delayedTimer != null) {
         this.delayedTimer.cancel();
         this.delayedTimer.purge();
         this.delayedTimer = null;
      }

      for (Module var2 : ModuleManager.modules) {
         var2.onSettingsChanged();
      }

      if (ModuleManager.isEnabled(ModuleManager.hud)) {
         HUD.sortModules();
      }
   }

   public void keyTyped(char var1, int var2) {
      if ((var2 != ModuleManager.gui.getKeybind() || ModuleManager.commandLine.isEnabled()) && (var2 != 1 || ModuleBindComponent.keyListening)) {
         for (CategoryPanel var4 : categoryPanels) {
            if (var4.expanded && !var4.getComponents().isEmpty()) {
               for (GuiComponent var6 : var4.getComponents()) {
                  var6.keyTyped(var1, var2);
               }
            }
         }

         if (CommandLine.visible) {
            String var7 = this.commandInput.getText();
            if (var2 == 28 && !var7.isEmpty()) {
               CommandManager.handleCommand(var7);
               this.commandInput.setText("");
            } else {
               this.commandInput.textboxKeyTyped(var1, var2);
            }
         }
      } else {
         this.mc.displayGuiScreen(null);
      }
   }

   public static Timer setDelayedTimer(ClickGui var0, Timer var1) {
      return var0.delayedTimer = var1;
   }

   public void initGui() {
      super.initGui();
      this.scaledResolution = new ScaledResolution(this.mc);
      (this.commandInput = new GuiTextField(1, this.mc.fontRendererObj, 22, this.height - 100, 150, 20)).setMaxStringLength(256);
      this.buttonList.add(this.sendButton = new GuiButtonExt(2, 22, this.height - 70, 150, 20, "Send"));
      this.sendButton.visible = CommandLine.visible;
   }

   public ClickGui() {
      categoryPanels = new ArrayList<>();
      int var1 = 5;

      for (Category var5 : Category.categories) {
         CategoryPanel var6 = new CategoryPanel(var5);
         var6.setY(var1);
         var5.setManager(var6);
         categoryPanels.add(var6);
         var1 += 20;
      }
   }

   public void initMain() {
      openTime = System.currentTimeMillis();
      (this.backgroundAnimation = new SmoothTimer(500.0F)).reset();
      (this.watermarkAnimation = new SmoothTimer(1000.0F)).reset();
      (this.footerAnimation = new SmoothTimer(500.0F)).reset();
      this.delayedTimer = new Timer();
      this.delayedTimer.schedule(new ClickGuiTimerTask(this), 650L);
   }

   public void handleMouseInput() throws IOException {
      super.handleMouseInput();
      int var1 = Mouse.getEventDWheel();
      if (var1 != 0) {
         var1 = var1 >> 31 | -var1 >>> 31;
         boolean var2 = false;
         int var3 = 0;
         int var4 = 0;

         for (CategoryPanel var6 : categoryPanels) {
            if (var6.expanded && !var6.opening) {
               if (!var2) {
                  var3 = Mouse.getEventX() * this.width / this.mc.displayWidth;
                  var4 = this.height - Mouse.getEventY() * this.height / this.mc.displayHeight - 1;
                  var2 = true;
               }

               var6.onScroll(var3, var4, var1);
            }
         }
      }
   }

   public boolean doesGuiPauseGame() {
      return false;
   }
}
