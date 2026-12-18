import java.awt.Color;

public class VapeV4Theme implements Theme {
   @Override
   public Color getAccentColor() {
      return new Color(249, 125, 1);
   }

   @Override
   public Color getSecondaryBackgroundColor() {
      return new Color(36, 36, 36);
   }

   @Override
   public Color getMutedTextColor() {
      return new Color(120, 118, 115);
   }

   @Override
   public Color getOverlayColor() {
      return new Color(0, 0, 0, 0);
   }

   @Override
   public Color getSecondaryTextColor() {
      return this.getLightTextColor();
   }

   @Override
   public Color getLightTextColor() {
      return new Color(252, 253, 253);
   }

   @Override
   public Color getPrimaryColor() {
      return new Color(17, 209, 169);
   }

   @Override
   public Color getCategoryBackgroundColor() {
      return this.getPrimaryColor();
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
   public Color getButtonBackgroundColor() {
      return this.getMutedTextColor();
   }

   @Override
   public Color getControlBackgroundColor() {
      return this.getOverlayColor();
   }

   @Override
   public Color getWindowBackgroundColor() {
      return new Color(43, 42, 41);
   }

   @Override
   public String getName() {
      return "VapeV4";
   }

   @Override
   public Color getModuleBackgroundColor() {
      return new Color(33, 31, 28);
   }

   @Override
   public Color getBorderColor() {
      return new Color(88, 89, 89);
   }

   @Override
   public Color getPanelBackgroundColor() {
      return new Color(17, 19, 21);
   }

   @Override
   public Color getTextColor() {
      return new Color(40, 38, 38);
   }

   @Override
   public Color getEnabledColor() {
      return this.getPrimaryColor();
   }

   @Override
   public Color getSettingBackgroundColor() {
      return this.getWindowBackgroundColor();
   }
}
