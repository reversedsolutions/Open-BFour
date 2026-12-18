import com.google.gson.JsonObject;

public abstract class Setting {
   public String name;

   public abstract void reset();

   public abstract void loadFromJson(JsonObject var1);

   public String getName() {
      return this.name;
   }

   public abstract String getType();

   public Setting(String var1) {
      this.name = var1;
   }

   public abstract GuiComponent createComponent(ModuleSettingsPanel var1);

   public abstract JsonObject toJson();
}
