import java.awt.Color;

public class RavenB3Theme implements Theme {
   @Override
   public Color getSecondaryTextColor() {
      return null;
   }

   @Override
   public Color getCategoryBackgroundColor() {
      return null;
   }

   @Override
   public Color getAccentColor() {
      return new Color(0, 0, 0);
   }

   @Override
   public Color getButtonBackgroundColor() {
      return null;
   }

   @Override
   public Color getEnabledColor() {
      return this.getRainbow(0.0, 100.0, 100.0);
   }

   @Override
   public Color getRainbow(double var1, double var3, double var5) {
      double var7 = System.currentTimeMillis() + var5 * (var1 / var3);
      return new Color(Color.HSBtoRGB((float)(var7 % (15000.0 / var5)) / (15000.0F / (float)var5), 1.0F, 1.0F));
   }

   @Override
   public Color getLightTextColor() {
      return new Color(0, 0, 0);
   }

   @Override
   public Color getOverlayColor() {
      return new Color(177, 177, 177, 50);
   }

   @Override
   public Color getMutedTextColor() {
      return new Color(160, 160, 160);
   }

   @Override
   public Color getSettingBackgroundColor() {
      return null;
   }

   @Override
   public Color getPrimaryColor() {
      return new Color(0, 0, 0);
   }

   @Override
   public Color getSecondaryBackgroundColor() {
      return null;
   }

   @Override
   public Color getBorderColor() {
      return null;
   }

   @Override
   public Color getModuleBackgroundColor() {
      return new Color(179, 179, 179);
   }

   @Override
   public Color getWindowBackgroundColor() {
      return new Color(43, 43, 43);
   }

   @Override
   public Color getTextColor() {
      return new Color(58, 58, 58);
   }

   @Override
   public Color getControlBackgroundColor() {
      return null;
   }

   @Override
   public String getName() {
      return "Raven B3";
   }

   @Override
   public Color getPanelBackgroundColor() {
      return null;
   }
}
