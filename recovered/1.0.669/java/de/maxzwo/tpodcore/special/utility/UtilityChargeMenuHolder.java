package de.maxzwo.tpodcore.special.utility;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

public class UtilityChargeMenuHolder implements InventoryHolder {
   private final String type;
   private final String paymentType;
   private int amount = 1;

   public UtilityChargeMenuHolder(String type) {
      this(type, "default");
   }

   public UtilityChargeMenuHolder(String type, String paymentType) {
      this.type = type;
      this.paymentType = paymentType;
   }

   public String getType() {
      return this.type;
   }

   public String getPaymentType() {
      return this.paymentType;
   }

   public int getAmount() {
      return this.amount;
   }

   public void setAmount(int amount) {
      this.amount = Math.max(1, amount);
   }

   public Inventory getInventory() {
      return null;
   }
}
