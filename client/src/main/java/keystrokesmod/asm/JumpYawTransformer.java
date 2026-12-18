package keystrokesmod.asm;

import keystrokesmod.unnamed.ASMUtils;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

public class JumpYawTransformer implements Transformer {
   @Override
   public void transform(ClassNode var1, String var2) {
      for (MethodNode var4 : var1.methods) {
         String var5 = this.mmn(var1, var4);
         if (var5.equals("jump") || var5.equals("func_70664_aZ")) {
            AbstractInsnNode[] var6 = var4.instructions.toArray();

            for (int var7 = 0; var7 < var6.length; var7++) {
               AbstractInsnNode var8 = var6[var7];
               if (ASMUtils.matchesOpcodes(var8, 180, 18, 106, 56)) {
                  var4.instructions.insertBefore(var8, this.createGetCustomYawHook());
                  ASMUtils.removeInstructions(var4.instructions, var8, 1);
                  return;
               }
            }
            break;
         }
      }
   }

   InsnList createGetCustomYawHook() {
      InsnList var1 = new InsnList();
      var1.add(new MethodInsnNode(184, HookTransformerManager.postInitClassName, "getCustomYaw", "(Lnet/minecraft/entity/Entity;)F", false));
      return var1;
   }

   @Override
   public String[] getClassName() {
      return new String[]{"net.minecraft.entity.EntityLivingBase"};
   }
}
