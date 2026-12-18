package keystrokesmod.asm;

import keystrokesmod.unnamed.ASMUtils;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

public class EntityMovementTransformer implements Transformer {
   InsnList createGetCustomYawHook() {
      InsnList var1 = new InsnList();
      var1.add(new MethodInsnNode(184, HookTransformerManager.postInitClassName, "getCustomYaw", "(Lnet/minecraft/entity/Entity;)F", false));
      return var1;
   }

   @Override
   public String[] getClassName() {
      return new String[]{"net.minecraft.entity.Entity"};
   }

   @Override
   public void transform(ClassNode var1, String var2) {
      for (MethodNode var4 : var1.methods) {
         String var5 = this.mmn(var1, var4);
         if (var5.equals("moveEntity") || var5.equals("func_70091_d")) {
            AbstractInsnNode[] var6 = var4.instructions.toArray();

            for (int var7 = 0; var7 < var6.length; var7++) {
               AbstractInsnNode var8 = var6[var7];
               if (var7 >= 99 && var7 <= 117) {
                  var4.instructions.remove(var8);
               } else if (var7 == 118) {
                  var4.instructions.insertBefore(var8, this.createStopOnEdgeHook());
                  break;
               }
            }
         } else if (var5.equals("moveFlying") || var5.equals("func_70060_a")) {
            AbstractInsnNode[] var10 = var4.instructions.toArray();
            int var11 = 0;

            for (int var12 = 0; var12 < var10.length; var12++) {
               AbstractInsnNode var9 = var10[var12];
               if (ASMUtils.matchesOpcodes(var9, 180, 18, 106)) {
                  var4.instructions.insertBefore(var9, this.createGetCustomYawHook());
                  ASMUtils.removeInstructions(var4.instructions, var9, 1);
                  var11++;
               }

               if (var11 == 2) {
                  break;
               }
            }
         }
      }
   }

   InsnList createStopOnEdgeHook() {
      InsnList var1 = new InsnList();
      var1.add(new VarInsnNode(25, 0));
      var1.add(new MethodInsnNode(184, HookTransformerManager.postInitClassName, "stopOnEdge", "(Lnet/minecraft/entity/Entity;)Z", false));
      var1.add(new VarInsnNode(54, 19));
      return var1;
   }
}
