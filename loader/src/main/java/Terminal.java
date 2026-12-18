import java.awt.Color;
import java.util.ArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import org.apache.commons.lang3.ArrayUtils;
import org.lwjgl.opengl.GL11;

public class Terminal implements GuiComponent {
   public CooldownTimer timer;
   public String inputPrefix;
   public static ArrayList<String> outputLines = new ArrayList<>();
   public boolean expanded = false;
   public int padding;
   public boolean dragging;
   public String input;
   public int minHeight;
   public int y;
   public int titleBarHeight;
   public double dragStartY;
   public int minWidth;
   public double dragStartX;
   public int resizeGripSize;
   public int x;
   public double dragStartMouseY;
   public Minecraft mc;
   public int height;
   public boolean resizing;
   public int width;
   public boolean inputFocused;
   public boolean hidden = false;
   public FontRenderer fontRenderer;
   public int cursorOffset;
   public int[] allowedKeyCodes;
   public double dragStartMouseX;

   @Override
   public void setY(int var1) {
   }

   public int getX() {
      return this.x;
   }

   public static void addOutput(String var0) {
      outputLines.add(var0);
   }

   boolean containsInt(int[] var1, int var2) {
      for (int var6 : var1) {
         if (var6 == var2) {
            return true;
         }
      }

      return false;
   }

   public boolean isHidden() {
      return this.hidden;
   }

   public boolean isMouseOver(int var1, int var2) {
      if (!this.hidden) {
         return !this.expanded ? this.isOverTitleBar(var1, var2) : this.isOverExpandedArea(var1, var2);
      } else {
         return false;
      }
   }

   @Override
   public int getHeight() {
      return this.height;
   }

   public static String[] concatArrays(String[] var0, String[] var1) {
      return (String[])ArrayUtils.addAll(var0, var1);
   }

   public Terminal() {
      this.resizing = false;
      this.inputFocused = false;
      this.timer = new CooldownTimer(500L);
      this.cursorOffset = 0;
      this.allowedKeyCodes = new int[]{
         41,
         0,
         2,
         3,
         4,
         5,
         6,
         7,
         8,
         9,
         10,
         11,
         12,
         13,
         26,
         27,
         39,
         40,
         0,
         51,
         52,
         53,
         41,
         145,
         144,
         147,
         146,
         57,
         16,
         17,
         18,
         19,
         20,
         21,
         22,
         23,
         24,
         25,
         30,
         31,
         32,
         33,
         34,
         35,
         36,
         37,
         38,
         44,
         45,
         46,
         47,
         48,
         49,
         50
      };
      this.input = "";
      this.inputPrefix = "$ ";
      this.dragging = false;
      this.x = 0;
      this.y = 0;
      this.width = 300;
      this.minWidth = 184;
      this.height = 214;
      this.minHeight = 67;
      this.titleBarHeight = 13;
      this.mc = Minecraft.getMinecraft();
      this.fontRenderer = this.mc.fontRendererObj;
      this.padding = 2;
      this.resizeGripSize = 10;
   }

   @Override
   public void drawScreen(int var1, int var2, int var3) {
      if (!this.hidden) {
         if (!this.dragging) {
            if (this.resizing) {
               this.resizing = false;
            }
         } else {
            this.dragging = false;
         }
      }
   }

   public int getY() {
      return this.y;
   }

