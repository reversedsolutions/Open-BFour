package keystrokesmod.asm;

import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

public class MouseOverTransformer implements Transformer {
   InsnList createGetMouseOverHook() {
      InsnList var1 = new InsnList();
      var1.add(new MethodInsnNode(184, HookTransformerManager.postInitClassName, "getMouseOver", "()V", false));
      return var1;
   }

   @Override
   public void transform(ClassNode var1, String var2) {
      for (MethodNode var4 : var1.methods) {
         String var5 = this.mmn(var1, var4);
         if (var5.equals("runTick") || var5.equals("func_71407_l")) {
            AbstractInsnNode[] var6 = var4.instructions.toArray();

            for (int var7 = 0; var7 < var6.length; var7++) {
               AbstractInsnNode var8 = var6[var7];
               if (var7 != 39) {
                  if (var7 >= 40 && var7 <= 45) {
                     var4.instructions.remove(var8);
                  } else if (var7 == 46) {
                     return;
                  }
               } else {
                  var4.instructions.insert(var8, this.createGetMouseOverHook());
               }
            }
            break;
         }
      }
   }

   @Override
   public String[] getClassName() {
      return new String[]{"net.minecraft.client.Minecraft"};
   }
}
