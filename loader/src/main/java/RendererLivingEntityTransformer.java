import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

public class RendererLivingEntityTransformer implements AsmTransformer {
   @Override
   public String[] getClassName() {
      return new String[]{"net.minecraft.client.renderer.entity.RendererLivingEntity"};
   }

   InsnList buildHeadRotationHook() {
      InsnList var1 = new InsnList();
      var1.add(new VarInsnNode(23, 9));
      var1.add(
         new MethodInsnNode(184, RavenClassTransformer.postInitRenderClassName, "getRotationPitchHead", "(Lnet/minecraft/entity/EntityLivingBase;F)F", false)
      );
      return var1;
   }

   InsnList buildOutlineRenderHook() {
      InsnList var1 = new InsnList();
      var1.add(new VarInsnNode(25, 0));
      var1.add(new VarInsnNode(25, 1));
      var1.add(new VarInsnNode(23, 17));
      var1.add(new VarInsnNode(23, 16));
      var1.add(new VarInsnNode(23, 14));
      var1.add(new VarInsnNode(23, 12));
      var1.add(new VarInsnNode(23, 13));
      var1.add(new VarInsnNode(23, 9));
      var1.add(
         new MethodInsnNode(
            184,
            RavenClassTransformer.postInitRenderClassName,
            "updateOutlineRender",
            "(Lnet/minecraft/client/renderer/entity/RendererLivingEntity;Lnet/minecraft/entity/EntityLivingBase;FFFFFF)V",
            false
         )
      );
      return var1;
   }

   @Override
   public void transform(ClassNode var1, String var2) {
      for (MethodNode var4 : var1.methods) {
         String var5 = this.mmn(var1, var4);
         if (!var5.equals("doRender") && !var5.equals("func_76986_a")) {
            if (var5.equals("renderLayers") || var5.equals("func_177093_a")) {
               AbstractInsnNode[] var10 = var4.instructions.toArray();

               for (int var11 = 0; var11 < var10.length; var11++) {
                  AbstractInsnNode var12 = var10[var11];
                  if (AsmUtils.matchesForward(var12, 25, 25, 23, 23)) {
                     var4.instructions.insertBefore(var12, this.buildRenderLayerHook());
                     AsmUtils.removeInstructions(var4.instructions, var12, 10);
                     break;
                  }
               }
            }
         } else {
            AbstractInsnNode[] var6 = var4.instructions.toArray();
            boolean var7 = false;

            for (int var8 = 0; var8 < var6.length; var8++) {
               AbstractInsnNode var9 = var6[var8];
               if (!var7 && AsmUtils.matchesForward(var9, 180, 25, 180, 25, 180)) {
                  var4.instructions.insertBefore(var9, this.buildHeadRotationHook());
                  AsmUtils.removeInstructions(var4.instructions, var9, 9);
                  var7 = true;
               }

               if (AsmUtils.matchesForward(var9, 25, 25, 182, 54, -1)) {
                  var4.instructions.insertBefore(var9, this.buildOutlineRenderHook());
                  AsmUtils.removeInstructions(var4.instructions, var9, 24);
                  break;
               }
            }
         }
      }
   }

   InsnList buildRenderLayerHook() {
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
            RavenClassTransformer.postInitRenderClassName,
            "doRenderLayer",
            "(Lnet/minecraft/client/renderer/entity/RendererLivingEntity;Lnet/minecraft/client/renderer/entity/layers/LayerRenderer;Lnet/minecraft/entity/EntityLivingBase;FFFFFFF)V",
            false
         )
      );
      return var1;
   }
}
