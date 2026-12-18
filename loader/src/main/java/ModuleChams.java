import net.minecraftforge.client.event.RenderPlayerEvent.Post;
import net.minecraftforge.client.event.RenderPlayerEvent.Pre;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;

public class ModuleChams extends ModuleBase {
   @SubscribeEvent
   public void onRenderPlayerPre(Pre var1) {
      if (var1.entity != mc.thePlayer) {
         GL11.glEnable(32823);
         GL11.glPolygonOffset(1.0F, -1100000.0F);
      }
   }

   @SubscribeEvent
   public void onRenderPlayerPost(Post var1) {
      if (var1.entity != mc.thePlayer) {
         GL11.glDisable(32823);
         GL11.glPolygonOffset(1.0F, 1100000.0F);
      }
   }

   public ModuleChams() {
      super("Chams", ModuleCategory.render);
   }
}
