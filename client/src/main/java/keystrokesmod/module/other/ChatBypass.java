package keystrokesmod.module.other;

import java.util.Arrays;
import java.util.List;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.TextSetting;
import keystrokesmod.unnamed.PacketUtils;
import net.minecraft.network.play.client.C01PacketChatMessage;

public class ChatBypass extends Module {
   public static List<String> filteredWords;
   public static TextSetting description;
   public static ButtonSetting onlyFilterKnownWords;
   public static List<String> filterCommands;

   public static boolean processChatMessage(String var0) {
      String[] var1 = splitCommand(var0);
      if (var1 != null && !var1[1].isEmpty()) {
         var0 = var1[1];
         if (!onlyFilterKnownWords.getValue()) {
            var0 = obfuscateText(var0);
         } else {
            StringBuilder var2 = new StringBuilder();
            String[] var3 = var0.split(" ");

            for (String var7 : var3) {
               String var8 = var7.toLowerCase();

               for (String var10 : filteredWords) {
                  int var11 = var8.indexOf(var10.toLowerCase());
                  if (var11 != -1) {
                     String var12 = var7.substring(var11, var11 + var10.length());
                     String var13 = obfuscateText(var12);
                     var7 = var7.substring(0, var11) + var13 + var7.substring(var11 + var10.length());
                  }
               }

               var2.append(var7).append(" ");
            }

            var0 = var2.toString().trim();
         }

         if (var1[0] != null) {
            var0 = var1[0] + " " + var0;
         }

         PacketUtils.sendClientPacket(new C01PacketChatMessage(var0));
         return true;
      } else {
         return false;
      }
   }

   static String obfuscateText(String var0) {
      return var0.replace("a", "á")
         .replace("e", "é")
         .replace("i", "¡")
         .replace("o", "ó")
         .replace("u", "ú")
         .replace("y", "ÿ")
         .replace("A", "Á")
         .replace("E", "É")
         .replace("I", "¡")
         .replace("O", "Ó")
         .replace("U", "Ú")
         .replace("Y", "ÿ");
   }

   @Override
   public void onEnable() {
      filteredWords = Arrays.asList(
         "anal",
         "beaner",
         "bestiality",
         "blowjob",
         "cameltoe",
         "chink",
         "clit",
         "cock",
         "coon",
         "cunnilingus",
         "cunt",
         "dick",
         "dildo",
         "dilf",
         "dyke",
         "ejaculate",
         "ejaculati",
         "fag",
         "foreskin",
         "gilf",
         "hentai",
         "jerkoff",
         "jizz",
         "kike",
         "kill yourself",
         "kill urself",
         "kys",
         "loli",
         "masturbate",
         "masturbati",
         "milf",
         "nazi",
         "nigga",
         "nigger",
         "orgy",
         "pedo",
         "penis",
         "porn",
         "pussy",
         "rape",
         "raping",
         "redtube",
         "retard",
         "schlong",
         "shemale",
         "sex",
         "swastika",
         "tits",
         "titties",
         "trannie",
         "tranny",
         "vagina",
         "whore",
         "xhamster",
         "xvideos",
         "arse",
         "ass",
         "bastard",
         "bitch",
         "boob",
         "douche",
         "fuck",
         "hitler",
         "shit",
         "twat",
         "wank"
      );
      filterCommands = Arrays.asList("ac", "achat", "pc", "pchat", "gc", "gchat", "shout", "msg", "message", "r", "reply", "t", "tell", "w", "whisper");
   }

   @Override
   public void onDisable() {
      filteredWords = null;
   }

   static String[] splitCommand(String var0) {
      if (var0.startsWith("/")) {
         if (!isFilteredCommand(var0)) {
            return null;
         }

         int var1 = var0.indexOf(" ");
         if (var1 != -1) {
            return new String[]{var0.substring(0, var1), var0.substring(var1 + 1)};
         }
      }

      return new String[]{null, var0};
   }

   static boolean isFilteredCommand(String var0) {
      for (String var2 : filterCommands) {
         String var3 = "/" + var2 + " ";
         if (var0.startsWith(var3)) {
            return true;
         }
      }

      return false;
   }

   public ChatBypass() {
      super("Chat Bypass", Category.other, 0);
      this.addSetting(description = new TextSetting("Substitutes common letters."));
      this.addSetting(onlyFilterKnownWords = new ButtonSetting("Only filter known words", true));
   }
}
