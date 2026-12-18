import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.FrameNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TableSwitchInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

public class ItemRendererTransformer implements AsmTransformer {
   @Override
   public void transform(ClassNode var1, String var2) {
      for (MethodNode var4 : var1.methods) {
         String var5 = this.mmn(var1, var4);
         if (var5.equals("renderItemInFirstPerson") || var5.equals("func_78440_a")) {
            AbstractInsnNode[] var6 = var4.instructions.toArray();
            boolean var7 = false;
            Object var8 = null;
            LabelNode var9 = null;
            int var10 = 0;

            for (int var11 = 0; var11 < var6.length; var11++) {
               AbstractInsnNode var12 = var6[var11];
               if (!var7 && AsmUtils.matchesForward(var12, 180, 198, -1, -1, 25)) {
                  var7 = true;
                  var4.instructions.insertBefore(var12, this.buildAnimationProgressHook((FieldInsnNode)var12));
               }

               if (var12.getOpcode() != 170) {
                  if (var9 != null) {
                     if (var10 <= 0) {
                        if (var12 instanceof LabelNode && var12 == var9) {
                           var10 = 3;
                        }
                     } else if (--var10 == 0) {
                        break;
                     }
                  }
               } else {
                  TableSwitchInsnNode var13 = (TableSwitchInsnNode)var12;
                  if (var13.labels.size() < 5) {
                     break;
                  }

                  var8 = var13.dflt;
                  var9 = (LabelNode)var13.labels.get(3);
               }
            }
         }
      }
   }

   @Override
   public String[] getClassName() {
      return new String[]{"net.minecraft.client.renderer.ItemRenderer"};
   }

   InsnList buildAnimationProgressHook(FieldInsnNode var1) {
      InsnList var2 = new InsnList();
      var2.add(new VarInsnNode(25, 0));
      var2.add(new FieldInsnNode(180, var1.owner, var1.name, var1.desc));
      var2.add(
         new MethodInsnNode(
            184, RavenClassTransformer.postInitRenderClassName, "getItemToRender", "(Lnet/minecraft/item/ItemStack;)Lnet/minecraft/item/ItemStack;", false
         )
      );
      var2.add(new FieldInsnNode(181, var1.owner, var1.name, var1.desc));
      var2.add(new VarInsnNode(23, 2));
      var2.add(new MethodInsnNode(184, RavenClassTransformer.postInitRenderClassName, "setAnimationProgress", "(F)F", false));
      var2.add(new VarInsnNode(56, 2));
      var2.add(new VarInsnNode(25, 0));
      return var2;
   }

   InsnList buildModifyBlockHook(LabelNode var1) {
      InsnList var2 = new InsnList();
      var2.add(new MethodInsnNode(184, RavenClassTransformer.postInitRenderClassName, "modifyBlock", "()Z", false));
      LabelNode var3 = new LabelNode();
      var2.add(new JumpInsnNode(153, var3));
      var2.add(new LabelNode());
      var2.add(new JumpInsnNode(167, var1));
      var2.add(var3);
      var2.add(new FrameNode(3, 0, null, 0, null));
      return var2;
   }
}
