package keystrokesmod.module.player;

import java.util.ArrayList;
import java.util.HashMap;
import keystrokesmod.enums.ArmorPiece;
import keystrokesmod.enums.InvManagerAction;
import keystrokesmod.enums.InvMoveInventoryMode;
import keystrokesmod.module.Category;
import keystrokesmod.module.Module;
import keystrokesmod.module.movement.InvMove;
import keystrokesmod.module.setting.ButtonSetting;
import keystrokesmod.module.setting.SliderSetting;
import keystrokesmod.unnamed.BlockUtils;
import keystrokesmod.unnamed.ClientUtils;
import keystrokesmod.unnamed.HypixelUtils;
import keystrokesmod.unnamed.InvManagerSwordState;
import keystrokesmod.unnamed.InventorySnapshot;
import keystrokesmod.unnamed.KeystrokesMod;
import keystrokesmod.unnamed.ModuleManager;
import keystrokesmod.unnamed.PacketUtils;
import net.minecraft.client.gui.inventory.GuiChest;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemAppleGold;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemEgg;
import net.minecraft.item.ItemEnderPearl;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemSnowball;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import org.lwjgl.input.Mouse;

public class InvManager extends Module {
   public static SliderSetting autoArmor;
   public static SliderSetting blocksSlot;
   public static SliderSetting projectileSlot;
   public static SliderSetting pearlSlot;
   public static long clickCounter;
   public static SliderSetting chestStealer;
   public static long actionDelay;
   public static long chestTicks;
   public static SliderSetting goldenAppleSlot;
   public static ButtonSetting closeChest;
   public static SliderSetting speedPotionSlot;
   public static SliderSetting inventoryCleaner;
   public static ButtonSetting middleClickToClean;
   public static ButtonSetting disableInLobby;
   public static ButtonSetting closeInventory;
   public static ArmorPiece[] armorSlots = ArmorPiece.getValues();
   public static SliderSetting autoSort;
   public static SliderSetting swordSlot;
   public static ButtonSetting stealFromCustomChests;
   public static long actionTimer;

   static void refreshArmorData() {
      for (ArmorPiece var3 : armorSlots) {
         ItemStack var4 = var3.getItemStack();
         if (var4 != null && isArmor(var4)) {
            var3.armorScore = getArmorProtection(var4);
         } else {
            var3.armorScore = 0;
         }

         var3.tieCount = 0;
      }
   }

   public InvManager() {
      super("InvManager", Category.player, 0);
      this.addSetting(closeChest = new ButtonSetting("Close chest", false));
      this.addSetting(closeInventory = new ButtonSetting("Close inventory", false));
      this.addSetting(disableInLobby = new ButtonSetting("Disable in lobby", true));
      HashMap var1 = new HashMap();
      var1.put(-1.0, "§cDisabled");
      this.addSetting(autoArmor = new SliderSetting("Auto armor", " ticks", -1.0, -1.0, 20.0, 1.0, var1));
      this.addSetting(autoSort = new SliderSetting("Auto sort", " ticks", -1.0, -1.0, 20.0, 1.0, var1));
      this.addSetting(chestStealer = new SliderSetting("Chest stealer", " ticks", -1.0, -1.0, 20.0, 1.0, var1));
      this.addSetting(stealFromCustomChests = new ButtonSetting("Steal from custom chests", false));
      this.addSetting(inventoryCleaner = new SliderSetting("Inventory cleaner", " ticks", -1.0, -1.0, 20.0, 1.0, var1));
      this.addSetting(middleClickToClean = new ButtonSetting("Middle click to clean", false));
      HashMap var2 = new HashMap();
      var2.put(0.0, "§cDisabled");
      this.addSetting(swordSlot = new SliderSetting("Sword slot", "", 0.0, 0.0, 9.0, 1.0, var2));
      this.addSetting(blocksSlot = new SliderSetting("Blocks slot", "", 0.0, 0.0, 9.0, 1.0, var2));
      this.addSetting(goldenAppleSlot = new SliderSetting("Golden apple slot", "", 0.0, 0.0, 9.0, 1.0, var2));
      this.addSetting(projectileSlot = new SliderSetting("Projectile slot", "", 0.0, 0.0, 9.0, 1.0, var2));
      this.addSetting(speedPotionSlot = new SliderSetting("Speed potion slot", "", 0.0, 0.0, 9.0, 1.0, var2));
      this.addSetting(pearlSlot = new SliderSetting("Pearl slot", "", 0.0, 0.0, 9.0, 1.0, var2));
   }

