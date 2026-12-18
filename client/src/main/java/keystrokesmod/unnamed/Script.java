package keystrokesmod.unnamed;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.Collections;
import javax.tools.StandardJavaFileManager;
import keystrokesmod.gui.component.GuiComponent;
import keystrokesmod.gui.component.ModuleComponent;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.scripts.Manager_C0141;
import net.minecraft.launchwrapper.Launch;

public class Script {
   public String className;
   public Object instance;
   public String scriptName;
   public boolean hiddenErrors;
   public String sourceCode;
   public boolean failed;
   public Class scriptClass;

   public boolean compile() {
      ScriptManager.currentScript = this;
      File var1 = new File(ScriptManager.compileDirectory);
      if (!var1.exists() || !var1.isDirectory()) {
         var1.mkdir();
      }

      if (Manager_C0141.javaCompiler == null) {
         this.failed = true;
         return false;
      }

      URLClassLoader var2 = null;
      StandardJavaFileManager var3 = null;

      try {
         ScriptDiagnosticListener var4 = new ScriptDiagnosticListener(this, null);
         var3 = Manager_C0141.javaCompiler.getStandardFileManager(var4, null, null);
         ArrayList var5 = new ArrayList();
         var5.add("-d");
         var5.add(ScriptManager.compileDirectory);
         var5.add("-XDuseUnsharedTable");
         boolean var6 = (Boolean)Launch.blackboard.get("fml.deobfuscatedEnvironment");
         if (!var6) {
            var5.add("-classpath");
            String var7 = ScriptManager.classpath;

            try {
               var7 = URLDecoder.decode(var7, "UTF-8");
            } catch (UnsupportedOperationException var23) {
            }

            var5.add(var7);
         }

         ScriptSourceFile var26 = new ScriptSourceFile(this.className, this.sourceCode);
         Manager_C0141.javaCompiler.getTask(null, var3, var4, var5, null, Collections.singletonList(var26)).call();
         var2 = new URLClassLoader(new URL[]{new File(ScriptManager.compileDirectory).toURI().toURL()}, Launch.classLoader);
         this.scriptClass = var2.loadClass(this.className);
         this.instance = this.scriptClass.getDeclaredConstructor().newInstance();
         return true;
      } catch (Exception var24) {
         this.failed = true;
         this.reportError(var24, false);
      } finally {
         this.deleteClassFile();
         if (var2 != null) {
            try {
               var2.close();
            } catch (IOException var22) {
            }
         }

         if (var3 != null) {
            try {
               var3.close();
            } catch (IOException var21) {
            }
         }
      }

      return false;
   }

   public void unload(boolean var1) {
      this.instance = this.scriptClass = null;
      this.deleteClassFile();
      Module var2 = !var1 ? ScriptManager.scripts.get(this) : ScriptManager.scripts.remove(this);
      if (var2 != null) {
         for (GuiComponent var4 : Category.scripts.getManager().getComponents()) {
            if (((ModuleComponent)var4).module == var2) {
               var2.disable();
               Category.scripts.getManager().removeComponent(var2, (ModuleComponent)var4);
               break;
            }
         }
      }
   }

   public void buildSource(String var1) {
      StringBuilder var2 = new StringBuilder();

      for (String var4 : ScriptManager.defaultImports) {
         var2.append("import ").append(var4).append(";\n");
      }

      this.sourceCode = var2
         + "public class "
         + this.className
         + " extends "
         + ScriptManager.scriptBaseClass
         + " {\nfinal static String scriptName = \""
         + this.scriptName
         + "\";\n"
         + var1
         + "\n}";
   }

   public void reportError(Exception var1, boolean var2) {
      if (var1.getCause() != null) {
         if (!var2) {
            ClientUtils.sendMessage("&7Error loading script &b" + this.scriptName);
         } else {
            ClientUtils.sendMessage("&7Runtime error during script &b" + this.scriptName);
         }

         if (!this.hiddenErrors) {
            ClientUtils.sendMessage(" &7err: &c" + var1.getCause().getClass().getSimpleName());
            StackTraceElement[] var3 = var1.getCause().getStackTrace();
            if (var3.length > 0) {
               StackTraceElement var4 = var3[0];

               for (StackTraceElement var8 : var1.getCause().getStackTrace()) {
                  if (var8.getClassName().equalsIgnoreCase(this.className)) {
                     var4 = var8;
                     break;
                  }
               }

               ClientUtils.sendMessage(" &7line: &c" + (var4.getLineNumber() - ScriptManager.lineOffset));
               ClientUtils.sendMessage(" &7src: &c" + (!var2 ? "init" : var4.getMethodName()));
            }
         } else {
            ClientUtils.sendMessage(" &7err: &cHidden due to encryption");
         }
      }
   }

   public Script(String var1) {
      this.scriptName = var1;
      this.className = "sc_" + ClientUtils.encodeBase64(var1, true) + "_" + ClientUtils.randomString(5);
   }

   public boolean invokeVoid(String var1, Object... var2) {
      return RenderHelper.invokeScriptVoid(this, var1, var2);
   }

   public float[] invokeFloatArray(String var1, Object... var2) {
      return RenderHelper.invokeScriptFloatArray(this, var1, var2);
   }

   public int invokeBoolean(String var1, Object... var2) {
      return RenderHelper.invokeScriptBoolean(this, var1, var2);
   }

   public void deleteClassFile() {
      File var1 = new File(ScriptManager.compileDirectory, this.className + ".class");
      if (var1.exists()) {
         var1.delete();
      }
   }
}
