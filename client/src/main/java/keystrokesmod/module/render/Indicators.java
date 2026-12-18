package keystrokesmod.module.render;

import java.util.HashSet;
import keystrokesmod.enums.IndicatorProjectile;
import keystrokesmod.enums.IndicatorShape;
import keystrokesmod.enums.ReflectField;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.unnamed.BlockUtils;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.HypixelUtils;
import keystrokesmod.unnamed.KeystrokesMod;
import keystrokesmod.unnamed.ModuleManager;
import keystrokesmod.unnamed.PlayerUtils;
import keystrokesmod.unnamed.RenderUtils;
import net.minecraft.block.Block;
import net.minecraft.block.BlockAir;
import net.minecraft.block.BlockFire;
import net.minecraft.block.BlockLiquid;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityEnderPearl;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityLargeFireball;
import net.minecraft.util.BlockPos;
import net.minecraft.util.Vec3;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.Phase;
import net.minecraftforge.fml.common.gameevent.TickEvent.RenderTickEvent;
import org.lwjgl.opengl.GL11;

public class Indicators extends Module {
   public static ButtonSetting renderItem;
   public static ButtonSetting renderPlayers;
   public static ButtonSetting renderOnlyThreats;
   public static ButtonSetting renderEnderPearls;
   public long spawnDistanceSq;
   public int cleanupCounter;
   public static ButtonSetting renderFireballs;
   public static SliderSetting arrow;
   public static ButtonSetting renderArrows;
   public HashSet<Entity> trackedEntities = new HashSet<>();
   public double arrowDistanceSq = Math.pow(6.0, 2.0);
   public static ButtonSetting itemColors;
   public static SliderSetting circleRadius;
   public static IndicatorShape[] arrowStyles = IndicatorShape.values();
   public long spawnDelayMs = 400L;
   public static IndicatorShape arrowStyle = IndicatorShape.Caret;

   void renderIndicator(Entity var1, IndicatorProjectile var2, float var3) {
      if (this.shouldRenderIndicator(var1, var2)) {
         int var4 = itemColors.getValue() && var2.color != null ? var2.color.rgb : -1;
         double var5 = var1.lastTickPosX + (var1.posX - var1.lastTickPosX) * var3;
         double var7 = var1.height / 2.0F + var1.lastTickPosY + (var1.posY - var1.lastTickPosY) * var3;
         double var9 = var1.lastTickPosZ + (var1.posZ - var1.lastTickPosZ) * var3;
         ScaledResolution var11 = new ScaledResolution(mc);
         Vec3 var12 = RenderUtils.worldToScreen(var5, var7, var9, var11.getScaleFactor(), var3);
         if (var12 != null) {
            double var13 = var12.xCoord - var11.getScaledWidth() / 2.0;
            double var15 = var12.yCoord - var11.getScaledHeight() / 2.0;
            boolean var17 = var12.zCoord < 1.0003684;
            if (!var17) {
               var13 *= -1.0;
               var15 *= -1.0;
            }

            double var18 = Math.atan2(var13, var15);
            double var20 = Math.atan2(var15, var13) * 57.295780181884766 + 90.0;
            double var22 = Math.hypot(var13, var15);
            double var24 = circleRadius.getValue();
            if (renderItem.getValue()) {
               var24 += 20.0;
            }

            if (var17 && var22 < var24 + 15.0) {
               return;
            }

            double var26 = var11.getScaledWidth() / 2.0;
            double var28 = var11.getScaledHeight() / 2.0;
            double var30 = Math.sin(var18);
            double var32 = Math.cos(var18);
            double var34 = var26 + var24 * var30;
            double var36 = var28 + var24 * var32;
            GlStateManager.pushMatrix();
            GlStateManager.translate(var34, var36, 0.0);
            GlStateManager.rotate((float)var20, 0.0F, 0.0F, 1.0F);
            GlStateManager.scale(1.0F, 1.0F, 1.0F);
            if (arrowStyle != IndicatorShape.Caret) {
               if (arrowStyle != IndicatorShape.Greater_than) {
                  if (arrowStyle == IndicatorShape.Triangle) {
                     RenderUtils.drawCircle2D(0.0, 0.0, 5.0, 3, var4);
                  }
               } else {
                  GlStateManager.rotate(-90.0F, 0.0F, 0.0F, 1.0F);
                  GlStateManager.scale(1.5, 1.5, 1.5);
                  mc.fontRendererObj.drawString(">", -2.0F, -4.0F, var4, false);
               }
            } else {
               if (var4 != -1) {
                  GL11.glColor3d(var2.color.red, var2.color.green, var2.color.blue);
               } else {
                  GL11.glColor3d(1.0, 1.0, 1.0);
               }

               GL11.glEnable(3042);
               GL11.glDisable(3553);
               GL11.glBlendFunc(770, 771);
               GL11.glEnable(2848);
               double var38 = 0.6108652353286743;
               double var40 = 9.0;
               double var42 = 5.0;
               GL11.glLineWidth(3.0F);
               GL11.glBegin(3);
               GL11.glVertex2d(Math.sin(-var38) * var40, Math.cos(-var38) * var40 - var42);
               GL11.glVertex2d(0.0, -var42);
               GL11.glVertex2d(Math.sin(var38) * var40, Math.cos(var38) * var40 - var42);
               GL11.glEnd();
               GL11.glEnable(3553);
               GL11.glDisable(3042);
               GL11.glDisable(2848);
            }

            GlStateManager.popMatrix();
            var34 = var26 + (var24 - 13.0) * var30;
            var36 = var28 + (var24 - 13.0) * var32;
            GlStateManager.pushMatrix();
            GlStateManager.translate(var34, var36, 0.0);
            GlStateManager.scale(0.8, 0.8, 0.8);
            String var50 = (int)mc.thePlayer.getDistanceToEntity(var1) + "m";
            mc.fontRendererObj.drawString(var50, -mc.fontRendererObj.getStringWidth(var50) / 2.0F, -4.0F, -1, true);
            GlStateManager.popMatrix();
            if (renderItem.getValue()) {
               GlStateManager.pushMatrix();
               if (var2 != IndicatorProjectile.Arrow) {
                  var34 = var26 + (var24 - 29.0) * var30;
                  var36 = var28 + (var24 - 29.0) * var32;
                  GlStateManager.translate(var34, var36, 0.0);
                  GlStateManager.scale(1.0F, 1.0F, 1.0F);
                  mc.getRenderItem().renderItemIntoGUI(var2.itemStack, -8, -9);
               } else {
                  var34 = var26 + (var24 - 26.0) * var30;
                  var36 = var28 + (var24 - 26.0) * var32;
                  GlStateManager.translate(var34, var36, 0.0);
                  GlStateManager.scale(1.0F, 1.0F, 1.0F);
                  GlStateManager.rotate((float)var20 - 45.0F, 0.0F, 0.0F, 1.0F);
                  mc.getRenderItem().renderItemIntoGUI(var2.itemStack, -12, -4);
               }

               GlStateManager.popMatrix();
            }
         }
      }
   }

