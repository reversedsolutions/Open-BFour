package keystrokesmod.asm;

import keystrokesmod.unnamed.ASMUtils;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

public class PlayerCombatTransformer implements Transformer {
   InsnList createIsBlockingHook() {
      InsnList var1 = new InsnList();
      var1.add(new MethodInsnNode(184, HookTransformerManager.postInitClassName, "isBlocking", "(Lnet/minecraft/entity/player/EntityPlayer;)Z", false));
      return var1;
   }

   InsnList createGetItemInUseCountHook() {
      InsnList var1 = new InsnList();
      var1.add(new MethodInsnNode(184, HookTransformerManager.postInitClassName, "getItemInUseCount", "(Lnet/minecraft/entity/player/EntityPlayer;I)I", false));
      return var1;
   }

   @Override
   public void transform(ClassNode var1, String var2) {
      for (MethodNode var4 : var1.methods) {
         String var5 = this.mmn(var1, var4);
         if (var5.equals("attackTargetEntityWithCurrentItem") || var5.equals("func_71059_n")) {
            AbstractInsnNode[] var6 = var4.instructions.toArray();

            for (int var7 = 0; var7 < var6.length; var7++) {
               AbstractInsnNode var8 = var6[var7];
               if (ASMUtils.matchesOpcodes(var8, 25, 89, 180, 18, 107, 181)) {
                  var4.instructions.insertBefore(var8, this.createOnAttackSlowdownHook());
                  ASMUtils.removeInstructions(var4.instructions, var8, 19);
               }
            }
         } else if (var5.equals("getItemInUseCount") || var5.equals("func_71052_bv")) {
            AbstractInsnNode[] var10 = var4.instructions.toArray();
            boolean var12 = true;

            for (int var14 = 0; var14 < var10.length; var14++) {
               AbstractInsnNode var9 = var10[var14];
               if (var12 && ASMUtils.matchesOpcodes(var9, 25, 180)) {
                  var12 = false;
                  var4.instructions.insertBefore(var9, this.pushPlayerArgument());
               } else if (ASMUtils.matchesOpcodes(var9, 172, -1)) {
                  var4.instructions.insertBefore(var9, this.createGetItemInUseCountHook());
                  break;
               }
            }
         } else if (var5.equals("isBlocking") || var5.equals("func_70632_aY")) {
            AbstractInsnNode[] var11 = var4.instructions.toArray();

            for (int var13 = 0; var13 < var11.length; var13++) {
               AbstractInsnNode var15 = var11[var13];
               if (ASMUtils.matchesOpcodes(var15, 182, 153, 25, 180, 182)) {
                  var4.instructions.insertBefore(var15, this.createIsBlockingHook());
                  ASMUtils.removeInstructions(var4.instructions, var15, 17);
               }
            }
         }
      }
   }

   InsnList createOnAttackSlowdownHook() {
      InsnList var1 = new InsnList();
      var1.add(new VarInsnNode(25, 1));
      var1.add(new MethodInsnNode(184, HookTransformerManager.postInitClassName, "onAttackSlowdown", "(Lnet/minecraft/entity/Entity;)V", false));
      return var1;
   }

   InsnList pushPlayerArgument() {
      InsnList var1 = new InsnList();
      var1.add(new VarInsnNode(25, 0));
      return var1;
   }

   @Override
   public String[] getClassName() {
      return new String[]{"net.minecraft.entity.player.EntityPlayer"};
   }
}
