package de.maxzwo.tpodcore;

import java.util.Collections;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public final class AuctionPane158 {
   private AuctionPane158() {
   }

   public static void fill(Inventory var0, String var1) {
      Material var2;
      if (var1.equals("expired")) {
         var2 = Material.YELLOW_STAINED_GLASS_PANE;
      } else if (var1.equals("sold")) {
         var2 = Material.LIME_STAINED_GLASS_PANE;
      } else if (var1.equals("deleted")) {
         var2 = Material.RED_STAINED_GLASS_PANE;
      } else {
         var2 = Material.LIGHT_BLUE_STAINED_GLASS_PANE;
      }

      for (int var3 = 9; var3 <= 17; var3++) {
         ItemStack var4 = new ItemStack(var2);
         ItemMeta var5 = var4.getItemMeta();
         if (var5 != null) {
            var5.setDisplayName(" ");
            var5.setLore(Collections.emptyList());
            var4.setItemMeta(var5);
         }

         var0.setItem(var3, var4);
      }
   }
}
