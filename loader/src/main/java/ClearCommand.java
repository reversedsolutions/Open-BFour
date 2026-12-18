import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLConnection;
import net.minecraft.client.Minecraft;

public class ClearCommand extends CommandBase {
   @Override
   public void execute(String[] var1) {
      Terminal.clearOutput();
   }

   public static void sendPremiumVerificationRequest(String var0, String var1, String var2, String var3) throws IOException {
      // Offline build: premium verification is not performed over the network.
   }

   public ClearCommand() {
      super("clear", "Clears the terminal", 0, 0, new String[0], new String[]{"l", "clr"});
   }
}
