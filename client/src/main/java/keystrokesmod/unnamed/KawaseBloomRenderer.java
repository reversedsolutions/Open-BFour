package keystrokesmod.unnamed;

import java.util.ArrayList;
import java.util.List;
import keystrokesmod.enums.GlslShader;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.shader.Framebuffer;
import org.lwjgl.opengl.GL11;

public class KawaseBloomRenderer extends ShaderProgram {
   public Framebuffer sourceFramebuffer;
   public ShaderProgram bloomUpShader;
   public int lastPasses;
   public Framebuffer tempFramebuffer = new Framebuffer(1, 1, false);
   public List<Framebuffer> mipFramebuffers;
   public ShaderProgram bloomDownShader;

   void renderBlurPass(Framebuffer var1, int var2, ShaderProgram var3, float var4) {
      var1.framebufferClear();
      var1.bindFramebuffer(false);
      var3.useProgram();
      GL11.glBindTexture(3553, var2);
      var3.setFloatUniforms("offset", var4, var4);
      var3.setIntUniform("inTexture", 0);
      var3.setIntUniform("check", 0);
      var3.setFloatUniforms("halfpixel", 1.0F / var1.framebufferWidth, 1.0F / var1.framebufferHeight);
      var3.setFloatUniforms("iResolution", var1.framebufferWidth, var1.framebufferHeight);
      var3.drawFullscreenQuad();
      var3.unbindProgram();
   }

   public void beginBloom() {
      this.tempFramebuffer = this.ensureFramebuffer(this.tempFramebuffer, false);
      this.tempFramebuffer.framebufferClear();
      this.tempFramebuffer.bindFramebuffer(false);
   }

   public void renderBloom(int var1, float var2) {
      this.tempFramebuffer.unbindFramebuffer();
      if (this.lastPasses != var1 || this.sourceFramebuffer.framebufferWidth != mc.displayWidth || this.sourceFramebuffer.framebufferHeight != mc.displayHeight
         )
       {
         this.initFramebuffers(var1);
         this.lastPasses = var1;
      }

      GlStateManager.enableAlpha();
      GlStateManager.alphaFunc(516, 0.0F);
      GlStateManager.enableBlend();
      GlStateManager.blendFunc(1, 1);
      GL11.glClearColor(0.0F, 0.0F, 0.0F, 0.0F);
      this.renderBlurPass(this.mipFramebuffers.get(1), this.tempFramebuffer.framebufferTexture, this.bloomDownShader, var2);

      for (int var3 = 1; var3 < var1; var3++) {
         this.renderBlurPass(this.mipFramebuffers.get(var3 + 1), this.mipFramebuffers.get(var3).framebufferTexture, this.bloomDownShader, var2);
      }

      for (int var4 = var1; var4 > 1; var4--) {
         this.renderBlurPass(this.mipFramebuffers.get(var4 - 1), this.mipFramebuffers.get(var4).framebufferTexture, this.bloomUpShader, var2);
      }

      Framebuffer var5 = this.mipFramebuffers.get(0);
      var5.framebufferClear();
      var5.bindFramebuffer(false);
      this.bloomUpShader.useProgram();
      this.bloomUpShader.setFloatUniforms("offset", var2, var2);
      this.bloomUpShader.setIntUniform("inTexture", 0);
      this.bloomUpShader.setIntUniform("check", 1);
      this.bloomUpShader.setIntUniform("textureToCheck", 16);
      this.bloomUpShader.setFloatUniforms("halfpixel", 1.0F / var5.framebufferWidth, 1.0F / var5.framebufferHeight);
      this.bloomUpShader.setFloatUniforms("iResolution", var5.framebufferWidth, var5.framebufferHeight);
      GlStateManager.setActiveTexture(34000);
      GL11.glBindTexture(3553, this.tempFramebuffer.framebufferTexture);
      GlStateManager.setActiveTexture(33984);
      GL11.glBindTexture(3553, this.mipFramebuffers.get(1).framebufferTexture);
      this.drawFullscreenQuad();
      this.bloomUpShader.unbindProgram();
      GlStateManager.clearColor(0.0F, 0.0F, 0.0F, 0.0F);
      mc.getFramebuffer().bindFramebuffer(false);
      GL11.glBindTexture(3553, this.mipFramebuffers.get(0).framebufferTexture);
      GlStateManager.enableAlpha();
      GlStateManager.alphaFunc(516, 0.0F);
      GlStateManager.enableBlend();
      GlStateManager.blendFunc(770, 771);
      this.drawFullscreenQuad();
      GlStateManager.bindTexture(0);
      GlStateManager.enableAlpha();
      GlStateManager.alphaFunc(516, 0.0F);
      GlStateManager.enableBlend();
      GlStateManager.blendFunc(770, 771);
   }

   public KawaseBloomRenderer() {
      this.sourceFramebuffer = new Framebuffer(1, 1, true);
      this.mipFramebuffers = new ArrayList<>();
      this.bloomUpShader = new ShaderProgram(GlslShader.KAWASE_BLOOM_UP);
      this.bloomDownShader = new ShaderProgram(GlslShader.KAWASE_BLOOM_DOWN);
   }

   Framebuffer ensureFramebuffer(Framebuffer var1, boolean var2) {
      if (var1 != null && var1.framebufferWidth == mc.displayWidth && var1.framebufferHeight == mc.displayHeight) {
         return var1;
      }

      if (var1 != null) {
         var1.deleteFramebuffer();
      }

      return new Framebuffer(mc.displayWidth, mc.displayHeight, var2);
   }

   void initFramebuffers(float var1) {
      for (Framebuffer var3 : this.mipFramebuffers) {
         var3.deleteFramebuffer();
      }

      this.mipFramebuffers.clear();
      this.mipFramebuffers.add(this.sourceFramebuffer = this.ensureFramebuffer(null, true));

      for (int var4 = 1; var4 <= var1; var4++) {
         Framebuffer var5 = new Framebuffer((int)(mc.displayWidth / Math.pow(2.0, var4)), (int)(mc.displayHeight / Math.pow(2.0, var4)), true);
         var5.setFramebufferFilter(9729);
         GlStateManager.bindTexture(var5.framebufferTexture);
         GL11.glTexParameteri(3553, 10242, 33648);
         GL11.glTexParameteri(3553, 10243, 33648);
         GlStateManager.bindTexture(0);
         this.mipFramebuffers.add(var5);
      }
   }
}
