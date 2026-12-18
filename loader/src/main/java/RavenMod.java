import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;

@Mod(modid = "keystrokesmod", name = "KeystrokesMod", version = "KMV5", acceptedMinecraftVersions = "[1.8.9]")
public class RavenMod {
   @EventHandler
   public void onInit(FMLInitializationEvent var1) {
      OfflineBootstrap.start(var1);
   }
}
