import java.awt.Color;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.entity.Entity;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.Phase;
import net.minecraftforge.fml.common.gameevent.TickEvent.RenderTickEvent;

public class BpsHud extends Gui {
   public static Minecraft mc = Minecraft.getMinecraft();

   @SubscribeEvent
   public void onRenderTick(RenderTickEvent var1) {
      if (RavenClient.debugEnabled && var1.phase == Phase.END && NativeGameApi.isInGame() && mc.currentScreen == null) {
         ScaledResolution var2 = new ScaledResolution(mc);
         double var3 = NativeGameApi.getEntityBps((Entity)(ModuleFreecam.cameraEntity == null ? mc.thePlayer : (Entity)ModuleFreecam.cameraEntity), 2);
         int var5;
         if (!(var3 < 10.0)) {
            if (!(var3 < 30.0)) {
               if (!(var3 < 60.0)) {
                  if (!(var3 < 160.0)) {
                     var5 = Color.black.getRGB();
                  } else {
                     var5 = Color.red.getRGB();
                  }
               } else {
                  var5 = Color.orange.getRGB();
               }
            } else {
               var5 = Color.yellow.getRGB();
            }
         } else {
            var5 = Color.green.getRGB();
         }

         String var6 = var3 + "bps";
         int var7 = var2.getScaledWidth() / 2 - mc.fontRendererObj.getStringWidth(var6) / 2;
         int var8 = var2.getScaledHeight() / 2 + 15;
         mc.fontRendererObj.drawString(var6, var7, var8, var5, false);
      }
   }
}
