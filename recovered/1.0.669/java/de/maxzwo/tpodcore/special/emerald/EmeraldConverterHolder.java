package de.maxzwo.tpodcore.special.emerald;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.jetbrains.annotations.NotNull;

public class EmeraldConverterHolder implements InventoryHolder {
   @NotNull
   public Inventory getInventory() {
      throw new UnsupportedOperationException("Dieses Inventory wird extern verwaltet.");
   }
}
