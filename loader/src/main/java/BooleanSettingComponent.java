import java.awt.Color;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import org.lwjgl.opengl.GL11;

public class BooleanSettingComponent implements GuiComponent {
   public BooleanSetting setting;
   public int boxColor;
   public ModuleBase module;
   public int boxSize;
   public int yOffset;
   public int rowX;
   public int enabledTextColor = new Color(20, 255, 0).getRGB();
   public int rowY;
   public ModuleSettingsPanel parentPanel;

   public static void enableRectGlState() {
      GL11.glDisable(2929);
      GL11.glDisable(3553);
      GL11.glBlendFunc(770, 771);
      GL11.glDepthMask(true);
      GL11.glEnable(2848);
      GL11.glHint(3154, 4354);
      GL11.glHint(3155, 4354);
   }

   public boolean isMouseOver(int var1, int var2) {
      return var1 > this.rowX && var1 < this.rowX + this.parentPanel.categoryPanel.getWidth() && var2 > this.rowY && var2 < this.rowY + 11;
   }

   @Override
   public void render() {
      if (ModuleGui.theme.getValue() == 4.0) {
         Gui.drawRect(
            this.parentPanel.categoryPanel.getX() + 4,
            this.parentPanel.categoryPanel.getY() + this.yOffset + 4,
            this.parentPanel.categoryPanel.getX() + 4 + this.boxSize,
            this.parentPanel.categoryPanel.getY() + this.yOffset + 4 + this.boxSize,
            this.boxColor
         );
         if (this.setting.isEnabled()) {
            Gui.drawRect(
               this.parentPanel.categoryPanel.getX() + 5,
               this.parentPanel.categoryPanel.getY() + this.yOffset + 5,
               this.parentPanel.categoryPanel.getX() + 5 + this.boxSize - 2,
               this.parentPanel.categoryPanel.getY() + this.yOffset + 5 + this.boxSize - 2,
               this.enabledTextColor
            );
         }
      }

      GL11.glPushMatrix();
      GL11.glScaled(0.5, 0.5, 0.5);
      if (ModuleGui.theme.getValue() != 4.0) {
         Minecraft.getMinecraft()
            .fontRendererObj
            .drawString(
               !this.setting.isEnabled() ? "[-]  " + this.setting.getName() : "[+]  " + this.setting.getName(),
               (this.parentPanel.categoryPanel.getX() + 4) * 2,
               (this.parentPanel.categoryPanel.getY() + this.yOffset + 5) * 2,
               !this.setting.isEnabled() ? -1 : this.enabledTextColor,
               false
            );
      } else {
         Minecraft.getMinecraft()
            .fontRendererObj
            .drawString(
               !this.setting.isEnabled() ? "     " + this.setting.getName() : "     " + this.setting.getName(),
               (this.parentPanel.categoryPanel.getX() + 4) * 2,
               (this.parentPanel.categoryPanel.getY() + this.yOffset + 5) * 2,
               !this.setting.isEnabled() ? -1 : this.enabledTextColor,
               false
            );
      }

      GL11.glPopMatrix();
   }

   @Override
   public void mouseClicked(int var1, int var2, int var3) {
      if (this.isMouseOver(var1, var2) && var3 == 0 && this.parentPanel.expanded) {
         this.setting.toggle();
         this.module.onSettingClick(this.setting);
      }
   }

   @Override
   public void updateMousePosition(int var1, int var2) {
      this.rowY = this.parentPanel.categoryPanel.getY() + this.yOffset;
      this.rowX = this.parentPanel.categoryPanel.getX();
   }

   @Override
   public int getHeight() {
      return 0;
   }

   public static void drawFilledRect(float var0, float var1, float var2, float var3, int var4) {
      enableRectGlState();
      setShadowColor(var4);
      drawQuad(var0, var1, var2, var3);
      restoreRectGlState();
   }

   @Override
   public void setY(int var1) {
      this.yOffset = var1;
   }

   @Override
   public void drawScreen(int var1, int var2, int var3) {
   }

   public static void drawQuad(float var0, float var1, float var2, float var3) {
      GL11.glBegin(7);
      GL11.glVertex2f(var0, var3);
      GL11.glVertex2f(var2, var3);
      GL11.glVertex2f(var2, var1);
      GL11.glVertex2f(var0, var1);
      GL11.glEnd();
   }

   public static void setShadowColor(int var0) {
      float var1 = (var0 >> 24 & 0xFF) / 350.0F;
      GL11.glColor4f(0.0F, 0.0F, 0.0F, var1);
   }

   public BooleanSettingComponent(ModuleBase var1, BooleanSetting var2, ModuleSettingsPanel var3, int var4) {
      this.boxColor = new Color(169, 169, 169).getRGB();
      this.boxSize = 6;
      this.module = var1;
      this.setting = var2;
      this.parentPanel = var3;
      this.rowX = var3.categoryPanel.getX() + var3.categoryPanel.getWidth();
      this.rowY = var3.categoryPanel.getY() + var3.yOffset;
      this.yOffset = var4;
   }

   @Override
   public void keyTyped(char var1, int var2) {
   }

   public static void restoreRectGlState() {
      GL11.glEnable(3553);
      GL11.glEnable(2929);
      GL11.glDisable(2848);
      GL11.glHint(3154, 4352);
      GL11.glHint(3155, 4352);
   }
}
