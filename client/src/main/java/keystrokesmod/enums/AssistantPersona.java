package keystrokesmod.enums;

import keystrokesmod.module.client.Assistant;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.KeystrokesMod;

public enum AssistantPersona {
   Jamal("Jamal", "&6", 0.8F),
   Daisy("Daisy", "&d", 2.5F),
   Simon("Simon", "&3", 1.0F);

   public static AssistantPersona[] valuesCache = values();
   public String colorCode;
   public float soundPitch;
   public String displayName;
   public String formattedColorCode;
   public static AssistantPersona[] enumValues = new AssistantPersona[]{AssistantPersona.Daisy, Jamal, AssistantPersona.Simon};

   public void send(String var1) {
      var1 = var1.replace(KeystrokesMod.username, "&b" + KeystrokesMod.username + Assistant.getMessageColor());
      ClientUtils.sendMessage(this.colorCode + this.displayName + "&7: " + Assistant.getMessageColor() + var1);
   }

    AssistantPersona(String var3, String var4, float var5) {
      this.displayName = var3;
      this.colorCode = var4;
      this.formattedColorCode = ClientUtils.translateColors(var4);
      this.soundPitch = var5;
   }
}