   @Override
   public void render() {
      if (!this.hidden) {
         double var1 = this.titleBarHeight * 0.65;
         double var3 = var1 / this.fontRenderer.FONT_HEIGHT;
         double var5 = 1.0 / var3;
         double var7 = (int)((this.titleBarHeight - var1) * 0.8);
         float var9 = (float)((this.y + var7) * var5);
         float var10 = (float)((this.x + var7) * var5);
         float var11 = (float)((this.x + this.width - var7 - this.fontRenderer.getStringWidth(!this.expanded ? "+" : "-")) * var5);
         int var13 = 0;
         float var14 = (float)(this.x + var7 + this.padding);
         float var15 = (float)(this.x + this.width - (var7 + this.padding));
         float var16 = (float)(this.y + this.titleBarHeight + var7);
         float var17 = (float)(this.y + this.height - var7 - this.padding);
         float var18 = var15 - var14;
         int var19 = Math.floorDiv((int)(var17 - var16), (int)(var1 + var7));
         int var20 = 0;
         int var12 = (int)var14;
         var14 = (float)(var14 * var5);
         var15 = (float)(var15 * var5);
         var16 = (float)(var16 * var5);
         var17 = (float)(var17 * var5);
         Gui.drawRect(this.x, this.y, this.x + this.width, this.y + this.titleBarHeight, -13813950);
         if (this.expanded) {
            Gui.drawRect(this.x, this.y + this.titleBarHeight, this.x + this.width, this.y + this.height, new Color(51, 51, 51, 210).getRGB());
            Gui.drawRect(this.x, this.y + this.titleBarHeight, this.x + this.padding, this.y + this.height, -13813950);
            Gui.drawRect(this.x + this.width, this.y + this.titleBarHeight, this.x + this.width - this.padding, this.y + this.height, -13813950);
            Gui.drawRect(this.x, this.y + this.height - this.padding, this.x + this.width, this.y + this.height, -13813950);
            Gui.drawRect(
               this.x + this.width - this.resizeGripSize,
               this.y + this.height - this.resizeGripSize,
               this.x + this.width,
               this.y + this.height,
               new Color(79, 104, 158).getRGB()
            );
         }

         GL11.glPushMatrix();
         GL11.glScaled(var3, var3, var3);
         this.fontRenderer.drawString("Terminal", var10, var9, 16777215, false);
         this.fontRenderer.drawString(!this.expanded ? "+" : "-", var11, var9, 16777215, false);
         if (this.expanded) {
            ArrayList var21 = new ArrayList<>(outputLines);
            var21.add(this.inputPrefix + this.input);
            ArrayList var23 = new ArrayList();
            int var24 = var21.size() < var19 ? 0 : var21.size() - var19;

            for (int var25 = var21.size() - 1; var25 >= var24; var25--) {
               String var22 = (String)var21.get(var25);
               String[] var26 = this.wrapText(var22, var18, var3);

               for (int var27 = var26.length - 1; var27 >= 0 && var20 < var19; var27--) {
                  var23.add(var26[var27]);
                  var20++;
               }
            }

            String[] var34 = this.wrapText(this.inputPrefix + this.input.substring(0, this.input.length() - this.cursorOffset), var18, var3);
            String var35 = var34[var34.length - 1];
            var12 += (int)(this.fontRenderer.getStringWidth(var35) * var3);

            for (int var36 = var23.size() - 1; var36 >= 0; var36--) {
               String var33 = (String)var23.get(var36);
               int var28 = (int)((var23.size() - 1 - var36) * (var1 + var7) * var5 + var16);
               this.fontRenderer.drawString(var33, (int)var14, var28, new Color(32, 194, 14).getRGB());
               if (var33.startsWith(var35)) {
                  var13 = (int)(var28 / var5);
               }
            }
         }

         GL11.glPopMatrix();
         if (this.expanded) {
            Gui.drawRect(var12, var13, var12 + 1, (int)(var13 + var1), -1);
         }
      }
   }

   public boolean isOverTitleBar(int var1, int var2) {
      return var1 >= this.x && var1 <= this.x + this.width && var2 >= this.y && var2 <= this.y + this.titleBarHeight;
   }

   public int getWidth() {
      return this.width;
   }

   @Override
   public void keyTyped(char var1, int var2) {
      if (this.inputFocused) {
         if (var2 != 28) {
            if (var2 != 14) {
               if (var2 != 15) {
                  if (var2 != 203) {
                     if (var2 != 205) {
                        if (!this.containsInt(this.allowedKeyCodes, var2)) {
                           return;
                        }

                        String var3 = String.valueOf(var1);
                        if (!var3.isEmpty()) {
                           this.insertInput(var3);
                        }
                     } else if (this.cursorOffset > 0) {
                        this.cursorOffset--;
                     }
                  } else if (this.cursorOffset < this.input.length()) {
                     this.cursorOffset++;
                  }
               } else {
                  this.insertInput("    ");
               }
            } else if (this.input.substring(0, this.input.length() - this.cursorOffset).length() > 0) {
               if (this.cursorOffset != 0) {
                  String var5 = this.input.substring(0, this.input.length() - this.cursorOffset);
                  String var4 = this.input.substring(this.input.length() - this.cursorOffset, this.input.length());
                  if (var5.length() > 0) {
                     var5 = var5.substring(0, var5.length() - 1);
                  }

                  this.input = var5 + var4;
               } else {
                  this.input = this.input.substring(0, this.input.length() - 1);
               }
            }
         } else {
            outputLines.add(this.inputPrefix + this.input);
            this.executeCommand();
            this.input = "";
            this.cursorOffset = 0;
         }
      }
   }

