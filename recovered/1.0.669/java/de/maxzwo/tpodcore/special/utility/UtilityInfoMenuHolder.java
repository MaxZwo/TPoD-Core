package de.maxzwo.tpodcore.special.utility;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

public class UtilityInfoMenuHolder implements InventoryHolder {
   private final String type;

   public UtilityInfoMenuHolder(String type) {
      this.type = type;
   }

   public String getType() {
      return this.type;
   }

   public Inventory getInventory() {
      return null;
   }
}
