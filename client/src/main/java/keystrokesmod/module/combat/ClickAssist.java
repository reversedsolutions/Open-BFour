package keystrokesmod.module.combat;

import java.awt.AWTException;
import java.awt.Robot;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.module.setting.TextSetting;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.MouseClickTracker;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.input.Mouse;

public class ClickAssist extends Module {
   public static TextSetting description;
   public static ButtonSetting leftClick;
   public static ButtonSetting rightClick;
   public static ButtonSetting blocksOnly;
   public static ButtonSetting onlyWhileTargeting;
   public Robot robot;
   public static ButtonSetting above5Cps;
   public static ButtonSetting disableInCreative;
   public boolean leftPressed;
   public static SliderSetting chanceLeft;
   public static ButtonSetting weaponOnly;
   public static SliderSetting chanceRight;
   public boolean rightPressed;

   @SubscribeEvent(priority = EventPriority.HIGH)
   public void onMouseEvent(MouseEvent var1) {
      if (var1.button >= 0 && var1.buttonstate && ClientUtils.isInGame()) {
         if (!disableInCreative.getValue() || !mc.thePlayer.capabilities.isCreativeMode) {
            if (mc.currentScreen == null && !mc.thePlayer.isEating()) {
               if (var1.button == 0 && leftClick.getValue()) {
                  if (!this.leftPressed) {
                     if (weaponOnly.getValue() && !ClientUtils.isHoldingWeapon()) {
                        return;
                     }

                     if (onlyWhileTargeting.getValue() && (mc.objectMouseOver == null || mc.objectMouseOver.entityHit == null)) {
                        return;
                     }

                     if (chanceLeft.getValue() != 100.0) {
                        double var5 = Math.random();
                        if (var5 >= chanceLeft.getValue() / 100.0) {
                           this.releaseMouseButton(0);
                           return;
                        }
                     }

                     this.robot.mouseRelease(16);
                     this.robot.mousePress(16);
                     this.leftPressed = true;
                  } else {
                     this.leftPressed = false;
                  }
               } else if (var1.button == 1 && rightClick.getValue()) {
                  if (!this.rightPressed) {
                     if (blocksOnly.getValue()) {
                        ItemStack var2 = mc.thePlayer.getHeldItem();
                        if (var2 == null || !(var2.getItem() instanceof ItemBlock)) {
                           this.releaseMouseButton(1);
                           return;
                        }
                     }

                     if (above5Cps.getValue() && MouseClickTracker.getRightCps() <= 5) {
                        this.releaseMouseButton(1);
                        return;
                     }

                     if (chanceRight.getValue() != 100.0) {
                        double var4 = Math.random();
                        if (var4 >= chanceRight.getValue() / 100.0) {
                           this.releaseMouseButton(1);
                           return;
                        }
                     }

                     this.robot.mouseRelease(4);
                     this.robot.mousePress(4);
                     this.rightPressed = true;
                  } else {
                     this.rightPressed = false;
                  }
               }

               this.releaseMouseButton(0);
               this.releaseMouseButton(1);
            } else {
               this.releaseMouseButton(0);
               this.releaseMouseButton(1);
            }
         }
      }
   }

   @Override
   public void onDisable() {
      this.leftPressed = this.rightPressed = false;
      this.robot = null;
   }

   public ClickAssist() {
      super("ClickAssist", Category.combat, 0);
      this.addSetting(description = new TextSetting("Boost your CPS."));
      this.addSetting(disableInCreative = new ButtonSetting("Disable in creative", true));
      this.addSetting(leftClick = new ButtonSetting("Left click", true));
      this.addSetting(chanceLeft = new SliderSetting("Chance left", "%", 80.0, 0.0, 100.0, 1.0));
      this.addSetting(weaponOnly = new ButtonSetting("Weapon only", false));
      this.addSetting(onlyWhileTargeting = new ButtonSetting("Only while targeting", false));
      this.addSetting(rightClick = new ButtonSetting("Right click", false));
      this.addSetting(chanceRight = new SliderSetting("Chance right", "%", 80.0, 0.0, 100.0, 1.0));
      this.addSetting(blocksOnly = new ButtonSetting("Blocks only", true));
      this.addSetting(above5Cps = new ButtonSetting("Above 5 cps", true));
   }

   void releaseMouseButton(int var1) {
      if (var1 != 0) {
         if (var1 == 1 && this.rightPressed && !Mouse.isButtonDown(1)) {
            this.robot.mouseRelease(4);
         }
      } else if (this.leftPressed && !Mouse.isButtonDown(0)) {
         this.robot.mouseRelease(16);
      }
   }

   @Override
   public void onEnable() {
      try {
         this.robot = new Robot();
      } catch (AWTException var2) {
         this.disable();
      }
   }
}
