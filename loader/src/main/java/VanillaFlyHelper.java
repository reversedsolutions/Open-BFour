import net.minecraft.client.Minecraft;

public class VanillaFlyHelper {
   public float defaultFlySpeed = 0.05F;

   public void maintainFlight() {
      ModuleFly.getMinecraftForMotionY().thePlayer.motionY = 0.0;
      ModuleFly.getMinecraftForFlySpeed().thePlayer.capabilities.setFlySpeed((float)(0.05000000074505806 * ModuleFly.speed.getValue()));
      ModuleFly.getMinecraftForFlying().thePlayer.capabilities.isFlying = true;
   }

   public void onEnable() {
   }

   public void disableFlight() {
      if (Minecraft.getMinecraft().thePlayer != null) {
         if (Minecraft.getMinecraft().thePlayer.capabilities.isFlying) {
            Minecraft.getMinecraft().thePlayer.capabilities.isFlying = false;
         }

         Minecraft.getMinecraft().thePlayer.capabilities.setFlySpeed(0.05F);
      }
   }
}
