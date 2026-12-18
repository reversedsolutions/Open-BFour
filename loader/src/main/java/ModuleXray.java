import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class ModuleXray extends ModuleBase {
   public static BooleanSetting gold;
   public long taskIntervalMs = 200L;
   public static BooleanSetting diamond;
   public static BooleanSetting iron;
   public List<BlockPos> blockList;
   public static BooleanSetting lapis;
   public static BooleanSetting spawner;
   public Timer timer;
   public static BooleanSetting coal;
   public static BooleanSetting emerald;
   public static BooleanSetting redstone;
   public static NumberSetting range;

   TimerTask createScanTask() {
      return new XraySearchTask(this);
   }

   @SubscribeEvent
   public void onRenderWorldLast(RenderWorldLastEvent var1) {
      if (NativeGameApi.isInGame() && !this.blockList.isEmpty()) {
         for (BlockPos var4 : new ArrayList<>(this.blockList)) {
            this.renderBlockOutline(var4);
         }
      }
   }

   static List getBlockList(ModuleXray var0) {
      return var0.blockList;
   }

   @Override
   public void onEnable() {
      this.blockList = new ArrayList<>();
      (this.timer = new Timer()).scheduleAtFixedRate(this.createScanTask(), 0L, 200L);
   }

   static Minecraft getMinecraftForBlockLookup() {
      return mc;
   }

   static Minecraft getMinecraftForY() {
      return mc;
   }

   @Override
   public void onDisable() {
      if (this.timer != null) {
         this.timer.cancel();
         this.timer.purge();
         this.timer = null;
      }
   }

   public ModuleXray() {
      super("Xray", ModuleCategory.render);
      this.addSetting(range = new NumberSetting("Range", 20.0, 5.0, 50.0, 1.0));
      this.addSetting(iron = new BooleanSetting("Iron", true));
      this.addSetting(gold = new BooleanSetting("Gold", true));
      this.addSetting(diamond = new BooleanSetting("Diamond", true));
      this.addSetting(emerald = new BooleanSetting("Emerald", true));
      this.addSetting(lapis = new BooleanSetting("Lapis", true));
      this.addSetting(redstone = new BooleanSetting("Redstone", true));
      this.addSetting(coal = new BooleanSetting("Coal", true));
      this.addSetting(spawner = new BooleanSetting("Spawner", true));
   }

   void renderBlockOutline(BlockPos var1) {
      int[] var2 = this.getBlockColor(mc.theWorld.getBlockState(var1).getBlock());
      if (var2[0] + var2[1] + var2[2] != 0) {
         RenderUtils.drawBlockOutline(var1, new Color(var2[0], var2[1], var2[2]).getRGB(), true);
      }
   }

   static Minecraft getMinecraftForZ() {
      return mc;
   }

   int[] getBlockColor(Block var1) {
      int var2 = 0;
      int var3 = 0;
      int var4 = 0;
      if (!var1.equals(Blocks.iron_ore)) {
         if (!var1.equals(Blocks.gold_ore)) {
            if (!var1.equals(Blocks.diamond_ore)) {
               if (!var1.equals(Blocks.emerald_ore)) {
                  if (!var1.equals(Blocks.lapis_ore)) {
                     if (!var1.equals(Blocks.redstone_ore)) {
                        if (var1.equals(Blocks.mob_spawner)) {
                           var2 = 30;
                           var4 = 135;
                        }
                     } else {
                        var2 = 255;
                     }
                  } else {
                     var3 = 50;
                     var4 = 255;
                  }
               } else {
                  var2 = 35;
                  var3 = 255;
               }
            } else {
               var3 = 220;
               var4 = 255;
            }
         } else {
            var2 = 255;
            var3 = 255;
         }
      } else {
         var2 = 255;
         var3 = 255;
         var4 = 255;
      }

      return new int[]{var2, var3, var4};
   }

   static Minecraft getMinecraftForX() {
      return mc;
   }
}
