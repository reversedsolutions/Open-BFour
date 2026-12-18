package xyz.daikirai.raven.scripts;

import com.google.common.collect.Iterables;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.properties.Property;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.lang.reflect.InvocationTargetException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.PlayerCapabilities;
import net.minecraft.inventory.ContainerChest;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C01PacketChatMessage;
import net.minecraft.network.play.client.C02PacketUseEntity;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.client.C09PacketHeldItemChange;
import net.minecraft.network.play.client.C0APacketAnimation;
import net.minecraft.network.play.client.C0BPacketEntityAction;
import net.minecraft.network.play.client.C0DPacketCloseWindow;
import net.minecraft.network.play.client.C0EPacketClickWindow;
import net.minecraft.network.play.client.C0FPacketConfirmTransaction;
import net.minecraft.network.play.client.C10PacketCreativeInventoryAction;
import net.minecraft.network.play.client.C13PacketPlayerAbilities;
import net.minecraft.network.play.client.C16PacketClientStatus;
import net.minecraft.network.play.client.C02PacketUseEntity.Action;
import net.minecraft.network.play.client.C03PacketPlayer.C04PacketPlayerPosition;
import net.minecraft.network.play.client.C03PacketPlayer.C05PacketPlayerLook;
import net.minecraft.network.play.client.C03PacketPlayer.C06PacketPlayerPosLook;
import net.minecraft.network.play.client.C16PacketClientStatus.EnumState;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.network.play.server.S23PacketBlockChange;
import net.minecraft.network.play.server.S27PacketExplosion;
import net.minecraft.network.play.server.S3EPacketTeams;
import net.minecraft.potion.PotionEffect;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.tileentity.TileEntitySkull;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.glu.GLU;
import xyz.daikirai.raven.Defaults;

public class ScriptDefaults implements Defaults {
   private static ExecutorService IllllIIIIIIIIlIlIIIIllIIllIIllIlllIIIllIlIIlIIIlllIlIlIlllIlIllIIllIIllIlIIIlIIllIlIllllIIllIllIlIlllIlIIIllIlIIIIIIIlIIlIllIlIllIlIIlIllIIlIlIlIllIIIIIIllIIIIlIllIllIlllIlllIlllIIIIlIlIIlIllllllIllll;

   public static void protected_resetCache(boolean var0) {
      if (!var0) {
         ScriptDefaults.World.access$200().clear();
         ScriptDefaults.Entity.access$100().clear();
      } else {
         Iterator var1 = ScriptDefaults.Entity.access$100().entrySet().iterator();

         while (var1.hasNext()) {
            Entry var2 = (Entry)var1.next();
            if (mc.theWorld.getEntityByID(((ScriptDefaults.Entity)var2.getValue()).entityId) == null) {
               var1.remove();
            }
         }
      }
   }

   public static void protected_setupCache() {
      if (ScriptDefaults.keybinds.access$000().isEmpty()) {
         for (KeyBinding var3 : mc.gameSettings.keyBindings) {
            String var4 = var3.getKeyDescription().replaceFirst("key\\.", "");
            ScriptDefaults.keybinds.access$000().put(var4, var3);
         }
      }
   }

   static ExecutorService access$302(ExecutorService var0) {
      IllllIIIIIIIIlIlIIIIllIIllIIllIlllIIIllIlIIlIIIlllIlIlIlllIlIllIIllIIllIlIIIlIIllIlIllllIIllIllIlIlllIlIIIllIlIIIIIIIlIIlIllIlIllIlIIlIllIIlIlIlIllIIIIIIllIIIIlIllIllIlllIlllIlllIIIIlIlIIlIllllllIllll = var0;
      return var0;
   }

   static ExecutorService access$300() {
      return IllllIIIIIIIIlIlIIIIllIIllIIllIlllIIIllIlIIlIIIlllIlIlIlllIlIllIIllIIllIlIIIlIIllIlIllllIIllIllIlIlllIlIIIllIlIIIIIIIlIIlIllIlIllIlIIlIllIIlIlIlIllIIIIIIllIIIIlIllIllIlllIlllIlllIIIIlIlIIlIllllllIllll;
   }

   public static class Block {
      public boolean interactable;
      public double length;
      public double height;
      public String type;
      public String name;
      public double width;

      public Block(net.minecraft.block.Block var1) {
         this.type = var1.getClass().getSimpleName();
         this.name = Defaults.stripMinecraftPrefix(var1.getRegistryName());
         this.interactable = Defaults.canInteract(var1);
         this.height = var1.getBlockBoundsMaxY();
         this.width = var1.getBlockBoundsMaxX();
         this.length = var1.getBlockBoundsMaxZ();
      }

      @Override
      public String toString() {
         return "Block(" + this.type + "," + this.name + ")";
      }

      public Block(int var1, int var2, int var3) {
         this(Defaults.getBlock(new BlockPos(var1, var2, var3)));
      }
   }

   public static class C01 extends ScriptDefaults.CPacket {
      public String message;

      private static C01PacketChatMessage create(String var0) {
         return new C01PacketChatMessage(var0);
      }

      public C01(byte var1, C01PacketChatMessage var2) {
         super(var2);
         this.message = var2.getMessage();
      }

      public C01(String var1) {
         super(create(var1));
      }
   }

   public static class C02 extends ScriptDefaults.CPacket {
      public String action;
      public ScriptDefaults.Vec3 hitVec;
      public ScriptDefaults.Entity entity;

      private static C02PacketUseEntity create(ScriptDefaults.Entity var0, String var1, ScriptDefaults.Vec3 var2) {
         return var2 == null
            ? new C02PacketUseEntity(ScriptDefaults.Entity.access$400(var0), Defaults.getEnumByName(Action.class, var1))
            : new C02PacketUseEntity(ScriptDefaults.Entity.access$400(var0), ScriptDefaults.Vec3.getVec3(var2));
      }

      public C02(byte var1, C02PacketUseEntity var2) {
         super(var2);
         this.entity = ScriptDefaults.Entity.of(var2.getEntityFromWorld(Defaults.mc.theWorld));
         this.action = var2.getAction().name();
         if (var2.getHitVec() != null) {
            this.hitVec = new ScriptDefaults.Vec3(var2.getHitVec().xCoord, var2.getHitVec().yCoord, var2.getHitVec().zCoord);
         }
      }

      public C02(ScriptDefaults.Entity var1, String var2, ScriptDefaults.Vec3 var3) {
         super(create(var1, var2, var3));
      }
   }

   public static class C03 extends ScriptDefaults.CPacket {
      public ScriptDefaults.Vec3 position;
      public boolean rotating;
      public boolean moving;
      public float pitch;
      public boolean ground;
      public float yaw;

      public C03(ScriptDefaults.Vec3 var1, boolean var2) {
         super(new C04PacketPlayerPosition(var1.x, var1.y, var1.z, var2));
      }

      public C03(byte var1, C03PacketPlayer var2) {
         super(var2);
         this.position = new ScriptDefaults.Vec3(var2.getPositionX(), var2.getPositionY(), var2.getPositionZ());
         this.yaw = var2.getYaw();
         this.pitch = var2.getPitch();
         this.ground = var2.isOnGround();
         this.moving = var2.isMoving();
         this.rotating = var2.getRotating();
      }

      public C03(float var1, float var2, boolean var3) {
         super(new C05PacketPlayerLook(var1, var2, var3));
      }

      public C03(ScriptDefaults.Vec3 var1, float var2, float var3, boolean var4) {
         super(new C06PacketPlayerPosLook(var1.x, var1.y, var1.z, var2, var3, var4));
      }

      public C03(boolean var1) {
         super(new C03PacketPlayer(var1));
      }
   }

   public static class C07 extends ScriptDefaults.CPacket {
      public ScriptDefaults.Vec3 position;
      public String facing;
      public String status;

      private static C07PacketPlayerDigging create(ScriptDefaults.Vec3 var0, String var1, String var2) {
         return new C07PacketPlayerDigging(
            Defaults.getEnumByName(net.minecraft.network.play.client.C07PacketPlayerDigging.Action.class, var1),
            var0 == null ? null : ScriptDefaults.Vec3.getBlockPos(var0),
            Defaults.getEnumByName(EnumFacing.class, var2)
         );
      }

      public C07(ScriptDefaults.Vec3 var1, String var2, String var3) {
         super(create(var1, var2, var3));
      }

      public C07(byte var1, C07PacketPlayerDigging var2) {
         super(var2);
         this.position = new ScriptDefaults.Vec3(var2.getPosition());
         this.facing = var2.getFacing().name();
         this.status = var2.getStatus().name();
      }
   }

   public static class C08 extends ScriptDefaults.CPacket {
      public int direction;
      public ScriptDefaults.Vec3 position;
      public ScriptDefaults.Vec3 offset;
      public ScriptDefaults.ItemStack itemStack;

      public C08(ScriptDefaults.ItemStack var1, ScriptDefaults.Vec3 var2, int var3, ScriptDefaults.Vec3 var4) {
         super(create(var1, var2, var3, var4));
      }

      private static C08PacketPlayerBlockPlacement create(ScriptDefaults.ItemStack var0, ScriptDefaults.Vec3 var1, int var2, ScriptDefaults.Vec3 var3) {
         return new C08PacketPlayerBlockPlacement(
            var1 == null ? null : ScriptDefaults.Vec3.getBlockPos(var1),
            var2,
            var0 == null ? null : var0.itemStack,
            (float)var3.x,
            (float)var3.y,
            (float)var3.z
         );
      }

      public C08(byte var1, C08PacketPlayerBlockPlacement var2) {
         super(var2);
         this.itemStack = ScriptDefaults.ItemStack.of(var2.getStack());
         this.position = new ScriptDefaults.Vec3(var2.getPosition());
         this.offset = new ScriptDefaults.Vec3(var2.getPlacedBlockOffsetX(), var2.getPlacedBlockOffsetY(), var2.getPlacedBlockOffsetZ());
         this.direction = var2.getPlacedBlockDirection();
      }
   }

   public static class C09 extends ScriptDefaults.CPacket {
      public int slot;

      public C09(int var1) {
         super(create(var1));
      }

      private static C09PacketHeldItemChange create(int var0) {
         return new C09PacketHeldItemChange(var0);
      }

      public C09(byte var1, C09PacketHeldItemChange var2) {
         super(var2);
         this.slot = var2.getSlotId();
      }
   }

   public static class C0A extends ScriptDefaults.CPacket {
      public C0A(byte var1, C0APacketAnimation var2) {
         super(var2);
      }

      public C0A() {
         super(new C0APacketAnimation());
      }
   }

   public static class C0B extends ScriptDefaults.CPacket {
      public int horsepower;
      public String action;

      public C0B(byte var1, C0BPacketEntityAction var2) {
         super(var2);
         this.action = var2.getAction().name();
         this.horsepower = var2.getAuxData();
      }

