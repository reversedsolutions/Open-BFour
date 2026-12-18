package keystrokesmod.enums;

import keystrokesmod.module.render.TargetHUD;
import keystrokesmod.unnamed.SmoothTimer;
import keystrokesmod.unnamed.TargetHudModeSwitchMap;

public enum TargetHudMode {
   Modern,
   Legacy;

   public static TargetHudMode[] valuesCache = values();
   public static TargetHudMode[] enumValues = new TargetHudMode[]{Modern, Legacy};

   public void render(SmoothTimer var1, String var2, double var3) {
      switch (TargetHudModeSwitchMap.modeSwitchMap[this.ordinal()]) {
         case 1:
            TargetHUD.renderModern(var1, var2, var3);
            break;
         case 2:
            TargetHUD.renderLegacy(var1, var2, var3);
      }
   }
}
