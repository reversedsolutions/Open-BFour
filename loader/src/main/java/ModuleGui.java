public class ModuleGui extends ModuleBase {
   public static NumberSetting backgroundOpacity;
   public static BooleanSetting categoryBackground;
   public static StringSetting modeDescription;
   public static NumberSetting theme;

   @Override
   public void refreshSettings() {
      switch ((int)theme.getValue()) {
         case 1:
            modeDescription.setValue("Mode: " + "b" + 1);
            break;
         case 2:
            modeDescription.setValue("Mode: " + "b" + 2);
            break;
         case 3:
            modeDescription.setValue("Mode: " + "b" + 3);
            break;
         case 4:
            modeDescription.setValue("Mode: b+");
      }
   }

   @Override
   public void onEnable() {
      if (NativeGameApi.isInGame() && mc.currentScreen != RavenClient.clickGui) {
         mc.displayGuiScreen(RavenClient.clickGui);
         RavenClient.clickGui.initMain();
      }

      this.disable();
   }

   public ModuleGui() {
      super("Gui", ModuleCategory.client);
      this.setDefaultKeycode(54);
      this.addSetting(theme = new NumberSetting("Theme", 3.0, 1.0, 4.0, 1.0));
      this.addSetting(modeDescription = new StringSetting("Mode: b+"));
      this.addSetting(backgroundOpacity = new NumberSetting("Background Opacity %", 43.0, 0.0, 100.0, 1.0));
      this.addSetting(categoryBackground = new BooleanSetting("Category Background", true));
   }
}
