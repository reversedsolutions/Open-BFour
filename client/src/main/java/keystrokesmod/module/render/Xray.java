package keystrokesmod.module.render;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.unnamed.BlockUtils;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.RenderUtils;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class Xray extends Module {
   public static SliderSetting range;
   public static ButtonSetting coal;
   public static ButtonSetting gold;
   public static ButtonSetting diamond;
   public double cachedRate;
   public long scanIntervalTicks;
   public double cachedRange;
   public static int obsidianColor = new Color(145, 2, 240).getRGB();
   public static SliderSetting rate;
   public static ButtonSetting obsidian;
   public static ButtonSetting lapis;
   public static ButtonSetting spawner;
   public List<BlockPos> trackedBlocks = new ArrayList<>();
   public static int spawnerColor = new Color(255, 87, 51).getRGB();
   public double rangeSquared;
   public static ButtonSetting emerald;
   public static ButtonSetting iron;
   public long tickCounter;
   public static ButtonSetting redstone;

   @SubscribeEvent
   public void onEntityJoinWorld(EntityJoinWorldEvent var1) {
      if (var1.entity == mc.thePlayer) {
         this.trackedBlocks.clear();
      }
   }

   boolean isObsidian(Block var1) {
      return obsidian.getValue() && var1 == Blocks.obsidian;
   }

   boolean isInRange(BlockPos var1) {
      return mc.thePlayer.getDistanceSq(var1) <= this.rangeSquared;
   }

   boolean isTrackedBlock(Block var1) {
      return this.isCoal(var1)
         || this.isDiamond(var1)
         || this.isEmerald(var1)
         || this.isGold(var1)
         || this.isIron(var1)
         || this.isLapis(var1)
         || this.isObsidian(var1)
         || this.isRedstone(var1)
         || this.isSpawner(var1);
   }

   @Override
   public void onDisable() {
      this.tickCounter = 0L;
      this.trackedBlocks.clear();
   }

   boolean isRedstone(Block var1) {
      return redstone.getValue() && (var1 == Blocks.redstone_ore || var1 == Blocks.redstone_block);
   }

   boolean isDiamond(Block var1) {
      return diamond.getValue() && (var1 == Blocks.diamond_ore || var1 == Blocks.diamond_block);
   }

   boolean isCoal(Block var1) {
      return coal.getValue() && (var1 == Blocks.coal_ore || var1 == Blocks.coal_block);
   }

   @SubscribeEvent
   public void onRenderWorldLast(RenderWorldLastEvent var1) {
      if (ClientUtils.isInGame() && !this.trackedBlocks.isEmpty()) {
         for (int var2 = 0; var2 < this.trackedBlocks.size(); var2++) {
            BlockPos var3 = this.trackedBlocks.get(var2);
            Block var4 = BlockUtils.getBlock(var3);
            if (this.isTrackedBlock(var4) && this.isInRange(var3)) {
               RenderUtils.drawBlockBoxAtPos(var3, this.getBlockColor(var4), false, true);
            } else {
               this.trackedBlocks.remove(var2--);
            }
         }
      }
   }

   public Xray() {
      super("Xray", Category.render, 0);
      this.addSetting(range = new SliderSetting("Range", 20.0, 5.0, 30.0, 1.0));
      this.addSetting(rate = new SliderSetting("Rate", " seconds", 0.5, 0.1, 3.0, 0.1));
      this.addSetting(coal = new ButtonSetting("Coal", false));
      this.addSetting(diamond = new ButtonSetting("Diamond", false));
      this.addSetting(emerald = new ButtonSetting("Emerald", false));
      this.addSetting(gold = new ButtonSetting("Gold", false));
      this.addSetting(iron = new ButtonSetting("Iron", false));
      this.addSetting(lapis = new ButtonSetting("Lapis", false));
      this.addSetting(obsidian = new ButtonSetting("Obsidian", false));
      this.addSetting(redstone = new ButtonSetting("Redstone", false));
      this.addSetting(spawner = new ButtonSetting("Spawner", false));
   }

   boolean isLapis(Block var1) {
      return lapis.getValue() && (var1 == Blocks.lapis_ore || var1 == Blocks.lapis_block);
   }

   int getBlockColor(Block var1) {
      if (!this.isCoal(var1)) {
         if (!this.isDiamond(var1)) {
            if (!this.isEmerald(var1)) {
               if (!this.isGold(var1)) {
                  if (!this.isIron(var1)) {
                     if (!this.isLapis(var1)) {
                        if (!this.isObsidian(var1)) {
                           if (!this.isRedstone(var1)) {
                              return !this.isSpawner(var1) ? -1 : spawnerColor;
                           } else {
                              return Color.red.getRGB();
                           }
                        } else {
                           return obsidianColor;
                        }
                     } else {
                        return Color.blue.getRGB();
                     }
                  } else {
                     return -1;
                  }
               } else {
                  return Color.yellow.getRGB();
               }
            } else {
               return Color.green.getRGB();
            }
         } else {
            return Color.cyan.getRGB();
         }
      } else {
         return Color.black.getRGB();
      }
   }

   boolean isIron(Block var1) {
      return iron.getValue() && (var1 == Blocks.iron_ore || var1 == Blocks.iron_block);
   }

   boolean isGold(Block var1) {
      return gold.getValue() && (var1 == Blocks.gold_ore || var1 == Blocks.gold_block);
   }

   @Override
   public void onSettingsChanged() {
      if (this.cachedRange != range.getValue()) {
         this.cachedRange = range.getValue();
         this.rangeSquared = this.cachedRange * this.cachedRange + 2.0;
      }

      if (this.cachedRate != rate.getValue()) {
         this.cachedRate = rate.getValue();
         this.scanIntervalTicks = (long)(this.cachedRate * 20.0);
      }
   }

   boolean isSpawner(Block var1) {
      return spawner.getValue() && var1 == Blocks.mob_spawner;
   }

   @Override
   public void onUpdate() {
      if (++this.tickCounter % this.scanIntervalTicks == 0L) {
         int var1 = (int)range.getValue();

         for (int var2 = var1; var2 >= -var1; var2--) {
            for (int var3 = -var1; var3 <= var1; var3++) {
               label50:
               for (int var4 = -var1; var4 <= var1; var4++) {
                  BlockPos var5 = new BlockPos(mc.thePlayer.posX + var3, mc.thePlayer.posY + var2, mc.thePlayer.posZ + var4);
                  if (this.isTrackedBlock(BlockUtils.getBlock(var5))) {
                     for (int var6 = 0; var6 < this.trackedBlocks.size(); var6++) {
                        if (BlockUtils.isSameBlockPos(var5, this.trackedBlocks.get(var6))) {
                           continue label50;
                        }
                     }

                     this.trackedBlocks.add(var5);
                  }
               }
            }
         }
      }
   }

   boolean isEmerald(Block var1) {
      return emerald.getValue() && (var1 == Blocks.emerald_ore || var1 == Blocks.emerald_block);
   }
}
