package keystrokesmod.gui;

import keystrokesmod.module.minigames.BridgeInfo;
import keystrokesmod.unnamed.RenderUtils;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraftforge.fml.client.config.GuiButtonExt;

public class BridgeInfoPositionGui extends PositionEditorGui {
   public int currentX;
   public int currentY;
   public int posX;
   public int dragStartX;
   public int dragStartY;
   public int dragStartMouseX;
   public String previewText = "Enemy: Player123-Distance to goal: 17.2-Enemy distance to goal: 16.3-Blocks: 98";
   public GuiButtonExt resetButton;
   public int dragStartMouseY;
   public int boundsMaxX;
   public int posY;
   public int boundsMaxY;
   public boolean dragging = false;

   public void initGui() {
      super.initGui();
      this.buttonList.add(this.resetButton = new GuiButtonExt(1, this.width - 90, 5, 85, 20, "Reset position"));
      this.initPos(this.posX = BridgeInfo.getPosX(), this.posY = BridgeInfo.getPosY());
   }

   @Override
   public void drawScreen(int var1, int var2, float var3) {
      super.drawScreen(var1, var2, var3);
      int var4 = this.posX;
      int var5 = this.posY;
      int var6 = var4 + 140;
      int var7 = var5 + 41;
      this.drawInfoLines(this.mc.fontRendererObj, this.previewText);
      this.currentX = var4;
      this.currentY = var5;
      this.boundsMaxX = var6;
      this.boundsMaxY = var7;
      BridgeInfo.setPosX(var4);
      BridgeInfo.setPosY(var5);
      ScaledResolution var8 = new ScaledResolution(this.mc);
      int var9 = var8.getScaledWidth() / 2 - 84;
      int var10 = var8.getScaledHeight() / 2 - 20;
      RenderUtils.drawChromaString("Edit the HUD position by dragging.", '-', var9, var10, 2L, 0L, true, this.mc.fontRendererObj);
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

   void drawInfoLines(FontRenderer var1, String var2) {
      int var3 = this.currentX;
      int var4 = this.currentY;

      for (String var8 : var2.split("-")) {
         var1.drawString(var8, var3, var4, BridgeInfo.getTextColor(), true);
         var4 += var1.FONT_HEIGHT + 2;
      }
   }

   public void actionPerformed(GuiButton var1) {
      if (var1 == this.resetButton) {
         this.posX = BridgeInfo.setPosX(5);
         this.posY = BridgeInfo.setPosY(70);
      }
   }

   public BridgeInfoPositionGui() {
      this.currentX = 0;
      this.currentY = 0;
      this.boundsMaxX = 0;
      this.boundsMaxY = 0;
      this.posX = 5;
      this.posY = 70;
      this.dragStartX = 0;
      this.dragStartY = 0;
      this.dragStartMouseX = 0;
      this.dragStartMouseY = 0;
   }

   public void mouseReleased(int var1, int var2, int var3) {
      super.mouseReleased(var1, var2, var3);
      if (var3 == 0) {
         this.dragging = false;
      }
   }

   public void onGuiClosed() {
      this.closed(BridgeInfo.getPosX(), BridgeInfo.getPosY());
   }
}
