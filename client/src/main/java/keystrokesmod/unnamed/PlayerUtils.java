package keystrokesmod.unnamed;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import keystrokesmod.Defaults;
import keystrokesmod.enums.MovementDirection;
import keystrokesmod.enums.ReflectField;
import keystrokesmod.enums.ReflectionMethod;
import keystrokesmod.gui.ClickGui;
import keystrokesmod.gui.PositionEditorGui;
import keystrokesmod.module.client.Settings;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockFenceGate;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiScreenBook;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemFishingRod;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.client.C09PacketHeldItemChange;
import net.minecraft.network.play.client.C0APacketAnimation;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraftforge.event.ForgeEventFactory;

public class PlayerUtils implements Defaults {
   public static long lastFireballInteractTime;
   public static Method syncCurrentPlayItemMethod = ReflectionMethod.syncCurrentPlayItem.get();
   public static boolean attackingEntity;
   public static Method rightClickMouseMethod = ReflectionMethod.rightClickMouse.get();
   public static long worldJoinTime;
   public static String nickname = "";
   public static Method clickMouseMethod = ReflectionMethod.clickMouse.get();
   public static int airTicks;
   public static int groundTicks;
   public static HashSet<String> friends = new HashSet<>();
   public static boolean sendingSlotChange;
   public static long lastFireballTime;
   public static long lastPearlTime;
   public static HashSet<String> enemies = new HashSet<>();

   public static boolean isRavenGuiOpen() {
      return isClickGuiOpen() || isRavenScreenOpen();
   }

   public static void jumpWithMotion(double var0) {
      ClientUtils.setMotionByMovement(var0);
      jump();
   }

   public static boolean isClickGuiScreen(GuiScreen var0) {
      return var0 instanceof ClickGui;
   }

   public static void syncCurrentPlayItem() {
      try {
         syncCurrentPlayItemMethod.invoke(mc.playerController);
      } catch (InvocationTargetException | IllegalAccessException var1) {
      }
   }

   public static boolean isJumpKeyDown() {
      return GameSettings.isKeyDown(mc.gameSettings.keyBindJump);
   }

   public static MovingObjectPosition rayTraceFromPlayer(double var0, float var2, float var3) {
      return rayTraceBlocks(var0, mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ, var2, var3);
   }

   public static MovingObjectPosition rayTraceBlocks(double var0, double var2, double var4, double var6, float var8, float var9) {
      Vec3 var10 = getEyePosition(var2, var4, var6);
      Vec3 var11 = getVectorForRotation(var8, var9);
      Vec3 var12 = var10.addVector(var11.xCoord * var0, var11.yCoord * var0, var11.zCoord * var0);
      return mc.theWorld.rayTraceBlocks(var10, var12, false, false, false);
   }

   public static void setJumpInput(boolean var0) {
      mc.thePlayer.movementInput.jump = var0;
   }

   public static void rightClickMouse() {
      if (!ReflectionManager.reflectionError) {
         try {
            rightClickMouseMethod.invoke(mc);
         } catch (InvocationTargetException | IllegalAccessException var1) {
         }
      }
   }

   public static boolean canSeeBlock(BlockPos var0, double var1) {
      float[] var3 = RotationUtils.getRotationsToBlock(var0);
      Vec3 var4 = mc.thePlayer.getPositionEyes(1.0F);
      Vec3 var5 = getVectorForRotation(var3[0], var3[1]);
      Vec3 var6 = var4.addVector(var5.xCoord * var1, var5.yCoord * var1, var5.zCoord * var1);
      AxisAlignedBB var7 = BlockUtils.getBlock(var0).getSelectedBoundingBox(mc.theWorld, var0);
      if (var7 == null) {
         return false;
      }

      MovingObjectPosition var8 = var7.calculateIntercept(var4, var6);
      return var8 != null;
   }