   @Override
   public void onSettingsChanged() {
      arrowStyle = arrowStyles[arrow.getValueInt()];
   }

   @SubscribeEvent
   public void onEntityJoinWorld(EntityJoinWorldEvent var1) {
      if (var1.world.isRemote) {
         if (var1.entity != mc.thePlayer) {
            if (ClientUtils.isInGame()) {
               if (!(var1.entity instanceof EntityArrow)) {
                  if (!(var1.entity instanceof EntityEnderPearl)) {
                     if (var1.entity instanceof EntityLargeFireball
                        && renderFireballs.getValue()
                        && (
                           ClientUtils.elapsedSince(PlayerUtils.lastFireballTime) > this.spawnDelayMs
                              || mc.thePlayer.getDistanceSqToEntity(var1.entity) > this.spawnDistanceSq
                        )) {
                        this.trackedEntities.add(var1.entity);
                        if (KeystrokesMod.debugMode) {
                           ClientUtils.sendDebugMessage(
                              ModuleManager.indicators,
                              "&7fireball spawned, distance: &b"
                                 + ClientUtils.round(Math.sqrt(mc.thePlayer.getDistanceSqToEntity(var1.entity)), 2)
                                 + "&7, time: &b"
                                 + ClientUtils.elapsedSince(PlayerUtils.lastFireballTime)
                           );
                        }
                     }
                  } else if (renderEnderPearls.getValue()
                     && (
                        ClientUtils.elapsedSince(PlayerUtils.lastPearlTime) > this.spawnDelayMs
                           || mc.thePlayer.getDistanceSqToEntity(var1.entity) > this.spawnDistanceSq
                     )) {
                     this.trackedEntities.add(var1.entity);
                     if (KeystrokesMod.debugMode) {
                        ClientUtils.sendDebugMessage(
                           ModuleManager.indicators,
                           "&7ender pearl spawned, distance: &b"
                              + ClientUtils.round(Math.sqrt(mc.thePlayer.getDistanceSqToEntity(var1.entity)), 2)
                              + "&7, time: &b"
                              + ClientUtils.elapsedSince(PlayerUtils.lastPearlTime)
                        );
                     }
                  }
               } else if (renderArrows.getValue() && mc.thePlayer.getDistanceSqToEntity(var1.entity) > this.arrowDistanceSq) {
                  this.trackedEntities.add(var1.entity);
                  if (KeystrokesMod.debugMode) {
                     ClientUtils.sendDebugMessage(
                        ModuleManager.indicators,
                        "&7arrow spawned, distance: &b" + ClientUtils.round(Math.sqrt(mc.thePlayer.getDistanceSqToEntity(var1.entity)), 2)
                     );
                  }
               }
            }
         } else {
            this.trackedEntities.clear();
         }
      }
   }

