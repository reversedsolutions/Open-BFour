package keystrokesmod.gui;

import keystrokesmod.module.combat.KillAura;
import keystrokesmod.module.render.TargetHUD;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.HypixelUtils;
import keystrokesmod.unnamed.RenderUtils;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.entity.EntityLivingBase;
import net.minecraftforge.fml.client.config.GuiButtonExt;

public class TargetHudPositionGui extends PositionEditorGui {
   public int dragStartY;
   public int dragStartMouseX;
   public String previewText;
   public double healthFraction;
   public GuiButtonExt resetButton;
   public boolean dragging;
   public int dragStartX;
   public int dragStartMouseY;

   @Override
   public void updateScreen() {
      EntityLivingBase var1 = (EntityLivingBase)(!HypixelUtils.isEntityValid(KillAura.target) ? this.mc.thePlayer : KillAura.target);
      this.healthFraction = Math.min(var1.getHealth() / var1.getMaxHealth(), 1.0F);
      this.previewText = var1.getDisplayName().getUnformattedText() + " " + ClientUtils.formatHealthColored(this.healthFraction, var1.getHealth());
   }

   public void mouseClickMove(int var1, int var2, int var3, long var4) {
      super.mouseClickMove(var1, var2, var3, var4);
      if (var3 == 0) {
         int var6 = 8;
         int var7 = this.mc.fontRendererObj.getStringWidth(this.previewText) + var6;
         int var8 = RenderUtils.scaledWidth / 2 - var7 / 2 + TargetHUD.posX;
         int var9 = RenderUtils.scaledHeight / 2 + TargetHUD.posY;
         int var10 = var8 - var6;
         int var11 = var9 - var6;
         int var12 = var8 + var7;
         int var13 = var9 + this.mc.fontRendererObj.FONT_HEIGHT + 12 + var6;
         if (!this.dragging) {
            if (var1 > var10 && var1 < var12 && var2 > var11 && var2 < var13) {
               this.dragging = true;
               this.dragStartMouseX = var1;
               this.dragStartMouseY = var2;
               this.dragStartX = TargetHUD.posX;
               this.dragStartY = TargetHUD.posY;
            }
         } else {
            TargetHUD.posX = this.dragStartX + (var1 - this.dragStartMouseX);
            TargetHUD.posY = this.dragStartY + (var2 - this.dragStartMouseY);
         }
      }
   }

   public void onGuiClosed() {
      this.closed(TargetHUD.posX, TargetHUD.posY);
   }

   public void initGui() {
      super.initGui();
      this.buttonList.add(this.resetButton = new GuiButtonExt(1, this.width - 90, this.height - 25, 85, 20, "Reset position"));
      this.initPos(TargetHUD.posX, TargetHUD.posY);
   }

   public void actionPerformed(GuiButton var1) {
      if (var1 == this.resetButton) {
         TargetHUD.posX = 70;
         TargetHUD.posY = 40;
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
      TargetHUD.renderTargetHud(null, this.previewText, this.healthFraction);
      int var4 = RenderUtils.scaledWidth / 2 - 84;
      int var5 = RenderUtils.scaledHeight / 2 - 20;
      RenderUtils.drawChromaString("Edit the HUD position by dragging.", '-', var4, var5, 2L, 0L, true, this.mc.fontRendererObj);
   }
}
