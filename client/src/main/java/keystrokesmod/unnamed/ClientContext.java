package keystrokesmod.unnamed;

import keystrokesmod.gui.ClickGui;

public class ClientContext {
   public static ClickGui clickGui;
   public static ModuleManager moduleManager;

   public ModuleManager getModuleManager() {
      return moduleManager;
   }

   public ClientContext() {
      moduleManager = new ModuleManager();
   }
}
