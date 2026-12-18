import net.minecraft.client.Minecraft;

public class ModuleFly extends ModuleBase {
   public static NumberSetting speed;
   public static StringSetting modeDescription;
   public static NumberSetting mode;
   public VanillaFlyHelper vanillaFlyHandler = new VanillaFlyHelper();
   public GlideMotionHelper glideFlyHandler = new GlideMotionHelper(this);

   static Minecraft getMinecraftForYaw() {
      return mc;
   }

   static Minecraft getMinecraftForMotionX() {
      return mc;
   }

   static Minecraft getMinecraftForCollision() {
      return mc;
   }

   @Override
   public void refreshSettings() {
      switch ((int)mode.getValue()) {
         case 1:
            modeDescription.setValue("Mode: Vanilla");
            break;
         case 2:
            modeDescription.setValue("Mode: Glide");
      }
   }

   static Minecraft getMinecraftForFlying() {
      return mc;
   }

   @Override
   public void onPlayerUpdate() {
      switch ((int)mode.getValue()) {
         case 1:
            this.vanillaFlyHandler.maintainFlight();
            break;
         case 2:
            this.glideFlyHandler.onUpdate();
      }
   }

   @Override
   public void onEnable() {
      switch ((int)mode.getValue()) {
         case 1:
            this.vanillaFlyHandler.onEnable();
            break;
         case 2:
            this.glideFlyHandler.onEnable();
      }
   }

   static Minecraft getMinecraftForMotionZ() {
      return mc;
   }

   static Minecraft getMinecraftForMoveForward() {
      return mc;
   }

   static Minecraft getMinecraftForMotionY() {
      return mc;
   }

   static Minecraft getMinecraftForGroundCheck() {
      return mc;
   }

   static Minecraft getMinecraftForFlySpeed() {
      return mc;
   }

   static Minecraft getMinecraftForGround() {
      return mc;
   }

   static Minecraft getMinecraftForJump() {
      return mc;
   }

   public ModuleFly() {
      super("Fly", ModuleCategory.movement);
      this.addSetting(mode = new NumberSetting("Value", 1.0, 1.0, 2.0, 1.0));
      this.addSetting(modeDescription = new StringSetting("Mode: Vanilla"));
      this.addSetting(speed = new NumberSetting("Speed", 2.0, 1.0, 5.0, 0.1));
   }

   @Override
   public void onDisable() {
      switch ((int)mode.getValue()) {
         case 1:
            this.vanillaFlyHandler.disableFlight();
            break;
         case 2:
            this.glideFlyHandler.reset();
      }
   }
}
