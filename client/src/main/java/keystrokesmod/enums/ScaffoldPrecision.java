package keystrokesmod.enums;

public enum ScaffoldPrecision {
   Medium(20.0F),
   Very_high(1.0F),
   High(5.0F),
   Low(40.0F);

   public static ScaffoldPrecision[] valuesCache = values();
   public float searchStep;
   public static ScaffoldPrecision[] enumValues = new ScaffoldPrecision[]{ScaffoldPrecision.Low, Medium, High, Very_high};

    ScaffoldPrecision(float var3) {
      this.searchStep = var3;
   }
}
