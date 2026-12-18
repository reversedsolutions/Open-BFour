package keystrokesmod.unnamed;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import keystrokesmod.module.client.Settings;
import keystrokesmod.module.world.AntiBot;
import net.minecraft.entity.EntityLivingBase;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class MouseClickTracker {
   public static long lastRightClickTime = 0L;
   public static List<Long> leftClickTimes = new ArrayList<>();
   public static long lastLeftClickTime = 0L;
   public static List<Long> rightClickTimes = new ArrayList<>();

   public static void recordLeftClick() {
      leftClickTimes.add(lastLeftClickTime = System.currentTimeMillis());
   }

   @SubscribeEvent
   public void onMouseClick(MouseEvent var1) {
      if (var1.buttonstate) {
         if (var1.button != 0) {
            if (var1.button != 1) {
               if (var1.button == 2 && Settings.middleClickFriends.getValue()) {
                  EntityLivingBase var2 = PlayerUtils.getEntityInSight(100.0);
                  if (!AntiBot.isBotEntity(var2) && !PlayerUtils.addFriend(var2.getName())) {
                     PlayerUtils.removeFriend(var2.getName());
                  }
               }
            } else {
               recordRightClick();
            }
         } else {
            recordLeftClick();
            if (KeystrokesMod.debugMode) {
               ClientUtils.debugEntityInfo(PlayerUtils.getEntityInSight(100.0));
            }
         }
      }
   }

   public static int getRightCps() {
      long var0 = System.currentTimeMillis() - 1000L;
      Iterator var2 = rightClickTimes.iterator();

      while (var2.hasNext()) {
         if ((Long)var2.next() < var0) {
            var2.remove();
         }
      }

      return rightClickTimes.size();
   }

   public static void recordRightClick() {
      rightClickTimes.add(lastRightClickTime = System.currentTimeMillis());
   }

   public static int getLeftCps() {
      long var0 = System.currentTimeMillis() - 1000L;
      Iterator var2 = leftClickTimes.iterator();

      while (var2.hasNext()) {
         if ((Long)var2.next() < var0) {
            var2.remove();
         }
      }

      return leftClickTimes.size();
   }
}