      public C0B(String var1, int var2) {
         super(create(var1, var2));
      }

      private static C0BPacketEntityAction create(String var0, int var1) {
         return new C0BPacketEntityAction(
            Defaults.mc.thePlayer, Defaults.getEnumByName(net.minecraft.network.play.client.C0BPacketEntityAction.Action.class, var0), var1
         );
      }
   }

   public static class C0D extends ScriptDefaults.CPacket {
      public int windowId;

      public C0D(byte var1, C0DPacketCloseWindow var2) {
         super(var2);

         try {
            this.windowId = Defaults.reflectedFieldInt("windowId", var2);
         } catch (Exception var4) {
         }
      }

      public C0D(int var1) {
         super(create(var1));
      }

      private static C0DPacketCloseWindow create(int var0) {
         return new C0DPacketCloseWindow(var0);
      }
   }

   public static class C0E extends ScriptDefaults.CPacket {
      public int windowId;
      public int button;
      public int slot;
      public ScriptDefaults.ItemStack itemStack;
      public short action;
      public int mode;

      private static C0EPacketClickWindow create(int var0, int var1, int var2, int var3, ScriptDefaults.ItemStack var4) {
         short var5 = Defaults.mc.thePlayer.openContainer.getNextTransactionID(Defaults.mc.thePlayer.inventory);
         return new C0EPacketClickWindow(var0, var1, var2, var3, var4 == null ? null : var4.itemStack, var5);
      }

      public C0E(byte var1, C0EPacketClickWindow var2) {
         super(var2);
         this.windowId = var2.getWindowId();
         this.slot = var2.getSlotId();
         this.button = var2.getUsedButton();
         this.mode = var2.getMode();
         this.action = var2.getActionNumber();
         this.itemStack = ScriptDefaults.ItemStack.of(var2.getClickedItem());
      }

      public C0E(int var1, int var2, int var3, int var4, ScriptDefaults.ItemStack var5) {
         super(create(var1, var2, var3, var4, var5));
      }
   }

   public static class C0F extends ScriptDefaults.CPacket {
      public int windowId;
      public short uid;

      private static C0FPacketConfirmTransaction create(int var0, short var1) {
         return new C0FPacketConfirmTransaction(var0, var1, true);
      }

      public C0F(byte var1, C0FPacketConfirmTransaction var2) {
         super(var2);
         this.windowId = var2.getWindowId();
         this.uid = var2.getUid();
      }

      public C0F(int var1, short var2) {
         super(create(var1, var2));
      }
   }

   public static class C10 extends ScriptDefaults.CPacket {
      public ScriptDefaults.ItemStack itemStack;
      public int slot;

      public C10(byte var1, C10PacketCreativeInventoryAction var2) {
         super(var2);
         this.slot = var2.getSlotId();
         this.itemStack = ScriptDefaults.ItemStack.of(var2.getStack());
      }

      public C10(int var1, ScriptDefaults.ItemStack var2) {
         super(create(var1, var2));
      }

      private static C10PacketCreativeInventoryAction create(int var0, ScriptDefaults.ItemStack var1) {
         return new C10PacketCreativeInventoryAction(var0, var1 == null ? null : var1.itemStack);
      }
   }

   public static class C13 extends ScriptDefaults.CPacket {
      public boolean flying;
      public boolean allowFlying;
      public boolean invulnerable;
      public float walkSpeed;
      public boolean creativeMode;
      public float flySpeed;

      public C13(byte var1, C13PacketPlayerAbilities var2) {
         super(var2);
         this.invulnerable = var2.isInvulnerable();
         this.flying = var2.isFlying();
         this.allowFlying = var2.isAllowFlying();
         this.creativeMode = var2.isCreativeMode();

         try {
            this.flySpeed = Defaults.reflectedFieldFloat("flySpeed", var2);
            this.walkSpeed = Defaults.reflectedFieldFloat("walkSpeed", var2);
         } catch (Exception var4) {
         }
      }

      public C13(boolean var1, boolean var2, boolean var3, boolean var4, float var5, float var6) {
         super(create(var1, var2, var3, var4, var5, var6));
      }

      private static C13PacketPlayerAbilities create(boolean var0, boolean var1, boolean var2, boolean var3, float var4, float var5) {
         PlayerCapabilities var6 = new PlayerCapabilities();
         var6.disableDamage = var0;
         var6.isFlying = var1;
         var6.allowFlying = var2;
         var6.isCreativeMode = var3;
         var6.setFlySpeed(var4);
         var6.setPlayerWalkSpeed(var5);
         return new C13PacketPlayerAbilities(var6);
      }
   }

   public static class C16 extends ScriptDefaults.CPacket {
      public String status;

      public C16(byte var1, C16PacketClientStatus var2) {
         super(var2);
         this.status = var2.getStatus().name();
      }

      private static C16PacketClientStatus create(String var0) {
         return new C16PacketClientStatus(Defaults.getEnumByName(EnumState.class, var0));
      }

      public C16(String var1) {
         super(create(var1));
      }
   }

   public static class CPacket {
      protected Packet packet;
      public String name;

      public CPacket(Packet var1) {
         this.packet = var1;
         this.name = var1.getClass().getSimpleName();
      }

      @Override
      public String toString() {
         return "CPacket(" + this.name + ")";
      }
   }

   public static class Entity {
      public boolean isLiving;
      public boolean isUser;
      public boolean isPlayer;
      private static HashMap<Integer, ScriptDefaults.Entity> cacheMap = new HashMap<>();
      public String type;
      public int entityId;
      private net.minecraft.entity.Entity entity;

      public boolean isSleeping() {
         return this.isPlayer && ((EntityPlayer)this.entity).isPlayerSleeping();
      }

      public boolean isConsuming() {
         return this.isPlayer && Defaults.isConsuming((EntityPlayer)this.entity);
      }

      public boolean isHoldingWeapon() {
         return this.isLiving && Defaults.isHoldingWeapon((EntityLivingBase)this.entity);
      }

      public ScriptDefaults.Vec3 getPosition() {
         return new ScriptDefaults.Vec3(this.entity.posX, this.entity.posY, this.entity.posZ);
      }

      public boolean isCollidedHorizontally() {
         return this.entity.isCollidedHorizontally;
      }

      public int getMaxHurtTime() {
         return !this.isLiving ? -1 : ((EntityLivingBase)this.entity).maxHurtTime;
      }

      public ScriptDefaults.ItemStack getHeldItem() {
         return !this.isLiving ? null : ScriptDefaults.ItemStack.of(((EntityLivingBase)this.entity).getHeldItem());
      }

      public float getPitch() {
         return this.entity.rotationPitch;
      }

      public double distanceToGround() {
         return Defaults.distanceToGround(this.entity);
      }

      public double getSpeed() {
         return Math.sqrt(this.entity.motionX * this.entity.motionX + this.entity.motionZ * this.entity.motionZ);
      }

      public ScriptDefaults.NetworkPlayer getNetworkPlayer() {
         return ScriptDefaults.NetworkPlayer.of(Defaults.mc.getNetHandler().getPlayerInfo(this.entity.getUniqueID()));
      }

      public void setPosition(double var1, double var3, double var5) {
         this.entity.setPosition(var1, var3, var5);
      }

      public double getBPS() {
         if (this.isLiving) {
            double var1 = this.entity.posX - this.entity.prevPosX;
            double var3 = this.entity.posZ - this.entity.prevPosZ;
            return Math.sqrt(var1 * var1 + var3 * var3) * 20.0;
         } else {
            return 0.0;
         }
      }

      public boolean onGround() {
         return this.entity.onGround;
      }

      public boolean isSneaking() {
         return this.entity.isSneaking();
      }

      public boolean isBurning() {
         return this.entity.isBurning();
      }

      public boolean isHoldingBlock() {
         return this.isLiving
            && ((EntityLivingBase)this.entity).getHeldItem() != null
            && ((EntityLivingBase)this.entity).getHeldItem().getItem() instanceof ItemBlock;
      }

      public String getFacing() {
         return this.entity.getHorizontalFacing().name();
      }

      public float getHealth() {
         return !this.isLiving ? -1.0F : ((EntityLivingBase)this.entity).getHealth();
      }

      public float getMaxHealth() {
         return !this.isLiving ? -1.0F : ((EntityLivingBase)this.entity).getMaxHealth();
      }

      public int getSwingProgress() {
         return !this.isLiving ? -1 : ((EntityLivingBase)this.entity).swingProgressInt;
      }

      public boolean isDead() {
         return this.entity.isDead || this.isLiving && ((EntityLivingBase)this.entity).deathTime > 0;
      }

      public float getAbsorption() {
         return !this.isLiving ? -1.0F : ((EntityLivingBase)this.entity).getAbsorptionAmount();
      }

      public ScriptDefaults.ItemStack getArmorInSlot(int var1) {
         return this.isPlayer && var1 >= 0 && var1 <= 3 ? ScriptDefaults.ItemStack.of(((EntityPlayer)this.entity).inventory.armorInventory[var1]) : null;
      }

      public float getEyeHeight() {
         return this.entity.getEyeHeight();
      }

      public boolean isOnEdge() {
         return Defaults.isOnEdge(this.entity);
      }

      public boolean isRiding() {
         return this.entity.isRiding();
      }

      public boolean isUsingItem() {
         return this.isPlayer && ((EntityPlayer)this.entity).isUsingItem();
      }

      protected Entity(net.minecraft.entity.Entity var1) {
         this.entity = var1;
         this.type = var1.getClass().getSimpleName();
         this.entityId = var1.getEntityId();
         if ((this.isLiving = var1 instanceof EntityLivingBase) && (this.isPlayer = var1 instanceof EntityPlayer)) {
            this.isUser = var1.getUniqueID().equals(Defaults.mc.thePlayer.getUniqueID());
         }
      }

      public int getTicksExisted() {
         return this.entity.ticksExisted;
      }

      public boolean isOnLadder() {
         return this.isLiving && ((EntityLivingBase)this.entity).isOnLadder();
      }

      public ScriptDefaults.Vec3 getBlockPosition() {
         ScriptDefaults.Vec3 var1 = this.getPosition();
         return new ScriptDefaults.Vec3(MathHelper.floor_double(var1.x), MathHelper.floor_double(var1.y + 0.5), MathHelper.floor_double(var1.z));
      }

      public boolean isInLiquid() {
         return this.isInWater() || this.isInLava();
      }

      public static ScriptDefaults.Entity protected_of(net.minecraft.entity.Entity var0) {
         return of(var0);
      }

      public List<Object[]> getPotionEffects() {
         if (!this.isLiving) {
            return null;
         }

         ArrayList var1 = new ArrayList();

         for (PotionEffect var3 : ((EntityLivingBase)this.entity).getActivePotionEffects()) {
            var1.add(new Object[]{var3.getPotionID(), var3.getEffectName(), var3.getAmplifier(), var3.getDuration()});
         }

         return var1;
      }

