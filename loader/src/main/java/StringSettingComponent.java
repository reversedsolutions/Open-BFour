import java.awt.Color;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.GL11;

public class StringSettingComponent implements GuiComponent {
   public int textColor = new Color(226, 83, 47).getRGB();
   public ModuleSettingsPanel parentPanel;
   public int yOffset;
   public StringSetting setting;

   public StringSettingComponent(StringSetting var1, ModuleSettingsPanel var2, int var3) {
      this.setting = var1;
      this.parentPanel = var2;
      int var4 = var2.categoryPanel.getX() + var2.categoryPanel.getWidth();
      int var5 = var2.categoryPanel.getY() + var2.yOffset;
      this.yOffset = var3;
   }

   @Override
   public void render() {
      GL11.glPushMatrix();
      GL11.glScaled(0.5, 0.5, 0.5);
      Minecraft.getMinecraft()
         .fontRendererObj
         .drawString(
            this.setting.getValue(),
            (this.parentPanel.categoryPanel.getX() + 4) * 2,
            (this.parentPanel.categoryPanel.getY() + this.yOffset + 4) * 2,
            this.textColor,
            true
         );
      GL11.glPopMatrix();
   }

   @Override
   public void setY(int var1) {
      this.yOffset = var1;
   }

   @Override
   public void mouseClicked(int var1, int var2, int var3) {
   }

   @Override
   public int getHeight() {
      return 0;
   }

   @Override
   public void keyTyped(char var1, int var2) {
   }

   @Override
   public void drawScreen(int var1, int var2, int var3) {
   }

   @Override
   public void updateMousePosition(int var1, int var2) {
   }
}
