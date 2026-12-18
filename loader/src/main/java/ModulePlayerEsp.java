import java.awt.Color;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class ModulePlayerEsp extends ModuleBase {
   public static NumberSetting green;
   public static BooleanSetting rainbow;
   public int renderColor = 0;
   public static BooleanSetting health;
   public static BooleanSetting box;
   public static BooleanSetting twoD;
   public static NumberSetting expand;
   public static BooleanSetting shaded;
   public static StringSetting espTypes;
   public static BooleanSetting ring;
   public static BooleanSetting arrow;
   public static BooleanSetting showInvis;
   public static BooleanSetting redOnDamage;
   public static NumberSetting blue;
   public static NumberSetting xShift;
   public static NumberSetting red;

   public ModulePlayerEsp() {
      super("PlayerESP", ModuleCategory.render);
      this.addSetting(red = new NumberSetting("Red", 0.0, 0.0, 255.0, 1.0));
      this.addSetting(green = new NumberSetting("Green", 255.0, 0.0, 255.0, 1.0));
      this.addSetting(blue = new NumberSetting("Blue", 0.0, 0.0, 255.0, 1.0));
      this.addSetting(rainbow = new BooleanSetting("Rainbow", false));
      this.addSetting(espTypes = new StringSetting("ESP Types"));
      this.addSetting(twoD = new BooleanSetting("2D", false));
      this.addSetting(arrow = new BooleanSetting("Arrow", false));
      this.addSetting(box = new BooleanSetting("Box", false));
      this.addSetting(health = new BooleanSetting("Health", true));
      this.addSetting(ring = new BooleanSetting("Ring", false));
      this.addSetting(shaded = new BooleanSetting("Shaded", false));
      this.addSetting(expand = new NumberSetting("Expand", 0.0, -0.3, 2.0, 0.1));
      this.addSetting(xShift = new NumberSetting("X-Shift", 0.0, -35.0, 10.0, 1.0));
      this.addSetting(showInvis = new BooleanSetting("Show invis", true));
      this.addSetting(redOnDamage = new BooleanSetting("Red on damage", true));
   }

   @SubscribeEvent
   public void onRenderWorldLast(RenderWorldLastEvent var1) {
      if (NativeGameApi.isInGame()) {
         int var2 = !rainbow.isEnabled() ? this.renderColor : 0;
         if (!RavenClient.debugEnabled) {
            for (EntityPlayer var6 : mc.theWorld.playerEntities) {
               if (var6 != mc.thePlayer && var6.deathTime == 0 && (showInvis.isEnabled() || !var6.isInvisible()) && !ModuleAntiBot.isBot(var6)) {
                  this.renderEntityEsp(var6, var2);
               }
            }

            return;
         }

         for (Entity var4 : mc.theWorld.loadedEntityList) {
            if (var4 instanceof EntityLivingBase && var4 != mc.thePlayer) {
               this.renderEntityEsp(var4, var2);
            }
         }
      }
   }

   void renderEntityEsp(Entity var1, int var2) {
      if (box.isEnabled()) {
         RenderUtils.drawEntityEsp(var1, 1, expand.getValue(), xShift.getValue(), var2, redOnDamage.isEnabled());
      }

      if (shaded.isEnabled()) {
         RenderUtils.drawEntityEsp(var1, 2, expand.getValue(), xShift.getValue(), var2, redOnDamage.isEnabled());
      }

      if (twoD.isEnabled()) {
         RenderUtils.drawEntityEsp(var1, 3, expand.getValue(), xShift.getValue(), var2, redOnDamage.isEnabled());
      }

      if (health.isEnabled()) {
         RenderUtils.drawEntityEsp(var1, 4, expand.getValue(), xShift.getValue(), var2, redOnDamage.isEnabled());
      }

      if (arrow.isEnabled()) {
         RenderUtils.drawEntityEsp(var1, 5, expand.getValue(), xShift.getValue(), var2, redOnDamage.isEnabled());
      }

      if (ring.isEnabled()) {
         RenderUtils.drawEntityEsp(var1, 6, expand.getValue(), xShift.getValue(), var2, redOnDamage.isEnabled());
      }
   }

   @Override
   public void refreshSettings() {
      this.renderColor = new Color((int)red.getValue(), (int)green.getValue(), (int)blue.getValue()).getRGB();
   }

   @Override
   public void onDisable() {
      RenderUtils.overlayStateFlag = false;
   }
}
