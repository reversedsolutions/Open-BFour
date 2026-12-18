package keystrokesmod.asm;

import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

public class FontRendererTransformer implements Transformer {
   @Override
   public void transform(ClassNode var1, String var2) {
      for (MethodNode var4 : var1.methods) {
         String var5 = this.mmn(var1, var4);
         if (var5.equalsIgnoreCase("renderStringAtPos")
            || var5.equalsIgnoreCase("func_78255_a")
            || var5.equalsIgnoreCase("getStringWidth")
            || var5.equalsIgnoreCase("func_78256_a")) {
            var4.instructions.insertBefore(var4.instructions.getFirst(), this.createRenderStringHook());
         }
      }
   }

   InsnList createRenderStringHook() {
      InsnList var1 = new InsnList();
      var1.add(new VarInsnNode(25, 1));
      var1.add(new MethodInsnNode(184, HookTransformerManager.preInitClassName, "renderString", "(Ljava/lang/String;)Ljava/lang/String;", false));
      var1.add(new VarInsnNode(58, 1));
      return var1;
   }

   @Override
   public String[] getClassName() {
      return new String[]{"net.minecraft.client.gui.FontRenderer"};
   }
}
