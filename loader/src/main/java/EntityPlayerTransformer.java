import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

public class EntityPlayerTransformer implements AsmTransformer {
   @Override
   public void transform(ClassNode var1, String var2) {
      for (MethodNode var4 : var1.methods) {
         String var5 = this.mmn(var1, var4);
         if (var5.equals("attackTargetEntityWithCurrentItem") || var5.equals("func_71059_n")) {
            AbstractInsnNode[] var6 = var4.instructions.toArray();

            for (int var7 = 0; var7 < var6.length; var7++) {
               AbstractInsnNode var8 = var6[var7];
               if (AsmUtils.matchesForward(var8, 25, 89, 180, 18, 107, 181)) {
                  var4.instructions.insertBefore(var8, this.createAttackSlowdownInsn());
                  AsmUtils.removeInstructions(var4.instructions, var8, 19);
               }
            }
         } else if (var5.equals("getItemInUseCount") || var5.equals("func_71052_bv")) {
            AbstractInsnNode[] var10 = var4.instructions.toArray();
            boolean var12 = true;

            for (int var14 = 0; var14 < var10.length; var14++) {
               AbstractInsnNode var9 = var10[var14];
               if (var12 && AsmUtils.matchesForward(var9, 25, 180)) {
                  var12 = false;
                  var4.instructions.insertBefore(var9, this.createLoadThisInsn());
               } else if (AsmUtils.matchesForward(var9, 172, -1)) {
                  var4.instructions.insertBefore(var9, this.createGetItemInUseCountInsn());
                  break;
               }
            }
         } else if (var5.equals("isBlocking") || var5.equals("func_70632_aY")) {
            AbstractInsnNode[] var11 = var4.instructions.toArray();

            for (int var13 = 0; var13 < var11.length; var13++) {
               AbstractInsnNode var15 = var11[var13];
               if (AsmUtils.matchesForward(var15, 182, 153, 25, 180, 182)) {
                  var4.instructions.insertBefore(var15, this.createIsBlockingInsn());
                  AsmUtils.removeInstructions(var4.instructions, var15, 17);
               }
            }
         }
      }
   }

   InsnList createAttackSlowdownInsn() {
      InsnList var1 = new InsnList();
      var1.add(new VarInsnNode(25, 1));
      var1.add(new MethodInsnNode(184, RavenClassTransformer.postInitClassName, "onAttackSlowdown", "(Lnet/minecraft/entity/Entity;)V", false));
      return var1;
   }

   @Override
   public String[] getClassName() {
      return new String[]{"net.minecraft.entity.player.EntityPlayer"};
   }

   InsnList createLoadThisInsn() {
      InsnList var1 = new InsnList();
      var1.add(new VarInsnNode(25, 0));
      return var1;
   }

   InsnList createGetItemInUseCountInsn() {
      InsnList var1 = new InsnList();
      var1.add(
         new MethodInsnNode(184, RavenClassTransformer.postInitRenderClassName, "getItemInUseCount", "(Lnet/minecraft/entity/player/EntityPlayer;I)I", false)
      );
      return var1;
   }

   InsnList createIsBlockingInsn() {
      InsnList var1 = new InsnList();
      var1.add(new MethodInsnNode(184, RavenClassTransformer.postInitClassName, "isBlocking", "(Lnet/minecraft/entity/player/EntityPlayer;)Z", false));
      return var1;
   }
}
