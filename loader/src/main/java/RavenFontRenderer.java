import com.ibm.icu.text.ArabicShaping;
import com.ibm.icu.text.ArabicShapingException;
import com.ibm.icu.text.Bidi;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.io.IOUtils;
import org.lwjgl.opengl.GL11;

public class RavenFontRenderer extends FontRenderer {
   public int[] colorCodes;
   public float alpha;
   public int fontHeight;
   public byte[] glyphSizes;
   public boolean unicodeFlag;
   public float posY;
   public boolean randomStyle;
   public float blue;
   public ResourceLocation fontTexture;
   public boolean italicStyle;
   public boolean boldStyle;
   public float posX;
   public int[] charWidths = new int[256];
   public Random random;
   public TextureManager textureManager;
   public boolean underlineStyle;
   public float red;
   public static ResourceLocation[] unicodePageTextures = new ResourceLocation[256];
   public float green;
   public boolean strikethroughStyle;
   public boolean bidiFlag;
   public int textColor;

   public void setUnicodeFlag(boolean var1) {
      this.unicodeFlag = var1;
   }

   static boolean isFormattingCode(char var0) {
      return var0 >= 'k' && var0 <= 'o' || var0 >= 'K' && var0 <= 'O' || var0 == 'r' || var0 == 'R';
   }

   void bindUnicodePage(int var1) {
      this.bindTexture(this.getUnicodePageTexture(var1));
   }

   public RavenFontRenderer(GameSettings var1, ResourceLocation var2, TextureManager var3, boolean var4) {
      super(var1, var2, var3, var4);
      this.fontHeight = 9;
      this.random = new Random();
      this.glyphSizes = new byte[65536];
      this.colorCodes = new int[32];
      this.fontTexture = var2;
      this.textureManager = var3;
      this.unicodeFlag = var4;
      this.bindTexture(this.fontTexture);

      for (int var5 = 0; var5 < 32; var5++) {
         int var6 = (var5 >> 3 & 1) * 85;
         int var7 = (var5 >> 2 & 1) * 170 + var6;
         int var8 = (var5 >> 1 & 1) * 170 + var6;
         int var9 = (var5 & 1) * 170 + var6;
         if (var5 == 6) {
            var7 += 85;
         }

         if (var1.anaglyph) {
            int var10 = (var7 * 30 + var8 * 59 + var9 * 11) / 100;
            int var11 = (var7 * 30 + var8 * 70) / 100;
            int var12 = (var7 * 30 + var9 * 70) / 100;
            var7 = var10;
            var8 = var11;
            var9 = var12;
         }

         if (var5 >= 16) {
            var7 /= 4;
            var8 /= 4;
            var9 /= 4;
         }

         this.colorCodes[var5] = (var7 & 0xFF) << 16 | (var8 & 0xFF) << 8 | var9 & 0xFF;
      }

      this.loadGlyphSizes();
   }

   public int splitStringWidth(String var1, int var2) {
      return this.fontHeight * this.listFormattedStringToWidth(var1, var2).size();
   }

   public static String getFormattingCodes(String var0) {
      StringBuilder var1 = new StringBuilder();
      int var2 = -1;
      int var3 = var0.length();

      while ((var2 = var0.indexOf(167, var2 + 1)) != -1) {
         if (var2 < var3 - 1) {
            char var4 = var0.charAt(var2 + 1);
            if (!isHexDigit(var4)) {
               if (isFormattingCode(var4)) {
                  var1.append("§").append(var4);
               }
            } else {
               var1 = new StringBuilder("§" + var4);
            }
         }
      }

      return var1.toString();
   }

   void drawSplitLines(String var1, int var2, int var3, int var4, boolean var5) {
      for (String var7 : this.listFormattedStringToWidth(var1, var4)) {
         this.renderStringAligned(var7, var2, var3, var4, this.textColor, var5);
         var3 += this.fontHeight;
      }
   }

   public boolean getUnicodeFlag() {
      return this.unicodeFlag;
   }

