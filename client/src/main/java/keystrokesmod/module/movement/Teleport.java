package keystrokesmod.module.movement;

import java.awt.Color;
import java.util.ArrayList;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.PlayerUtils;
import keystrokesmod.unnamed.RenderUtils;
import keystrokesmod.unnamed.ScaffoldPath;
import keystrokesmod.unnamed.Vec3d;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.network.play.client.C03PacketPlayer.C04PacketPlayerPosition;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class Teleport extends Module {
   public ArrayList<Vec3d> pathPoints = new ArrayList<>();
   public static ButtonSetting highlightTarget;
   public static ButtonSetting highlightPath;
   public static ButtonSetting rightClickTeleport;
   public BlockPos targetPos;

   public Teleport() {
      super("Teleport", Category.movement, 0);
      this.addSetting(rightClickTeleport = new ButtonSetting("Right click teleport", true));
      this.addSetting(highlightTarget = new ButtonSetting("Highlight target", true));
      this.addSetting(highlightPath = new ButtonSetting("Highlight path", false));
   }

   static ArrayList buildPath(Vec3d var0, Vec3d var1) {
      if (!isPassable(new BlockPos(var0.toVec3()))) {
         var0 = var0.add(0.0, 1.0, 0.0);
      }

      ScaffoldPath var2 = new ScaffoldPath(var0, var1);
      var2.calculatePath();
      int var3 = 0;
      Vec3d var4 = null;
      Vec3d var5 = null;
      ArrayList var6 = new ArrayList();
      ArrayList var7 = var2.getPath();

      for (Vec3d var9 : (ArrayList<Vec3d>)var7) {
         if (var3 != 0 && var3 != var7.size() - 1) {
            boolean var10 = true;
            if (!(var9.distanceSqTo(var5) > 25.0)) {
               double var11 = Math.min(var5.getX(), var9.getX());
               double var13 = Math.min(var5.getY(), var9.getY());
               double var15 = Math.min(var5.getZ(), var9.getZ());
               double var17 = Math.max(var5.getX(), var9.getX());
               double var19 = Math.max(var5.getY(), var9.getY());
               double var21 = Math.max(var5.getZ(), var9.getZ());

               label65:
               for (int var23 = (int)var11; var23 <= var17; var23++) {
                  for (int var24 = (int)var13; var24 <= var19; var24++) {
                     for (int var25 = (int)var15; var25 <= var21; var25++) {
                        if (!ScaffoldPath.isValidPosition(new Vec3d(var23, var24, var25))) {
                           var10 = false;
                           break label65;
                        }
                     }
                  }
               }
            } else {
               var10 = false;
            }

            if (!var10) {
               var6.add(var4.add(0.5, 0.0, 0.5));
               var5 = var4;
            }
         } else {
            if (var4 != null) {
               var6.add(var4.add(0.5, 0.0, 0.5));
            }

            var6.add(var9.add(0.5, 0.0, 0.5));
            var5 = var9;
         }

         var4 = var9;
         var3++;
      }

      return var6;
   }

   public static void teleportTo(BlockPos var0, boolean var1) {
      var0 = var0.up(1);
      Vec3d var2 = new Vec3d(var0.getX(), var0.getY(), var0.getZ());
      ArrayList var3 = buildPath(new Vec3d(ClientUtils.mc.thePlayer.posX, ClientUtils.mc.thePlayer.posY, ClientUtils.mc.thePlayer.posZ), var2);
      int var4 = 0;

      for (Vec3d var6 : (ArrayList<Vec3d>)var3) {
         ClientUtils.mc.getNetHandler().addToSendQueue(new C04PacketPlayerPosition(var6.getX(), var6.getY(), var6.getZ(), true));
         if (++var4 >= 175) {
            if (var1) {
               ClientUtils.sendMessage("&eToo many packets, ending loop.");
            }
            break;
         }
      }

      ClientUtils.mc.thePlayer.setPosition(var2.getX(), var2.getY(), var2.getZ());
      if (var1) {
         ClientUtils.sendMessage(
            "&eTeleported to &d(" + (int)var2.getX() + ", " + (int)var2.getY() + ", " + (int)var2.getZ() + ") &ewith &b" + var4 + " &epackets."
         );
      }
   }

   @SubscribeEvent
   public void onRenderWorldLast(RenderWorldLastEvent var1) {
      if (rightClickTeleport.getValue() && highlightTarget.getValue() && this.targetPos != null && ClientUtils.isInGame()) {
         RenderUtils.drawBlockBoxAtPos(this.targetPos, Color.orange.getRGB(), true, true);
         if (highlightPath.getValue()) {
            int var2 = 0;

            for (Vec3d var4 : this.pathPoints) {
               if (var2 >= 175) {
                  break;
               }

               RenderUtils.drawBlockBoxAtPos(var4.toBlockPos(), Color.yellow.getRGB(), false, true);
               var2++;
            }
         }
      }
   }

   static boolean isPassable(BlockPos var0) {
      Block var1 = ClientUtils.mc.theWorld.getBlockState(var0).getBlock();
      return var1.getMaterial() == Material.air
         || var1.getMaterial() == Material.plants
         || var1.getMaterial() == Material.vine
         || var1 == Blocks.ladder
         || var1 == Blocks.water
         || var1 == Blocks.flowing_water
         || var1 == Blocks.wall_sign
         || var1 == Blocks.standing_sign;
   }

   @Override
   public void onEnable() {
      this.targetPos = null;
      this.pathPoints.clear();
      if (!rightClickTeleport.getValue()) {
         MovingObjectPosition var1 = PlayerUtils.rayTracePlayerLook(150.0);
         if (var1 != null && var1.typeOfHit == MovingObjectType.BLOCK) {
            teleportTo(var1.getBlockPos(), true);
            this.disable();
         } else {
            this.disable();
         }
      }
   }

   @Override
   public void onUpdate() {
      if (rightClickTeleport.getValue() && highlightTarget.getValue()) {
         MovingObjectPosition var1 = PlayerUtils.rayTracePlayerLook(150.0);
         if (var1 != null && var1.typeOfHit == MovingObjectType.BLOCK) {
            this.targetPos = var1.getBlockPos();
            if (highlightPath.getValue()) {
               this.pathPoints = buildPath(
                  new Vec3d(ClientUtils.mc.thePlayer.posX, ClientUtils.mc.thePlayer.posY, ClientUtils.mc.thePlayer.posZ),
                  new Vec3d(this.targetPos.getX(), this.targetPos.getY() + 2, this.targetPos.getZ())
               );
            }
         }
      }
   }

   @SubscribeEvent
   public void onMouseEvent(MouseEvent var1) {
      if (var1.button == 1 && var1.buttonstate && rightClickTeleport.getValue() && ClientUtils.isInGame()) {
         MovingObjectPosition var2 = PlayerUtils.rayTracePlayerLook(150.0);
         if (var2 != null && var2.typeOfHit == MovingObjectType.BLOCK) {
            teleportTo(this.targetPos = var2.getBlockPos(), true);
         }
      }
   }
}
