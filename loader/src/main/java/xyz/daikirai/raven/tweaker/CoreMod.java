package xyz.daikirai.raven.tweaker;

import java.util.Map;
import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin;
import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin.MCVersion;
import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin.SortingIndex;

@MCVersion("1.8.9")
@SortingIndex(1000)
public class CoreMod implements IFMLLoadingPlugin {
   public void injectData(Map<String, Object> var1) {
   }

   public String[] getASMTransformerClass() {
      return new String[]{"RavenClassTransformer"};
   }

   public String getAccessTransformerClass() {
      return null;
   }

   public String getModContainerClass() {
      return null;
   }

   public String getSetupClass() {
      return null;
   }
}
