package keystrokesmod.asm;

import keystrokesmod.unnamed.ASMUtils;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

public class PlayerUpdateTransformer implements Transformer {
   InsnList createOnUpdateWalkingPlayerHook() {
      InsnList var1 = new InsnList();
      var1.add(new MethodInsnNode(184, HookTransformerManager.postInitClassName, "onUpdateWalkingPlayer", "()V", false));
      return var1;
   }

   @Override
   public String[] getClassName() {
      return new String[]{"net.minecraft.client.entity.EntityPlayerSP"};
   }

   InsnList createOnUpdateHook() {
      InsnList var1 = new InsnList();
      var1.add(new MethodInsnNode(184, HookTransformerManager.postInitClassName, "onUpdate", "()V", false));
      return var1;
   }

   @Override
   public void transform(ClassNode var1, String var2) {
      for (MethodNode var4 : var1.methods) {
         String var5 = this.mmn(var1, var4);
         if (var5.equals("onLivingUpdate") || var5.equals("func_70636_d")) {
            AbstractInsnNode[] var6 = var4.instructions.toArray();

            for (int var7 = 0; var7 < var6.length; var7++) {
               AbstractInsnNode var8 = var6[var7];
               if (var7 != 243) {
                  if (var7 >= 244 && var7 <= 261) {
                     var4.instructions.remove(var8);
                  } else if (var7 == 262) {
                     break;
                  }
               } else {
                  var4.instructions.insert(var8, this.createOnPlayerSlowdownHook());
               }
            }
         } else if (!var5.equals("onUpdateWalkingPlayer") && !var5.equals("func_175161_p")) {
            if (var5.equals("onUpdate") || var5.equals("func_70071_h_")) {
               AbstractInsnNode[] var10 = var4.instructions.toArray();

               for (int var12 = 0; var12 < var10.length; var12++) {
                  AbstractInsnNode var14 = var10[var12];
                  if (ASMUtils.matchesOpcodes(var14, 25, 183, -1, -1, 25)) {
                     var4.instructions.insertBefore(var14, this.createOnUpdateHook());
                     break;
                  }
               }
            }
         } else {
            AbstractInsnNode[] var9 = var4.instructions.toArray();

            for (int var11 = 0; var11 < var9.length; var11++) {
               AbstractInsnNode var13 = var9[var11];
               if (var11 == var9.length - 2) {
                  var4.instructions.insertBefore(var13, this.createOnUpdateWalkingPlayerHook());
                  break;
               }

               var4.instructions.remove(var13);
            }
         }
      }
   }

   InsnList createOnPlayerSlowdownHook() {
      InsnList var1 = new InsnList();
      var1.add(new MethodInsnNode(184, HookTransformerManager.postInitClassName, "onPlayerSlowdown", "()V", false));
      return var1;
   }
}
