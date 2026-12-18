package keystrokesmod.module.render;

import keystrokesmod.enums.ClientTheme;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.minigames.SkyWars;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.module.setting.TextSetting;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.ModuleManager;
import keystrokesmod.unnamed.PlayerUtils;
import keystrokesmod.unnamed.RenderHelper;
import keystrokesmod.unnamed.RenderUtils;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.util.Vec3;
import net.minecraftforge.client.event.RenderLivingEvent.Specials.Pre;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class Nametags extends Module {
   public static ButtonSetting autoScale;
   public static ButtonSetting showStackSize;
   public static ButtonSetting onlyRenderName;
   public static ButtonSetting renderSelf;
   public static TextSetting armorSettingsLabel;
   public static ButtonSetting showHealth;
   public static ButtonSetting showDurability;
   public static ButtonSetting showArmor;
   public static ButtonSetting showDistance;
   public static ButtonSetting showHitsToKill;
   public static ButtonSetting removeTags;
   public static ButtonSetting showEnchants;
   public static ButtonSetting drawBackground;
   public static SliderSetting scale;
   public static ButtonSetting showInvis;

   public static void renderNametag(EntityLivingBase var0, float var1) {
      if (!removeTags.getValue()) {
         double var2 = mc.getRenderManager().viewerPosX;
         double var4 = mc.getRenderManager().viewerPosY + mc.thePlayer.getEyeHeight();
         double var6 = mc.getRenderManager().viewerPosZ;
         double var8 = var0.lastTickPosX + (var0.posX - var0.lastTickPosX) * var1;
         double var10 = var0.lastTickPosY + (var0.posY - var0.lastTickPosY) * var1 + var0.height + 0.03;
         double var12 = var0.lastTickPosZ + (var0.posZ - var0.lastTickPosZ) * var1;
         if (!var0.isSneaking()) {
            var10 += 0.3;
         }

         if (mc.gameSettings.thirdPersonView > 0) {
            float var14 = RenderUtils.getCameraYaw();
            float var15 = RenderUtils.getCameraPitch();
            double var16 = ExtendCamera.getCameraDistance();
            var2 -= -Math.sin(var14) * Math.cos(var15) * var16;
            var4 -= -Math.sin(var15) * var16;
            var6 -= Math.cos(var14) * Math.cos(var15) * var16;
         }

         float var24 = (float)scale.getValue();
         if (!autoScale.getValue()) {
            double var26 = Math.abs(var2 - var8);
            double var17 = Math.abs(var4 - var10);
            double var19 = Math.abs(var6 - var12);
            double var21 = Math.sqrt(var26 * var26 + var17 * var17 + var19 * var19);
            var24 = (float)(var24 + 1.3);
            var24 = (float)(var24 * (var24 / var21));
         } else {
            double var27 = Math.abs(var2 - var8);
            if (var27 < 8.0) {
               double var30 = Math.abs(var6 - var12);
               if (var30 < 8.0) {
                  double var32 = Math.abs(var4 - var10);
                  if (var32 < 8.0) {
                     double var34 = Math.sqrt(var27 * var27 + var32 * var32 + var30 * var30);
                     if (var34 < 7.0) {
                        var24 = Math.max((float)(var24 * (7.0 / var34)), var24);
                     }
                  }
               }
            }
         }

         GlStateManager.pushMatrix();
         Vec3 var28 = RenderUtils.worldToScreen(var8, var10, var12, RenderUtils.scaleFactor, var1);
         if (var28 != null && var28.zCoord < 1.0003684) {
            GlStateManager.scale(var24, var24, var24);
            boolean var29 = var0 instanceof EntityPlayer;
            String var31 = buildNametagText(var0, var29);
            float var18 = mc.fontRendererObj.FONT_HEIGHT;
            float var33 = mc.fontRendererObj.getStringWidth(var31);
            float var20 = (float)(var28.xCoord - var33 * var24 / 2.0F) / var24;
            float var35 = (float)(var28.yCoord - var18 * var24) / var24;
            if (drawBackground.getValue()) {
               RenderHelper.drawRect(var20 - 1.0F, var35 + var18 - 1.0F, var20 + var33, var35 - 1.0F, RenderUtils.lightBackgroundColor);
            }

            if (var29) {
               EntityPlayer var22 = (EntityPlayer)var0;
               int var23 = 0;
               if (!PlayerUtils.isFriendPlayer(var22)) {
                  if (PlayerUtils.isEnemyPlayer(var22)) {
                     var23 = ClientTheme.FLARE.primaryRgb;
                  }
               } else {
                  var23 = ClientTheme.VINE.primaryRgb;
               }

               if (var23 != 0) {
                  RenderHelper.drawRect(var20 - 1.5F, var35 - 1.5F, var20 + var33 + 0.5F, var35 - 1.0F, var23);
                  RenderHelper.drawRect(var20 - 1.5F, var35 + var18 - 1.0F, var20 + var33 + 0.5F, var35 + var18 - 0.5F, var23);
                  RenderHelper.drawRect(var20 - 1.5F, var35 - 1.0F, var20 - 1.0F, var35 + var18 - 1.0F, var23);
                  RenderHelper.drawRect(var20 + var33 + 0.5F, var35 - 1.0F, var20 + var33, var35 + var18 - 1.0F, var23);
               }
            }

            mc.fontRendererObj.drawString(var31, var20, var35, -1, !drawBackground.getValue());
            if (var29 && showArmor.getValue()) {
               renderArmorItems((EntityPlayer)var0, var20 + var33 / 2.0F, var35);
            }
         }

         RenderUtils.setupCameraTransform(var1);
         GlStateManager.popMatrix();
      }
   }

   public static void drawItemOverlay(ItemStack var0, float var1, float var2) {
      var1 += 2.0F;
      if (showStackSize.getValue() && var0.getMaxStackSize() > 1) {
         mc.fontRendererObj.drawStringWithShadow(var0.stackSize + "x", var1, var2 + 23.0F, -1);
      } else if (showDurability.getValue() && var0.getMaxDamage() > 0) {
         int var3 = var0.getMaxDamage() - var0.getItemDamage();
         mc.fontRendererObj.drawStringWithShadow(String.valueOf(var3), var1, var2 + 23.0F, -1);
      }

      if (showEnchants.getValue()) {
         float var13 = var2 - 3.0F;
         float var4 = mc.fontRendererObj.FONT_HEIGHT;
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
                        mc.fontRendererObj.drawStringWithShadow("ef" + var6, var1, var13, -1);
                        var13 -= var4;
                     }

                     if (var7 > 0) {
                        mc.fontRendererObj.drawStringWithShadow("fo" + var7, var1, var13, -1);
                        var13 -= var4;
                     }

                     if (var8 > 0) {
                        mc.fontRendererObj.drawStringWithShadow("sk" + var8, var1, var13, -1);
                        var13 -= var4;
                     }

                     if (var9 > 0) {
                        mc.fontRendererObj.drawStringWithShadow("ub" + var9, var1, var13, -1);
                     }
                  }
               } else {
                  int var14 = EnchantmentHelper.getEnchantmentLevel(Enchantment.sharpness.effectId, var0);
                  int var17 = EnchantmentHelper.getEnchantmentLevel(Enchantment.knockback.effectId, var0);
                  int var20 = EnchantmentHelper.getEnchantmentLevel(Enchantment.fireAspect.effectId, var0);
                  int var23 = EnchantmentHelper.getEnchantmentLevel(Enchantment.unbreaking.effectId, var0);
                  if (var14 > 0) {
                     mc.fontRendererObj.drawStringWithShadow("sh" + var14, var1, var13, -1);
                     var13 -= var4;
                  }

                  if (var17 > 0) {
                     mc.fontRendererObj.drawStringWithShadow("kb" + var17, var1, var13, -1);
                     var13 -= var4;
                  }

                  if (var20 > 0) {
                     mc.fontRendererObj.drawStringWithShadow("fr" + var20, var1, var13, -1);
                     var13 -= var4;
                  }

                  if (var23 > 0) {
                     mc.fontRendererObj.drawStringWithShadow("ub" + var23, var1, var13, -1);
                  }
               }
            } else {
               int var15 = EnchantmentHelper.getEnchantmentLevel(Enchantment.power.effectId, var0);
               int var18 = EnchantmentHelper.getEnchantmentLevel(Enchantment.punch.effectId, var0);
               int var21 = EnchantmentHelper.getEnchantmentLevel(Enchantment.flame.effectId, var0);
               int var24 = EnchantmentHelper.getEnchantmentLevel(Enchantment.unbreaking.effectId, var0);
               if (var15 > 0) {
                  mc.fontRendererObj.drawStringWithShadow("pw" + var15, var1, var13, -1);
                  var13 -= var4;
               }

               if (var18 > 0) {
                  mc.fontRendererObj.drawStringWithShadow("pn" + var18, var1, var13, -1);
                  var13 -= var4;
               }

               if (var21 > 0) {
                  mc.fontRendererObj.drawStringWithShadow("fl" + var21, var1, var13, -1);
                  var13 -= var4;
               }

               if (var24 > 0) {
                  mc.fontRendererObj.drawStringWithShadow("ub" + var24, var1, var13, -1);
               }
            }
         } else {
            int var16 = EnchantmentHelper.getEnchantmentLevel(Enchantment.protection.effectId, var0);
            int var19 = EnchantmentHelper.getEnchantmentLevel(Enchantment.projectileProtection.effectId, var0);
            int var22 = EnchantmentHelper.getEnchantmentLevel(Enchantment.blastProtection.effectId, var0);
            int var25 = EnchantmentHelper.getEnchantmentLevel(Enchantment.fireProtection.effectId, var0);
            int var10 = EnchantmentHelper.getEnchantmentLevel(Enchantment.thorns.effectId, var0);
            int var11 = EnchantmentHelper.getEnchantmentLevel(Enchantment.unbreaking.effectId, var0);
            if (var16 > 0) {
               mc.fontRendererObj.drawStringWithShadow("pr" + var16, var1, var13, -1);
               var13 -= var4;
            }

            if (var19 > 0) {
               mc.fontRendererObj.drawStringWithShadow("pp" + var19, var1, var13, -1);
               var13 -= var4;
            }

            if (var22 > 0) {
               mc.fontRendererObj.drawStringWithShadow("bp" + var22, var1, var13, -1);
               var13 -= var4;
            }

            if (var25 > 0) {
               mc.fontRendererObj.drawStringWithShadow("fp" + var25, var1, var13, -1);
               var13 -= var4;
            }

            if (var10 > 0) {
               mc.fontRendererObj.drawStringWithShadow("th" + var10, var1, var13, -1);
               var13 -= var4;
            }

            if (var11 > 0) {
               mc.fontRendererObj.drawStringWithShadow("ub" + var11, var1, var13, -1);
            }
         }
      }
   }

   static String buildNametagText(EntityLivingBase var0, boolean var1) {
      String var2;
      if (!var1) {
         var2 = var0.getDisplayName().getFormattedText();
      } else {
         var2 = "";
         if (ModuleManager.isEnabled(ModuleManager.skyWars) && SkyWars.strengthIndicator.getValue()) {
            Long var3 = SkyWars.strengthEndTimes.get(var0.getName());
            if (var3 != null && (var3 = var3 - System.currentTimeMillis()) > 0L) {
               double var4 = ClientUtils.round(var3.longValue() / 1000.0, 1);
               var2 = var2 + "§" + "4" + var4 + "s " + "§" + "r";
            }
         }

         if (!onlyRenderName.getValue()) {
            var2 = var2 + var0.getDisplayName().getFormattedText();
         } else {
            ScorePlayerTeam var8 = (ScorePlayerTeam)var0.getTeam();
            if (var8 != null) {
               String var10 = FontRenderer.getFormatFromString(var8.getColorPrefix());
               if (var10.length() >= 2) {
                  var2 = var2 + "§" + var10.charAt(1) + var0.getName();
               }
            }

            if (var2.isEmpty()) {
               var2 = var2 + var0.getName();
            }
         }

         EntityPlayer var9 = (EntityPlayer)var0;
         if (showDistance.getValue()) {
            double var11 = mc.thePlayer.getDistanceToEntity(var9);
            String var6 = "§";
            if (!(var11 <= 10.0)) {
               if (!(var11 <= 25.0)) {
                  if (!(var11 <= 50.0)) {
                     if (!(var11 <= 100.0)) {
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

            var2 = var6 + (int)var11 + "m " + "§" + "r" + var2;
         }

         if (showHealth.getValue()) {
            var2 = var2 + " " + ClientUtils.formatHealth(var9);
         }

         if (showHitsToKill.getValue()) {
            var2 = var2 + " " + ClientUtils.formatDamage(var9, mc.thePlayer.getHeldItem());
         }
      }

      return var2;
   }

   public static void renderArmorItems(EntityPlayer var0, float var1, float var2) {
      var2 -= 18.0F;

      for (int var3 = 0; var3 < var0.inventory.armorInventory.length; var3++) {
         if (var0.inventory.armorInventory[var3] != null) {
            var1 -= 8.0F;
         }
      }

      if (var0.getHeldItem() != null) {
         var1 -= 8.0F;
         RenderHelper.renderItemWithNametag(var0.getHeldItem(), var1, var2);
         var1 += 16.0F;
      }

      for (int var7 = var0.inventory.armorInventory.length - 1; var7 >= 0; var7--) {
         ItemStack var4 = var0.inventory.armorInventory[var7];
         if (var4 != null) {
            RenderHelper.renderItemWithNametag(var4, var1, var2);
            var1 += 16.0F;
         }
      }
   }

   public Nametags() {
      super("Nametags", Category.render, 0);
      this.addSetting(scale = new SliderSetting("Scale", 1.0, 0.1, 4.0, 0.1));
      this.addSetting(autoScale = new ButtonSetting("Auto-scale", true));
      this.addSetting(drawBackground = new ButtonSetting("Draw background", true));
      this.addSetting(onlyRenderName = new ButtonSetting("Only render name", false));
      this.addSetting(renderSelf = new ButtonSetting("Render self", false));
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

   @SubscribeEvent
   public void onRenderLivingSpecialsPre(Pre var1) {
      if (removeTags.getValue() || ClientUtils.isInGame() && RenderUtils.shouldRenderEntity(var1.entity, showInvis)) {
         var1.setCanceled(true);
      }
   }
}
