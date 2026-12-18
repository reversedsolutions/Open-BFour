package keystrokesmod.asm;

import keystrokesmod.unnamed.ASMUtils;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

public class RendererLivingEntityTransformer implements Transformer {
   @Override
   public void transform(ClassNode var1, String var2) {
      for (MethodNode var4 : var1.methods) {
         String var5 = this.mmn(var1, var4);
         if (!var5.equals("doRender") && !var5.equals("func_76986_a")) {
            if (var5.equals("renderLayers") || var5.equals("func_177093_a")) {
               AbstractInsnNode[] var9 = var4.instructions.toArray();

               for (int var10 = 0; var10 < var9.length; var10++) {
                  AbstractInsnNode var11 = var9[var10];
                  if (ASMUtils.matchesOpcodes(var11, 25, 25, 23, 23)) {
                     var4.instructions.insertBefore(var11, this.createDoRenderLayerHook());
                     ASMUtils.removeInstructions(var4.instructions, var11, 10);
                     break;
                  }
               }
            }
         } else {
            AbstractInsnNode[] var6 = var4.instructions.toArray();

            for (int var7 = 0; var7 < var6.length; var7++) {
               AbstractInsnNode var8 = var6[var7];
               if (ASMUtils.matchesOpcodes(var8, 180, 25, 180, 25, 180)) {
                  var4.instructions.insertBefore(var8, this.createGetRotationPitchHeadHook());
                  ASMUtils.removeInstructions(var4.instructions, var8, 9);
                  break;
               }
            }
         }
      }
   }

   InsnList createGetRotationPitchHeadHook() {
      InsnList var1 = new InsnList();
      var1.add(new VarInsnNode(23, 9));
      var1.add(new MethodInsnNode(184, HookTransformerManager.postInitClassName, "getRotationPitchHead", "(Lnet/minecraft/entity/EntityLivingBase;F)F", false));
      return var1;
   }

   @Override
   public String[] getClassName() {
      return new String[]{"net.minecraft.client.renderer.entity.RendererLivingEntity"};
   }

   InsnList createDoRenderLayerHook() {
      InsnList var1 = new InsnList();
      var1.add(new VarInsnNode(25, 0));
      var1.add(new VarInsnNode(25, 10));
      var1.add(new VarInsnNode(25, 1));

      for (int var2 = 2; var2 <= 8; var2++) {
         var1.add(new VarInsnNode(23, var2));
      }

      var1.add(
         new MethodInsnNode(
            184,
            HookTransformerManager.postInitClassName,
            "doRenderLayer",
            "(Lnet/minecraft/client/renderer/entity/RendererLivingEntity;Lnet/minecraft/client/renderer/entity/layers/LayerRenderer;Lnet/minecraft/entity/EntityLivingBase;FFFFFFF)V",
            false
         )
      );
      return var1;
   }
}
