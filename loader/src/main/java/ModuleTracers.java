import java.awt.Color;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class ModuleTracers extends ModuleBase {
   public boolean previousViewBobbing;
   public static NumberSetting green;
   public static NumberSetting red;
   public static NumberSetting lineWidth;
   public static BooleanSetting rainbow;
   public int renderColor = 0;
   public static BooleanSetting showInvis;
   public static NumberSetting blue;

   @Override
   public void onEnable() {
      this.previousViewBobbing = mc.gameSettings.viewBobbing;
      if (this.previousViewBobbing) {
         mc.gameSettings.viewBobbing = false;
      }
   }

   @Override
   public void refreshSettings() {
      this.renderColor = new Color((int)red.getValue(), (int)green.getValue(), (int)blue.getValue()).getRGB();
   }

   @Override
   public void onDisable() {
      mc.gameSettings.viewBobbing = this.previousViewBobbing;
   }

   @SubscribeEvent
   public void onRenderWorldLast(RenderWorldLastEvent var1) {
      if (NativeGameApi.isInGame()) {
         int var2 = !rainbow.isEnabled() ? this.renderColor : ClientUtils.rainbowColorWithOffset(2L, 0L);
         if (!RavenClient.debugEnabled) {
            for (EntityPlayer var6 : mc.theWorld.playerEntities) {
               if (var6 != mc.thePlayer && var6.deathTime == 0 && (showInvis.isEnabled() || !var6.isInvisible()) && !ModuleAntiBot.isBot(var6)) {
                  RenderUtils.drawTracerLine(var6, var2, (float)lineWidth.getValue());
               }
            }

            return;
         }

         for (Entity var4 : mc.theWorld.loadedEntityList) {
            if (var4 instanceof EntityLivingBase && var4 != mc.thePlayer) {
               RenderUtils.drawTracerLine(var4, var2, (float)lineWidth.getValue());
            }
         }
      }
   }

   public ModuleTracers() {
      super("Tracers", ModuleCategory.render);
      this.addSetting(showInvis = new BooleanSetting("Show invis", true));
      this.addSetting(lineWidth = new NumberSetting("Line Width", 1.0, 1.0, 5.0, 1.0));
      this.addSetting(red = new NumberSetting("Red", 0.0, 0.0, 255.0, 1.0));
      this.addSetting(green = new NumberSetting("Green", 255.0, 0.0, 255.0, 1.0));
      this.addSetting(blue = new NumberSetting("Blue", 0.0, 0.0, 255.0, 1.0));
      this.addSetting(rainbow = new BooleanSetting("Rainbow", false));
   }

   @Override
   public void onPlayerUpdate() {
      if (mc.gameSettings.viewBobbing) {
         mc.gameSettings.viewBobbing = false;
      }
   }
}
