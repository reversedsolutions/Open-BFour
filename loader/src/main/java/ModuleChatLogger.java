import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class ModuleChatLogger extends ModuleBase {
   public File logDir;
   public String fileExtension = "txt";
   public String fileName;
   public File logFile;

   @Override
   public void onEnable() {
      DateTimeFormatter var1 = DateTimeFormatter.ofPattern("dd-MM-yyyy_HH.mm.ss");
      LocalDateTime var2 = LocalDateTime.now();
      this.fileName = var1.format(var2) + "." + this.fileExtension;
      this.logFile = new File(this.logDir, this.fileName);
      if (!this.logFile.exists()) {
         try {
            this.logFile.createNewFile();
         } catch (IOException var4) {
            var4.printStackTrace();
         }
      }

      super.onEnable();
   }

   @SubscribeEvent
   public void onChatReceived(ClientChatReceivedEvent var1) {
      try (FileWriter var2 = new FileWriter(this.logFile.getPath(), true);
           BufferedWriter var3 = new BufferedWriter(var2);
           PrintWriter var4 = new PrintWriter(var3)) {
         var4.println(var1.message.getUnformattedText());
      } catch (IOException var13) {
      }
   }

   public ModuleChatLogger() {
      super("Chat Logger", ModuleCategory.world);
      this.logDir = new File(mc.mcDataDir, "keystrokes" + File.separator + "logs");
      if (!this.logDir.exists()) {
         this.logDir.mkdir();
      }
   }
}
