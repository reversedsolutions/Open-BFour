package keystrokesmod.module.movement;

import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.MathUtils;
import net.minecraft.util.BlockPos;

public class VClip extends Module {
   public static SliderSetting distance;
   public static ButtonSetting sendPackets;
   public static ButtonSetting sendMessage;

   public VClip() {
      super("VClip", Category.movement, 0);
      this.addSetting(distance = new SliderSetting("Distance", " blocks", 3.0, -20.0, 20.0, 0.5));
      this.addSetting(sendMessage = new ButtonSetting("Send message", true));
      this.addSetting(sendPackets = new ButtonSetting("Send packets", false));
   }

   @Override
   public void onEnable() {
      double var1 = distance.getValue();
      if (var1 != 0.0) {
         if (!sendPackets.getValue()) {
            mc.thePlayer.setPosition(mc.thePlayer.posX, mc.thePlayer.posY + var1, mc.thePlayer.posZ);
         } else {
            Teleport.teleportTo(new BlockPos(mc.thePlayer.posX, mc.thePlayer.posY + var1, mc.thePlayer.posZ), false);
         }

         if (sendMessage.getValue()) {
            ClientUtils.sendMessage(
               "&7Teleported you " + (!(var1 > 0.0) ? "downwards" : "upwards") + " &b" + MathUtils.formatNumber(var1, false) + " &7blocks."
            );
         }
      }

      this.disable();
   }
}
