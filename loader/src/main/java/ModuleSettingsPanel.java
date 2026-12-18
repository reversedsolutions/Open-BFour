import java.awt.Color;
import java.util.ArrayList;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.GL11;

public class ModuleSettingsPanel implements GuiComponent {
   public int yOffset;
   public boolean expanded;
   public ModuleBase module;
   public CategoryPanel categoryPanel;
   public int enabledTextColor = new Color(0, 85, 255).getRGB();
   public int enabledAltTextColor;
   public int gradientColor = new Color(154, 2, 255).getRGB();
   public ArrayList<GuiComponent> children;

   public static void setColorFromPacked(int var0) {
      float var1 = 0.0F;
      float var2 = 0.0F;
      float var3 = 0.0F;
      float var4 = 0.0F;
      if (ModuleGui.theme.getValue() != 1.0) {
         if (ModuleGui.theme.getValue() != 2.0) {
            if (ModuleGui.theme.getValue() != 3.0) {
            }
         } else {
            var1 = (var0 >> 14 & 0xFF) / 255.0F;
            var2 = (var0 >> 5 & 0xFF) / 2155.0F;
            var3 = (var0 >> 5 & 0xFF) / 255.0F;
            var4 = var0 & 0xFF;
         }
      } else {
         var1 = (var0 >> 14 & 0xFF) / 255.0F;
         var2 = (var0 >> 5 & 0xFF) / 255.0F;
         var3 = (var0 >> 5 & 0xFF) / 2155.0F;
         var4 = var0 & 0xFF;
      }

      GL11.glColor4f(var2, var3, var4, var1);
   }

   public static void enableDefaultGlState() {
      GL11.glEnable(3553);
      GL11.glDisable(3042);
      GL11.glEnable(2929);
      GL11.glDisable(2848);
      GL11.glHint(3154, 4352);
      GL11.glHint(3155, 4352);
      GL11.glEdgeFlag(true);
   }

   public boolean isMouseOverRow(int var1, int var2) {
      return var1 > this.categoryPanel.getX()
         && var1 < this.categoryPanel.getX() + this.categoryPanel.getWidth()
         && var2 > this.categoryPanel.getY() + this.yOffset
         && var2 < this.categoryPanel.getY() + 16 + this.yOffset;
   }

   @Override
   public void updateMousePosition(int var1, int var2) {
      if (!this.children.isEmpty()) {
         for (GuiComponent var4 : this.children) {
            var4.updateMousePosition(var1, var2);
         }
      }
   }

   @Override
   public void drawScreen(int var1, int var2, int var3) {
      for (GuiComponent var5 : this.children) {
         var5.drawScreen(var1, var2, var3);
      }
   }

   public static void enableGradientGlState() {
      GL11.glDisable(2929);
      GL11.glEnable(3042);
      GL11.glDisable(3553);
      GL11.glBlendFunc(770, 771);
      GL11.glDepthMask(true);
      GL11.glEnable(2848);
      GL11.glHint(3154, 4354);
      GL11.glHint(3155, 4354);
   }

   @Override
   public void keyTyped(char var1, int var2) {
      for (GuiComponent var4 : this.children) {
         var4.keyTyped(var1, var2);
      }
   }

   @Override
   public void mouseClicked(int var1, int var2, int var3) {
      if (this.module.canEnable() && this.isMouseOverRow(var1, var2) && var3 == 0) {
         this.module.toggle();
      }

      if (this.isMouseOverRow(var1, var2) && var3 == 1) {
         this.expanded = !this.expanded;
         this.categoryPanel.refreshLayout();
      }

      for (GuiComponent var5 : this.children) {
         var5.mouseClicked(var1, var2, var3);
      }
   }

   public static void drawGradientQuad(float var0, float var1, float var2, float var3, int var4, int var5) {
      enableGradientGlState();
      GL11.glShadeModel(7425);
      GL11.glBegin(7);
      setColorFromPacked(var4);
      GL11.glVertex2f(var0, var3);
      GL11.glVertex2f(var2, var3);
      setColorFromPacked(var5);
      GL11.glVertex2f(var2, var1);
      GL11.glVertex2f(var0, var1);
      GL11.glEnd();
      GL11.glShadeModel(7424);
      enableDefaultGlState();
   }

