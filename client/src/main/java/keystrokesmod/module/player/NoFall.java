package keystrokesmod.module.player;

import keystrokesmod.enums.NoFallMode;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.HypixelUtils;
import keystrokesmod.unnamed.KeystrokesMod;
import keystrokesmod.unnamed.ModuleManager;
import keystrokesmod.unnamed.NoFallModeSwitchMap;
import keystrokesmod.unnamed.PacketUtils;
import keystrokesmod.unnamed.PlayerMotion;
import keystrokesmod.unnamed.PlayerUtils;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.client.C03PacketPlayer.C04PacketPlayerPosition;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class NoFall extends Module {
   public static NoFallMode currentMode = NoFallMode.Spoof;
   public static long exemptDurationMs;
   public static long exemptStartTime;
   public static boolean timerSlowed;
   public static boolean groundSpoofActive;
   public static NoFallMode[] modes = NoFallMode.values();
   public static ButtonSetting disableAdventure;
   public static SliderSetting mode;
   public static ButtonSetting ignoreVoid;
   public static int modeCounter;
   public static SliderSetting minimumFallDistance;
   public static long unusedTimestamp;
   public static double precisionThreshold = -1.0;

   @SubscribeEvent
   public void onChatReceived(ClientChatReceivedEvent var1) {
      if (var1.type != 2 && ClientUtils.isInGame()) {
         if (currentMode != NoFallMode.NoGround_A) {
            String var2 = ClientUtils.stripColorCodes(var1.message.getUnformattedText());
            if (var2.equals("Cages opened! FIGHT!")) {
               exemptStartTime = System.currentTimeMillis();
               exemptDurationMs = 1500L;
               if (KeystrokesMod.debugMode) {
                  ClientUtils.sendDebugMessage(ModuleManager.noFall, "&7skywars cage opened, exempting for &b" + exemptDurationMs + "&7ms");
               }
            }
         }
      }
   }

   @Override
   public String getInfo() {
      return currentMode != NoFallMode.NoGround_A && currentMode != NoFallMode.NoGround_B ? mode.getValueString() : "NoGround";
   }

   public static void processMovementPacket(PlayerMotion var0) {
      boolean var1 = true;
      if (mc.thePlayer.capabilities.allowFlying
         || PlayerUtils.isCreativeMode()
         || disableAdventure.getValue() && PlayerUtils.cannotEditBlocks()
         || HypixelUtils.isBedwars()) {
         var1 = false;
      }

      if (exemptDurationMs > 0L) {
         if (ClientUtils.elapsedSince(exemptStartTime) <= exemptDurationMs) {
            var1 = false;
         } else {
            exemptDurationMs = 0L;
         }
      }

      if (!var1) {
         if (timerSlowed) {
            timerSlowed = false;
            ClientUtils.setTimerSpeed(1.0F);
         }
      } else {
         switch (NoFallModeSwitchMap.modeSwitchMap[currentMode.ordinal()]) {
            case 1:
               if (canApplyNoFall()) {
                  var0.onGround = true;
               }
               break;
            case 2:
               if (!canApplyNoFall()) {
                  precisionThreshold = -1.0;
               } else if (minimumFallDistance.getValue() != 0.0) {
                  double var9 = PlayerUtils.getDistanceToGround(mc.thePlayer);
                  if (precisionThreshold == -1.0) {
                     precisionThreshold = (var9 + minimumFallDistance.getValue()) / 2.0;
                  }

                  if (precisionThreshold != -2.0 && var9 <= precisionThreshold) {
                     precisionThreshold = -2.0;
                     var0.onGround = true;
                  }
               } else {
                  var0.onGround = true;
               }
               break;
            case 3:
               if (canApplyNoFall()) {
                  PacketUtils.sendPacket(new C03PacketPlayer(true));
                  mc.thePlayer.fallDistance = 0.0F;
                  modeCounter = 1;
                  ClientUtils.setTimerSpeed(0.75F);
                  timerSlowed = true;
               }

               if (modeCounter > 0 && ++modeCounter >= 5) {
                  modeCounter = 0;
                  ClientUtils.setTimerSpeed(1.0F);
                  timerSlowed = false;
               }
               break;
            case 4:
               var0.onGround = false;
               break;
            case 5:
               if (!canApplyNoFall()) {
                  if (modeCounter == 1 && PlayerUtils.airTicks >= 7) {
                     modeCounter = 0;
                  }
               } else {
                  modeCounter = 1;
               }

               if (modeCounter == 1) {
                  var0.onGround = false;
               }
               break;
            case 6:
               if (canApplyNoFall()) {
                  double var8 = 0.07;
                  double var4 = Math.floor(mc.thePlayer.posY);
                  double var6 = Math.abs(mc.thePlayer.posY - var4);
                  if (var6 <= var8 || var6 >= 1.0 - var8) {
                     var0.y = var4;
                     var0.onGround = true;
                  }
               }
               break;
            case 7:
               if (!groundSpoofActive && canApplyNoFall()) {
                  MovingObjectPosition var2 = PlayerUtils.rayTraceFromPlayer(3.5, mc.thePlayer.rotationYaw, 90.0F);
                  if (var2 != null && var2.typeOfHit == MovingObjectType.BLOCK) {
                     PacketUtils.sendPacket(new C03PacketPlayer(false));
                     PacketUtils.sendPacket(new C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.posY - 20.0, mc.thePlayer.posZ, true));
                     PacketUtils.sendPacket(new C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ, mc.thePlayer.onGround));
                     groundSpoofActive = true;
                  }
               } else if (mc.thePlayer.onGround) {
                  groundSpoofActive = false;
               }
         }
      }
   }

   static boolean canApplyNoFall() {
      return mc.thePlayer.fallDistance >= minimumFallDistance.getValue() && (!ignoreVoid.getValue() || PlayerUtils.getDistanceToGround(mc.thePlayer) > -1.0);
   }

   public NoFall() {
      super("NoFall", Category.player, 0);
      this.addSetting(mode = new SliderSetting("Mode", modes, Enum::name, 0.0));
      this.addSetting(minimumFallDistance = new SliderSetting("Minimum fall distance", 3.0, 0.0, 8.0, 0.1));
      this.addSetting(disableAdventure = new ButtonSetting("Disable adventure", false));
      this.addSetting(ignoreVoid = new ButtonSetting("Ignore void", true));
   }

   @Override
   public void onDisable() {
      if (timerSlowed) {
         timerSlowed = false;
         ClientUtils.setTimerSpeed(1.0F);
      }

      modeCounter = 0;
      unusedTimestamp = exemptStartTime = exemptDurationMs = 0;
      groundSpoofActive = false;
      precisionThreshold = -1.0;
   }

   @Override
   public void onSettingsChanged() {
      currentMode = modes[(int)mode.getValue()];
   }
}
