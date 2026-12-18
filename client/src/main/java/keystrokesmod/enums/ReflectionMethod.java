package keystrokesmod.enums;

import java.lang.reflect.Method;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerControllerMP;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

public enum ReflectionMethod {
   rightClickMouse("rightClickMouse", "func_147121_ag", Minecraft.class),
   loadShader("loadShader", "func_175069_a", EntityRenderer.class, ResourceLocation.class),
   syncCurrentPlayItem("syncCurrentPlayItem", "func_78750_j", PlayerControllerMP.class),
   setupCameraTransform("setupCameraTransform", "func_78479_a", EntityRenderer.class, float.class, int.class),
   renderModel(
      "renderModel",
      "func_77036_a",
      RendererLivingEntity.class,
      EntityLivingBase.class,
      float.class,
      float.class,
      float.class,
      float.class,
      float.class,
      float.class
   ),
   clickMouse("clickMouse", "func_147116_af", Minecraft.class),
   renderLayers(
      "renderLayers",
      "func_177093_a",
      RendererLivingEntity.class,
      EntityLivingBase.class,
      float.class,
      float.class,
      float.class,
      float.class,
      float.class,
      float.class,
      float.class
   );

   public static ReflectionMethod[] enumValues = new ReflectionMethod[]{
      ReflectionMethod.clickMouse,
      rightClickMouse,
      ReflectionMethod.syncCurrentPlayItem,
      loadShader,
      ReflectionMethod.setupCameraTransform,
      ReflectionMethod.renderModel,
      ReflectionMethod.renderLayers
   };
   public Class declaringClass;
   public Method cachedMethod;
   public String methodName;
   public String mappedName;
   public static ReflectionMethod[] valuesCache = values();
   public Class[] parameterTypes;

   public static String getMappedName(ReflectionMethod var0) {
      return var0.mappedName;
   }

   public static Class[] getParameterTypes(ReflectionMethod var0) {
      return var0.parameterTypes;
   }

   public Method get() {
      return this.cachedMethod;
   }

    ReflectionMethod(String var3, String var4, Class var5, Class... var6) {
      this.methodName = var3;
      this.mappedName = var4;
      this.declaringClass = var5;
      this.parameterTypes = var6;
   }

   public static Class getDeclaringClass(ReflectionMethod var0) {
      return var0.declaringClass;
   }

   public static String getMethodName(ReflectionMethod var0) {
      return var0.methodName;
   }

   public static Method setCachedMethod(ReflectionMethod var0, Method var1) {
      return var0.cachedMethod = var1;
   }

   public static Method getCachedMethod(ReflectionMethod var0) {
      return var0.cachedMethod;
   }
}
