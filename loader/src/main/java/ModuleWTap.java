import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.RenderTickEvent;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public class ModuleWTap extends ModuleBase {
   public static NumberSetting chance;
   public static boolean actionActive;
   public static int hitCounter;
   public static DoubleSliderSetting postDelayMs;
   public static boolean pendingRePress;
   public static CooldownTimer postTimer = new CooldownTimer(0L);
   public static StringSetting modeDescription;
   public static boolean comboActive;
   public static NumberSetting range;
   public static DoubleSliderSetting hitsPerAction;
   public static NumberSetting modeValue;
   public static boolean postDelayActive;
   public static int hitsUntilAction;
   public static DoubleSliderSetting actionTime;
   public static CooldownTimer actionTimer = new CooldownTimer(0L);
   public static BooleanSetting onlyComboPlayers;

   @Override
   public void refreshSettings() {
      modeDescription.setValue("Mode: " + PrePostMode.getValues()[(int)modeValue.getValue() - 1]);
   }

   static void pressForwardKey() {
      if (Keyboard.isKeyDown(mc.gameSettings.keyBindForward.getKeyCode())) {
         KeyBinding.setKeyBindState(mc.gameSettings.keyBindForward.getKeyCode(), true);
      }
   }

   public ModuleWTap() {
      super("WTap", ModuleCategory.combat);
      this.addSetting(onlyComboPlayers = new BooleanSetting("Only combo players", true));
      this.addSetting(actionTime = new DoubleSliderSetting("Action Time (MS)", 25.0, 55.0, 1.0, 500.0, 1.0));
      this.addSetting(hitsPerAction = new DoubleSliderSetting("Once every ... hits", 1.0, 1.0, 1.0, 10.0, 1.0));
      this.addSetting(postDelayMs = new DoubleSliderSetting("Post delay (MS)", 25.0, 55.0, 1.0, 500.0, 1.0));
      this.addSetting(chance = new NumberSetting("Chance %", 100.0, 0.0, 100.0, 1.0));
      this.addSetting(range = new NumberSetting("Range: ", 3.0, 1.0, 6.0, 0.05));
      this.addSetting(modeValue = new NumberSetting("Value: ", 2.0, 1.0, 2.0, 1.0));
      this.addSetting(modeDescription = new StringSetting("Mode: POST"));
   }

   @SubscribeEvent
   public void onRenderTick(RenderTickEvent var1) {
      if (NativeGameApi.isInGame()) {
         if (!postDelayActive) {
            if (pendingRePress) {
               if (actionTimer.isElapsed()) {
                  pendingRePress = false;
                  pressForwardKey();
               }
            } else {
               if (mc.objectMouseOver != null && mc.objectMouseOver.entityHit instanceof Entity && Mouse.isButtonDown(0)) {
                  Entity var2 = mc.objectMouseOver.entityHit;
                  if (var2.isDead) {
                     return;
                  }

                  if (mc.thePlayer.getDistanceToEntity(var2) <= range.getValue()) {
                     if (var2.hurtResistantTime >= 10 && PrePostMode.getValues()[(int)modeValue.getValue() - 1] == PrePostMode.POST
                        || var2.hurtResistantTime <= 10 && PrePostMode.getValues()[(int)modeValue.getValue() - 1] == PrePostMode.PRE) {
                        if (onlyComboPlayers.isEnabled() && !(var2 instanceof EntityPlayer)) {
                           return;
                        }

                        if (ModuleAntiBot.isBot(var2)) {
                           return;
                        }

                        if (comboActive && !actionActive) {
                           hitCounter++;
                           if (hitCounter < hitsUntilAction) {
                              actionActive = true;
                              return;
                           }

                           comboActive = false;
                           hitCounter = 0;
                        }

                        if (chance.getValue() != 100.0 && !(Math.random() <= chance.getValue() / 100.0)) {
                           return;
                        }

                        if (!actionActive) {
                           this.refreshSettings();
                           if (hitsPerAction.getMinValue() != hitsPerAction.getMaxValue()) {
                              hitsUntilAction = ThreadLocalRandom.current().nextInt((int)hitsPerAction.getMinValue(), (int)hitsPerAction.getMaxValue());
                           } else {
                              hitsUntilAction = (int)hitsPerAction.getMinValue();
                           }

                           comboActive = true;
                           hitCounter = 0;
                           actionTimer.setDuration((long)ThreadLocalRandom.current().nextDouble(actionTime.getMinValue(), actionTime.getMaxValue() + 0.01));
                           if (postDelayMs.getMaxValue() == 0.0) {
                              pendingRePress = true;
                              releaseForwardKey();
                              actionTimer.start();
                              actionActive = true;
                           } else {
                              postTimer.setDuration((long)ThreadLocalRandom.current().nextDouble(postDelayMs.getMinValue(), postDelayMs.getMaxValue() + 0.01));
                              postTimer.start();
                              postDelayActive = true;
                           }

                           actionActive = true;
                        }
                     } else {
                        if (!actionActive) {
                        }

                        actionActive = false;
                     }
                  }
               }
            }
         } else {
            if (postTimer.isElapsed()) {
               postDelayActive = false;
               pendingRePress = true;
               releaseForwardKey();
               actionTimer.start();
            }
         }
      }
   }

   static void releaseForwardKey() {
      if (Keyboard.isKeyDown(mc.gameSettings.keyBindForward.getKeyCode())) {
         KeyBinding.setKeyBindState(mc.gameSettings.keyBindForward.getKeyCode(), false);
         KeyBinding.onTick(mc.gameSettings.keyBindForward.getKeyCode());
      }
   }
}
