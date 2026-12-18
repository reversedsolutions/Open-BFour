package keystrokesmod.gui;

import keystrokesmod.module.movement.Sprint;
import keystrokesmod.unnamed.RenderUtils;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraftforge.fml.client.config.GuiButtonExt;

public class SprintPositionGui extends PositionEditorGui {
   public int dragStartX;
   public int currentX;
   public int posY;
   public int posX;
   public int boundsMaxX;
   public int dragStartMouseX;
   public int currentY;
   public boolean dragging = false;
   public int dragStartY;
   public GuiButtonExt resetButton;
   public int dragStartMouseY;
   public int boundsMaxY;

   public void initGui() {
      super.initGui();
      this.buttonList.add(this.resetButton = new GuiButtonExt(1, this.width - 90, this.height - 25, 85, 20, "Reset position"));
      this.initPos(this.posX = Sprint.textX, this.posY = Sprint.textY);
   }

   public SprintPositionGui() {
      this.currentX = 0;
      this.currentY = 0;
      this.boundsMaxX = 0;
      this.boundsMaxY = 0;
      this.posX = 5;
      this.posY = 5;
      this.dragStartX = 0;
      this.dragStartY = 0;
      this.dragStartMouseX = 0;
      this.dragStartMouseY = 0;
   }

   public void mouseClickMove(int var1, int var2, int var3, long var4) {
      super.mouseClickMove(var1, var2, var3, var4);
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

   public void mouseReleased(int var1, int var2, int var3) {
      super.mouseReleased(var1, var2, var3);
      if (var3 == 0) {
         this.dragging = false;
      }
   }

   @Override
   public void drawScreen(int var1, int var2, float var3) {
      super.drawScreen(var1, var2, var3);
      int var4 = this.currentX + this.mc.fontRendererObj.getStringWidth(Sprint.getHudText());
      int var5 = this.currentY + this.mc.fontRendererObj.FONT_HEIGHT;
      this.mc.fontRendererObj.drawStringWithShadow(Sprint.getHudText(), this.currentX, this.currentY, -1);
      this.currentX = this.posX;
      this.currentY = this.posY;
      this.boundsMaxX = var4;
      this.boundsMaxY = var5;
      Sprint.textX = this.currentX;
      Sprint.textY = this.currentY;
      ScaledResolution var6 = new ScaledResolution(this.mc);
      int var7 = var6.getScaledWidth() / 2 - 84;
      int var8 = var6.getScaledHeight() / 2 - 20;
      RenderUtils.drawChromaString("Edit the HUD position by dragging.", '-', var7, var8, 2L, 0L, true, this.mc.fontRendererObj);
   }

   public void onGuiClosed() {
      this.closed(Sprint.textX, Sprint.textY);
   }

   public void actionPerformed(GuiButton var1) {
      if (var1 == this.resetButton) {
         Sprint.textX = 5;
         this.posX = 5;
         Sprint.textY = 5;
         this.posY = 5;
      }
   }
}