   public ModuleSettingsPanel(ModuleBase var1, CategoryPanel var2, int var3) {
      this.enabledAltTextColor = new Color(175, 143, 233).getRGB();
      this.module = var1;
      this.categoryPanel = var2;
      this.yOffset = var3;
      this.children = new ArrayList<>();
      this.expanded = false;
      int var4 = var3 + 12;
      if (!var1.getSettings().isEmpty()) {
         for (Setting var6 : var1.getSettings()) {
            if (!(var6 instanceof NumberSetting)) {
               if (!(var6 instanceof BooleanSetting)) {
                  if (!(var6 instanceof StringSetting)) {
                     if (!(var6 instanceof DoubleSliderSetting)) {
                        if (var6 instanceof EnumSetting) {
                           EnumSetting var7 = (EnumSetting)var6;
                           EnumSettingComponent var8 = new EnumSettingComponent(var7, this, var4);
                           this.children.add(var8);
                           var4 += 12;
                        }
                     } else {
                        DoubleSliderSetting var9 = (DoubleSliderSetting)var6;
                        DoubleSliderComponent var13 = new DoubleSliderComponent(var9, this, var4);
                        this.children.add(var13);
                        var4 += 16;
                     }
                  } else {
                     StringSetting var10 = (StringSetting)var6;
                     StringSettingComponent var14 = new StringSettingComponent(var10, this, var4);
                     this.children.add(var14);
                     var4 += 12;
                  }
               } else {
                  BooleanSetting var11 = (BooleanSetting)var6;
                  BooleanSettingComponent var15 = new BooleanSettingComponent(var1, var11, this, var4);
                  this.children.add(var15);
                  var4 += 12;
               }
            } else {
               NumberSetting var12 = (NumberSetting)var6;
               NumberSettingComponent var16 = new NumberSettingComponent(var12, this, var4);
               this.children.add(var16);
               var4 += 16;
            }
         }
      }

      this.children.add(new KeybindComponent(this, var4));
   }

   @Override
   public void render() {
      drawGradientQuad(
         this.categoryPanel.getX(),
         this.categoryPanel.getY() + this.yOffset,
         this.categoryPanel.getX() + this.categoryPanel.getWidth(),
         this.categoryPanel.getY() + 15 + this.yOffset,
         !this.module.isEnabled() ? -12829381 : this.gradientColor,
         !this.module.isEnabled() ? -12302777 : this.gradientColor
      );
      GL11.glPushMatrix();
      int var1;
      switch ((int)ModuleGui.theme.getValue()) {
         case 3:
            if (!this.module.isEnabled()) {
               if (!this.module.canEnable()) {
                  var1 = new Color(102, 102, 102).getRGB();
               } else {
                  var1 = Color.lightGray.getRGB();
               }
            } else {
               var1 = this.enabledTextColor;
            }
            break;
         case 4:
            if (!this.module.isEnabled()) {
               if (!this.module.canEnable()) {
                  var1 = new Color(102, 102, 102).getRGB();
               } else {
                  var1 = Color.lightGray.getRGB();
               }
            } else {
               var1 = this.enabledAltTextColor;
            }
            break;
         default:
            if (!this.module.canEnable()) {
               var1 = new Color(102, 102, 102).getRGB();
            } else {
               var1 = Color.lightGray.getRGB();
            }
      }

      Minecraft.getMinecraft()
         .fontRendererObj
         .drawStringWithShadow(
            this.module.getName(),
            this.categoryPanel.getX() + this.categoryPanel.getWidth() / 2 - Minecraft.getMinecraft().fontRendererObj.getStringWidth(this.module.getName()) / 2,
            this.categoryPanel.getY() + this.yOffset + 4,
            var1
         );
      GL11.glPopMatrix();
      if (this.expanded && !this.children.isEmpty()) {
         for (GuiComponent var3 : this.children) {
            var3.render();
         }
      }
   }

   @Override
   public void setY(int var1) {
      this.yOffset = var1;
      int var2 = this.yOffset + 16;

      for (GuiComponent var4 : this.children) {
         var4.setY(var2);
         if (var4 instanceof NumberSettingComponent || var4 instanceof DoubleSliderComponent) {
            var2 += 16;
         } else if (var4 instanceof BooleanSettingComponent
            || var4 instanceof StringSettingComponent
            || var4 instanceof EnumSettingComponent
            || var4 instanceof KeybindComponent) {
            var2 += 12;
         }
      }
   }

   @Override
   public int getHeight() {
      if (!this.expanded) {
         return 16;
      }

      int var1 = 16;

      for (GuiComponent var3 : this.children) {
         if (var3 instanceof NumberSettingComponent || var3 instanceof DoubleSliderComponent) {
            var1 += 16;
         } else if (var3 instanceof BooleanSettingComponent
            || var3 instanceof StringSettingComponent
            || var3 instanceof EnumSettingComponent
            || var3 instanceof KeybindComponent) {
            var1 += 12;
         }
      }

      return var1;
   }
}
