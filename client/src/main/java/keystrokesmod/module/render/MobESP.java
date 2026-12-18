package keystrokesmod.module.render;

import java.awt.Color;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.RenderUtils;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityBlaze;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.monster.EntityGhast;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.monster.EntitySilverfish;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.entity.monster.EntitySpider;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class MobESP extends Module {
   public static ButtonSetting enderman7Black;
   public static ButtonSetting zombiePigmanDPink;
   public static ButtonSetting zombie1Blue;
   public static ButtonSetting slimeAGreen;
   public static ButtonSetting silverfish7Gray;
   public static ButtonSetting shaded;
   public static ButtonSetting creeperAGreen;
   public static ButtonSetting blaze6Orange;
   public static ButtonSetting healthBar;
   public static ButtonSetting ironGolemFWhite;
   public static ButtonSetting skeletonFWhite;
   public static ButtonSetting spider7Black;
   public static ButtonSetting ghastFWhite;

   void renderMobOverlay(Entity var1, int var2, float var3) {
      if (healthBar.getValue()) {
         RenderUtils.drawEntityESP(var1, 4, var2, var3);
      }

      if (shaded.getValue()) {
         RenderUtils.drawEntityBox((EntityLivingBase)var1, RenderUtils.withAlpha(var2, 50), var3);
      }
   }

   void renderMobEsp(Entity var1, float var2) {
      if (!(var1 instanceof EntityBlaze)) {
         if (!(var1 instanceof EntityCreeper)) {
            if (!(var1 instanceof EntityEnderman)) {
               if (!(var1 instanceof EntityGhast)) {
                  if (!(var1 instanceof EntityIronGolem)) {
                     if (!(var1 instanceof EntitySilverfish)) {
                        if (!(var1 instanceof EntitySkeleton)) {
                           if (!(var1 instanceof EntitySlime)) {
                              if (!(var1 instanceof EntitySpider)) {
                                 if (!(var1 instanceof EntityPigZombie)) {
                                    if (var1 instanceof EntityZombie) {
                                       if (!zombie1Blue.getValue()) {
                                          return;
                                       }

                                       this.renderMobOverlay(var1, Color.blue.getRGB(), var2);
                                    }
                                 } else {
                                    if (!zombiePigmanDPink.getValue()) {
                                       return;
                                    }

                                    this.renderMobOverlay(var1, Color.pink.getRGB(), var2);
                                 }
                              } else {
                                 if (!spider7Black.getValue()) {
                                    return;
                                 }

                                 this.renderMobOverlay(var1, Color.black.getRGB(), var2);
                              }
                           } else {
                              if (!slimeAGreen.getValue()) {
                                 return;
                              }

                              this.renderMobOverlay(var1, Color.green.getRGB(), var2);
                           }
                        } else {
                           if (!skeletonFWhite.getValue()) {
                              return;
                           }

                           this.renderMobOverlay(var1, -1, var2);
                        }
                     } else {
                        if (!silverfish7Gray.getValue()) {
                           return;
                        }

                        this.renderMobOverlay(var1, Color.gray.getRGB(), var2);
                     }
                  } else {
                     if (!ironGolemFWhite.getValue()) {
                        return;
                     }

                     this.renderMobOverlay(var1, -1, var2);
                  }
               } else {
                  if (!ghastFWhite.getValue()) {
                     return;
                  }

                  this.renderMobOverlay(var1, -1, var2);
               }
            } else {
               if (!enderman7Black.getValue()) {
                  return;
               }

               this.renderMobOverlay(var1, Color.black.getRGB(), var2);
            }
         } else {
            if (!creeperAGreen.getValue()) {
               return;
            }

            this.renderMobOverlay(var1, Color.green.getRGB(), var2);
         }
      } else {
         if (!blaze6Orange.getValue()) {
            return;
         }

         this.renderMobOverlay(var1, Color.orange.getRGB(), var2);
      }
   }

   @SubscribeEvent
   public void onRenderWorldLast(RenderWorldLastEvent var1) {
      if (ClientUtils.isInGame()) {
         for (Entity var3 : mc.theWorld.loadedEntityList) {
            if (var3 instanceof EntityLivingBase && var3 != mc.thePlayer && ((EntityLivingBase)var3).deathTime == 0) {
               this.renderMobEsp(var3, var1.partialTicks);
            }
         }
      }
   }

   public MobESP() {
      super("MobESP", Category.render, 0);
      this.addSetting(healthBar = new ButtonSetting("Health bar", false));
      this.addSetting(shaded = new ButtonSetting("Shaded", true));
      this.addSetting(blaze6Orange = new ButtonSetting(ClientUtils.translateColors("Blaze &6Orange"), true));
      this.addSetting(creeperAGreen = new ButtonSetting(ClientUtils.translateColors("Creeper &aGreen"), true));
      this.addSetting(enderman7Black = new ButtonSetting(ClientUtils.translateColors("Enderman &7Black"), true));
      this.addSetting(ghastFWhite = new ButtonSetting(ClientUtils.translateColors("Ghast &fWhite"), true));
      this.addSetting(ironGolemFWhite = new ButtonSetting(ClientUtils.translateColors("Iron Golem &fWhite"), true));
      this.addSetting(silverfish7Gray = new ButtonSetting(ClientUtils.translateColors("Silverfish &7Gray"), true));
      this.addSetting(skeletonFWhite = new ButtonSetting(ClientUtils.translateColors("Skeleton &fWhite"), true));
      this.addSetting(slimeAGreen = new ButtonSetting(ClientUtils.translateColors("Slime &aGreen"), true));
      this.addSetting(spider7Black = new ButtonSetting(ClientUtils.translateColors("Spider &7Black"), true));
      this.addSetting(zombie1Blue = new ButtonSetting(ClientUtils.translateColors("Zombie &1Blue"), true));
      this.addSetting(zombiePigmanDPink = new ButtonSetting(ClientUtils.translateColors("Zombie Pigman &dPink"), true));
   }
}
