package keystrokesmod.module.render;

import java.awt.Color;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.module.world.AntiBot;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.KeystrokesMod;
import keystrokesmod.unnamed.RenderUtils;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class Tracers extends Module {
   public static SliderSetting blue;
   public int tracerColor = 0;
   public static SliderSetting green;
   public static SliderSetting red;
   public static SliderSetting lineWidth;
   public static ButtonSetting showInvis;
   public boolean previousViewBobbing;
   public static ButtonSetting rainbow;

   public Tracers() {
      super(new char[]{'T', 'r', 'a', 'c', 'e', 'r', 's'}, Category.render, 0);
      this.addSetting(showInvis = new ButtonSetting("Show invis", true));
      this.addSetting(lineWidth = new SliderSetting("Line Width", 1.0, 1.0, 5.0, 1.0));
      this.addSetting(red = new SliderSetting("Red", 0.0, 0.0, 255.0, 1.0));
      this.addSetting(green = new SliderSetting("Green", 255.0, 0.0, 255.0, 1.0));
      this.addSetting(blue = new SliderSetting("Blue", 0.0, 0.0, 255.0, 1.0));
      this.addSetting(rainbow = new ButtonSetting("Rainbow", false));
   }

   @Override
   public void onUpdate() {
      if (mc.gameSettings.viewBobbing) {
         mc.gameSettings.viewBobbing = false;
      }
   }

   @Override
   public void onSettingsChanged() {
      this.tracerColor = new Color((int)red.getValue(), (int)green.getValue(), (int)blue.getValue()).getRGB();
   }

   @Override
   public void onEnable() {
      this.previousViewBobbing = mc.gameSettings.viewBobbing;
      if (this.previousViewBobbing) {
         mc.gameSettings.viewBobbing = false;
      }
   }

   @SubscribeEvent
   public void onRenderWorldLast(RenderWorldLastEvent var1) {
      if (ClientUtils.isInGame()) {
         int var2 = !rainbow.getValue() ? this.tracerColor : ClientUtils.getRainbowColor(2L, 0L);
         if (!KeystrokesMod.debugMode) {
            for (EntityPlayer var4 : mc.theWorld.playerEntities) {
               if (var4 != mc.thePlayer && var4.deathTime == 0 && (showInvis.getValue() || !var4.isInvisible()) && !AntiBot.isBotEntity(var4)) {
                  RenderUtils.drawLineToEntity(var4, (float)lineWidth.getValue(), var2);
               }
            }
         } else {
            for (Entity var6 : mc.theWorld.loadedEntityList) {
               if (var6 instanceof EntityLivingBase && var6 != mc.thePlayer) {
                  RenderUtils.drawLineToEntity(var6, (float)lineWidth.getValue(), var2);
               }
            }
         }
      }
   }

   @Override
   public void onDisable() {
      mc.gameSettings.viewBobbing = this.previousViewBobbing;
   }
}
