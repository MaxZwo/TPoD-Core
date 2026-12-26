package de.maxzwo.tpodcore;

import java.util.Collections;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;

public final class AuctionOverlay157 implements Listener {
   private AuctionOverlay157(Object var1) {
      Bukkit.getPluginManager().registerEvents(this, (Plugin)var1);
   }

   public static void start(Object var0) {
      try {
         new AuctionOverlay157(var0);
      } catch (Throwable var2) {
      }
   }

   @EventHandler(priority = EventPriority.MONITOR)
   public void onOpen(InventoryOpenEvent var1) {
      String var2 = var1.getView().getTitle();
      if (var2 != null && var2.contains("Eigene Auktionen")) {
         Inventory var3 = var1.getInventory();
         Material var4 = Material.LIGHT_BLUE_STAINED_GLASS_PANE;
         if (this.glowing(var3.getItem(3))) {
            var4 = Material.YELLOW_STAINED_GLASS_PANE;
         } else if (this.glowing(var3.getItem(5))) {
            var4 = Material.LIME_STAINED_GLASS_PANE;
         } else if (this.glowing(var3.getItem(6))) {
            var4 = Material.RED_STAINED_GLASS_PANE;
         }

         for (int var5 = 9; var5 <= 17; var5++) {
            var3.setItem(var5, this.pane(var4));
         }
      }
   }

   private boolean glowing(ItemStack var1) {
      if (var1 == null) {
         return false;
      }

      ItemMeta var2 = var1.getItemMeta();
      return var2 != null && var2.hasEnchants();
   }

   private ItemStack pane(Material var1) {
      ItemStack var2 = new ItemStack(var1);
      ItemMeta var3 = var2.getItemMeta();
      if (var3 != null) {
         var3.setDisplayName(" ");
         var3.setLore(Collections.emptyList());
         var2.setItemMeta(var3);
      }

      return var2;
   }
}
