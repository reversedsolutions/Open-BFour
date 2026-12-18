package keystrokesmod.module.movement;

import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.render.HUD;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.module.setting.TextSetting;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.ModuleManager;

public class Boost extends Module {
   public static TextSetting description;
   public int elapsedTicks;
   public static SliderSetting multiplier;
   public static SliderSetting boostTicks;
   public boolean pausedOtherModule;

   @Override
   public String getInfo() {
      return String.valueOf(boostTicks.getValueInt() - this.elapsedTicks);
   }

   @Override
   public void onUpdate() {
      if (this.elapsedTicks++ != boostTicks.getValueInt()) {
         if (boostTicks.getValueInt() - this.elapsedTicks == 9 && ModuleManager.isEnabled(ModuleManager.hud) && HUD.showModuleInfo.getValue()) {
            HUD.sortModules();
         }

         ClientUtils.setTimerSpeed((float)multiplier.getValue());
      } else {
         this.disable();
      }
   }

   public Boost() {
      super("Boost", Category.movement, 0);
      this.addSetting(description = new TextSetting("1 second = 20 ticks"));
      this.addSetting(boostTicks = new SliderSetting("Boost ticks", 15.0, 1.0, 80.0, 1.0));
      this.addSetting(multiplier = new SliderSetting("Multiplier", 2.0, 1.0, 3.0, 0.05));
   }

   @Override
   public void onEnable() {
      if (ModuleManager.isEnabled(ModuleManager.timer)) {
         this.pausedOtherModule = true;
         ModuleManager.timer.disable();
      }
   }

   @Override
   public void onDisable() {
      this.elapsedTicks = 0;
      ClientUtils.resetTimer();
      if (this.pausedOtherModule) {
         this.pausedOtherModule = false;
         ModuleManager.timer.enable();
      }
   }
}
