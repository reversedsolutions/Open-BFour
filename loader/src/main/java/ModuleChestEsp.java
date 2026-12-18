import java.awt.Color;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntityEnderChest;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class ModuleChestEsp extends ModuleBase {
   public static NumberSetting blue;
   public static BooleanSetting rainbow;
   public static NumberSetting green;
   public static NumberSetting red;

   @SubscribeEvent
   public void onRenderWorldLast(RenderWorldLastEvent var1) {
      if (NativeGameApi.isInGame()) {
         int var2 = !rainbow.isEnabled()
            ? new Color((int)red.getValue(), (int)green.getValue(), (int)blue.getValue()).getRGB()
            : ClientUtils.rainbowColorWithOffset(2L, 0L);

         for (TileEntity var4 : mc.theWorld.loadedTileEntityList) {
            if (var4 instanceof TileEntityChest || var4 instanceof TileEntityEnderChest) {
               RenderUtils.drawBlockOutline(var4.getPos(), var2, true);
            }
         }
      }
   }

   public ModuleChestEsp() {
      super("ChestESP", ModuleCategory.render);
      red = new NumberSetting("Red", 0.0, 0.0, 255.0, 1.0);
      green = new NumberSetting("Green", 0.0, 0.0, 255.0, 1.0);
      blue = new NumberSetting("Blue", 255.0, 0.0, 255.0, 1.0);
      rainbow = new BooleanSetting("Rainbow", false);
      this.addSetting(red);
      this.addSetting(green);
      this.addSetting(blue);
      this.addSetting(rainbow);
   }
}
