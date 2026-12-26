package de.zwoyczyk.rtpsystem.gui;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.jetbrains.annotations.NotNull;

public final class TeleportHolder implements InventoryHolder {
   private final String displayName;
   private final String worldName;
   private final boolean nether;
   private final TeleportHolder.ReturnTarget returnTarget;

   public TeleportHolder(String displayName, String worldName, boolean nether, TeleportHolder.ReturnTarget returnTarget) {
      this.displayName = displayName;
      this.worldName = worldName;
      this.nether = nether;
      this.returnTarget = returnTarget;
   }

   public String getDisplayName() {
      return this.displayName;
   }

   public String getWorldName() {
      return this.worldName;
   }

   public boolean isNether() {
      return this.nether;
   }

   public TeleportHolder.ReturnTarget getReturnTarget() {
      return this.returnTarget;
   }

   @NotNull
   public Inventory getInventory() {
      throw new UnsupportedOperationException();
   }

   public enum ReturnTarget {
      OVERVIEW,
      NETHER_PORTAL;
   }
}
