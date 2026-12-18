package keystrokesmod.module.render;

import java.util.HashSet;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.world.AntiBot;
import keystrokesmod.unnamed.ReflectionManager;
import net.minecraft.entity.Entity;
import net.minecraftforge.client.event.RenderPlayerEvent.Post;
import net.minecraftforge.client.event.RenderPlayerEvent.Pre;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;

public class Chams extends Module {
   public static ButtonSetting ignoreBots;
   public HashSet<Entity> trackedEntities = new HashSet<>();
   public static ButtonSetting renderSelf;
   public static ButtonSetting hidePlayers;

   @Override
   public void onDisable() {
      this.trackedEntities.clear();
   }

   public Chams() {
      super("Chams", Category.render, 0);
      this.addSetting(ignoreBots = new ButtonSetting("Ignore bots", false));
      this.addSetting(hidePlayers = new ButtonSetting("Hide players", false));
      this.addSetting(renderSelf = new ButtonSetting("Render self", false));
   }

   @Override
   public void onEnable() {
      if (ReflectionManager.checkError(this)) {
         ;
      }
   }

   @SubscribeEvent
   public void onRenderPlayerPre(Pre var1) {
      if (!hidePlayers.getValue()) {
         if (renderSelf.getValue() || var1.entity != mc.thePlayer) {
            if (ignoreBots.getValue()) {
               if (AntiBot.isBotEntity(var1.entity)) {
                  return;
               }

               this.trackedEntities.add(var1.entity);
            }

            GL11.glEnable(32823);
            GL11.glPolygonOffset(1.0F, -3800000.0F);
         }
      }
   }

   @SubscribeEvent
   public void onRenderPlayerPost(Post var1) {
      if (!hidePlayers.getValue()) {
         if (renderSelf.getValue() || var1.entity != mc.thePlayer) {
            if (ignoreBots.getValue()) {
               if (!this.trackedEntities.contains(var1.entity)) {
                  return;
               }

               this.trackedEntities.remove(var1.entity);
            }

            GL11.glPolygonOffset(1.0F, 3800000.0F);
            GL11.glDisable(32823);
         }
      }
   }
}
