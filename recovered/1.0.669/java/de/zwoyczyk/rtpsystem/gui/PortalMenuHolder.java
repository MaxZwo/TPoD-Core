package de.zwoyczyk.rtpsystem.gui;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.jetbrains.annotations.NotNull;

public final class PortalMenuHolder implements InventoryHolder {
   private final PortalMenuHolder.Type type;

   public PortalMenuHolder(PortalMenuHolder.Type type) {
      this.type = type;
   }

   public PortalMenuHolder.Type getType() {
      return this.type;
   }

   @NotNull
   public Inventory getInventory() {
      throw new UnsupportedOperationException();
   }

   public enum Type {
      NETHER,
      END;
   }
}
