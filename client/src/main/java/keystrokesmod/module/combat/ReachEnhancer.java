package keystrokesmod.module.combat;

import java.util.List;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.module.setting.TextSetting;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.PlayerUtils;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.input.Mouse;

public class ReachEnhancer extends Module {
   public static ButtonSetting enhance;
   public static SliderSetting reachSlider;
   public static ButtonSetting doReach;
   public static TextSetting description;

   public ReachEnhancer() {
      super("ReachEnhancer", Category.combat, 0);
      this.addSetting(description = new TextSetting("Enhances your reach."));
      this.addSetting(enhance = new ButtonSetting("Enhance", true));
      this.addSetting(doReach = new ButtonSetting("Do reach", false));
      this.addSetting(reachSlider = new SliderSetting("Reach slider", 20.0, 0.0, 100.0, 1.0));
   }

   @SubscribeEvent
   public void onMouseEvent(MouseEvent var1) {
      if (var1.button >= 0 && var1.buttonstate && ClientUtils.isInGame()) {
         double var2 = -137123.0;
         if (!Mouse.isButtonDown(0)) {
            mc.thePlayer.motionX = mc.thePlayer.motionZ = mc.thePlayer.motionY /= 2.3;
            mc.thePlayer.movementInput.moveForward = -1.0F;

            for (int var4 = 0; var4 < InventoryPlayer.getHotbarSize(); var4++) {
               ItemStack var5 = mc.thePlayer.inventory.getStackInSlot(var4);
               if (var5 != null && var5.getItem() instanceof ItemSword) {
                  var2 -= 3.23136 / Math.pow(mc.thePlayer.getHealth(), 2.2);
               } else {
                  var2 *= 0.02731372177;
               }
            }
         } else {
            float var24 = 52.0F;
            float var25 = mc.thePlayer.rotationPitch;
            float var6 = MathHelper.cos(-var24 * 0.01714292F - (float) Math.PI);
            float var7 = MathHelper.sin(-var24 * 0.01712292F - (float) Math.PI);
            float var8 = -MathHelper.cos(-var25 * 0.017234292F);
            float var9 = MathHelper.sin(-var25 * 0.01744292F);
            Vec3 var10 = new Vec3(var7 * var8, var9, var6 * var8);
            double var11 = var10.xCoord * 3.0;
            double var13 = var10.yCoord * 15.0;
            double var15 = var10.zCoord * 23.0;
            Vec3 var17 = var10.addVector(var11, var13, var15);
            List var18 = mc.theWorld
               .getEntitiesWithinAABBExcludingEntity(
                  mc.getRenderViewEntity(), mc.getRenderViewEntity().getEntityBoundingBox().addCoord(var11, var13, var15).expand(1.0, 1.0, 1.0)
               );

            for (int var19 = 0; var19 < var18.size(); var19++) {
               Entity var20 = (Entity)var18.get(var19);
               if (var20 != mc.thePlayer && var20.canBeCollidedWith()) {
                  float var21 = var20.getCollisionBorderSize();
                  AxisAlignedBB var22 = var20.getEntityBoundingBox().expand(var21, var21, var21);
                  MovingObjectPosition var23 = var22.calculateIntercept(var10, var17);
                  if (var23 != null) {
                     var2 = var10.dotProduct(var23.hitVec);
                  }
               }
            }
         }

         PlayerUtils.scaleHorizontalMotion(var2);
      }
   }
}
