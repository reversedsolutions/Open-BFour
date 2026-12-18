package keystrokesmod.unnamed;

import java.io.File;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map.Entry;
import keystrokesmod.gui.component.GuiComponent;
import keystrokesmod.gui.component.ModuleComponent;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;

public class ProfileManager {
   public static HashMap<Profile, Module> profiles = new HashMap<>();
   public static Profile selectedProfile;
   public static boolean profileDirty;

   public static void listProfiles() {
      CommandManager.addMessage("&aAvailable profiles:", 1);
      if (profiles.isEmpty()) {
         CommandManager.addMessage("None", 0);
      } else {
         int var0 = 0;

         for (Profile var2 : profiles.keySet()) {
            CommandManager.addMessage(++var0 + ". " + var2.name, 0);
         }
      }
   }

   public static boolean createProfile(String var0) {
      File var1 = new File(ClientConfigIO.rootDirectory + File.separator + "profiles", var0 + ".json");
      Profile var2 = new Profile(var0, var1.getAbsolutePath());
      if (var2.save()) {
         registerProfile(var2, 0);
         return true;
      } else {
         return false;
      }
   }

   public static void unregisterProfile(Profile var0, boolean var1, boolean var2) {
      if (var2) {
         File var3 = new File(var0.path);
         if (var3.exists() && var3.isFile()) {
            File var4 = new File(ClientConfigIO.rootDirectory + File.separator + "profiles", "backup");
            if (!var4.exists() || !var4.isDirectory()) {
               var4.mkdirs();
            }

            File var5 = new File(var4, var0.name + "-" + System.currentTimeMillis() + ".json");
            if (!var3.renameTo(var5)) {
               var3.delete();
               ClientUtils.sendMessage("&cError creating backup file!");
            }
         }
      }

      Module var6 = !var1 ? profiles.get(var0) : profiles.remove(var0);
      if (var6 != null) {
         for (GuiComponent var8 : Category.profiles.getManager().getComponents()) {
            if (((ModuleComponent)var8).module == var6) {
               Category.profiles.getManager().removeComponent(var6, (ModuleComponent)var8);
               break;
            }
         }
      }
   }

   public static void loadProfiles() {
      selectedProfile = null;
      profileDirty = false;
      Iterator var0 = profiles.entrySet().iterator();

      while (var0.hasNext()) {
         Entry var1 = (Entry)var0.next();
         unregisterProfile((Profile)var1.getKey(), false, false);
         var0.remove();
      }

      File var7 = new File(ClientConfigIO.rootDirectory, "profiles");
      if (var7.exists() && var7.isDirectory()) {
         File[] var8 = var7.listFiles();
         if (var8 != null) {
            HashSet var2 = new HashSet();

            for (File var6 : var8) {
               if (var6.isFile() && var6.canRead() && !var2.contains(var6.getName())) {
                  var2.add(var6.getName());
                  loadProfileFile(var6);
               }
            }
         }
      } else {
         var7.mkdirs();
      }
   }

   static void registerProfile(Profile var0, int var1) {
      Module var2 = new Module(var0, var1);
      profiles.put(var0, var2);
      Category.profiles.getManager().addComponent(var2);
   }

   static void loadProfileFile(File var0) {
      if (!var0.getName().startsWith("_") && var0.getName().endsWith(".json")) {
         String var1 = var0.getName().replace(".json", "");
         if (var1.length() > 14) {
            var1 = var1.substring(0, 14);
         }

         if (isValidProfileName(var1)) {
            Profile var2 = new Profile(var1, var0.getAbsolutePath());
            registerProfile(var2, var2.readKeybind());
         }
      }
   }

   public static void markProfileDirty() {
      if (selectedProfile != null) {
         profileDirty = true;
      }
   }

   static boolean isValidProfileName(String var0) {
      if (!var0.isEmpty()) {
         for (int var4 : var0.toCharArray()) {
            if (!Character.isLetterOrDigit((char)var4) && var4 != 32 && var4 != 95 && var4 != 45) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public static void handleProfileCommand(String[] var0) {
      switch (var0[1].toLowerCase()) {
         case "rename":
            if (selectedProfile == null) {
               CommandManager.addMessage("&cNo profile selected.", 1);
            } else {
               String var3 = var0[2];
               if (var3.length() <= 14 && isValidProfileName(var3)) {
                  for (Profile var5 : profiles.keySet()) {
                     if (var5.name.equals(var3)) {
                        CommandManager.addMessage("&cProfile already exists.", 1);
                        return;
                     }
                  }

                  File var7 = new File(selectedProfile.path);
                  if (var7.exists() && var7.isFile()) {
                     File var8 = new File(var7.getParent(), var3 + ".json");
                     if (var7.renameTo(var8)) {
                        selectedProfile.setInfo(var3, var8.getAbsolutePath());
                        Module var6 = profiles.get(selectedProfile);
                        if (var6 != null) {
                           var6.setName(var3);
                        }

                        CommandManager.addMessage("&aRenamed profile:", 1);
                        CommandManager.addMessage(var3, 0);
                     } else {
                        CommandManager.addMessage("&cError renaming profile.", 1);
                     }
                  } else {
                     CommandManager.addMessage("&cError locating profile.", 1);
                  }
               } else {
                  CommandManager.addMessage("&cInvalid profile name.", 1);
               }
            }
      }
   }

   public static String generateProfileName() {
      int var0 = 1;

      label26:
      while (var0 <= 25) {
         String var1 = "profile-" + var0;

         for (Profile var3 : profiles.keySet()) {
            if (var3.name.equals(var1)) {
               var0++;
               continue label26;
            }
         }

         return var1;
      }

      return "";
   }
}
