package keystrokesmod.tw.handlers.impl;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles.Lookup;
import keystrokesmod.unnamed.RenderHelper;

public class PreInit {
   public static Object findMethodHandle(Object var0, Object var1, Object var2, Object var3, Object var4, Object var5) throws Throwable {
      return (Integer)var0 != 712
         ? (
            (Integer)var0 != 13588
               ? ((Lookup)var1).findSpecial((Class<?>)var2, (String)var3, (MethodType)var4, (Class<?>)var5)
               : ((Lookup)var1).findVirtual((Class<?>)var2, (String)var3, (MethodType)var4)
         )
         : ((Lookup)var1).findStatic((Class<?>)var2, (String)var3, (MethodType)var4);
   }

   public static Object resolveMethodHandle(Object[] var0) throws Throwable {
      try {
         return ((MethodHandle)findMethodHandle(
               Integer.parseInt((String)var0[3]),
               var0[4],
               Class.forName((String)var0[0]),
               var0[1],
               MethodType.fromMethodDescriptorString((String)var0[2], Class.forName(var0[4].toString()).getClassLoader()),
               Class.forName(var0[4].toString())
            ))
            .asType((MethodType)var0[5]);
      } catch (Throwable var2) {
         throw var2;
      }
   }

   public static String renderString(String var0) {
      return RenderHelper.applyNameHider(var0);
   }
}