   public static boolean rayTraceEntity(Entity var0, float var1, float var2, double var3) {
      Vec3 var5 = mc.thePlayer.getPositionEyes(1.0F);
      Vec3 var6 = getVectorForRotation(var1, var2);
      double var8 = var6.xCoord * var3;
      double var10 = var6.yCoord * var3;
      double var12 = var6.zCoord * var3;
      Vec3 var7 = var5.addVector(var8, var10, var12);
      List var14 = mc.theWorld
         .getEntitiesWithinAABBExcludingEntity(
            mc.getRenderViewEntity(), mc.getRenderViewEntity().getEntityBoundingBox().addCoord(var8, var10, var12).expand(1.0, 1.0, 1.0)
         );

      for (int var15 = 0; var15 < var14.size(); var15++) {
         Entity var16 = (Entity)var14.get(var15);
         if (var16 == var0 && var16.canBeCollidedWith()) {
            float var17 = var16.getCollisionBorderSize();
            AxisAlignedBB var18 = var16.getEntityBoundingBox().expand(var17, var17, var17);
            MovingObjectPosition var19 = var18.calculateIntercept(var5, var7);
            return var19 != null;
         }
      }

      return false;
   }

   public static boolean cannotEditBlocks() {
      return !mc.thePlayer.isAllowEdit();
   }

   public static int getRandomHotbarSlot() {
      int var0 = ClientUtils.getRandom().nextInt(9);

      for (int var1 = 0; var1 < 9 && (var0 == getCurrentSlot() || ItemUtils.isItem(mc.thePlayer.inventory.getStackInSlot(var0), Items.compass)); var1++) {
         var0 = (var0 + 1) % 9;
      }

      return var0;
   }

   public static int getCurrentSlot() {
      return mc.thePlayer.inventory.currentItem;
   }

   public static boolean isEnemy(String var0) {
      return !enemies.isEmpty() && enemies.contains(var0.toLowerCase());
   }

   public static boolean isHoldingBlock() {
      return ItemUtils.isBlockItem(mc.thePlayer.getHeldItem());
   }

   public static MovementDirection getMoveDirection() {
      MovementDirection var0 = null;
      double var1 = mc.thePlayer.movementInput.moveForward;
      double var3 = mc.thePlayer.movementInput.moveStrafe;
      if (var1 != 0.0) {
         if (!(var1 > 0.0)) {
            if (var1 < 0.0) {
               if (var3 != 0.0) {
                  if (!(var3 > 0.0)) {
                     if (var3 < 0.0) {
                        var0 = MovementDirection.BACK_RIGHT;
                     }
                  } else {
                     var0 = MovementDirection.BACK_LEFT;
                  }
               } else {
                  var0 = MovementDirection.BACK;
               }
            }
         } else if (var3 != 0.0) {
            if (!(var3 > 0.0)) {
               if (var3 < 0.0) {
                  var0 = MovementDirection.FORWARD_RIGHT;
               }
            } else {
               var0 = MovementDirection.FORWARD_LEFT;
            }
         } else {
            var0 = MovementDirection.FORWARD;
         }
      } else if (var3 != 0.0) {
         if (!(var3 > 0.0)) {
            if (var3 < 0.0) {
               var0 = MovementDirection.RIGHT;
            }
         } else {
            var0 = MovementDirection.LEFT;
         }
      } else {
         var0 = MovementDirection.NONE;
      }

      return var0;
   }

   public static Vec3 getVectorForRotation(float var0, float var1) {
      var0 *= (float) (-Math.PI / 180.0);
      var1 *= (float) (-Math.PI / 180.0);
      float var2 = net.minecraft.util.MathHelper.cos(var0 - (float) Math.PI);
      float var3 = net.minecraft.util.MathHelper.sin(var0 - (float) Math.PI);
      float var4 = -net.minecraft.util.MathHelper.cos(var1);
      float var5 = net.minecraft.util.MathHelper.sin(var1);
      return new Vec3(var3 * var4, var5, var2 * var4);
   }

   public static double getBlockReachDistance() {
      return mc.playerController.getBlockReachDistance();
   }

   public static void swingItem(boolean var0, boolean var1) {
      if (!var0) {
         mc.thePlayer.swingItem();
         if (var1) {
            mc.getItemRenderer().resetEquippedProgress();
         }
      } else {
         PacketUtils.sendPacket(new C0APacketAnimation());
      }
   }

