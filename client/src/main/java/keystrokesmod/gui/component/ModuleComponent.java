package keystrokesmod.gui.component;

import java.awt.Color;
import java.util.ArrayList;
import keystrokesmod.module.Module;
import keystrokesmod.module.client.Gui;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.Setting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.module.setting.TextSetting;
import keystrokesmod.unnamed.CategoryPanel;
import keystrokesmod.unnamed.ProfileManager;
import keystrokesmod.unnamed.Render2DUtils;
import keystrokesmod.unnamed.RenderUtils;
import keystrokesmod.unnamed.SmoothTimer;
import org.lwjgl.opengl.GL11;

public class ModuleComponent extends GuiComponent {
   public float baseHeight = 16.0F;
   public boolean hovered;
   public SmoothTimer animation;
   public boolean opening;
   public float renderYOffset;
   public long animationDuration = 200L;
   public double hoverFadeDuration;
   public ArrayList<GuiComponent> components;
   public double toggleFadeDuration = 75.0;
   public Module module;
   public CategoryPanel panel;
   public boolean wasHovered;
   public boolean closing;
   public long hoverEndTime;
   public boolean expanded;
   public int yPosition;

   public void render(int var1, int var2, float var3) {
      int var4;
      if (!this.module.isEnabled()) {
         if (this.module.hasProfile() && this.module.getProfile() == ProfileManager.selectedProfile) {
            var4 = !ProfileManager.profileDirty ? Gui.activeTextColor.rgb : Gui.modifiedProfileColor.rgb;
         } else if (this.module.hasScript() && this.module.getScript().failed) {
            var4 = Gui.errorTextColor.rgb;
         } else if (this.module.lastDisabledTime <= 0L) {
            var4 = Gui.inactiveTextColor.rgb;
         } else {
            double var5 = 1.0 - Math.min(1.0, (System.currentTimeMillis() - this.module.lastDisabledTime) / this.toggleFadeDuration);
            if (var5 == 0.0) {
               this.module.lastDisabledTime = 0L;
            }

            var4 = Render2DUtils.lerpColor(Gui.activeTextColor.awtColor, Gui.inactiveTextColor.awtColor, var5).getRGB();
         }
      } else if (this.module.lastEnabledTime <= 0L) {
         var4 = Gui.activeTextColor.rgb;
      } else {
         double var12 = 1.0 - Math.min(1.0, (System.currentTimeMillis() - this.module.lastEnabledTime) / this.toggleFadeDuration);
         if (var12 == 0.0) {
            this.module.lastEnabledTime = 0L;
         }

         var4 = Render2DUtils.lerpColor(Gui.inactiveTextColor.awtColor, Gui.activeTextColor.awtColor, var12).getRGB();
      }

      GL11.glPushMatrix();
      this.wasHovered = this.hovered;
      this.hovered = this.isMouseOver(var1, var2);
      int var13 = 90;
      int var6;
      if (!this.hovered) {
         if (this.wasHovered) {
            this.hoverEndTime = System.currentTimeMillis();
         }

         if (this.hoverEndTime <= 0L) {
            var6 = 0;
         } else {
            double var7 = Math.max(0.0, 1.0 - (System.currentTimeMillis() - this.hoverEndTime) / this.hoverFadeDuration);
            if (var7 == 0.0) {
               this.hoverEndTime = 0L;
            }

            var6 = RenderUtils.clampAlpha((int)(var7 * var13));
         }
      } else {
         var6 = var13;
      }

      if (var6 > 0) {
         int var14 = RenderUtils.withAlpha(Color.black.getRGB(), var6);
         Render2DUtils.drawRect(this.getLeft(), this.getTop() + 1, this.getRight(), this.getBottom(), var14);
      }

      float var15 = this.panel.getX() + this.panel.getWidth() / 2.0F - mc.fontRendererObj.getStringWidth(this.module.getName()) / 2.0F;
      float var8 = this.panel.getY() + this.renderYOffset + 4.0F;
      mc.fontRendererObj.drawStringWithShadow(this.module.getName(), var15, var8, var4);
      GL11.glPopMatrix();
      if ((this.expanded || this.closing) && !this.components.isEmpty()) {
         float var9 = var3 - this.baseHeight + this.getHeight();

         for (GuiComponent var11 : this.components) {
            if (var3 + var11.getHeight() - 4.0F > var9) {
               break;
            }

            var11.render(var1, var2);
            var3 += var11.getHeight();
         }
      }
   }

