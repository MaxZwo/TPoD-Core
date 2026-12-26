package de.maxzwo.tpodcore.special.enchanter;

import java.util.UUID;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.jetbrains.annotations.NotNull;

public class EnchanterMenuHolder implements InventoryHolder {
   private final UUID playerUuid;
   private final EnchanterMenuHolder.MenuType menuType;

   public EnchanterMenuHolder(UUID playerUuid, EnchanterMenuHolder.MenuType menuType) {
      this.playerUuid = playerUuid;
      this.menuType = menuType;
   }

   public UUID getPlayerUuid() {
      return this.playerUuid;
   }

   public EnchanterMenuHolder.MenuType getMenuType() {
      return this.menuType;
   }

   @NotNull
   public Inventory getInventory() {
      throw new UnsupportedOperationException();
   }

   public enum MenuType {
      ENCHANTER,
      OVERVIEW;
   }
}