   public static double getEffectiveReachDistance() {
      return !mc.playerController.extendedReach() ? 3.0 : 6.0;
   }

   public static float getMoveYaw() {
      float var0 = 0.0F;
      double var1 = mc.thePlayer.movementInput.moveForward;
      double var3 = mc.thePlayer.movementInput.moveStrafe;
      if (var1 != 0.0) {
         if (!(var1 > 0.0)) {
            if (var1 < 0.0) {
               if (var3 != 0.0) {
                  if (!(var3 > 0.0)) {
                     if (var3 < 0.0) {
                        var0 = -45.0F;
                     }
                  } else {
                     var0 = 45.0F;
                  }
               } else {
                  var0 = 0.0F;
               }
            }
         } else if (var3 != 0.0) {
            if (!(var3 > 0.0)) {
               if (var3 < 0.0) {
                  var0 = -135.0F;
               }
            } else {
               var0 = 135.0F;
            }
         } else {
            var0 = 180.0F;
         }
      } else if (var3 != 0.0) {
         if (!(var3 > 0.0)) {
            if (var3 < 0.0) {
               var0 = -90.0F;
            }
         } else {
            var0 = 90.0F;
         }
      } else {
         var0 = 180.0F;
      }

      return mc.thePlayer.rotationYaw + var0;
   }

   public static void updateGroundAirTicks(PlayerMotion var0) {
      if (!mc.thePlayer.onGround) {
         groundTicks = 0;
         airTicks++;
      } else {
         groundTicks++;
         airTicks = 0;
      }
   }

   public static boolean isCreativeMode() {
      return mc.thePlayer.capabilities.isCreativeMode;
   }

   public static ScorePlayerTeam getPlayerTeam() {
      if (!nickname.isEmpty()) {
         for (NetworkPlayerInfo var1 : mc.getNetHandler().getPlayerInfoMap()) {
            if (var1.getGameProfile().getName().equalsIgnoreCase(nickname)) {
               return var1.getPlayerTeam();
            }
         }
      }

      return (ScorePlayerTeam)mc.thePlayer.getTeam();
   }

   public static boolean isInventoryOpen() {
      return mc.currentScreen != null && !isRavenGuiOpen() && (Settings.setChatAsInventory.getValue() || !(mc.currentScreen instanceof GuiChat));
   }

   public static boolean addEnemy(String var0) {
      if (!enemies.add(var0.toLowerCase())) {
         return false;
      }

      ClientUtils.sendMessage("&7Added enemy: &b" + var0);
      return true;
   }

   public static boolean isRavenScreen(GuiScreen var0) {
      return var0 instanceof PositionEditorGui;
   }

   public static double getSpeedBoost(double var0) {
      PotionEffect var2 = mc.thePlayer.getActivePotionEffect(Potion.moveSpeed);
      return var2 == null ? 0.0 : (var2.getAmplifier() + 1) * var0;
   }

   public static void setCurrentSlot(int var0, boolean var1) {
      mc.thePlayer.inventory.currentItem = var0;
      if (var1) {
         syncCurrentPlayItem();
      }
   }

   public static boolean removeFriend(String var0) {
      if (!friends.remove(var0.toLowerCase())) {
         return false;
      }

      ClientUtils.sendMessage("&7Removed friend: &b" + var0);
      return true;
   }

   public static boolean isDiagonalYaw() {
      float var0 = Math.abs(mc.thePlayer.rotationYaw % 90.0F);
      return var0 > 10.0F && var0 < 80.0F;
   }

   public static String getPlayerName() {
      return !nickname.isEmpty() ? nickname : mc.thePlayer.getName();
   }

   public static boolean canRenderHud() {
      return ClientUtils.isInGame()
         && !mc.gameSettings.showDebugInfo
         && (mc.currentScreen == null || !Settings.setChatAsInventory.getValue() && mc.currentScreen instanceof GuiChat);
   }

   public static boolean removeEnemy(String var0) {
      if (!enemies.remove(var0.toLowerCase())) {
         return false;
      }

      ClientUtils.sendMessage("&7Removed enemy: &b" + var0);
      return true;
   }

