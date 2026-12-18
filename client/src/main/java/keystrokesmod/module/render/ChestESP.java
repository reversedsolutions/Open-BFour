package keystrokesmod.module.render;

import java.awt.Color;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.RenderUtils;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntityEnderChest;
import net.minecraft.util.BlockPos;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class ChestESP extends Module {
   public static ButtonSetting shade;
   public static ButtonSetting outline;
   public static SliderSetting red;
   public static ButtonSetting rainbow;
   public static ButtonSetting disableIfOpened;
   public static SliderSetting green;
   public static SliderSetting blue;

   @SubscribeEvent
   public void onRenderWorldLast(RenderWorldLastEvent var1) {
      if (ClientUtils.isInGame()) {
         int var2 = !rainbow.getValue()
            ? new Color((int)red.getValue(), (int)green.getValue(), (int)blue.getValue()).getRGB()
            : ClientUtils.getRainbowColor(2L);

         for (TileEntity var4 : mc.theWorld.loadedTileEntityList) {
            if (!(var4 instanceof TileEntityChest)) {
               if (var4 instanceof TileEntityEnderChest && (!disableIfOpened.getValue() || !(((TileEntityEnderChest)var4).lidAngle > 0.0F))) {
                  this.renderChestBox(var4.getPos(), var2);
               }
            } else if (!disableIfOpened.getValue() || !(((TileEntityChest)var4).lidAngle > 0.0F)) {
               this.renderChestBox(var4.getPos(), var2);
            }
         }
      }
   }

   void renderChestBox(BlockPos var1, int var2) {
      RenderUtils.drawBlockBoxWithBounds(var1, 0.0625F, 0.0F, 0.0625F, 0.9375F, 0.875F, 0.9375F, var2, outline.getValue(), shade.getValue());
   }

   public ChestESP() {
      super("ChestESP", Category.render, 0);
      this.addSetting(red = new SliderSetting("Red", 0.0, 0.0, 255.0, 1.0));
      this.addSetting(green = new SliderSetting("Green", 200.0, 0.0, 255.0, 1.0));
      this.addSetting(blue = new SliderSetting("Blue", 200.0, 0.0, 255.0, 1.0));
      this.addSetting(rainbow = new ButtonSetting("Rainbow", false));
      this.addSetting(outline = new ButtonSetting("Outline", false));
      this.addSetting(shade = new ButtonSetting("Shade", true));
      this.addSetting(disableIfOpened = new ButtonSetting("Disable if opened", false));
   }
}
