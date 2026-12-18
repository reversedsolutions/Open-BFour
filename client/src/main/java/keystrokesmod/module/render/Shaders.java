package keystrokesmod.module.render;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import keystrokesmod.enums.ReflectField;
import keystrokesmod.enums.ReflectionMethod;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.ReflectionManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.util.ResourceLocation;

public class Shaders extends Module {
   public static SliderSetting shader;
   public Method loadShaderMethod;
   public static int shaderIndex;
   public Field shaderIndexField = ReflectField.shaderIndex.get();
   public Field useShaderField = ReflectField.useShader.get();
   public static String[] shaderNames;
   public static ResourceLocation[] shaderResources;

   @Override
   public void onEnable() {
      if (OpenGlHelper.shadersSupported) {
         if (ReflectionManager.checkError(this)) {
            ;
         }
      } else {
         ClientUtils.sendMessage("&cShaders not supported.");
         this.disable();
      }
   }

   @Override
   public void onSettingsChanged() {
      shaderIndex = (int)shader.getValue();
   }

   @Override
   public void onDisable() {
      mc.entityRenderer.stopUseShader();
   }

   @Override
   public void onUpdate() {
      try {
         int var1 = this.shaderIndexField.getInt(mc.entityRenderer);
         if (var1 == shaderIndex) {
            boolean var2 = this.useShaderField.getBoolean(mc.entityRenderer);
            if (!var2) {
               this.useShaderField.setBoolean(mc.entityRenderer, true);
            }
         } else {
            this.shaderIndexField.setInt(mc.entityRenderer, shaderIndex);
            this.loadShaderMethod.invoke(mc.entityRenderer, shaderResources[shaderIndex]);
         }
      } catch (IllegalAccessException | InvocationTargetException var3) {
      }
   }

   public Shaders() {
      super("Shaders", Category.render, 0);
      this.loadShaderMethod = ReflectionMethod.loadShader.get();

      try {
         shaderResources = (ResourceLocation[])ReflectField.shaderResourceLocations.get().get(mc.entityRenderer);
         shaderNames = new String[shaderResources.length];

         for (int var1 = 0; var1 < shaderResources.length; var1++) {
            shaderNames[var1] = shaderResources[var1].getResourcePath().replaceFirst("shaders/post/", "").split("\\.json")[0].toUpperCase();
         }
      } catch (IllegalAccessException var2) {
         return;
      }

      this.addSetting(shader = new SliderSetting("Shader", shaderNames, shaderIndex));
   }
}
