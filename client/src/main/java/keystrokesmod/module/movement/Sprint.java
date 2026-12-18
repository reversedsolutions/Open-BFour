package keystrokesmod.module.movement;

import keystrokesmod.gui.SprintPositionGui;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.player.Scaffold;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.TextSetting;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.ModuleManager;
import keystrokesmod.unnamed.PlayerUtils;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.Phase;
import net.minecraftforge.fml.common.gameevent.TickEvent.RenderTickEvent;

public class Sprint extends Module {
   public static int textY = 5;
   public static ButtonSetting displayText;
   public static String hudText = "[Sprint (Toggled)]";
   public static ButtonSetting editTextPosition;
   public static TextSetting description;
   public static ButtonSetting rainbow;
   public static int textX = 5;

   public Sprint() {
      super("Sprint", Category.movement, 0);
      this.addSetting(description = new TextSetting(ClientUtils.translateColors("Command: '&esprint [text]&r'")));
      this.addSetting(editTextPosition = new ButtonSetting("Edit text position"));
      this.addSetting(displayText = new ButtonSetting("Display text", false));
      this.addSetting(rainbow = new ButtonSetting("Rainbow", false));
   }

   @Override
   public void onSettingToggle(ButtonSetting var1) {
      if (var1 == editTextPosition) {
         mc.displayGuiScreen(new SprintPositionGui());
      }
   }

   public static void setSprintKey(boolean var0) {
      KeyBinding.setKeyBindState(mc.gameSettings.keyBindSprint.getKeyCode(), var0);
   }

   public static String getHudText() {
      return hudText;
   }

   @Override
   public void onUpdate() {
      if (!ModuleManager.isEnabled(ModuleManager.scaffold) || !Scaffold.scaffolding || Scaffold.fastScaffoldMode.requiresForwardInput) {
         if (!ModuleManager.isEnabled(ModuleManager.invMove) || InvMove.allowSprinting.getValue() || !InvMove.isInventoryOpen() && !InvMove.isContainerOpen()) {
            setSprintKey(true);
         }
      }
   }

   @SubscribeEvent
   public void onRenderTick(RenderTickEvent var1) {
      if (var1.phase == Phase.END && displayText.getValue() && PlayerUtils.canRenderHud()) {
         mc.fontRendererObj.drawStringWithShadow(hudText, textX, textY, !rainbow.getValue() ? -1 : ClientUtils.getRainbowColor(2L, 0L));
      }
   }

   public static String getConfigText() {
      return hudText.replace("§", "&");
   }

   public static void setHudText(String var0) {
      hudText = ClientUtils.translateColors(var0);
   }
}
