package keystrokesmod.module.combat;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Random;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.module.setting.TextSetting;
import keystrokesmod.unnamed.ClientUtils;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemSword;
import net.minecraft.util.BlockPos;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.Phase;
import net.minecraftforge.fml.common.gameevent.TickEvent.RenderTickEvent;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public class AutoClicker extends Module {
   public static SliderSetting minCPS;
   public static ButtonSetting inventoryFill;
   public Method mouseClickedMethod;
   public static SliderSetting maxCPS;
   public static TextSetting description;
   public static ButtonSetting rightClick;
   public static ButtonSetting leftClick;
   public static SliderSetting jitter;
   public static ButtonSetting breakBlocks;
   public boolean attackKeyPressed;
   public boolean slowingDown;
   public static ButtonSetting weaponOnly;
   public long keyUpTime;
   public static ButtonSetting blocksOnly;
   public long nextSlowdownTime;
   public long nextDelayJitterTime;
   public double slowdownFactor;
   public Random random = null;
   public static SliderSetting blockHitChance;
   public long clickEndTime;

   void invokeMouseClicked(GuiScreen var1) {
      int var2 = Mouse.getX() * var1.width / mc.displayWidth;
      int var3 = var1.height - Mouse.getY() * var1.height / mc.displayHeight - 1;

      try {
         this.mouseClickedMethod.invoke(var1, var2, var3, 0);
      } catch (InvocationTargetException | IllegalAccessException var5) {
      }
   }

   @Override
   public void onEnable() {
      if (this.mouseClickedMethod == null) {
         this.disable();
      }

      this.random = new Random();
   }

   public AutoClicker() {
      super("AutoClicker", Category.combat, 0);
      this.addSetting(description = new TextSetting("Best with delay remover."));
      this.addSetting(minCPS = new SliderSetting("Min CPS", 9.0, 1.0, 20.0, 0.5));
      this.addSetting(maxCPS = new SliderSetting("Max CPS", 12.0, 1.0, 20.0, 0.5));
      this.addSetting(jitter = new SliderSetting("Jitter", 0.0, 0.0, 3.0, 0.1));
      this.addSetting(blockHitChance = new SliderSetting("Block hit chance", 0.0, 0.0, 100.0, 1.0));
      this.addSetting(leftClick = new ButtonSetting("Left click", true));
      this.addSetting(rightClick = new ButtonSetting("Right click", false));
      this.addSetting(breakBlocks = new ButtonSetting("Break blocks", false));
      this.addSetting(inventoryFill = new ButtonSetting("Inventory fill", false));
      this.addSetting(weaponOnly = new ButtonSetting("Weapon only", false));
      this.addSetting(blocksOnly = new ButtonSetting("Blocks only", false));

      try {
         this.mouseClickedMethod = GuiScreen.class.getDeclaredMethod("func_73864_a", int.class, int.class, int.class);
      } catch (Exception var4) {
         try {
            this.mouseClickedMethod = GuiScreen.class.getDeclaredMethod("mouseClicked", int.class, int.class, int.class);
         } catch (Exception var3) {
         }
      }

      if (this.mouseClickedMethod != null) {
         this.mouseClickedMethod.setAccessible(true);
      }
   }

   @SubscribeEvent
   public void onRenderTick(RenderTickEvent var1) {
      if (var1.phase != Phase.END && ClientUtils.isInGame()) {
         if (mc.currentScreen == null && mc.inGameHasFocus) {
            boolean var2 = ClientUtils.isHoldingWeapon();
            if (!var2 && mc.thePlayer.isEating()) {
               return;
            }

            if (leftClick.getValue() && Mouse.isButtonDown(0)) {
               if (weaponOnly.getValue() && !var2) {
                  return;
               }

               this.handleClick(mc.gameSettings.keyBindAttack.getKeyCode(), 0);
            } else if (rightClick.getValue() && Mouse.isButtonDown(1)) {
               if (blocksOnly.getValue()
                  && (mc.thePlayer.getCurrentEquippedItem() == null || !(mc.thePlayer.getCurrentEquippedItem().getItem() instanceof ItemBlock))) {
                  return;
               }

               this.handleClick(mc.gameSettings.keyBindUseItem.getKeyCode(), 1);
            } else {
               this.keyUpTime = this.clickEndTime = 0L;
            }
         } else if (inventoryFill.getValue() && mc.currentScreen instanceof GuiInventory) {
            if (Mouse.isButtonDown(0) && (Keyboard.isKeyDown(54) || Keyboard.isKeyDown(42))) {
               if (this.keyUpTime == 0L || this.clickEndTime == 0L) {
                  this.scheduleClick();
               } else if (System.currentTimeMillis() > this.clickEndTime) {
                  this.scheduleClick();
                  this.invokeMouseClicked(mc.currentScreen);
               }
            } else {
               this.keyUpTime = this.clickEndTime = 0L;
            }
         }
      }
   }

   boolean isHoldingSword() {
      return mc.thePlayer.getCurrentEquippedItem() != null && mc.thePlayer.getCurrentEquippedItem().getItem() instanceof ItemSword;
   }

   public void handleClick(int var1, int var2) {
      if (breakBlocks.getValue() && var2 == 0 && mc.objectMouseOver != null) {
         BlockPos var3 = mc.objectMouseOver.getBlockPos();
         if (var3 != null) {
            Block var4 = mc.theWorld.getBlockState(var3).getBlock();
            if (var4 != Blocks.air && !(var4 instanceof BlockLiquid)) {
               KeyBinding.setKeyBindState(var1, this.attackKeyPressed = true);
               return;
            }

            if (this.attackKeyPressed) {
               KeyBinding.setKeyBindState(var1, this.attackKeyPressed = false);
            }
         }
      }

      if (jitter.getValue() > 0.0) {
         double var6 = jitter.getValue() * 0.45;
         if (!this.random.nextBoolean()) {
            mc.thePlayer.rotationYaw = (float)(mc.thePlayer.rotationYaw - this.random.nextFloat() * var6);
         } else {
            mc.thePlayer.rotationYaw = (float)(mc.thePlayer.rotationYaw + this.random.nextFloat() * var6);
         }

         if (!this.random.nextBoolean()) {
            mc.thePlayer.rotationPitch = (float)(mc.thePlayer.rotationPitch - this.random.nextFloat() * (var6 * 0.45));
         } else {
            mc.thePlayer.rotationPitch = (float)(mc.thePlayer.rotationPitch + this.random.nextFloat() * (var6 * 0.45));
         }
      }

      if (this.clickEndTime > 0L && this.keyUpTime > 0L) {
         double var7 = blockHitChance.getValue();
         if (System.currentTimeMillis() <= this.clickEndTime) {
            if (System.currentTimeMillis() > this.keyUpTime) {
               KeyBinding.setKeyBindState(var1, false);
               ClientUtils.setMouseButtonState(var2, false);
               if (var2 == 0 && var7 > 0.0 && Math.random() >= (100.0 - var7) / 100.0 && this.isHoldingSword()) {
                  KeyBinding.setKeyBindState(mc.gameSettings.keyBindUseItem.getKeyCode(), false);
                  ClientUtils.setMouseButtonState(1, false);
               }
            }
         } else {
            KeyBinding.setKeyBindState(var1, true);
            KeyBinding.onTick(var1);
            ClientUtils.setMouseButtonState(var2, true);
            if (var2 == 0 && var7 > 0.0 && Mouse.isButtonDown(1) && Math.random() >= (100.0 - var7) / 100.0 && this.isHoldingSword()) {
               int var5 = mc.gameSettings.keyBindUseItem.getKeyCode();
               KeyBinding.setKeyBindState(var5, true);
               KeyBinding.onTick(var5);
               ClientUtils.setMouseButtonState(1, true);
            }

            this.scheduleClick();
         }
      } else {
         this.scheduleClick();
      }
   }

   public void scheduleClick() {
      double var1 = ClientUtils.randomBetween(minCPS, maxCPS, this.random) + 0.4 * this.random.nextDouble();
      long var3 = (int)Math.round(1000.0 / var1);
      if (System.currentTimeMillis() > this.nextSlowdownTime) {
         if (!this.slowingDown && this.random.nextInt(100) >= 85) {
            this.slowingDown = true;
            this.slowdownFactor = 1.1 + this.random.nextDouble() * 0.15;
         } else {
            this.slowingDown = false;
         }

         this.nextSlowdownTime = System.currentTimeMillis() + 500L + this.random.nextInt(1500);
      }

      if (this.slowingDown) {
         var3 = (long)(var3 * this.slowdownFactor);
      }

      if (System.currentTimeMillis() > this.nextDelayJitterTime) {
         if (this.random.nextInt(100) >= 80) {
            var3 += 50L + this.random.nextInt(100);
         }

         this.nextDelayJitterTime = System.currentTimeMillis() + 500L + this.random.nextInt(1500);
      }

      this.clickEndTime = System.currentTimeMillis() + var3;
      this.keyUpTime = System.currentTimeMillis() + var3 / 2L - this.random.nextInt(10);
   }

   @Override
   public void onDisable() {
      this.keyUpTime = 0L;
      this.clickEndTime = 0L;
      this.attackKeyPressed = false;
   }

   @Override
   public void onSettingsChanged() {
      ClientUtils.sortMinMax(minCPS, maxCPS);
   }
}