      public float getYaw() {
         return this.entity.rotationYaw;
      }

      public String getDisplayName() {
         return !(this.entity instanceof EntityItem)
            ? this.entity.getDisplayName().getUnformattedText()
            : ((EntityItem)this.entity).getEntityItem().getDisplayName();
      }

      public ScriptDefaults.Vec3 getLastPosition() {
         return new ScriptDefaults.Vec3(this.entity.lastTickPosX, this.entity.lastTickPosY, this.entity.lastTickPosZ);
      }

      public int getHurtTime() {
         return !this.isLiving ? -1 : ((EntityLivingBase)this.entity).hurtTime;
      }

      static net.minecraft.entity.Entity access$400(ScriptDefaults.Entity var0) {
         return var0.entity;
      }

      public boolean isInWater() {
         return this.entity.isInWater();
      }

      public boolean isCollidedVertically() {
         return this.entity.isCollidedVertically;
      }

      public float getWidth() {
         return this.entity.width;
      }

      protected static ScriptDefaults.Entity of(net.minecraft.entity.Entity var0) {
         if (var0 == null) {
            return null;
         }

         int var1 = var0.getEntityId() + System.identityHashCode(var0);
         ScriptDefaults.Entity var2 = cacheMap.get(var1);
         if (var2 == null) {
            var2 = new ScriptDefaults.Entity(var0);
            cacheMap.put(var1, var2);
         }

         return var2;
      }

      public boolean isInvisible() {
         return this.entity.isInvisible();
      }

      static HashMap access$100() {
         return cacheMap;
      }

      public void setYaw(float var1) {
         this.entity.rotationYaw = var1;
      }

      public boolean isInLava() {
         return this.entity.isInLava();
      }

      public void setPitch(float var1) {
         this.entity.rotationPitch = var1;
      }

      public String getUUID() {
         return this.entity.getUniqueID().toString();
      }

      public String getName() {
         return !(this.entity instanceof EntityItem)
            ? this.entity.getName()
            : Defaults.stripMinecraftPrefix(((EntityItem)this.entity).getEntityItem().getItem().getRegistryName());
      }

      public boolean isSprinting() {
         return this.entity.isSprinting();
      }

      public boolean isCollided() {
         return this.entity.isCollided;
      }

      public float getFallDistance() {
         return this.entity.fallDistance;
      }

      public float getHeight() {
         return this.entity.height;
      }
   }

   public static class Image {
      private static HashMap<String, BufferedImage> imageCache = new HashMap<>();
      int width;
      String url;
      boolean cached;
      BufferedImage bufferedImage;
      int height;
      int textureId = -1;

      public float[] getDimensions() {
         int var1 = new ScaledResolution(Defaults.mc).getScaleFactor();
         return new float[]{(float)this.width / var1, (float)this.height / var1};
      }

      @Override
      public String toString() {
         return "Image(" + this.height + "," + this.width + "," + this.url + ")";
      }

      public Image(String var1, boolean var2) {
         this.url = var1;
         this.cached = var2;
         BufferedImage var3 = !var2 ? null : imageCache.get(var1);
         if (var3 == null) {
            ScriptDefaults.client.async(() -> {
               BufferedImage var4 = Defaults.fetchImage(var1);
               if (var4 != null) {
                  this.bufferedImage = var4;
                  this.height = var4.getHeight();
                  this.width = var4.getWidth();
                  if (var2) {
                     imageCache.put(var1, var4);
                  }
               }
            });
         } else {
            this.bufferedImage = var3;
            this.height = var3.getHeight();
            this.width = var3.getWidth();
         }
      }

      public boolean isLoaded() {
         return this.bufferedImage != null;
      }
   }

   public static class ItemStack {
      public String displayName;
      public int stackSize;
      public int maxStackSize;
      protected net.minecraft.item.ItemStack itemStack;
      public boolean isBlock;
      public String type;
      public int maxDurability;
      public String name;
      public int durability;

      public List<String> getTooltip() {
         return this.itemStack.getTooltip(Defaults.mc.thePlayer, true);
      }

      protected static ScriptDefaults.ItemStack of(net.minecraft.item.ItemStack var0) {
         return var0 == null ? null : new ScriptDefaults.ItemStack((byte)0, var0);
      }

      @Override
      public String toString() {
         return "ItemStack(" + this.type + "," + this.name + ")";
      }

      public ItemStack(String var1) {
         this((byte)0, new net.minecraft.item.ItemStack((Item)Item.itemRegistry.getObject(new ResourceLocation("minecraft:" + var1))));
      }

      public List<Object[]> getEnchantments() {
         Map<Integer, Integer> var1 = EnchantmentHelper.getEnchantments(this.itemStack);
         if (var1.isEmpty()) {
            return null;
         }

         ArrayList<Object[]> var2 = new ArrayList<>();

         for (Entry<Integer, Integer> var4 : var1.entrySet()) {
            Enchantment var5 = Enchantment.getEnchantmentById((Integer)var4.getKey());
            String var6 = StatCollector.translateToFallback(var5.getName()).toLowerCase().replace(" ", "_");
            var2.add(new Object[]{var6, var4.getValue()});
         }

         return var2;
      }

      protected ItemStack(byte var1, net.minecraft.item.ItemStack var2) {
         if (var2 != null) {
            this.itemStack = var2;
            Item var3 = var2.getItem();
            this.type = var3.getClass().getSimpleName();
            this.name = Defaults.stripMinecraftPrefix(var3.getRegistryName());
            this.displayName = var2.getDisplayName();
            this.stackSize = var2.stackSize;
            this.maxStackSize = var2.getMaxStackSize();
            this.maxDurability = var2.getMaxDamage();
            this.durability = this.maxDurability - var2.getItemDamage();
            this.isBlock = var3 instanceof ItemBlock;
         }
      }
   }

   public static class Json {
      JsonElement json;

      @Override
      public String toString() {
         return "Json()";
      }

      public Map<String, ScriptDefaults.Json> map() {
         HashMap var1 = new HashMap();

         for (Entry var3 : ((JsonObject)this.json).entrySet()) {
            var1.put((String)var3.getKey(), new ScriptDefaults.Json((byte)0, (JsonElement)var3.getValue()));
         }

         return var1;
      }

      public List<ScriptDefaults.Json> array() {
         return this.array(null);
      }

      private Json(byte var1, JsonElement var2) {
         this.json = var2;
      }

      public Json(String var1) {
         this.json = new JsonParser().parse(var1);
      }

      public ScriptDefaults.Json object() {
         return this.object(null);
      }

      public String get(String var1) {
         return Defaults.getString((JsonObject)this.json, var1);
      }

      public boolean equals(ScriptDefaults.Json var1) {
         return var1 != null && (this.json == var1.json || this.exists() && var1.exists() && this.string().equals(var1.string()));
      }

      public String string() {
         if (!this.exists()) {
            return "";
         }

         if (!this.json.isJsonArray()) {
            try {
               return this.json.getAsString();
            } catch (UnsupportedOperationException var2) {
            }
         }

         return this.json.toString();
      }

      public boolean exists() {
         return this.json != null;
      }

      public String get(String var1, String var2) {
         String var3 = this.get(var1);
         return !var3.isEmpty() ? var3 : var2;
      }

      public ScriptDefaults.Json object(String var1) {
         return new ScriptDefaults.Json((byte)0, var1 == null ? this.json.getAsJsonObject() : ((JsonObject)this.json).getAsJsonObject(var1));
      }

      public List<ScriptDefaults.Json> array(String var1) {
         ArrayList var2 = new ArrayList();

         for (JsonElement var4 : var1 == null ? this.json.getAsJsonArray() : ((JsonObject)this.json).getAsJsonArray(var1)) {
            var2.add(new ScriptDefaults.Json((byte)0, var4));
         }

         return var2;
      }
   }

   public static class NetworkPlayer {
      private NetworkPlayerInfo playerInfo;

      public int getPing() {
         return this.playerInfo.getResponseTime();
      }

      public String getDisplayName() {
         return this.playerInfo.getGameProfile() != Defaults.mc.thePlayer.getGameProfile()
            ? ScorePlayerTeam.formatPlayerName(this.playerInfo.getPlayerTeam(), this.getName())
            : Defaults.mc.thePlayer.getDisplayName().getUnformattedText();
      }

      public String getCape() {
         return this.playerInfo.getLocationCape().getResourcePath();
      }

      protected static ScriptDefaults.NetworkPlayer of(NetworkPlayerInfo var0) {
         return var0 == null ? null : new ScriptDefaults.NetworkPlayer(var0);
      }

      public String getUUID() {
         return this.playerInfo.getGameProfile().getId().toString();
      }

      public NetworkPlayer(NetworkPlayerInfo var1) {
         this.playerInfo = var1;
      }

      public String getName() {
         return this.playerInfo.getGameProfile().getName();
      }

      public String getSkinData() {
         Property var1 = (Property)Iterables.getFirst(this.playerInfo.getGameProfile().getProperties().get("textures"), null);
         return var1 == null ? null : new String(Base64.getDecoder().decode(var1.getValue().getBytes(StandardCharsets.UTF_8)));
      }
   }

   public static class PlayerState {
      public double z;
      public double y;
      public boolean isSprinting;
      public boolean onGround;
      public float yaw;
      public boolean isSneaking;
      public double x;
      public float pitch;

      public PlayerState(double var1, double var3, double var5, float var7, float var8, boolean var9, boolean var10, boolean var11) {
         this.x = var1;
         this.y = var3;
         this.z = var5;
         this.yaw = var7;
         this.pitch = var8;
         this.onGround = var9;
         this.isSprinting = var10;
         this.isSneaking = var11;
      }

      public PlayerState(Object[] var1) {
         this.x = (Double)var1[0];
         this.y = (Double)var1[1];
         this.z = (Double)var1[2];
         this.yaw = (Float)var1[3];
         this.pitch = (Float)var1[4];
         this.onGround = (Boolean)var1[5];
         this.isSprinting = (Boolean)var1[6];
         this.isSneaking = (Boolean)var1[7];
      }

      public Object[] asArray() {
         return new Object[]{this.x, this.y, this.z, this.yaw, this.pitch, this.onGround, this.isSprinting, this.isSneaking};
      }
   }

   public static class Request {
      List<String[]> headerList;
      String url;
      int connectTimeout;
      String userAgent;
      String type;
      int readTimeout;
      String content;

      public void addHeader(String var1, String var2) {
         if (this.headerList == null) {
            this.headerList = new ArrayList<>();
         }

         this.headerList.add(new String[]{var1, var2});
      }

