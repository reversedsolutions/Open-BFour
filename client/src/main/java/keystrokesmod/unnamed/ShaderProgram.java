package keystrokesmod.unnamed;

import java.nio.FloatBuffer;
import keystrokesmod.Defaults;
import keystrokesmod.enums.GlslShader;
import org.lwjgl.opengl.GL20;

public class ShaderProgram implements Defaults {
   public static EllipseShader ellipseShader = new EllipseShader();
   public static KawaseBloomRenderer kawaseBloom = new KawaseBloomRenderer();
   public static KawaseBloom kawaseBlur = new KawaseBloom();
   public int programId;
   public boolean active;

   int getUniformLocation(String var1) {
      return GL20.glGetUniformLocation(this.programId, var1);
   }

   public static void disableEffects() {
      kawaseBlur.disable();
      kawaseBloom.disable();
   }

   public void drawFullscreenQuad() {
      this.drawTexturedRect(0.0, 0.0, RenderUtils.scaledWidth, RenderUtils.scaledHeight);
   }

   public ShaderProgram() {
   }

   public void useProgram() {
      this.active = true;
      GL20.glUseProgram(this.programId);
   }

   public ShaderProgram(GlslShader var1) {
      int var2 = GL20.glCreateShader(35632);
      int var3 = GL20.glCreateShader(35633);
      GL20.glShaderSource(var2, var1.shaderSource);
      GL20.glShaderSource(var3, GlslShader.VERTEX.shaderSource);
      GL20.glCompileShader(var2);
      GL20.glCompileShader(var3);
      if (this.isShaderCompiled(var2) && this.isShaderCompiled(var3)) {
         this.programId = GL20.glCreateProgram();
         GL20.glAttachShader(this.programId, var2);
         GL20.glAttachShader(this.programId, var3);
         GL20.glValidateProgram(this.programId);
         GL20.glLinkProgram(this.programId);
         GL20.glDeleteShader(var2);
         GL20.glDeleteShader(var3);
      } else {
         this.programId = -1;
      }
   }

   public void setFloatUniforms(String var1, float... var2) {
      int var3 = this.getUniformLocation(var1);
      switch (var2.length) {
         case 1:
            GL20.glUniform1f(var3, var2[0]);
            break;
         case 2:
            GL20.glUniform2f(var3, var2[0], var2[1]);
            break;
         case 3:
            GL20.glUniform3f(var3, var2[0], var2[1], var2[2]);
            break;
         case 4:
            GL20.glUniform4f(var3, var2[0], var2[1], var2[2], var2[3]);
      }
   }

   public void setFloatBufferUniform(String var1, FloatBuffer var2) {
      GL20.glUniform1(this.getUniformLocation(var1), var2);
   }

   public void disable() {
      this.active = false;
   }

   public void drawTexturedRect(double var1, double var3, double var5, double var7) {
      RenderHelper.drawTexturedRect(var1, var3, var5, var7);
   }

   boolean isShaderCompiled(int var1) {
      return GL20.glGetShaderi(var1, 35713) == 1;
   }

   public void unbindProgram() {
      GL20.glUseProgram(0);
   }

   public void setIntUniform(String var1, int var2) {
      GL20.glUniform1i(this.getUniformLocation(var1), var2);
   }
}
