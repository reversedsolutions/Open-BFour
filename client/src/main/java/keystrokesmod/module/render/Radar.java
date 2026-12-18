package keystrokesmod.module.render;

import java.awt.Color;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.world.AntiBot;
import keystrokesmod.unnamed.PlayerUtils;
import keystrokesmod.unnamed.RenderUtils;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.Phase;
import net.minecraftforge.fml.common.gameevent.TickEvent.RenderTickEvent;
import org.lwjgl.opengl.GL11;

public class Radar extends Module {
   public static ButtonSetting showTracerLines;
   public int rangeSquared = 360;
   public int radarOffset = 5;
   public int guiScaleFactor = 2;

   @Override
   public void onUpdate() {
      this.guiScaleFactor = new ScaledResolution(mc).getScaleFactor();
   }

   @SubscribeEvent
   public void onRenderTick(RenderTickEvent var1) {
      if (var1.phase == Phase.END && PlayerUtils.canRenderHud()) {
         int var2 = 5;
         int var3 = 70;
         int var4 = var2 + 100;
         int var5 = var3 + 100;
         Gui.drawRect(var2, var3, var4, var5, RenderUtils.darkBackgroundColor);
         Gui.drawRect(var2 - 1, var3 - 1, var4 + 1, var3, -1);
         Gui.drawRect(var2 - 1, var5, var4 + 1, var5 + 1, -1);
         Gui.drawRect(var2 - 1, var3, var2, var5, -1);
         Gui.drawRect(var4, var3, var4 + 1, var5, -1);
         RenderUtils.drawCircle2D(var4 / 2.0 + 3.0, var3 + 52, 5.0, 3, -1);
         GL11.glPushMatrix();
         GL11.glEnable(3089);
         GL11.glScissor(
            var2 * this.guiScaleFactor,
            mc.displayHeight - this.guiScaleFactor * 170,
            var4 * this.guiScaleFactor - this.guiScaleFactor * 5,
            this.guiScaleFactor * 100
         );

         for (EntityPlayer var7 : mc.theWorld.playerEntities) {
            if (var7 != mc.thePlayer && var7.deathTime == 0 && !AntiBot.isBotEntity(var7)) {
               double var8 = var7.getDistanceSqToEntity(mc.thePlayer);
               if (var8 <= 360.0) {
                  double var10 = var7.posX;
                  double var12 = mc.thePlayer.posX;
                  double var14 = var7.posZ;
                  double var16 = mc.thePlayer.posZ;
                  double var18 = var10 - var12;
                  double var20 = var14 - var16;
                  double var22 = Math.atan2(var18, var20) * 57.295780181884766;
                  double var24 = (mc.thePlayer.rotationYaw + var22) % 360.0;
                  double var26 = var8 / 5.0;
                  double var28 = var26 * Math.sin(Math.toRadians(var24));
                  double var30 = var26 * Math.cos(Math.toRadians(var24));
                  if (showTracerLines.getValue()) {
                     GL11.glPushMatrix();
                     GL11.glEnable(3042);
                     GL11.glEnable(2848);
                     GL11.glDisable(2929);
                     GL11.glDisable(3553);
                     GL11.glBlendFunc(770, 771);
                     GL11.glEnable(3042);
                     GL11.glLineWidth(0.5F);
                     GL11.glColor3d(1.0, 1.0, 1.0);
                     GL11.glBegin(2);
                     GL11.glVertex2d(var4 / 2.0 + 3.0, var3 + 52);
                     GL11.glVertex2d(var4 / 2.0 + 3.0 - var28, var3 + 52 - var30);
                     GL11.glEnd();
                     GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                     GL11.glDisable(3042);
                     GL11.glEnable(3553);
                     GL11.glEnable(2929);
                     GL11.glDisable(2848);
                     GL11.glDisable(3042);
                     GL11.glPopMatrix();
                  }

                  RenderUtils.drawCircle2D(var4 / 2.0 + 3.0 - var28, var3 + 52 - var30, 3.0, 4, Color.red.getRGB());
               }
            }
         }

         GL11.glDisable(3089);
         GL11.glPopMatrix();
      }
   }

   public Radar() {
      super("Radar", Category.render, 0);
      this.addSetting(showTracerLines = new ButtonSetting("Show tracer lines", false));
   }
}
