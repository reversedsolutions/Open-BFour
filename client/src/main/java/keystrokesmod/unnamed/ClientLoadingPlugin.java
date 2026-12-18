package keystrokesmod.unnamed;

import java.util.Map;
import keystrokesmod.asm.HookTransformerManager;
import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin;
import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin.MCVersion;
import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin.SortingIndex;

@MCVersion("1.8.9")
@SortingIndex(1000)
public class ClientLoadingPlugin implements IFMLLoadingPlugin {
   public String getSetupClass() {
      return null;
   }

   public String getModContainerClass() {
      return null;
   }

   public String[] getASMTransformerClass() {
      return new String[]{HookTransformerManager.class.getName()};
   }

   public String getAccessTransformerClass() {
      return null;
   }

   public void injectData(Map<String, Object> var1) {
   }
}