   public void hide() {
      this.hidden = true;
   }

   void executeCommand() {
      if (!this.input.isEmpty()) {
         try {
            String var1 = this.input.split(" ")[0];
            boolean var2 = this.input.contains(" ");
            String[] var3 = !var2 ? new String[0] : this.input.substring(var1.length() + 1, this.input.length()).split(" ");
            RavenClient.commandManager.dispatchCommand(var1, var3);
         } catch (IndexOutOfBoundsException var4) {
         }
      }
   }

   @Override
   public void mouseClicked(int var1, int var2, int var3) {
      this.inputFocused = false;
      if (!this.hidden) {
         if (this.isOverToggleButton(var1, var2) && var3 == 0) {
            this.expanded = !this.expanded;
         } else if (!this.isOverTitleBar(var1, var2)) {
            if (this.isOverResizeGrip(var1, var2) && var3 == 0) {
               this.resizing = true;
            } else if (this.isOverExpandedArea(var1, var2) && var3 == 0) {
               this.inputFocused = true;
            }
         } else if (var3 != 0) {
            if (var3 == 1) {
               this.expanded = !this.expanded;
            }
         } else {
            this.dragging = true;
            this.dragStartMouseX = var1;
            this.dragStartMouseY = var2;
            this.dragStartX = this.x;
            this.dragStartY = this.y;
         }
      }
   }

   String[] wrapText(String var1, float var2, double var3) {
      if (this.fontRenderer.getStringWidth(var1) * var3 <= var2) {
         return new String[]{var1};
      }

      for (int var5 = var1.length(); var5 >= 0; var5--) {
         String var6 = var1.substring(0, var5);
         if (this.fontRenderer.getStringWidth(var6) * var3 <= var2) {
            return concatArrays(new String[]{var6}, this.wrapText(var1.substring(var5, var1.length()), var2, var3));
         }
      }

      return new String[]{""};
   }

   public boolean isOverToggleButton(int var1, int var2) {
      return var1 >= this.x + this.width - this.titleBarHeight && var1 <= this.x + this.width && var2 >= this.y && var2 <= this.y + this.titleBarHeight;
   }

   void insertInput(String var1) {
      if (this.cursorOffset != 0) {
         String var2 = this.input.substring(0, this.input.length() - this.cursorOffset);
         String var3 = this.input.substring(this.input.length() - this.cursorOffset, this.input.length());
         this.input = var2 + var1 + var3;
      } else {
         this.input = this.input + var1;
      }
   }

   public boolean isOverResizeGrip(int var1, int var2) {
      return var1 >= this.x + this.width - this.resizeGripSize
         && var1 <= this.x + this.width
         && var2 >= this.y + this.height - this.resizeGripSize
         && var2 <= this.y + this.height;
   }

   public void setSize(int var1, int var2) {
      this.width = var1;
      this.height = var2;
   }

   public void show() {
      this.hidden = false;
   }

   @Override
   public void updateMousePosition(int var1, int var2) {
      if (!this.hidden) {
         if (!this.dragging) {
            if (this.resizing) {
               int var3 = Math.max(var1, this.x + this.minWidth) - this.x;
               int var4 = Math.max(var2, this.y + this.minHeight) - this.y;
               this.width = var3;
               this.height = var4;
            }
         } else {
            this.x = (int)(this.dragStartX + (var1 - this.dragStartMouseX));
            this.y = (int)(this.dragStartY + (var2 - this.dragStartMouseY));
         }
      }
   }

   public static void clearOutput() {
      outputLines.clear();
   }

   public void setPosition(int var1, int var2) {
      this.x = var1;
      this.y = var2;
   }

   public boolean isOverExpandedArea(int var1, int var2) {
      return !this.expanded ? false : var1 >= this.x && var1 <= this.x + this.width && var2 >= this.y && var2 <= this.y + this.height;
   }
}
