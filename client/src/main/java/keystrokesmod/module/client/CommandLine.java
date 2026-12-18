package keystrokesmod.module.client;

import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.unnamed.CommandManager;
import keystrokesmod.unnamed.SmoothTimer;

public class CommandLine extends Module {
   public static boolean visible;
   public static boolean closing;
   public static SmoothTimer animation;
   public static ButtonSetting animate;

   @Override
   public void onDisable() {
      closing = true;
      if (animation != null) {
         animation.reset();
      }

      CommandManager.resetPingCheck();
   }

   public CommandLine() {
      super("Command Line", Category.client, 0);
      this.addSetting(animate = new ButtonSetting("Animate", true));
   }

   @Override
   public void onEnable() {
      CommandManager.randomizeBackgroundColor();
      visible = true;
      closing = false;
      if (animate.getValue()) {
         (animation = new SmoothTimer(500.0F)).reset();
      }
   }
}
