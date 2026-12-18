import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class ModuleTargetHud extends ModuleBase {
   public static int screenHeight;
   public static FontRenderer fontRenderer;
   public static int screenWidth;
   public ScaledResolution scaledResolution = new ScaledResolution(Minecraft.getMinecraft());
   public static BooleanSetting unusedToggle;

   @SubscribeEvent
   public void onRenderGameOverlay(RenderGameOverlayEvent var1) {
      if (var1.type == ElementType.CROSSHAIRS && NativeGameApi.isInGame()) {
         if (mc.currentScreen == null && !mc.gameSettings.showDebugInfo) {
            screenHeight = this.scaledResolution.getScaledHeight();
            screenWidth = this.scaledResolution.getScaledWidth();
            Gui.drawRect(screenWidth - 10, 0, screenWidth, screenHeight, -1879048192);
            Gui.drawRect((int)(screenWidth * 0.65), (int)(screenHeight * 0.65), (int)(screenWidth * 0.75), (int)(screenHeight * 0.75), -47872);
         }
      }
   }

   public ModuleTargetHud() {
      super("Target HUD", ModuleCategory.render);
      screenHeight = this.scaledResolution.getScaledHeight();
      screenWidth = this.scaledResolution.getScaledWidth();
      fontRenderer = mc.fontRendererObj;
   }
}
