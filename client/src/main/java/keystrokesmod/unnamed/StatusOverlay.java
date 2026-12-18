package keystrokesmod.unnamed;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import keystrokesmod.Defaults;
import keystrokesmod.module.combat.KillAura;
import keystrokesmod.module.render.BedESP;
import keystrokesmod.module.render.TargetHUD;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.util.Vec3;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.Phase;
import net.minecraftforge.fml.common.gameevent.TickEvent.RenderTickEvent;

public class StatusOverlay implements Defaults {
   public int maxWidth;

   @SubscribeEvent
   public void onAttackEntity(AttackEntityEvent var1) {
      if (KeystrokesMod.debugMode && ClientUtils.isInGame()) {
         if (ClientUtils.mc.objectMouseOver != null
            && ClientUtils.mc.objectMouseOver.typeOfHit == MovingObjectType.ENTITY
            && ClientUtils.mc.objectMouseOver.entityHit.getEntityId() == var1.target.getEntityId()) {
            Vec3 var2 = ClientUtils.mc.getRenderViewEntity().getPositionEyes(1.0F);
            double var3 = ClientUtils.mc.objectMouseOver.hitVec.distanceTo(var2);
            ClientUtils.sendMessage("&7attacking &b" + var1.target.getName() + " &7from &d" + ClientUtils.round(var3, 3) + " &7blocks");
         }
      }
   }

   @SubscribeEvent
   public void onRenderTick(RenderTickEvent var1) {
      if (KeystrokesMod.debugMode && var1.phase == Phase.END && PlayerUtils.canRenderHud()) {
         RenderUtils.drawSpeedHud(true, true);
         ArrayList<String> var2 = new ArrayList<>();
         if (ModuleManager.isEnabled(ModuleManager.bedEsp)) {
            this.addLine(var2, "&6BedESP &7t&b" + BedESP.lastScanTimeMs + "ms &7c&b" + BedESP.lastScanIntervalMs + "ms");
         }

         if (!var2.isEmpty()) {
            ScaledResolution var3 = new ScaledResolution(mc);
            int var4 = 5;
            int var5 = var3.getScaledHeight() / 3 - 30;
            int var6 = 0;
            Gui.drawRect(0, var5 - 7, this.maxWidth + var4 + var4, var5 + var2.size() * 12, RenderUtils.darkBackgroundColor);

            for (String var8 : var2) {
               mc.fontRendererObj.drawString(var8, var4, var5 + var6, -1);
               var6 += 12;
            }
         }
      }
   }

   void addLine(List<String> var1, String var2) {
      var2 = ClientUtils.translateColors(var2);
      int var3 = mc.fontRendererObj.getStringWidth(var2);
      if (var3 > this.maxWidth) {
         this.maxWidth = var3;
      }

      var1.add(var2);
   }

   @SubscribeEvent
   public void onRenderWorldLast(RenderWorldLastEvent var1) {
      if (KeystrokesMod.debugMode && ClientUtils.isInGame()) {
         if (KillAura.target != null && (!ModuleManager.isEnabled(ModuleManager.targetHud) || !TargetHUD.renderESP.getValue())) {
            RenderUtils.drawEntityESP(KillAura.target, 2, Color.red.getRGB(), var1.partialTicks);
         }
      }
   }
}