   public static boolean clickSlot(int var0, int var1, int var2, InvManagerAction var3) {
      actionDelay = var3.getDelay();
      clickCounter++;
      ClientUtils.windowClick(var0, var1, var2);
      if (KeystrokesMod.debugMode) {
         ClientUtils.sendDebugMessage(ModuleManager.invManager, "&7Clicking slot &d" + var0 + " &7with button &d" + var1 + " &7and mode &d" + var2);
      }

      return actionDelay != 0L;
   }

   public static boolean isValidBlock(Item var0) {
      return var0 instanceof ItemBlock && BlockUtils.isPlaceableBlock(((ItemBlock)var0).getBlock());
   }

   public static boolean isSwordStack(ItemStack var0) {
      return isSword(var0);
   }

   public static int getArmorScore(ItemStack var0) {
      return getArmorProtection(var0);
   }

   @Override
   public void onDisable() {
      clickCounter = 0L;
      chestTicks = 0L;
      actionDelay = 0L;
      actionTimer = 0L;
   }

   public static boolean isArmorStack(ItemStack var0) {
      return isArmor(var0);
   }

   public static boolean isInLobby() {
      return disableInLobby.getValue() && (HypixelUtils.getDuelState() == 1 || HypixelUtils.getSkywarsState() == 2);
   }

   static boolean isSpeedPotion(ItemStack var0) {
      if (var0 != null && var0.getItem() instanceof ItemPotion) {
         for (PotionEffect var2 : ((ItemPotion)var0.getItem()).getEffects(var0)) {
            String var3 = var2.toString();
            if (var3.contains("moveSpeed")) {
               return true;
            }
         }
      }

      return false;
   }

   static boolean handleSwordSlot(InventorySnapshot var0, boolean var1) {
      if (var0.bestSword[1] != -1.0) {
         if (!swordSlot.isModified()) {
            if (!var1) {
               return clickSlot((int)var0.bestSword[0], 0, 1, InvManagerAction.SORT);
            }
         } else if (var0.bestSword[1] > InvManagerSwordState.currentSwordScore) {
            int var2 = (int)var0.bestSword[0];
            if (var1) {
               var2 = var2 >= 9 ? var2 : var2 + 36;
            }

            return clickSlot(var2, (int)(swordSlot.getValue() - 1.0), 2, InvManagerAction.SORT);
         }
      }

      return false;
   }

   static int getArmorProtection(ItemStack var0) {
      return ((ItemArmor)var0.getItem()).damageReduceAmount + EnchantmentHelper.getEnchantmentModifierDamage(new ItemStack[]{var0}, DamageSource.generic);
   }

