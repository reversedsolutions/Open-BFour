package keystrokesmod.unnamed;

import java.util.ArrayList;
import keystrokesmod.gui.component.GuiComponent;
import keystrokesmod.gui.component.ModuleComponent;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.client.Gui;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;

public class CategoryPanel {
   public boolean dragging;
   public float scrollOffset;
   public int width;
   public ArrayList<GuiComponent> components;
   public float maxHeightFactor;
   public int componentY;
   public int dragOffsetX;
   public SmoothTimer openAnimation;
   public SmoothTimer scrollAnimation;
   public boolean closing;
   public float contentHeight;
   public boolean opening;
   public int dragOffsetY;
   public int x;
   public long animationDuration = 400L;
   public float scale = 0.5F;
   public float inverseScale = 1.0F / this.scale;
   public Category category;
   public float currentScroll;
   public int y;
   public int headerHeight;
   public boolean expanded;

   public void removeComponent(Module var1, ModuleComponent var2) {
      this.getComponents().remove(var2);
      ModuleManager.unregisterModule(var1);
      this.componentY = (int)(this.componentY - var2.baseHeight);
      this.updateLayout();
   }

   public boolean isHovered(int var1, int var2) {
      return var1 >= this.x && var1 <= this.x + this.width && var2 >= this.y && var2 <= this.y + this.headerHeight;
   }

   public boolean isHoveredContent(int var1, int var2) {
      return var1 >= this.x && var1 <= this.x + this.width && var2 >= this.y + this.headerHeight && var2 <= this.y + this.headerHeight + this.contentHeight;
   }

   public CategoryPanel(Category var1) {
      this.maxHeightFactor = 0.8F;
      this.components = new ArrayList<>();
      this.category = var1;
      this.width = 92;
      this.x = 5;
      this.y = 5;
      this.headerHeight = 13;
      this.componentY = this.headerHeight + 3;
      this.dragOffsetX = 0;
      this.expanded = false;
      this.dragging = false;

      for (Module var3 : KeystrokesMod.moduleRegistry.getModuleManager().getModules()) {
         if (var3.getCategory() == var1) {
            this.addComponent(var3);
         }
      }
   }

   public void setX(int var1) {
      this.x = var1;
   }

   public void render(FontRenderer var1, int var2, int var3) {
      this.width = 92;
      boolean var4 = false;
      if ((this.expanded || this.closing) && !this.components.isEmpty()) {
         float var5 = 0.0F;
         float var6 = 2.0F;
         float var7 = var6;

         for (GuiComponent var10 : this.components) {
            var6 += var10.getHeight();
         }

         this.contentHeight = var6;
         var6 = Math.min(var6, RenderUtils.scaledHeight * this.maxHeightFactor);
         if (this.openAnimation != null) {
            if (!this.opening) {
               if (!this.closing) {
                  var5 = var6;
               } else {
                  float var8 = var6 - this.openAnimation.interpolate(var5, var6, 2);
                  if (var8 == var5) {
                     this.closing = false;
                  }

                  var5 = var8;
               }
            } else {
               float var18 = this.openAnimation.interpolate(var5, var6, 2);
               if (var18 == var6) {
                  this.opening = false;
               }

               var5 = var18;
            }
         }

         int var19 = this.y + this.headerHeight + 3;
         int var20 = (int)(var19 + Math.floor(var5));
         Render2DUtils.drawRoundedRectColor(
            this.x - 2, this.y, this.x + this.width + 2, var19 + var5, 10.0F, Gui.backgroundColor, Gui.moduleEnabledGradientStart, Gui.moduleEnabledGradientEnd
         );
         GL11.glPushMatrix();
         GL11.glEnable(3089);
         GL11.glScissor(
            (this.x - 1) * RenderUtils.scaleFactor,
            Gui.mc.displayHeight - var20 * RenderUtils.scaleFactor,
            (this.width + 2) * RenderUtils.scaleFactor,
            (var20 - var19) * RenderUtils.scaleFactor
         );

         for (GuiComponent var12 : this.components) {
            ModuleComponent var13 = (ModuleComponent)var12;
            var13.render(var2, var3, var7 + var13.baseHeight);
            var7 += var13.getHeight();
         }

         GL11.glDisable(3089);
         GL11.glPopMatrix();
         float var21 = Math.min(this.contentHeight, RenderUtils.scaledHeight * this.maxHeightFactor);
         this.scrollOffset = Math.max(var21 - this.contentHeight, Math.min(0.0F, this.scrollOffset));
         if (this.scrollAnimation != null && this.currentScroll != this.scrollOffset) {
            if (!(this.currentScroll > this.scrollOffset)) {
               if (this.scrollOffset != 0.0F) {
                  this.currentScroll = this.scrollAnimation.interpolate(this.currentScroll, this.scrollOffset, 0);
               } else {
                  this.currentScroll = this.currentScroll + this.scrollAnimation.interpolate(this.scrollOffset, -this.currentScroll, 0);
               }
            } else {
               this.currentScroll = this.currentScroll - this.scrollAnimation.interpolate(0.0F, this.currentScroll - this.scrollOffset, 0);
            }
         }

         this.updateLayout();
         var4 = true;
      } else if (!this.isHovered(var2, var3)) {
         Render2DUtils.drawRoundedRectColor(
            this.x - 2,
            this.y,
            this.x + this.width + 2,
            this.y + this.headerHeight + 3,
            10.0F,
            Gui.backgroundColor,
            Gui.moduleDisabledGradientStart,
            Gui.moduleDisabledGradientEnd
         );
      } else {
         Render2DUtils.drawRoundedRectColor(
            this.x - 2,
            this.y,
            this.x + this.width + 2,
            this.y + this.headerHeight + 3,
            10.0F,
            Gui.backgroundColor,
            Gui.moduleEnabledGradientStart,
            Gui.moduleEnabledGradientEnd
         );
         var4 = true;
      }

      GL11.glPushMatrix();
      float var14 = 13.5F;
      if (this.openAnimation != null) {
         float var16 = this.getWidth() / 2.0F - Gui.mc.fontRendererObj.getStringWidth(this.category.name()) / 2.0F;
         if (!this.opening) {
            if (!this.closing) {
               if (this.expanded) {
                  var14 = var16;
               }
            } else {
               var14 = var14 + var16 - this.openAnimation.interpolate(var14, var16, 2);
            }
         } else {
            var14 = this.openAnimation.interpolate(var14, var16, 2);
         }
      }

      var1.drawString(this.category.name(), this.x + var14, this.y + 4, Gui.labelTextColor.rgb, false);
      GlStateManager.scale(this.scale, this.scale, this.scale);
      ItemStack var17 = !var4 ? this.category.icon : this.category.enchantedIcon;
      RenderUtils.drawItemStack(var17, (this.x + 2) * this.inverseScale, (this.y + 4) * this.inverseScale);
      GL11.glPopMatrix();
   }