   int renderString(String var1, float var2, float var3, int var4, boolean var5) {
      if (var1 == null) {
         return 0;
      }

      if (this.bidiFlag) {
         var1 = this.bidiReorder(var1);
      }

      if ((var4 & -67108864) == 0) {
         var4 |= -16777216;
      }

      if (var5) {
         var4 = (var4 & 16579836) >> 2 | var4 & 0xFF000000;
      }

      this.red = (var4 >> 16 & 0xFF) / 255.0F;
      this.green = (var4 >> 8 & 0xFF) / 255.0F;
      this.blue = (var4 & 0xFF) / 255.0F;
      this.alpha = (var4 >> 24 & 0xFF) / 255.0F;
      this.setColor(this.red, this.green, this.blue, this.alpha);
      this.posX = var2;
      this.posY = var3;
      this.renderStringAtPos(var1, var5);
      return (int)this.posX;
   }

   public int getColorCode(char var1) {
      return this.colorCodes["0123456789abcdef".indexOf(var1)];
   }

   int renderStringAligned(String var1, int var2, int var3, int var4, int var5, boolean var6) {
      if (this.bidiFlag) {
         int var7 = this.getStringWidth(this.bidiReorder(var1));
         var2 = var2 + var4 - var7;
      }

      return this.renderString(var1, var2, var3, var5, var6);
   }

   public List<String> listFormattedStringToWidth(String var1, int var2) {
      return Arrays.asList(this.wrapFormattedStringToWidth(var1, var2).split("\n"));
   }

   void loadFontTexture() {
      BufferedImage var1;
      try {
         var1 = TextureUtil.readBufferedImage(this.getResourceStream(this.fontTexture));
      } catch (IOException var17) {
         throw new RuntimeException(var17);
      }

      int var2 = var1.getWidth();
      int var3 = var1.getHeight();
      int[] var4 = new int[var2 * var3];
      var1.getRGB(0, 0, var2, var3, var4, 0, var2);
      int var5 = var3 / 16;
      int var6 = var2 / 16;
      int var7 = 1;
      float var8 = 8.0F / var6;

      for (int var9 = 0; var9 < 256; var9++) {
         int var10 = var9 % 16;
         int var11 = var9 / 16;
         if (var9 == 32) {
            this.charWidths[var9] = 3 + var7;
         }

         int var12;
         for (var12 = var6 - 1; var12 >= 0; var12--) {
            int var13 = var10 * var6 + var12;
            boolean var14 = true;

            for (int var15 = 0; var15 < var5; var15++) {
               int var16 = (var11 * var6 + var15) * var2;
               if ((var4[var13 + var16] >> 24 & 0xFF) != 0) {
                  var14 = false;
                  break;
               }
            }

            if (!var14) {
               break;
            }
         }

         this.charWidths[var9] = (int)(0.5 + ++var12 * var8) + var7;
      }
   }

   public int drawString(String var1, float var2, float var3, int var4, boolean var5) {
      this.enableAlpha();
      this.resetStyles();
      int var6;
      if (!var5) {
         var6 = this.renderString(var1, var2, var3, var4, false);
      } else {
         var6 = this.renderString(var1, var2 + 1.0F, var3 + 1.0F, var4, true);
         var6 = Math.max(var6, this.renderString(var1, var2, var3, var4, false));
      }

      return var6;
   }

   public void drawSplitString(String var1, int var2, int var3, int var4, int var5) {
      this.resetStyles();
      this.textColor = var5;
      var1 = this.trimTrailingNewlines(var1);
      this.drawSplitLines(var1, var2, var3, var4, false);
   }

   public int getCharWidth(char var1) {
      if (var1 != 167) {
         if (var1 != ' ') {
            int var2 = "ÀÁÂÈÊËÍÓÔÕÚßãõğİıŒœŞşŴŵžȇ\u0000\u0000\u0000\u0000\u0000\u0000\u0000 !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~\u0000ÇüéâäàåçêëèïîìÄÅÉæÆôöòûùÿÖÜø£Ø×ƒáíóúñÑªº¿®¬½¼¡«»░▒▓│┤╡╢╖╕╣║╗╝╜╛┐└┴┬├─┼╞╟╚╔╩╦╠═╬╧╨╤╥╙╘╒╓╫╪┘┌█▄▌▐▀αβΓπΣσμτΦΘΩδ∞∅∈∩≡±≥≤⌠⌡÷≈°∙·√ⁿ²■\u0000"
               .indexOf(var1);
            if (var1 > 0 && var2 != -1 && !this.unicodeFlag) {
               return this.charWidths[var2];
            }

            if (this.glyphSizes[var1] == 0) {
               return 0;
            }

            int var3 = this.glyphSizes[var1] >>> 4;
            int var4 = this.glyphSizes[var1] & 15;
            var4++;
            return (var4 - var3) / 2 + 1;
         } else {
            return 4;
         }
      } else {
         return -1;
      }
   }

