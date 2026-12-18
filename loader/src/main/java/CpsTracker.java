import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class CpsTracker {
   public static long lastLeftClick = 0L;
   public static long lastRightClick = 0L;
   public static List<Long> leftClickTimes = new ArrayList<>();
   public static List<Long> rightClickTimes = new ArrayList<>();

   public static int getLeftCps() {
      if (!NativeGameApi.isInGame()) {
         return leftClickTimes.size();
      }

      for (Long var1 : leftClickTimes) {
         if (var1 < System.currentTimeMillis() - 1000L) {
            leftClickTimes.remove(var1);
            break;
         }
      }

      return leftClickTimes.size();
   }

   @SubscribeEvent
   public void onMouseEvent(MouseEvent var1) {
      if (var1.buttonstate) {
         if (var1.button != 0) {
            if (var1.button == 1) {
               recordRightClick();
            }
         } else {
            recordLeftClick();
            if (RavenClient.debugEnabled && Minecraft.getMinecraft().objectMouseOver != null) {
               Entity var2 = Minecraft.getMinecraft().objectMouseOver.entityHit;
               if (var2 == null) {
                  return;
               }

               NativeGameApi.sendChatMessage("&7&m-------------------------");
               NativeGameApi.sendChatMessage("n: " + var2.getName());
               NativeGameApi.sendChatMessage("rn: " + var2.getName().replace("Â§", "%"));
               NativeGameApi.sendChatMessage("d: " + var2.getDisplayName().getUnformattedText());
               NativeGameApi.sendChatMessage("rd: " + var2.getDisplayName().getUnformattedText().replace("Â§", "%"));
               NativeGameApi.sendChatMessage("b?: " + ModuleAntiBot.isBot(var2));
            }
         }
      }
   }

   public static int getRightCps() {
      if (!NativeGameApi.isInGame()) {
         return leftClickTimes.size();
      }

      for (Long var1 : rightClickTimes) {
         if (var1 < System.currentTimeMillis() - 1000L) {
            rightClickTimes.remove(var1);
            break;
         }
      }

      return rightClickTimes.size();
   }

   public static void recordRightClick() {
      rightClickTimes.add(lastRightClick = System.currentTimeMillis());
   }

   public static void recordLeftClick() {
      leftClickTimes.add(lastLeftClick = System.currentTimeMillis());
   }
}
