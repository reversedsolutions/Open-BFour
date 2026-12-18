package keystrokesmod.unnamed;

import java.nio.Buffer;
import java.nio.FloatBuffer;
import keystrokesmod.enums.GlslShader;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.shader.Framebuffer;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL13;

public class GaussianBlurShader extends ShaderProgram {
   public float[] kernel;
   public Framebuffer blurFramebuffer;
   public Framebuffer inputFramebuffer = new Framebuffer(mc.displayWidth, mc.displayHeight, true);
   public int kernelSize;

   void computeKernel() {
      float var1 = this.kernelSize / 2.0F;
      float var2 = 0.0F;

      for (int var3 = 0; var3 < this.kernelSize; var3++) {
         float var4 = var3 / var1;
         this.kernel[var3] = 1.0F / (Math.abs(var1) * 2.5066283F) * (float)Math.exp(-0.5 * var4 * var4);
         var2 += var3 <= 0 ? this.kernel[0] : this.kernel[var3] * 2.0F;
      }

      for (int var5 = 0; var5 < this.kernelSize; var5++) {
         this.kernel[var5] = this.kernel[var5] / var2;
      }
   }

   public GaussianBlurShader() {
      super(GlslShader.GAUSSIAN_BLUR);
      this.blurFramebuffer = new Framebuffer(mc.displayWidth, mc.displayHeight, true);
   }

   void updateFramebuffers() {
      if (mc.displayWidth == this.inputFramebuffer.framebufferWidth && mc.displayHeight == this.inputFramebuffer.framebufferHeight) {
         this.inputFramebuffer.framebufferClear();
         this.blurFramebuffer.framebufferClear();
      } else {
         this.inputFramebuffer.deleteFramebuffer();
         this.inputFramebuffer = new Framebuffer(mc.displayWidth, mc.displayHeight, true);
         this.blurFramebuffer.deleteFramebuffer();
         this.blurFramebuffer = new Framebuffer(mc.displayWidth, mc.displayHeight, true);
      }

      this.inputFramebuffer.setFramebufferColor(0.0F, 0.0F, 0.0F, 0.0F);
      this.blurFramebuffer.setFramebufferColor(0.0F, 0.0F, 0.0F, 0.0F);
   }

   public void renderBlur(float var1) {
      if (this.programId != -1) {
         this.updateFramebuffers();
         this.inputFramebuffer.bindFramebuffer(true);
         Gui.drawRect(0, 0, RenderUtils.scaledWidth, RenderUtils.scaledHeight, -1);
         int var2 = 12;
         this.blurFramebuffer.bindFramebuffer(true);
         this.useProgram();
         if (this.kernel == null || this.kernelSize != var2) {
            this.kernel = new float[this.kernelSize = var2];
            this.computeKernel();
            FloatBuffer var3 = BufferUtils.createFloatBuffer(var2);
            var3.put(this.kernel);
            ((Buffer)var3).flip();
            this.setFloatUniforms("u_radius", var2);
            this.setFloatBufferUniform("u_kernel", var3);
            this.setIntUniform("u_diffuse_sampler", 0);
            this.setIntUniform("u_other_sampler", 20);
         }

         this.setFloatUniforms("u_texel_size", 1.0F / mc.displayWidth, 1.0F / mc.displayHeight);
         this.setFloatUniforms("u_direction", var1, 0.0F);
         GlStateManager.enableBlend();
         GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
         GlStateManager.alphaFunc(516, 0.0F);
         mc.getFramebuffer().bindFramebufferTexture();
         this.drawFullscreenQuad();
         mc.getFramebuffer().bindFramebuffer(true);
         this.setFloatUniforms("u_direction", 0.0F, var1);
         this.blurFramebuffer.bindFramebufferTexture();
         GL13.glActiveTexture(34004);
         this.inputFramebuffer.bindFramebufferTexture();
         GL13.glActiveTexture(33984);
         this.drawFullscreenQuad();
         GlStateManager.disableBlend();
         this.unbindProgram();
      }
   }
}
