package keystrokesmod.unnamed;

import java.util.ArrayList;
import java.util.List;
import keystrokesmod.enums.GlslShader;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.shader.Framebuffer;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

public class KawaseBloom extends ShaderProgram {
   public Framebuffer resultFramebuffer;
   public ShaderProgram kawaseDownShader;
   public ShaderProgram kawaseUpShader;
   public int lastIterations;
   public List<Framebuffer> framebuffers;
   public Framebuffer maskFramebuffer = new Framebuffer(1, 1, true);

   void initFramebuffers(float var1) {
      for (Framebuffer var3 : this.framebuffers) {
         var3.deleteFramebuffer();
      }

      this.framebuffers.clear();
      this.framebuffers.add(this.resultFramebuffer = this.resizeFramebuffer(null, false));

      for (int var4 = 1; var4 <= var1; var4++) {
         Framebuffer var5 = new Framebuffer((int)(mc.displayWidth / Math.pow(2.0, var4)), (int)(mc.displayHeight / Math.pow(2.0, var4)), false);
         var5.setFramebufferFilter(9729);
         GlStateManager.bindTexture(var5.framebufferTexture);
         GL11.glTexParameteri(3553, 10242, 33648);
         GL11.glTexParameteri(3553, 10243, 33648);
         GlStateManager.bindTexture(0);
         this.framebuffers.add(var5);
      }
   }

   public void renderBloom(int var1, float var2) {
      this.maskFramebuffer.unbindFramebuffer();
      if (this.lastIterations != var1
         || this.resultFramebuffer.framebufferWidth != mc.displayWidth
         || this.resultFramebuffer.framebufferHeight != mc.displayHeight) {
         this.initFramebuffers(var1);
         this.lastIterations = var1;
      }

      this.renderPass(this.framebuffers.get(1), mc.getFramebuffer().framebufferTexture, this.kawaseDownShader, var2);

      for (int var3 = 1; var3 < var1; var3++) {
         this.renderPass(this.framebuffers.get(var3 + 1), this.framebuffers.get(var3).framebufferTexture, this.kawaseDownShader, var2);
      }

      for (int var4 = var1; var4 > 1; var4--) {
         this.renderPass(this.framebuffers.get(var4 - 1), this.framebuffers.get(var4).framebufferTexture, this.kawaseUpShader, var2);
      }

      Framebuffer var5 = this.framebuffers.get(0);
      var5.framebufferClear();
      var5.bindFramebuffer(false);
      this.kawaseUpShader.useProgram();
      this.kawaseUpShader.setFloatUniforms("offset", var2, var2);
      this.kawaseUpShader.setIntUniform("inTexture", 0);
      this.kawaseUpShader.setIntUniform("check", 1);
      this.kawaseUpShader.setIntUniform("textureToCheck", 16);
      this.kawaseUpShader.setFloatUniforms("halfpixel", 1.0F / var5.framebufferWidth, 1.0F / var5.framebufferHeight);
      this.kawaseUpShader.setFloatUniforms("iResolution", var5.framebufferWidth, var5.framebufferHeight);
      GL13.glActiveTexture(34000);
      GL11.glBindTexture(3553, this.maskFramebuffer.framebufferTexture);
      GL13.glActiveTexture(33984);
      GL11.glBindTexture(3553, this.framebuffers.get(1).framebufferTexture);
      this.drawFullscreenQuad();
      this.kawaseUpShader.unbindProgram();
      mc.getFramebuffer().bindFramebuffer(true);
      GL11.glBindTexture(3553, this.framebuffers.get(0).framebufferTexture);
      GlStateManager.enableAlpha();
      GlStateManager.alphaFunc(516, 0.0F);
      GlStateManager.enableBlend();
      GlStateManager.blendFunc(770, 771);
      this.drawFullscreenQuad();
      GlStateManager.bindTexture(0);
      GlStateManager.disableBlend();
   }

   public KawaseBloom() {
      this.resultFramebuffer = new Framebuffer(1, 1, false);
      this.framebuffers = new ArrayList<>();
      this.kawaseUpShader = new ShaderProgram(GlslShader.KAWASE_UP);
      this.kawaseDownShader = new ShaderProgram(GlslShader.KAWASE_DOWN);
   }

   public void prepareMask() {
      this.maskFramebuffer = this.resizeFramebuffer(this.maskFramebuffer, false);
      this.maskFramebuffer.framebufferClear();
      this.maskFramebuffer.bindFramebuffer(false);
   }

   Framebuffer resizeFramebuffer(Framebuffer var1, boolean var2) {
      if (var1 != null && var1.framebufferWidth == mc.displayWidth && var1.framebufferHeight == mc.displayHeight) {
         return var1;
      }

      if (var1 != null) {
         var1.deleteFramebuffer();
      }

      return new Framebuffer(mc.displayWidth, mc.displayHeight, var2);
   }

   void renderPass(Framebuffer var1, int var2, ShaderProgram var3, float var4) {
      var1.framebufferClear();
      var1.bindFramebuffer(false);
      var3.useProgram();
      GL11.glBindTexture(3553, var2);
      var3.setFloatUniforms("offset", var4, var4);
      var3.setIntUniform("inTexture", 0);
      var3.setIntUniform("check", 0);
      var3.setFloatUniforms("halfpixel", 1.0F / var1.framebufferWidth, 1.0F / var1.framebufferHeight);
      var3.setFloatUniforms("iResolution", var1.framebufferWidth, var1.framebufferHeight);
      this.drawFullscreenQuad();
      var3.unbindProgram();
   }
}
