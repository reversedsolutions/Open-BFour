import com.google.gson.JsonObject;

public class BooleanSetting extends Setting {
   public boolean defaultValue;
   public boolean value;
   public String settingName;

   @Override
   public JsonObject toJson() {
      JsonObject var1 = new JsonObject();
      var1.addProperty("type", this.getType());
      var1.addProperty("value", this.isEnabled());
      return var1;
   }

   @Override
   public String getType() {
      return "tick";
   }

   @Override
   public String getName() {
      return this.settingName;
   }

   @Override
   public void loadFromJson(JsonObject var1) {
      if (var1.get("type").getAsString().equals(this.getType())) {
         this.setEnabled(var1.get("value").getAsBoolean());
      }
   }

   @Override
   public void reset() {
      this.value = this.defaultValue;
   }

   public void toggle() {
      this.value = !this.value;
   }

   public void disable() {
      this.value = false;
   }

   public BooleanSetting(String var1, boolean var2) {
      super(var1);
      this.settingName = var1;
      this.value = var2;
      this.defaultValue = var2;
   }

   public void enable() {
      this.value = true;
   }

   public boolean isEnabled() {
      return this.value;
   }

   public void setEnabled(boolean var1) {
      this.value = var1;
   }

   @Override
   public GuiComponent createComponent(ModuleSettingsPanel var1) {
      return null;
   }
}
