package keystrokesmod.gui.component;

import java.awt.Color;
import java.math.BigDecimal;
import java.math.RoundingMode;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.unnamed.Render2DUtils;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public class SliderComponent extends GuiComponent {
   public boolean dragging;
   public int yOffset;
   public int minX;
   public int minY;
   public float sliderWidth;
   public SliderSetting setting;
   public ModuleComponent moduleComponent;
   public int maxSliderWidth = 84;

   @Override
   public boolean mouseClicked(int var1, int var2, int var3) {
      if (this.moduleComponent.expanded) {
         if (var3 == 0) {
            return !this.isMouseOverLeftHalf(var1, var2) && !this.isMouseOverRightHalf(var1, var2) ? false : (this.dragging = true);
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   static double roundToDecimals(double var0, int var2) {
      if (var2 >= 0) {
         BigDecimal var3 = new BigDecimal(var0);
         var3 = var3.setScale(var2, RoundingMode.HALF_UP);
         return var3.doubleValue();
      } else {
         return 0.0;
      }
   }

   @Override
   public void render(int var1, int var2) {
      Render2DUtils.drawRoundedSolidRect(
         this.moduleComponent.panel.getX() + 4,
         this.moduleComponent.panel.getY() + this.yOffset + 11,
         this.moduleComponent.panel.getX() + this.moduleComponent.panel.getWidth() - 4,
         this.moduleComponent.panel.getY() + this.yOffset + 15,
         4.0F,
         -12302777
      );
      float var3 = this.moduleComponent.panel.getX() + 4;
      float var4 = this.moduleComponent.panel.getX() + 4 + this.sliderWidth;
      if (!(var4 - var3 > this.maxSliderWidth)) {
         if (var4 < var3) {
            var4 = var3;
         }
      } else {
         var4 = var3 + this.maxSliderWidth;
      }

      Render2DUtils.drawRoundedSolidRect(
         var3,
         this.moduleComponent.panel.getY() + this.yOffset + 11,
         var4,
         this.moduleComponent.panel.getY() + this.yOffset + 15,
         4.0F,
         Color.getHSBColor((float)(System.currentTimeMillis() % 11000L) / 11000.0F, 0.75F, 0.9F).getRGB()
      );
      GL11.glPushMatrix();
      GL11.glScaled(0.5, 0.5, 0.5);
      mc.fontRendererObj
         .drawStringWithShadow(
            this.setting.getName() + ": " + this.setting.getDisplayValue(true),
            (int)((this.moduleComponent.panel.getX() + 4) * 2.0F),
            (int)((this.moduleComponent.panel.getY() + this.yOffset + 3) * 2.0F),
            -1
         );
      GL11.glPopMatrix();
   }

   @Override
   public void setYOffset(int var1) {
      this.yOffset = var1;
   }

   public SliderComponent(SliderSetting var1, ModuleComponent var2, int var3) {
      this.dragging = false;
      this.setting = var1;
      this.moduleComponent = var2;
      this.minX = var2.panel.getX() + var2.panel.getWidth();
      this.minY = var2.panel.getY() + var2.yPosition;
      this.yOffset = var3;
   }

   @Override
   public float getHeight() {
      return 17.0F;
   }

   @Override
   public void mouseReleased(int var1, int var2, int var3) {
      this.dragging = false;
   }

   public boolean isMouseOverLeftHalf(int var1, int var2) {
      return var1 > this.minX && var1 < this.minX + this.moduleComponent.panel.getWidth() / 2 + 1 && var2 > this.minY && var2 < this.minY + 16;
   }

   @Override
   public void updateBounds(int var1, int var2) {
      this.minX = this.moduleComponent.panel.getX();
      this.minY = this.moduleComponent.panel.getY() + this.yOffset;
      if (this.dragging) {
         if (!Mouse.isButtonDown(0)) {
            this.dragging = false;
         } else {
            double var3 = Math.min(this.moduleComponent.panel.getWidth() - 8, Math.max(0, var1 - 2 - this.minX));
            double var5 = var3 / (this.moduleComponent.panel.getWidth() - 8) * (this.setting.getMax() - this.setting.getMin()) + this.setting.getMin();
            this.sliderWidth = (float)(
               (this.moduleComponent.panel.getWidth() - 8) * (var5 - this.setting.getMin()) / (this.setting.getMax() - this.setting.getMin())
            );
            this.setting.setValueClamped(roundToDecimals(var5, 2));
            this.setting.setSliderValue(var5);
         }
      }

      if (!this.dragging) {
         this.sliderWidth = (float)(
            (this.moduleComponent.panel.getWidth() - 8)
               * (this.setting.getSliderValue() - this.setting.getMin())
               / (this.setting.getMax() - this.setting.getMin())
         );
      }
   }

   public boolean isMouseOverRightHalf(int var1, int var2) {
      return var1 > this.minX + this.moduleComponent.panel.getWidth() / 2
         && var1 < this.minX + this.moduleComponent.panel.getWidth()
         && var2 > this.minY
         && var2 < this.minY + 16;
   }
}
