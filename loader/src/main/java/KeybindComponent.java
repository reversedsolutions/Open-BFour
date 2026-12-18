import java.awt.Color;
import net.minecraft.client.Minecraft;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

public class KeybindComponent implements GuiComponent {
   public int x;
   public int y;
   public ModuleSettingsPanel parentPanel;
   public int yOffset;
   public boolean listeningForKey;

   @Override
   public void mouseClicked(int var1, int var2, int var3) {
      if (this.isHovered(var1, var2) && var3 == 0 && this.parentPanel.expanded) {
         this.listeningForKey = !this.listeningForKey;
      }
   }

   void drawLabel(String var1) {
      Minecraft.getMinecraft()
         .fontRendererObj
         .drawStringWithShadow(
            var1,
            (this.parentPanel.categoryPanel.getX() + 4) * 2,
            (this.parentPanel.categoryPanel.getY() + this.yOffset + 3) * 2,
            Color.HSBtoRGB((float)(System.currentTimeMillis() % 3750L) / 3750.0F, 0.8F, 0.8F)
         );
   }

   @Override
   public int getHeight() {
      return 16;
   }

   public boolean isHovered(int var1, int var2) {
      return var1 > this.x && var1 < this.x + this.parentPanel.categoryPanel.getWidth() && var2 > this.y - 1 && var2 < this.y + 12;
   }

   @Override
   public void keyTyped(char var1, int var2) {
      if (!this.parentPanel.module.getName().equalsIgnoreCase("AutoConfig") && this.listeningForKey) {
         if (var2 != 11) {
            this.parentPanel.module.setKeycode(var2);
         } else if (!(this.parentPanel.module instanceof ModuleGui)) {
            this.parentPanel.module.setKeycode(0);
         } else {
            this.parentPanel.module.setKeycode(54);
         }

         this.listeningForKey = false;
      }
   }

   @Override
   public void drawScreen(int var1, int var2, int var3) {
   }

   @Override
   public void setY(int var1) {
      this.yOffset = var1;
   }

   public KeybindComponent(ModuleSettingsPanel var1, int var2) {
      this.parentPanel = var1;
      this.x = var1.categoryPanel.getX() + var1.categoryPanel.getWidth();
      this.y = var1.categoryPanel.getY() + var1.yOffset;
      this.yOffset = var2;
   }

   @Override
   public void render() {
      GL11.glPushMatrix();
      GL11.glScaled(0.5, 0.5, 0.5);
      this.drawLabel(
         !this.listeningForKey ? NativeBridge.keyLabel + ": " + Keyboard.getKeyName(this.parentPanel.module.getKeycode()) : NativeBridge.listeningLabel
      );
      GL11.glPopMatrix();
   }

   @Override
   public void updateMousePosition(int var1, int var2) {
      boolean var3 = this.isHovered(var1, var2);
      this.y = this.parentPanel.categoryPanel.getY() + this.yOffset;
      this.x = this.parentPanel.categoryPanel.getX();
   }
}
