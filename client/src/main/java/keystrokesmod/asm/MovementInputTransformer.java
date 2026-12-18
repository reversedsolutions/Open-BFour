package keystrokesmod.asm;

import keystrokesmod.unnamed.ASMUtils;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

public class MovementInputTransformer implements Transformer {
   @Override
   public String[] getClassName() {
      return new String[]{"net.minecraft.util.MovementInputFromOptions"};
   }

   @Override
   public void transform(ClassNode var1, String var2) {
      for (MethodNode var4 : var1.methods) {
         String var5 = this.mmn(var1, var4);
         if (var5.equals("updatePlayerMoveState") || var5.equals("func_78898_a")) {
            AbstractInsnNode[] var6 = var4.instructions.toArray();

            for (int var7 = 0; var7 < var6.length; var7++) {
               AbstractInsnNode var8 = var6[var7];
               if (ASMUtils.matchesOpcodes(var8, -1, -1, 177, -1)) {
                  var4.instructions.insertBefore(var8, this.createPostPlayerInputHook());
                  return;
               }
            }
            break;
         }
      }
   }

   InsnList createPostPlayerInputHook() {
      InsnList var1 = new InsnList();
      var1.add(new MethodInsnNode(184, HookTransformerManager.postInitClassName, "postPlayerInput", "()V", false));
      return var1;
   }
}
