package keystrokesmod.module.player;

import java.lang.reflect.Field;
import keystrokesmod.enums.FastMineMode;
import keystrokesmod.enums.ReflectField;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.module.setting.TextSetting;
import keystrokesmod.unnamed.BlockUtils;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.EnumFastMineModeSwitchMap;
import keystrokesmod.unnamed.ReflectionManager;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.Phase;
import net.minecraftforge.fml.common.gameevent.TickEvent.PlayerTickEvent;
import org.lwjgl.input.Mouse;

public class FastMine extends Module {
   public static SliderSetting mode;
   public static FastMineMode currentMode = FastMineMode.Pre;
   public Field blockHitDelayField;
   public static ButtonSetting disableInCreative;
   public static SliderSetting breakSpeed;
   public static TextSetting description;
   public Field curBlockDamageField;
   public float lastBlockDamage;
   public static SliderSetting breakDelay;

   public FastMine() {
      super("FastMine", Category.player, 0);
      this.addSetting(description = new TextSetting("Vanilla is 5 delay & 1x speed."));
      this.addSetting(breakDelay = new SliderSetting("Break delay", " ticks", 5.0, 0.0, 5.0, 1.0));
      this.addSetting(breakSpeed = new SliderSetting("Break speed", "x", 1.0, 1.0, 2.0, 0.02));
      this.addSetting(mode = new SliderSetting("Mode", FastMineMode.valuesCache, Enum::name, currentMode.ordinal()));
      this.addSetting(disableInCreative = new ButtonSetting("Disable in creative", true));
      this.curBlockDamageField = ReflectField.curBlockDamageMP.get();
      this.blockHitDelayField = ReflectField.blockHitDelay.get();
   }

   @Override
   public void onEnable() {
      if (!ReflectionManager.checkError(this)) {
         this.lastBlockDamage = 0.0F;
      }
   }

   @SubscribeEvent
   public void onPlayerTick(PlayerTickEvent var1) {
      if (var1.phase == Phase.END
         && mc.inGameHasFocus
         && ClientUtils.isInGame()
         && (!disableInCreative.getValue() || !mc.thePlayer.capabilities.isCreativeMode)) {
         double var2 = breakDelay.getValue();
         if (var2 < 5.0) {
            try {
               if (var2 != 0.0) {
                  int var4 = this.blockHitDelayField.getInt(mc.playerController);
                  if (var4 > var2) {
                     this.blockHitDelayField.set(mc.playerController, (int)var2);
                  }
               } else {
                  this.blockHitDelayField.set(mc.playerController, 0);
               }
            } catch (IllegalAccessException | IndexOutOfBoundsException var14) {
            }
         }

         double var15 = breakSpeed.getValue();
         if (var15 > 1.0) {
            if (!mc.thePlayer.capabilities.isCreativeMode && Mouse.isButtonDown(0)) {
               try {
                  float var6 = this.curBlockDamageField.getFloat(mc.playerController);
                  switch (EnumFastMineModeSwitchMap.switchMap[currentMode.ordinal()]) {
                     case 1:
                        double var7 = 1.0 - 1.0 / var15;
                        if (var6 > 0.0F && var6 < var7) {
                           this.curBlockDamageField.set(mc.playerController, (float)var7);
                        }
                        break;
                     case 2:
                        double var9 = 1.0 / var15;
                        if (var6 < 1.0F && var6 >= var9) {
                           this.curBlockDamageField.set(mc.playerController, 1);
                        }
                        break;
                     case 3:
                        float var11 = -1.0F;
                        if (var6 < 1.0F) {
                           if (mc.objectMouseOver != null && var6 > this.lastBlockDamage) {
                              float var12 = BlockUtils.calculateBreakSpeed(
                                 mc.theWorld.getBlockState(mc.objectMouseOver.getBlockPos()).getBlock(),
                                 mc.thePlayer.inventory.getStackInSlot(mc.thePlayer.inventory.currentItem),
                                 false
                              );
                              var11 = (float)(this.lastBlockDamage + var12 * (var15 - 0.2152857 * (var15 - 1.0)));
                           }

                           if (var11 != -1.0F && var6 > 0.0F) {
                              this.curBlockDamageField.set(mc.playerController, var11);
                           }
                        }

                        this.lastBlockDamage = var6;
                  }
               } catch (IllegalAccessException | IndexOutOfBoundsException var13) {
               }
            } else if (currentMode == FastMineMode.Increment) {
               this.lastBlockDamage = 0.0F;
            }
         }
      }
   }

   @Override
   public String getInfo() {
      return breakSpeed.getValueString();
   }

   @Override
   public void onSettingsChanged() {
      currentMode = FastMineMode.valuesCache[mode.getValueInt()];
   }
}
