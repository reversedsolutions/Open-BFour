package keystrokesmod.module.render;

import java.awt.Color;
import keystrokesmod.enums.ClientTheme;
import keystrokesmod.enums.PlayerEspType;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.module.world.AntiBot;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.ModuleManager;
import keystrokesmod.unnamed.RenderUtils;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;

public class PlayerESP extends Module {
   public int cachedGreen;
   public static ButtonSetting teamColor;
   public static ButtonSetting healthBar;
   public static SliderSetting red;
   public static ButtonSetting redOnDamage;
   public static ButtonSetting rainbow;
   public static int colorRgb = 0;
   public static SliderSetting blue;
   public static PlayerEspType outlineMode = PlayerEspType.Outline;
   public int cachedBlue;
   public static SliderSetting type;
   public int cachedRed;
   public static ButtonSetting showInvis;
   public static SliderSetting green;
   public static ButtonSetting renderSelf;

   public PlayerESP() {
      super("PlayerESP", Category.render, 0);
      this.addSetting(type = new SliderSetting("Type", PlayerEspType.cachedValues, Enum::name, outlineMode.ordinal()));
      this.addSetting(red = new SliderSetting("Red", 0.0, 0.0, 255.0, 1.0));
      this.addSetting(green = new SliderSetting("Green", 255.0, 0.0, 255.0, 1.0));
      this.addSetting(blue = new SliderSetting("Blue", 255.0, 0.0, 255.0, 1.0));
      this.addSetting(rainbow = new ButtonSetting("Rainbow", false));
      this.addSetting(healthBar = new ButtonSetting("Health bar", true));
      this.addSetting(redOnDamage = new ButtonSetting("Red on damage", false));
      this.addSetting(renderSelf = new ButtonSetting("Render self", false));
      this.addSetting(teamColor = new ButtonSetting("Team color", false));
      this.addSetting(showInvis = new ButtonSetting("Show invis", true));
   }

   @Override
   public void onSettingsChanged() {
      outlineMode = PlayerEspType.cachedValues[type.getValueInt()];
      int var1 = red.getValueInt();
      int var2 = green.getValueInt();
      int var3 = blue.getValueInt();
      if (var1 != this.cachedRed || var2 != this.cachedGreen || var3 != this.cachedBlue) {
         colorRgb = new Color(this.cachedRed = var1, this.cachedGreen = var2, this.cachedBlue = var3).getRGB();
      }
   }

   public static boolean isOutlineEnabled(boolean var0) {
      if (ModuleManager.isEnabled(ModuleManager.playerEsp) && outlineMode == PlayerEspType.Outline) {
         if (var0) {
            outlineMode = PlayerEspType.None;
            ClientUtils.sendModuleMessage(ModuleManager.playerEsp, "&cFast render must be disabled!");
         }

         return !var0;
      } else {
         return false;
      }
   }

   public static boolean shouldRenderEntity(Entity var0) {
      return (renderSelf.getValue() || var0 != mc.thePlayer) && !AntiBot.isBot(var0, true);
   }

   public static int getEntityColor(EntityLivingBase var0) {
      int var1;
      if (redOnDamage.getValue() && var0.hurtTime != 0) {
         var1 = ClientTheme.FLARE.primaryRgb;
      } else if (teamColor.getValue() && var0 instanceof EntityPlayer) {
         var1 = RenderUtils.getEntityTeamColor(var0);
      } else if (!rainbow.getValue()) {
         var1 = colorRgb;
      } else {
         var1 = 0;
      }

      return var1;
   }

   public static void renderEntityEsp(EntityLivingBase var0, float var1) {
      int var2 = getEntityColor(var0);
      if (healthBar.getValue()) {
         RenderUtils.drawEntityESP(var0, 4, var2, var1);
      }

      if (outlineMode != PlayerEspType.None && outlineMode != PlayerEspType.Outline) {
         RenderUtils.drawEntityESP(var0, outlineMode.renderMode, var2, var1);
      }
   }
}