   @Override
   public void onUpdate() {
      if (++this.cleanupCounter >= 1200) {
         this.cleanupCounter = 0;
         HypixelUtils.removeInvalidEntities(this.trackedEntities);
      }
   }

   @SubscribeEvent
   public void onRenderTick(RenderTickEvent var1) {
      if (var1.phase == Phase.END && ClientUtils.isInGame() && !PlayerUtils.isInventoryOpen()) {
         for (Entity var3 : mc.theWorld.loadedEntityList) {
            IndicatorProjectile var4 = null;
            if (renderArrows.getValue() && var3 instanceof EntityArrow) {
               try {
                  boolean var5 = ReflectField.inGround.get().getBoolean(var3);
                  if (!var5) {
                     var4 = IndicatorProjectile.Arrow;
                  }
               } catch (IllegalAccessException var6) {
               }
            } else if (renderEnderPearls.getValue() && var3 instanceof EntityEnderPearl) {
               var4 = IndicatorProjectile.Ender_pearl;
            } else if (renderFireballs.getValue() && var3 instanceof EntityLargeFireball) {
               var4 = IndicatorProjectile.Fireball;
            }

            if (var4 != null && this.trackedEntities.contains(var3)) {
               this.renderIndicator(var3, var4, var1.renderTickTime);
            }
         }
      }
   }

   @Override
   public void onDisable() {
      this.cleanupCounter = 0;
      this.trackedEntities.clear();
   }

   public Indicators() {
      super("Indicators", Category.render, 0);
      this.spawnDistanceSq = 8L;
      this.addSetting(renderArrows = new ButtonSetting("Render arrows", true));
      this.addSetting(renderEnderPearls = new ButtonSetting("Render ender pearls", true));
      this.addSetting(renderFireballs = new ButtonSetting("Render fireballs", true));
      this.addSetting(renderPlayers = new ButtonSetting("Render players", false));
      this.addSetting(arrow = new SliderSetting("Arrow", arrowStyles, Enum::name, 0.0));
      this.addSetting(circleRadius = new SliderSetting("Circle radius", 50.0, 30.0, 200.0, 5.0));
      this.addSetting(itemColors = new ButtonSetting("Item colors", true));
      this.addSetting(renderItem = new ButtonSetting("Render item", true));
      this.addSetting(renderOnlyThreats = new ButtonSetting("Render only threats", false));
   }

   boolean shouldRenderIndicator(Entity var1, IndicatorProjectile var2) {
      if (renderOnlyThreats.getValue() && var2 == IndicatorProjectile.Fireball) {
         double var3 = 200.0;
         double var5 = 0.5;
         double var7 = var1.posX;
         double var9 = var1.posY;
         double var11 = var1.posZ;
         double var13 = var7 - var1.lastTickPosX;
         double var15 = var9 - var1.lastTickPosY;
         double var17 = var11 - var1.lastTickPosZ;
         if (var13 != 0.0 || var15 != 0.0 || var17 != 0.0) {
            for (int var19 = 0; var19 < var3 / var5; var19++) {
               double var20 = mc.thePlayer.getDistanceSq(var7, var9, var11);
               if (var20 <= this.arrowDistanceSq) {
                  return true;
               }

               Block var22 = BlockUtils.getBlock(new BlockPos(var7, var9, var11));
               if (!(var22 instanceof BlockAir) && !(var22 instanceof BlockLiquid) && !(var22 instanceof BlockFire)) {
                  break;
               }

               var7 += var13 * var5;
               var9 += var15 * var5;
               var11 += var17 * var5;
            }
         }

         return false;
      } else {
         return true;
      }
   }
}
