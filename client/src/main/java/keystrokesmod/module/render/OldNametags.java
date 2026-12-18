package keystrokesmod.module.render;

import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.player.Freecam;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.module.setting.TextSetting;
import keystrokesmod.module.world.AntiBot;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.PlayerUtils;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;
import net.minecraftforge.client.event.RenderLivingEvent.Specials.Pre;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;

public class OldNametags extends Module {
   public static TextSetting armorSettingsLabel;
   public static ButtonSetting showArmor;
   public static ButtonSetting removeTags;
   public static ButtonSetting autoScale;
   public static ButtonSetting showInvis;
   public static ButtonSetting showStackSize;
   public static ButtonSetting showHealth;
   public static ButtonSetting drawRect;
   public static ButtonSetting showDurability;
   public static ButtonSetting showHitsToKill;
   public static SliderSetting scale;
   public static ButtonSetting showEnchants;
   public static ButtonSetting showDistance;
   public static SliderSetting yOffset;

   public static void renderArmorItems(EntityPlayer var0) {
      int var1 = 0;
      int var2 = -18;

      for (int var3 = 0; var3 < var0.inventory.armorInventory.length; var3++) {
         if (var0.inventory.armorInventory[var3] != null) {
            var1 -= 8;
         }
      }

      if (var0.getHeldItem() != null) {
         var1 -= 8;
         renderItemWithOverlay(var0.getHeldItem(), var1, var2);
         var1 += 16;
      }

      for (int var6 = var0.inventory.armorInventory.length - 1; var6 >= 0; var6--) {
         ItemStack var4 = var0.inventory.armorInventory[var6];
         if (var4 != null) {
            renderItemWithOverlay(var4, var1, var2);
            var1 += 16;
         }
      }
   }

