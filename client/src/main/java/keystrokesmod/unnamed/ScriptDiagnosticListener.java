package keystrokesmod.unnamed;

import java.io.IOException;
import javax.tools.Diagnostic;
import javax.tools.DiagnosticListener;
import javax.tools.JavaFileObject;

public class ScriptDiagnosticListener implements DiagnosticListener<JavaFileObject> {
   public Script script;

   @Override
   public void report(Diagnostic<? extends JavaFileObject> var1) {
      String var2 = var1.getMessage(null);
      if (!var2.equals("unchecked or unsafe operations")) {
         if (!var2.contains("SpongePowered") && !var2.contains("recompile with")) {
            if (var2.contains("\n")) {
               var2 = var2.split("\n")[0];
            }

            ClientUtils.sendMessage("&7Error loading script &b" + this.script.scriptName);
            if (this.script.hiddenErrors) {
               ClientUtils.sendMessage(" &7err: &cHidden due to encryption");
            } else {
               if (!var2.contains("ScriptDefaults")) {
                  if (var2.contains("cannot access net.")) {
                     var2 = "no suitable constructor found";
                  }
               } else if (!var2.startsWith("incompatible types: ")) {
                  if (!var2.contains("no suitable constructor found")) {
                     if (!var2.contains("cannot be applied to given types")) {
                        if (!var2.contains("bad operand type")) {
                           if (var2.contains("is not public in") || var2.contains("has private access") || var2.contains("has protected access")) {
                              var2 = "cannot find symbol";
                           } else if (!var2.contains("is already defined") && !var2.contains("incomparable types:")) {
                              var2 = "unknown error, please report this to dev (code 1)";
                           } else {
                              var2 = var2.replace("xyz.daikirai.raven.scripts.ScriptDefaults.", "");
                           }
                        } else {
                           var2 = "bad operand type for unary operator";
                        }
                     } else {
                        var2 = "method cannot be applied to given types";
                     }
                  } else {
                     var2 = "no suitable constructor found";
                  }
               } else {
                  StringBuilder var3 = new StringBuilder();
                  String[] var4 = var2.split(" ");

                  for (String var8 : var4) {
                     if (var8.contains("ScriptDefaults.")) {
                        int var9 = var8.lastIndexOf(46);
                        var8 = var8.substring(var9 + 1);
                     }

                     var3.append(var8).append(" ");
                  }

                  var2 = var3.toString();
               }

               if (var2.contains("sc_")) {
                  int var11 = var2.indexOf(" in class");
                  if (var11 == -1) {
                     if (var2.contains(".java")) {
                        if (!var2.contains("unsafe")) {
                           var2 = "unknown error, please report this to dev (code 2)";
                        } else {
                           var2 = "unchecked or unsafe operations";
                        }
                     }
                  } else {
                     StringBuilder var13 = new StringBuilder();
                     var13.append(var2, 0, var11);
                     int var15 = var2.indexOf(" ", var11 + " in class ".length());
                     if (var15 != -1) {
                        var13.append(var2.substring(var15));
                     }

                     var2 = var13.toString();
                  }
               }

               ClientUtils.sendMessage(" &7err: &c" + var2);
               JavaFileObject var12 = (JavaFileObject)var1.getSource();
               if (var12 != null) {
                  try {
                     String var14 = var12.getCharContent(true).toString();
                     int var16 = var14.substring(0, (int)var1.getPosition()).split("\\n").length - ScriptManager.lineOffset;
                     if (var16 < 0) {
                        return;
                     }

                     ClientUtils.sendMessage(" &7line: &c" + var16);
                     String var17 = var14.substring((int)var1.getPosition()).split("\\n")[0].trim();
                     if (!var17.isEmpty()) {
                        ClientUtils.sendMessage(" &7src: &c" + var17);
                     }
                  } catch (IOException var10) {
                  }
               }
            }
         }
      }
   }

   public ScriptDiagnosticListener(Script var1) {
      super();
      this.script = var1;
   }

   public ScriptDiagnosticListener(Script var1, ScriptCompilerSyntheticMarker var2) {
      this(var1);
   }
}