   public void setDragging(boolean var1) {
      this.dragging = var1;
   }

   public void setExpanded(boolean var1) {
      if (!(this.expanded = var1)) {
         this.opening = false;
         this.closing = true;
      } else {
         this.opening = true;
         this.closing = false;
      }

      if (this.openAnimation == null) {
         this.openAnimation = new SmoothTimer((float)this.animationDuration);
      }

      this.openAnimation.reset();
   }

   public void onMouseDrag(int var1, int var2) {
      if (this.dragging) {
         this.setX(var1 - this.dragOffsetX);
         this.setY(var2 - this.dragOffsetY);
      }
   }

   public void setY(int var1) {
      this.y = var1;
   }

   public void onScroll(int var1, int var2, int var3) {
      if (this.isHoveredContent(var1, var2)) {
         if (this.scrollAnimation == null) {
            this.scrollAnimation = new SmoothTimer(1000.0F);
         }

         this.scrollAnimation.reset();
         this.scrollOffset = (float)(this.scrollOffset + var3 * Gui.scrollSpeed.getValue());
      }
   }

   public ArrayList<GuiComponent> getComponents() {
      return this.components;
   }

   public void updateLayout() {
      float var1 = this.headerHeight + this.currentScroll + 3.0F;
      this.contentHeight = 2.0F;

      for (GuiComponent var3 : this.components) {
         var3.setYPosition(var1);
         var1 += var3.getHeight();
         this.contentHeight = this.contentHeight + var3.getHeight();
      }
   }

   public void addComponent(Module var1) {
      ModuleComponent var2 = new ModuleComponent(var1, this, this.componentY);
      this.getComponents().add(var2);
      if (var1.hasProfile() || var1.hasScript()) {
         ModuleManager.registerModule(var1);
      }

      this.componentY = (int)(this.componentY + var2.baseHeight);
      this.updateLayout();
   }

   public int getX() {
      return this.x;
   }

   public int getY() {
      return this.y;
   }

   public boolean isHoveredExpandButton(int var1, int var2) {
      return var1 >= this.x && var1 <= this.x + 11 && var2 >= this.y + 2 && var2 <= this.y + this.headerHeight + 1;
   }

   public int getWidth() {
      return this.width;
   }
}
