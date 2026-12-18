import java.awt.Color;
import java.net.URLConnection;
import java.text.DecimalFormat;
import java.util.ArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.client.event.RenderLivingEvent.Specials.Pre;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;

public class ModuleExplicitB9NameTags extends ModuleBase {
   public static float posY;
   public static NumberSetting mode;
   public static BooleanSetting armor;
   public static float posZ;
   public static boolean armorEnabled;
   public static boolean durability;
   public static ArrayList unusedList;
   public static boolean unusedFlag;
   public static NumberSetting range;
   public static float scale;
   public static NumberSetting scaleSetting;
   public static String healthMode;
   public static BooleanSetting distance;
   public static float posX;
   public static BooleanSetting durabilitySetting;

   public static void popRenderState() {
      RenderGlUtils.restoreGlState();
      GlStateManager.color(1.0F, 1.0F, 1.0F);
      GlStateManager.popMatrix();
   }

   public static String formatNameWithDistance(EntityPlayer var0) {
      boolean var1 = distance.isEnabled();
      return (!var1 ? "" : new DecimalFormat("#.##").format(Minecraft.getMinecraft().thePlayer.getDistanceToEntity(var0)) + "m ")
         + var0.getDisplayName().getFormattedText();
   }

   public static String formatHealth(EntityPlayer var0) {
      DecimalFormat var1 = new DecimalFormat("0.#");
      return !healthMode.equalsIgnoreCase("Percentage")
         ? var1.format(var0.getHealth() / 2.0F + var0.getAbsorptionAmount() / 2.0F)
         : var1.format(var0.getHealth() * 5.0F + var0.getAbsorptionAmount() * 5.0F);
   }

   @SubscribeEvent
   public void onRenderLivingPre(Pre<? extends EntityLivingBase> var1) {
      boolean var2 = var1.entity.getDisplayName().getFormattedText() != null;
      boolean var3 = !var1.entity.getDisplayName().getFormattedText().equals("");
      boolean var4 = var1.entity instanceof EntityPlayer && TargetValidator.isValidTarget(var1.entity, true);
      boolean var5 = Minecraft.getMinecraft().thePlayer.getDistanceToEntity(var1.entity) <= range.getValue() || range.getValue() == 0.0;
      if (var2 && var3 && var4 && var5) {
         var1.setCanceled(true);
      }
   }

   public ModuleExplicitB9NameTags() {
      super("(ExplicitB9)NameTags", ModuleCategory.render);
      mode = new NumberSetting("Mode (Hearts/Percentage)", 1.0, 1.0, 2.0, 1.0);
      healthMode = "Percentage";
      scaleSetting = new NumberSetting("Scale", 5.0, 0.1, 10.0, 0.1);
      range = new NumberSetting("Range", 0.0, 0.0, 512.0, 1.0);
      armor = new BooleanSetting("Armor", true);
      durabilitySetting = new BooleanSetting("Durability", false);
      distance = new BooleanSetting("Distance", false);
      this.addSetting(mode);
      this.addSetting(scaleSetting);
      this.addSetting(range);
      this.addSetting(armor);
      this.addSetting(durabilitySetting);
      this.addSetting(distance);
   }

   public static void renderItemAndEnchantments(ItemStack var0, int var1, int var2) {
      GlStateManager.pushMatrix();
      GlStateManager.depthMask(true);
      GlStateManager.clear(256);
      RenderHelper.enableStandardItemLighting();
      Minecraft.getMinecraft().getRenderItem().zLevel = -150.0F;
      GlStateManager.disableDepth();
      GlStateManager.disableTexture2D();
      GlStateManager.enableBlend();
      GlStateManager.enableAlpha();
      GlStateManager.enableTexture2D();
      GlStateManager.enableLighting();
      GlStateManager.enableDepth();
      Minecraft.getMinecraft().getRenderItem().renderItemAndEffectIntoGUI(var0, var1, var2);
      Minecraft.getMinecraft().getRenderItem().renderItemOverlays(Minecraft.getMinecraft().fontRendererObj, var0, var1, var2);
      Minecraft.getMinecraft().getRenderItem().zLevel = 0.0F;
      RenderHelper.disableStandardItemLighting();
      GlStateManager.disableCull();
      GlStateManager.enableAlpha();
      GlStateManager.disableBlend();
      GlStateManager.disableLighting();
      GlStateManager.scale(0.5, 0.5, 0.5);
      GlStateManager.disableDepth();
      renderEnchantmentText(var0, var1, var2);
      GlStateManager.enableDepth();
      GlStateManager.scale(2.0F, 2.0F, 2.0F);
      GlStateManager.popMatrix();
   }

