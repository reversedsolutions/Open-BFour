package keystrokesmod.enums;

import java.lang.reflect.Field;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.GuiPlayerTabOverlay;
import net.minecraft.client.gui.GuiScreenBook;
import net.minecraft.client.multiplayer.PlayerControllerMP;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.network.play.client.C0DPacketCloseWindow;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.world.World;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.fml.common.LoadController;
import net.minecraftforge.fml.common.Loader;
import org.lwjgl.input.Mouse;

public enum ReflectField {
   timer("timer", "field_71428_T", Minecraft.class),
   useShader("useShader", "field_175083_ad", EntityRenderer.class),
   positionUpdateTicks("positionUpdateTicks", "field_175168_bP", EntityPlayerSP.class),
   leftClickCounter("leftClickCounter", "field_71429_W", Minecraft.class),
   serverSneakState("serverSneakState", "field_175170_bN", EntityPlayerSP.class),
   sprintToggleTimer("sprintToggleTimer", "field_71156_d", EntityPlayerSP.class),
   buttonstate("buttonstate", "", MouseEvent.class),
   curBlockDamageMP("curBlockDamageMP", "field_78770_f", PlayerControllerMP.class),
   lastReportedPitch("lastReportedPitch", "field_175165_bM", EntityPlayerSP.class),
   motionZ("motionZ", "field_149414_d", S12PacketEntityVelocity.class),
   button("button", "", MouseEvent.class),
   motionY("motionY", "field_149416_c", S12PacketEntityVelocity.class),
   modController("modController", "", Loader.class),
   activeContainer("activeContainer", "", LoadController.class),
   lastReportedYaw("lastReportedYaw", "field_175164_bL", EntityPlayerSP.class),
   lastReportedPosZ("lastReportedPosZ", "field_175167_bK", EntityPlayerSP.class),
   doneLoadingTerrain("doneLoadingTerrain", "field_147309_h", NetHandlerPlayClient.class),
   activeChunkSet("activeChunkSet", "field_72993_I", World.class),
   thirdPersonDistance("thirdPersonDistance", "field_78490_B", EntityRenderer.class),
   windowId("windowId", "field_149556_a", C0DPacketCloseWindow.class),
   jumpTicks("jumpTicks", "field_70773_bE", EntityLivingBase.class),
   updateLCG("updateLCG", "field_73005_l", World.class),
   rightClickDelayTimer("rightClickDelayTimer", "field_71467_ac", Minecraft.class),
   serverSprintState("serverSprintState", "field_175171_bO", EntityPlayerSP.class),
   blockHitDelay("blockHitDelay", "field_78781_i", PlayerControllerMP.class),
   lastReportedPosY("lastReportedPosY", "field_175166_bJ", EntityPlayerSP.class),
   header("header", "field_175256_i", GuiPlayerTabOverlay.class),
   shaderResourceLocations("shaderResourceLocations", "field_147712_ad", EntityRenderer.class),
   bookPages("bookPages", "field_146483_y", GuiScreenBook.class),
   inGround("inGround", "field_70254_i", EntityArrow.class),
   shaderIndex("shaderIndex", "field_147713_ae", EntityRenderer.class),
   buttons("buttons", "", Mouse.class),
   lastReportedPosX("lastReportedPosX", "field_175172_bI", EntityPlayerSP.class),
   motionX("motionX", "field_149415_b", S12PacketEntityVelocity.class);

   public String srgName;
   public Field field;
   public Class declaringClass;
   public String fieldName;
   public static ReflectField[] values = new ReflectField[]{
      timer,
      button,
      buttonstate,
      ReflectField.buttons,
      rightClickDelayTimer,
      leftClickCounter,
      shaderResourceLocations,
      ReflectField.shaderIndex,
      useShader,
      thirdPersonDistance,
      curBlockDamageMP,
      blockHitDelay,
      sprintToggleTimer,
      serverSprintState,
      serverSneakState,
      ReflectField.lastReportedPosX,
      lastReportedPosY,
      lastReportedPosZ,
      lastReportedYaw,
      lastReportedPitch,
      positionUpdateTicks,
      jumpTicks,
      windowId,
      ReflectField.motionX,
      motionY,
      motionZ,
      ReflectField.inGround,
      modController,
      activeContainer,
      header,
      doneLoadingTerrain,
      bookPages,
      activeChunkSet,
      updateLCG
   };
   public static ReflectField[] cachedValues = getValues();

   public static Class getDeclaringClass(ReflectField var0) {
      return var0.declaringClass;
   }

   public static Field getField(ReflectField var0) {
      return var0.field;
   }

   public Field get() {
      return this.field;
   }

    ReflectField(String var3, String var4, Class var5) {
      this.fieldName = var3;
      this.srgName = var4;
      this.declaringClass = var5;
   }

   public static ReflectField fromName(String var0) {
      return Enum.valueOf(ReflectField.class, var0);
   }

   public static String getFieldName(ReflectField var0) {
      return var0.fieldName;
   }

   public static ReflectField[] getValues() {
      return (ReflectField[])values.clone();
   }

   public static String getSrgName(ReflectField var0) {
      return var0.srgName;
   }

   public static Field setField(ReflectField var0, Field var1) {
      return var0.field = var1;
   }
}