      public Request(String var1, String var2) {
         switch (var1 = var1.toUpperCase()) {
            default:
               var1 = "GET";
            case "GET":
            case "POST":
               this.type = var1;
               this.url = var2;
               this.userAgent = this.content = "";
               this.connectTimeout = this.readTimeout = 5000;
         }
      }

      public void setUserAgent(String var1) {
         this.userAgent = var1;
      }

      public void setConnectTimeout(int var1) {
         this.connectTimeout = var1;
      }

      public ScriptDefaults.Response fetch() {
         if (!this.url.isEmpty()) {
            HttpURLConnection var1 = null;

            try {
               URL var2 = new URL(this.url);
               var1 = (HttpURLConnection)var2.openConnection();
               var1.setRequestMethod(this.type);
               var1.setConnectTimeout(this.connectTimeout);
               var1.setReadTimeout(this.readTimeout);
               var1.setRequestProperty(
                  "User-Agen" + "t",
                  !this.userAgent.isEmpty()
                     ? this.userAgent
                     : "Mozilla/5.0 (Windows; U; Windows NT 10.4; Win64; x64; en-US) AppleWebKit/602.31 (KHTML, like Gecko) Chrome/50.0.1097.205 Safari/602.0 Edge/17.27902"
               );
               if (this.headerList != null && !this.headerList.isEmpty()) {
                  for (String[] var4 : this.headerList) {
                     var1.setRequestProperty(var4[0], var4[1]);
                  }
               }

               if (this.type.equals("POST") && !this.content.isEmpty()) {
                  var1.setDoOutput(true);
                  byte[] var30 = this.content.getBytes(StandardCharsets.UTF_8);
                  var1.setFixedLengthStreamingMode(var30.length);
                  var1.setRequestProperty("Conten" + "t-Type", "applic" + "ation/" + "json; " + "charse" + "t=UTF-" + "8");
                  var1.connect();
                  OutputStream var32 = var1.getOutputStream();

                  try {
                     var32.write(var30);
                  } catch (Throwable var23) {
                     if (var32 != null) {
                        try {
                           var32.close();
                        } catch (Throwable var20) {
                           var23.addSuppressed(var20);
                        }
                     }

                     throw var23;
                  }

                  if (var32 != null) {
                     var32.close();
                  }
               }

               String var31 = "";

               try {
                  BufferedReader var33 = new BufferedReader(new InputStreamReader(var1.getInputStream()));

                  try {
                     StringBuilder var35 = new StringBuilder();

                     String var34;
                     while ((var34 = var33.readLine()) != null) {
                        var35.append(var34);
                     }

                     var31 = var35.toString();
                  } catch (Throwable var24) {
                     try {
                        var33.close();
                     } catch (Throwable var22) {
                        var24.addSuppressed(var22);
                     }

                     throw var24;
                  }

                  var33.close();
               } catch (IOException var27) {
                  InputStream var5 = var1.getErrorStream();
                  if (var5 != null) {
                     try {
                        BufferedReader var6 = new BufferedReader(new InputStreamReader(var5));

                        try {
                           StringBuilder var8 = new StringBuilder();

                           String var7;
                           while ((var7 = var6.readLine()) != null) {
                              var8.append(var7);
                           }

                           var31 = var8.toString();
                        } catch (Throwable var25) {
                           try {
                              var6.close();
                           } catch (Throwable var21) {
                              var25.addSuppressed(var21);
                           }

                           throw var25;
                        }

                        var6.close();
                     } catch (IOException var26) {
                     }
                  }
               }

               return new ScriptDefaults.Response(var1.getResponseCode(), var31);
            } catch (IOException var28) {
            } finally {
               if (var1 != null) {
                  var1.disconnect();
               }
            }
         }

         return null;
      }

      public void setContent(String var1) {
         this.content = var1;
      }

      public void setReadTimeout(int var1) {
         this.readTimeout = var1;
      }

      @Override
      public String toString() {
         return "Request(" + this.type + "," + this.url + ")";
      }
   }

   public static class Response {
      String contents;
      int responseCode;

      public int code() {
         return this.responseCode;
      }

      public Response(int var1, String var2) {
         this.responseCode = var1;
         this.contents = var2;
      }

      public ScriptDefaults.Json json() {
         return this.contents == null ? null : new ScriptDefaults.Json(this.contents);
      }

      @Override
      public String toString() {
         return "Response(" + this.responseCode + ")";
      }

      public String string() {
         return this.contents;
      }
   }

   public static class S08 extends ScriptDefaults.SPacket {
      public float yaw;
      public ScriptDefaults.Vec3 position;
      public float pitch;

      public S08(S08PacketPlayerPosLook var1) {
         super(var1);
         this.position = new ScriptDefaults.Vec3(var1.getX(), var1.getY(), var1.getZ());
         this.yaw = var1.getYaw();
         this.pitch = var1.getPitch();
      }
   }

   public static class S12 extends ScriptDefaults.SPacket {
      public int entityId;
      public ScriptDefaults.Vec3 motion;

      public S12(S12PacketEntityVelocity var1) {
         super(var1);
         this.entityId = var1.getEntityID();
         this.motion = new ScriptDefaults.Vec3(var1.getMotionX(), var1.getMotionY(), var1.getMotionZ());
      }
   }

   public static class S23 extends ScriptDefaults.SPacket {
      public ScriptDefaults.Vec3 position;
      public ScriptDefaults.Block block;

      public S23(S23PacketBlockChange var1) {
         super(var1);
         this.position = new ScriptDefaults.Vec3(var1.getBlockPosition());
         this.block = new ScriptDefaults.Block(var1.getBlockState().getBlock());
      }
   }

   public static class S27 extends ScriptDefaults.SPacket {
      public ScriptDefaults.Vec3 motion;
      public float strength;
      public ScriptDefaults.Vec3 position;

      public S27(S27PacketExplosion var1) {
         super(var1);
         this.strength = var1.getStrength();
         this.position = new ScriptDefaults.Vec3(var1.getX(), var1.getY(), var1.getZ());
         this.motion = new ScriptDefaults.Vec3(var1.func_149149_c(), var1.func_149144_d(), var1.func_149147_e());
      }
   }

   public static class S3E extends ScriptDefaults.SPacket {
      public Collection<String> playerList;
      public int action;
      public String suffix;
      public int friendlyFlags;
      public String nametagVisibility;
      public String prefix;
      public String name;
      public int color;
      public String displayName;

      public S3E(S3EPacketTeams var1) {
         super(var1);
         this.name = var1.getName();
         this.displayName = var1.getDisplayName();
         this.prefix = var1.getPrefix();
         this.suffix = var1.getSuffix();
         this.nametagVisibility = var1.getNameTagVisibility();
         this.playerList = var1.getPlayers();
         this.action = var1.getAction();
         this.friendlyFlags = var1.getFriendlyFlags();
         this.color = var1.getColor();
      }
   }

   public static class SPacket {
      protected Packet packet;
      public String name;

      @Override
      public String toString() {
         return "SPacket(" + this.name + ")";
      }

      public SPacket(Packet var1) {
         this.packet = var1;
         this.name = var1.getClass().getSimpleName();
      }
   }

   public static class TileEntity {
      private net.minecraft.tileentity.TileEntity tileEntity;
      public String type;
      public String name;

      public ScriptDefaults.Vec3 getPosition() {
         BlockPos var1 = this.tileEntity.getPos();
         return new ScriptDefaults.Vec3(var1.getX(), var1.getY(), var1.getZ());
      }

      protected static ScriptDefaults.TileEntity of(net.minecraft.tileentity.TileEntity var0) {
         return var0 == null ? null : new ScriptDefaults.TileEntity(var0);
      }

      protected TileEntity(net.minecraft.tileentity.TileEntity var1) {
         this.tileEntity = var1;
         this.type = var1.getBlockType().getClass().getSimpleName();
         this.name = Defaults.stripMinecraftPrefix(var1.getBlockType().getRegistryName());
      }

      public Object[] getSkullData() {
         if (!(this.tileEntity instanceof TileEntitySkull)) {
            return null;
         }

         TileEntitySkull var1 = (TileEntitySkull)this.tileEntity;
         Object[] var2 = new Object[]{var1.getSkullType(), var1.getSkullRotation(), null, null, null};
         if (var1.getPlayerProfile() == null) {
            var2[2] = var2[3] = null;
         } else {
            var2[2] = var1.getPlayerProfile().getName();
            var2[3] = var1.getPlayerProfile().getId();
         }

         return var2;
      }
   }

   public static class Vec3 {
      public double z;
      public double x;
      public double y;

      public ScriptDefaults.Vec3 offset(double var1, double var3, double var5) {
         return new ScriptDefaults.Vec3(this.x + var1, this.y + var3, this.z + var5);
      }

      public ScriptDefaults.Vec3 inverse() {
         return new ScriptDefaults.Vec3(-this.x, -this.y, -this.z);
      }

      public ScriptDefaults.Vec3 translate(double var1, double var3, double var5) {
         this.x += var1;
         this.y += var3;
         this.z += var5;
         return this;
      }

      public ScriptDefaults.Vec3 ceil() {
         return new ScriptDefaults.Vec3(MathHelper.ceiling_double_int(this.x), MathHelper.ceiling_double_int(this.y), MathHelper.ceiling_double_int(this.z));
      }

      public Vec3() {
      }

      protected static BlockPos getBlockPos(ScriptDefaults.Vec3 var0) {
         return new BlockPos(var0.x, var0.y, var0.z);
      }

      public double distanceToSq(ScriptDefaults.Vec3 var1) {
         double var2 = this.x - var1.x;
         double var4 = this.y - var1.y;
         double var6 = this.z - var1.z;
         return var2 * var2 + var4 * var4 + var6 * var6;
      }

      protected Vec3(net.minecraft.util.Vec3 var1) {
         this(var1.xCoord, var1.yCoord, var1.zCoord);
      }

      protected Vec3(BlockPos var1) {
         this(var1.getX(), var1.getY(), var1.getZ());
      }

      public ScriptDefaults.Vec3 translate(ScriptDefaults.Vec3 var1) {
         return this.translate(var1.x, var1.y, var1.z);
      }

      public boolean equals(ScriptDefaults.Vec3 var1) {
         return var1 == this || var1.x == this.x && var1.y == this.y && var1.z == this.z;
      }

      protected static net.minecraft.util.Vec3 getVec3(ScriptDefaults.Vec3 var0) {
         return new net.minecraft.util.Vec3(var0.x, var0.y, var0.z);
      }

      public Vec3(double var1, double var3, double var5) {
         this.x = var1;
         this.y = var3;
         this.z = var5;
      }

      @Override
      public String toString() {
         return "Vec3(" + this.x + "," + this.y + "," + this.z + ")";
      }

      public double distanceTo(ScriptDefaults.Vec3 var1) {
         return MathHelper.sqrt_double(this.distanceToSq(var1));
      }

