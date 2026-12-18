import com.google.gson.JsonObject;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class NumberSetting extends Setting {
   public double maxValue;
   public double minValue;
   public String settingName;
   public double defaultValue;
   public double value;
   public double step;

   public double getMinValue() {
      return this.minValue;
   }

   public void setValue(double var1) {
      var1 = clamp(var1, this.minValue, this.maxValue);
      var1 = Math.round(var1 * (1.0 / this.step)) / (1.0 / this.step);
      this.value = var1;
   }

   @Override
   public JsonObject toJson() {
      JsonObject var1 = new JsonObject();
      var1.addProperty("type", this.getType());
      var1.addProperty("value", this.getValue());
      return var1;
   }

   public double getValue() {
      return roundToDecimals(this.value, 2);
   }

   @Override
   public void reset() {
      this.value = this.defaultValue;
   }

   public static double roundToDecimals(double var0, int var2) {
      if (var2 >= 0) {
         BigDecimal var3 = new BigDecimal(var0);
         var3 = var3.setScale(var2, RoundingMode.HALF_UP);
         return var3.doubleValue();
      } else {
         return 0.0;
      }
   }

   public static double clamp(double var0, double var2, double var4) {
      var0 = Math.max(var2, var0);
      return Math.min(var4, var0);
   }

   @Override
   public String getType() {
      return "slider";
   }

   public NumberSetting(String var1, double var2, double var4, double var6, double var8) {
      super(var1);
      this.settingName = var1;
      this.value = var2;
      this.minValue = var4;
      this.maxValue = var6;
      this.step = var8;
      this.defaultValue = var2;
   }

   @Override
   public String getName() {
      return this.settingName;
   }

   @Override
   public GuiComponent createComponent(ModuleSettingsPanel var1) {
      return null;
   }

   public double getMaxValue() {
      return this.maxValue;
   }

   @Override
   public void loadFromJson(JsonObject var1) {
      if (var1.get("type").getAsString().equals(this.getType())) {
         this.setValue(var1.get("value").getAsDouble());
      }
   }
}
