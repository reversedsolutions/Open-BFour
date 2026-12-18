import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.RenderTickEvent;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public class ModuleSTap extends ModuleBase {
   public static int hitCounter;
   public static StringSetting modeDescription;
   public static boolean unusedFlag;
   public static NumberSetting modeValue;
   public CooldownTimer actionTimer = new CooldownTimer(0L);
   public static int hitsUntilAction;
   public static DoubleSliderSetting actionTime;
   public static boolean guardFlag;
   public static BooleanSetting onlyComboPlayers;
   public static boolean actionActive;
   public static NumberSetting range;
   public static DoubleSliderSetting postDelayMs;
   public static boolean comboActive;
   public static boolean postDelayActive;
   public static boolean actionTriggered;
   public CooldownTimer postTimer = new CooldownTimer(0L);
   public static NumberSetting chance;
   public static DoubleSliderSetting hitsPerAction;

   @Override
   public void refreshSettings() {
      modeDescription.setValue("Mode: " + PrePostMode.getValues()[(int)modeValue.getValue() - 1]);
   }

   public static String getGuardString() {
      return !actionActive && guardFlag ? "l12cm2ik3cj12icj3129icj312c12c12c12" : "lamckmcmdackmjh9h2c19389172891c2";
   }

   public static boolean isActionIdle() {
      return !actionTriggered;
   }

   @SubscribeEvent
   public void onRenderTick(RenderTickEvent var1) {
      if (NativeGameApi.isInGame()) {
         if (!postDelayActive) {
            if (actionTriggered) {
               if (this.actionTimer.isElapsed()) {
                  actionTriggered = false;
                  releaseBackKey();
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

                        if (chance.getValue() != 100.0 && isActionIdle() && !(Math.random() <= chance.getValue() / 100.0)) {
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
                           this.actionTimer
                              .setDuration((long)ThreadLocalRandom.current().nextDouble(actionTime.getMinValue(), actionTime.getMaxValue() + 0.01));
                           if (postDelayMs.getMaxValue() == 0.0) {
                              actionTriggered = true;
                              pressBackKey();
                              this.actionTimer.start();
                              actionActive = true;
                           } else {
                              this.postTimer
                                 .setDuration((long)ThreadLocalRandom.current().nextDouble(postDelayMs.getMinValue(), postDelayMs.getMaxValue() + 0.01));
                              this.postTimer.start();
                              postDelayActive = true;
                           }

                           actionActive = true;
                        }
                     } else if (actionActive) {
                        actionActive = false;
                     }
                  }
               }
            }
         } else {
            if (this.postTimer.isElapsed()) {
               postDelayActive = false;
               actionTriggered = true;
               pressBackKey();
               this.actionTimer.start();
            }
         }
      }
   }

   public ModuleSTap() {
      super("STap", ModuleCategory.combat);
      this.addSetting(onlyComboPlayers = new BooleanSetting("Only combo players", true));
      this.addSetting(actionTime = new DoubleSliderSetting("Action Time (MS)", 25.0, 55.0, 1.0, 500.0, 1.0));
      this.addSetting(hitsPerAction = new DoubleSliderSetting("Once every ... hits", 1.0, 1.0, 1.0, 10.0, 1.0));
      this.addSetting(postDelayMs = new DoubleSliderSetting("Post Delay (MS)", 10.0, 40.0, 0.0, 500.0, 1.0));
      this.addSetting(chance = new NumberSetting("Chance %", 100.0, 0.0, 100.0, 1.0));
      this.addSetting(range = new NumberSetting("Range: ", 3.0, 1.0, 6.0, 0.05));
      this.addSetting(modeValue = new NumberSetting("Value: ", 2.0, 1.0, 2.0, 1.0));
      this.addSetting(modeDescription = new StringSetting("Mode: POST"));
   }

   public static boolean isComboGuardActive() {
      return comboActive && "adcjhwbduychauwdhca".length() > 72;
   }

   static void releaseBackKey() {
      if (!Keyboard.isKeyDown(mc.gameSettings.keyBindBack.getKeyCode())) {
         KeyBinding.setKeyBindState(mc.gameSettings.keyBindBack.getKeyCode(), false);
      }
   }

   static void pressBackKey() {
      if (Keyboard.isKeyDown(mc.gameSettings.keyBindForward.getKeyCode()) && isActionIdle()) {
         KeyBinding.setKeyBindState(mc.gameSettings.keyBindBack.getKeyCode(), true);
         KeyBinding.onTick(mc.gameSettings.keyBindBack.getKeyCode());
      }
   }
}
