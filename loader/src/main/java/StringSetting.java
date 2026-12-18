import com.google.gson.JsonObject;

public class StringSetting extends Setting {
   public String value;
   public String defaultValue;

   @Override
   public void loadFromJson(JsonObject var1) {
      if (var1.get("type").getAsString().equals(this.getType())) {
         this.setValue(var1.get("value").getAsString());
      }
   }

   public String getValue() {
      return this.value;
   }

   public void setValue(String var1) {
      this.value = var1;
   }

   @Override
   public JsonObject toJson() {
      JsonObject var1 = new JsonObject();
      var1.addProperty("type", this.getType());
      var1.addProperty("value", this.getValue());
      return var1;
   }

   public StringSetting(String var1) {
      super(var1);
      this.value = var1;
      this.defaultValue = var1;
   }

   @Override
   public GuiComponent createComponent(ModuleSettingsPanel var1) {
      return null;
   }

   @Override
   public String getType() {
      return "desc";
   }

   @Override
   public void reset() {
      this.value = this.defaultValue;
   }
}
