package keystrokesmod.module.minigames;

import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.module.setting.TextSetting;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.MathUtils;
import keystrokesmod.unnamed.ModuleManager;
import net.minecraft.event.ClickEvent;
import net.minecraft.event.ClickEvent.Action;
import net.minecraft.util.IChatComponent;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class AutoRequeue extends Module {
   public static TextSetting description;
   public static int delayTicks;
   public static String requeueCommand;
   public static SliderSetting delay;
   public static int tickCounter;

   public static void onTick() {
      if (requeueCommand != null && ++tickCounter >= delayTicks) {
         ClientUtils.sendChatMessage(requeueCommand);
         ModuleManager.autoRequeue.onDisable();
      }
   }

   @Override
   public void onDisable() {
      requeueCommand = null;
      tickCounter = 0;
   }

   public AutoRequeue() {
      super("AutoRequeue", Category.minigames, 0);
      this.addSetting(description = new TextSetting("Automatically requeues games."));
      this.addSetting(delay = new SliderSetting("Delay", " seconds", 0.5, 0.0, 5.0, 0.1));
   }

   @SubscribeEvent
   public void onChatReceived(ClientChatReceivedEvent var1) {
      if (var1.type != 2 && ClientUtils.isInGame()) {
         String var2 = ClientUtils.stripColorCodes(var1.message.getUnformattedText());
         if (!var2.isEmpty() && var2.charAt(0) == 'Y' && var2.contains("Want to play again?")) {
            for (IChatComponent var4 : var1.message.getSiblings()) {
               ClickEvent var5 = var4.getChatStyle().getChatClickEvent();
               if (var5 != null && var5.getAction() == Action.RUN_COMMAND) {
                  requeueCommand = var5.getValue();
                  delayTicks = (int)(delay.getValue() * 20.0 + MathUtils.randomFloat(1.0F));
                  break;
               }
            }
         }
      }
   }
}
