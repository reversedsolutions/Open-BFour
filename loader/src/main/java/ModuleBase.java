import com.google.gson.JsonObject;
import java.util.ArrayList;
import net.minecraft.client.Minecraft;
import net.minecraftforge.common.MinecraftForge;
import org.lwjgl.input.Keyboard;

public class ModuleBase {
   public boolean enabled = false;
   public int keycode;
   public static Minecraft mc;
   public String description;
   public ModuleCategory category;
   public boolean keyDown;
   public String name;
   public int defaultKeycode;
   public ArrayList<Setting> settings;
   public boolean defaultEnabled = this.enabled;

   public void disable() {
      boolean var1 = this.enabled;
      this.enabled = false;
      this.onDisable();
      MinecraftForge.EVENT_BUS.unregister(this);
   }

   public void toggle() {
      if (!this.enabled) {
         this.enable();
      } else {
         this.disable();
      }
   }

   public boolean isEnabled() {
      return this.enabled;
   }

   public void loadConfig(JsonObject var1) {
      try {
         this.keycode = var1.get("keycode").getAsInt();
         this.setEnabled(var1.get("enabled").getAsBoolean());
         JsonObject var2 = var1.get("settings").getAsJsonObject();

         for (Setting var4 : this.getSettings()) {
            if (var2.has(var4.getName())) {
               var4.loadFromJson(var2.get(var4.getName()).getAsJsonObject());
            }
         }
      } catch (NullPointerException var5) {
      }
   }

   public String getName() {
      return this.name;
   }

   public JsonObject toJson() {
      JsonObject var1 = new JsonObject();

      for (Setting var3 : this.settings) {
         JsonObject var4 = var3.toJson();
         var1.add(var3.name, var4);
      }

      JsonObject var5 = new JsonObject();
      var5.addProperty("enabled", this.enabled);
      var5.addProperty("keycode", this.keycode);
      var5.add("settings", var1);
      return var5;
   }

   public void onSettingClick(BooleanSetting var1) {
   }

   public void onPlayerUpdate() {
   }

   public void onEnable() {
   }

   public ModuleBase(String var1, ModuleCategory var2) {
      this.keycode = 0;
      this.defaultKeycode = this.keycode;
      this.keyDown = false;
      this.description = "";
      this.name = var1;
      this.category = var2;
      this.settings = new ArrayList<>();
      mc = Minecraft.getMinecraft();
   }

   <E extends ModuleBase> E setDefaultEnabled(boolean var1) {
      this.enabled = var1;
      this.defaultEnabled = var1;

      try {
         this.setEnabled(var1);
      } catch (Exception var3) {
      }

      return (E)this;
   }

   public void addSetting(Setting var1) {
      this.settings.add(var1);
   }

   public void checkKeybind() {
      if (this.keycode != 0 && this.canEnable()) {
         if (!this.keyDown && Keyboard.isKeyDown(this.keycode)) {
            this.toggle();
            this.keyDown = true;
         } else if (!Keyboard.isKeyDown(this.keycode)) {
            this.keyDown = false;
         }
      }
   }

   <E extends ModuleBase> E setDefaultKeycode(int var1) {
      this.keycode = var1;
      this.defaultKeycode = var1;
      return (E)this;
   }

   public void onDisable() {
   }

   public int getKeycode() {
      return this.keycode;
   }

   public void clearKeybind() {
      this.keycode = 0;
   }

   public String getKeyName() {
      return this.keycode != 0 ? Keyboard.getKeyName(this.keycode) : "None";
   }

   public void onLoad() {
   }

   public <E extends ModuleBase> E setDescription(String var1) {
      this.description = var1;
      return (E)this;
   }

   public ArrayList<Setting> getSettings() {
      return this.settings;
   }

   public void enable() {
      boolean var1 = this.enabled;
      this.enabled = true;
      this.onEnable();
      MinecraftForge.EVENT_BUS.register(this);
   }

   public void resetToDefaults() {
      this.keycode = this.defaultKeycode;
      this.setEnabled(this.defaultEnabled);

      for (Setting var2 : this.settings) {
         var2.reset();
      }
   }

   public void setEnabled(boolean var1) {
      if (!var1) {
         this.disable();
      } else {
         this.enable();
      }
   }

   public void refreshSettings() {
   }

   public ModuleCategory getCategory() {
      return this.category;
   }

   public Setting getSetting(String var1) {
      for (Setting var3 : this.settings) {
         if (var3.getName().equalsIgnoreCase(var1)) {
            return var3;
         }
      }

      return null;
   }

   public boolean canEnable() {
      return true;
   }

   public void setKeycode(int var1) {
      this.keycode = var1;
   }
}
