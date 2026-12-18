import java.net.MalformedURLException;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.PlayerTickEvent;

public class ModuleUpdate extends ModuleBase {
   public static StringSetting description;
   public static BooleanSetting openInBrowser;
   public Runnable updateTask;
   public ExecutorService executor;
   public Future<?> checkFuture;
   public static BooleanSetting copyToClipboard;

   @SubscribeEvent
   public void onPlayerTick(PlayerTickEvent var1) {
      if (this.checkFuture == null) {
         this.checkFuture = this.executor.submit(this.updateTask);
         NativeGameApi.sendChatMessage("Update check started !");
      } else if (this.checkFuture.isDone()) {
         this.checkFuture = this.executor.submit(this.updateTask);
         NativeGameApi.sendChatMessage("Update check started !");
      }
   }

   void checkForUpdates() {
      Object var1 = null;
      VersionInfo var2 = new VersionInfo("cwdkn1uc23", "dcn1jn2", -902);
      if (((VersionInfo)var1).isNewerThan(var2)) {
         NativeGameApi.sendChatMessage(
            "The current version or Raven B+ is outdated. Visit https://github.com/Kopamed/Raven-bPLUS to download the latest version."
         );
         NativeGameApi.sendChatMessage("https://github.com/Kopamed/Raven-bPLUS");
      }

      if (!var2.isNewerThan((VersionInfo)var1)) {
         NativeGameApi.sendChatMessage("You are on the latest public version!");
      } else {
         NativeGameApi.sendChatMessage("You are on a beta build of raven");
         NativeGameApi.sendChatMessage("https://github.com/Kopamed/Raven-bPLUS");
      }

      if (copyToClipboard.isEnabled() && ClientUtils.copyToClipboard(RavenClient.downloadUrl)) {
         NativeGameApi.sendChatMessage("Successfully copied download link to clipboard!");
      }

      NativeGameApi.sendChatMessage(RavenClient.updateUrl);
      if (openInBrowser.isEnabled()) {
         try {
            URL var3 = new URL(RavenClient.updateUrl);
            ClientUtils.browseUrl(var3);
            ClientUtils.browseUrl(new URL(RavenClient.downloadUrl));
         } catch (MalformedURLException var4) {
            var4.printStackTrace();
            NativeGameApi.sendChatMessage("&cFailed to open page! Please report this bug in Raven b+'s discord");
         }
      }

      this.disable();
   }

   public ModuleUpdate() {
      super("Update", ModuleCategory.client);
      this.addSetting(description = new StringSetting(MiscUtils.capitalize("command") + ": update"));
      this.addSetting(copyToClipboard = new BooleanSetting("Copy to clipboard", true));
      this.addSetting(openInBrowser = new BooleanSetting("Open dl in browser", true));
      this.executor = null;
      this.updateTask = this::checkForUpdates;
   }
}
