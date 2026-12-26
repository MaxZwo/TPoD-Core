package de.maxzwo.tpodcore;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public final class AuctionOpenCompat {
   private AuctionOpenCompat() {
   }

   public static void open(Player var0, Inventory var1) {
      try {
         applyOwnPanes(var1);
      } catch (Throwable var3) {
      }

      var0.openInventory(var1);
   }

   private static void applyOwnPanes(Inventory var0) {
      if (var0 != null && var0.getSize() == 45) {
         ItemStack var1 = var0.getItem(2);
         ItemStack var2 = var0.getItem(3);
         ItemStack var3 = var0.getItem(5);
         ItemStack var4 = var0.getItem(6);
         if (var1 != null && var2 != null && var3 != null && var4 != null) {
            Material var5 = Material.LIGHT_BLUE_STAINED_GLASS_PANE;
            if (glow(var2)) {
               var5 = Material.YELLOW_STAINED_GLASS_PANE;
            } else if (glow(var3)) {
               var5 = Material.LIME_STAINED_GLASS_PANE;
            } else if (glow(var4)) {
               var5 = Material.RED_STAINED_GLASS_PANE;
            }

            ItemStack var6 = blankPane(var5);

            for (int var7 = 9; var7 <= 17; var7++) {
               var0.setItem(var7, var6);
            }
         }
      }
   }

   private static boolean glow(ItemStack var0) {
      if (var0 == null) {
         return false;
      }

      ItemMeta var1 = var0.getItemMeta();
      return var1 != null && var1.hasEnchants();
   }

   private static ItemStack blankPane(Material var0) {
      ItemStack var1 = new ItemStack(var0);
      ItemMeta var2 = var1.getItemMeta();
      if (var2 != null) {
         var2.setDisplayName(" ");
         var2.setLore(null);
         var1.setItemMeta(var2);
      }

      return var1;
   }
}
