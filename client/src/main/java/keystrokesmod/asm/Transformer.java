package keystrokesmod.asm;

import net.minecraftforge.fml.common.asm.transformers.deobf.FMLDeobfuscatingRemapper;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;

public interface Transformer extends Opcodes {
   default String mmn(ClassNode var1, MethodNode var2) {
      return FMLDeobfuscatingRemapper.INSTANCE.mapMethodName(var1.name, var2.name, var2.desc);
   }

   String[] getClassName();

   void transform(ClassNode var1, String var2);
}