   public String trimStringToWidth(String var1, int var2, boolean var3) {
      StringBuilder var4 = new StringBuilder();
      int var5 = 0;
      int var6 = !var3 ? 0 : var1.length() - 1;
      int var7 = !var3 ? 1 : -1;
      boolean var8 = false;
      boolean var9 = false;

      for (int var10 = var6; var10 >= 0 && var10 < var1.length() && var5 < var2; var10 += var7) {
         char var11 = var1.charAt(var10);
         int var12 = this.getCharWidth(var11);
         if (!var8) {
            if (var12 >= 0) {
               var5 += var12;
               if (var9) {
                  var5++;
               }
            } else {
               var8 = true;
            }
         } else {
            var8 = false;
            if (var11 == 'l' || var11 == 'L') {
               var9 = true;
            } else if (var11 == 'r' || var11 == 'R') {
               var9 = false;
            }
         }

         if (var5 > var2) {
            break;
         }

         if (!var3) {
            var4.append(var11);
         } else {
            var4.insert(0, var11);
         }
      }

      return var4.toString();
   }

   public void enableAlpha() {
      GlStateManager.enableAlpha();
   }

   public float renderDefaultChar(int var1, boolean var2) {
      int var3 = var1 % 16 * 8;
      int var4 = var1 / 16 * 8;
      int var5 = !var2 ? 0 : 1;
      this.bindTexture(this.fontTexture);
      int var6 = this.charWidths[var1];
      float var7 = var6 - 0.01F;
      GL11.glBegin(5);
      GL11.glTexCoord2f(var3 / 128.0F, var4 / 128.0F);
      GL11.glVertex3f(this.posX + var5, this.posY, 0.0F);
      GL11.glTexCoord2f(var3 / 128.0F, (var4 + 7.99F) / 128.0F);
      GL11.glVertex3f(this.posX - var5, this.posY + 7.99F, 0.0F);
      GL11.glTexCoord2f((var3 + var7 - 1.0F) / 128.0F, var4 / 128.0F);
      GL11.glVertex3f(this.posX + var7 - 1.0F + var5, this.posY, 0.0F);
      GL11.glTexCoord2f((var3 + var7 - 1.0F) / 128.0F, (var4 + 7.99F) / 128.0F);
      GL11.glVertex3f(this.posX + var7 - 1.0F - var5, this.posY + 7.99F, 0.0F);
      GL11.glEnd();
      return var6;
   }

   void loadGlyphSizes() {
      InputStream var1 = null;

      try {
         var1 = this.getResourceStream(new ResourceLocation("font/glyph_sizes.bin"));
         var1.read(this.glyphSizes);
      } catch (IOException var6) {
         throw new RuntimeException(var6);
      } finally {
         IOUtils.closeQuietly(var1);
      }
   }

   public float renderUnicodeChar(char var1, boolean var2) {
      if (this.glyphSizes[var1] != 0) {
         int var3 = var1 / 256;
         this.bindUnicodePage(var3);
         int var4 = this.glyphSizes[var1] >>> 4;
         int var5 = this.glyphSizes[var1] & 15;
         float var6 = var4;
         float var7 = var5 + 1;
         float var8 = var1 % 16 * 16 + var6;
         float var9 = (var1 & 255) / 16 * 16;
         float var10 = var7 - var6 - 0.02F;
         float var11 = !var2 ? 0.0F : 1.0F;
         GL11.glBegin(5);
         GL11.glTexCoord2f(var8 / 256.0F, var9 / 256.0F);
         GL11.glVertex3f(this.posX + var11, this.posY, 0.0F);
         GL11.glTexCoord2f(var8 / 256.0F, (var9 + 15.98F) / 256.0F);
         GL11.glVertex3f(this.posX - var11, this.posY + 7.99F, 0.0F);
         GL11.glTexCoord2f((var8 + var10) / 256.0F, var9 / 256.0F);
         GL11.glVertex3f(this.posX + var10 / 2.0F + var11, this.posY, 0.0F);
         GL11.glTexCoord2f((var8 + var10) / 256.0F, (var9 + 15.98F) / 256.0F);
         GL11.glVertex3f(this.posX + var10 / 2.0F - var11, this.posY + 7.99F, 0.0F);
         GL11.glEnd();
         return (var7 - var6) / 2.0F + 1.0F;
      } else {
         return 0.0F;
      }
   }

