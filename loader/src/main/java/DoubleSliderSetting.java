import com.google.gson.JsonObject;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class DoubleSliderSetting extends Setting {
   public double minimum;
   public String settingName;
   public double maxValue;
   public double maximum;
   public double minValue;
   public double defaultValueMin;
   public double step;
   public double defaultValueMax;

   public static double roundToDecimals(double var0, int var2) {
      if (var2 >= 0) {
         BigDecimal var3 = new BigDecimal(var0);
         var3 = var3.setScale(var2, RoundingMode.HALF_UP);
         return var3.doubleValue();
      } else {
         return 0.0;
      }
   }

   @Override
   public void loadFromJson(JsonObject var1) {
      if (var1.get("type").getAsString().equals(this.getType())) {
         this.setMaxValue(var1.get("valueMax").getAsDouble());
         this.setMinValue(var1.get("valueMin").getAsDouble());
      }
   }

   public double getMaxValue() {
      return roundToDecimals(this.maxValue, 2);
   }

   @Override
   public JsonObject toJson() {
      JsonObject var1 = new JsonObject();
      var1.addProperty("type", this.getType());
      var1.addProperty("valueMin", this.getMinValue());
      var1.addProperty("valueMax", this.getMaxValue());
      return var1;
   }

   public double getMinValue() {
      return roundToDecimals(this.minValue, 2);
   }

   public double getMinimum() {
      return this.minimum;
   }

   public void setMaxValue(double var1) {
      var1 = clamp(var1, this.minValue, this.maximum);
      var1 = Math.round(var1 * (1.0 / this.step)) / (1.0 / this.step);
      this.maxValue = var1;
   }

   @Override
   public GuiComponent createComponent(ModuleSettingsPanel var1) {
      return null;
   }

   @Override
   public void reset() {
      this.setMinValue(this.defaultValueMin);
      this.setMaxValue(this.defaultValueMax);
   }

   public DoubleSliderSetting(String var1, double var2, double var4, double var6, double var8, double var10) {
      super(var1);
      this.settingName = var1;
      this.minValue = var2;
      this.maxValue = var4;
      this.minimum = var6;
      this.maximum = var8;
      this.step = var10;
      this.defaultValueMin = this.minValue;
      this.defaultValueMax = this.maxValue;
   }

   @Override
   public String getName() {
      return this.settingName;
   }

   @Override
   public String getType() {
      return "doubleslider";
   }

   public double getMaximum() {
      return this.maximum;
   }

   public static double clamp(double var0, double var2, double var4) {
      var0 = Math.max(var2, var0);
      return Math.min(var4, var0);
   }

   public void setMinValue(double var1) {
      var1 = clamp(var1, this.minimum, this.maxValue);
      var1 = Math.round(var1 * (1.0 / this.step)) / (1.0 / this.step);
      this.minValue = var1;
   }
}
