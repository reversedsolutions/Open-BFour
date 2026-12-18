package keystrokesmod.asm;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import java.util.Collection;
import keystrokesmod.tw.handlers.impl.PostInit;
import keystrokesmod.tw.handlers.impl.PreInit;
import keystrokesmod.unnamed.ASMUtils;
import net.minecraft.launchwrapper.IClassTransformer;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.tree.ClassNode;

public class HookTransformerManager implements IClassTransformer {
   public static String postInitClassName = ASMUtils.dotsToSlashes(PostInit.class.getName());
   public Multimap<String, Transformer> transformers = ArrayListMultimap.create();
   public static String preInitClassName = ASMUtils.dotsToSlashes(PreInit.class.getName());

   public byte[] transform(String var1, String var2, byte[] var3) {
      if (var3 == null) {
         return null;
      }

      Collection<Transformer> var4 = this.transformers.get(var2);
      if (!var4.isEmpty()) {
         ClassReader var5 = new ClassReader(var3);
         ClassNode var6 = new ClassNode();
         var5.accept(var6, 8);
         var4.forEach(transformer -> applyTransform(var6, var2, transformer));
         ClassWriter var7 = new ClassWriter(3);

         try {
            var6.accept(var7);
         } catch (Throwable var9) {
         }

         return var7.toByteArray();
      } else {
         return var3;
      }
   }

   void registerTransformer(Transformer var1) {
      for (String var5 : var1.getClassName()) {
         this.transformers.put(var5, var1);
      }
   }

   public HookTransformerManager() {
      this.registerTransformer(new FontRendererTransformer());
      this.registerTransformer(new ChatRenderTransformer());
      this.registerTransformer(new PlayerUpdateTransformer());
      this.registerTransformer(new EntityMovementTransformer());
      this.registerTransformer(new PlayerCombatTransformer());
      this.registerTransformer(new MouseOverTransformer());
      this.registerTransformer(new PacketTransformer());
      this.registerTransformer(new RendererLivingEntityTransformer());
      this.registerTransformer(new MovementInputTransformer());
      this.registerTransformer(new JumpYawTransformer());
   }

   static void applyTransform(ClassNode var0, String var1, Transformer var2) {
      var2.transform(var0, var1);
   }
}
