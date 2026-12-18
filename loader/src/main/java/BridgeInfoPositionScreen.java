import java.io.IOException;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraftforge.fml.client.config.GuiButtonExt;

public class BridgeInfoPositionScreen extends GuiScreen {
   public String previewText = "Enemy: Player123-Distance to goal: 17.2-Enemy distance to goal: 16.3-Blocks: 98";
   public int boxBottom;
   public boolean dragging = false;
   public int drawX = 0;
   public int dragStartX;
   public int dragMouseX;
   public int hudY;
   public int dragStartY;
   public GuiButtonExt resetButton;
   public int hudX;
   public int boxRight;
   public int dragMouseY;
   public int drawY = 0;

   public void initGui() {
      super.initGui();
      this.buttonList.add(this.resetButton = new GuiButtonExt(1, this.width - 90, 5, 85, 20, "Reset position"));
      this.hudX = ModuleBridgeInfo.getXPos();
      this.hudY = ModuleBridgeInfo.getYPos();
   }

   public void actionPerformed(GuiButton var1) {
      if (var1 == this.resetButton) {
         this.hudX = ModuleBridgeInfo.setXPos(5);
         this.hudY = ModuleBridgeInfo.setYPos(70);
      }
   }

   void drawPreviewLines(FontRenderer var1, String var2) {
      int var3 = this.drawX;
      int var4 = this.drawY;
      String[] var5 = var2.split("-");
      int var6 = var5.length;

      for (String var10 : var5) {
         var1.drawString(var10, var3, var4, ModuleBridgeInfo.getTextColor(), true);
         var4 += var1.FONT_HEIGHT + 2;
      }
   }

   public void drawScreen(int var1, int var2, float var3) {
      drawRect(0, 0, this.width, this.height, -1308622848);
      int var4 = this.hudX;
      int var5 = this.hudY;
      int var6 = var4 + 140;
      int var7 = var5 + 41;
      this.drawPreviewLines(this.mc.fontRendererObj, this.previewText);
      this.drawX = var4;
      this.drawY = var5;
      this.boxRight = var6;
      this.boxBottom = var7;
      ModuleBridgeInfo.setXPos(var4);
      ModuleBridgeInfo.setYPos(var5);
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

   public BridgeInfoPositionScreen() {
      this.boxRight = 0;
      this.boxBottom = 0;
      this.hudX = 5;
      this.hudY = 70;
      this.dragStartX = 0;
      this.dragStartY = 0;
      this.dragMouseX = 0;
      this.dragMouseY = 0;
   }

   public void mouseClickMove(int var1, int var2, int var3, long var4) {
      super.mouseClickMove(var1, var2, var3, var4);
      if (var3 == 0) {
         if (!this.dragging) {
            if (var1 > this.drawX && var1 < this.boxRight && var2 > this.drawY && var2 < this.boxBottom) {
               this.dragging = true;
               this.dragMouseX = var1;
               this.dragMouseY = var2;
               this.dragStartX = this.hudX;
               this.dragStartY = this.hudY;
            }
         } else {
            this.hudX = this.dragStartX + (var1 - this.dragMouseX);
            this.hudY = this.dragStartY + (var2 - this.dragMouseY);
         }
      }
   }

   public boolean doesGuiPauseGame() {
      return false;
   }

   public void mouseReleased(int var1, int var2, int var3) {
      super.mouseReleased(var1, var2, var3);
      if (var3 == 0) {
         this.dragging = false;
      }
   }
}