   public static void placeBlock(MovingObjectPosition var0, ItemStack var1) {
      float var2 = (float)(var0.hitVec.xCoord - var0.getBlockPos().getX());
      float var3 = (float)(var0.hitVec.yCoord - var0.getBlockPos().getY());
      float var4 = (float)(var0.hitVec.zCoord - var0.getBlockPos().getZ());
      PacketUtils.sendScriptPacket(new C08PacketPlayerBlockPlacement(var0.getBlockPos(), var0.sideHit.getIndex(), var1, var2, var3, var4));
      if (!isCreativeMode()) {
         var1.onItemUse(mc.thePlayer, mc.theWorld, var0.getBlockPos(), var0.sideHit, var2, var3, var4);
         if (var1.stackSize <= 0) {
            ForgeEventFactory.onPlayerDestroyItem(mc.thePlayer, var1);
         }
      }
   }

   public static boolean isMoving() {
      return mc.thePlayer.movementInput.moveForward != 0.0F || mc.thePlayer.movementInput.moveStrafe != 0.0F;
   }

   public static boolean isFacingBlock(float var0, BlockPos var1) {
      return isFacingPosition(var0, var1.getX(), var1.getZ());
   }

   public static void sendPlacePacket(MovingObjectPosition var0, ItemStack var1) {
      float var2 = (float)(var0.hitVec.xCoord - var0.getBlockPos().getX());
      float var3 = (float)(var0.hitVec.yCoord - var0.getBlockPos().getY());
      float var4 = (float)(var0.hitVec.zCoord - var0.getBlockPos().getZ());
      PacketUtils.sendScriptPacket(new C08PacketPlayerBlockPlacement(var0.getBlockPos(), var0.sideHit.getIndex(), var1, var2, var3, var4));
   }

   public static int getEntityIdJitter() {
      int var0 = Math.abs(mc.thePlayer.getEntityId());
      return var0 <= 999 ? var0 * 99 : var0 + 213;
   }

   public static void jump() {
      mc.thePlayer.jump();
   }

   public static double getEntityRayDistanceSq(Entity var0, double var1, boolean var3) {
      float var4;
      float var5;
      if (!var3) {
         var4 = mc.thePlayer.rotationYaw;
         var5 = mc.thePlayer.rotationPitch;
      } else {
         float[] var6 = RotationUtils.getRotationsToEntity(var0);
         var4 = var6[0];
         var5 = var6[1];
      }

      Vec3 var21 = mc.thePlayer.getPositionEyes(1.0F);
      Vec3 var7 = getVectorForRotation(var4, var5);
      double var9 = var7.xCoord * var1;
      double var11 = var7.yCoord * var1;
      double var13 = var7.zCoord * var1;
      Vec3 var8 = var21.addVector(var9, var11, var13);
      List var15 = mc.theWorld
         .getEntitiesWithinAABBExcludingEntity(
            mc.getRenderViewEntity(), mc.getRenderViewEntity().getEntityBoundingBox().addCoord(var9, var11, var13).expand(1.0, 1.0, 1.0)
         );

      for (int var16 = 0; var16 < var15.size(); var16++) {
         Entity var17 = (Entity)var15.get(var16);
         if (var17 == var0 && var17.canBeCollidedWith()) {
            float var18 = var17.getCollisionBorderSize();
            AxisAlignedBB var19 = var17.getEntityBoundingBox().expand(var18, var18, var18);
            MovingObjectPosition var20 = var19.calculateIntercept(var21, var8);
            if (var20 != null) {
               return var21.squareDistanceTo(var20.hitVec);
            }
         }
      }

      return -1.0;
   }

