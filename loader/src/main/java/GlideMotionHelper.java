public class GlideMotionHelper {
   public boolean jumped;
   public ModuleFly module;

   public void onUpdate() {
      if (ModuleFly.getMinecraftForMoveForward().thePlayer.movementInput.moveForward > 0.0F) {
         if (this.jumped) {
            if (ModuleFly.getMinecraftForGround().thePlayer.onGround || ModuleFly.getMinecraftForCollision().thePlayer.isCollidedHorizontally) {
               this.module.disable();
               return;
            }

            double var1 = 1.94 * ModuleFly.speed.getValue();
            double var3 = Math.toRadians(ModuleFly.getMinecraftForYaw().thePlayer.rotationYaw + 90.0F);
            ModuleFly.getMinecraftForMotionX().thePlayer.motionX = var1 * Math.cos(var3);
            ModuleFly.getMinecraftForMotionZ().thePlayer.motionZ = var1 * Math.sin(var3);
         } else {
            this.jumped = true;
            if (ModuleFly.getMinecraftForGroundCheck().thePlayer.onGround) {
               ModuleFly.getMinecraftForJump().thePlayer.jump();
            }
         }
      }
   }

   public void reset() {
      this.jumped = false;
   }

   public GlideMotionHelper(ModuleFly var1) {
      super();
      this.module = var1;
      this.jumped = false;
   }

   public void onEnable() {
   }
}
