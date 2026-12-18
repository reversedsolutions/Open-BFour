import java.awt.Color;

public class MaterialDarkTheme implements Theme {
   @Override
   public Color getPanelBackgroundColor() {
      return new Color(46, 60, 67);
   }

   @Override
   public Color getCategoryBackgroundColor() {
      return new Color(49, 69, 73);
   }

   @Override
   public Color getAccentColor() {
      return this.getPrimaryColor().brighter().brighter();
   }

   @Override
   public Color getBorderColor() {
      return new Color(84, 110, 122);
   }

   @Override
   public Color getWindowBackgroundColor() {
      return new Color(50, 66, 74);
   }

   @Override
   public Color getEnabledColor() {
      return new Color(70, 231, 167);
   }

   @Override
   public Color getMutedTextColor() {
      return new Color(65, 89, 103);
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
   public Color getControlBackgroundColor() {
      return new Color(42, 55, 62);
   }

   @Override
   public Color getButtonBackgroundColor() {
      return new Color(46, 60, 67);
   }

   @Override
   public Color getModuleBackgroundColor() {
      return new Color(38, 50, 56);
   }

   @Override
   public Color getSecondaryBackgroundColor() {
      return new Color(66, 91, 103);
   }

   @Override
   public Color getSettingBackgroundColor() {
      return new Color(30, 39, 44);
   }

   @Override
   public Color getTextColor() {
      return new Color(255, 255, 255);
   }

   @Override
   public String getName() {
      return "Material Dark";
   }

   @Override
   public Color getSecondaryTextColor() {
      return new Color(176, 190, 197);
   }

   @Override
   public Color getOverlayColor() {
      return new Color(46, 46, 46, 90);
   }

   @Override
   public Color getLightTextColor() {
      return new Color(96, 125, 139).brighter();
   }

   @Override
   public Color getPrimaryColor() {
      return new Color(0, 150, 136);
   }
}
