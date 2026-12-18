public enum ModuleCategory {
   client,
   other,
   render,
   world,
   hotkey,
   movement,
   player,
   minigames,
   combat;

   public static ModuleCategory[] enumValues = new ModuleCategory[]{
      ModuleCategory.combat,
      ModuleCategory.movement,
      ModuleCategory.player,
      ModuleCategory.world,
      ModuleCategory.render,
      ModuleCategory.minigames,
      ModuleCategory.other,
      client,
      ModuleCategory.hotkey
   };

   public static ModuleCategory valueOfName(String var0) {
      return Enum.valueOf(ModuleCategory.class, var0);
   }

   public static ModuleCategory[] getValues() {
      return (ModuleCategory[])enumValues.clone();
   }
}
