package keystrokesmod.asm;

import keystrokesmod.unnamed.ASMUtils;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FrameNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

public class PacketTransformer implements Transformer {
   InsnList createProcessPacketSentHook() {
      InsnList var1 = new InsnList();
      var1.add(new VarInsnNode(25, 1));
      var1.add(new MethodInsnNode(184, HookTransformerManager.postInitClassName, "processPacketSent", "(Lnet/minecraft/network/Packet;)Z", false));
      LabelNode var2 = new LabelNode();
      var1.add(new JumpInsnNode(154, var2));
      var1.add(new InsnNode(177));
      var1.add(var2);
      var1.add(new FrameNode(3, 0, null, 0, null));
      return var1;
   }

   @Override
   public void transform(ClassNode var1, String var2) {
      for (MethodNode var4 : var1.methods) {
         String var5 = this.mmn(var1, var4);
         if (!var5.equals("channelRead0")) {
            if (var5.equals("sendPacket") || var5.equals("func_179290_a")) {
               AbstractInsnNode[] var9 = var4.instructions.toArray();

               for (int var10 = 0; var10 < var9.length; var10++) {
                  AbstractInsnNode var11 = var9[var10];
                  if (ASMUtils.matchesOpcodes(var11, -1, -1, 25, 182)) {
                     var4.instructions.insertBefore(var11, this.createProcessPacketSentHook());
                     break;
                  }
               }
            }
         } else {
            AbstractInsnNode[] var6 = var4.instructions.toArray();

            for (int var7 = 0; var7 < var6.length; var7++) {
               AbstractInsnNode var8 = var6[var7];
               if (ASMUtils.matchesOpcodes(var8, 185, -1, -1, 167)) {
                  var4.instructions.insertBefore(var8, this.createProcessPacketReceivedHook());
                  ASMUtils.removeInstructions(var4.instructions, var8, 1);
                  break;
               }
            }
         }
      }
   }

   @Override
   public String[] getClassName() {
      return new String[]{"net.minecraft.network.NetworkManager"};
   }

   InsnList createProcessPacketReceivedHook() {
      InsnList var1 = new InsnList();
      var1.add(
         new MethodInsnNode(
            184,
            HookTransformerManager.postInitClassName,
            "processPacketReceived",
            "(Lnet/minecraft/network/Packet;Lnet/minecraft/network/INetHandler;)V",
            false
         )
      );
      return var1;
   }
}
