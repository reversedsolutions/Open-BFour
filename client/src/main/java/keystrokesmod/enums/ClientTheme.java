package keystrokesmod.enums;

import java.awt.Color;
import keystrokesmod.module.client.Settings;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.MathUtils;
import keystrokesmod.unnamed.Render2DUtils;

public enum ClientTheme {
   SKY("Sky", new Color(140, 254, 250), new Color(14, 210, 247)),
   CHERRY("Cherry", new Color(255, 200, 200), new Color(243, 58, 106)),
   RAINBOW,
   GOLD("Gold", new Color(255, 250, 0), new Color(255, 253, 195)),
   VINE("Vine", new Color(0, 255, 25), new Color(180, 255, 180)),
   GRAY("Grayscale", new Color(240, 240, 240), new Color(110, 110, 110)),
   FLARE("Flare", new Color(241, 39, 17), new Color(245, 175, 25)),
   FLOWER("Flower", new Color(215, 166, 231), new Color(211, 90, 232)),
   COTTON_CANDY("Cotton candy", new Color(99, 249, 255), new Color(255, 104, 204)),
   ROYAL("Royal", new Color(125, 204, 241), new Color(30, 71, 170));

   public int primaryRgb;
   public Color primaryColor;
   public Color secondaryColor;
   public String displayName;
   public boolean isRainbow = false;
   public int secondaryRgb;
   public static ClientTheme[] values = new ClientTheme[]{RAINBOW, CHERRY, COTTON_CANDY, FLARE, FLOWER, GOLD, GRAY, ROYAL, SKY, VINE};
   public static ClientTheme[] cachedValues = getValues();
   public static String[] displayNames = MathUtils.mapToStringArray(ClientTheme.cachedValues, ClientTheme::getName);

   public String getName() {
      return this.displayName;
   }

    ClientTheme(String var3, Color var4, Color var5) {
      this.displayName = var3;
      this.primaryColor = var4;
      this.secondaryColor = var5;
      this.primaryRgb = var4.getRGB();
      this.secondaryRgb = var5.getRGB();
   }

   public int[] getRGB() {
      if (!this.isRainbow) {
         return new int[]{this.primaryRgb, this.secondaryRgb};
      }

      int var1 = ClientUtils.getRainbowColor(2L);
      return new int[]{var1, var1};
   }

   public static ClientTheme fromName(String var0) {
      return Enum.valueOf(ClientTheme.class, var0);
   }

    ClientTheme() {
      this.displayName = "Rainbow";
      this.isRainbow = true;
   }

   public static ClientTheme[] getValues() {
      return (ClientTheme[])values.clone();
   }

   public int getRGB(double var1) {
      if (!this.isRainbow) {
         double var7 = System.currentTimeMillis() / 1.0E8 * Settings.timeMultiplier.getValue() * 400000.0;
         double var5 = (Math.sin(var7 + var1 * 0.550000011920929) + 1.0) * 0.5;
         return Render2DUtils.lerpColor(this.primaryColor, this.secondaryColor, var5).getRGB();
      } else {
         long var3 = (long)Math.max(2.0 * Settings.timeMultiplier.getValue(), 1.0);
         return ClientUtils.getRainbowColor(var3, (long)var1);
      }
   }
}
