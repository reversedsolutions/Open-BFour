import java.math.BigDecimal;
import java.math.RoundingMode;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import org.lwjgl.opengl.GL11;

public class DoubleSliderComponent implements GuiComponent {
   public int sliderHeight;
   public SliderDragTarget activeHandle = SliderDragTarget.NONE;
   public int sliderY;
   public boolean dragging;
   public int labelYOffset;
   public int sliderX;
   public double maxHandleWidth;
   public double minHandleWidth;
   public boolean hovered;
   public int padding = 4;
   public ModuleSettingsPanel parentPanel;
   public DoubleSliderSetting setting;
   public int yOffset;

   public boolean isOverMaxHandle(int var1, int var2) {
      return var1 > this.sliderX + this.parentPanel.categoryPanel.getWidth() / 2
         && var1 < this.sliderX + this.parentPanel.categoryPanel.getWidth()
         && var2 > this.sliderY
         && var2 < this.sliderY + 16;
   }

   @Override
   public void drawScreen(int var1, int var2, int var3) {
      this.dragging = false;
   }

   @Override
   public void mouseClicked(int var1, int var2, int var3) {
      if (this.isOverMinHandle(var1, var2) && var3 == 0 && this.parentPanel.expanded) {
         this.dragging = true;
      }

      if (this.isOverMaxHandle(var1, var2) && var3 == 0 && this.parentPanel.expanded) {
         this.dragging = true;
      }
   }

   static double round(double var0, int var2) {
      if (var2 >= 0) {
         BigDecimal var3 = new BigDecimal(var0);
         var3 = var3.setScale(var2, RoundingMode.HALF_UP);
         return var3.doubleValue();
      } else {
         return 0.0;
      }
   }

   public DoubleSliderComponent(DoubleSliderSetting var1, ModuleSettingsPanel var2, int var3) {
      this.sliderHeight = 4;
      this.labelYOffset = 11;
      this.setting = var1;
      this.parentPanel = var2;
      this.sliderX = this.parentPanel.categoryPanel.getX() + this.padding;
      this.sliderY = var3 + var2.categoryPanel.getY();
      this.yOffset = var3;
   }

   @Override
   public void setY(int var1) {
      this.yOffset = var1;
   }

   @Override
   public void keyTyped(char var1, int var2) {
   }

   @Override
   public int getHeight() {
      return 0;
   }

   public boolean isOverMinHandle(int var1, int var2) {
      return var1 > this.sliderX && var1 < this.sliderX + this.parentPanel.categoryPanel.getWidth() / 2 + 1 && var2 > this.sliderY && var2 < this.sliderY + 16;
   }

   @Override
   public void render() {
      Gui.drawRect(
         this.parentPanel.categoryPanel.getX() + this.padding,
         this.parentPanel.categoryPanel.getY() + this.yOffset + this.labelYOffset,
         this.parentPanel.categoryPanel.getX() - this.padding + this.parentPanel.categoryPanel.getWidth(),
         this.parentPanel.categoryPanel.getY() + this.yOffset + this.labelYOffset + this.sliderHeight,
         -12302777
      );
      int var1 = this.parentPanel.categoryPanel.getX() + this.padding + (int)this.minHandleWidth;
      int var2 = var1 + (int)this.maxHandleWidth;
      int var3 = (int)MiscUtils.roundToDecimals(this.maxHandleWidth / 2.0, 0)
         + this.parentPanel.categoryPanel.getX()
         + (int)this.minHandleWidth
         + this.padding
         - 1;
      Gui.drawRect(
         var1,
         this.parentPanel.categoryPanel.getY() + this.yOffset + this.labelYOffset,
         var2,
         this.parentPanel.categoryPanel.getY() + this.yOffset + this.labelYOffset + this.sliderHeight,
         ClientUtils.getRainbowColor(14, 10)
      );
      Gui.drawRect(
         var3,
         this.parentPanel.categoryPanel.getY() + this.yOffset + this.labelYOffset - 1,
         var3 + (var3 % 2 != 0 ? 1 : 2),
         this.parentPanel.categoryPanel.getY() + this.yOffset + this.labelYOffset + this.sliderHeight + 1,
         -14869217
      );
      GL11.glPushMatrix();
      GL11.glScaled(0.5, 0.5, 0.5);
      Minecraft.getMinecraft()
         .fontRendererObj
         .drawStringWithShadow(
            this.setting.getName() + ": " + this.setting.getMinValue() + ", " + this.setting.getMaxValue(),
            (int)((this.parentPanel.categoryPanel.getX() + 4) * 2.0F),
            (int)((this.parentPanel.categoryPanel.getY() + this.yOffset + 3) * 2.0F),
            -1
         );
      GL11.glPopMatrix();
   }

   @Override
   public void updateMousePosition(int var1, int var2) {
      this.sliderY = this.parentPanel.categoryPanel.getY() + this.yOffset;
      this.sliderX = this.parentPanel.categoryPanel.getX() + this.padding;
      double var3 = Math.min(this.parentPanel.categoryPanel.getWidth() - this.padding * 2, Math.max(0, var1 - this.sliderX));
      this.minHandleWidth = (this.parentPanel.categoryPanel.getWidth() - this.padding * 2)
         * (this.setting.getMinValue() - this.setting.getMinimum())
         / (this.setting.getMaximum() - this.setting.getMinimum());
      this.maxHandleWidth = (this.parentPanel.categoryPanel.getWidth() - this.padding * 2)
         * (this.setting.getMaxValue() - this.setting.getMinValue())
         / (this.setting.getMaximum() - this.setting.getMinimum());
      if (!this.dragging) {
         if (this.activeHandle != SliderDragTarget.NONE) {
            this.activeHandle = SliderDragTarget.NONE;
         }
      } else {
         if (var3 > this.minHandleWidth + this.maxHandleWidth / 2.0 || this.activeHandle == SliderDragTarget.MAX) {
            if (this.activeHandle == SliderDragTarget.NONE) {
               this.activeHandle = SliderDragTarget.MAX;
            }

            if (this.activeHandle == SliderDragTarget.MAX) {
               if (!(var3 <= this.minHandleWidth)) {
                  double var5 = round(
                     var3 / (this.parentPanel.categoryPanel.getWidth() - this.padding * 2) * (this.setting.getMaximum() - this.setting.getMinimum())
                        + this.setting.getMinimum(),
                     2
                  );
                  this.setting.setMaxValue(var5);
               } else {
                  this.setting.setMaxValue(this.setting.getMinValue());
               }
            }
         }

         if (var3 < this.minHandleWidth + this.maxHandleWidth / 2.0 || this.activeHandle == SliderDragTarget.MIN) {
            if (this.activeHandle == SliderDragTarget.NONE) {
               this.activeHandle = SliderDragTarget.MIN;
            }

            if (this.activeHandle == SliderDragTarget.MIN) {
               if (var3 != 0.0) {
                  if (!(var3 >= this.maxHandleWidth + this.minHandleWidth)) {
                     double var7 = round(
                        var3 / (this.parentPanel.categoryPanel.getWidth() - this.padding * 2) * (this.setting.getMaximum() - this.setting.getMinimum())
                           + this.setting.getMinimum(),
                        2
                     );
                     this.setting.setMinValue(var7);
                  } else {
                     this.setting.setMinValue(this.setting.getMaximum());
                  }
               } else {
                  this.setting.setMinValue(this.setting.getMinimum());
               }
            }
         }
      }
   }
}
