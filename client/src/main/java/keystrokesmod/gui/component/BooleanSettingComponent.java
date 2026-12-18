package keystrokesmod.gui.component;

import java.awt.Color;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.unnamed.Render2DUtils;
import org.lwjgl.opengl.GL11;

public class BooleanSettingComponent extends GuiComponent {
   public int minX;
   public int yOffset;
   public double toggleFadeDuration;
   public int minY;
   public Module module;
   public Color enabledColor = new Color(20, 255, 0);
   public double disabledFadeDuration;
   public ButtonSetting setting;
   public ModuleComponent moduleComponent;

   @Override
   public boolean mouseClicked(int var1, int var2, int var3) {
      if (this.moduleComponent.expanded) {
         if (var3 == 0) {
            if (this.isMouseOver(var1, var2)) {
               this.setting.onClick();
               this.module.onSettingToggle(this.setting);
               return true;
            } else {
               return false;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   @Override
   public void render(int var1, int var2) {
      GL11.glPushMatrix();
      GL11.glScaled(0.5, 0.5, 0.5);
      float var3 = (this.moduleComponent.panel.getX() + 4) * 2;
      float var4 = (this.moduleComponent.panel.getY() + this.yOffset + 4) * 2;
      int var5;
      if (!this.setting.isDisabled()) {
         if (!this.setting.getValue()) {
            if (this.setting.lastDisabledTime <= 0L) {
               var5 = -1;
            } else {
               double var6 = 1.0 - Math.min(1.0, (System.currentTimeMillis() - this.setting.lastDisabledTime) / this.toggleFadeDuration);
               if (var6 == 0.0) {
                  this.setting.lastDisabledTime = 0L;
               }

               var5 = Render2DUtils.lerpColor(this.enabledColor, Color.WHITE, var6).getRGB();
            }
         } else if (this.setting.lastEnabledTime <= 0L) {
            var5 = this.enabledColor.getRGB();
         } else {
            double var8 = 1.0 - Math.min(1.0, (System.currentTimeMillis() - this.setting.lastEnabledTime) / this.toggleFadeDuration);
            if (var8 == 0.0) {
               this.setting.lastEnabledTime = 0L;
            }

            var5 = Render2DUtils.lerpColor(Color.WHITE, this.enabledColor, var8).getRGB();
         }
      } else if (this.setting.lastDisabledClickTime <= 0L) {
         var5 = -1;
      } else {
         double var9 = 1.0 - Math.min(1.0, (System.currentTimeMillis() - this.setting.lastDisabledClickTime) / this.disabledFadeDuration);
         if (var9 == 0.0) {
            this.setting.lastDisabledClickTime = 0L;
         }

         var5 = Render2DUtils.lerpColor(this.enabledColor, Color.WHITE, var9).getRGB();
      }

      mc.fontRendererObj.drawString(this.setting.getDisplayName(), var3, var4, var5, false);
      GL11.glPopMatrix();
   }

   @Override
   public float getHeight() {
      return 12.0F;
   }

   @Override
   public void updateBounds(int var1, int var2) {
      this.minX = this.moduleComponent.panel.getX();
      this.minY = this.moduleComponent.panel.getY() + this.yOffset;
   }

   public boolean isMouseOver(int var1, int var2) {
      return var1 > this.minX && var1 < this.minX + this.moduleComponent.panel.getWidth() && var2 > this.minY && var2 < this.minY + 11;
   }

   @Override
   public void setYOffset(int var1) {
      this.yOffset = var1;
   }

   public BooleanSettingComponent(Module var1, ButtonSetting var2, ModuleComponent var3, int var4) {
      this.toggleFadeDuration = 75.0;
      this.disabledFadeDuration = 175.0;
      this.module = var1;
      this.setting = var2;
      this.moduleComponent = var3;
      this.minX = var3.panel.getX() + var3.panel.getWidth();
      this.minY = var3.panel.getY() + var3.yPosition;
      this.yOffset = var4;
   }
}
