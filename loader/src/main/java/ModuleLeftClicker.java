import io.netty.util.internal.ThreadLocalRandom;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiChest;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.PlayerTickEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.RenderTickEvent;
import net.minecraftforge.fml.relauncher.ReflectionHelper;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public class ModuleLeftClicker extends ModuleBase {
   public double unusedDouble;
   public boolean clickPending;
   public long nextCpsVariationTime;
   public long nextPressTime;
   public Method mouseClickedMethod;
   public static DoubleSliderSetting unusedSlider;
   public boolean cpsDropActive;
   public double cpsDropMultiplier;
   public static boolean unusedFlagA;
   public static boolean active;
   public static EnumSetting clickStyle;
   public Random random = null;
   public long nextJitterTime;
   public static NumberSetting jitterLeft;
   public static DoubleSliderSetting leftCps;
   public static StringSetting description;
   public boolean breakingBlock;
   public static EnumSetting clickEvent;
   public long clickCycleStartTime;
   public long nextReleaseTime;
   public boolean legacyStateFlag;
   public static BooleanSetting weaponOnly;
   public long lastClickTime;
   public static BooleanSetting inventoryFill;
   public boolean unusedFlagB;
   public static BooleanSetting breakBlocks;

   @Override
   public void onDisable() {
      this.nextReleaseTime = 0L;
      this.nextPressTime = 0L;
      active = false;
   }

   public void clickInInventory() {
      if (inventoryFill.isEnabled() && (mc.currentScreen instanceof GuiInventory || mc.currentScreen instanceof GuiChest)) {
         if (Mouse.isButtonDown(0) && (Keyboard.isKeyDown(54) || Keyboard.isKeyDown(42))) {
            if (this.nextReleaseTime == 0L || this.nextPressTime == 0L) {
               this.scheduleNextClick();
            } else if (System.currentTimeMillis() > this.nextPressTime) {
               this.scheduleNextClick();
               this.clickScreen(mc.currentScreen);
            }
         } else {
            this.nextReleaseTime = 0L;
            this.nextPressTime = 0L;
         }
      }
   }

   @Override
   public void onEnable() {
      if (this.mouseClickedMethod == null) {
         this.disable();
      }

      this.legacyStateFlag = false;
      this.random = new Random();
      active = true;
   }

   @SubscribeEvent
   public void onRenderTick(RenderTickEvent var1) {
      if (ClientUtils.isNoGuiOpen()
         || Minecraft.getMinecraft().currentScreen instanceof GuiInventory
         || Minecraft.getMinecraft().currentScreen instanceof GuiChest) {
         if (clickEvent.getValue() == ClickEventType.Render) {
            if (clickStyle.getValue() != ClickStyle.Raven) {
               if (clickStyle.getValue() == ClickStyle.SKid) {
                  this.handleSkidClick(var1, null);
               }
            } else {
               this.tickLeftClicker();
            }
         }
      }
   }

   public ModuleLeftClicker() {
      super("Left Clicker", ModuleCategory.combat);
      this.addSetting(description = new StringSetting("Best with delay remover."));
      this.addSetting(leftCps = new DoubleSliderSetting("Left CPS", 9.0, 13.0, 1.0, 60.0, 0.5));
      this.addSetting(jitterLeft = new NumberSetting("Jitter left", 0.0, 0.0, 3.0, 0.1));
      this.addSetting(inventoryFill = new BooleanSetting("Inventory fill", false));
      this.addSetting(weaponOnly = new BooleanSetting("Weapon only", false));
      this.addSetting(breakBlocks = new BooleanSetting("Break blocks", false));
      this.addSetting(clickEvent = new EnumSetting("Click event", ClickEventType.Render));
      this.addSetting(clickStyle = new EnumSetting("Click Style", ClickStyle.Raven));

      try {
         this.mouseClickedMethod = ReflectionHelper.findMethod(
            GuiScreen.class, null, new String[]{"func_73864_a", "mouseClicked"}, new Class[]{int.class, int.class, int.class}
         );
      } catch (Exception var2) {
         var2.printStackTrace();
      }

      if (this.mouseClickedMethod != null) {
         this.mouseClickedMethod.setAccessible(true);
      }

      active = false;
   }

   void handleSkidClick(RenderTickEvent var1, PlayerTickEvent var2) {
      if (NativeGameApi.isInGame()) {
         double var3 = 1.0 / ThreadLocalRandom.current().nextDouble(leftCps.getMinValue() - 0.2, leftCps.getMaxValue());
         double var5 = var3 / ThreadLocalRandom.current().nextDouble(leftCps.getMinValue() - 0.02, leftCps.getMaxValue());
         Mouse.poll();
         if (mc.currentScreen == null && mc.inGameHasFocus) {
            if (Mouse.isButtonDown(0)) {
               if (this.handleBlockBreaking()) {
                  return;
               }

               if (weaponOnly.isEnabled() && !NativeGameApi.isHoldingWeapon()) {
                  return;
               }

               if (jitterLeft.getValue() > 0.0) {
                  double var7 = jitterLeft.getValue() * 0.45;
                  if (!this.random.nextBoolean()) {
                     EntityPlayerSP var9 = mc.thePlayer;
                     var9.rotationYaw = (float)(var9.rotationYaw - this.random.nextFloat() * var7);
                  } else {
                     EntityPlayerSP var11 = mc.thePlayer;
                     var11.rotationYaw = (float)(var11.rotationYaw + this.random.nextFloat() * var7);
                  }

                  if (!this.random.nextBoolean()) {
                     EntityPlayerSP var12 = mc.thePlayer;
                     var12.rotationPitch = (float)(var12.rotationPitch - this.random.nextFloat() * var7 * 0.45);
                  } else {
                     EntityPlayerSP var13 = mc.thePlayer;
                     var13.rotationPitch = (float)(var13.rotationPitch + this.random.nextFloat() * var7 * 0.45);
                  }
               }

               double var10 = 1.0 / java.util.concurrent.ThreadLocalRandom.current().nextDouble(leftCps.getMinValue() - 0.2, leftCps.getMaxValue());
               if (!(System.currentTimeMillis() - this.lastClickTime > var10 * 1000.0)) {
                  if (System.currentTimeMillis() - this.clickCycleStartTime > var5 * 1000.0) {
                     KeyBinding.setKeyBindState(mc.gameSettings.keyBindAttack.getKeyCode(), false);
                     ClientUtils.setMouseButtonState(0, false);
                  }
               } else {
                  this.lastClickTime = System.currentTimeMillis();
                  if (this.clickCycleStartTime < this.lastClickTime) {
                     this.clickCycleStartTime = this.lastClickTime;
                  }

                  int var14 = mc.gameSettings.keyBindAttack.getKeyCode();
                  KeyBinding.setKeyBindState(var14, true);
                  KeyBinding.onTick(var14);
                  ClientUtils.setMouseButtonState(0, true);
               }
            }
         } else {
            this.clickInInventory();
         }
      }
   }

   public void processAttackClick(int var1) {
      if (!this.handleBlockBreaking()) {
         if (jitterLeft.getValue() > 0.0) {
            double var2 = jitterLeft.getValue() * 0.45;
            if (!this.random.nextBoolean()) {
               EntityPlayerSP var4 = mc.thePlayer;
               var4.rotationYaw = (float)(var4.rotationYaw - this.random.nextFloat() * var2);
            } else {
               EntityPlayerSP var5 = mc.thePlayer;
               var5.rotationYaw = (float)(var5.rotationYaw + this.random.nextFloat() * var2);
            }

            if (!this.random.nextBoolean()) {
               EntityPlayerSP var6 = mc.thePlayer;
               var6.rotationPitch = (float)(var6.rotationPitch - this.random.nextFloat() * var2 * 0.45);
            } else {
               EntityPlayerSP var7 = mc.thePlayer;
               var7.rotationPitch = (float)(var7.rotationPitch + this.random.nextFloat() * var2 * 0.45);
            }
         }

         if (this.nextPressTime > 0L && this.nextReleaseTime > 0L) {
            if (System.currentTimeMillis() > this.nextPressTime && this.clickPending) {
               KeyBinding.setKeyBindState(var1, true);
               KeyBinding.onTick(var1);
               this.scheduleNextClick();
               ClientUtils.setMouseButtonState(0, true);
               this.clickPending = false;
            } else if (System.currentTimeMillis() > this.nextReleaseTime) {
               KeyBinding.setKeyBindState(var1, false);
               this.clickPending = true;
               ClientUtils.setMouseButtonState(0, false);
            }
         } else {
            this.scheduleNextClick();
         }
      }
   }

   @SubscribeEvent
   public void onPlayerTick(PlayerTickEvent var1) {
      if (ClientUtils.isNoGuiOpen()
         || Minecraft.getMinecraft().currentScreen instanceof GuiInventory
         || Minecraft.getMinecraft().currentScreen instanceof GuiChest) {
         if (clickEvent.getValue() == ClickEventType.Tick) {
            if (clickStyle.getValue() != ClickStyle.Raven) {
               if (clickStyle.getValue() == ClickStyle.SKid) {
                  this.handleSkidClick(null, var1);
               }
            } else {
               this.tickLeftClicker();
            }
         }
      }
   }

   void tickLeftClicker() {
      if (mc.currentScreen == null && mc.inGameHasFocus) {
         Mouse.poll();
         if (!Mouse.isButtonDown(0) && !this.clickPending) {
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindAttack.getKeyCode(), false);
            ClientUtils.setMouseButtonState(0, false);
         }

         if (Mouse.isButtonDown(0) || this.clickPending) {
            if (weaponOnly.isEnabled() && !NativeGameApi.isHoldingWeapon()) {
               return;
            }

            this.processAttackClick(mc.gameSettings.keyBindAttack.getKeyCode());
         }
      } else {
         this.clickInInventory();
      }
   }

   public boolean handleBlockBreaking() {
      if (breakBlocks.isEnabled() && mc.objectMouseOver != null) {
         BlockPos var1 = mc.objectMouseOver.getBlockPos();
         if (var1 != null) {
            Block var2 = mc.theWorld.getBlockState(var1).getBlock();
            if (var2 != Blocks.air && !(var2 instanceof BlockLiquid)) {
               if (!this.breakingBlock) {
                  int var3 = mc.gameSettings.keyBindAttack.getKeyCode();
                  KeyBinding.setKeyBindState(var3, true);
                  KeyBinding.onTick(var3);
                  this.breakingBlock = true;
               }

               return true;
            }

            if (this.breakingBlock) {
               this.breakingBlock = false;
            }
         }
      }

      return false;
   }

   void clickScreen(GuiScreen var1) {
      int var2 = Mouse.getX() * var1.width / mc.displayWidth;
      int var3 = var1.height - Mouse.getY() * var1.height / mc.displayHeight - 1;

      try {
         this.mouseClickedMethod.invoke(var1, var2, var3, 0);
      } catch (IllegalAccessException | InvocationTargetException var5) {
      }
   }

   public void scheduleNextClick() {
      double var1 = ClientUtils.randomSettingDouble(leftCps, this.random) + 0.4 * this.random.nextDouble();
      long var3 = (int)Math.round(1000.0 / var1);
      if (System.currentTimeMillis() > this.nextCpsVariationTime) {
         if (!this.cpsDropActive && this.random.nextInt(100) >= 85) {
            this.cpsDropActive = true;
            this.cpsDropMultiplier = 1.1 + this.random.nextDouble() * 0.15;
         } else {
            this.cpsDropActive = false;
         }

         this.nextCpsVariationTime = System.currentTimeMillis() + 500L + this.random.nextInt(1500);
      }

      if (this.cpsDropActive) {
         var3 = (long)(var3 * this.cpsDropMultiplier);
      }

      if (System.currentTimeMillis() > this.nextJitterTime) {
         if (this.random.nextInt(100) >= 80) {
            var3 += 50L + this.random.nextInt(100);
         }

         this.nextJitterTime = System.currentTimeMillis() + 500L + this.random.nextInt(1500);
      }

      this.nextPressTime = System.currentTimeMillis() + var3;
      this.nextReleaseTime = System.currentTimeMillis() + var3 / 2L - this.random.nextInt(10);
   }
}
