package keystrokesmod.module.client;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Base64;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import keystrokesmod.enums.AssistantPersona;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.module.setting.TextSetting;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.HttpUtils;
import keystrokesmod.unnamed.KeystrokesMod;
import keystrokesmod.unnamed.ModuleManager;
import keystrokesmod.unnamed.PlayerUtils;
import keystrokesmod.unnamed.RenderUtils;
import keystrokesmod.unnamed.SessionCache;
import net.minecraft.client.gui.ScaledResolution;

public class Assistant extends Module {
   public static SliderSetting assistant;
   public static long lastAskTime;
   public static AtomicBoolean thinking = new AtomicBoolean();
   public static AssistantPersona assistantPersona = AssistantPersona.Daisy;
   public static TextSetting description;

   public static String requestCompletion(String var0) {
      // Offline build: assistant requests never leave the client.
      return "Offline mode is active; the external AI service is not used.";
   }

   public static void renderThinkingIndicator() {
      if (thinking.get() && PlayerUtils.canRenderHud()) {
         String var0 = assistantPersona.formattedColorCode + assistantPersona.displayName + "§" + "7 is thinking" + RenderUtils.getLoadingDots(300L);
         ScaledResolution var1 = new ScaledResolution(mc);
         int var2 = var1.getScaledWidth() / 2 - mc.fontRendererObj.getStringWidth(var0) / 2;
         int var3 = var1.getScaledHeight() / 2 - 20;
         mc.fontRendererObj.drawString(var0, var2, var3, -1, true);
      }
   }

   public static void sendAssistantRequest(String var0) {
      String var1 = requestCompletion(var0);
      if (!var1.isEmpty()) {
         assistantPersona.send(var1);
         ClientUtils.playPlingSound(1.0F, assistantPersona.soundPitch);
      } else {
         ClientUtils.sendModuleMessage(ModuleManager.assistant, "&cThere was an error.");
      }

      thinking.set(false);
   }

   public static String getMessageColor() {
      return "&e";
   }

   public static boolean handleAskCommand(String var0) {
      if (var0.startsWith("-ask")) {
         if (var0.length() <= "-ask".length() + 1 || var0.charAt(4) != ' ') {
            ClientUtils.sendModuleMessage(ModuleManager.assistant, "&cInvalid syntax, use &e-ask [text]");
            return true;
         }

         if (!thinking.get()) {
            long var1 = System.currentTimeMillis();
            long var3 = ClientUtils.absDiff(lastAskTime, var1);
            if (var3 >= 20000L) {
               String var5 = sanitizePrompt(var0.substring("-ask".length() + 1));
               if (var5.length() < 10) {
                  ClientUtils.sendModuleMessage(ModuleManager.assistant, "&cYour message is too short.");
                  return true;
               } else if (var5.length() <= 250) {
                  ClientUtils.sendMessage("&b" + KeystrokesMod.username + "&7: \"" + var5 + "\"");
                  lastAskTime = var1;
                  thinking.set(true);
                  KeystrokesMod.getExecutorService().execute(() -> sendAssistantRequest(var5));
                  return true;
               } else {
                  ClientUtils.sendModuleMessage(ModuleManager.assistant, "&cYour message is too long.");
                  return true;
               }
            } else {
               ClientUtils.sendModuleMessage(ModuleManager.assistant, "&cYou are on cooldown for " + ClientUtils.round((20000L - var3) / 1000.0, 1) + "s.");
               return true;
            }
         } else {
            ClientUtils.sendModuleMessage(ModuleManager.assistant, "&cYou already asked a question, please wait for a response.");
            return true;
         }
      } else {
         return false;
      }
   }

   public Assistant() {
      super("Assistant", Category.client);
      this.addSetting(description = new TextSetting(ClientUtils.translateColors("Use &e-ask [text]&r, 20s cooldown.")));
      this.addSetting(assistant = new SliderSetting("Assistant", AssistantPersona.valuesCache, Enum::name, assistantPersona.ordinal()));
   }

   public static String sanitizePrompt(String var0) {
      return var0.replace("`", "").replace("'", "").replace("\"", "");
   }

   @Override
   public void onSettingsChanged() {
      assistantPersona = AssistantPersona.valuesCache[assistant.getValueInt()];
   }
}