      public ScriptDefaults.Vec3 floor() {
         return new ScriptDefaults.Vec3(MathHelper.floor_double(this.x), MathHelper.floor_double(this.y), MathHelper.floor_double(this.z));
      }

      public ScriptDefaults.Vec3 offset(ScriptDefaults.Vec3 var1) {
         return this.offset(var1.x, var1.y, var1.z);
      }
   }

   public static class World {
      private static HashMap<net.minecraft.world.World, ScriptDefaults.World> cacheMap = new HashMap<>();
      private net.minecraft.world.World world;

      public Map<String, List<String>> getTeams() {
         Scoreboard var1 = Defaults.mc.theWorld.getScoreboard();
         if (var1 == null) {
            return null;
         }

         HashMap var2 = new HashMap();

         for (ScorePlayerTeam var4 : var1.getTeams()) {
            Collection var5 = var4.getMembershipCollection();
            var2.put(var4.getTeamName(), new ArrayList(var5));
         }

         return var2;
      }

      public String getDimension() {
         return Defaults.mc.theWorld.provider.getDimensionName();
      }

      public World(net.minecraft.world.World var1) {
         this.world = var1;
      }

      public List<ScriptDefaults.TileEntity> getTileEntities() {
         ArrayList var1 = new ArrayList();

         for (net.minecraft.tileentity.TileEntity var3 : this.world.loadedTileEntityList) {
            var1.add(ScriptDefaults.TileEntity.of(var3));
         }

         return var1;
      }

      public ScriptDefaults.Entity getEntityById(int var1) {
         return ScriptDefaults.Entity.of(this.world.getEntityByID(var1));
      }

      public List<String> getScoreboard() {
         return Defaults.getSidebarLines();
      }

      public ScriptDefaults.Block getBlockAt(int var1, int var2, int var3) {
         return new ScriptDefaults.Block(var1, var2, var3);
      }

      protected static ScriptDefaults.World of(net.minecraft.world.World var0) {
         if (var0 == null) {
            return null;
         }

         ScriptDefaults.World var1 = cacheMap.get(var0);
         if (var1 == null) {
            cacheMap.clear();
            var1 = new ScriptDefaults.World(var0);
            cacheMap.put(var0, var1);
         }

         return var1;
      }

      public List<ScriptDefaults.Entity> getPlayerEntities() {
         ArrayList var1 = new ArrayList();

         for (EntityPlayer var3 : this.world.playerEntities) {
            var1.add(ScriptDefaults.Entity.of(var3));
         }

         return var1;
      }

      public ScriptDefaults.Block getBlockAt(ScriptDefaults.Vec3 var1) {
         return this.getBlockAt(MathHelper.floor_double(var1.x), MathHelper.floor_double(var1.y), MathHelper.floor_double(var1.z));
      }

      public List<ScriptDefaults.NetworkPlayer> getNetworkPlayers() {
         ArrayList<ScriptDefaults.NetworkPlayer> var1 = new ArrayList<>();
         ArrayList<NetworkPlayerInfo> var2 = new ArrayList<NetworkPlayerInfo>(Defaults.mc.getNetHandler().getPlayerInfoMap());
         Defaults.deduplicateList(var2);

         for (NetworkPlayerInfo var4 : var2) {
            var1.add(ScriptDefaults.NetworkPlayer.of(var4));
         }

         return var1;
      }

      static HashMap access$200() {
         return cacheMap;
      }

      public List<ScriptDefaults.Entity> getEntities() {
         ArrayList var1 = new ArrayList();

         for (net.minecraft.entity.Entity var3 : this.world.loadedEntityList) {
            var1.add(ScriptDefaults.Entity.of(var3));
         }

         return var1;
      }
   }

   public static class bridge {
      private static Map<String, Object> dataMap = new HashMap<>();

      public static Object remove(String var0) {
         return dataMap.remove(var0);
      }

      public static boolean has(String var0) {
         return dataMap.containsKey(var0);
      }

      public static void add(String var0) {
         add(var0, null);
      }

      public static void clear() {
         dataMap.clear();
      }

      public static void add(String var0, Object var1) {
         dataMap.put(var0, var1);
      }

      public static Object get(String var0) {
         return dataMap.get(var0);
      }
   }

   public static class client {
      public static Object[] raycastEntity(double var0, float var2, float var3) {
         net.minecraft.entity.Entity var4 = null;
         MovingObjectPosition var5 = Defaults.mc.thePlayer.rayTrace(var0, 1.0F);
         net.minecraft.util.Vec3 var6 = Defaults.mc.thePlayer.getPositionEyes(1.0F);
         net.minecraft.util.Vec3 var7 = Defaults.getVec3FromAngles(var2, var3);
         net.minecraft.util.Vec3 var8 = var6.addVector(var7.xCoord * var0, var7.yCoord * var0, var7.zCoord * var0);
         net.minecraft.util.Vec3 var9 = null;
         List var10 = Defaults.mc
            .theWorld
            .getEntitiesWithinAABBExcludingEntity(
               Defaults.mc.getRenderViewEntity(),
               Defaults.mc
                  .getRenderViewEntity()
                  .getEntityBoundingBox()
                  .addCoord(var7.xCoord * var0, var7.yCoord * var0, var7.zCoord * var0)
                  .expand(1.0, 1.0, 1.0)
            );
         double var11 = var0;

         for (int var13 = 0; var13 < var10.size(); var13++) {
            net.minecraft.entity.Entity var14 = (net.minecraft.entity.Entity)var10.get(var13);
            if (var14 instanceof EntityLivingBase && var14.canBeCollidedWith() && ((EntityLivingBase)var14).deathTime == 0) {
               float var15 = var14.getCollisionBorderSize();
               AxisAlignedBB var16 = var14.getEntityBoundingBox().expand(var15, var15, var15);
               MovingObjectPosition var17 = var16.calculateIntercept(var6, var8);
               if (!var16.isVecInside(var6)) {
                  if (var17 != null) {
                     double var18 = var6.distanceTo(var17.hitVec);
                     if (var18 < var11 || var11 == 0.0) {
                        if (var14 != Defaults.mc.getRenderViewEntity().ridingEntity || var14.canRiderInteract()) {
                           var4 = var14;
                           var9 = var17.hitVec;
                           var11 = var18;
                        } else if (var11 == 0.0) {
                           var4 = var14;
                           var9 = var17.hitVec;
                        }
                     }
                  }
               } else if (0.0 < var11 || var11 == 0.0) {
                  var4 = var14;
                  var9 = var17 == null ? var6 : var17.hitVec;
                  var11 = 0.0;
               }
            }
         }

         if (var4 == null || !(var11 < var0) && var5 != null) {
            return null;
         }

         var5 = new MovingObjectPosition(var4, var9);
         ScriptDefaults.Vec3 var21 = new ScriptDefaults.Vec3(var5.hitVec.xCoord - var4.posX, var5.hitVec.yCoord - var4.posY, var5.hitVec.zCoord - var4.posZ);
         return new Object[]{new ScriptDefaults.Entity(var5.entityHit), var21, var6.squareDistanceTo(var5.hitVec)};
      }

      public static void setSneak(boolean var0) {
         Defaults.mc.thePlayer.movementInput.sneak = var0;
      }

      public static void setFlying(boolean var0) {
         Defaults.mc.thePlayer.capabilities.isFlying = var0;
      }

      public static void print(Object var0) {
         Defaults.sendMessageNoPrefix(var0);
      }

      public static String getScreen() {
         return Defaults.getScreen();
      }

      public static void swing() {
         Defaults.mc.thePlayer.swingItem();
      }

      public static float[] getRotationsToBlock(ScriptDefaults.Vec3 var0, String var1) {
         return Defaults.getRotationsToBlock(ScriptDefaults.Vec3.getBlockPos(var0), Defaults.getEnumByName(EnumFacing.class, var1));
      }

      public static void addFriend(String var0) {
         Defaults.addFriend(var0);
      }

      public static boolean allowFlying() {
         return Defaults.mc.thePlayer.capabilities.allowFlying;
      }

      public static void ping() {
         Defaults.ping();
      }

      public static float getStrafe() {
         return Defaults.mc.thePlayer.movementInput.moveStrafe;
      }

      public static int getFPS() {
         return Minecraft.getDebugFPS();
      }

      public static boolean isEnemy(String var0) {
         return Defaults.isEnemy(var0);
      }

      public static boolean isSingleplayer() {
         return Defaults.mc.isSingleplayer();
      }

      public static float[] getRotationsToEntity(ScriptDefaults.Entity var0) {
         return Defaults.getRotationsToEntity(ScriptDefaults.Entity.access$400(var0));
      }

      public static int[] getDisplaySize() {
         ScaledResolution var0 = new ScaledResolution(Defaults.mc);
         return new int[]{var0.getScaledWidth(), var0.getScaledHeight(), var0.getScaleFactor()};
      }

      public static boolean isFriend(String var0) {
         return Defaults.isFriend(var0);
      }

      public static void removeEnemy(String var0) {
         Defaults.removeEnemy(var0);
      }

      public static void setJump(boolean var0) {
         Defaults.mc.thePlayer.movementInput.jump = var0;
      }

      public static float getForward() {
         return Defaults.mc.thePlayer.movementInput.moveForward;
      }

      public static void playSound(String var0, float var1, float var2) {
         Defaults.mc.thePlayer.playSound(var0, var1, var2);
      }

      public static void setStrafe(float var0) {
         Defaults.mc.thePlayer.movementInput.moveStrafe = var0;
      }

      public static void setForward(float var0) {
         Defaults.mc.thePlayer.movementInput.moveForward = var0;
      }

      public static int getUID() {
         return Defaults.getUID();
      }

      public static ScriptDefaults.Entity getPlayer() {
         return ScriptDefaults.Entity.of(Defaults.mc.thePlayer);
      }

      public static boolean isFlying() {
         return Defaults.mc.thePlayer.capabilities.isFlying;
      }

      public static void setTimer(double var0) {
         Defaults.setTimer(var0);
      }

      public static void setRenderArmPitch(float var0) {
         Defaults.mc.thePlayer.renderArmPitch = Defaults.mc.thePlayer.prevRenderArmPitch = var0;
      }

      public static Object[] raycastEntity(double var0) {
         return raycastEntity(var0, Defaults.mc.thePlayer.rotationYaw, Defaults.mc.thePlayer.rotationPitch);
      }

      public static boolean allowEditing() {
         return Defaults.mc.thePlayer.capabilities.allowEdit;
      }

      public static void async(Runnable var0) {
         if (ScriptDefaults.access$300() == null) {
            ScriptDefaults.access$302(Executors.newCachedThreadPool());
         }

         ScriptDefaults.access$300().execute(var0);
      }

      public static void dropItem(boolean var0) {
         Defaults.mc.thePlayer.dropOneItem(var0);
      }

