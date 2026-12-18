import java.awt.Color;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiInventory;

public class ClickGuiScreen extends GuiScreen {
   public ArrayList<CategoryPanel> categoryPanels;
   public Terminal terminal = new Terminal();
   public ScheduledFuture<?> scheduledTask;
   public Animator lineAnimator;
   public Animator backgroundAnimator;
   public Animator expandAnimator;
   public Animator inventoryAnimator;

   public boolean doesGuiPauseGame() {
      return false;
   }

   public void drawScreen(int var1, int var2, float var3) {
      Object var4 = null;
      VersionInfo var5 = new VersionInfo("awcdjn1uhc2198312c312", "c12kjne1uhc91321", 382);
      drawRect(0, 0, this.width, this.height, (int)(this.backgroundAnimator.animate(0.0F, 0.7F, 2) * 255.0F) << 24);
      int var6 = this.height / 4;
      int var7 = this.width / 2;
      int var8 = 30 - this.expandAnimator.animateInt(0, 30, 3);
      this.drawCenteredString(this.fontRendererObj, "r", var7 + 1 - var8, var6 - 25, ClientUtils.rainbowColorWithOffset(2L, 1500L));
      this.drawCenteredString(this.fontRendererObj, "a", var7 - var8, var6 - 15, ClientUtils.rainbowColorWithOffset(2L, 1200L));
      this.drawCenteredString(this.fontRendererObj, "v", var7 - var8, var6 - 5, ClientUtils.rainbowColorWithOffset(2L, 900L));
      this.drawCenteredString(this.fontRendererObj, "e", var7 - var8, var6 + 5, ClientUtils.rainbowColorWithOffset(2L, 600L));
      this.drawCenteredString(this.fontRendererObj, "n", var7 - var8, var6 + 15, ClientUtils.rainbowColorWithOffset(2L, 300L));
      this.drawCenteredString(this.fontRendererObj, "b+", var7 + 1 + var8, var6 + 30, ClientUtils.rainbowColorWithOffset(2L, 0L));
      float var9 = 4890.0F;
      if (!var5.isNewerThan((VersionInfo)var4)) {
         this.mc
            .fontRendererObj
            .drawString(
               "Raven B+ v" + var4 + " | Config: " + RavenClient.configFileManager.getCurrentConfig().getName(),
               4,
               this.height - 3 - this.mc.fontRendererObj.FONT_HEIGHT,
               ClientUtils.rainbowHsbColor(10, 14, var9)
            );
      } else {
         int var10 = 2;
         int var11 = 1;

         for (int var12 = RavenClient.splashLines.length - 1; var12 >= 0; var12--) {
            String var13 = RavenClient.splashLines[var12];
            this.mc
               .fontRendererObj
               .drawString(
                  var13,
                  var7 - this.fontRendererObj.getStringWidth(var13) / 2,
                  this.height - this.fontRendererObj.FONT_HEIGHT * var11 - var10,
                  ClientUtils.rainbowHsbColor(10, 28, var9)
               );
            var11++;
            var10 += 2;
         }
      }

      this.drawVerticalLine(var7 - 10 - var8, var6 - 30, var6 + 43, Color.white.getRGB());
      this.drawVerticalLine(var7 + 10 + var8, var6 - 30, var6 + 43, Color.white.getRGB());
      if (this.lineAnimator != null) {
         int var15 = this.lineAnimator.animateInt(0, 20, 2);
         this.drawHorizontalLine(var7 - 10, var7 - 10 + var15, var6 - 29, -1);
         this.drawHorizontalLine(var7 + 10, var7 + 10 - var15, var6 + 42, -1);
      }

      for (CategoryPanel var17 : this.categoryPanels) {
         var17.render(this.fontRendererObj);
         var17.drag(var1, var2);

         for (GuiComponent var14 : var17.getComponents()) {
            var14.updateMousePosition(var1, var2);
         }
      }

      GuiInventory.drawEntityOnScreen(
         this.width + 15 - this.inventoryAnimator.animateInt(0, 40, 2),
         this.height - 19 - this.fontRendererObj.FONT_HEIGHT,
         40,
         this.width - 25 - var1,
         this.height - 50 - var2,
         this.mc.thePlayer
      );
      this.terminal.updateMousePosition(var1, var2);
      this.terminal.render();
   }

