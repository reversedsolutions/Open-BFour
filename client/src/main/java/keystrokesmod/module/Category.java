package keystrokesmod.module;

import keystrokesmod.unnamed.CategoryPanel;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

public enum Category {
   scripts(new ItemStack(Items.redstone)),
   combat(new ItemStack(Items.diamond_sword)),
   player(new ItemStack(Items.golden_apple), new ItemStack(Items.golden_apple, 1, 1)),
   minigames(new ItemStack(Items.gold_ingot)),
   client(new ItemStack(Items.compass)),
   movement(new ItemStack(Items.diamond_boots)),
   render(new ItemStack(Items.ender_eye)),
   world(new ItemStack(Items.filled_map)),
   other(new ItemStack(Items.clock)),
   fun(new ItemStack(Items.slime_ball)),
   profiles(new ItemStack(Items.book));

   public ItemStack icon;
   public CategoryPanel panel;
   public static Category[] categoryValues = new Category[]{
      combat, Category.movement, player, Category.world, Category.render, minigames, Category.fun, Category.other, Category.client, scripts, Category.profiles
   };
   public static Category[] categories = getCategoryValues();
   public ItemStack enchantedIcon;

   public static Category fromName(String var0) {
      return Enum.valueOf(Category.class, var0);
   }

    Category(ItemStack var3) {
      this.icon = var3;
      this.enchantedIcon = var3.copy();
      NBTTagCompound var4 = new NBTTagCompound();
      NBTTagList var5 = new NBTTagList();
      var4.setTag("ench", var5);
      this.enchantedIcon.setTagCompound(var4);
   }

   public void setManager(CategoryPanel var1) {
      this.panel = var1;
   }

    Category(ItemStack var3, ItemStack var4) {
      this.icon = var3;
      this.enchantedIcon = var4;
   }

   public static Category[] getCategoryValues() {
      return (Category[])categoryValues.clone();
   }

   public CategoryPanel getManager() {
      return this.panel;
   }
}
