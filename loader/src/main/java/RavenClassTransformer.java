import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import java.util.Collection;
import net.minecraft.launchwrapper.IClassTransformer;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.tree.ClassNode;
import xyz.daikirai.raven.tweaker.handlers.PostInit;
import xyz.daikirai.raven.tweaker.handlers.PostInitRender;
import xyz.daikirai.raven.tweaker.handlers.PreInit;

public class RavenClassTransformer implements IClassTransformer {
   public static String postInitClassName = AsmUtils.toInternalName(PostInit.class.getName());
   public static String postInitRenderClassName = AsmUtils.toInternalName(PostInitRender.class.getName());
   public static String preInitClassName = AsmUtils.toInternalName(PreInit.class.getName());
   public Multimap<String, AsmTransformer> transformers = ArrayListMultimap.create();

   public RavenClassTransformer() {
      this.registerTransformer(new FontRendererTransformer());
      this.registerTransformer(new GuiUtilRenderComponentsTransformer());
      this.registerTransformer(new EntityTransformer());
      this.registerTransformer(new EntityPlayerTransformer());
      this.registerTransformer(new EntityPlayerSPTransformer());
      this.registerTransformer(new MinecraftTransformer());
      this.registerTransformer(new NetworkManagerTransformer());
      this.registerTransformer(new RendererLivingEntityTransformer());
      this.registerTransformer(new RenderGlobalTransformer());
      this.registerTransformer(new EntityLivingBaseTransformer());
      this.registerTransformer(new MovementInputTransformer());
      this.registerTransformer(new EntityRendererTransformer());
      this.registerTransformer(new ItemRendererTransformer());
   }

   static void applyTransformer(ClassNode var0, String var1, AsmTransformer var2) {
      var2.transform(var0, var1);
   }

   void registerTransformer(AsmTransformer var1) {
      for (String var5 : var1.getClassName()) {
         this.transformers.put(var5, var1);
      }
   }

   public byte[] transform(String var1, String var2, byte[] var3) {
      if (var3 == null) {
         return null;
      }

      Collection<AsmTransformer> var4 = this.transformers.get(var2);
      if (!var4.isEmpty()) {
         ClassReader var5 = new ClassReader(var3);
         ClassNode var6 = new ClassNode();
         var5.accept(var6, 8);
         var4.forEach(transformer -> applyTransformer(var6, var2, transformer));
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
}