   public void setBidiFlag(boolean var1) {
      this.bidiFlag = var1;
   }

   public String trimStringToWidth(String var1, int var2) {
      return this.trimStringToWidth(var1, var2, false);
   }

   public void onResourceManagerReload(IResourceManager var1) {
      this.loadFontTexture();
      this.loadGlyphSizes();
   }

   static boolean isHexDigit(char var0) {
      return var0 >= '0' && var0 <= '9' || var0 >= 'a' && var0 <= 'f' || var0 >= 'A' && var0 <= 'F';
   }

   String trimTrailingNewlines(String var1) {
      while (var1 != null && var1.endsWith("\n")) {
         var1 = var1.substring(0, var1.length() - 1);
      }

      return var1;
   }

   void resetStyles() {
      this.randomStyle = false;
      this.boldStyle = false;
      this.italicStyle = false;
      this.strikethroughStyle = false;
      this.underlineStyle = false;
   }

   float renderChar(char var1, boolean var2) {
      if (var1 == ' ') {
         return 4.0F;
      }

      int var3 = "ÀÁÂÈÊËÍÓÔÕÚßãõğİıŒœŞşŴŵžȇ\u0000\u0000\u0000\u0000\u0000\u0000\u0000 !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~\u0000ÇüéâäàåçêëèïîìÄÅÉæÆôöòûùÿÖÜø£Ø×ƒáíóúñÑªº¿®¬½¼¡«»░▒▓│┤╡╢╖╕╣║╗╝╜╛┐└┴┬├─┼╞╟╚╔╩╦╠═╬╧╨╤╥╙╘╒╓╫╪┘┌█▄▌▐▀αβΓπΣσμτΦΘΩδ∞∅∈∩≡±≥≤⌠⌡÷≈°∙·√ⁿ²■\u0000"
         .indexOf(var1);
      return var3 != -1 && !this.unicodeFlag ? this.renderDefaultChar(var3, var2) : this.renderUnicodeChar(var1, var2);
   }

   String bidiReorder(String var1) {
      try {
         Bidi var2 = new Bidi(new ArabicShaping(8).shape(var1), 127);
         var2.setReorderingMode(0);
         return var2.writeReordered(2);
      } catch (ArabicShapingException var3) {
         return var1;
      }
   }

