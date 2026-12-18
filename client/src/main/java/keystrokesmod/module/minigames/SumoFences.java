package keystrokesmod.module.minigames;

import java.util.Arrays;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.module.setting.TextSetting;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.HypixelUtils;
import keystrokesmod.unnamed.SumoFencesTask;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.input.Mouse;

public class SumoFences extends Module {
   public List<String> sumoMapNames = Arrays.asList("Sumo", "Space Mine", "White Crystal");
   public static TextSetting modeDescription;
   public IBlockState fenceBlockState = Blocks.oak_fence.getDefaultState();
   public String leavesName;
   public String glassName;
   public String oakFenceName;
   public Timer fenceTimer;
   public static SliderSetting fenceHeight;
   public String sumoModeText = "Mode: Sumo Duel";
   public static TextSetting description;
   public static List<BlockPos> fencePositions = Arrays.asList(
      new BlockPos(9, 65, -2),
      new BlockPos(9, 65, -1),
      new BlockPos(9, 65, 0),
      new BlockPos(9, 65, 1),
      new BlockPos(9, 65, 2),
      new BlockPos(9, 65, 3),
      new BlockPos(8, 65, 3),
      new BlockPos(8, 65, 4),
      new BlockPos(8, 65, 5),
      new BlockPos(7, 65, 5),
      new BlockPos(7, 65, 6),
      new BlockPos(7, 65, 7),
      new BlockPos(6, 65, 7),
      new BlockPos(5, 65, 7),
      new BlockPos(5, 65, 8),
      new BlockPos(4, 65, 8),
      new BlockPos(3, 65, 8),
      new BlockPos(3, 65, 9),
      new BlockPos(2, 65, 9),
      new BlockPos(1, 65, 9),
      new BlockPos(0, 65, 9),
      new BlockPos(-1, 65, 9),
      new BlockPos(-2, 65, 9),
      new BlockPos(-3, 65, 9),
      new BlockPos(-3, 65, 8),
      new BlockPos(-4, 65, 8),
      new BlockPos(-5, 65, 8),
      new BlockPos(-5, 65, 7),
      new BlockPos(-6, 65, 7),
      new BlockPos(-7, 65, 7),
      new BlockPos(-7, 65, 6),
      new BlockPos(-7, 65, 5),
      new BlockPos(-8, 65, 5),
      new BlockPos(-8, 65, 4),
      new BlockPos(-8, 65, 3),
      new BlockPos(-9, 65, 3),
      new BlockPos(-9, 65, 2),
      new BlockPos(-9, 65, 1),
      new BlockPos(-9, 65, 0),
      new BlockPos(-9, 65, -1),
      new BlockPos(-9, 65, -2),
      new BlockPos(-9, 65, -3),
      new BlockPos(-8, 65, -3),
      new BlockPos(-8, 65, -4),
      new BlockPos(-8, 65, -5),
      new BlockPos(-7, 65, -5),
      new BlockPos(-7, 65, -6),
      new BlockPos(-7, 65, -7),
      new BlockPos(-6, 65, -7),
      new BlockPos(-5, 65, -7),
      new BlockPos(-5, 65, -8),
      new BlockPos(-4, 65, -8),
      new BlockPos(-3, 65, -8),
      new BlockPos(-3, 65, -9),
      new BlockPos(-2, 65, -9),
      new BlockPos(-1, 65, -9),
      new BlockPos(0, 65, -9),
      new BlockPos(1, 65, -9),
      new BlockPos(2, 65, -9),
      new BlockPos(3, 65, -9),
      new BlockPos(3, 65, -8),
      new BlockPos(4, 65, -8),
      new BlockPos(5, 65, -8),
      new BlockPos(5, 65, -7),
      new BlockPos(6, 65, -7),
      new BlockPos(7, 65, -7),
      new BlockPos(7, 65, -6),
      new BlockPos(7, 65, -5),
      new BlockPos(8, 65, -5),
      new BlockPos(8, 65, -4),
      new BlockPos(8, 65, -3),
      new BlockPos(9, 65, -3)
   );
   public static SliderSetting blockType;
   public String barrierName;