   public ArrayList<CategoryPanel> getCategoryList() {
      return this.categoryPanels;
   }

   public void mouseReleased(int var1, int var2, int var3) {
      this.terminal.drawScreen(var1, var2, var3);
      if (!this.terminal.isMouseOver(var1, var2)) {
         if (var3 != 0) {
            if (RavenClient.clientConfig != null) {
               RavenClient.clientConfig.saveConfig();
            }
         } else {
            for (CategoryPanel var5 : this.categoryPanels) {
               var5.setDragging(false);
            }

            for (CategoryPanel var9 : this.categoryPanels) {
               if (var9.isExpanded() && !var9.getComponents().isEmpty()) {
                  for (GuiComponent var7 : var9.getComponents()) {
                     var7.drawScreen(var1, var2, var3);
                  }
               }
            }
         }
      }
   }

   public void mouseClicked(int var1, int var2, int var3) {
      Iterator var4 = this.categoryPanels.iterator();
      this.terminal.mouseClicked(var1, var2, var3);
      if (!this.terminal.isMouseOver(var1, var2)) {
         while (var4.hasNext()) {
            CategoryPanel var5 = (CategoryPanel)var4.next();
            if (var5.isOverHeader(var1, var2) && !var5.isOverPinButton(var1, var2) && !var5.isOverExpandButton(var1, var2) && var3 == 0) {
               var5.setDragging(true);
               var5.dragOffsetX = var1 - var5.getX();
               var5.dragOffsetY = var2 - var5.getY();
            }

            if (var5.isOverExpandButton(var1, var2) && var3 == 0) {
               var5.setExpanded(!var5.isExpanded());
            }

            if (var5.isOverPinButton(var1, var2) && var3 == 0) {
               var5.setPinned(!var5.isPinned());
            }

            if (var5.isExpanded() && !var5.getComponents().isEmpty()) {
               for (GuiComponent var7 : var5.getComponents()) {
                  var7.mouseClicked(var1, var2, var3);
               }
            }
         }
      }
   }

   public void keyTyped(char var1, int var2) {
      this.terminal.keyTyped(var1, var2);
      if (var2 == 1) {
         this.mc.displayGuiScreen(null);
      } else {
         for (CategoryPanel var4 : this.categoryPanels) {
            if (var4.isExpanded() && !var4.getComponents().isEmpty()) {
               for (GuiComponent var6 : var4.getComponents()) {
                  var6.keyTyped(var1, var2);
               }
            }
         }
      }
   }

   public void initMain() {
      (this.expandAnimator = this.inventoryAnimator = this.backgroundAnimator = new Animator(500.0F)).reset();
      this.scheduledTask = RavenClient.getExecutor().schedule(this::startLineAnimation, 650L, TimeUnit.MILLISECONDS);
   }

   void startLineAnimation() {
      (this.lineAnimator = new Animator(650.0F)).reset();
   }

   public void initGui() {
      super.initGui();
   }

   public ClickGuiScreen() {
      this.categoryPanels = new ArrayList<>();
      int var1 = 5;
      ModuleCategory[] var2;
      int var3 = (var2 = ModuleCategory.getValues()).length;

      for (int var4 = 0; var4 < var3; var4++) {
         ModuleCategory var5 = var2[var4];
         CategoryPanel var6 = new CategoryPanel(var5);
         var6.setY(var1);
         this.categoryPanels.add(var6);
         var1 += 20;
      }

      this.terminal.setPosition(5, var1);
      this.terminal.setSize(138, 103);
   }
}
