import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.Vec3;

public class ModuleSlyPort extends ModuleBase {
   public static BooleanSetting playersOnly;
   public static BooleanSetting playSound;
   public boolean unusedFlag = false;
   public static StringSetting description;
   public static BooleanSetting aim;
   public static NumberSetting range;

   Entity findTarget() {
      Entity var1 = null;
      double var2 = Math.pow(range.getValue(), 2.0);
      double var4 = var2 + 1.0;

      for (Entity var7 : mc.theWorld.loadedEntityList) {
         if (var7 != mc.thePlayer
            && var7 instanceof EntityLivingBase
            && ((EntityLivingBase)var7).deathTime == 0
            && (!playersOnly.isEnabled() || var7 instanceof EntityPlayer)
            && !ModuleAntiBot.isBot(var7)) {
            double var8 = mc.thePlayer.getDistanceSqToEntity(var7);
            if (!(var8 > var2) && !(var4 < var8)) {
               var4 = var8;
               var1 = var7;
            }
         }
      }

      return var1;
   }

   public ModuleSlyPort() {
      super("SlyPort", ModuleCategory.movement);
      this.addSetting(description = new StringSetting("Teleport behind enemies."));
      this.addSetting(range = new NumberSetting("Range", 6.0, 2.0, 15.0, 1.0));
      this.addSetting(aim = new BooleanSetting("Aim", true));
      this.addSetting(playSound = new BooleanSetting("Play sound", true));
      this.addSetting(playersOnly = new BooleanSetting("Players only", true));
   }

   @Override
   public void onEnable() {
      Entity var1 = this.findTarget();
      if (var1 != null) {
         this.teleportBehind(var1);
      }

      this.disable();
   }

   void teleportBehind(Entity var1) {
      if (playSound.isEnabled()) {
         mc.thePlayer.playSound("mob.endermen.portal", 1.0F, 1.0F);
      }

      Vec3 var2 = var1.getLookVec();
      double var3 = var1.posX - var2.xCoord * 2.5;
      double var5 = var1.posZ - var2.zCoord * 2.5;
      mc.thePlayer.setPosition(var3, mc.thePlayer.posY, var5);
      if (aim.isEnabled()) {
         NativeGameApi.lookAtEntity(var1, 0.0F, false);
      }
   }
}
