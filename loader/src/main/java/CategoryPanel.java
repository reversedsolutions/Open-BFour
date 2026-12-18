import java.awt.Color;
import java.util.ArrayList;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import org.lwjgl.opengl.GL11;

public class CategoryPanel {
   public ArrayList<GuiComponent> components = new ArrayList<>();
   public double arrowXOffset;
   public boolean expanded;
   public int x;
   public boolean dragging;
   public int dragOffsetY;
   public int hueSpeed;
   public int width;
   public boolean customTitle = false;
   public int dragOffsetX;
   public double arrowYOffset;
   public ModuleCategory category;
   public boolean pinned = false;
   public String customTitleText;
   public int height;
   public int y;

   public void setY(int var1) {
      this.y = var1;
      if (RavenClient.clientConfig != null) {
         RavenClient.clientConfig.saveConfig();
      }
   }

   public void setPosition(int var1, int var2) {
      this.x = var1;
      this.y = var2;
   }

   public int getX() {
      return this.x;
   }

   public void setPinned(boolean var1) {
      this.pinned = var1;
   }

   public void drag(int var1, int var2) {
      if (this.dragging) {
         this.setX(var1 - this.dragOffsetX);
         this.setY(var2 - this.dragOffsetY);
      }
   }

   public int getWidth() {
      return this.width;
   }

   public String getComponentsString() {
      return String.valueOf(this.components);
   }

   public void render(FontRenderer var1) {
      this.width = 92;
      if (!this.components.isEmpty() && this.expanded) {
         int var2 = 0;

         for (GuiComponent var3 : this.components) {
            var2 += var3.getHeight();
         }

         Gui.drawRect(
            this.x - 1,
            this.y,
            this.x + this.width + 1,
            this.y + this.height + var2 + 4,
            new Color(0, 0, 0, (int)(ModuleGui.backgroundOpacity.getValue() / 100.0 * 255.0)).getRGB()
         );
      }

      if (ModuleGui.categoryBackground.isEnabled()) {
         BooleanSettingComponent.drawFilledRect(this.x - 2, this.y, this.x + this.width + 2, this.y + this.height + 3, -1);
      }

      var1.drawString(
         !this.customTitle ? this.category.name() : this.customTitleText,
         this.x + 2,
         this.y + 4,
         Color.getHSBColor((float)(System.currentTimeMillis() % (7500L / this.hueSpeed)) / (7500.0F / this.hueSpeed), 1.0F, 1.0F).getRGB(),
         false
      );
      if (!this.customTitle) {
         GL11.glPushMatrix();
         var1.drawString(!this.expanded ? "+" : "-", (float)(this.x + this.arrowXOffset), (float)(this.y + this.arrowYOffset), Color.white.getRGB(), false);
         GL11.glPopMatrix();
         if (this.expanded && !this.components.isEmpty()) {
            for (GuiComponent var6 : this.components) {
               var6.render();
            }
         }
      }
   }

   public boolean isPinned() {
      return this.pinned;
   }

   public boolean isOverHeader(int var1, int var2) {
      return var1 >= this.x && var1 <= this.x + this.width && var2 >= this.y && var2 <= this.y + this.height;
   }

   public CategoryPanel(ModuleCategory var1) {
      this.category = var1;
      this.width = 92;
      this.x = 5;
      this.y = 5;
      this.height = 13;
      this.dragOffsetX = 0;
      this.expanded = false;
      this.dragging = false;
      this.hueSpeed = 3;
      int var2 = this.height + 3;
      this.arrowXOffset = 80.0;
      this.arrowYOffset = 4.5;

      for (ModuleBase var4 : RavenClient.moduleManager.getModulesByCategory(this.category)) {
         ModuleSettingsPanel var5 = new ModuleSettingsPanel(var4, this, var2);
         this.components.add(var5);
         var2 += 16;
      }
   }

   public void setDragging(boolean var1) {
      this.dragging = var1;
   }

   public void refreshLayout() {
      int var1 = this.height + 3;

      for (GuiComponent var2 : this.components) {
         var2.setY(var1);
         var1 += var2.getHeight();
      }
   }

   public void setX(int var1) {
      this.x = var1;
      if (RavenClient.clientConfig != null) {
         RavenClient.clientConfig.saveConfig();
      }
   }

   public boolean isExpanded() {
      return this.expanded;
   }

   public boolean isOverPinButton(int var1, int var2) {
      return var1 >= this.x + 92 - 13 && var1 <= this.x + this.width && var2 >= this.y + 2.0F && var2 <= this.y + this.height + 1;
   }

   public void setExpanded(boolean var1) {
      this.expanded = var1;
      if (RavenClient.clientConfig != null) {
         RavenClient.clientConfig.saveConfig();
      }
   }

   public boolean isOverExpandButton(int var1, int var2) {
      return var1 >= this.x + 77 && var1 <= this.x + this.width - 6 && var2 >= this.y + 2.0F && var2 <= this.y + this.height + 1;
   }

   public int getY() {
      return this.y;
   }

   public ArrayList<GuiComponent> getComponents() {
      return this.components;
   }
}
