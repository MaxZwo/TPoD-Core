package de.maxzwo.tpodcore;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

final class AuctionModule$MenuHolder implements InventoryHolder {
   final String id;
   final String state;
   Inventory inventory;

   AuctionModule$MenuHolder(String var1, String var2) {
      this.id = var1;
      this.state = var2 == null ? "" : var2;
   }

   public Inventory getInventory() {
      return this.inventory;
   }
}
