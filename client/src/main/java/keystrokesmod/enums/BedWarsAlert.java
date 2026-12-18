package keystrokesmod.enums;

public enum BedWarsAlert {
   PEARL,
   DIA_ARMOR,
   INVIS,
   OBBY,
   FIREBALL;

   public static BedWarsAlert[] values = new BedWarsAlert[]{
      BedWarsAlert.DIA_ARMOR, BedWarsAlert.FIREBALL, BedWarsAlert.INVIS, BedWarsAlert.OBBY, BedWarsAlert.PEARL
   };

   public static BedWarsAlert[] getValues() {
      return (BedWarsAlert[])values.clone();
   }

   public static BedWarsAlert fromName(String var0) {
      return Enum.valueOf(BedWarsAlert.class, var0);
   }
}
