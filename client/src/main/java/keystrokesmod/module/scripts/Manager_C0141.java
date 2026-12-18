package keystrokesmod.module.scripts;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.unnamed.ClientConfigIO;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.KeystrokesMod;
import keystrokesmod.unnamed.ScriptManager;
import net.minecraft.event.ClickEvent;
import net.minecraft.event.ClickEvent.Action;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatStyle;

public class Manager_C0141 extends Module {
   public long cooldownMs = 500L;
   public static ButtonSetting loadScripts;
   public static ButtonSetting openFolder;
   public long lastLoadTime;
   public static ButtonSetting viewDocumentation;
   public static JavaCompiler javaCompiler = ToolProvider.getSystemJavaCompiler();

   public Manager_C0141() {
      super("Manager", Category.scripts);
      this.addSetting(loadScripts = new ButtonSetting("Load scripts"));
      this.addSetting(openFolder = new ButtonSetting("Open folder"));
      this.addSetting(viewDocumentation = new ButtonSetting("View documentation"));
   }

   @Override
   public void onSettingToggle(ButtonSetting var1) {
      if (var1 != loadScripts) {
         if (var1 != openFolder) {
            if (var1 == viewDocumentation) {
               if (!KeystrokesMod.documentationUrl.isEmpty()) {
                  ChatComponentText var2 = new ChatComponentText(ClientUtils.translateColors("&7[&dR&7]&r &7Scripting API docs: "));
                  ChatComponentText var3 = new ChatComponentText(ClientUtils.translateColors("&b" + KeystrokesMod.documentationUrl));
                  ChatStyle var4 = new ChatStyle();
                  var4.setChatClickEvent(new ClickEvent(Action.OPEN_URL, KeystrokesMod.documentationUrl));
                  var3.setChatStyle(var4);
                  mc.thePlayer.addChatMessage(var2.appendSibling(var3));
               } else {
                  ClientUtils.sendMessage("&cError retrieving API docs!");
               }
            }
         } else {
            File var6 = new File(ClientConfigIO.rootDirectory, "scripts");

            try {
               Desktop.getDesktop().open(var6);
            } catch (IOException var5) {
               var6.mkdirs();
               ClientUtils.sendMessage("&cError locating folder, recreated.");
            }
         }
      } else if (javaCompiler == null) {
         ClientUtils.sendMessage("&cCompiler error, JDK not found!");
      } else if (!ScriptManager.scriptsLoading) {
         long var7 = System.currentTimeMillis();
         if (ClientUtils.absDiff(this.lastLoadTime, var7) <= 500L) {
            ClientUtils.sendMessage("&cYou are on cooldown.");
         } else {
            this.lastLoadTime = var7;
            ScriptManager.loadScripts();
            if (!ScriptManager.scripts.isEmpty()) {
               int var8 = ScriptManager.scripts.size();
               ClientUtils.sendMessage(
                  "&7Loaded &b"
                     + var8
                     + " &7script"
                     + (var8 != 1 ? "s" : "")
                     + " in &b"
                     + ClientUtils.round(ClientUtils.elapsedSince(this.lastLoadTime) / 1000.0, 1)
                     + "&7s."
               );
            } else {
               ClientUtils.sendMessage("&7No scripts found.");
            }
         }
      } else {
         ClientUtils.sendMessage("&cScripts are still loading...");
      }
   }
}