   public static void tickInventoryManager() {
      if (mc.currentScreen == null || isInLobby()) {
         chestTicks = 0L;
      } else if (!PacketUtils.clickWindowSent
         && (!PacketUtils.openInventorySent || ModuleManager.isEnabled(ModuleManager.invMove) && InvMove.inventoryMode == InvMoveInventoryMode.Close)) {
         if (++actionTimer >= actionDelay) {
            clickCounter = 0L;
            actionTimer = 0L;
            if (!(mc.currentScreen instanceof GuiInventory)) {
               if (mc.currentScreen instanceof GuiChest) {
                  chestTicks++;
                  if (chestStealer.isModified() && chestTicks > 1L) {
                     IInventory var0 = ClientUtils.getChestInventory();
                     if (!stealFromCustomChests.getValue() && !var0.getName().contains("Chest")) {
                        return;
                     }

                     refreshArmorData();
                     InventorySnapshot var1 = new InventorySnapshot(var0, false);
                     InventorySnapshot var2 = new InventorySnapshot(mc.thePlayer.inventory, true);
                     var1.invalidateIfWorseThan(var2);
                     if (var2.size == var2.itemCount) {
                        for (int var18 = 0; var18 < var1.size; var18++) {
                           ItemStack var22 = var1.inventory.getStackInSlot(var18);
                           if (var22 != null) {
                              Item var29 = var22.getItem();
                              if (isValidBlock(var29)
                                 || var29 instanceof ItemAppleGold
                                 || var29 instanceof ItemSnowball
                                 || var29 instanceof ItemEgg
                                 || var29 instanceof ItemEnderPearl) {
                                 for (int var40 = 0; var40 < var2.size; var40++) {
                                    ItemStack var53 = var2.inventory.getStackInSlot(var40);
                                    if (var53 != null
                                       && var29 == var53.getItem()
                                       && var53.stackSize < var53.getMaxStackSize()
                                       && (!isValidBlock(var29) || ((ItemBlock)var29).getBlock() == ((ItemBlock)var53.getItem()).getBlock())
                                       && clickSlot(var18, 0, 1, InvManagerAction.STEALER)) {
                                       return;
                                    }
                                 }
                              }
                           }
                        }
                     } else {
                        if (handleSwordSlot(var1, false)) {
                           return;
                        }

                        for (int var3 = 0; var3 < var1.armorInfo[0].length; var3++) {
                           if (var1.armorInfo[1][var3] != -1
                              && var1.armorInfo[1][var3] > armorSlots[var3].armorScore
                              && clickSlot(var1.armorInfo[0][var3], 0, 1, InvManagerAction.STEALER)) {
                              return;
                           }
                        }

                        for (int var17 = 0; var17 < var1.size; var17++) {
                           ItemStack var4 = var1.inventory.getStackInSlot(var17);
                           if (var4 != null && !isSword(var4) && !isArmor(var4)) {
                              Item var5 = var4.getItem();
                              if (!isValidBlock(var5)) {
                                 if (!(var5 instanceof ItemAppleGold)) {
                                    if (var5 instanceof ItemSnowball || var5 instanceof ItemEgg) {
                                       int var37 = (int)(projectileSlot.getValue() - 1.0);
                                       if (var37 == -1) {
                                          if (clickSlot(var17, 0, 1, InvManagerAction.STEALER)) {
                                             return;
                                          }
                                          continue;
                                       }

                                       ItemStack var50 = var2.inventory.getStackInSlot(var37);
                                       if (var50 == null || !(var50.getItem() instanceof ItemSnowball) && !(var50.getItem() instanceof ItemEgg)) {
                                          if (clickSlot(var17, var37, 2, InvManagerAction.STEALER)) {
                                             return;
                                          }
                                       } else if (var4.stackSize > var50.stackSize) {
                                          boolean var8;
                                          if (var5 != var50.getItem()) {
                                             var8 = clickSlot(var17, var37, 2, InvManagerAction.STEALER);
                                          } else if (var4.stackSize > 16) {
                                             var8 = clickSlot(var17, var37, 2, InvManagerAction.STEALER);
                                          } else {
                                             var8 = clickSlot(var17, 0, 1, InvManagerAction.STEALER);
                                          }

                                          if (var8) {
                                             return;
                                          }
                                       }
                                    } else if (!(var5 instanceof ItemPotion)) {
                                       if (var5 instanceof ItemEnderPearl) {
                                          int var6 = (int)(pearlSlot.getValue() - 1.0);
                                          if (var6 == -1) {
                                             if (clickSlot(var17, 0, 1, InvManagerAction.STEALER)) {
                                                return;
                                             }
                                             continue;
                                          }

                                          ItemStack var7 = var2.inventory.getStackInSlot(var6);
                                          if ((var7 == null || !(var7.getItem() instanceof ItemEnderPearl))
                                             && clickSlot(var17, var6, 2, InvManagerAction.STEALER)) {
                                             return;
                                          }
                                       }
                                    } else if (isSpeedPotion(var4)) {
                                       int var36 = (int)(speedPotionSlot.getValue() - 1.0);
                                       if (var36 == -1) {
                                          if (clickSlot(var17, 0, 1, InvManagerAction.STEALER)) {
                                             return;
                                          }
                                          continue;
                                       }

                                       ItemStack var49 = var2.inventory.getStackInSlot(var36);
                                       if (!isSpeedPotion(var49) && clickSlot(var17, var36, 2, InvManagerAction.STEALER)) {
                                          return;
                                       }
                                    }
                                 } else {
                                    int var38 = (int)(goldenAppleSlot.getValue() - 1.0);
                                    if (var38 == -1) {
                                       if (clickSlot(var17, 0, 1, InvManagerAction.STEALER)) {
                                          return;
                                       }
                                       continue;
                                    }

                                    ItemStack var51 = var2.inventory.getStackInSlot(var38);
                                    if ((var51 == null || !(var51.getItem() instanceof ItemAppleGold)) && clickSlot(var17, var38, 2, InvManagerAction.STEALER)) {
                                       return;
                                    }
                                 }
                              } else {
                                 int var39 = (int)(blocksSlot.getValue() - 1.0);
                                 if (var39 == -1) {
                                    if (clickSlot(var17, 0, 1, InvManagerAction.STEALER)) {
                                       return;
                                    }
                                    continue;
                                 }

                                 ItemStack var52 = var2.inventory.getStackInSlot(var39);
                                 if ((
                                       var52 == null
                                          || !isValidBlock(var52.getItem())
                                          || ((ItemBlock)var5).getBlock() != ((ItemBlock)var52.getItem()).getBlock() && var4.stackSize > var52.stackSize
                                    )
                                    && clickSlot(var17, var39, 2, InvManagerAction.STEALER)) {
                                    return;
                                 }
                              }

                              if ((!(var5 instanceof ItemBlock) || isValidBlock(var5)) && clickSlot(var17, 0, 1, InvManagerAction.STEALER)) {
                                 return;
                              }
                           }
                        }
                     }

                     if (closeChest.getValue()) {
                        mc.thePlayer.closeScreen();
                     }
                  }
               }
            } else if (autoArmor.isModified() || autoSort.isModified() || inventoryCleaner.isModified()) {
               refreshArmorData();
               InventorySnapshot var10 = new InventorySnapshot(mc.thePlayer.inventory, true);
               if (autoArmor.isModified()) {
                  for (int var11 = 0; var11 < var10.armorInfo[0].length; var11++) {
                     if (var10.armorInfo[1][var11] != -1) {
                        ArmorPiece var14 = armorSlots[var11];
                        if (var10.armorInfo[1][var11] > var14.armorScore) {
                           if (var14.getItemStack() != null) {
                              clickSlot(var14.inventorySlot, 0, 4, InvManagerAction.AUTOARMOR);
                           }

                           int var19 = var10.armorInfo[0][var11];
                           if (clickSlot(var19 >= 9 ? var19 : var19 + 36, 0, 1, InvManagerAction.AUTOARMOR)) {
                              return;
                           }
                        }
                     }
                  }
               }

               if (autoSort.isModified()) {
                  if (handleSwordSlot(var10, true)) {
                     return;
                  }

                  for (int var12 = 0; var12 < var10.size; var12++) {
                     ItemStack var15 = var10.inventory.getStackInSlot(var12);
                     if (var15 != null && !isSword(var15) && !isArmor(var15)) {
                        Item var20 = var15.getItem();
                        if (!isValidBlock(var20)) {
                           if (!(var20 instanceof ItemAppleGold)) {
                              if (var20 instanceof ItemSnowball || var20 instanceof ItemEgg) {
                                 int var25 = (int)(projectileSlot.getValue() - 1.0);
                                 if (var25 != -1 && var12 != var25) {
                                    ItemStack var32 = var10.inventory.getStackInSlot(var25);
                                    int var43 = var12 >= 9 ? var12 : var12 + 36;
                                    if (var32 != null && (var32.getItem() instanceof ItemSnowball || var32.getItem() instanceof ItemEgg)) {
                                       if (var15.stackSize < 16) {
                                          if (var32.stackSize < 16) {
                                             if (var20 != var32.getItem()) {
                                                if (var15.stackSize > var32.stackSize && clickSlot(var43, var25, 2, InvManagerAction.SORT)) {
                                                   return;
                                                }
                                             } else if ((var10.emptySlotCount != 0 || var12 == var43) && clickSlot(var43, 0, 1, InvManagerAction.SORT)) {
                                                return;
                                             }
                                          }
                                       } else if (var15.stackSize > var32.stackSize && clickSlot(var43, var25, 2, InvManagerAction.SORT)) {
                                          return;
                                       }
                                    } else if (clickSlot(var43, var25, 2, InvManagerAction.SORT)) {
                                       return;
                                    }
                                 }
                              } else if (!(var20 instanceof ItemPotion)) {
                                 if (var20 instanceof ItemEnderPearl) {
                                    int var23 = (int)(pearlSlot.getValue() - 1.0);
                                    if (var23 != -1 && var12 != var23) {
                                       ItemStack var30 = var10.inventory.getStackInSlot(var23);
                                       if (var30 == null || !(var30.getItem() instanceof ItemEnderPearl)) {
                                          int var41 = var12 >= 9 ? var12 : var12 + 36;
                                          if (clickSlot(var41, var23, 2, InvManagerAction.SORT)) {
                                             return;
                                          }
                                       }
                                    }
                                 }
                              } else {
                                 int var24 = (int)(speedPotionSlot.getValue() - 1.0);
                                 if (var24 != -1 && var12 != var24 && isSpeedPotion(var15)) {
                                    ItemStack var31 = var10.inventory.getStackInSlot(var24);
                                    if (!isSpeedPotion(var31)) {
                                       int var42 = var12 >= 9 ? var12 : var12 + 36;
                                       if (clickSlot(var42, var24, 2, InvManagerAction.SORT)) {
                                          return;
                                       }
                                    }
                                 }
                              }
                           } else {
                              int var26 = (int)(goldenAppleSlot.getValue() - 1.0);
                              if (var26 != -1 && var12 != var26) {
                                 ItemStack var33 = var10.inventory.getStackInSlot(var26);
                                 if (var33 == null || !(var33.getItem() instanceof ItemAppleGold)) {
                                    int var44 = var12 >= 9 ? var12 : var12 + 36;
                                    if (clickSlot(var44, var26, 2, InvManagerAction.SORT)) {
                                       return;
                                    }
                                 }
                              }
                           }
                        } else {
                           int var27 = (int)(blocksSlot.getValue() - 1.0);
                           if (var27 != -1 && var12 != var27) {
                              ItemStack var34 = var10.inventory.getStackInSlot(var27);
                              int var45 = var12 >= 9 ? var12 : var12 + 36;
                              if (var34 != null && isValidBlock(var34.getItem())) {
                                 if (var34.stackSize < 64) {
                                    if (var20 == var34.getItem() && var15.getMetadata() == var34.getMetadata()) {
                                       if (var15.stackSize != 64) {
                                          if ((var10.emptySlotCount != 0 || var12 == var45) && clickSlot(var45, 0, 1, InvManagerAction.SORT)) {
                                             return;
                                          }
                                       } else if (clickSlot(var45, var27, 2, InvManagerAction.SORT)) {
                                          return;
                                       }
                                    } else if (var15.stackSize > var34.stackSize && clickSlot(var45, var27, 2, InvManagerAction.SORT)) {
                                       return;
                                    }
                                 }
                              } else if (clickSlot(var45, var27, 2, InvManagerAction.SORT)) {
                                 return;
                              }
                           }
                        }
                     }
                  }
               }

               if (inventoryCleaner.isModified() && (!middleClickToClean.getValue() || Mouse.isButtonDown(2))) {
                  ArrayList var13 = new ArrayList();

                  for (int var16 = 0; var16 < var10.size; var16++) {
                     ItemStack var21 = var10.inventory.getStackInSlot(var16);
                     if (var21 != null) {
                        Item var28 = var21.getItem();
                        int var35 = var16 >= 9 ? var16 : var16 + 36;
                        if (!isSword(var21)) {
                           if (!isArmor(var21)) {
                              if (isValidBlock(var28)
                                 || var28 instanceof ItemAppleGold
                                 || var28 instanceof ItemSnowball
                                 || var28 instanceof ItemEgg
                                 || var28 instanceof ItemEnderPearl
                                 || var28 == Items.arrow
                                 || var28 == Items.spawn_egg) {
                                 continue;
                              }

                              if (!(var28 instanceof ItemPotion)) {
                                 if (var21.getMaxStackSize() == 1) {
                                    int var46 = Item.getIdFromItem(var28);
                                    if (!var13.contains(var46)) {
                                       var13.add(var46);
                                       continue;
                                    }
                                 }
                              } else if (!isHarmfulPotion(var21)) {
                                 continue;
                              }
                           } else {
                              ItemArmor var47 = (ItemArmor)var28;
                              int var54 = 3 - var47.armorType;
                              int var55 = getArmorProtection(var21);
                              int var9 = armorSlots[var54].armorScore;
                              if (var9 < var55 || var9 == var55 && ++armorSlots[var54].tieCount <= 1) {
                                 continue;
                              }
                           }
                        } else {
                           double var48 = ClientUtils.getAttackDamage(var21);
                           if (InvManagerSwordState.currentSwordScore < var48
                              || InvManagerSwordState.currentSwordScore == var48 && ++InvManagerSwordState.swordScoreTieCount <= 2) {
                              continue;
                           }
                        }

                        if (clickSlot(var35, 1, 4, InvManagerAction.CLEANER)) {
                           return;
                        }
                     }
                  }
               }

               if (closeInventory.getValue()) {
                  mc.thePlayer.closeScreen();
               }
            }
         }
      }
   }

   static boolean isArmor(ItemStack var0) {
      return var0.getItem() instanceof ItemArmor;
   }

   static boolean isHarmfulPotion(ItemStack var0) {
      if (var0 != null && var0.getItem() instanceof ItemPotion) {
         for (PotionEffect var2 : ((ItemPotion)var0.getItem()).getEffects(var0)) {
            String var3 = var2.toString();
            if (var3.contains("poison") || var3.contains("moveSlowdown")) {
               return true;
            }
         }
      }

      return false;
   }

   public static boolean isSword(ItemStack var0) {
      return var0.getItem() instanceof ItemSword;
   }
}
