package de.maxzwo.usershop;

import de.maxzwo.tpodcore.Shop536;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.block.Sign;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

public class ShopManager {
   private final UserShopPlugin plugin;
   private final NamespacedKey ownerKey;
   private final NamespacedKey amountKey;
   private final NamespacedKey priceKey;

   public ShopManager(UserShopPlugin plugin) {
      this.plugin = plugin;
      this.ownerKey = new NamespacedKey(plugin, "owner");
      this.amountKey = new NamespacedKey(plugin, "amount");
      this.priceKey = new NamespacedKey(plugin, "price");
   }

   public void createShop(Sign sign, UUID owner, int amount, double price) {
      PersistentDataContainer pdc = sign.getPersistentDataContainer();
      pdc.set(this.ownerKey, PersistentDataType.STRING, owner.toString());
      pdc.set(this.amountKey, PersistentDataType.INTEGER, amount);
      pdc.set(this.priceKey, PersistentDataType.DOUBLE, price);
      sign.update(true);
      this.refreshSign(sign);
   }

   public boolean isUserShop(Sign sign) {
      return sign.getPersistentDataContainer().has(this.ownerKey, PersistentDataType.STRING);
   }

   public UUID getOwner(Sign sign) {
      String owner = (String)sign.getPersistentDataContainer().get(this.ownerKey, PersistentDataType.STRING);
      return owner == null ? null : UUID.fromString(owner);
   }

   public Integer getAmount(Sign sign) {
      return (Integer)sign.getPersistentDataContainer().get(this.amountKey, PersistentDataType.INTEGER);
   }

   public Double getPrice(Sign sign) {
      return (Double)sign.getPersistentDataContainer().get(this.priceKey, PersistentDataType.DOUBLE);
   }

   public ItemFrame getItemFrameAbove(Block signBlock) {
      Block above = signBlock.getRelative(0, 1, 0);

      for (Entity entity : above.getWorld().getNearbyEntities(above.getLocation().add(0.5, 0.5, 0.5), 0.8, 0.8, 0.8)) {
         if (entity instanceof ItemFrame itemFrame) {
            return itemFrame;
         }
      }

      return null;
   }

   public Chest getChestBelow(Block signBlock) {
      Block below = signBlock.getRelative(0, -1, 0);
      return below.getState() instanceof Chest chest ? chest : null;
   }

   public boolean hasEnoughItems(Inventory inventory, Material material, int amount) {
      int found = 0;

      for (ItemStack item : inventory.getContents()) {
         if (item != null && item.getType() == material) {
            found += item.getAmount();
            if (found >= amount) {
               return true;
            }
         }
      }

      return false;
   }

   public void removeItems(Inventory inventory, Material material, int amount) {
      int left = amount;

      for (int i = 0; i < inventory.getSize(); i++) {
         ItemStack item = inventory.getItem(i);
         if (item != null && item.getType() == material) {
            if (item.getAmount() > left) {
               item.setAmount(item.getAmount() - left);
               inventory.setItem(i, item);
               return;
            }

            left -= item.getAmount();
            inventory.setItem(i, null);
            if (left <= 0) {
               return;
            }
         }
      }
   }

   public boolean canFit(Player var1, ItemStack var2) {
      return Shop536.canFit(var1, var2);
   }

   public void refreshSign(Sign var1) {
      Shop536.refreshShop(this, var1);
   }

   public boolean isShopWorking(Sign var1) {
      return Shop536.working(this, var1);
   }

   public String nice(Material material) {
      String[] parts = material.name().toLowerCase().split("_");
      StringBuilder result = new StringBuilder();

      for (String part : parts) {
         if (!part.isEmpty()) {
            result.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1)).append(" ");
         }
      }

      return result.toString().trim();
   }

   public String formatPrice(double var1) {
      return Shop536.number(var1);
   }

   private String shorten(String text, int maxLength) {
      return text.length() <= maxLength ? text : text.substring(0, maxLength);
   }

   public String colorize(String text) {
      return ChatColor.translateAlternateColorCodes('&', text);
   }

   private Component color(String text) {
      return LegacyComponentSerializer.legacyAmpersand().deserialize(text);
   }
}
