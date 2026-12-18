import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;

public class ModuleRegistry {
   public List<ModuleBase> modules = new ArrayList<>();
   public static boolean initialized = false;

   public int getEnabledModulesHeight(FontRenderer var1, int var2) {
      int var3 = 0;

      for (ModuleBase var5 : this.modules) {
         if (var5.isEnabled()) {
            var3 += var1.FONT_HEIGHT + var2;
         }
      }

      return var3;
   }

   public void sortByWidthDescending() {
      this.modules.sort(ModuleRegistry::compareWidthDescending);
   }

   public int getMaxEnabledWidth(FontRenderer var1) {
      int var2 = 0;

      for (ModuleBase var4 : this.modules) {
         if (var4.isEnabled() && var1.getStringWidth(var4.getName()) > var2) {
            var2 = var1.getStringWidth(var4.getName());
         }
      }

      return var2;
   }

   public int getModuleCount() {
      return this.modules.size();
   }

   public void sortByWidthAscending() {
      this.modules.sort(Comparator.comparingInt(ModuleRegistry::getModuleWidth));
   }

   static int getModuleWidth(ModuleBase var0) {
      return Minecraft.getMinecraft().fontRendererObj.getStringWidth(var0.getName());
   }

   void addModule(ModuleBase var1) {
      this.modules.add(var1);
   }

   public ModuleBase getModuleByName(String var1) {
      if (!initialized) {
         return null;
      }

      for (ModuleBase var3 : this.modules) {
         if (var3.getName().equalsIgnoreCase(var1)) {
            return var3;
         }
      }

      return null;
   }

   static int compareWidthDescending(ModuleBase var0, ModuleBase var1) {
      return Minecraft.getMinecraft().fontRendererObj.getStringWidth(var1.getName()) - Minecraft.getMinecraft().fontRendererObj.getStringWidth(var0.getName());
   }

   public ModuleRegistry() {
      if (!initialized) {
         this.addModule(new ModuleLeftClicker());
         this.addModule(new ModuleRightClicker());
         this.addModule(new ModuleAimAssist());
         this.addModule(new ModuleBurstClicker());
         this.addModule(new ModuleClickAssist());
         this.addModule(new ModuleDelayRemover());
         this.addModule(new ModuleHitBox());
         this.addModule(new ModuleReach());
         this.addModule(new ModuleVelocity());
         this.addModule(new ModuleBhop());
         this.addModule(new ModuleBoost());
         this.addModule(new ModuleFly());
         this.addModule(new ModuleInvMove());
         this.addModule(new ModuleKeepSprint());
         this.addModule(new ModuleNoSlow());
         this.addModule(new ModuleSpeed());
         this.addModule(new ModuleSprint());
         this.addModule(new ModuleStopMotion());
         this.addModule(new ModuleTimer());
         this.addModule(new ModuleVClip());
         this.addModule(new ModuleAutoJump());
         this.addModule(new ModuleAutoPlace());
         this.addModule(new ModuleBedAura());
         this.addModule(new ModuleFallSpeed());
         this.addModule(new ModuleFastPlace());
         this.addModule(new ModuleFreecam());
         this.addModule(new ModuleNoFall());
         this.addModule(new ModuleSafeWalk());
         this.addModule(new ModuleAntiBot());
         this.addModule(new ModuleAntiShuffle());
         this.addModule(new ModuleChams());
         this.addModule(new ModuleChestEsp());
         this.addModule(new ModuleNametags());
         this.addModule(new ModulePlayerEsp());
         this.addModule(new ModuleTracers());
         this.addModule(new ModuleHud());
         this.addModule(new ModuleXray());
         this.addModule(new ModuleBridgeInfo());
         this.addModule(new ModuleDuelsStats());
         this.addModule(new ModuleMurderMystery());
         this.addModule(new ModuleSumoFences());
         this.addModule(new ModuleSlyPort());
         this.addModule(new ModuleClientNameSpoofer());
         this.addModule(new ModuleFakeChat());
         this.addModule(new ModuleNameHider());
         this.addModule(new ModuleStringEncrypt());
         this.addModule(new ModuleWaterBucket());
         this.addModule(new ModuleTerminal());
         this.addModule(new ModuleGui());
         this.addModule(new ModuleSelfDestruct());
         this.addModule(new ModuleChatLogger());
         this.addModule(new ModuleBridgeAssist());
         this.addModule(new ModuleFullbright());
         this.addModule(new ModuleUpdate());
         this.addModule(new ModuleAutoHeadHitter());
         this.addModule(new ModuleAutoTool());
         this.addModule(new ModuleBlocks());
         this.addModule(new ModuleLadders());
         this.addModule(new ModuleWeapon());
         this.addModule(new ModulePearl());
         this.addModule(new ModuleArmour());
         this.addModule(new ModuleHealing());
         this.addModule(new ModuleTrajectories());
         this.addModule(new ModuleWTap());
         this.addModule(new ModuleBlockHit());
         this.addModule(new ModuleSTap());
         this.addModule(new ModuleAutoWeapon());
         this.addModule(new ModuleBedwarsOverlay());
         this.addModule(new ModuleShiftTap());
         this.addModule(new ModuleFpsSpoof());
         this.addModule(new ModuleExplicitB9NameTags());
         this.addModule(new ModuleAutoBlock());
         this.addModule(new ModuleMiddleclick());
         initialized = true;
      }
   }

   public List<ModuleBase> getModulesByCategory(ModuleCategory var1) {
      ArrayList var2 = new ArrayList();

      for (ModuleBase var4 : this.modules) {
         if (var4.getCategory().equals(var1)) {
            var2.add(var4);
         }
      }

      return var2;
   }

   public ModuleBase getModuleByClass(Class<? extends ModuleBase> var1) {
      if (!initialized) {
         return null;
      }

      for (ModuleBase var3 : this.modules) {
         if (var3.getClass().equals(var1)) {
            return var3;
         }
      }

      return null;
   }

   static int compareWidthDescendingForSort(ModuleBase var0, ModuleBase var1) {
      return Minecraft.getMinecraft().fontRendererObj.getStringWidth(var1.getName()) - Minecraft.getMinecraft().fontRendererObj.getStringWidth(var0.getName());
   }

   public void sortModules() {
      if (!ModuleHud.alphabeticalSort.isEnabled()) {
         this.modules.sort(ModuleRegistry::compareWidthDescendingForSort);
      } else {
         this.modules.sort(Comparator.comparing(ModuleBase::getName));
      }
   }

   public List<ModuleBase> getModules() {
      return this.modules;
   }
}
