package keystrokesmod.gui.component;

import keystrokesmod.enums.ClientTheme;
import keystrokesmod.module.setting.TextSetting;
import org.lwjgl.opengl.GL11;

public class LabelComponent extends GuiComponent {
   public TextSetting setting;
   public int yOffset;
   public ModuleComponent moduleComponent;

   public LabelComponent(TextSetting var1, ModuleComponent var2, int var3) {
      this.setting = var1;
      this.moduleComponent = var2;
      this.yOffset = var3;
   }

   @Override
   public float getHeight() {
      return 12.0F;
   }

   @Override
   public void render(int var1, int var2) {
      GL11.glPushMatrix();
      GL11.glScaled(0.5, 0.5, 0.5);
      mc.fontRendererObj
         .drawString(
            this.setting.getText(),
            (this.moduleComponent.panel.getX() + 4) * 2,
            (this.moduleComponent.panel.getY() + this.yOffset + 4) * 2,
            ClientTheme.SKY.getRGB(0.0),
            true
         );
      GL11.glPopMatrix();
   }

   @Override
   public void setYOffset(int var1) {
      this.yOffset = var1;
   }
}
