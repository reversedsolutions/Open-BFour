package keystrokesmod.gui.component;

import keystrokesmod.enums.ClientTheme;
import keystrokesmod.module.Module;
import keystrokesmod.module.client.Gui;
import keystrokesmod.unnamed.ModuleManager;
import keystrokesmod.unnamed.RenderUtils;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

public class ModuleBindComponent extends GuiComponent {
   public boolean cannotBind;
   public int defaultKey = 0;
   public int bindX;
   public boolean listening;
   public int bindY;
   public int yOffset;
   public static boolean keyListening;
   public ModuleComponent moduleComponent;
   public Module module;

   void drawBindText(String var1, String var2) {
      float var3 = (this.moduleComponent.panel.getX() + 4) * 2;
      float var4 = (this.moduleComponent.panel.getY() + this.yOffset + 3) * 2;
      if (var2 != null) {
         var1 = var1 + "'" + "§" + "e" + var2 + "§" + "r'";
      }

      mc.fontRendererObj
         .drawStringWithShadow(var1, var3, var4, !this.module.isHidden() ? ClientTheme.SKY.getRGB(0.0) : ClientTheme.CHERRY.secondaryColor.getRGB());
   }

   @Override
   public void keyTyped(char var1, int var2) {
      if (this.listening) {
         if (var2 != 1) {
            this.module.setKeybind(var2);
         } else if (!(this.module instanceof Gui)) {
            this.module.setKeybind(this.defaultKey);
         }

         keyListening = this.listening = false;
      }
   }

   public boolean isMouseOverBind(int var1, int var2) {
      return var1 > this.bindX && var1 < this.bindX + this.moduleComponent.panel.getWidth() && var2 > this.bindY - 1 && var2 < this.bindY + 12;
   }

   @Override
   public void setYOffset(int var1) {
      this.yOffset = var1;
   }

   public ModuleBindComponent(ModuleComponent var1, Module var2, int var3) {
      this.moduleComponent = var1;
      this.module = var2;
      this.bindX = var1.panel.getX() + var1.panel.getWidth();
      this.bindY = var1.panel.getY() + var1.yPosition;
      this.yOffset = var3;
      this.cannotBind = var2.isUnbindable() || var2 == ModuleManager.commandLine;
   }

   @Override
   public void updateBounds(int var1, int var2) {
      this.bindY = this.moduleComponent.panel.getY() + this.yOffset;
      this.bindX = this.moduleComponent.panel.getX();
   }

   @Override
   public float getHeight() {
      return 12.0F;
   }

   @Override
   public void render(int var1, int var2) {
      GL11.glPushMatrix();
      GL11.glScaled(0.5, 0.5, 0.5);
      String var4 = null;
      String var3;
      if (!this.cannotBind) {
         if (!this.listening) {
            var3 = "Current bind: ";
            var4 = Keyboard.getKeyName(this.module.getKeybind());
         } else {
            var3 = "Press a key" + RenderUtils.getLoadingDots(300L);
         }
      } else {
         var3 = "Module cannot be bound.";
      }

      this.drawBindText(var3, var4);
      GL11.glPopMatrix();
   }

   @Override
   public boolean mouseClicked(int var1, int var2, int var3) {
      if (!this.cannotBind) {
         if (this.moduleComponent.expanded) {
            if (this.isMouseOverBind(var1, var2)) {
               if (var3 != 0) {
                  if (var3 != 1) {
                     return false;
                  }

                  this.module.toggleHidden();
               } else {
                  keyListening = this.listening = !this.listening;
               }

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
}
