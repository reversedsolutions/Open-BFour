import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

public class EntityRendererTransformer implements AsmTransformer {
   public static LabelNode cameraClipLabel;

   @Override
   public String[] getClassName() {
      return new String[]{"net.minecraft.client.renderer.EntityRenderer"};
   }

   @Override
   public void transform(ClassNode var1, String var2) {
      for (MethodNode var4 : var1.methods) {
         String var5 = this.mmn(var1, var4);
         if (!var5.equals("hurtCameraEffect") && !var5.equals("func_78482_e")) {
            if (var5.equals("orientCamera") || var5.equals("func_78467_g")) {
               AbstractInsnNode[] var10 = var4.instructions.toArray();
               boolean var11 = false;

               for (int var12 = 0; var12 < var10.length; var12++) {
                  AbstractInsnNode var9 = var10[var12];
                  if (var11) {
                     if (AsmUtils.matchesForward(var9, 25, 180, 180, 180, 5, 160, -1, -1, 18)) {
                        var4.instructions.insertBefore(var9, this.buildCameraClipLabelHook());
                        break;
                     }
                  } else if (AsmUtils.matchesForward(var9, 23, 18, 110, 18, 106, 184, 118, 23)) {
                     var4.instructions.insertBefore(var9, this.buildCameraClipHook());
                     var11 = true;
                  }
               }
            }
         } else {
            AbstractInsnNode[] var6 = var4.instructions.toArray();

            for (int var7 = 0; var7 < var6.length; var7++) {
               AbstractInsnNode var8 = var6[var7];
               if (AsmUtils.matchesForward(var8, 18, 106, 11)) {
                  var4.instructions.insertBefore(var8, this.buildHurtCamHook());
                  var4.instructions.remove(var8);
                  break;
               }
            }
         }
      }
   }

   InsnList buildHurtCamHook() {
      InsnList var1 = new InsnList();
      var1.add(new MethodInsnNode(184, RavenClassTransformer.postInitClassName, "getHurtCam", "()F", false));
      return var1;
   }

   InsnList buildCameraClipHook() {
      InsnList var1 = new InsnList();
      var1.add(new MethodInsnNode(184, RavenClassTransformer.postInitRenderClassName, "shouldCameraClip", "()Z", false));
      var1.add(new JumpInsnNode(153, cameraClipLabel = new LabelNode()));
      return var1;
   }

   InsnList buildCameraClipLabelHook() {
      InsnList var1 = new InsnList();
      var1.add(cameraClipLabel);
      return var1;
   }
}
