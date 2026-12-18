import java.awt.Color;

public class ArcDarkTheme implements Theme {
   @Override
   public Color getWindowBackgroundColor() {
      return new Color(64, 69, 82);
   }

   @Override
   public Color getMutedTextColor() {
      return new Color(56, 56, 56);
   }

   @Override
   public Color getOverlayColor() {
      return new Color(68, 73, 86, 40);
   }

   @Override
   public Color getLightTextColor() {
      return new Color(255, 255, 255);
   }

   @Override
   public Color getButtonBackgroundColor() {
      return this.getAccentColor();
   }

   @Override
   public Color getPrimaryColor() {
      return new Color(82, 148, 226);
   }

   @Override
   public Color getControlBackgroundColor() {
      return new Color(43, 46, 57);
   }

   @Override
   public Color getTextColor() {
      return new Color(31, 94, 212);
   }

   @Override
   public Color getSecondaryTextColor() {
      return new Color(124, 129, 140);
   }

   @Override
   public Color getCategoryBackgroundColor() {
      return new Color(57, 61, 75);
   }

   @Override
   public String getName() {
      return "Arc Dark";
   }

   @Override
   public Color getEnabledColor() {
      return new Color(82, 224, 103);
   }

   @Override
   public Color getRainbow(double var1, double var3, double var5) {
      long var7 = System.currentTimeMillis();
      long var9 = (long)(var3 - var1) * 10L;
      float var11 = (float)(var7 % (var9 / var5));
      float var12 = (float)var9 / (float)var5;
      float var13 = var11 / var12;
      return Color.getHSBColor(var13, 1.0F, 1.0F);
   }

   @Override
   public Color getModuleBackgroundColor() {
      return new Color(56, 60, 74);
   }

   @Override
   public Color getAccentColor() {
      return new Color(225, 82, 126);
   }

   @Override
   public Color getPanelBackgroundColor() {
      return new Color(64, 69, 82);
   }

   @Override
   public Color getSettingBackgroundColor() {
      return new Color(51, 60, 77);
   }

   @Override
   public Color getSecondaryBackgroundColor() {
      return new Color(80, 86, 102);
   }

   @Override
   public Color getBorderColor() {
      return new Color(75, 81, 98);
   }
}
