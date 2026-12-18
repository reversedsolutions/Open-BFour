package keystrokesmod.unnamed;

import java.net.URI;
import javax.tools.SimpleJavaFileObject;
import javax.tools.JavaFileObject.Kind;

public class ScriptSourceFile extends SimpleJavaFileObject {
   public String source;

   @Override
   public CharSequence getCharContent(boolean var1) {
      return this.source;
   }

   public ScriptSourceFile(String var1, String var2) {
      super(URI.create("string:///" + var1.replace('.', '/') + Kind.SOURCE.extension), Kind.SOURCE);
      this.source = var2;
   }
}
