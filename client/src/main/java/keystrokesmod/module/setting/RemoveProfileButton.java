package keystrokesmod.module.setting;

import java.util.Iterator;
import java.util.Map.Entry;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.Profile;
import keystrokesmod.unnamed.ProfileManager;

public class RemoveProfileButton extends ButtonSetting {
   public Profile profile;

   public RemoveProfileButton(Profile var1) {
      super("Remove profile");
      this.profile = var1;
   }

   @Override
   public void onClick() {
      Iterator var1 = ProfileManager.profiles.entrySet().iterator();

      while (var1.hasNext()) {
         Profile var2 = (Profile)((Entry)var1.next()).getKey();
         if (var2 == this.profile) {
            ProfileManager.unregisterProfile(var2, false, true);
            var1.remove();
            if (ProfileManager.selectedProfile == var2) {
               ProfileManager.selectedProfile = null;
            }

            ClientUtils.sendMessage("&7Removed profile: &b" + var2.name);
            break;
         }
      }
   }
}
