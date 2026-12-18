package keystrokesmod.module.render;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Timer;
import keystrokesmod.enums.ClientTheme;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.minigames.BedWars;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.unnamed.BedEspTimerTask;
import keystrokesmod.unnamed.BlockUtils;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.RenderUtils;
import net.minecraft.block.Block;
import net.minecraft.block.BlockAir;
import net.minecraft.block.BlockBed;
import net.minecraft.block.BlockBed.EnumPartType;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;

public class BedESP extends Module {
   public double lastRateValue;
   public double rangeSquared;
   public List<BlockPos[]> beds = Collections.synchronizedList(new ArrayList<>());
   public static SliderSetting theme;
   public static long lastScanTimeMs;
   public static ClientTheme colorTheme = ClientTheme.RAINBOW;
   public static SliderSetting rate;
   public static ButtonSetting unusedSetting;
   public BlockPos[] firstBed;
   public static SliderSetting range;
   public static ButtonSetting renderFullBlock;
   public double lastRangeValue;
   public long scanDelayMs;
   public Timer scanTimer;
   public static long lastScanIntervalMs;
   public static ButtonSetting onlyRenderFirstBed;

   public void renderBedLabel(BlockPos[] var1, double var2, double var4, double var6) {
      var2 += 0.5;
      var4++;
      var6 += 0.5;
      String var8 = "";
      BlockPos var9 = var1[0].up();
      BlockPos var10 = var9.up();
      Block var11 = BlockUtils.getBlock(var9);
      Block var12 = BlockUtils.getBlock(var10);
      if (!(var11 instanceof BlockAir)) {
         var8 = var8 + var11.getLocalizedName();
      }

      if (!(var12 instanceof BlockAir)) {
         var8 = var8 + (!var8.isEmpty() ? " " : "") + var12.getLocalizedName();
      }

      if (!var8.isEmpty()) {
         GlStateManager.pushMatrix();
         GlStateManager.translate((float)var2, (float)var4, (float)var6);
         GlStateManager.rotate(-mc.getRenderManager().playerViewY, 0.0F, 1.0F, 0.0F);
         GlStateManager.rotate(mc.getRenderManager().playerViewX, 1.0F, 0.0F, 0.0F);
         GlStateManager.scale(-0.02266667F, -0.02266667F, -0.02266667F);
         GlStateManager.depthMask(false);
         GlStateManager.disableDepth();
         int var13 = mc.fontRendererObj.getStringWidth(var8) / -2;
         int var14 = -3;
         mc.fontRendererObj.drawString(var8, var13, var14, -1, true);
         GlStateManager.enableDepth();
         GlStateManager.depthMask(true);
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         GlStateManager.popMatrix();
      }
   }

   public BedESP() {
      super("BedESP", Category.render, 0);
      this.addSetting(theme = new SliderSetting("Theme", ClientTheme.displayNames, colorTheme.ordinal()));
      this.addSetting(range = new SliderSetting("Range", 20.0, 4.0, 200.0, 4.0));
      this.addSetting(rate = new SliderSetting("Rate", " seconds", 0.4, 0.1, 3.0, 0.1));
      this.addSetting(onlyRenderFirstBed = new ButtonSetting("Only render first bed", false));
      this.addSetting(renderFullBlock = new ButtonSetting("Render full block", false));
   }

   public boolean isInRange(BlockPos[] var1) {
      return mc.thePlayer.getDistanceSq(var1[0]) <= this.rangeSquared || mc.thePlayer.getDistanceSq(var1[1]) <= this.rangeSquared;
   }

   public static long getScanDelayMs(BedESP var0) {
      return var0.scanDelayMs;
   }

   public void renderBedOutline(BlockPos[] var1) {
      double var2 = var1[0].getX() - mc.getRenderManager().viewerPosX;
      double var4 = var1[0].getY() - mc.getRenderManager().viewerPosY;
      double var6 = var1[0].getZ() - mc.getRenderManager().viewerPosZ;
      double var8 = !renderFullBlock.getValue() ? 0.5625 : 1.0;
      GL11.glPushMatrix();
      GL11.glBlendFunc(770, 771);
      GL11.glEnable(3042);
      GL11.glLineWidth(2.0F);
      GL11.glDisable(3553);
      GL11.glDisable(2929);
      GL11.glDepthMask(false);
      int var10 = !BedWars.isOwnBed(var1[0]) ? colorTheme.getRGB(0.0) : ClientTheme.VINE.getRGB(0.0);
      float var11 = (var10 >> 24 & 0xFF) / 255.0F;
      float var12 = (var10 >> 16 & 0xFF) / 255.0F;
      float var13 = (var10 >> 8 & 0xFF) / 255.0F;
      float var14 = (var10 & 0xFF) / 255.0F;
      GL11.glColor4d(var12, var13, var14, var11);
      AxisAlignedBB var15;
      if (var1[0].getX() == var1[1].getX()) {
         if (var1[0].getZ() <= var1[1].getZ()) {
            var15 = new AxisAlignedBB(var2, var4, var6, var2 + 1.0, var4 + var8, var6 + 2.0);
         } else {
            var15 = new AxisAlignedBB(var2, var4, var6 - 1.0, var2 + 1.0, var4 + var8, var6 + 1.0);
         }
      } else if (var1[0].getX() <= var1[1].getX()) {
         var15 = new AxisAlignedBB(var2, var4, var6, var2 + 2.0, var4 + var8, var6 + 1.0);
      } else {
         var15 = new AxisAlignedBB(var2 - 1.0, var4, var6, var2 + 1.0, var4 + var8, var6 + 1.0);
      }

      RenderUtils.drawFilledBoxDefaultAlpha(var15, var12, var13, var14);
      GL11.glEnable(3553);
      GL11.glEnable(2929);
      GL11.glDepthMask(true);
      GL11.glDisable(3042);
      GL11.glPopMatrix();
   }

