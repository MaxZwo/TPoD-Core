package de.maxzwo.tpodcore.special.specialitem;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.jetbrains.annotations.NotNull;

public class SpecialMenuHolder implements InventoryHolder {
   private final String category;
   private final int page;

   public SpecialMenuHolder(String category, int page) {
      this.category = category;
      this.page = page;
   }

   public String getCategory() {
      return this.category;
   }

   public int getPage() {
      return this.page;
   }

   @NotNull
   public Inventory getInventory() {
      throw new UnsupportedOperationException("Dieses Inventory wird dynamisch erstellt.");
   }
}
