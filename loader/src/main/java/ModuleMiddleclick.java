import java.awt.AWTException;
import java.awt.Robot;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemEnderPearl;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.PlayerTickEvent;
import org.lwjgl.input.Mouse;

public class ModuleMiddleclick extends ModuleBase {
   public static boolean unusedFlag;
   public boolean buttonDown;
   public static EnumSetting onMiddleClick;
   public int previousSlot;
   public Robot robot;
   public static BooleanSetting showFriendHelp;
   public int restoreSlotDelay;

   void removeLookedAtFriend() {
      Entity var1 = mc.objectMouseOver.entityHit;
      if (var1 == null) {
         NativeGameApi.sendChatMessage("Please aim at a player/entity when removing them.");
      } else if (!ModuleAimAssist.removeFriend(var1)) {
         NativeGameApi.sendChatMessage(var1.getName() + " was not found in the friends list!");
      } else {
         NativeGameApi.sendChatMessage("Successfully removed " + var1.getName() + " from friends list!");
      }
   }

   public ModuleMiddleclick() {
      super("Middleclick", ModuleCategory.other);
      this.addSetting(showFriendHelp = new BooleanSetting("Show friend help in chat", true));
      this.addSetting(onMiddleClick = new EnumSetting("On click", MiddleClickAction.ThrowPearl));
   }

   @SubscribeEvent
   public void onPlayerTick(PlayerTickEvent var1) {
      if (NativeGameApi.isInGame()) {
         if (this.restoreSlotDelay < 4) {
            if (this.restoreSlotDelay == 3) {
               mc.thePlayer.inventory.currentItem = this.previousSlot;
            }

            this.restoreSlotDelay++;
         }

         if (Mouse.isButtonDown(2) && !this.buttonDown) {
            if (!MiddleClickAction.ThrowPearl.equals(onMiddleClick.getValue())) {
               if (!MiddleClickAction.AddFriend.equals(onMiddleClick.getValue())) {
                  if (MiddleClickAction.RemoveFriend.equals(onMiddleClick.getValue())) {
                     this.removeLookedAtFriend();
                     if (showFriendHelp.isEnabled()) {
                        this.showFriendHelpMessage();
                     }
                  }
               } else {
                  this.addLookedAtFriend();
                  if (showFriendHelp.isEnabled()) {
                     this.showFriendHelpMessage();
                  }
               }
            } else {
               for (int var2 = 0; var2 <= 8; var2++) {
                  ItemStack var3 = mc.thePlayer.inventory.getStackInSlot(var2);
                  if (var3 != null && var3.getItem() instanceof ItemEnderPearl) {
                     this.previousSlot = mc.thePlayer.inventory.currentItem;
                     mc.thePlayer.inventory.currentItem = var2;
                     this.robot.mousePress(4);
                     this.robot.mouseRelease(4);
                     this.restoreSlotDelay = 0;
                     this.buttonDown = true;
                     return;
                  }
               }
            }

            this.buttonDown = true;
         } else if (!Mouse.isButtonDown(2) && this.buttonDown) {
            this.buttonDown = false;
         }
      }
   }

   void showFriendHelpMessage() {
      if (showFriendHelp.isEnabled()) {
         NativeGameApi.sendChatMessage("Run 'help friends' in CommandLine to find out how to add, remove and view friends.");
      }
   }

   void addLookedAtFriend() {
      Entity var1 = mc.objectMouseOver.entityHit;
      if (var1 == null) {
         NativeGameApi.sendChatMessage("Please aim at a player/entity when adding them.");
      } else {
         ModuleAimAssist.addFriendEntity(var1);
         NativeGameApi.sendChatMessage("Successfully added " + var1.getName() + " to friends list.");
      }
   }

   @Override
   public void onEnable() {
      try {
         this.robot = new Robot();
      } catch (AWTException var2) {
         this.disable();
      }

      this.buttonDown = false;
      this.restoreSlotDelay = 4;
   }
}
