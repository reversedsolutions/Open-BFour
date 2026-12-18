import java.lang.reflect.Method;
import net.minecraft.client.renderer.EntityRenderer;

public enum ReflectedMethod {
   setupCameraTransform("setupCameraTransform", "func_78479_a", EntityRenderer.class, float.class, int.class);

   public String srgName;
   public Method resolvedMethod;
   public String mcpName;
   public static ReflectedMethod[] enumValues = new ReflectedMethod[]{setupCameraTransform};
   public static ReflectedMethod[] cachedValues = getValues();
   public Class[] parameterTypes;
   public Class declaringClass;

    ReflectedMethod(String var3, String var4, Class var5, Class... var6) {
      this.mcpName = var3;
      this.srgName = var4;
      this.declaringClass = var5;
      this.parameterTypes = var6;
   }

   static Class getDeclaringClass(ReflectedMethod var0) {
      return var0.declaringClass;
   }

   static String getMcpName(ReflectedMethod var0) {
      return var0.mcpName;
   }

   public static ReflectedMethod[] getValues() {
      return (ReflectedMethod[])enumValues.clone();
   }

   static Method setResolvedMethod(ReflectedMethod var0, Method var1) {
      return var0.resolvedMethod = var1;
   }

   static String getSrgName(ReflectedMethod var0) {
      return var0.srgName;
   }

   static Class[] getParameterTypes(ReflectedMethod var0) {
      return var0.parameterTypes;
   }

   static Method getResolvedMethod(ReflectedMethod var0) {
      return var0.resolvedMethod;
   }

   public Method get() {
      return this.resolvedMethod;
   }

   public static ReflectedMethod valueOfName(String var0) {
      return Enum.valueOf(ReflectedMethod.class, var0);
   }
}
