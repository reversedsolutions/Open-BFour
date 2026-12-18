import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

public class RenderGlobalTransformer implements AsmTransformer {
   @Override
   public void transform(ClassNode var1, String var2) {
      for (MethodNode var4 : var1.methods) {
         String var5 = this.mmn(var1, var4);
         if (!var5.equals("isRenderEntityOutlines") && !var5.equals("func_174985_d")) {
            if (var5.equals("renderEntities") || var5.equals("func_180446_a")) {
               AbstractInsnNode[] var12 = var4.instructions.toArray();
               boolean var13 = var12.length > 1100;
               boolean var14 = true;
               boolean var15 = false;

               for (int var16 = 0; var16 < var12.length; var16++) {
                  AbstractInsnNode var17 = var12[var16];
                  if (!var14) {
                     if (!var15) {
                        if (AsmUtils.matchesForward(var17, 23, 182, -1, -1, 184)) {
                           var4.instructions.insertBefore(var17, this.createRenderOutlineInsn());
                           AsmUtils.removeInstructions(var4.instructions, var17, 35);
                           break;
                        }
                     } else if (AsmUtils.matchesForward(var17, 182)) {
                        AsmUtils.removeInstructions(var4.instructions, var17, !var13 ? 151 : 143);
                        var15 = false;
                     }
                  } else if (AsmUtils.matchesForward(var17, -1, -1, 17, 184, -1)) {
                     AsmUtils.removeInstructions(var4.instructions, var17, 9);
                     var14 = false;
                     var15 = true;
                  }
               }
            }
         } else {
            AbstractInsnNode[] var6 = var4.instructions.toArray();
            boolean var7 = false;
            boolean var8 = true;
            boolean var9 = false;

            for (int var10 = 0; var10 < var6.length; var10++) {
               AbstractInsnNode var11 = var6[var10];
               if (!var7 && var11.getOpcode() == 184) {
                  var7 = true;
               } else {
                  if (var8) {
                     if (var11.getOpcode() != 25) {
                        if (var7) {
                           var4.instructions.remove(var11);
                           continue;
                        }
                     } else {
                        var8 = false;
                        if (!var7) {
                           var4.instructions.insertBefore(var11, new InsnNode(3));
                        }
                     }
                  }

                  if (!AsmUtils.matchesForward(var11, 198, 25, 180, 198)) {
                     if (var11.getOpcode() == 172) {
                        var4.instructions.insertBefore(var11, this.createIsRenderEntityOutlinesInsn());
                        break;
                     }

                     if (!var9 && AsmUtils.matchesForward(var11, 198, 25, 180, 180)) {
                        var9 = true;
                     }

                     if (var9) {
                        var4.instructions.remove(var11);
                     }
                  } else {
                     var4.instructions.remove(var11);
                  }
               }
            }
         }
      }
   }

   @Override
   public String[] getClassName() {
      return new String[]{"net.minecraft.client.renderer.RenderGlobal"};
   }

   InsnList createIsRenderEntityOutlinesInsn() {
      InsnList var1 = new InsnList();
      var1.add(
         new MethodInsnNode(
            184,
            RavenClassTransformer.postInitRenderClassName,
            "isRenderEntityOutlines",
            "(ZLnet/minecraft/client/shader/Framebuffer;Lnet/minecraft/client/shader/ShaderGroup;)Z",
            false
         )
      );
      return var1;
   }

   InsnList createRenderOutlineInsn() {
      InsnList var1 = new InsnList();
      var1.add(new VarInsnNode(25, 2));
      var1.add(new VarInsnNode(23, 3));
      var1.add(
         new MethodInsnNode(
            184,
            RavenClassTransformer.postInitRenderClassName,
            "renderOutline",
            "(Lnet/minecraft/client/shader/Framebuffer;Lnet/minecraft/client/shader/ShaderGroup;Lnet/minecraft/client/renderer/culling/ICamera;F)V",
            false
         )
      );
      return var1;
   }
}