   public static IBlockState getFenceBlockState(SumoFences var0) {
      return var0.fenceBlockState;
   }

   public static List<BlockPos> getFencePositions() {
      return fencePositions;
   }

   @Override
   public void onSettingsChanged() {
      switch ((int)blockType.getValue()) {
         case 1:
            this.fenceBlockState = Blocks.oak_fence.getDefaultState();
            modeDescription.setText("Mode: " + this.oakFenceName);
            break;
         case 2:
            this.fenceBlockState = Blocks.leaves.getDefaultState();
            modeDescription.setText("Mode: " + this.leavesName);
            break;
         case 3:
            this.fenceBlockState = Blocks.glass.getDefaultState();
            modeDescription.setText("Mode: " + this.glassName);
            break;
         case 4:
            this.fenceBlockState = Blocks.barrier.getDefaultState();
            modeDescription.setText("Mode: " + this.barrierName);
      }
   }

   @SubscribeEvent
   public void onMouseEvent(MouseEvent var1) {
      if (var1.buttonstate && (var1.button == 0 || var1.button == 1) && ClientUtils.isInGame() && this.isSumoGame()) {
         MovingObjectPosition var2 = mc.objectMouseOver;
         if (var2 != null && var2.typeOfHit == MovingObjectType.BLOCK) {
            int var3 = var2.getBlockPos().getX();
            int var4 = var2.getBlockPos().getZ();

            for (BlockPos var6 : fencePositions) {
               if (var6.getX() == var3 && var6.getZ() == var4) {
                  var1.setCanceled(true);
                  if (var1.button == 0) {
                     ClientUtils.resetSwingProgress();
                  }

                  Mouse.poll();
                  break;
               }
            }
         }
      }
   }

   @Override
   public void onEnable() {
      (this.fenceTimer = new Timer()).scheduleAtFixedRate(this.createTimerTask(), 0L, 500L);
   }

   public TimerTask createTimerTask() {
      return new SumoFencesTask(this);
   }

   public static boolean isInSumoGame(SumoFences var0) {
      return var0.isSumoGame();
   }

   public boolean isSumoGame() {
      if (HypixelUtils.isHypixel()) {
         for (String var2 : ClientUtils.getScoreboardLines()) {
            String var3 = ClientUtils.stripColorCodes(var2);
            if (!var3.startsWith("Map:")) {
               if (var3.equals(this.sumoModeText)) {
                  return true;
               }
            } else if (this.sumoMapNames.contains(var3.substring(5))) {
               return true;
            }
         }
      }

      return false;
   }

   @Override
   public void onDisable() {
      if (this.fenceTimer != null) {
         this.fenceTimer.cancel();
         this.fenceTimer.purge();
         this.fenceTimer = null;
      }

      for (BlockPos var2 : fencePositions) {
         for (int var3 = 0; var3 < fenceHeight.getValue(); var3++) {
            BlockPos var4 = new BlockPos(var2.getX(), var2.getY() + var3, var2.getZ());
            if (mc.theWorld.getBlockState(var4).getBlock() == this.fenceBlockState) {
               mc.theWorld.setBlockState(var4, Blocks.air.getDefaultState());
            }
         }
      }
   }

   public SumoFences() {
      super(new char[]{'S', 'u', 'm', 'o', ' ', 'F', 'e', 'n', 'c', 'e', 's'}, Category.minigames, 0);
      this.oakFenceName = "Oak fence";
      this.leavesName = "Leaves";
      this.glassName = "Glass";
      this.barrierName = "Barrier";
      this.addSetting(description = new TextSetting("Fences for Hypixel sumo."));
      this.addSetting(fenceHeight = new SliderSetting("Fence height", 4.0, 1.0, 6.0, 1.0));
      this.addSetting(blockType = new SliderSetting("Block type", 1.0, 1.0, 4.0, 1.0));
      this.addSetting(modeDescription = new TextSetting("Mode: " + this.oakFenceName));
   }
}
