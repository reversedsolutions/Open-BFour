import java.awt.Color;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.entity.EntityLivingBase;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.input.Keyboard;

public class ModuleFreecam extends ModuleBase {
   public static NumberSetting speed;
   public int[] lastChunkPos;
   public static BooleanSetting disableOnDamage;
   public static Object cameraEntity = null;
   public float[] savedRotation;
   public double degToRad = Math.PI / 180.0;

   @SubscribeEvent
   public void onMouseClick(MouseEvent var1) {
      if (NativeGameApi.isInGame() && var1.button != -1) {
         var1.setCanceled(true);
      }
   }

   @Override
   public void onEnable() {
      if (NativeGameApi.isInGame()) {
         if (mc.thePlayer.onGround) {
            cameraEntity = new EntityOtherPlayerMP(mc.theWorld, mc.thePlayer.getGameProfile());
            this.savedRotation[1] = mc.thePlayer.rotationPitch;
            mc.theWorld.addEntityToWorld(-8008, (EntityLivingBase)cameraEntity);
            mc.setRenderViewEntity((EntityLivingBase)cameraEntity);
         } else {
            this.disable();
         }
      }
   }

   @Override
   public void onPlayerUpdate() {
      if (NativeGameApi.isInGame() && cameraEntity != null) {
         if (disableOnDamage.isEnabled() && mc.thePlayer.hurtTime != 0) {
            this.disable();
         } else {
            mc.thePlayer.setSprinting(false);
            mc.thePlayer.moveForward = 0.0F;
            mc.thePlayer.moveStrafing = 0.0F;
            double var1 = 0.215 * speed.getValue();
            double var4 = -1293.0;
            if (Keyboard.isKeyDown(mc.gameSettings.keyBindForward.getKeyCode())) {
               double var6 = -1.0 * Math.sin(var4) * var1;
               double var8 = Math.cos(var4) * var1;
            }

            if (Keyboard.isKeyDown(mc.gameSettings.keyBindBack.getKeyCode())) {
               double var13 = -1.0 * Math.sin(var4) * var1;
               double var16 = Math.cos(var4) * var1;
            }

            if (Keyboard.isKeyDown(mc.gameSettings.keyBindLeft.getKeyCode())) {
               double var14 = -1.0 * Math.sin(var4) * var1;
               double var17 = Math.cos(var4) * var1;
            }

            if (Keyboard.isKeyDown(mc.gameSettings.keyBindRight.getKeyCode())) {
               double var15 = -1.0 * Math.sin(var4) * var1;
               double var18 = Math.cos(var4) * var1;
            }

            if (Keyboard.isKeyDown(mc.gameSettings.keyBindJump.getKeyCode())) {
               Object var3 = cameraEntity;
            }

            if (Keyboard.isKeyDown(mc.gameSettings.keyBindSneak.getKeyCode())) {
               Object var12 = cameraEntity;
            }

            mc.thePlayer.setSneaking(false);
            if (this.lastChunkPos[0] != Integer.MAX_VALUE
               && (this.lastChunkPos[0] != ((EntityLivingBase)cameraEntity).chunkCoordX || this.lastChunkPos[1] != ((EntityLivingBase)cameraEntity).chunkCoordZ)
               )
             {
               int var10 = ((EntityLivingBase)cameraEntity).chunkCoordX;
               int var11 = ((EntityLivingBase)cameraEntity).chunkCoordZ;
               mc.theWorld.markBlockRangeForRenderUpdate(var10 * 16, 0, var11 * 16, var10 * 16 + 15, 256, var11 * 16 + 15);
            }

            this.lastChunkPos[0] = ((EntityLivingBase)cameraEntity).chunkCoordX;
            this.lastChunkPos[1] = ((EntityLivingBase)cameraEntity).chunkCoordZ;
         }
      }
   }

   @Override
   public void onDisable() {
      if (cameraEntity != null) {
         mc.setRenderViewEntity(mc.thePlayer);
         mc.thePlayer.rotationYaw = mc.thePlayer.rotationYawHead = this.savedRotation[0];
         mc.thePlayer.rotationPitch = this.savedRotation[1];
         mc.theWorld.removeEntity((EntityLivingBase)cameraEntity);
         cameraEntity = null;
      }

      this.lastChunkPos = new int[]{Integer.MAX_VALUE, 0};
      int var2 = mc.thePlayer.chunkCoordX;
      int var3 = mc.thePlayer.chunkCoordZ;

      for (int var4 = -1; var4 <= 1; var4++) {
         for (int var5 = -1; var5 <= 1; var5++) {
            int var6 = var2 + var4;
            int var7 = var3 + var5;
            mc.theWorld.markBlockRangeForRenderUpdate(var6 * 16, 0, var7 * 16, var6 * 16 + 15, 256, var7 * 16 + 15);
         }
      }
   }

   public ModuleFreecam() {
      super("Freecam", ModuleCategory.player);
      this.lastChunkPos = new int[]{Integer.MAX_VALUE, 0};
      this.savedRotation = new float[]{0.0F, 0.0F};
      this.addSetting(speed = new NumberSetting("Speed", 2.5, 0.5, 10.0, 0.5));
      this.addSetting(disableOnDamage = new BooleanSetting("Disable on damage", true));
   }

   @SubscribeEvent
   public void onRenderWorldLast(RenderWorldLastEvent var1) {
      if (NativeGameApi.isInGame()) {
         mc.thePlayer.renderArmPitch = mc.thePlayer.prevRenderArmPitch = 700.0F;
         RenderUtils.drawEntityEsp(mc.thePlayer, 1, 0.0, 0.0, Color.green.getRGB(), false);
         RenderUtils.drawEntityEsp(mc.thePlayer, 2, 0.0, 0.0, Color.green.getRGB(), false);
      }
   }
}