      public static Object[] raycastBlock(double var0, float var2, float var3) {
         net.minecraft.util.Vec3 var4 = Defaults.mc.thePlayer.getPositionEyes(1.0F);
         net.minecraft.util.Vec3 var5 = Defaults.getVec3FromAngles(var2, var3);
         net.minecraft.util.Vec3 var6 = var4.addVector(var5.xCoord * var0, var5.yCoord * var0, var5.zCoord * var0);
         MovingObjectPosition var7 = Defaults.mc.theWorld.rayTraceBlocks(var4, var6, false, false, false);
         if (var7 != null && var7.typeOfHit == MovingObjectType.BLOCK) {
            ScriptDefaults.Vec3 var8 = new ScriptDefaults.Vec3(var7.getBlockPos());
            ScriptDefaults.Vec3 var9 = new ScriptDefaults.Vec3(var7.hitVec.xCoord - var8.x, var7.hitVec.yCoord - var8.y, var7.hitVec.zCoord - var8.z);
            return new Object[]{var8, var9, var7.sideHit.name()};
         } else {
            return null;
         }
      }

      public static String getDirection() {
         return Defaults.getDirection();
      }

      public static boolean isMoving() {
         return getForward() != 0.0F || getStrafe() != 0.0F;
      }

      public static float getRenderArmPitch() {
         return Defaults.mc.thePlayer.renderArmPitch;
      }

      public static void closeScreen() {
         String var0 = getScreen();
         if (!var0.contains("GuiRaven")) {
            Defaults.mc.thePlayer.closeScreen();
         } else {
            Defaults.mc.displayGuiScreen(null);
         }
      }

      public static String getUser() {
         return Defaults.getUser();
      }

      public static void chat(String var0) {
         if (Defaults.canSendChatMessage()) {
            Defaults.mc.thePlayer.sendChatMessage(var0);
         }
      }

      public static ScriptDefaults.Vec3 getMotion() {
         return new ScriptDefaults.Vec3(Defaults.mc.thePlayer.motionX, Defaults.mc.thePlayer.motionY, Defaults.mc.thePlayer.motionZ);
      }

      public static void sendPacket(ScriptDefaults.CPacket var0) {
         Defaults.sendPacket(var0.packet);
      }

      public static void removePotionEffect(int var0) {
         Defaults.mc.thePlayer.removePotionEffect(var0);
      }

      public static void setMotion(double var0, double var2, double var4) {
         Defaults.mc.thePlayer.motionX = var0;
         Defaults.mc.thePlayer.motionY = var2;
         Defaults.mc.thePlayer.motionZ = var4;
      }

      public static boolean isDiagonal() {
         return Defaults.isDiagonal();
      }

      public static boolean placeBlock(ScriptDefaults.Vec3 var0, String var1, ScriptDefaults.Vec3 var2) {
         return Defaults.mc
            .playerController
            .onPlayerRightClick(
               Defaults.mc.thePlayer,
               Defaults.mc.theWorld,
               Defaults.mc.thePlayer.getHeldItem(),
               ScriptDefaults.Vec3.getBlockPos(var0),
               Defaults.getEnumByName(EnumFacing.class, var1),
               ScriptDefaults.Vec3.getVec3(var2)
            );
      }

      public static void attack(ScriptDefaults.Entity var0) {
         Defaults.attack(ScriptDefaults.Entity.access$400(var0));
      }

      public static float[] getRotationsToBlock(ScriptDefaults.Vec3 var0) {
         return getRotationsToBlock(var0, null);
      }

      public static void setSpeed(double var0) {
         Defaults.setSpeed(var0);
      }

      public static void addEnemy(String var0) {
         Defaults.addEnemy(var0);
      }

      public static void setSprinting(boolean var0) {
         Defaults.mc.thePlayer.setSprinting(var0);
      }

      public static void removeFriend(String var0) {
         Defaults.removeFriend(var0);
      }

      public static String getServerIP() {
         return !isSingleplayer() && Defaults.mc.getCurrentServerData() != null ? Defaults.mc.getCurrentServerData().serverIP : "";
      }

      public static boolean isSneak() {
         return Defaults.mc.thePlayer.movementInput.sneak;
      }

      public static void setSpeedForward(double var0) {
         Defaults.setSpeedForward(var0);
      }

      public static float[] getRotations(ScriptDefaults.Vec3 var0) {
         return Defaults.getRotationsToPos(var0.x, var0.y, var0.z);
      }

      public static boolean isFacingDiagonal() {
         return Defaults.isFacingDiagonal();
      }

      public static void jump() {
         Defaults.mc.thePlayer.jump();
      }

      public static long getTotalMemory() {
         return Runtime.getRuntime().totalMemory();
      }

      public static void sleep(long var0) {
         try {
            Thread.sleep(var0);
         } catch (InterruptedException var3) {
         }
      }

      public static Object[] raycastBlock(double var0) {
         return raycastBlock(var0, Defaults.mc.thePlayer.rotationYaw, Defaults.mc.thePlayer.rotationPitch);
      }

      public static boolean isCreative() {
         return Defaults.mc.thePlayer.capabilities.isCreativeMode;
      }

      public static long getFreeMemory() {
         return Runtime.getRuntime().freeMemory();
      }

      public static long time() {
         return System.currentTimeMillis();
      }

      public static boolean isJump() {
         return Defaults.mc.thePlayer.movementInput.jump;
      }

      public static ScriptDefaults.World getWorld() {
         return ScriptDefaults.World.of(Defaults.mc.theWorld);
      }

      public static void sendPacketNoEvent(ScriptDefaults.CPacket var0) {
         Defaults.sendPacketNoEvent(var0.packet);
      }

      public static void log(Object var0) {
         Defaults.log(var0);
      }
   }

   public static class config {
      private static String CONFIG_DIR = Defaults.mc.mcDataDir + File.separator + "keystrokes" + File.separator + "script_config.txt";

      private static void ensureConfigFileExists() throws IOException {
         Path var0 = Paths.get(CONFIG_DIR);
         if (Files.notExists(var0)) {
            Files.createDirectories(var0.getParent());
            Files.createFile(var0);
         }
      }

      public static String get(String var0) {
         try {
            ensureConfigFileExists();
            Path var1 = new File(CONFIG_DIR).toPath();

            for (String var4 : Files.readAllLines(var1)) {
               if (var4.startsWith(var0 + ": ")) {
                  return var4.substring((var0 + ": ").length());
               }
            }
         } catch (IOException var5) {
         }

         return null;
      }

      public static boolean set(String var0, String var1) {
         var0 = var0.replace(":", "");
         String var2 = var0 + ": " + var1;

         try {
            ensureConfigFileExists();
            Path var3 = new File(CONFIG_DIR).toPath();
            ArrayList var4 = new ArrayList<>(Files.readAllLines(var3));
            boolean var5 = false;

            for (int var6 = 0; var6 < var4.size(); var6++) {
               String var7 = (String)var4.get(var6);
               if (var7.startsWith(var0 + ": ")) {
                  var4.set(var6, var2);
                  var5 = true;
                  break;
               }
            }

            if (!var5) {
               var4.add(var2);
            }

            Files.write(var3, var4);
            return true;
         } catch (IOException var8) {
            return false;
         }
      }
   }

   public static class gl {
      public static void enable(int var0) {
         GL11.glEnable(var0);
      }

      public static void scissor(boolean var0) {
         if (!var0) {
            GL11.glDisable(3089);
         } else {
            GL11.glEnable(3089);
         }
      }

      public static void color(int var0, int var1, int var2, int var3) {
         GlStateManager.color(var0 / 255.0F, var1 / 255.0F, var2 / 255.0F, var3 / 255.0F);
      }

      public static void translate(double var0, double var2, double var4) {
         GlStateManager.translate(var0, var2, var4);
      }

      public static void scale(double var0, double var2, double var4) {
         GlStateManager.scale(var0, var2, var4);
      }

      public static void cull(boolean var0) {
         if (!var0) {
            GlStateManager.disableCull();
         } else {
            GlStateManager.enableCull();
         }
      }

      public static void lighting(boolean var0) {
         if (!var0) {
            GlStateManager.disableLighting();
         } else {
            GlStateManager.enableLighting();
         }
      }

      public static void normal(float var0, float var1, float var2) {
         GL11.glNormal3f(var0, var1, var2);
      }

      public static void end() {
         GL11.glEnd();
      }

      public static void color(double var0, double var2, double var4, double var6) {
         GlStateManager.color((float)var0, (float)var2, (float)var4, (float)var6);
      }

      public static void lineWidth(double var0) {
         GL11.glLineWidth((float)var0);
      }

      public static void depth(boolean var0) {
         if (!var0) {
            GlStateManager.disableDepth();
         } else {
            GlStateManager.enableDepth();
         }
      }

      public static void translate(float var0, float var1, float var2) {
         GlStateManager.translate(var0, var1, var2);
      }

      public static void texture2d(boolean var0) {
         if (!var0) {
            GlStateManager.disableTexture2D();
         } else {
            GlStateManager.enableTexture2D();
         }
      }

      public static void rotate(float var0, float var1, float var2, float var3) {
         GlStateManager.rotate(var0, var1, var2, var3);
      }

      public static void disableItemLighting() {
         RenderHelper.disableStandardItemLighting();
      }

      public static void vertex3(float var0, float var1, float var2) {
         GL11.glVertex3f(var0, var1, var2);
      }

      public static void alpha(boolean var0) {
         if (!var0) {
            GlStateManager.disableAlpha();
         } else {
            GlStateManager.enableAlpha();
         }
      }

      public static void disable(int var0) {
         GL11.glDisable(var0);
      }

      public static void scissor(int var0, int var1, int var2, int var3) {
         GL11.glScissor(var0, var1, var2, var3);
      }

      public static void enableItemLighting(boolean var0) {
         if (!var0) {
            RenderHelper.enableStandardItemLighting();
         } else {
            RenderHelper.enableGUIStandardItemLighting();
         }
      }

      public static void normal(double var0, double var2, double var4) {
         GL11.glNormal3d(var0, var2, var4);
      }

      public static void scale(float var0, float var1, float var2) {
         GlStateManager.scale(var0, var1, var2);
      }

      public static void rotate(double var0, double var2, double var4, double var6) {
         GlStateManager.rotate((float)var0, (float)var2, (float)var4, (float)var6);
      }

      public static void pop() {
         GlStateManager.popMatrix();
      }

      public static void blend(boolean var0) {
         if (!var0) {
            GlStateManager.disableBlend();
         } else {
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
         }
      }

      public static void depthMask(boolean var0) {
         GlStateManager.depthMask(var0);
      }

      public static void vertex2(double var0, double var2) {
         GL11.glVertex2d(var0, var2);
      }

      public static void vertex3(double var0, double var2, double var4) {
         GL11.glVertex3d(var0, var2, var4);
      }

