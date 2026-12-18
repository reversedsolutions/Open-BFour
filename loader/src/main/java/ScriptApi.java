public class ScriptApi {
   public static void invokeVoid(String var0, Object... var1) {
      if (ReflectionUtils.scriptHandler != null) {
         ReflectionUtils.invokeMethod(ReflectionUtils.scriptHandler, "invoke", void.class, var0, var1);
      }
   }

   public static int invokeInt(String var0, Object... var1) {
      if (ReflectionUtils.scriptHandler == null) {
         return -1;
      }
      Object var2 = ReflectionUtils.invokeMethod(ReflectionUtils.scriptHandler, "invokeBoolean", int.class, var0, var1);
      return var2 instanceof Integer ? (Integer)var2 : -1;
   }

   public static float[] invokeFloatArray(String var0, Object... var1) {
      if (ReflectionUtils.scriptHandler == null) {
         return null;
      }
      Object var2 = ReflectionUtils.invokeMethod(ReflectionUtils.scriptHandler, "invokeFloatArray", float[].class, var0, var1);
      return var2 instanceof float[] ? (float[])var2 : null;
   }
}
