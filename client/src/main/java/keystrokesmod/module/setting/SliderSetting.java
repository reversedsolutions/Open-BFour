package keystrokesmod.module.setting;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.HashMap;
import java.util.function.Function;
import keystrokesmod.unnamed.MathUtils;
import keystrokesmod.unnamed.ProfileManager;

public class SliderSetting extends Setting {
   public String[] valueNames;
   public double sliderValue;
   public HashMap<Double, String> valueLabelMap;
   public double value;
   public double max;
   public double defaultValue;
   public double step;
   public double min;
   public String suffix = "";
   public String settingName;

   public boolean isModified() {
      return this.getValue() != this.defaultValue;
   }

   public SliderSetting(String var1, String var2, double var3, double var5, double var7, double var9) {
      super(var1);
      this.settingName = var1;
      this.suffix = var2;
      this.defaultValue = this.value = this.sliderValue = var3;
      this.min = var5;
      this.max = var7;
      this.step = var9;
   }

   public boolean hasValueNames() {
      return this.valueNames != null;
   }

   public String getValueString() {
      return this.getDisplayValue(false);
   }

   public <T, R extends String> SliderSetting(String var1, T[] var2, Function<T, R> var3, double var4) {
      super(var1);
      this.settingName = var1;
      this.valueNames = (String[])Arrays.stream(var2).<String>map(var3).map(SliderSetting::formatValueName).toArray(SliderSetting::createStringArray);
      this.defaultValue = this.value = this.sliderValue = var4;
      this.min = 0.0;
      this.max = this.valueNames.length - 1;
      this.step = 1.0;
   }

   public int getValueInt() {
      return (int)this.value;
   }

   static String formatValueName(String var0) {
      return var0.replace("__", ".").replace("_", " ").trim();
   }

   public double getValue() {
      return this.value;
   }

   public double getMax() {
      return this.max;
   }

   public String getDisplayValue(boolean var1) {
      if (!this.hasValueNames()) {
         if (this.valueLabelMap != null) {
            String var2 = this.valueLabelMap.get(this.value);
            if (var2 != null) {
               return var2;
            }
         }

         double var4 = roundValue(this.value, 3);
         return (!var1 ? "" : "§b") + MathUtils.formatNumber(var4, false) + this.suffix;
      } else {
         return !var1 ? this.valueNames[(int)this.value] : "§" + "e" + this.valueNames[(int)this.value];
      }
   }

   public void setSliderValue(double var1) {
      this.sliderValue = var1;
   }

   static String[] createStringArray(int var0) {
      return new String[var0];
   }

   @Override
   public String getName() {
      return this.settingName;
   }

   public SliderSetting(String var1, String var2, String[] var3, double var4) {
      super(var1);
      this.settingName = var1;
      this.suffix = var2;
      this.valueNames = var3;
      this.defaultValue = this.value = this.sliderValue = var4;
      this.min = 0.0;
      this.max = var3.length - 1;
      this.step = 1.0;
   }

   public SliderSetting(String var1, double var2, double var4, double var6, double var8) {
      super(var1);
      this.settingName = var1;
      this.defaultValue = this.value = this.sliderValue = var2;
      this.min = var4;
      this.max = var6;
      this.step = var8;
   }

   public SliderSetting(char[] var1, double var2, double var4, double var6, double var8) {
      super(new String(var1));
      this.settingName = new String(var1);
      this.defaultValue = this.value = this.sliderValue = var2;
      this.min = var4;
      this.max = var6;
      this.step = var8;
   }

   static double roundValue(double var0, int var2) {
      BigDecimal var3 = new BigDecimal(var0);
      var3 = var3.setScale(var2, RoundingMode.HALF_UP);
      return var3.doubleValue();
   }

   public double getMin() {
      return this.min;
   }

   public void setValue(double var1) {
      this.value = var1;
      this.setSliderValue(var1);
      ProfileManager.markProfileDirty();
   }

   public void setValueClamped(double var1) {
      var1 = Math.max(this.min, Math.min(this.max, var1));
      var1 = Math.round(var1 * (1.0 / this.step)) / (1.0 / this.step);
      if (this.value != var1) {
         this.value = var1;
         ProfileManager.markProfileDirty();
      }

      this.setSliderValue(var1);
   }

   public SliderSetting(String var1, String var2, double var3, double var5, double var7, double var9, HashMap<Double, String> var11) {
      super(var1);
      this.settingName = var1;
      this.suffix = var2;
      this.defaultValue = this.value = this.sliderValue = var3;
      this.min = var5;
      this.max = var7;
      this.step = var9;
      this.valueLabelMap = var11;
   }

   public SliderSetting(String var1, String[] var2, double var3) {
      this(var1, "", var2, var3);
   }

   public double getSliderValue() {
      return this.sliderValue;
   }
}
