package keystrokesmod.enums;

public enum GuiScale {
   Large(3),
   Normal(2),
   Small(1);

   public static GuiScale[] enumValues = new GuiScale[]{GuiScale.Small, GuiScale.Normal, GuiScale.Large};
   public static GuiScale[] valuesCache = values();
   public int scale;

    GuiScale(int var3) {
      this.scale = var3;
   }
}
