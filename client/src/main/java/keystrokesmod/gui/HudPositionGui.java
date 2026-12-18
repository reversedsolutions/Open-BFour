package keystrokesmod.gui;

import java.awt.Color;
import keystrokesmod.module.render.HUD;
import keystrokesmod.unnamed.RenderUtils;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;
import net.minecraftforge.fml.client.config.GuiButtonExt;

public class HudPositionGui extends PositionEditorGui {
   public boolean dragging;
   public int currentX;
   public int posX;
   public GuiButtonExt resetButton;
   public int boundsMaxY;
   public int posY;
   public int dragStartMouseY;
   public String[] previewLines = new String[]{"This is an", "example", "HUD"};
   public int dragStartX;
   public int boundsMaxX;
   public int currentY;
   public int dragStartY;
   public int dragStartMouseX;

   public void onGuiClosed() {
      this.closed(HUD.posX, HUD.posY);
   }

   public void initGui() {
      super.initGui();
      this.buttonList.add(this.resetButton = new GuiButtonExt(1, this.width - 90, this.height - 25, 85, 20, "Reset position"));
      this.initPos(this.posX = HUD.posX, this.posY = HUD.posY);
   }

   @Override
   public void drawScreen(int var1, int var2, float var3) {
      super.drawScreen(var1, var2, var3);
      int var4 = this.currentX + 50;
      int var5 = this.currentY + 32;
      this.drawPreviewLines(this.mc.fontRendererObj, this.previewLines);
      this.currentX = this.posX;
      this.currentY = this.posY;
      this.boundsMaxX = var4;
      this.boundsMaxY = var5;
      HUD.posX = this.currentX;
      HUD.posY = this.currentY;
      int var6 = RenderUtils.scaledWidth / 2 - 84;
      int var7 = RenderUtils.scaledHeight / 2 - 20;
      RenderUtils.drawChromaString("Edit the HUD position by dragging.", '-', var6, var7, 2L, 0L, true, this.mc.fontRendererObj);
   }

   public void mouseReleased(int var1, int var2, int var3) {
      super.mouseReleased(var1, var2, var3);
      if (var3 == 0) {
         this.dragging = false;
      }
   }

   void drawPreviewLines(FontRenderer var1, String[] var2) {
      int var3 = this.currentY;

      for (String var7 : var2) {
         int var8 = this.currentX;
         if (HUD.alignRight.getValue()) {
            var8 -= this.mc.fontRendererObj.getStringWidth(var7);
         }

         var1.drawString(var7, var8, var3, Color.white.getRGB(), true);
         var3 += var1.FONT_HEIGHT + 2;
      }
   }

   public void actionPerformed(GuiButton var1) {
      if (var1 == this.resetButton) {
         if (!HUD.alignRight.getValue()) {
            HUD.posX = 5;
            this.posX = 5;
         } else {
            this.posX = HUD.posX = this.width - 5;
         }

         HUD.posY = 70;
         this.posY = 70;
      }
   }

   public HudPositionGui() {
      this.dragging = false;
      this.posX = 5;
      this.posY = 70;
      this.currentX = 0;
      this.currentY = 0;
      this.boundsMaxX = 0;
      this.boundsMaxY = 0;
      this.dragStartX = 0;
      this.dragStartY = 0;
      this.dragStartMouseX = 0;
      this.dragStartMouseY = 0;
   }

   public void mouseClickMove(int var1, int var2, int var3, long var4) {
      super.mouseClickMove(var1, var2, var3, var4);
      if (HUD.alignRight.getValue()) {
         var1 += 50;
      }

      if (var3 == 0) {
         if (!this.dragging) {
            if (var1 > this.currentX && var1 < this.boundsMaxX && var2 > this.currentY && var2 < this.boundsMaxY) {
               this.dragging = true;
               this.dragStartMouseX = var1;
               this.dragStartMouseY = var2;
               this.dragStartX = this.posX;
               this.dragStartY = this.posY;
            }
         } else {
            this.posX = this.dragStartX + (var1 - this.dragStartMouseX);
            this.posY = this.dragStartY + (var2 - this.dragStartMouseY);
         }
      }
   }
}
