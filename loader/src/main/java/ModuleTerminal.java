import com.google.gson.JsonObject;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.PlayerTickEvent;

public class ModuleTerminal extends ModuleBase {
   public static NumberSetting backgroundOpacity;
   public static BooleanSetting unusedToggle;
   public static Animator typingHelper;

   @Override
   public void loadConfig(JsonObject var1) {
      try {
         this.keycode = var1.get("keycode").getAsInt();
         JsonObject var2 = var1.get("settings").getAsJsonObject();

         for (Setting var4 : this.getSettings()) {
            if (var2.has(var4.getName())) {
               var4.loadFromJson(var2.get(var4.getName()).getAsJsonObject());
            }
         }
      } catch (NullPointerException var5) {
      }
   }

   @Override
   public void onDisable() {
      RavenClient.clickGui.terminal.hide();
      if (typingHelper != null) {
         typingHelper.reset();
      }
   }

   @SubscribeEvent
   public void onPlayerTick(PlayerTickEvent var1) {
      if (NativeGameApi.isInGame() && this.enabled && mc.currentScreen instanceof ClickGuiScreen && RavenClient.clickGui.terminal.isHidden()) {
         RavenClient.clickGui.terminal.show();
      }
   }

   @Override
   public void resetToDefaults() {
      this.keycode = this.defaultKeycode;

      for (Setting var2 : this.settings) {
         var2.reset();
      }
   }

   @Override
   public void onEnable() {
      RavenClient.clickGui.terminal.show();
      (typingHelper = new Animator(500.0F)).reset();
   }

   public ModuleTerminal() {
      super("Terminal", ModuleCategory.client);
      this.setDefaultEnabled(true);
      this.addSetting(backgroundOpacity = new NumberSetting("Terminal background opacity", 100.0, 0.0, 255.0, 1.0));
   }
}
