import java.awt.Color;
import java.math.BigDecimal;
import java.math.RoundingMode;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import org.lwjgl.opengl.GL11;

public class NumberSettingComponent implements GuiComponent {
   public int sliderWidth;
   public boolean dragging = false;
   public NumberSetting setting;
   public int labelY;
   public int sliderX;
   public ModuleSettingsPanel parentPanel;
   public double sliderFillWidth;
   public int yOffset;

   @Override
   public void mouseClicked(int var1, int var2, int var3) {
      if (this.isOverLeftHalf(var1, var2) && var3 == 0 && this.parentPanel.expanded) {
         this.dragging = true;
      }

      if (this.isOverRightHalf(var1, var2) && var3 == 0 && this.parentPanel.expanded) {
         this.dragging = true;
      }
   }

   @Override
   public void render() {
      Gui.drawRect(
         this.parentPanel.categoryPanel.getX() + 4,
         this.parentPanel.categoryPanel.getY() + this.yOffset + 11,
         this.parentPanel.categoryPanel.getX() + 4 + this.parentPanel.categoryPanel.getWidth() - 8,
         this.parentPanel.categoryPanel.getY() + this.yOffset + 15,
         -12302777
      );
      int var1 = this.parentPanel.categoryPanel.getX() + 4;
      int var2 = this.parentPanel.categoryPanel.getX() + 4 + (int)this.sliderFillWidth;
      if (var2 - var1 > 84) {
         var2 = var1 + 84;
      }

      Gui.drawRect(
         var1,
         this.parentPanel.categoryPanel.getY() + this.yOffset + 11,
         var2,
         this.parentPanel.categoryPanel.getY() + this.yOffset + 15,
         Color.getHSBColor((float)(System.currentTimeMillis() % 11000L) / 11000.0F, 0.75F, 0.9F).getRGB()
      );
      GL11.glPushMatrix();
      GL11.glScaled(0.5, 0.5, 0.5);
      Minecraft.getMinecraft()
         .fontRendererObj
         .drawStringWithShadow(
            this.setting.getName() + ": " + this.setting.getValue(),
            (int)((this.parentPanel.categoryPanel.getX() + 4) * 2.0F),
            (int)((this.parentPanel.categoryPanel.getY() + this.yOffset + 3) * 2.0F),
            -1
         );
      GL11.glPopMatrix();
   }

   @Override
   public void drawScreen(int var1, int var2, int var3) {
      this.dragging = false;
   }

   public boolean isOverLeftHalf(int var1, int var2) {
      return var1 > this.sliderX && var1 < this.sliderX + this.parentPanel.categoryPanel.getWidth() / 2 + 1 && var2 > this.labelY && var2 < this.labelY + 16;
   }

   @Override
   public void setY(int var1) {
      this.yOffset = var1;
   }

   @Override
   public int getHeight() {
      return 0;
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

   @Override
   public void keyTyped(char var1, int var2) {
   }

   @Override
   public void updateMousePosition(int var1, int var2) {
      this.labelY = this.parentPanel.categoryPanel.getY() + this.yOffset;
      this.sliderX = this.parentPanel.categoryPanel.getX();
      double var3 = Math.min(this.parentPanel.categoryPanel.getWidth() - 8, Math.max(0, var1 - this.sliderX));
      this.sliderFillWidth = (this.parentPanel.categoryPanel.getWidth() - 8)
         * (this.setting.getValue() - this.setting.getMinValue())
         / (this.setting.getMaxValue() - this.setting.getMinValue());
      if (this.dragging) {
         if (var3 != 0.0) {
            double var5 = round(
               var3 / (this.parentPanel.categoryPanel.getWidth() - 8) * (this.setting.getMaxValue() - this.setting.getMinValue()) + this.setting.getMinValue(),
               2
            );
            this.setting.setValue(var5);
         } else {
            this.setting.setValue(this.setting.getMinValue());
         }
      }
   }

   public boolean isOverRightHalf(int var1, int var2) {
      return var1 > this.sliderX + this.parentPanel.categoryPanel.getWidth() / 2
         && var1 < this.sliderX + this.parentPanel.categoryPanel.getWidth()
         && var2 > this.labelY
         && var2 < this.labelY + 16;
   }

   public NumberSettingComponent(NumberSetting var1, ModuleSettingsPanel var2, int var3) {
      this.sliderWidth = 84;
      this.setting = var1;
      this.parentPanel = var2;
      this.sliderX = var2.categoryPanel.getX() + var2.categoryPanel.getWidth();
      this.labelY = var2.categoryPanel.getY() + var2.yOffset;
      this.yOffset = var3;
   }
}
