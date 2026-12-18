package keystrokesmod.enums;

import keystrokesmod.unnamed.RenderColor;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public enum IndicatorProjectile {
   Ender_pearl(Items.ender_pearl, new RenderColor(210, 0, 255, 255)),
   Fireball(Items.fire_charge, new RenderColor(255, 150, 0, 255)),
   Arrow(Items.arrow, null);

   public static IndicatorProjectile[] values = new IndicatorProjectile[]{
      IndicatorProjectile.Arrow, IndicatorProjectile.Fireball, IndicatorProjectile.Ender_pearl
   };
   public ItemStack itemStack;
   public RenderColor color;

   public static IndicatorProjectile[] getValues() {
      return (IndicatorProjectile[])values.clone();
   }

    IndicatorProjectile(Item var3, RenderColor var4) {
      this.itemStack = new ItemStack(var3);
      this.color = var4;
   }

   public static IndicatorProjectile fromName(String var0) {
      return Enum.valueOf(IndicatorProjectile.class, var0);
   }
}
