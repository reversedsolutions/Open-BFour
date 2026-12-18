package keystrokesmod.unnamed;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;
import keystrokesmod.enums.ReflectField;
import keystrokesmod.enums.ReflectionMethod;
import keystrokesmod.module.Module;

public class ReflectionManager {
   public static boolean reflectionError;

   public static Object invokeStaticMethod(String var0, String var1, Class var2, Object... var3) {
      try {
         Class var4 = Class.forName(var0);
         Method var5 = findMethod(var4, var1, var2, var3);
         if (var5 != null) {
            var5.setAccessible(true);
            return var5.invoke(null, var3);
         }
      } catch (IllegalAccessException | InvocationTargetException | ClassNotFoundException var6) {
      }

      return null;
   }

   public static boolean checkError(Module var0) {
      if (!reflectionError) {
         return false;
      }

      ClientUtils.sendMessage("&cThere was an error with &b" + var0.getName() + "&c, try relaunching!");
      var0.disable();
      return true;
   }

   static Method findMethod(Class var0, String var1, Class var2, Object... var3) {
      if (var0 != null) {
         for (Method var7 : var0.getDeclaredMethods()) {
            if (var7.getParameterCount() == var3.length && var7.getReturnType().equals(var2) && var7.getName().equals(var1)) {
               return var7;
            }
         }
      }

      return null;
   }

   public static void init() {
      boolean var0 = false;
      String var1 = "";

      for (String var3 : (List<String>)ClientUtils.getJvmArguments(8713, 91)) {
         String var4 = var3.toLowerCase();
         if (var4.contains("-javaagent")
            || var4.contains("-agent")
            || var4.contains("-xdebug")
            || var4.contains("-xrun")
            || var4.contains("+startattachlistener")
            || var4.contains("dumploadedclasslist=")
            || var4.contains("traceclassloading=")
            || var4.contains("-xbootclasspath")
            || var4.contains(".truststore=")
            || var4.contains(".truststorepassword=")) {
            if (var4.length() > 200) {
               var4 = var4.substring(0, 200) + "...";
            }

            var4 = var4.replace("/", "%s%");
            var0 = true;
            KeystrokesMod.tamperReport = KeystrokesMod.tamperReport + "??" + var4;
            KeystrokesMod.tamperReason = "awdcjn81c28i";
            break;
         }

         if (var4.contains("-noverify") || var4.contains("-xverify")) {
            var1 = var4;
         }
      }

      if (!var0 && !var1.isEmpty()) {
         KeystrokesMod.tamperReport = KeystrokesMod.tamperReport + "??" + var1;
         KeystrokesMod.tamperReason = "dmkc1u2h9u28d";
      }

      for (ReflectField var5 : ReflectField.cachedValues) {
         if (!ReflectField.getSrgName(var5).isEmpty()) {
            try {
               ReflectField.setField(var5, ReflectField.getDeclaringClass(var5).getDeclaredField(ReflectField.getSrgName(var5)));
            } catch (NoSuchFieldException var10) {
            }
         }

         if (ReflectField.getField(var5) == null && !ReflectField.getFieldName(var5).isEmpty()) {
            try {
               ReflectField.setField(var5, ReflectField.getDeclaringClass(var5).getDeclaredField(ReflectField.getFieldName(var5)));
            } catch (NoSuchFieldException var9) {
               reflectionError = true;
               return;
            }
         }

         ReflectField.getField(var5).setAccessible(true);
      }

      try {
         Field var13 = ClassLoader.class.getDeclaredField("loadedLibraryNames");
         var13.setAccessible(true);

         for (String var23 : new ArrayList<String>((Vector<String>)var13.get(ClientConfigIO.class.getClassLoader()))) {
            if (var23.contains("instrument.dll")) {
               KeystrokesMod.tamperReport = KeystrokesMod.tamperReport + "??dh812872awdinstrument.dll";
               KeystrokesMod.tamperReason = "d09awdaihkond12";
               break;
            }

            if (var23.contains("attach.dll")) {
               KeystrokesMod.tamperReport = KeystrokesMod.tamperReport + "??dh812872awdattach.dll";
               KeystrokesMod.tamperReason = "cdmkomaw82dmc";
               break;
            }
         }
      } catch (Exception var11) {
      }

      for (ReflectionMethod var24 : ReflectionMethod.valuesCache) {
         if (!ReflectionMethod.getMappedName(var24).isEmpty()) {
            try {
               ReflectionMethod.setCachedMethod(
                  var24,
                  ReflectionMethod.getDeclaringClass(var24).getDeclaredMethod(ReflectionMethod.getMappedName(var24), ReflectionMethod.getParameterTypes(var24))
               );
            } catch (NoSuchMethodException var8) {
            }
         }

         if (ReflectionMethod.getCachedMethod(var24) == null && !ReflectionMethod.getMethodName(var24).isEmpty()) {
            try {
               ReflectionMethod.setCachedMethod(
                  var24,
                  ReflectionMethod.getDeclaringClass(var24).getDeclaredMethod(ReflectionMethod.getMethodName(var24), ReflectionMethod.getParameterTypes(var24))
               );
            } catch (NoSuchMethodException var7) {
               reflectionError = true;
               return;
            }
         }

         ReflectionMethod.getCachedMethod(var24).setAccessible(true);
      }

      SecurityManager var15 = System.getSecurityManager();
      if (var15 != null && !var15.toString().startsWith("net.minecraftforge.fml.relauncher.FMLSecurityManager")) {
         KeystrokesMod.tamperReport = KeystrokesMod.tamperReport + "??mcd2knajwd" + System.getSecurityManager().toString();
         KeystrokesMod.tamperReason = "adwckjndjcnj";
      }
   }
}
