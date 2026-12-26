package de.maxzwo.befehleregeln.gui;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.jetbrains.annotations.NotNull;

public class ChatColorMenuHolder implements InventoryHolder {
   private Inventory inventory;

   public void setInventory(Inventory inventory) {
      this.inventory = inventory;
   }

   @NotNull
   public Inventory getInventory() {
      return this.inventory;
   }
}