      public static void vertex2(float var0, float var1) {
         GL11.glVertex2f(var0, var1);
      }

      public static void push() {
         GlStateManager.pushMatrix();
      }

      public static void lineSmooth(boolean var0) {
         if (!var0) {
            disable(2848);
         } else {
            enable(2848);
         }
      }

      public static void begin(int var0) {
         GL11.glBegin(var0);
      }

      public static void lineWidth(float var0) {
         GL11.glLineWidth(var0);
      }

      public static void color(float var0, float var1, float var2, float var3) {
         GlStateManager.color(var0, var1, var2, var3);
      }
   }

   public static class inventory {
      public static ScriptDefaults.ItemStack getStackInChestSlot(int var0) {
         return Defaults.mc.thePlayer.openContainer instanceof ContainerChest
            ? ScriptDefaults.ItemStack.of(((ContainerChest)Defaults.mc.thePlayer.openContainer).getLowerChestInventory().getStackInSlot(var0))
            : null;
      }

      public static void open() {
         int var0 = Defaults.mc.gameSettings.keyBindInventory.getKeyCode();
         int var1 = var0;
         if (var0 == 0) {
            var1 = var0;
            var0 = 13;
            Defaults.mc.gameSettings.keyBindInventory.setKeyCode(13);
            KeyBinding.resetKeyBindingArrayAndHash();
         }

         KeyBinding.setKeyBindState(var0, true);
         KeyBinding.onTick(var0);
         KeyBinding.setKeyBindState(var0, false);
         if (var1 != var0) {
            Defaults.mc.gameSettings.keyBindInventory.setKeyCode(var1);
            KeyBinding.resetKeyBindingArrayAndHash();
         }
      }

      public static List<String> getBookContents() {
         return Defaults.getBookContents();
      }

      public static void setSlot(int var0) {
         Defaults.mc.thePlayer.inventory.currentItem = var0;
      }

      public static String getContainer() {
         return Defaults.mc.thePlayer.openContainer == null ? "" : Defaults.mc.thePlayer.openContainer.getClass().getSimpleName();
      }

      public static ScriptDefaults.ItemStack getStackInSlot(int var0) {
         return ScriptDefaults.ItemStack.of(Defaults.mc.thePlayer.inventory.getStackInSlot(var0));
      }

      public static String getChest() {
         return Defaults.mc.thePlayer.openContainer instanceof ContainerChest
            ? ((ContainerChest)Defaults.mc.thePlayer.openContainer).getLowerChestInventory().getName()
            : "";
      }

      public static void click(int var0, int var1, int var2) {
         Defaults.guiClick(var0, var1, var2);
      }

      public static int getSlot() {
         return Defaults.mc.thePlayer.inventory.currentItem;
      }

      public static int getChestSize() {
         return Defaults.mc.thePlayer.openContainer instanceof ContainerChest
            ? ((ContainerChest)Defaults.mc.thePlayer.openContainer).getLowerChestInventory().getSizeInventory()
            : 0;
      }

      public static int getSize() {
         return Defaults.mc.thePlayer.inventory.getSizeInventory();
      }
   }

   public static class keybinds {
      private static HashMap<String, KeyBinding> keyMap = new HashMap<>();

      public static void setPressed(String var0, boolean var1) {
         KeyBinding var2 = keyMap.get(var0);
         if (var2 != null) {
            KeyBinding.setKeyBindState(var2.getKeyCode(), var1);
            if (var1) {
               KeyBinding.onTick(var2.getKeyCode());
            }
         }
      }

      static HashMap access$000() {
         return keyMap;
      }

      public static boolean isKeyDown(int var0) {
         return Keyboard.isKeyDown(var0);
      }

      public static void leftClick() {
         Defaults.leftClick();
      }

      public static boolean isPressed(String var0) {
         KeyBinding var1 = keyMap.get(var0);
         return var1 != null ? var1.isKeyDown() : false;
      }

      public static int[] getMousePosition() {
         return new int[]{Mouse.getX(), Mouse.getY()};
      }

      public static void rightClick() {
         Defaults.rightClick();
      }

      public static boolean isMouseDown(int var0) {
         return Mouse.isButtonDown(var0);
      }

      public static int getKeycode(String var0) {
         KeyBinding var1 = keyMap.get(var0);
         return var1 != null ? var1.getKeyCode() : -1;
      }
   }

   public static class modules {
      public static void registerDescription(String var0) {
         Defaults.registerDescription(var0);
      }

      public static boolean getButton(String var0, String var1) {
         return Defaults.getButton(var0, var1);
      }

      public static void registerButton(String var0, boolean var1) {
         Defaults.registerButton(var0, var1);
      }

      public static Map<String, List<String>> getCategories() {
         return Defaults.getCategories();
      }

      public static void registerSlider(String var0, String var1, double var2, double var4, double var6, double var8) {
         Defaults.registerSlider(var0, var1, var2, var4, var6, var8);
      }

      public static ScriptDefaults.Entity getKillAuraTarget() {
         return ScriptDefaults.Entity.of(Defaults.getKillAuraTarget());
      }

      public static ScriptDefaults.Vec3 getBedAuraPosition() {
         BlockPos var0 = Defaults.getBedAuraPosition();
         return var0 == null ? null : new ScriptDefaults.Vec3(var0);
      }

      public static void setButton(String var0, String var1, boolean var2) {
         Defaults.setButton(var0, var1, var2);
      }

      public static void enable(String var0) {
         Defaults.enable(var0);
      }

      public static void setSlider(String var0, String var1, double var2) {
         Defaults.setSlider(var0, var1, var2);
      }

      public static boolean isEnabled(String var0) {
         return Defaults.isEnabled(var0);
      }

      public static float[] getBedAuraProgress() {
         return Defaults.getBedAuraProgress();
      }

      public static Map<String, Object> getSettings(String var0) {
         return Defaults.getSettings(var0);
      }

      public static void registerSlider(String var0, String var1, int var2, String[] var3) {
         Defaults.registerSlider(var0, var1, var2, var3);
      }

      public static boolean isHidden(String var0) {
         return Defaults.isHidden(var0);
      }

      public static double getSlider(String var0, String var1) {
         return Defaults.getSlider(var0, var1);
      }

      public static void disable(String var0) {
         Defaults.disable(var0);
      }
   }

   public static class render {
      private static final FloatBuffer OBJECTCOORDS = GLAllocation.createDirectFloatBuffer(3);
      private static final Frustum FRUSTUM = new Frustum();
      private static final IntBuffer VIEWPORT = GLAllocation.createDirectIntBuffer(16);
      private static final FloatBuffer MODELVIEW = GLAllocation.createDirectFloatBuffer(16);
      private static final FloatBuffer PROJECTION = GLAllocation.createDirectFloatBuffer(16);

      public static void rect(float var0, float var1, float var2, float var3, int var4) {
         if (var0 < var2) {
            float var5 = var0;
            var0 = var2;
            var2 = var5;
         }

         if (var1 < var3) {
            float var11 = var1;
            var1 = var3;
            var3 = var11;
         }

         float var12 = (var4 >> 24 & 0xFF) / 255.0F;
         float var6 = (var4 >> 16 & 0xFF) / 255.0F;
         float var7 = (var4 >> 8 & 0xFF) / 255.0F;
         float var8 = (var4 & 0xFF) / 255.0F;
         Tessellator var9 = Tessellator.getInstance();
         WorldRenderer var10 = var9.getWorldRenderer();
         GL11.glPushMatrix();
         GlStateManager.enableBlend();
         GlStateManager.disableTexture2D();
         GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
         GlStateManager.color(var6, var7, var8, var12);
         var10.begin(7, DefaultVertexFormats.POSITION);
         var10.pos(var0, var3, 0.0).endVertex();
         var10.pos(var2, var3, 0.0).endVertex();
         var10.pos(var2, var1, 0.0).endVertex();
         var10.pos(var0, var1, 0.0).endVertex();
         var9.draw();
         GlStateManager.enableTexture2D();
         GlStateManager.disableBlend();
         GL11.glPopMatrix();
      }

      public static void line3D(ScriptDefaults.Vec3 var0, ScriptDefaults.Vec3 var1, float var2, int var3) {
         line3D(var0.x, var0.y, var0.z, var1.x, var1.y, var1.z, var2, var3);
      }

      public static void entityGui(ScriptDefaults.Entity var0, int var1, int var2, float var3, float var4, int var5) {
         if (var0.isLiving) {
            GL11.glPushMatrix();
            GuiInventory.drawEntityOnScreen(var1, var2, var5, var3, var4, (EntityLivingBase)ScriptDefaults.Entity.access$400(var0));
            GL11.glPopMatrix();
         }
      }

      public static void line2D(double var0, double var2, double var4, double var6, float var8, int var9) {
         float var10 = (var9 >> 24 & 0xFF) / 255.0F;
         float var11 = (var9 >> 16 & 0xFF) / 255.0F;
         float var12 = (var9 >> 8 & 0xFF) / 255.0F;
         float var13 = (var9 & 0xFF) / 255.0F;
         GL11.glPushMatrix();
         GL11.glEnable(3042);
         GL11.glEnable(2848);
         GL11.glDisable(2929);
         GL11.glDisable(3553);
         GL11.glBlendFunc(770, 771);
         GL11.glLineWidth(var8);
         GlStateManager.color(var11, var12, var13, var10);
         GL11.glBegin(2);
         GL11.glVertex2d(var0, var2);
         GL11.glVertex2d(var4, var6);
         GL11.glEnd();
         GL11.glEnable(3553);
         GL11.glEnable(2929);
         GL11.glDisable(2848);
         GL11.glDisable(3042);
         GL11.glPopMatrix();
      }

      public static void image(ScriptDefaults.Image var0, float var1, float var2, float var3, float var4) {
         if (var0 != null && var0.isLoaded()) {
            if (var0.textureId == -1) {
               DynamicTexture var5 = new DynamicTexture(var0.bufferedImage);
               GL11.glTexParameteri(3553, 10240, 9728);
               var5.updateDynamicTexture();
               var0.textureId = var5.getGlTextureId();
            }

            GlStateManager.pushMatrix();
            GlStateManager.enableTexture2D();
            GlStateManager.bindTexture(var0.textureId);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glTexParameteri(3553, 10240, 9728);
            Tessellator var7 = Tessellator.getInstance();
            WorldRenderer var6 = var7.getWorldRenderer();
            var6.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
            var6.pos(var1, var2 + var4, 0.0).tex(0.0, 1.0).color(255, 255, 255, 255).endVertex();
            var6.pos(var1 + var3, var2 + var4, 0.0).tex(1.0, 1.0).color(255, 255, 255, 255).endVertex();
            var6.pos(var1 + var3, var2, 0.0).tex(1.0, 0.0).color(255, 255, 255, 255).endVertex();
            var6.pos(var1, var2, 0.0).tex(0.0, 0.0).color(255, 255, 255, 255).endVertex();
            var7.draw();
            GlStateManager.popMatrix();
         }
      }

