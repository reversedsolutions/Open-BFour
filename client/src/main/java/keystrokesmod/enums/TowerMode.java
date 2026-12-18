package keystrokesmod.enums;

public enum TowerMode {
   Fly,
   _2__5_tick,
   _2_tick,
   Vanilla,
   _6_tick,
   _5_tick,
   _4_tick;

   public static TowerMode[] enumValues = new TowerMode[]{
      TowerMode.Vanilla, Fly, TowerMode._2_tick, _2__5_tick, TowerMode._4_tick, TowerMode._5_tick, TowerMode._6_tick
   };
   public static TowerMode[] valuesCache = values();
}