   @Override
   public void keyTyped(char var1, int var2) {
      for (GuiComponent var4 : this.components) {
         var4.keyTyped(var1, var2);
      }
   }

   @Override
   public void mouseReleased(int var1, int var2, int var3) {
      for (GuiComponent var5 : this.components) {
         var5.mouseReleased(var1, var2, var3);
      }
   }

   boolean isMouseOver(int var1, int var2) {
      return var1 > this.getLeft() && var1 < this.getRight() && var2 > this.getTop() && var2 < this.getBottom();
   }

   int getBottom() {
      return this.panel.getY() + 16 + this.yPosition;
   }

   int getTop() {
      return this.panel.getY() + this.yPosition - 1;
   }

   @Override
   public void updateBounds(int var1, int var2) {
      if (!this.components.isEmpty()) {
         for (GuiComponent var4 : this.components) {
            var4.updateBounds(var1, var2);
         }
      }
   }

   int getRight() {
      return this.panel.getX() + this.panel.getWidth() + 1;
   }

   @Override
   public float getHeight() {
      float var1 = this.baseHeight;
      if (this.expanded || this.closing) {
         for (GuiComponent var3 : this.components) {
            var1 += var3.getHeight();
         }

         if (this.animation != null) {
            if (!this.opening) {
               if (this.closing) {
                  float var4 = this.baseHeight + (var1 - this.animation.interpolate(this.baseHeight, var1, 2));
                  if (var4 == this.baseHeight) {
                     this.closing = false;
                  }

                  var1 = var4;
               }
            } else {
               float var5 = this.animation.interpolate(this.baseHeight, var1, 2);
               if (var5 == var1) {
                  this.opening = false;
               }

               var1 = var5;
            }
         }
      }

      return var1;
   }

   @Override
   public void setYPosition(float var1) {
      this.yPosition = (int)var1;
      this.renderYOffset = var1;
      int var2 = this.yPosition + 16;

      for (GuiComponent var4 : this.components) {
         var4.setYOffset(var2);
         var2 = (int)(var2 + var4.getHeight());
      }
   }

   public ModuleComponent(Module var1, CategoryPanel var2, int var3) {
      this.hoverFadeDuration = 150.0;
      this.module = var1;
      this.panel = var2;
      this.yPosition = var3;
      this.components = new ArrayList<>();
      int var4 = var3 + 12;
      if (!var1.getSettings().isEmpty()) {
         for (Setting var6 : var1.getSettings()) {
            GuiComponent var7 = null;
            if (!(var6 instanceof SliderSetting)) {
               if (!(var6 instanceof ButtonSetting)) {
                  if (var6 instanceof TextSetting) {
                     TextSetting var8 = (TextSetting)var6;
                     var7 = new LabelComponent(var8, this, var4);
                  }
               } else {
                  ButtonSetting var9 = (ButtonSetting)var6;
                  var7 = new BooleanSettingComponent(var1, var9, this, var4);
               }
            } else {
               SliderSetting var10 = (SliderSetting)var6;
               var7 = new SliderComponent(var10, this, var4);
            }

            if (var7 != null) {
               var4 = (int)(var4 + var7.getHeight());
               this.components.add(var7);
            }
         }
      }

      this.components.add(new ModuleBindComponent(this, var1, var4));
   }

   public void toggleExpanded() {
      if (!(this.expanded = !this.expanded)) {
         this.opening = false;
         this.closing = true;
      } else {
         this.opening = true;
         this.closing = false;
      }

      if (this.animation == null) {
         this.animation = new SmoothTimer((float)this.animationDuration);
      }

      this.animation.reset();
      this.panel.updateLayout();
   }

   @Override
   public boolean mouseClicked(int var1, int var2, int var3) {
      if (this.panel.opening || this.panel.closing) {
         return false;
      }

      if (var3 == 0 && this.hovered) {
         this.module.toggle();
         return true;
      }

      if (var3 == 1 && this.hovered) {
         this.toggleExpanded();
         return true;
      }

      if (!this.opening && !this.closing) {
         for (GuiComponent var5 : this.components) {
            if (var5.mouseClicked(var1, var2, var3)) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   int getLeft() {
      return this.panel.getX() - 1;
   }
}