      public static int getFontWidth(String var0) {
         return Defaults.mc.fontRendererObj.getStringWidth(var0);
      }

      public static void line3D(double var0, double var2, double var4, double var6, double var8, double var10, float var12, int var13) {
         var6 -= Defaults.mc.getRenderManager().viewerPosX;
         var8 -= Defaults.mc.getRenderManager().viewerPosY;
         var10 -= Defaults.mc.getRenderManager().viewerPosZ;
         float var14 = (var13 >> 24 & 0xFF) / 255.0F;
         float var15 = (var13 >> 16 & 0xFF) / 255.0F;
         float var16 = (var13 >> 8 & 0xFF) / 255.0F;
         float var17 = (var13 & 0xFF) / 255.0F;
         GL11.glPushMatrix();
         GL11.glEnable(3042);
         GL11.glEnable(2848);
         GL11.glDisable(2929);
         GL11.glDisable(3553);
         GL11.glBlendFunc(770, 771);
         GL11.glLineWidth(var12);
         GlStateManager.color(var15, var16, var17, var14);
         GL11.glBegin(2);
         GL11.glVertex3d(var0 - Defaults.mc.thePlayer.posX, var2 - Defaults.mc.thePlayer.posY, var4 - Defaults.mc.thePlayer.posZ);
         GL11.glVertex3d(var6, var8, var10);
         GL11.glEnd();
         GL11.glEnable(3553);
         GL11.glEnable(2929);
         GL11.glDisable(2848);
         GL11.glDisable(3042);
         GL11.glPopMatrix();
      }

      public static void entity(ScriptDefaults.Entity var0, int var1, float var2, boolean var3, boolean var4) {
         net.minecraft.entity.Entity var5 = ScriptDefaults.Entity.access$400(var0);
         double var6 = var5.lastTickPosX + (var5.posX - var5.lastTickPosX) * var2 - Defaults.mc.getRenderManager().viewerPosX;
         double var8 = var5.lastTickPosY + (var5.posY - var5.lastTickPosY) * var2 - Defaults.mc.getRenderManager().viewerPosY;
         double var10 = var5.lastTickPosZ + (var5.posZ - var5.lastTickPosZ) * var2 - Defaults.mc.getRenderManager().viewerPosZ;
         AxisAlignedBB var12 = var5.getEntityBoundingBox().expand(0.1, 0.1, 0.1);
         AxisAlignedBB var13 = new AxisAlignedBB(
            var12.minX - var5.posX + var6,
            var12.minY - var5.posY + var8,
            var12.minZ - var5.posZ + var10,
            var12.maxX - var5.posX + var6,
            var12.maxY - var5.posY + var8,
            var12.maxZ - var5.posZ + var10
         );
         GL11.glPushMatrix();
         GL11.glBlendFunc(770, 771);
         GL11.glEnable(3042);
         GL11.glDisable(3553);
         GL11.glDisable(2929);
         GL11.glDepthMask(false);
         GL11.glLineWidth(2.0F);
         float var14 = (var1 >> 24 & 0xFF) / 255.0F;
         float var15 = (var1 >> 16 & 0xFF) / 255.0F;
         float var16 = (var1 >> 8 & 0xFF) / 255.0F;
         float var17 = (var1 & 0xFF) / 255.0F;
         GL11.glColor4f(var15, var16, var17, var14);
         if (var3) {
            RenderGlobal.drawSelectionBoundingBox(var13);
         }

         if (var4) {
            Defaults.drawBoundingBox(var13, var15, var16, var17);
         }

         GL11.glEnable(3553);
         GL11.glEnable(2929);
         GL11.glDepthMask(true);
         GL11.glDisable(3042);
         GL11.glPopMatrix();
      }

      public static ScriptDefaults.Vec3 getPosition() {
         return new ScriptDefaults.Vec3(
            Defaults.mc.getRenderManager().viewerPosX, Defaults.mc.getRenderManager().viewerPosY, Defaults.mc.getRenderManager().viewerPosZ
         );
      }

      public static boolean isInView(ScriptDefaults.Entity var0) {
         return isInViewFrustum(ScriptDefaults.Entity.access$400(var0).getEntityBoundingBox());
      }

      public static int getFontHeight() {
         return Defaults.mc.fontRendererObj.FONT_HEIGHT;
      }

      public static void block(int var0, int var1, int var2, int var3, boolean var4, boolean var5) {
         Defaults.renderBlock(var0, var1, var2, var3, var4, var5);
      }

      public static void tracer(ScriptDefaults.Entity var0, float var1, int var2, float var3) {
         net.minecraft.entity.Entity var4 = ScriptDefaults.Entity.access$400(var0);
         double var5 = var4.lastTickPosX + (var4.posX - var4.lastTickPosX) * var3;
         double var7 = var4.getEyeHeight() - 0.4 + var4.lastTickPosY + (var4.posY - var4.lastTickPosY) * var3;
         double var9 = var4.lastTickPosZ + (var4.posZ - var4.lastTickPosZ) * var3;
         line3D(
            Defaults.mc.thePlayer.posX,
            Defaults.mc.thePlayer.posY + Defaults.mc.thePlayer.getEyeHeight(),
            Defaults.mc.thePlayer.posZ,
            var5,
            var7,
            var9,
            var1,
            var2
         );
      }

      public static void block(ScriptDefaults.Vec3 var0, int var1, boolean var2, boolean var3) {
         block(MathHelper.floor_double(var0.x), MathHelper.floor_double(var0.y), MathHelper.floor_double(var0.z), var1, var2, var3);
      }

      public static void draw3DPolygon(double var0, double var2, double var4, double var6, int var8, double var9, int var11, boolean var12) {
         if (var8 >= 3) {
            float var13 = (var11 >> 24 & 0xFF) / 255.0F;
            float var14 = (var11 >> 16 & 0xFF) / 255.0F;
            float var15 = (var11 >> 8 & 0xFF) / 255.0F;
            float var16 = (var11 & 0xFF) / 255.0F;
            GL11.glDisable(3553);
            GL11.glEnable(3042);
            GL11.glBlendFunc(770, 771);
            GL11.glDisable(2929);
            GL11.glEnable(2848);
            GL11.glDepthMask(false);
            GL11.glLineWidth((float)var9);
            if (!var12) {
               GL11.glColor4f(var14, var15, var16, var13);
            }

            GL11.glBegin(1);

            for (int var17 = 0; var17 < var8 * 2; var17++) {
               double var18 = (Math.PI * 2) * var17 / var8 + Math.toRadians(180.0);
               GL11.glVertex3d(var0 + Math.cos(var18) * var6, var2, var4 + Math.sin(var18) * var6);
            }

            GL11.glEnd();
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glDepthMask(true);
            GL11.glDisable(2848);
            GL11.glEnable(2929);
            GL11.glDisable(3042);
            GL11.glEnable(3553);
         }
      }

      public static ScriptDefaults.Vec3 worldToScreen(double var0, double var2, double var4, int var6, float var7) {
         if (!Defaults.mappingFailed()) {
            try {
               var0 -= Defaults.mc.getRenderManager().viewerPosX;
               var2 -= Defaults.mc.getRenderManager().viewerPosY;
               var4 -= Defaults.mc.getRenderManager().viewerPosZ;
               Defaults.setupCameraTransform(Defaults.mc.entityRenderer, var7, 0);
               GL11.glGetFloat(2982, MODELVIEW);
               GL11.glGetFloat(2983, PROJECTION);
               GL11.glGetInteger(2978, VIEWPORT);
               if (GLU.gluProject((float)var0, (float)var2, (float)var4, MODELVIEW, PROJECTION, VIEWPORT, OBJECTCOORDS)) {
                  net.minecraft.util.Vec3 var8 = new net.minecraft.util.Vec3(
                     OBJECTCOORDS.get(0) / var6, (Display.getHeight() - OBJECTCOORDS.get(1)) / var6, OBJECTCOORDS.get(2)
                  );
                  Defaults.mc.entityRenderer.setupOverlayRendering();
                  return new ScriptDefaults.Vec3(var8);
               }

               Defaults.mc.entityRenderer.setupOverlayRendering();
            } catch (InvocationTargetException | IllegalAccessException var9) {
            }
         }

         return null;
      }

      public static void text(String var0, float var1, float var2, float var3, int var4, boolean var5) {
         if (var3 != 1.0F) {
            GlStateManager.pushMatrix();
            GlStateManager.scale(var3, var3, var3);
         }

         GlStateManager.enableBlend();
         GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
         Defaults.mc.fontRendererObj.drawString(var0, var1 / var3, var2 / var3, var4, var5);
         GlStateManager.disableBlend();
         if (var3 != 1.0F) {
            GlStateManager.scale(1.0F, 1.0F, 1.0F);
            GlStateManager.popMatrix();
         }
      }

      public static void item(ScriptDefaults.ItemStack var0, float var1, float var2, float var3) {
         Defaults.mc.entityRenderer.setupOverlayRendering();
         if (var3 != 1.0F) {
            GlStateManager.pushMatrix();
            GlStateManager.scale(var3, var3, var3);
         }

         Defaults.renderItem(var0.itemStack, var1 / var3, var2 / var3);
         if (var3 != 1.0F) {
            GlStateManager.scale(1.0F, 1.0F, 1.0F);
            GlStateManager.popMatrix();
         }
      }

      public static void roundedRect(float var0, float var1, float var2, float var3, float var4, int var5) {
         Defaults.roundedRect(var0, var1, var2, var3, var4, var5);
      }

      private static boolean isInViewFrustum(AxisAlignedBB var0) {
         net.minecraft.entity.Entity var1 = Defaults.mc.getRenderViewEntity();
         FRUSTUM.setPosition(var1.posX, var1.posY, var1.posZ);
         return FRUSTUM.isBoundingBoxInFrustum(var0);
      }

      public static class bloom {
         public static void apply(int var0, float var1) {
            Defaults.applyBloom(var0, var1);
         }

         public static void prepare() {
            Defaults.prepareBloom();
         }
      }

      public static class blur {
         public static void apply(int var0, float var1) {
            Defaults.applyBlur(var0, var1);
         }

         public static void prepare() {
            Defaults.prepareBlur();
         }
      }
   }

   public static class util {
      public static double randomDouble(double var0, double var2) {
         return Defaults.randomDouble(var0, var2);
      }

      public static int randomInt(int var0, int var1) {
         return Defaults.randomInt(var0, var1);
      }

      public static String strip(String var0) {
         return Defaults.stripString(var0);
      }

      public static String color(String var0) {
         return var0.replace("&", "§");
      }

      public static double round(double var0, int var2) {
         return Defaults.round(var0, var2);
      }
   }
}
