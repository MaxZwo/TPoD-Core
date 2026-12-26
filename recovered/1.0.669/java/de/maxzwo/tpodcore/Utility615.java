package de.maxzwo.tpodcore;

import java.util.Set;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

public final class Utility615 {
   public static ItemStack fix(ItemStack var0) {
      if (var0 != null && var0.hasItemMeta()) {
         ItemMeta var1 = var0.getItemMeta();
         String var2 = (String)var1.getPersistentDataContainer().get(new NamespacedKey("specialitems", "utility_type"), PersistentDataType.STRING);
         if (var2 != null && Set.of("barrier", "light", "frame").contains(var2)) {
            boolean var3 = var2.equals("barrier");
            boolean var4 = !var1.hasMaxStackSize()
               || var1.getMaxStackSize() != 1
               || var3 && (var0.getType() != Material.RED_STAINED_GLASS || !NamespacedKey.minecraft("red_stained_glass").equals(var1.getItemModel()));
            if (!var4) {
               return var0;
            }

            ItemStack var5 = var0.clone();
            if (var3) {
               var5.setType(Material.RED_STAINED_GLASS);
            }

            var1 = var5.getItemMeta();
            var1.setMaxStackSize(1);
            if (var3) {
               var1.setItemModel(NamespacedKey.minecraft("red_stained_glass"));
            }

            var5.setItemMeta(var1);
            return var5;
         } else {
            return var0;
         }
      } else {
         return var0;
      }
   }

   public static void apply(ItemStack var0) {
      ItemStack var1 = fix(var0);
      if (var1 != var0) {
         var0.setType(var1.getType());
         var0.setItemMeta(var1.getItemMeta());
      }
   }
}
