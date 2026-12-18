import java.awt.Color;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.Phase;
import net.minecraftforge.fml.common.gameevent.TickEvent.PlayerTickEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.RenderTickEvent;
import org.lwjgl.input.Keyboard;

public class ModuleSafeWalk extends ModuleBase {
   public static NumberSetting blockDisplayInfo;
   public static BooleanSetting onlyWhenLookingDown;
   public static BooleanSetting shiftEnabled;
   public static boolean sneakForcedInJump = false;
   public static BooleanSetting onShiftHold;
   public boolean unusedFlag;
   public static DoubleSliderSetting pitchRange;
   public CooldownTimer shiftTimer = new CooldownTimer(0L);
   public static boolean shiftActive = false;
   public static BooleanSetting shiftDuringJumps;
   public static BooleanSetting showBlockAmount;
   public static StringSetting modeDescription;
   public static BooleanSetting blocksOnly;
   public static DoubleSliderSetting shiftTime;

   public ModuleSafeWalk() {
      super("SafeWalk", ModuleCategory.player);
      this.addSetting(shiftEnabled = new BooleanSetting("Shift", false));
      this.addSetting(shiftDuringJumps = new BooleanSetting("Shift during jumps", false));
      this.addSetting(shiftTime = new DoubleSliderSetting("Shift time: (s)", 140.0, 200.0, 0.0, 280.0, 5.0));
      this.addSetting(onShiftHold = new BooleanSetting("On shift hold", false));
      this.addSetting(blocksOnly = new BooleanSetting("Blocks only", true));
      this.addSetting(showBlockAmount = new BooleanSetting("Show amount of blocks", true));
      this.addSetting(blockDisplayInfo = new NumberSetting("Block display info:", 2.0, 1.0, 2.0, 1.0));
      this.addSetting(modeDescription = new StringSetting("Mode: "));
      this.addSetting(onlyWhenLookingDown = new BooleanSetting("Only when looking down", true));
      this.addSetting(pitchRange = new DoubleSliderSetting("Pitch min range:", 70.0, 85.0, 0.0, 90.0, 1.0));
   }

   void setSneakKey(boolean var1) {
      KeyBinding.setKeyBindState(mc.gameSettings.keyBindSneak.getKeyCode(), var1);
   }

   @Override
   public void onDisable() {
      if (shiftEnabled.isEnabled() && NativeGameApi.isSneaking()) {
         this.setSneakKey(false);
      }

      shiftActive = false;
      sneakForcedInJump = false;
   }

   @SubscribeEvent
   public void onRenderTick(RenderTickEvent var1) {
      if (showBlockAmount.isEnabled() && NativeGameApi.isInGame()) {
         if (var1.phase == Phase.END && mc.currentScreen == null && shiftActive) {
            ScaledResolution var2 = new ScaledResolution(mc);
            int var3 = 0;
            if (BlockDisplayMode.getValues()[(int)blockDisplayInfo.getValue() - 1] != BlockDisplayMode.BLOCKS_IN_CURRENT_STACK) {
               for (int var4 = 0; var4 < 36; var4++) {
                  var3 += NativeGameApi.countBlocksInSlot(var4);
               }
            } else {
               var3 = NativeGameApi.countBlocksInSlot(mc.thePlayer.inventory.currentItem);
            }

            if (var3 <= 0) {
               return;
            }

            int var8;
            if (!(var3 < 16.0)) {
               if (!(var3 < 32.0)) {
                  if (!(var3 < 128.0)) {
                     if (!(var3 > 128.0)) {
                        var8 = Color.black.getRGB();
                     } else {
                        var8 = Color.green.getRGB();
                     }
                  } else {
                     var8 = Color.yellow.getRGB();
                  }
               } else {
                  var8 = Color.orange.getRGB();
               }
            } else {
               var8 = Color.red.getRGB();
            }

            String var5 = var3 + " blocks";
            int var6 = var2.getScaledWidth() / 2 - mc.fontRendererObj.getStringWidth(var5) / 2;
            int var7;
            if (!RavenClient.debugEnabled) {
               var7 = var2.getScaledHeight() / 2 + 15;
            } else {
               var7 = var2.getScaledHeight() / 2 + 17 + mc.fontRendererObj.FONT_HEIGHT;
            }

            mc.fontRendererObj.drawString(var5, var6, var7, var8, false);
         }
      }
   }

