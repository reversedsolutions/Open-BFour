import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.RenderLivingEvent.Specials.Pre;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;

public class ModuleNametags extends ModuleBase {
   public static BooleanSetting removeTags;
   public static BooleanSetting unusedToggle;
   public static BooleanSetting showHealth;
   public static BooleanSetting rect;
   public static BooleanSetting showInvis;
   public static NumberSetting offset;

   @SubscribeEvent
   public void onRenderLivingSpecialsPre(Pre var1) {
      if (!removeTags.isEnabled()) {
         if (var1.entity instanceof EntityPlayer && var1.entity != mc.thePlayer && var1.entity.deathTime == 0) {
            EntityPlayer var2 = (EntityPlayer)var1.entity;
            if (!showInvis.isEnabled() && var2.isInvisible()) {
               return;
            }

            if (ModuleAntiBot.isBot(var2) || var2.getDisplayNameString().isEmpty()) {
               return;
            }

            var1.setCanceled(true);
            String var3 = var2.getDisplayName().getFormattedText();
            if (showHealth.isEnabled()) {
               double var4 = var2.getHealth() / var2.getMaxHealth();
               String var6 = (!(var4 < 0.3) ? (!(var4 < 0.5) ? (!(var4 < 0.7) ? "Â§a" : "Â§e") : "Â§6") : "Â§c")
                  + MiscUtils.roundToDecimals(var2.getHealth(), 1);
               var3 = var3 + " " + var6;
            }

            GlStateManager.pushMatrix();
            GlStateManager.translate((float)var1.x + 0.0F, (float)var1.y + var2.height + 0.5F, (float)var1.z);
            GL11.glNormal3f(0.0F, 1.0F, 0.0F);
            GlStateManager.rotate(-mc.getRenderManager().playerViewY, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotate(mc.getRenderManager().playerViewX, 1.0F, 0.0F, 0.0F);
            float var9 = 0.02666667F;
            GlStateManager.scale(-var9, -var9, var9);
            if (var2.isSneaking()) {
               GlStateManager.translate(0.0F, 9.374999F, 0.0F);
            }

            GlStateManager.disableLighting();
            GlStateManager.depthMask(false);
            GlStateManager.disableDepth();
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
            Tessellator var5 = Tessellator.getInstance();
            WorldRenderer var10 = var5.getWorldRenderer();
            int var7 = (int)(-offset.getValue());
            int var8 = mc.fontRendererObj.getStringWidth(var3) / 2;
            GlStateManager.disableTexture2D();
            if (rect.isEnabled()) {
               var10.begin(7, DefaultVertexFormats.POSITION_COLOR);
               var10.pos(-var8 - 1, -1 + var7, 0.0).color(0.0F, 0.0F, 0.0F, 0.25F).endVertex();
               var10.pos(-var8 - 1, 8 + var7, 0.0).color(0.0F, 0.0F, 0.0F, 0.25F).endVertex();
               var10.pos(var8 + 1, 8 + var7, 0.0).color(0.0F, 0.0F, 0.0F, 0.25F).endVertex();
               var10.pos(var8 + 1, -1 + var7, 0.0).color(0.0F, 0.0F, 0.0F, 0.25F).endVertex();
               var5.draw();
            }

            GlStateManager.enableTexture2D();
            mc.fontRendererObj.drawString(var3, -mc.fontRendererObj.getStringWidth(var3) / 2, var7, -1);
            GlStateManager.enableDepth();
            GlStateManager.depthMask(true);
            GlStateManager.enableLighting();
            GlStateManager.disableBlend();
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.popMatrix();
         }
      } else {
         var1.setCanceled(true);
      }
   }

   public ModuleNametags() {
      super("Nametags", ModuleCategory.render);
      this.addSetting(offset = new NumberSetting("Offset", 0.0, -40.0, 40.0, 1.0));
      this.addSetting(rect = new BooleanSetting("Rect", true));
      this.addSetting(showHealth = new BooleanSetting("Show health", true));
      this.addSetting(showInvis = new BooleanSetting("Show invis", true));
      this.addSetting(removeTags = new BooleanSetting("Remove tags", false));
   }
}