   @SubscribeEvent
   public void onRenderLivingSpecialsPre(Pre var1) {
      if (removeTags.getValue()) {
         var1.setCanceled(true);
      } else {
         if (var1.entity instanceof EntityPlayer && var1.entity != mc.thePlayer && var1.entity.deathTime == 0) {
            EntityPlayer var2 = (EntityPlayer)var1.entity;
            if (!showInvis.getValue() && var2.isInvisible()) {
               return;
            }

            if (var2.getDisplayNameString().isEmpty() || AntiBot.isBotEntity(var2)) {
               return;
            }

            var1.setCanceled(true);
            String var3 = var2.getDisplayName().getFormattedText();
            if (showDistance.getValue()) {
               double var4 = mc.thePlayer.getDistanceToEntity(var2);
               String var6 = "§";
               if (!(var4 <= 8.0)) {
                  if (!(var4 <= 30.0)) {
                     if (!(var4 <= 60.0)) {
                        if (!(var4 <= 100.0)) {
                           var6 = var6 + "2";
                        } else {
                           var6 = var6 + "a";
                        }
                     } else {
                        var6 = var6 + "e";
                     }
                  } else {
                     var6 = var6 + "6";
                  }
               } else {
                  var6 = var6 + "c";
               }

               var3 = var6 + (int)var4 + "m " + "§" + "r" + var3;
            }

            if (showHealth.getValue()) {
               var3 = var3 + " " + ClientUtils.formatHealth(var2);
            }

            if (showHitsToKill.getValue()) {
               var3 = var3 + " " + ClientUtils.formatDamage(var2, mc.thePlayer.getHeldItem());
            }

            GlStateManager.pushMatrix();
            GlStateManager.translate((float)var1.x, (float)var1.y + var2.height + 0.5F, (float)var1.z);
            GL11.glNormal3f(0.0F, 1.0F, 0.0F);
            GlStateManager.rotate(-mc.getRenderManager().playerViewY, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotate(mc.getRenderManager().playerViewX, 1.0F, 0.0F, 0.0F);
            float var19 = 0.02666667F;
            if (!autoScale.getValue()) {
               var19 = (float)(var19 * scale.getValue());
               GlStateManager.scale(-var19, -var19, var19);
            } else {
               float var5 = ClientUtils.getTimer().renderPartialTicks;
               Object var23 = Freecam.cameraEntity == null ? mc.thePlayer : Freecam.cameraEntity;
               double var7 = ((EntityPlayer)var23).lastTickPosX
                  + (((EntityPlayer)var23).posX - ((EntityPlayer)var23).lastTickPosX) * var5
                  - (var2.lastTickPosX + (var2.posX - var2.lastTickPosX) * var5);
               double var9 = ((EntityPlayer)var23).lastTickPosY
                  + (((EntityPlayer)var23).posY - ((EntityPlayer)var23).lastTickPosY) * var5
                  - (var2.lastTickPosY + (var2.posY - var2.lastTickPosY) * var5);
               double var11 = ((EntityPlayer)var23).lastTickPosZ
                  + (((EntityPlayer)var23).posZ - ((EntityPlayer)var23).lastTickPosZ) * var5
                  - (var2.lastTickPosZ + (var2.posZ - var2.lastTickPosZ) * var5);
               double var13 = Math.sqrt(var7 * var7 + var9 * var9 + var11 * var11);
               float var15 = (float)(Math.max(var19, 0.003 * var13 + 0.011) * scale.getValue());
               float var16 = (float)(
                  -0.03866143897175789
                     + 0.018833419308066368 * var13
                     - 5.270970286801457E-4 * Math.pow(var13, 2.0)
                     + 5.4459292186948005E-6 * Math.pow(var13, 3.0)
                     - 1.9360259173595296E-8 * Math.pow(var13, 4.0)
               );
               float var17 = (float)(-(Math.max(0.07, var16) * var13) * scale.getValue());
               GlStateManager.scale(-var15, -var15, var15);
               GlStateManager.translate(0.0F, var17, 0.0F);
            }

            if (var2.isSneaking() && scale.getValue() == 1.0 && !autoScale.getValue()) {
               GlStateManager.translate(0.0F, 9.374999F, 0.0F);
            }

            GlStateManager.disableLighting();
            GlStateManager.depthMask(false);
            GlStateManager.disableDepth();
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
            GlStateManager.disableAlpha();
            int var21 = (int)(-yOffset.getValue());
            int var24 = mc.fontRendererObj.getStringWidth(var3) / 2;
            GlStateManager.disableTexture2D();
            int var25 = 0;
            if (!PlayerUtils.isFriendPlayer(var2)) {
               if (PlayerUtils.isEnemyPlayer(var2)) {
                  var25 = 2;
               }
            } else {
               var25 = 1;
            }

            if (drawRect.getValue() || var25 != 0) {
               float var8 = 0.0F;
               float var26 = 0.0F;
               if (var25 != 1) {
                  if (var25 == 2) {
                     var8 = 1.0F;
                  }
               } else {
                  var26 = 1.0F;
               }

               Tessellator var10 = Tessellator.getInstance();
               WorldRenderer var27 = var10.getWorldRenderer();

               try {
                  var27.begin(7, DefaultVertexFormats.POSITION_COLOR);
                  var27.pos(-var24 - 1, -1 + var21, 0.0).color(var8, var26, 0.0F, 0.25F).endVertex();
                  var27.pos(-var24 - 1, 8 + var21, 0.0).color(var8, var26, 0.0F, 0.25F).endVertex();
                  var27.pos(var24 + 1, 8 + var21, 0.0).color(var8, var26, 0.0F, 0.25F).endVertex();
                  var27.pos(var24 + 1, -1 + var21, 0.0).color(var8, var26, 0.0F, 0.25F).endVertex();
                  var10.draw();
               } catch (IllegalStateException var18) {
               }
            }

            GlStateManager.enableTexture2D();
            mc.fontRendererObj.drawString(var3, -var24, var21, -1);
            if (showArmor.getValue()) {
               renderArmorItems(var2);
            }

            GlStateManager.enableDepth();
            GlStateManager.depthMask(true);
            GlStateManager.enableLighting();
            GlStateManager.disableBlend();
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.popMatrix();
         }
      }
   }

   public OldNametags() {
      super("OldNametags", Category.render, 0);
      this.addSetting(yOffset = new SliderSetting("Y-Offset", 0.0, -40.0, 40.0, 1.0));
      this.addSetting(scale = new SliderSetting("Scale", 1.0, 0.5, 5.0, 0.1));
      this.addSetting(autoScale = new ButtonSetting("Auto-scale", false));
      this.addSetting(drawRect = new ButtonSetting("Draw rect", true));
      this.addSetting(showDistance = new ButtonSetting("Show distance", false));
      this.addSetting(showHealth = new ButtonSetting("Show health", true));
      this.addSetting(showHitsToKill = new ButtonSetting("Show hits to kill", false));
      this.addSetting(showInvis = new ButtonSetting("Show invis", true));
      this.addSetting(removeTags = new ButtonSetting("Remove tags", false));
      this.addSetting(armorSettingsLabel = new TextSetting("Armor settings"));
      this.addSetting(showArmor = new ButtonSetting("Show armor", false));
      this.addSetting(showEnchants = new ButtonSetting("Show enchants", true));
      this.addSetting(showDurability = new ButtonSetting("Show durability", true));
      this.addSetting(showStackSize = new ButtonSetting("Show stack size", true));
   }

   static void drawItemOverlay(ItemStack var0, int var1, int var2) {
      int var3 = var1 * 2;
      if (showStackSize.getValue() && var0.getMaxStackSize() > 1) {
         mc.fontRendererObj.drawStringWithShadow(var0.stackSize + "x", var3, var2 + 5, -1);
      } else if (showDurability.getValue() && var0.getMaxDamage() > 0) {
         int var4 = var0.getMaxDamage() - var0.getItemDamage();
         mc.fontRendererObj.drawStringWithShadow(String.valueOf(var4), var3, var2 + 5, -1);
      }

      if (showEnchants.getValue()) {
         int var12 = var2 - 21;
         Item var5 = var0.getItem();
         if (!(var5 instanceof ItemArmor)) {
            if (!(var5 instanceof ItemBow)) {
               if (!(var5 instanceof ItemSword)) {
                  if (var5 instanceof ItemTool) {
                     int var6 = EnchantmentHelper.getEnchantmentLevel(Enchantment.efficiency.effectId, var0);
                     int var7 = EnchantmentHelper.getEnchantmentLevel(Enchantment.fortune.effectId, var0);
                     int var8 = EnchantmentHelper.getEnchantmentLevel(Enchantment.silkTouch.effectId, var0);
                     int var9 = EnchantmentHelper.getEnchantmentLevel(Enchantment.unbreaking.effectId, var0);
                     if (var6 > 0) {
                        mc.fontRendererObj.drawStringWithShadow("ef" + var6, var3, var12, -1);
                        var12 += 8;
                     }

                     if (var7 > 0) {
                        mc.fontRendererObj.drawStringWithShadow("fo" + var7, var3, var12, -1);
                        var12 += 8;
                     }

                     if (var8 > 0) {
                        mc.fontRendererObj.drawStringWithShadow("sk" + var8, var3, var12, -1);
                        var12 += 8;
                     }

                     if (var9 > 0) {
                        mc.fontRendererObj.drawStringWithShadow("ub" + var9, var3, var12, -1);
                     }
                  }
               } else {
                  int var13 = EnchantmentHelper.getEnchantmentLevel(Enchantment.sharpness.effectId, var0);
                  int var16 = EnchantmentHelper.getEnchantmentLevel(Enchantment.knockback.effectId, var0);
                  int var19 = EnchantmentHelper.getEnchantmentLevel(Enchantment.fireAspect.effectId, var0);
                  int var22 = EnchantmentHelper.getEnchantmentLevel(Enchantment.unbreaking.effectId, var0);
                  if (var13 > 0) {
                     mc.fontRendererObj.drawStringWithShadow("sh" + var13, var3, var12, -1);
                     var12 += 8;
                  }

                  if (var16 > 0) {
                     mc.fontRendererObj.drawStringWithShadow("kb" + var16, var3, var12, -1);
                     var12 += 8;
                  }

                  if (var19 > 0) {
                     mc.fontRendererObj.drawStringWithShadow("fr" + var19, var3, var12, -1);
                     var12 += 8;
                  }

                  if (var22 > 0) {
                     mc.fontRendererObj.drawStringWithShadow("ub" + var22, var3, var12, -1);
                  }
               }
            } else {
               int var14 = EnchantmentHelper.getEnchantmentLevel(Enchantment.power.effectId, var0);
               int var17 = EnchantmentHelper.getEnchantmentLevel(Enchantment.punch.effectId, var0);
               int var20 = EnchantmentHelper.getEnchantmentLevel(Enchantment.flame.effectId, var0);
               int var23 = EnchantmentHelper.getEnchantmentLevel(Enchantment.unbreaking.effectId, var0);
               if (var14 > 0) {
                  mc.fontRendererObj.drawStringWithShadow("pw" + var14, var3, var12, -1);
                  var12 += 8;
               }

               if (var17 > 0) {
                  mc.fontRendererObj.drawStringWithShadow("pn" + var17, var3, var12, -1);
                  var12 += 8;
               }

               if (var20 > 0) {
                  mc.fontRendererObj.drawStringWithShadow("fl" + var20, var3, var12, -1);
                  var12 += 8;
               }

               if (var23 > 0) {
                  mc.fontRendererObj.drawStringWithShadow("ub" + var23, var3, var12, -1);
               }
            }
         } else {
            int var15 = EnchantmentHelper.getEnchantmentLevel(Enchantment.protection.effectId, var0);
            int var18 = EnchantmentHelper.getEnchantmentLevel(Enchantment.projectileProtection.effectId, var0);
            int var21 = EnchantmentHelper.getEnchantmentLevel(Enchantment.blastProtection.effectId, var0);
            int var24 = EnchantmentHelper.getEnchantmentLevel(Enchantment.fireProtection.effectId, var0);
            int var10 = EnchantmentHelper.getEnchantmentLevel(Enchantment.thorns.effectId, var0);
            int var11 = EnchantmentHelper.getEnchantmentLevel(Enchantment.unbreaking.effectId, var0);
            if (var15 > 0) {
               mc.fontRendererObj.drawStringWithShadow("pr" + var15, var3, var12, -1);
               var12 += 8;
            }

            if (var18 > 0) {
               mc.fontRendererObj.drawStringWithShadow("pp" + var18, var3, var12, -1);
               var12 += 8;
            }

            if (var21 > 0) {
               mc.fontRendererObj.drawStringWithShadow("bp" + var21, var3, var12, -1);
               var12 += 8;
            }

            if (var24 > 0) {
               mc.fontRendererObj.drawStringWithShadow("fp" + var24, var3, var12, -1);
               var12 += 8;
            }

            if (var10 > 0) {
               mc.fontRendererObj.drawStringWithShadow("th" + var10, var3, var12, -1);
               var12 += 8;
            }

            if (var11 > 0) {
               mc.fontRendererObj.drawStringWithShadow("ub" + var11, var3, var12, -1);
            }
         }
      }
   }

   static void renderItemWithOverlay(ItemStack var0, int var1, int var2) {
      GL11.glPushMatrix();
      mc.getRenderItem().zLevel = -150.0F;
      mc.getRenderItem().renderItemAndEffectIntoGUI(var0, var1, var2);
      mc.getRenderItem().zLevel = 0.0F;
      GlStateManager.scale(0.5, 0.5, 0.5);
      drawItemOverlay(var0, var1, var2);
      GlStateManager.scale(2.0F, 2.0F, 2.0F);
      GL11.glPopMatrix();
   }
}
