import java.util.ListIterator;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

public class GuiUtilRenderComponentsTransformer implements AsmTransformer {
   @Override
   public void transform(ClassNode var1, String var2) {
      for (MethodNode var4 : var1.methods) {
         String var5 = this.mmn(var1, var4);
         if (var5.equalsIgnoreCase("splitText") || var5.equalsIgnoreCase("func_178908_a")) {
            ListIterator var6 = var4.instructions.iterator();

            while (var6.hasNext()) {
               AbstractInsnNode var7 = (AbstractInsnNode)var6.next();
               if (var7 instanceof MethodInsnNode) {
                  MethodInsnNode var8 = (MethodInsnNode)var7;
                  if ((var8.owner.equals("net/minecraft/util/IChatComponent") || var8.owner.equals("eu"))
                     && (var8.name.equals("getUnformattedTextForChat") || var8.name.equals("e"))
                     && var8.desc.equals("(Ljava/lang/String;)")) {
                     var6.add(this.createRenderStringInsn());
                  }
               }
            }
            break;
         }
      }
   }

   AbstractInsnNode createRenderStringInsn() {
      return new MethodInsnNode(184, RavenClassTransformer.preInitClassName, "renderString", "(Ljava/lang/String;)Ljava/lang/String;", false);
   }

   @Override
   public String[] getClassName() {
      return new String[]{"net.minecraft.client.gui.GuiUtilRenderComponents"};
   }
}