   @Override
   public void refreshSettings() {
      modeDescription.setValue("Mode: " + BlockDisplayMode.getValues()[(int)blockDisplayInfo.getValue() - 1]);
   }

   @SubscribeEvent
   public void onPlayerTick(PlayerTickEvent var1) {
      if (ClientUtils.isNoGuiOpen()) {
         if (NativeGameApi.isInGame()) {
            boolean var2 = shiftTime.getMaxValue() > 0.0;
            if (shiftEnabled.isEnabled()) {
               if (onlyWhenLookingDown.isEnabled()
                  && (mc.thePlayer.rotationPitch < pitchRange.getMinValue() || mc.thePlayer.rotationPitch > pitchRange.getMaxValue())) {
                  shiftActive = false;
                  if (Keyboard.isKeyDown(mc.gameSettings.keyBindSneak.getKeyCode())) {
                     this.setSneakKey(true);
                  }
               } else if (onShiftHold.isEnabled() && !Keyboard.isKeyDown(mc.gameSettings.keyBindSneak.getKeyCode())) {
                  shiftActive = false;
               } else {
                  if (blocksOnly.isEnabled()) {
                     ItemStack var3 = mc.thePlayer.getHeldItem();
                     if (var3 == null || !(var3.getItem() instanceof ItemBlock)) {
                        if (sneakForcedInJump) {
                           sneakForcedInJump = false;
                           this.setSneakKey(false);
                        }

                        return;
                     }
                  }

                  if (!mc.thePlayer.onGround) {
                     if (shiftActive && mc.thePlayer.capabilities.isFlying) {
                        this.setSneakKey(false);
                        shiftActive = false;
                     } else {
                        if (shiftActive && NativeGameApi.isSneaking() && shiftDuringJumps.isEnabled()) {
                           sneakForcedInJump = true;
                           this.setSneakKey(true);
                        } else {
                           sneakForcedInJump = false;
                           this.setSneakKey(false);
                        }
                     }
                  } else if (!NativeGameApi.isSneaking()) {
                     if (mc.thePlayer.isSneaking() && !Keyboard.isKeyDown(mc.gameSettings.keyBindSneak.getKeyCode()) && onShiftHold.isEnabled()) {
                        sneakForcedInJump = false;
                        shiftActive = false;
                        this.setSneakKey(false);
                     } else if (onShiftHold.isEnabled() && !Keyboard.isKeyDown(mc.gameSettings.keyBindSneak.getKeyCode())) {
                        sneakForcedInJump = false;
                        shiftActive = false;
                        this.setSneakKey(false);
                     } else {
                        if (!mc.thePlayer.isSneaking()
                           || !Keyboard.isKeyDown(mc.gameSettings.keyBindSneak.getKeyCode())
                           || !onShiftHold.isEnabled()
                           || var2 && !this.shiftTimer.isElapsed()) {
                           if (mc.thePlayer.isSneaking() && !onShiftHold.isEnabled() && (!var2 || this.shiftTimer.isElapsed())) {
                              sneakForcedInJump = false;
                              this.setSneakKey(false);
                              shiftActive = true;
                              return;
                           }
                        } else {
                           sneakForcedInJump = false;
                           this.setSneakKey(false);
                           shiftActive = true;
                        }
                     }
                  } else {
                     if (var2) {
                        this.shiftTimer.setDuration(MiscUtils.randomInt(shiftTime.getMinValue(), shiftTime.getMaxValue() + 0.1));
                        this.shiftTimer.start();
                     }

                     sneakForcedInJump = true;
                     this.setSneakKey(true);
                     shiftActive = true;
                  }
               }
            }
         }
      }
   }
}