   public static MovingObjectPosition rayTraceEntities(Entity var0, double var1, double var3, double var5, double var7, float var9, float var10) {
      Entity var11 = null;
      Vec3 var12 = getEyePosition(var3, var5, var7);
      Vec3 var13 = getVectorForRotation(var9, var10);
      Vec3 var14 = var12.addVector(var13.xCoord * var1, var13.yCoord * var1, var13.zCoord * var1);
      Vec3 var15 = null;
      List var16 = mc.theWorld
         .getEntitiesWithinAABBExcludingEntity(
            mc.getRenderViewEntity(),
            mc.getRenderViewEntity().getEntityBoundingBox().addCoord(var13.xCoord * var1, var13.yCoord * var1, var13.zCoord * var1).expand(1.0, 1.0, 1.0)
         );
      double var17 = var1;

      for (int var19 = 0; var19 < var16.size(); var19++) {
         Entity var20 = (Entity)var16.get(var19);
         if (var20.canBeCollidedWith() && (var0 == null || var20 == var0)) {
            float var21 = var20.getCollisionBorderSize();
            AxisAlignedBB var22 = var20.getEntityBoundingBox().expand(var21, var21, var21);
            MovingObjectPosition var23 = var22.calculateIntercept(var12, var14);
            if (!var22.isVecInside(var12)) {
               if (var23 != null) {
                  double var24 = var12.distanceTo(var23.hitVec);
                  if (var24 < var17 || var17 == 0.0) {
                     if (var20 != mc.getRenderViewEntity().ridingEntity || var20.canRiderInteract()) {
                        var11 = var20;
                        var15 = var23.hitVec;
                        var17 = var24;
                     } else if (var17 == 0.0) {
                        var11 = var20;
                        var15 = var23.hitVec;
                     }
                  }
               }
            } else if (var17 >= 0.0) {
               var11 = var20;
               var15 = var23 == null ? var12 : var23.hitVec;
               var17 = 0.0;
            }
         }
      }

      return var11 == null ? null : new MovingObjectPosition(var11, var15);
   }

   public static boolean isFriendPlayer(EntityPlayer var0) {
      return isFriend(var0.getName());
   }

   public static int getMiningFatigueLevel() {
      PotionEffect var0 = mc.thePlayer.getActivePotionEffect(Potion.digSlowdown);
      return var0 == null ? 0 : var0.getAmplifier() + 1;
   }

   public static EntityLivingBase getEntityInSight(double var0) {
      return getEntityInSightAt(var0, mc.thePlayer.rotationYaw, mc.thePlayer.rotationPitch);
   }

   public static MovingObjectPosition rayTraceSpecificBlock(BlockPos var0, EnumFacing var1, double var2, float var4, float var5) {
      MovingObjectPosition var6 = rayTraceFromPlayer(var2, var4, var5);
      if (var6 != null && var6.typeOfHit == MovingObjectType.BLOCK) {
         return BlockUtils.isSameBlockPos(var6.getBlockPos(), var0) && (var1 == null || var6.sideHit == var1) ? var6 : null;
      } else {
         return null;
      }
   }

   public static double getDistance2D(double var0, double var2) {
      return Math.sqrt(getDistance2D(var0, var2));
   }

   public static EnumFacing getHorizontalFacing() {
      return mc.thePlayer.getHorizontalFacing();
   }

   public static boolean isHoldingWeapon(EntityLivingBase var0) {
      if (var0.getHeldItem() == null) {
         return false;
      }

      Item var1 = var0.getHeldItem().getItem();
      if (!(var1 instanceof ItemSword)) {
         if (Settings.setAxeAsWeapon.getValue() && var1 instanceof ItemAxe) {
            return true;
         } else {
            return Settings.setRodAsWeapon.getValue() && var1 instanceof ItemFishingRod ? true : Settings.setStickAsWeapon.getValue() && var1 == Items.stick;
         }
      } else {
         return true;
      }
   }

   public static boolean isSelfHoldingWeapon() {
      return isHoldingWeapon(mc.thePlayer);
   }

   public static void sendHeldItemChange(int var0) {
      sendingSlotChange = true;
      PacketUtils.sendPacket(new C09PacketHeldItemChange(var0));
      sendingSlotChange = false;
   }

   public static boolean isClickGuiOpen() {
      return isClickGuiScreen(mc.currentScreen);
   }

   public static Vec3 getPlayerLookVec() {
      return getVectorForRotation(mc.thePlayer.rotationYaw, mc.thePlayer.rotationPitch);
   }

