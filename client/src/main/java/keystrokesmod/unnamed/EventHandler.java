package keystrokesmod.unnamed;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.network.Packet;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.Phase;
import net.minecraftforge.fml.common.gameevent.TickEvent.RenderTickEvent;

public class EventHandler {
   public static GuiScreen pendingGui;

   @SubscribeEvent
   public void onGuiOpen(GuiOpenEvent var1) {
      if (var1.gui != null) {
         pendingGui = var1.gui;
      } else if (ClientUtils.mc.currentScreen != null) {
         pendingGui = null;
         ScriptManager.invokeEvent("onGuiUpdate", PlayerUtils.getGuiName(ClientUtils.mc.currentScreen), false);
      }
   }

   @SubscribeEvent
   public void onRenderTick(RenderTickEvent var1) {
      if (var1.phase == Phase.END && ClientUtils.isInGame()) {
         ScriptManager.invokeEvent("onRenderTick", var1.renderTickTime);
      }
   }

   public static boolean onPacketReceived(Packet var0) {
      return (Boolean)ReflectionManager.invokeStaticMethod(ScriptManager.scriptHookClass, "onPacketReceived", boolean.class, var0);
   }

   public static void onPostMotion() {
      ScriptManager.invokeEvent("onPostMotion");
   }

   public static void onPreMotion(PlayerMotion var0) {
      Object[] var1 = (Object[])ReflectionManager.invokeStaticMethod(ScriptManager.scriptHookClass, "onPreMotion", Object[].class, (Object)var0.toArray());
      var0.fromArray(var1);
   }

   public static void onPreUpdate() {
      ReflectionManager.invokeStaticMethod(ScriptManager.scriptHookClass, "onPreUpdate", void.class);
      if (pendingGui != null) {
         ScriptManager.invokeEvent("onGuiUpdate", PlayerUtils.getGuiName(pendingGui), true);
         pendingGui = null;
      }

      ScriptManager.invokeEvent("onPreUpdate");
   }

   @SubscribeEvent
   public void onMouse(MouseEvent var1) {
      if (ScriptManager.invokeCancelableEvent("onMouse", var1.button, var1.buttonstate) == 0) {
         var1.setCanceled(true);
      }
   }

   public static void onPostPlayerInput() {
      ScriptManager.invokeEvent("onPostPlayerInput");
   }

   public static boolean onPacketSent(Packet var0) {
      return (Boolean)ReflectionManager.invokeStaticMethod(ScriptManager.scriptHookClass, "onPacketSent", boolean.class, var0);
   }

   public static float[] getRotations() {
      return ScriptManager.invokeFloatArray("getRotations");
   }

   @SubscribeEvent
   public void onRenderWorldLast(RenderWorldLastEvent var1) {
      if (ClientUtils.isInGame()) {
         ScriptManager.invokeEvent("onRenderWorld", var1.partialTicks);
      }
   }

   @SubscribeEvent
   public void onWorldJoin(EntityJoinWorldEvent var1) {
      if (var1.world.isRemote) {
         ReflectionManager.invokeStaticMethod(ScriptManager.scriptHookClass, "onWorldJoin", void.class, var1.entity);
      }
   }

   @SubscribeEvent
   public void onChatReceived(ClientChatReceivedEvent var1) {
      if (var1.type != 2 && ClientUtils.isInGame()) {
         if (ScriptManager.invokeCancelableEvent("onChat", var1.message.getFormattedText()) == 0) {
            var1.setCanceled(true);
         }
      }
   }
}
