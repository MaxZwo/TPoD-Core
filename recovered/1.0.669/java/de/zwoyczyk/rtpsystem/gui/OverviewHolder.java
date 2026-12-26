package de.zwoyczyk.rtpsystem.gui;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.jetbrains.annotations.NotNull;

public final class OverviewHolder implements InventoryHolder {
   @NotNull
   public Inventory getInventory() {
      throw new UnsupportedOperationException();
   }
}