   public static void setupNameTransform(float var0, float var1, float var2, EntityPlayer var3) {
      float var4 = Minecraft.getMinecraft().gameSettings.thirdPersonView != 2 ? 1.0F : -1.0F;
      double var5 = getNametagDistance(var3) / 10.0F * scale * 1.5;
      GL11.glPushMatrix();
      RenderGlUtils.setupCameraTransform();
      GL11.glTranslatef(var0, var1, var2);
      GL11.glNormal3f(0.0F, 1.0F, 0.0F);
      GL11.glRotatef(-Minecraft.getMinecraft().getRenderManager().playerViewY, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(Minecraft.getMinecraft().getRenderManager().playerViewX, var4, 0.0F, 0.0F);
      GL11.glScaled(-0.01666666753590107 * var5, -0.01666666753590107 * var5, 0.01666666753590107 * var5);
   }

   @SubscribeEvent
   public void onRenderWorldLast(RenderWorldLastEvent var1) {
      ArrayList var2 = new ArrayList();

      for (EntityLivingBase var4 : Minecraft.getMinecraft().theWorld.playerEntities) {
         if (Minecraft.getMinecraft().thePlayer.getDistanceToEntity(var4) > range.getValue() && range.getValue() != 0.0) {
            var2.remove(var4);
         } else if (!var4.getName().contains("[NPC]")) {
            if (!var4.isEntityAlive()) {
               var2.remove(var4);
            } else if (!var4.isInvisible()) {
               if (var4 != Minecraft.getMinecraft().thePlayer) {
                  if (var2.size() > 100) {
                     break;
                  }

                  if (!var2.contains(var4)) {
                     var2.add(var4);
                  }
               } else {
                  var2.remove(var4);
               }
            } else {
               var2.remove(var4);
            }
         } else {
            var2.remove(var4);
         }
      }

      posX = 0.0F;
      posY = 0.0F;
      posZ = 0.0F;

      for (EntityPlayer var6 : (java.util.List<EntityPlayer>)var2) {
         if (TargetValidator.isValidTarget(var6, true)) {
            var6.setAlwaysRenderNameTag(false);
            posX = (float)(
               var6.lastTickPosX
                  + (var6.posX - var6.lastTickPosX) * ClientUtils.getTimer().renderPartialTicks
                  - Minecraft.getMinecraft().getRenderManager().viewerPosX
            );
            posY = (float)(
               var6.lastTickPosY
                  + (var6.posY - var6.lastTickPosY) * ClientUtils.getTimer().renderPartialTicks
                  - Minecraft.getMinecraft().getRenderManager().viewerPosY
            );
            posZ = (float)(
               var6.lastTickPosZ
                  + (var6.posZ - var6.lastTickPosZ) * ClientUtils.getTimer().renderPartialTicks
                  - Minecraft.getMinecraft().getRenderManager().viewerPosZ
            );
            renderPlayerNametag(var6, posX, posY, posZ);
         }
      }
   }

   public static void renderEquipment(EntityPlayer var0) {
      ItemStack[] var1 = var0.inventory.armorInventory;
      int var2 = 0;

      for (ItemStack var6 : var1) {
         if (var6 != null) {
            var2 -= 8;
         }
      }

      if (var0.getHeldItem() != null) {
         var2 -= 8;
         ItemStack var9 = var0.getHeldItem().copy();
         if (var9.hasEffect() && (var9.getItem() instanceof ItemTool || var9.getItem() instanceof ItemArmor)) {
            var9.stackSize = 1;
         }

         renderItemAndEnchantments(var9, var2, -20);
         var2 += 16;
      }

      var1 = var0.inventory.armorInventory;

      for (int var10 = 3; var10 >= 0; var10--) {
         ItemStack var11 = var1[var10];
         if (var11 != null) {
            renderItemAndEnchantments(var11, var2, -20);
            var2 += 16;
         }
      }

      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
   }

   public static void renderEnchantmentText(ItemStack var0, int var1, int var2) {
      int var3 = var2 - 24;
      if (var0.getEnchantmentTagList() != null && var0.getEnchantmentTagList().tagCount() >= 6) {
         Minecraft.getMinecraft().fontRendererObj.drawStringWithShadow("god", var1 * 2, var3, 16711680);
      } else {
         if (var0.getItem() instanceof ItemArmor) {
            int var4 = EnchantmentHelper.getEnchantmentLevel(Enchantment.protection.effectId, var0);
            int var5 = EnchantmentHelper.getEnchantmentLevel(Enchantment.projectileProtection.effectId, var0);
            int var6 = EnchantmentHelper.getEnchantmentLevel(Enchantment.blastProtection.effectId, var0);
            int var7 = EnchantmentHelper.getEnchantmentLevel(Enchantment.fireProtection.effectId, var0);
            int var8 = EnchantmentHelper.getEnchantmentLevel(Enchantment.thorns.effectId, var0);
            int var9 = EnchantmentHelper.getEnchantmentLevel(Enchantment.unbreaking.effectId, var0);
            int var10 = var0.getMaxDamage() - var0.getItemDamage();
            if (durability) {
               Minecraft.getMinecraft().fontRendererObj.drawStringWithShadow(String.valueOf(var10), var1 * 2, var2, 16777215);
            }

            if (var4 > 0) {
               Minecraft.getMinecraft().fontRendererObj.drawStringWithShadow("prot" + var4, var1 * 2, var3, -1);
               var3 += 8;
            }

            if (var5 > 0) {
               Minecraft.getMinecraft().fontRendererObj.drawStringWithShadow("proj" + var5, var1 * 2, var3, -1);
               var3 += 8;
            }

            if (var6 > 0) {
               Minecraft.getMinecraft().fontRendererObj.drawStringWithShadow("bp" + var6, var1 * 2, var3, -1);
               var3 += 8;
            }

            if (var7 > 0) {
               Minecraft.getMinecraft().fontRendererObj.drawStringWithShadow("frp" + var7, var1 * 2, var3, -1);
               var3 += 8;
            }

            if (var8 > 0) {
               Minecraft.getMinecraft().fontRendererObj.drawStringWithShadow("th" + var8, var1 * 2, var3, -1);
               var3 += 8;
            }

            if (var9 > 0) {
               Minecraft.getMinecraft().fontRendererObj.drawStringWithShadow("unb" + var9, var1 * 2, var3, -1);
               var3 += 8;
            }
         }

         if (var0.getItem() instanceof ItemBow) {
            int var11 = EnchantmentHelper.getEnchantmentLevel(Enchantment.power.effectId, var0);
            int var14 = EnchantmentHelper.getEnchantmentLevel(Enchantment.punch.effectId, var0);
            int var17 = EnchantmentHelper.getEnchantmentLevel(Enchantment.flame.effectId, var0);
            int var20 = EnchantmentHelper.getEnchantmentLevel(Enchantment.unbreaking.effectId, var0);
            if (var11 > 0) {
               Minecraft.getMinecraft().fontRendererObj.drawStringWithShadow("pow" + var11, var1 * 2, var3, -1);
               var3 += 8;
            }

            if (var14 > 0) {
               Minecraft.getMinecraft().fontRendererObj.drawStringWithShadow("pun" + var14, var1 * 2, var3, -1);
               var3 += 8;
            }

            if (var17 > 0) {
               Minecraft.getMinecraft().fontRendererObj.drawStringWithShadow("flame" + var17, var1 * 2, var3, -1);
               var3 += 8;
            }

            if (var20 > 0) {
               Minecraft.getMinecraft().fontRendererObj.drawStringWithShadow("unb" + var20, var1 * 2, var3, -1);
               var3 += 8;
            }
         }

         if (var0.getItem() instanceof ItemSword) {
            int var12 = EnchantmentHelper.getEnchantmentLevel(Enchantment.sharpness.effectId, var0);
            int var15 = EnchantmentHelper.getEnchantmentLevel(Enchantment.knockback.effectId, var0);
            int var18 = EnchantmentHelper.getEnchantmentLevel(Enchantment.fireAspect.effectId, var0);
            int var21 = EnchantmentHelper.getEnchantmentLevel(Enchantment.unbreaking.effectId, var0);
            if (var12 > 0) {
               Minecraft.getMinecraft().fontRendererObj.drawStringWithShadow("sh" + var12, var1 * 2, var3, -1);
               var3 += 8;
            }

            if (var15 > 0) {
               Minecraft.getMinecraft().fontRendererObj.drawStringWithShadow("kb" + var15, var1 * 2, var3, -1);
               var3 += 8;
            }

            if (var18 > 0) {
               Minecraft.getMinecraft().fontRendererObj.drawStringWithShadow("fire" + var18, var1 * 2, var3, -1);
               var3 += 8;
            }

            if (var21 > 0) {
               Minecraft.getMinecraft().fontRendererObj.drawStringWithShadow("unb" + var21, var1 * 2, var3, -1);
            }
         }

         if (var0.getItem() instanceof ItemTool) {
            int var13 = EnchantmentHelper.getEnchantmentLevel(Enchantment.unbreaking.effectId, var0);
            int var16 = EnchantmentHelper.getEnchantmentLevel(Enchantment.efficiency.effectId, var0);
            int var19 = EnchantmentHelper.getEnchantmentLevel(Enchantment.fortune.effectId, var0);
            int var22 = EnchantmentHelper.getEnchantmentLevel(Enchantment.silkTouch.effectId, var0);
            if (var16 > 0) {
               Minecraft.getMinecraft().fontRendererObj.drawStringWithShadow("eff" + var16, var1 * 2, var3, -1);
               var3 += 8;
            }

            if (var19 > 0) {
               Minecraft.getMinecraft().fontRendererObj.drawStringWithShadow("fo" + var19, var1 * 2, var3, -1);
               var3 += 8;
            }

            if (var22 > 0) {
               Minecraft.getMinecraft().fontRendererObj.drawStringWithShadow("silk" + var22, var1 * 2, var3, -1);
               var3 += 8;
            }

            if (var13 > 0) {
               Minecraft.getMinecraft().fontRendererObj.drawStringWithShadow("ub" + var13, var1 * 2, var3, -1);
            }
         }

         if (var0.getItem() == Items.golden_apple && var0.hasEffect()) {
            Minecraft.getMinecraft().fontRendererObj.drawStringWithShadow("god", var1 * 2, var3, -1);
         }
      }
   }

   @Override
   public void refreshSettings() {
      scale = (float)scaleSetting.getValue();
      armorEnabled = armor.isEnabled();
      durability = durabilitySetting.isEnabled();
      healthMode = mode.getValue() != 1.0 ? "Percentage" : "Hearts";
   }

   public static void drawShadowString(String var0, float var1, float var2, int var3) {
      Minecraft.getMinecraft().fontRendererObj.drawStringWithShadow(var0, var1, var2, var3);
   }

   public static int textWidth(String var0) {
      return Minecraft.getMinecraft().fontRendererObj.getStringWidth(var0);
   }

   public static void renderPlayerNametag(EntityPlayer var0, float var1, float var2, float var3) {
      var2 += (float)(1.55 + (!var0.isSneaking() ? 0.7 : 0.5));
      setupNameTransform(var1, var2, var3, var0);
      drawNametagBox("awjdch12u9c129i1cd1", var0, "cakjwhd819dc121c", "cnd21uhc91dh2c121c122", null);
      GL11.glColor4d(1.0, 1.0, 1.0, 1.0);
      if (armorEnabled) {
         renderEquipment(var0);
      }

      popRenderState();
   }

   public static float getNametagDistance(EntityPlayer var0) {
      return Math.max(Minecraft.getMinecraft().thePlayer.getDistanceToEntity(var0) / 4.0F, 2.0F);
   }

   public static void drawNametagBox(String var0, EntityPlayer var1, String var2, String var3, URLConnection var4) {
      if (var1 != null) {
         float var5 = textWidth(formatNameWithDistance(var1)) / 2.0F + 2.2F;
         float var6;
         var5 = var6 = (float)((double)var5 + textWidth(" " + formatHealth(var1)) / 2 + 2.5);
         float var7 = -var5 - 2.2F;
         float var8 = textWidth(formatNameWithDistance(var1)) + 4;
         if (!healthMode.equalsIgnoreCase("Percentage")) {
            RenderGlUtils.drawOutline(var7 + 5.0F, -3.0F, var5, 10.0F, 1.0F, new Color(20, 20, 20, 180).getRGB(), new Color(10, 10, 10, 200).getRGB());
         } else {
            RenderGlUtils.drawOutline(var7, -3.0F, var5, 10.0F, 1.0F, new Color(20, 20, 20, 180).getRGB(), new Color(10, 10, 10, 200).getRGB());
         }

         GlStateManager.disableDepth();
         if (!healthMode.equalsIgnoreCase("Percentage")) {
            var8 += textWidth(formatHealth(var1)) + textWidth(" ") - 1;
         } else {
            var8 += textWidth(formatHealth(var1)) + textWidth(" %") - 1;
         }

         drawShadowString(formatNameWithDistance(var1), var6 - var8, 0.0F, 16777215);
         int var9;
         if (!(var1.getHealth() > 10.0F)) {
            var9 = RenderGlUtils.blendColors(new Color(-256), new Color(-65536), 0.1F * var1.getHealth()).getRGB();
         } else {
            var9 = RenderGlUtils.blendColors(new Color(-16711936), new Color(-256), 1.0F / var1.getHealth() / 2.0F * (var1.getHealth() - 10.0F)).getRGB();
         }

         if (!healthMode.equalsIgnoreCase("Percentage")) {
            drawShadowString(formatHealth(var1), var6 - textWidth(formatHealth(var1) + " "), 0.0F, var9);
         } else {
            drawShadowString(formatHealth(var1) + "%", var6 - textWidth(formatHealth(var1) + " %"), 0.0F, var9);
         }

         GlStateManager.enableDepth();
      }
   }
}
