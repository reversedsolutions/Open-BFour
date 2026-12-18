package keystrokesmod.module.render;

import java.lang.reflect.Field;
import keystrokesmod.enums.BreakProgressMode;
import keystrokesmod.enums.ReflectField;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.player.BedAura;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.unnamed.BlockUtils;
import keystrokesmod.unnamed.BreakProgressModeSwitch;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.ReflectionManager;
import keystrokesmod.unnamed.RenderUtils;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class BreakProgress extends Module {
   public String progressText;
   public static ButtonSetting fadeIn;
   public static ButtonSetting showBedAura;
   public static ButtonSetting showManual;
   public BlockPos targetPos;
   public float progress;
   public Field blockDamageField;
   public static BreakProgressMode[] modes = BreakProgressMode.values();
   public static SliderSetting mode;
   public static BreakProgressMode currentMode = BreakProgressMode.Percentage;

   @SubscribeEvent
   public void onRenderWorldLast(RenderWorldLastEvent var1) {
      if (this.progress != 0.0F && this.targetPos != null && ClientUtils.isInGame()) {
         double var2 = this.targetPos.getX() + 0.5 - mc.getRenderManager().viewerPosX;
         double var4 = this.targetPos.getY() + 0.5 - mc.getRenderManager().viewerPosY;
         double var6 = this.targetPos.getZ() + 0.5 - mc.getRenderManager().viewerPosZ;
         GlStateManager.pushMatrix();
         GlStateManager.translate((float)var2, (float)var4, (float)var6);
         GlStateManager.rotate(-mc.getRenderManager().playerViewY, 0.0F, 1.0F, 0.0F);
         GlStateManager.rotate(mc.getRenderManager().playerViewX, 1.0F, 0.0F, 0.0F);
         GlStateManager.scale(-0.02266667F, -0.02266667F, -0.02266667F);
         GlStateManager.depthMask(false);
         GlStateManager.disableDepth();
         int var8 = mc.fontRendererObj.getStringWidth(this.progressText) / -2;
         int var9 = -3;
         if (!fadeIn.getValue()) {
            mc.fontRendererObj.drawString(this.progressText, var8, var9, -1, true);
         } else {
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
            int var10 = Math.min(255, (int)(255.0F * this.progress) + 5);
            mc.fontRendererObj.drawString(this.progressText, var8, var9, RenderUtils.withAlpha(-1, var10), true);
            GlStateManager.disableBlend();
         }

         GlStateManager.enableDepth();
         GlStateManager.depthMask(true);
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         GlStateManager.popMatrix();
      }
   }

   void resetProgress() {
      this.progress = 0.0F;
      this.targetPos = null;
      this.progressText = "";
   }

   @Override
   public void onUpdate() {
      if (mc.thePlayer.capabilities.isCreativeMode || !mc.thePlayer.capabilities.allowEdit) {
         this.resetProgress();
      } else if (showBedAura.getValue() && BedAura.damageProgress != 0.0F && BedAura.targetBlock != null) {
         this.progress = Math.min(1.0F, BedAura.damageProgress);
         this.targetPos = BedAura.targetBlock;
         this.updateProgressText();
      } else if (showManual.getValue() && mc.objectMouseOver != null && mc.objectMouseOver.typeOfHit == MovingObjectType.BLOCK) {
         try {
            this.progress = this.blockDamageField.getFloat(mc.playerController);
            if (this.progress == 0.0F) {
               this.resetProgress();
               return;
            }

            this.targetPos = mc.objectMouseOver.getBlockPos();
            this.updateProgressText();
         } catch (IllegalAccessException var2) {
         }
      } else {
         this.resetProgress();
      }
   }

   @Override
   public void onDisable() {
      this.resetProgress();
   }

   @Override
   public void onEnable() {
      if (ReflectionManager.checkError(this)) {
         ;
      }
   }

   public BreakProgress() {
      super("BreakProgress", Category.render, 0);
      this.addSetting(mode = new SliderSetting("Mode", modes, Enum::name, 0.0));
      this.addSetting(showManual = new ButtonSetting("Show Manual", true));
      this.addSetting(showBedAura = new ButtonSetting("Show BedAura", true));
      this.addSetting(fadeIn = new ButtonSetting("Fade in", true));
      this.blockDamageField = ReflectField.curBlockDamageMP.get();
   }

   @Override
   public void onSettingsChanged() {
      currentMode = modes[(int)mode.getValue()];
   }

   void updateProgressText() {
      switch (BreakProgressModeSwitch.modeSwitch[currentMode.ordinal()]) {
         case 1:
            this.progressText = (int)(100.0 * this.progress) + "%";
            break;
         case 2:
            float var1 = BlockUtils.calculateBreakSpeed(mc.theWorld.getBlockState(this.targetPos).getBlock(), mc.thePlayer.getHeldItem(), false);
            this.progressText = ClientUtils.round((1.0F - this.progress) / var1 / 20.0, 1) + "s";
            break;
         case 3:
            this.progressText = String.valueOf(ClientUtils.round(this.progress, 2));
      }
   }
}
