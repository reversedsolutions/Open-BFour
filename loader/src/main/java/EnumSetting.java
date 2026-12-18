import com.google.gson.JsonObject;

public class EnumSetting<T extends Enum> extends Setting {
   public T[] enumValues;
   public T defaultValue;
   public T value;

   @Override
   public GuiComponent createComponent(ModuleSettingsPanel var1) {
      return null;
   }

   public EnumSetting(String var1, T var2) {
      super(var1);
      this.value = var2;
      this.defaultValue = var2;

      try {
         this.enumValues = (T[])((Enum[])var2.getClass().getMethod("values").invoke(null));
      } catch (Exception var4) {
         var4.printStackTrace();
      }
   }

   public T getValue() {
      return this.value;
   }

   public void setValue(T var1) {
      this.value = var1;
   }

   @Override
   public JsonObject toJson() {
      JsonObject var1 = new JsonObject();
      var1.addProperty("type", this.getType());
      var1.addProperty("value", this.getValue().toString());
      return var1;
   }

   @Override
   public void reset() {
      this.value = this.defaultValue;
   }

   public void cycleValue() {
      for (int var1 = 0; var1 < this.enumValues.length; var1++) {
         if (this.enumValues[var1] == this.value) {
            this.value = this.enumValues[(var1 + 1) % this.enumValues.length];
            return;
         }
      }
   }

   @Override
   public void loadFromJson(JsonObject var1) {
      if (var1.get("type").getAsString().equals(this.getType())) {
         String var2 = var1.get("value").getAsString();

         for (T var6 : this.enumValues) {
            if (var6.toString().equals(var2)) {
               this.setValue(var6);
            }
         }
      }
   }

   @Override
   public String getType() {
      return "mode";
   }
}