   public static List<String> getBookPages() {
      if (!ReflectionManager.reflectionError && mc.currentScreen instanceof GuiScreenBook) {
         try {
            NBTTagList var0 = (NBTTagList)ReflectField.bookPages.get().get(mc.currentScreen);
            if (var0 != null) {
               ArrayList var1 = new ArrayList();

               for (int var2 = 0; var2 < var0.tagCount(); var2++) {
                  String var3 = var0.getStringTagAt(var2);
                  var1.add(var3);
               }

               return var1;
            }
         } catch (IllegalAccessException var4) {
         }
      }

      return null;
   }

   public static String getGuiName(GuiScreen var0) {
      if (var0 == null) {
         return "";
      } else if (!isClickGuiScreen(var0)) {
         return !isRavenScreen(var0) ? var0.getClass().getSimpleName() : "GuiRavenEdit";
      } else {
         return "GuiRaven";
      }
   }

   public static boolean canSeeEntity(Entity var0, double var1) {
      float[] var3 = RotationUtils.getRotationsToEntity(var0);
      return rayTraceEntity(var0, var3[0], var3[1], var1);
   }

   public static boolean isConsumingItem(EntityPlayer var0) {
      if (!mc.thePlayer.isUsingItem()) {
         return false;
      }

      EnumAction var1 = var0.getItemInUse().getItem().getItemUseAction(var0.getItemInUse());
      return var1 == EnumAction.EAT || var1 == EnumAction.DRINK;
   }

   public static boolean isFacingPosition(float var0, double var1, double var3) {
      var0 = (float)(var0 * 0.5);
      double var5 = net.minecraft.util.MathHelper.wrapAngleTo180_double((mc.thePlayer.rotationYaw - RotationUtils.getYawToCoords(var1, var3)) % 360.0F);
      if (var0 < 180.0F && getDistanceSqToPos(var1, var3) < 0.1) {
         var0 = 180.0F;
      }

      return !(var5 > 0.0) ? var5 > -var0 : var5 < var0;
   }

   public static Vec3 getEyePosition(double var0, double var2, double var4) {
      return new Vec3(var0, var2 + mc.thePlayer.getEyeHeight(), var4);
   }

   public static boolean isHoldingSword() {
      return ItemUtils.isSword(mc.thePlayer.getHeldItem());
   }

   public static void attackEntity(Entity var0, boolean var1) {
      attackingEntity = true;
      swingItem(var1, false);
      mc.playerController.attackEntity(mc.thePlayer, var0);
      attackingEntity = false;
   }

   public static void scaleHorizontalMotion(double var0) {
      mc.thePlayer.motionX *= var0;
      mc.thePlayer.motionZ *= var0;
   }

   public static int getPosYFraction() {
      return getFractionalPart(mc.thePlayer.posY);
   }

   public static boolean addFriend(String var0) {
      if (!friends.add(var0.toLowerCase())) {
         return false;
      }

      ClientUtils.sendMessage("&7Added friend: &b" + var0);
      return true;
   }

   public static boolean isInLiquid() {
      return mc.thePlayer.isInWater() || mc.thePlayer.isInLava();
   }

   public static BlockPos getCloserPos(BlockPos var0, BlockPos var1) {
      return !(mc.thePlayer.getDistanceSq(BlockUtils.getBlockCenter(var0)) > mc.thePlayer.getDistanceSq(BlockUtils.getBlockCenter(var1))) ? var0 : var1;
   }

   public static double getDistanceToGround(Entity var0) {
      MovingObjectPosition var1 = rayTraceBlocks(100.0, var0.posX, var0.posY, var0.posZ, 0.0F, 90.0F);
      if (var1 != null && var1.typeOfHit == MovingObjectType.BLOCK) {
         double var2 = var0.posY;
         Block var4 = BlockUtils.getBlock(var1.getBlockPos());
         if (var4.getMaterial().isSolid()) {
            if (var4 == Blocks.cobblestone_wall || var4 instanceof BlockFence || var4 instanceof BlockFenceGate) {
               var2 -= 0.5;
            }
         } else {
            var2 += var4.getBlockBoundsMaxY();
         }

         return Math.max(var2 - var1.hitVec.yCoord, 0.0);
      } else {
         return -1.0;
      }
   }

