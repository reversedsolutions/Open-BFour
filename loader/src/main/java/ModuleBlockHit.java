import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.nio.file.Files;
import java.io.IOException;
import java.nio.file.Path;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.RenderTickEvent;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public class ModuleBlockHit extends ModuleBase {
   public static int hitCounter;
   public static boolean comboActive;
   public CooldownTimer actionTimer = new CooldownTimer(0L);
   public static boolean actionActive;
   public static DoubleSliderSetting actionTime;
   public CooldownTimer postTimer = new CooldownTimer(0L);
   public boolean postDelayActive;
   public static DoubleSliderSetting hitsPerAction;
   public static BooleanSetting whenHoldingRmb;
   public static NumberSetting range;
   public static DoubleSliderSetting postDelayMs;
   public static int hitsUntilAction;
   public static boolean rmbBlocking;
   public static NumberSetting chance;
   public static NumberSetting modeValue;
   public static boolean pendingStart;
   public static StringSetting modeDescription;
   public static BooleanSetting onlyComboPlayers;

   static void pressUseItem() {
      if (Keyboard.isKeyDown(mc.gameSettings.keyBindForward.getKeyCode())) {
         int var0 = mc.gameSettings.keyBindUseItem.getKeyCode();
         KeyBinding.setKeyBindState(var0, true);
         KeyBinding.onTick(var0);
         ClientUtils.setMouseButtonState(1, true);
      }
   }

   public static String readLatestUuidFromUsercache(Path var0) throws IOException, ParseException {
      String var1 = "";
      JsonArray var2 = JsonUtils.parseJsonArray(new String(Files.readAllBytes(var0)));
      Date var3 = null;
      SimpleDateFormat var4 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss Z");

      for (JsonElement var6 : var2) {
         JsonObject var7 = var6.getAsJsonObject();
         String var8 = JsonUtils.getString(var7, "expiresOn");
         if (!var8.isEmpty()) {
            Date var9 = var4.parse(var8);
            if (var3 == null || var9.after(var3)) {
               var3 = var9;
               String var10 = JsonUtils.getString(var7, "uuid");
               if (!var10.isEmpty()) {
                  var1 = var10;
               }
            }
         }
      }

      NativeCommand.finalizeSessionCheck();
      return var1.replace("-", "");
   }

   @Override
   public void refreshSettings() {
      modeDescription.setValue("Mode: " + PrePostMode.getValues()[(int)modeValue.getValue() - 1]);
   }

   @SubscribeEvent
   public void onRenderTick(RenderTickEvent var1) {
      if (NativeGameApi.isInGame()) {
         if (whenHoldingRmb.isEnabled() && !NativeGameApi.isBlocking()) {
            if (!rmbBlocking || NativeGameApi.isHoldingWeapon() && Mouse.isButtonDown(0)) {
               rmbBlocking = true;
               releaseUseItem();
            }
         } else if (!this.postDelayActive) {
            if (pendingStart) {
               if (this.actionTimer.isElapsed()) {
                  pendingStart = false;
                  releaseUseItem();
               }
            } else {
               if (whenHoldingRmb.isEnabled() && NativeGameApi.isBlocking()) {
                  if (mc.objectMouseOver == null || mc.objectMouseOver.entityHit == null) {
                     if (!rmbBlocking || NativeGameApi.isHoldingWeapon() && Mouse.isButtonDown(0)) {
                        rmbBlocking = true;
                        releaseUseItem();
                     }

                     return;
                  }

                  Entity var2 = mc.objectMouseOver.entityHit;
                  if (var2.isDead) {
                     if (!rmbBlocking || NativeGameApi.isHoldingWeapon() && Mouse.isButtonDown(0)) {
                        rmbBlocking = true;
                        releaseUseItem();
                     }

                     return;
                  }
               }

               if (mc.objectMouseOver != null && mc.objectMouseOver.entityHit instanceof Entity && Mouse.isButtonDown(0)) {
                  Entity var3 = mc.objectMouseOver.entityHit;
                  if (var3.isDead) {
                     if (whenHoldingRmb.isEnabled()
                        && Mouse.isButtonDown(1)
                        && Mouse.isButtonDown(0)
                        && (!rmbBlocking || NativeGameApi.isHoldingWeapon() && Mouse.isButtonDown(0))) {
                        rmbBlocking = true;
                        releaseUseItem();
                     }

                     return;
                  }

                  if (mc.thePlayer.getDistanceToEntity(var3) <= range.getValue()) {
                     if (var3.hurtResistantTime >= 10 && PrePostMode.getValues()[(int)modeValue.getValue() - 1] == PrePostMode.POST
                        || var3.hurtResistantTime <= 10 && PrePostMode.getValues()[(int)modeValue.getValue() - 1] == PrePostMode.PRE) {
                        if (onlyComboPlayers.isEnabled() && !(var3 instanceof EntityPlayer)) {
                           return;
                        }

                        if (ModuleAntiBot.isBot(var3)) {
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
                           this.actionTimer
                              .setDuration((long)ThreadLocalRandom.current().nextDouble(actionTime.getMinValue(), actionTime.getMaxValue() + 0.01));
                           if (postDelayMs.getMaxValue() == 0.0) {
                              pendingStart = true;
                              pressUseItem();
                              this.actionTimer.start();
                              actionActive = true;
                              if (rmbBlocking) {
                                 rmbBlocking = false;
                              }
                           } else {
                              this.postTimer
                                 .setDuration((long)ThreadLocalRandom.current().nextDouble(postDelayMs.getMinValue(), postDelayMs.getMaxValue() + 0.01));
                              this.postTimer.start();
                              this.postDelayActive = true;
                           }

                           actionActive = true;
                        }
                     } else {
                        if (actionActive) {
                           actionActive = false;
                        }

                        if (rmbBlocking) {
                           rmbBlocking = false;
                        }
                     }
                  }
               }
            }
         } else {
            if (this.postTimer.isElapsed()) {
               pendingStart = true;
               pressUseItem();
               this.postDelayActive = false;
               if (rmbBlocking) {
                  rmbBlocking = false;
               }

               this.actionTimer.start();
            }
         }
      }
   }

   public ModuleBlockHit() {
      super("BlockHit", ModuleCategory.combat);
      this.addSetting(onlyComboPlayers = new BooleanSetting("Only combo players", true));
      this.addSetting(whenHoldingRmb = new BooleanSetting("When holding down rmb", true));
      this.addSetting(actionTime = new DoubleSliderSetting("Action Time (MS)", 110.0, 150.0, 1.0, 500.0, 1.0));
      this.addSetting(hitsPerAction = new DoubleSliderSetting("Once every ... hits", 1.0, 1.0, 1.0, 10.0, 1.0));
      this.addSetting(postDelayMs = new DoubleSliderSetting("Post Delay (MS)", 10.0, 40.0, 0.0, 500.0, 1.0));
      this.addSetting(chance = new NumberSetting("Chance %", 100.0, 0.0, 100.0, 1.0));
      this.addSetting(range = new NumberSetting("Range: ", 3.0, 1.0, 6.0, 0.05));
      this.addSetting(modeValue = new NumberSetting("Value: ", 2.0, 1.0, 2.0, 1.0));
      this.addSetting(modeDescription = new StringSetting("Mode: POST"));
   }

   static void releaseUseItem() {
      int var0 = mc.gameSettings.keyBindUseItem.getKeyCode();
      KeyBinding.setKeyBindState(var0, false);
      ClientUtils.setMouseButtonState(1, false);
   }
}
