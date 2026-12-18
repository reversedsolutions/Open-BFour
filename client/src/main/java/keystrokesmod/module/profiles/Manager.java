package keystrokesmod.module.profiles;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.unnamed.ClientConfigIO;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.ProfileManager;

public class Manager extends Module {
   public static ButtonSetting openFolder;
   public static ButtonSetting loadProfiles;
   public long lastActionTime;
   public long cooldownMs = 500L;
   public static ButtonSetting createProfile;

   boolean checkCooldown() {
      long var1 = System.currentTimeMillis();
      if (ClientUtils.absDiff(this.lastActionTime, var1) >= 500L) {
         this.lastActionTime = var1;
         return true;
      } else {
         ClientUtils.sendMessage("&cYou are on cooldown.");
         return false;
      }
   }

   public Manager() {
      super("Manager", Category.profiles);
      this.addSetting(createProfile = new ButtonSetting("Create profile"));
      this.addSetting(loadProfiles = new ButtonSetting("Load profiles"));
      this.addSetting(openFolder = new ButtonSetting("Open folder"));
   }

   @Override
   public void onSettingToggle(ButtonSetting var1) {
      if (var1 != createProfile) {
         if (var1 != loadProfiles) {
            if (var1 == openFolder) {
               File var2 = new File(ClientConfigIO.rootDirectory, "profiles");

               try {
                  Desktop.getDesktop().open(var2);
               } catch (IOException var4) {
                  var2.mkdirs();
                  ClientUtils.sendMessage("&cError locating folder, recreated.");
               }
            }
         } else if (this.checkCooldown()) {
            ProfileManager.loadProfiles();
            if (!ProfileManager.profiles.isEmpty()) {
               int var5 = ProfileManager.profiles.size();
               ClientUtils.sendMessage("&7Loaded &b" + var5 + " &7profile" + (var5 != 1 ? "s." : "."));
            } else {
               ClientUtils.sendMessage("&7No profiles found.");
            }
         }
      } else if (this.checkCooldown()) {
         String var6 = ProfileManager.generateProfileName();
         if (!var6.isEmpty()) {
            if (!ProfileManager.createProfile(var6)) {
               ClientUtils.sendMessage("&cError creating profile: &b" + var6);
            } else {
               ClientUtils.sendMessage("&7Created profile: &b" + var6);
            }
         } else {
            ClientUtils.sendMessage("&cError, cannot override existing profile!");
         }
      }
   }
}
