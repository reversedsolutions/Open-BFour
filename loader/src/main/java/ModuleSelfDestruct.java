import net.minecraftforge.common.MinecraftForge;

public class ModuleSelfDestruct extends ModuleBase {
   @Override
   public void onEnable() {
      this.disable();
      mc.displayGuiScreen(null);

      for (ModuleBase var2 : RavenClient.moduleManager.getModules()) {
         if (var2 != this && var2.isEnabled()) {
            var2.disable();
         }
      }

      MinecraftForge.EVENT_BUS.unregister(new RavenClient());
      MinecraftForge.EVENT_BUS.unregister(new BpsHud());
      MinecraftForge.EVENT_BUS.unregister(new CpsTracker());
      MinecraftForge.EVENT_BUS.unregister(new KeystrokesHud());
      MinecraftForge.EVENT_BUS.unregister(new PingChecker());
   }

   public ModuleSelfDestruct() {
      super("Self Destruct", ModuleCategory.client);
   }
}