   public boolean isValidBed(BlockPos[] var1) {
      return mc.theWorld.getBlockState(var1[0]).getBlock() == Blocks.bed;
   }

   @SubscribeEvent
   public void onRenderWorldLast(RenderWorldLastEvent var1) {
      if (ClientUtils.isInGame()) {
         if (!onlyRenderFirstBed.getValue()) {
            if (!this.beds.isEmpty()) {
               synchronized (this.beds) {
                  for (BlockPos[] var4 : this.beds) {
                     this.renderBedOutline(var4);
                  }
               }
            }
         } else if (this.firstBed != null) {
            this.renderBedOutline(this.firstBed);
         }
      }
   }

   @Override
   public void onDisable() {
      if (this.scanTimer != null) {
         this.scanTimer.cancel();
         this.scanTimer.purge();
         this.scanTimer = null;
      }

      this.clearBeds();
   }

   @Override
   public void onEnable() {
      long var1 = (long)(rate.getMin() * 1000.0);
      (this.scanTimer = new Timer()).scheduleAtFixedRate(new BedEspTimerTask(this), 0L, var1);
   }

   @Override
   public void onUpdate() {
      if (this.firstBed != null && (!this.isValidBed(this.firstBed) || !this.isInRange(this.firstBed))) {
         this.firstBed = null;
      }

      if (!this.beds.isEmpty()) {
         for (int var1 = 0; var1 < this.beds.size(); var1++) {
            BlockPos[] var2 = this.beds.get(var1);
            if (!this.isValidBed(var2) || !this.isInRange(var2)) {
               this.beds.remove(var1--);
            }
         }
      }
   }

   public void scanBeds() {
      try {
         int var1 = (int)range.getValue();

         for (int var2 = var1; var2 >= -var1; var2--) {
            for (int var3 = -var1; var3 <= var1; var3++) {
               label75:
               for (int var4 = -var1; var4 <= var1; var4++) {
                  BlockPos var5 = new BlockPos(mc.thePlayer.posX + var3, mc.thePlayer.posY + var2, mc.thePlayer.posZ + var4);
                  IBlockState var6 = mc.theWorld.getBlockState(var5);
                  if (var6.getBlock() == Blocks.bed && var6.getValue(BlockBed.PART) == EnumPartType.FOOT) {
                     if (!onlyRenderFirstBed.getValue()) {
                        for (int var9 = 0; var9 < this.beds.size(); var9++) {
                           if (BlockUtils.isSameBlockPos(var5, this.beds.get(var9)[0])) {
                              continue label75;
                           }
                        }

                        BlockPos[] var10 = new BlockPos[]{var5, var5.offset((EnumFacing)var6.getValue(BlockBed.FACING))};
                        if (this.isInRange(var10)) {
                           this.beds.add(var10);
                        }
                     } else {
                        if (this.firstBed != null && BlockUtils.isSameBlockPos(var5, this.firstBed[0])) {
                           return;
                        }

                        BlockPos[] var7 = new BlockPos[]{var5, var5.offset((EnumFacing)var6.getValue(BlockBed.FACING))};
                        if (this.isInRange(var7)) {
                           this.firstBed = var7;
                           return;
                        }
                     }
                  }
               }
            }
         }
      } catch (Exception var8) {
      }
   }

   @SubscribeEvent
   public void onEntityJoinWorld(EntityJoinWorldEvent var1) {
      if (var1.entity == mc.thePlayer) {
         this.clearBeds();
      }
   }

   @Override
   public void onSettingsChanged() {
      if (this.lastRangeValue != range.getValue()) {
         this.lastRangeValue = range.getValue();
         this.rangeSquared = this.lastRangeValue * this.lastRangeValue + 2.0;
      }

      if (this.lastRateValue != rate.getValue()) {
         this.lastRateValue = rate.getValue();
         this.scanDelayMs = (long)(this.lastRateValue * 1000.0 - 10.0);
      }

      colorTheme = ClientTheme.cachedValues[(int)theme.getValue()];
   }

   public static void runScan(BedESP var0) {
      var0.scanBeds();
   }

   public void clearBeds() {
      this.firstBed = null;
      this.beds.clear();
   }
}
