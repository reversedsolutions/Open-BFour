import java.awt.Color;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.GL11;

public class EnumSettingComponent implements GuiComponent {
   public EnumSetting setting;
   public boolean unusedFlagA;
   public int valueColor = new Color(30, 144, 255).getRGB();
   public int yOffset;
   public boolean unusedFlagB = false;
   public int labelY;
   public int rowX;
   public ModuleSettingsPanel parentPanel;

   @Override
   public int getHeight() {
      return 0;
   }

   @Override
   public void render() {
      GL11.glPushMatrix();
      GL11.glScaled(0.5, 0.5, 0.5);
      int var1 = (int)(Minecraft.getMinecraft().fontRendererObj.getStringWidth(this.setting.getName() + ": ") * 0.5);
      Minecraft.getMinecraft()
         .fontRendererObj
         .drawString(
            this.setting.getName() + ": ",
            (this.parentPanel.categoryPanel.getX() + 4) * 2,
            (this.parentPanel.categoryPanel.getY() + this.yOffset + 4) * 2,
            -1,
            true
         );
      Minecraft.getMinecraft()
         .fontRendererObj
         .drawString(
            String.valueOf(this.setting.getValue()),
            (this.parentPanel.categoryPanel.getX() + 4 + var1) * 2,
            (this.parentPanel.categoryPanel.getY() + this.yOffset + 4) * 2,
            this.valueColor,
            true
         );
      GL11.glPopMatrix();
   }

   @Override
   public void drawScreen(int var1, int var2, int var3) {
   }

   boolean isMouseOver(int var1, int var2) {
      return var1 > this.rowX && var1 < this.rowX + this.parentPanel.categoryPanel.getWidth() && var2 > this.labelY && var2 < this.labelY + 11;
   }

   public EnumSettingComponent(EnumSetting var1, ModuleSettingsPanel var2, int var3) {
      this.unusedFlagA = false;
      this.setting = var1;
      this.parentPanel = var2;
      this.rowX = var2.categoryPanel.getX() + var2.categoryPanel.getWidth();
      this.labelY = var2.categoryPanel.getY() + var2.yOffset;
      this.yOffset = var3;
   }

   @Override
   public void setY(int var1) {
      this.yOffset = var1;
   }

   @Override
   public void updateMousePosition(int var1, int var2) {
      this.labelY = this.parentPanel.categoryPanel.getY() + this.yOffset;
      this.rowX = this.parentPanel.categoryPanel.getX();
   }

   @Override
   public void mouseClicked(int var1, int var2, int var3) {
      if (this.isMouseOver(var1, var2)) {
         this.setting.cycleValue();
      }
   }

   @Override
   public void keyTyped(char var1, int var2) {
   }
}
