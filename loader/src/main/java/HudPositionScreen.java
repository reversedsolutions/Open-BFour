import java.awt.Color;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraftforge.fml.client.config.GuiButtonExt;

public class HudPositionScreen extends GuiScreen {
   public int boxLeft;
   public GuiButtonExt resetButton;
   public int dragMouseX;
   public int boxBottom;
   public int dragMouseY;
   public int boxRight;
   public int hudX;
   public int dragStartX;
   public ScaledResolution scaledResolution;
   public String previewText = "This is an-Example-HUD";
   public int dragStartY;
   public int hudY;
   public boolean dragging = false;
   public int boxTop;

   static int compareWidthDescending(String var0, String var1) {
      return Minecraft.getMinecraft().fontRendererObj.getStringWidth(var1) - Minecraft.getMinecraft().fontRendererObj.getStringWidth(var0);
   }

   public void initGui() {
      super.initGui();
      this.buttonList.add(this.resetButton = new GuiButtonExt(1, this.width - 90, 5, 85, 20, "Reset position"));
      this.hudX = ModuleHud.getHudXForEditor();
      this.hudY = ModuleHud.getHudYForEditor();
      this.scaledResolution = new ScaledResolution(this.mc);
      ModuleHud.hudCorner = RenderUtils.getCornerQuadrant(this.hudX, this.hudY, this.scaledResolution.getScaledWidth(), this.scaledResolution.getScaledHeight());
   }

   static int getStringWidth(String var0) {
      return Minecraft.getMinecraft().fontRendererObj.getStringWidth(var0);
   }

   public void mouseClickMove(int var1, int var2, int var3, long var4) {
      super.mouseClickMove(var1, var2, var3, var4);
      if (var3 == 0) {
         if (!this.dragging) {
            if (var1 > this.boxLeft && var1 < this.boxRight && var2 > this.boxTop && var2 < this.boxBottom) {
               this.dragging = true;
               this.dragMouseX = var1;
               this.dragMouseY = var2;
               this.dragStartX = this.hudX;
               this.dragStartY = this.hudY;
            }
         } else {
            this.hudX = this.dragStartX + (var1 - this.dragMouseX);
            this.hudY = this.dragStartY + (var2 - this.dragMouseY);
            this.scaledResolution = new ScaledResolution(this.mc);
            ModuleHud.hudCorner = RenderUtils.getCornerQuadrant(
               this.hudX, this.hudY, this.scaledResolution.getScaledWidth(), this.scaledResolution.getScaledHeight()
            );
         }
      }
   }

   public boolean doesGuiPauseGame() {
      return false;
   }

   public void actionPerformed(GuiButton var1) {
      if (var1 == this.resetButton) {
         this.hudX = ModuleHud.setHudXForEditor(5);
         this.hudY = ModuleHud.setHudYForEditor(70);
      }
   }

   public void drawScreen(int var1, int var2, float var3) {
      drawRect(0, 0, this.width, this.height, -1308622848);
      drawRect(0, this.height / 2, this.width, this.height / 2 + 1, -1724499649);
      drawRect(this.width / 2, 0, this.width / 2 + 1, this.height, -1724499649);
      int var4 = this.hudX;
      int var5 = this.hudY;
      int var6 = var4 + 50;
      int var7 = var5 + 32;
      this.drawPreviewLines(this.mc.fontRendererObj, this.previewText);
      this.boxLeft = var4;
      this.boxTop = var5;
      this.boxRight = var6;
      this.boxBottom = var7;
      ModuleHud.setHudXForEditor(var4);
      ModuleHud.setHudYForEditor(var5);
      ScaledResolution var8 = new ScaledResolution(this.mc);
      int var9 = var8.getScaledWidth() / 2 - 84;
      int var10 = var8.getScaledHeight() / 2 - 20;
      RenderUtils.drawGradientText("Edit the HUD position by dragging.", '-', var9, var10, 2L, 0L, true, this.mc.fontRendererObj);

      try {
         this.handleInput();
      } catch (IOException var12) {
      }

      super.drawScreen(var1, var2, var3);
   }

   public void mouseReleased(int var1, int var2, int var3) {
      super.mouseReleased(var1, var2, var3);
      if (var3 == 0) {
         this.dragging = false;
      }
   }

   public HudPositionScreen() {
      this.boxLeft = 0;
      this.boxTop = 0;
      this.boxRight = 0;
      this.boxBottom = 0;
      this.hudX = 5;
      this.hudY = 70;
      this.dragStartX = 0;
      this.dragStartY = 0;
      this.dragMouseX = 0;
      this.dragMouseY = 0;
   }

   void drawPreviewLines(FontRenderer var1, String var2) {
      int var3 = this.boxLeft;
      int var4 = this.boxRight - this.boxLeft;
      int var5 = this.boxTop;
      double var6 = var1.FONT_HEIGHT + 2;
      String[] var8 = var2.split("-");
      ArrayList<String> var9 = MiscUtils.toArrayList(var8);
      if (ModuleHud.hudCorner == HudCorner.UPLEFT || ModuleHud.hudCorner == HudCorner.UPRIGHT) {
         var9.sort(HudPositionScreen::compareWidthDescending);
      } else if (ModuleHud.hudCorner == HudCorner.DOWNLEFT || ModuleHud.hudCorner == HudCorner.DOWNRIGHT) {
         var9.sort(Comparator.comparingInt(HudPositionScreen::getStringWidth));
      }

      if (ModuleHud.hudCorner != HudCorner.DOWNRIGHT && ModuleHud.hudCorner != HudCorner.UPRIGHT) {
         for (String var13 : var9) {
            var1.drawString(var13, var3, var5, Color.white.getRGB(), ModuleHud.dropShadow.isEnabled());
            var5 = (int)(var5 + var6);
         }
      } else {
         for (String var11 : var9) {
            var1.drawString(var11, (float)var3 + (var4 - var1.getStringWidth(var11)), var5, Color.white.getRGB(), ModuleHud.dropShadow.isEnabled());
            var5 = (int)(var5 + var6);
         }
      }
   }
}
