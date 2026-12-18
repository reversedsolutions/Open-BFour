package keystrokesmod.unnamed;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.stream.JsonWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import keystrokesmod.module.Module;
import keystrokesmod.module.client.Settings;
import keystrokesmod.module.movement.Sprint;
import keystrokesmod.module.render.HUD;
import keystrokesmod.module.render.TargetHUD;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.Setting;
import keystrokesmod.module.setting.SliderSetting;

public class Profile {
   public String name;
   public String path;

   public boolean load() {
      File var1 = new File(this.path);
      if (var1.exists() && var1.isFile() && var1.canRead()) {
         ProfileManager.selectedProfile = null;
         ProfileManager.profileDirty = false;

         for (Module var3 : ModuleManager.modules) {
            if (var3.isEnabled() && var3 != ModuleManager.commandLine) {
               var3.disable();
            }
         }

         try (FileReader var30 = new FileReader(var1)) {
            JsonObject var4 = new JsonParser().parse(var30).getAsJsonObject();

            for (JsonElement var7 : var4.getAsJsonArray("modules")) {
               JsonObject var8 = var7.getAsJsonObject();
               String var9 = ApiUtils.getString(var8, "name");

               for (Module var11 : ModuleManager.modules) {
                  if (var11.getConfigName().equals(var9)) {
                     Boolean var12 = ApiUtils.getBoolean(var8, "enabled");
                     int var13 = ApiUtils.getInt(var8, "keybind");
                     var11.setKeybind(var13);
                     Boolean var14 = ApiUtils.getBoolean(var8, "hidden");
                     if (var14 != null) {
                        var11.setHidden(var14);
                     }

                     if (var11 != ModuleManager.hud) {
                        if (var11 != ModuleManager.targetHud) {
                           if (var11 == ModuleManager.sprint) {
                              Integer var15 = ApiUtils.getIntOrNull(var8, "posX");
                              Integer var16 = ApiUtils.getIntOrNull(var8, "posY");
                              if (var15 != null) {
                                 Sprint.textX = var15;
                              }

                              if (var16 != null) {
                                 Sprint.textY = var16;
                              }

                              String var17 = ApiUtils.getString(var8, "text");
                              if (!var17.isEmpty()) {
                                 Sprint.setHudText(var17);
                              }
                           }
                        } else {
                           Integer var32 = ApiUtils.getIntOrNull(var8, "posX");
                           Integer var35 = ApiUtils.getIntOrNull(var8, "posY");
                           if (var32 != null) {
                              TargetHUD.posX = var32;
                           }

                           if (var35 != null) {
                              TargetHUD.posY = var35;
                           }
                        }
                     } else {
                        Integer var33 = ApiUtils.getIntOrNull(var8, "posX");
                        Integer var36 = ApiUtils.getIntOrNull(var8, "posY");
                        if (var33 != null) {
                           HUD.posX = var33;
                        }

                        if (var36 != null) {
                           HUD.posY = var36;
                        }
                     }

                     for (Setting var37 : var11.getSettings()) {
                        if (!(var37 instanceof SliderSetting)) {
                           if (var37 instanceof ButtonSetting) {
                              Boolean var38 = ApiUtils.getBoolean(var8, var37.getName());
                              if (var38 != null) {
                                 ((ButtonSetting)var37).setValue(var38);
                              }
                           }
                        } else {
                           Double var39 = ApiUtils.getDouble(var8, var37.getName());
                           if (var39 != null) {
                              SliderSetting var18 = (SliderSetting)var37;
                              if (!var18.hasValueNames()) {
                                 var18.setValue(var39);
                              } else {
                                 var18.setValueClamped(var39);
                              }
                           }
                        }
                     }

                     var11.onSettingsChanged();
                     if (var12 != null && var12 && !var11.isEnabled() && !Settings.disableModulesOnLoad.getValue() && var11 != ModuleManager.commandLine) {
                        var11.enable();
                     }
                     break;
                  }
               }
            }

            ProfileManager.selectedProfile = this;
            return true;
         } catch (Exception var29) {
         }
      }

      return false;
   }

   public void setInfo(String var1, String var2) {
      this.name = var1;
      this.path = var2;
   }

   public int readKeybind() {
      int var1 = 0;
      File var2 = new File(this.path);
      if (var2.exists() && var2.isFile() && var2.canRead()) {
         try (FileReader var3 = new FileReader(var2)) {
            JsonObject var5 = new JsonParser().parse(var3).getAsJsonObject();
            var1 = ApiUtils.getInt(var5, "keybind");
         } catch (IOException var17) {
         }
      }

      return var1;
   }

   public Profile(String var1, String var2) {
      this.setInfo(var1, var2);
   }

   public boolean save() {
      try {
         File var1 = new File(this.path);
         if (!var1.exists() || !var1.isFile()) {
            var1.createNewFile();
         }

         try (JsonWriter var2 = new JsonWriter(new FileWriter(var1, false))) {
            var2.setIndent("    ");
            var2.beginObject();
            Module var4 = ProfileManager.profiles.get(this);
            var2.name("keybind").value(var4 == null ? 0L : var4.getKeybind());
            var2.name("modules");
            var2.beginArray();

            for (Module var6 : ModuleManager.modules) {
               if (!var6.hasProfile() && var6 != ModuleManager.profileManager && var6 != ModuleManager.scriptsManager) {
                  var2.beginObject();
                  var2.name("name").value(var6.getConfigName());
                  var2.name("enabled").value(var6.isEnabled());
                  var2.name("hidden").value(var6.isHidden());
                  var2.name("keybind").value(var6.getKeybind());
                  if (var6 != ModuleManager.hud) {
                     if (var6 != ModuleManager.targetHud) {
                        if (var6 == ModuleManager.sprint) {
                           var2.name("posX").value(Sprint.textX);
                           var2.name("posY").value(Sprint.textY);
                           var2.name("text").value(Sprint.getConfigText());
                        }
                     } else {
                        var2.name("posX").value(TargetHUD.posX);
                        var2.name("posY").value(TargetHUD.posY);
                     }
                  } else {
                     var2.name("posX").value(HUD.posX);
                     var2.name("posY").value(HUD.posY);
                  }

                  for (Setting var8 : var6.getSettings()) {
                     if (!(var8 instanceof SliderSetting)) {
                        if (var8 instanceof ButtonSetting && var8 != Settings.disableModulesOnLoad && !((ButtonSetting)var8).isDisabled()) {
                           var2.name(var8.getName()).value(((ButtonSetting)var8).getValue());
                        }
                     } else {
                        var2.name(var8.getName()).value(((SliderSetting)var8).getValue());
                     }
                  }

                  var2.endObject();
               }
            }

            var2.endArray();
            var2.endObject().flush();
         }

         ProfileManager.selectedProfile = this;
         ProfileManager.profileDirty = false;
         return true;
      } catch (Exception var19) {
         return false;
      }
   }

}
