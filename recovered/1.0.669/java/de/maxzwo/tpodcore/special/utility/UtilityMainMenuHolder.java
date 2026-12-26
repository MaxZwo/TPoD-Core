package de.maxzwo.tpodcore.special.utility;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

public class UtilityMainMenuHolder implements InventoryHolder {
   private final String type;

   public UtilityMainMenuHolder(String type) {
      this.type = type;
   }

   public String getType() {
      return this.type;
   }

   public Inventory getInventory() {
      return null;
   }
}
