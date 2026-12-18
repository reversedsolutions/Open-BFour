import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;

public class TargetValidator {
   public static boolean isValidTarget(Entity var0, boolean var1) {
      if (var0 != null && var0 != Minecraft.getMinecraft().thePlayer) {
         EntityLivingBase var2 = null;
         if (var0 instanceof EntityLivingBase) {
            var2 = (EntityLivingBase)var0;
         }

         boolean var3 = isSameTeam(Minecraft.getMinecraft().thePlayer, var0);
         boolean var4 = !var0.isInvisible();
         return !(var0 instanceof EntityArmorStand)
            && var4
            && (
               var0 instanceof EntityPlayer && !var3 && !var1
                  || var0 instanceof EntityAnimal
                  || var0 instanceof EntityMob
                  || var0 instanceof EntityLivingBase && var2.isEntityAlive()
            );
      } else {
         return false;
      }
   }

   public static boolean isSameTeam(EntityPlayer var0, Entity var1) {
      if (var1 instanceof EntityPlayer && ((EntityPlayer)var1).getTeam() != null && var0.getTeam() != null) {
         Character var2 = var1.getDisplayName().getFormattedText().charAt(3);
         Character var3 = var0.getDisplayName().getFormattedText().charAt(3);
         Character var4 = var1.getDisplayName().getFormattedText().charAt(2);
         Character var5 = var0.getDisplayName().getFormattedText().charAt(2);
         boolean var6 = false;
         if (var2.equals(var3) && var4.equals(var5)) {
            var6 = true;
         } else {
            Character var7 = var1.getDisplayName().getFormattedText().charAt(1);
            Character var8 = var0.getDisplayName().getFormattedText().charAt(1);
            Character var9 = var1.getDisplayName().getFormattedText().charAt(0);
            Character var10 = var0.getDisplayName().getFormattedText().charAt(0);
            if (var7.equals(var8) && Character.isDigit(0) && var9.equals(var10)) {
               var6 = true;
            }
         }

         return var6;
      } else {
         return true;
      }
   }
}