   void renderStringAtPos(String var1, boolean var2) {
      for (int var3 = 0; var3 < var1.length(); var3++) {
         char var4 = var1.charAt(var3);
         if (var4 == 167 && var3 + 1 < var1.length()) {
            int var9 = "0123456789abcdefklmnor".indexOf(var1.toLowerCase(Locale.ENGLISH).charAt(var3 + 1));
            if (var9 >= 16) {
               if (var9 != 16) {
                  if (var9 != 17) {
                     if (var9 != 18) {
                        if (var9 != 19) {
                           if (var9 != 20) {
                              if (var9 == 21) {
                                 this.randomStyle = false;
                                 this.boldStyle = false;
                                 this.underlineStyle = false;
                                 this.strikethroughStyle = false;
                                 this.italicStyle = false;
                                 this.setColor(this.red, this.green, this.blue, this.alpha);
                              }
                           } else {
                              this.italicStyle = true;
                           }
                        } else {
                           this.strikethroughStyle = true;
                        }
                     } else {
                        this.underlineStyle = true;
                     }
                  } else {
                     this.boldStyle = true;
                  }
               } else {
                  this.randomStyle = true;
               }
            } else {
               this.randomStyle = false;
               this.boldStyle = false;
               this.underlineStyle = false;
               this.strikethroughStyle = false;
               this.italicStyle = false;
               if (var9 < 0 || var9 > 15) {
                  var9 = 15;
               }

               if (var2) {
                  var9 += 16;
               }

               int var11 = this.colorCodes[var9];
               this.textColor = var11;
               this.setColor((var11 >> 16) / 255.0F, (var11 >> 8 & 0xFF) / 255.0F, (var11 & 0xFF) / 255.0F, this.alpha);
            }

            var3++;
         } else {
            int var5 = "ÀÁÂÈÊËÍÓÔÕÚßãõğİıŒœŞşŴŵžȇ\u0000\u0000\u0000\u0000\u0000\u0000\u0000 !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~\u0000ÇüéâäàåçêëèïîìÄÅÉæÆôöòûùÿÖÜø£Ø×ƒáíóúñÑªº¿®¬½¼¡«»░▒▓│┤╡╢╖╕╣║╗╝╜╛┐└┴┬├─┼╞╟╚╔╩╦╠═╬╧╨╤╥╙╘╒╓╫╪┘┌█▄▌▐▀αβΓπΣσμτΦΘΩδ∞∅∈∩≡±≥≤⌠⌡÷≈°∙·√ⁿ²■\u0000"
               .indexOf(var4);
            if (this.randomStyle && var5 != -1) {
               int var6 = this.getCharWidth(var4);

               char var7;
               do {
                  var5 = this.random
                     .nextInt(
                        "ÀÁÂÈÊËÍÓÔÕÚßãõğİıŒœŞşŴŵžȇ\u0000\u0000\u0000\u0000\u0000\u0000\u0000 !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~\u0000ÇüéâäàåçêëèïîìÄÅÉæÆôöòûùÿÖÜø£Ø×ƒáíóúñÑªº¿®¬½¼¡«»░▒▓│┤╡╢╖╕╣║╗╝╜╛┐└┴┬├─┼╞╟╚╔╩╦╠═╬╧╨╤╥╙╘╒╓╫╪┘┌█▄▌▐▀αβΓπΣσμτΦΘΩδ∞∅∈∩≡±≥≤⌠⌡÷≈°∙·√ⁿ²■\u0000"
                           .length()
                     );
                  var7 = "ÀÁÂÈÊËÍÓÔÕÚßãõğİıŒœŞşŴŵžȇ\u0000\u0000\u0000\u0000\u0000\u0000\u0000 !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~\u0000ÇüéâäàåçêëèïîìÄÅÉæÆôöòûùÿÖÜø£Ø×ƒáíóúñÑªº¿®¬½¼¡«»░▒▓│┤╡╢╖╕╣║╗╝╜╛┐└┴┬├─┼╞╟╚╔╩╦╠═╬╧╨╤╥╙╘╒╓╫╪┘┌█▄▌▐▀αβΓπΣσμτΦΘΩδ∞∅∈∩≡±≥≤⌠⌡÷≈°∙·√ⁿ²■\u0000"
                     .charAt(var5);
               } while (var6 != this.getCharWidth(var7));

               var4 = var7;
            }

            float var10 = var5 != -1 && !this.unicodeFlag ? 1.0F : 0.5F;
            boolean var12 = (var4 == 0 || var5 == -1 || this.unicodeFlag) && var2;
            if (var12) {
               this.posX -= var10;
               this.posY -= var10;
            }

            float var8 = this.renderChar(var4, this.italicStyle);
            if (var12) {
               this.posX += var10;
               this.posY += var10;
            }

            if (this.boldStyle) {
               this.posX += var10;
               if (var12) {
                  this.posX -= var10;
                  this.posY -= var10;
               }

               this.renderChar(var4, this.italicStyle);
               this.posX -= var10;
               if (var12) {
                  this.posX += var10;
                  this.posY += var10;
               }

               var8++;
            }

            this.doDraw(var8);
         }
      }
   }

   public int getStringWidth(String var1) {
      if (var1 == null) {
         return 0;
      }

      int var2 = 0;
      boolean var3 = false;

      for (int var4 = 0; var4 < var1.length(); var4++) {
         int var5 = var1.charAt(var4);
         int var6 = this.getCharWidth((char)var5);
         if (var6 < 0 && var4 < var1.length() - 1) {
            var5 = var1.charAt(++var4);
            if (var5 == 108 || var5 == 76) {
               var3 = true;
            } else if (var5 == 114 || var5 == 82) {
               var3 = false;
            }

            var6 = 0;
         }

         var2 += var6;
         if (var3 && var6 > 0) {
            var2++;
         }
      }

      return var2;
   }