   public static EntityLivingBase getEntityInSightAt(double var0, float var2, float var3) {
      MovingObjectPosition var4 = rayTraceEntityFromPlayer(null, var0, var2, var3);
      return var4 != null && var4.typeOfHit == MovingObjectType.ENTITY && var4.entityHit instanceof EntityLivingBase ? (EntityLivingBase)var4.entityHit : null;
   }

   public static boolean isRavenScreenOpen() {
      return isRavenScreen(mc.currentScreen);
   }

   public static void resetSprintToggleTimer() {
      try {
         ReflectField.sprintToggleTimer.get().set(mc.thePlayer, 0);
      } catch (Exception var1) {
      }
   }

   public static boolean isMovingDiagonally() {
      return isDiagonalYaw() || getMoveDirection().diagonal;
   }

   public static boolean isFacingEntity(float var0, Entity var1) {
      return isFacingPosition(var0, var1.posX, var1.posZ);
   }

   public static double getDistanceSqToPos(double var0, double var2) {
      double var4 = mc.thePlayer.posX - var0;
      double var6 = mc.thePlayer.posZ - var2;
      return var4 * var4 + var6 * var6;
   }

   public static void sendFakeSlotChange() {
      sendHeldItemChange(getRandomHotbarSlot());
      sendHeldItemChange(getCurrentSlot());
   }

   public static boolean isSameTeam(EntityPlayer var0) {
      ScorePlayerTeam var1 = (ScorePlayerTeam)var0.getTeam();
      if (var1 == null) {
         return false;
      }

      ScorePlayerTeam var2 = getPlayerTeam();
      return var2 == null ? false : var1.getColorPrefix().equals(var2.getColorPrefix());
   }

   public static boolean isOverAir() {
      return ClientUtils.isPlayerOverAir();
   }

   public static boolean isFriend(String var0) {
      return !friends.isEmpty() && friends.contains(var0.toLowerCase());
   }

   public static int getFractionalPart(double var0) {
      return (int)Math.round(var0 % 1.0 * 10000.0);
   }

   public static MovingObjectPosition rayTraceEntityFromPlayer(Entity var0, double var1, float var3, float var4) {
      return rayTraceEntities(var0, var1, mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ, var3, var4);
   }

   public static boolean isEnemyPlayer(EntityPlayer var0) {
      return isEnemy(var0.getName());
   }

   public static int getMotionYFraction() {
      return (int)Math.round(mc.thePlayer.motionY % 10.0 * 10000.0);
   }

   public static void handleBlockPlacementPacket(C08PacketPlayerBlockPlacement var0) {
      if (var0.getStack() != null) {
         Item var1 = var0.getStack().getItem();
         if (var0.getPlacedBlockDirection() == 255 && var1 == Items.ender_pearl) {
            lastPearlTime = System.currentTimeMillis();
            if (KeystrokesMod.debugMode) {
               ClientUtils.sendDebugMessage(ModuleManager.velocity, "&7sent c08 with ender pearl");
            }
         }

         if (var1 == Items.fire_charge) {
            lastFireballTime = System.currentTimeMillis();
            if (var0.getPlacedBlockDirection() != 255) {
               lastFireballInteractTime = lastFireballTime;
            }

            if (KeystrokesMod.debugMode) {
               ClientUtils.sendDebugMessage(ModuleManager.velocity, "&7sent interact c08 with fireball");
            }
         }
      }
   }

   public static void clickMouse() {
      if (!ReflectionManager.reflectionError) {
         try {
            clickMouseMethod.invoke(mc);
         } catch (InvocationTargetException | IllegalAccessException var1) {
         }
      }
   }

   public static MovingObjectPosition rayTracePlayerLook(double var0) {
      return rayTraceFromPlayer(var0, mc.thePlayer.rotationYaw, mc.thePlayer.rotationPitch);
   }
}
