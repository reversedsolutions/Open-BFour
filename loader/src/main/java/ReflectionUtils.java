import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public class ReflectionUtils {
   public static Object eventHandler;
   public static Object scriptHandler;
   public static Object preInitHandler;
   public static boolean mappingFailed;

   static Method findMethod(Object var0, String var1, Class var2, Object... var3) {
      if (var0 != null) {
         for (Method var7 : var0.getClass().getDeclaredMethods()) {
            if (var7.getParameterCount() == var3.length && var7.getReturnType().equals(var2) && var7.getName().equals(var1)) {
               return var7;
            }
         }
      }

      return null;
   }

   public static Object invokeMethod(Object var0, String var1, Class var2, Object... var3) {
      Method var4 = findMethod(var0, var1, var2, var3);
      if (var4 != null) {
         try {
            var4.setAccessible(true);
            return var4.invoke(var0, var3);
         } catch (IllegalAccessException | InvocationTargetException var6) {
         }
      }

      return null;
   }

   public static void initReflectionMappings() {
      for (ReflectedField var3 : ReflectedField.cachedValues) {
         if (!ReflectedField.getSrgName(var3).isEmpty()) {
            try {
               ReflectedField.setResolvedField(var3, ReflectedField.getDeclaringClass(var3).getDeclaredField(ReflectedField.getSrgName(var3)));
            } catch (NoSuchFieldException var7) {
            }
         }

         if (ReflectedField.getResolvedField(var3) == null) {
            try {
               ReflectedField.setResolvedField(var3, ReflectedField.getDeclaringClass(var3).getDeclaredField(ReflectedField.getMcpName(var3)));
            } catch (NoSuchFieldException var8) {
               mappingFailed = true;
               return;
            }
         }

         ReflectedField.getResolvedField(var3).setAccessible(true);
      }

      for (ReflectedMethod var12 : ReflectedMethod.cachedValues) {
         if (!ReflectedMethod.getSrgName(var12).isEmpty()) {
            try {
               ReflectedMethod.setResolvedMethod(
                  var12,
                  ReflectedMethod.getDeclaringClass(var12).getDeclaredMethod(ReflectedMethod.getSrgName(var12), ReflectedMethod.getParameterTypes(var12))
               );
            } catch (NoSuchMethodException var5) {
            }
         }

         if (ReflectedMethod.getResolvedMethod(var12) == null) {
            try {
               ReflectedMethod.setResolvedMethod(
                  var12,
                  ReflectedMethod.getDeclaringClass(var12).getDeclaredMethod(ReflectedMethod.getMcpName(var12), ReflectedMethod.getParameterTypes(var12))
               );
            } catch (NoSuchMethodException var6) {
               mappingFailed = true;
               return;
            }
         }

         ReflectedMethod.getResolvedMethod(var12).setAccessible(true);
      }
   }
}