   String wrapFormattedStringToWidth(String var1, int var2) {
      int var3 = this.findWrapIndex(var1, var2);
      if (var1.length() <= var3) {
         return var1;
      }

      String var4 = var1.substring(0, var3);
      int var5 = var1.charAt(var3);
      boolean var6 = var5 == 32 || var5 == 10;
      String var7 = getFormattingCodes(var4) + var1.substring(var3 + (!var6 ? 0 : 1));
      return var4 + "\n" + this.wrapFormattedStringToWidth(var7, var2);
   }

   public int drawStringWithShadow(String var1, float var2, float var3, int var4) {
      return this.drawString(var1, var2, var3, var4, true);
   }

   public int drawString(String var1, int var2, int var3, int var4) {
      return this.drawString(var1, var2, var3, var4, false);
   }

   public void doDraw(float var1) {
      if (this.underlineStyle) {
         Tessellator var2 = Tessellator.getInstance();
         WorldRenderer var3 = var2.getWorldRenderer();
         GlStateManager.disableTexture2D();
         var3.begin(7, DefaultVertexFormats.POSITION);
         var3.pos(this.posX, this.posY + this.fontHeight / 2, 0.0).endVertex();
         var3.pos(this.posX + var1, this.posY + this.fontHeight / 2, 0.0).endVertex();
         var3.pos(this.posX + var1, this.posY + this.fontHeight / 2 - 1.0F, 0.0).endVertex();
         var3.pos(this.posX, this.posY + this.fontHeight / 2 - 1.0F, 0.0).endVertex();
         var2.draw();
         GlStateManager.enableTexture2D();
      }

      if (this.strikethroughStyle) {
         Tessellator var5 = Tessellator.getInstance();
         WorldRenderer var6 = var5.getWorldRenderer();
         GlStateManager.disableTexture2D();
         var6.begin(7, DefaultVertexFormats.POSITION);
         int var4 = !this.strikethroughStyle ? 0 : -1;
         var6.pos(this.posX + var4, this.posY + this.fontHeight, 0.0).endVertex();
         var6.pos(this.posX + var1, this.posY + this.fontHeight, 0.0).endVertex();
         var6.pos(this.posX + var1, this.posY + this.fontHeight - 1.0F, 0.0).endVertex();
         var6.pos(this.posX + var4, this.posY + this.fontHeight - 1.0F, 0.0).endVertex();
         var5.draw();
         GlStateManager.enableTexture2D();
      }

      this.posX += (int)var1;
   }

   InputStream getResourceStream(ResourceLocation var1) throws IOException {
      return Minecraft.getMinecraft().getResourceManager().getResource(var1).getInputStream();
   }

   ResourceLocation getUnicodePageTexture(int var1) {
      if (unicodePageTextures[var1] == null) {
         unicodePageTextures[var1] = new ResourceLocation(String.format("textures/font/unicode_page_%02x.png", var1));
      }

      return unicodePageTextures[var1];
   }

   public boolean getBidiFlag() {
      return this.bidiFlag;
   }

   int findWrapIndex(String var1, int var2) {
      int var3 = var1.length();
      int var4 = 0;
      int var5 = 0;
      int var6 = -1;
      boolean var7 = false;

      while (var5 < var3) {
         char var8 = var1.charAt(var5);
         switch (var8) {
            case '\n':
               var5--;
               break;
            case ' ':
               var6 = var5;
            default:
               var4 += this.getCharWidth(var8);
               if (var7) {
                  var4++;
               }
               break;
            case '§':
               if (var5 < var3 - 1) {
                  char var9 = var1.charAt(++var5);
                  if (var9 == 'l' || var9 == 'L') {
                     var7 = true;
                  } else if (var9 == 'r' || var9 == 'R' || isHexDigit(var9)) {
                     var7 = false;
                  }
               }
         }

         if (var8 == '\n') {
            var6 = ++var5;
            break;
         }

         if (var4 > var2) {
            break;
         }

         var5++;
      }

      return var5 != var3 && var6 != -1 && var6 < var5 ? var6 : var5;
   }

   public void bindTexture(ResourceLocation var1) {
      this.textureManager.bindTexture(var1);
   }

   public void setColor(float var1, float var2, float var3, float var4) {
      GlStateManager.color(var1, var2, var3, var4);
   }
}
