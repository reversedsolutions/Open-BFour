package keystrokesmod.module.setting;

import java.util.Iterator;
import java.util.Map.Entry;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.Profile;
import keystrokesmod.unnamed.ProfileManager;

public class SaveProfileButton extends ButtonSetting {
   public Profile profile;

   @Override
   public void onClick() {
      super.onClick();
      Iterator var1 = ProfileManager.profiles.entrySet().iterator();

      while (var1.hasNext()) {
         Profile var2 = (Profile)((Entry)var1.next()).getKey();
         if (var2 == this.profile) {
            if (!var2.save()) {
               ClientUtils.sendMessage("&cError saving profile: &b" + var2.name);
            } else {
               ClientUtils.sendMessage("&7Saved profile: &b" + var2.name);
            }
            break;
         }
      }
   }

   public SaveProfileButton(Profile var1) {
      super("Save profile");
      this.profile = var1;
   }
}
