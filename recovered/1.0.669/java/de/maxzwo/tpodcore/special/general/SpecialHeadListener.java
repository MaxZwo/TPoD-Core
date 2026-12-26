package de.maxzwo.tpodcore.special.general;

import de.maxzwo.tpodcore.TPoDCore419;
import java.util.Base64;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.block.Skull;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

public class SpecialHeadListener implements Listener {
   private final TPoDCore419 plugin;
   private final NamespacedKey storedItemKey;

   public SpecialHeadListener(TPoDCore419 plugin) {
      this.plugin = plugin;
      this.storedItemKey = new NamespacedKey("specialitems", "stored_special_head_item");
   }

   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
   public void onHeadPlace(BlockPlaceEvent event) {
      Block block = event.getBlockPlaced();
      if (block.getState() instanceof Skull skull) {
         ItemStack item = event.getItemInHand();
         if (item != null && !item.getType().isAir()) {
            ItemMeta meta = item.getItemMeta();
            if (meta != null) {
               boolean hasCustomName = meta.hasDisplayName();
               boolean hasPersistentData = !meta.getPersistentDataContainer().getKeys().isEmpty();
               if (hasCustomName || hasPersistentData) {
                  ItemStack storedItem = item.clone();
                  storedItem.setAmount(1);
                  String serialized = this.serializeItem(storedItem);
                  if (serialized != null) {
                     PersistentDataContainer blockData = skull.getPersistentDataContainer();
                     blockData.set(this.storedItemKey, PersistentDataType.STRING, serialized);
                     skull.update(true, false);
                  }
               }
            }
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
   public void onHeadBreak(BlockBreakEvent event) {
      Block block = event.getBlock();
      if (block.getState() instanceof Skull skull) {
         PersistentDataContainer blockData = skull.getPersistentDataContainer();
         String serialized = (String)blockData.get(this.storedItemKey, PersistentDataType.STRING);
         if (serialized != null && !serialized.isBlank()) {
            ItemStack storedItem = this.deserializeItem(serialized);
            if (storedItem != null && !storedItem.getType().isAir()) {
               event.setDropItems(false);
               event.setExpToDrop(0);
               storedItem.setAmount(1);
               Location dropLocation = block.getLocation().add(0.5, 0.25, 0.5);
               block.getWorld().dropItemNaturally(dropLocation, storedItem);
            } else {
               this.plugin.getLogger().warning("Ein Special-Kopf konnte beim Abbauen nicht wiederhergestellt werden!");
            }
         }
      }
   }

   private String serializeItem(ItemStack item) {
      try {
         byte[] bytes = item.serializeAsBytes();
         return Base64.getEncoder().encodeToString(bytes);
      } catch (Exception exception) {
         this.plugin.getLogger().severe("Fehler beim Speichern eines Special-Kopfes: " + exception.getMessage());
         exception.printStackTrace();
         return null;
      }
   }

   private ItemStack deserializeItem(String serialized) {
      try {
         byte[] bytes = Base64.getDecoder().decode(serialized);
         return ItemStack.deserializeBytes(bytes);
      } catch (Exception exception) {
         this.plugin.getLogger().severe("Fehler beim Wiederherstellen eines Special-Kopfes: " + exception.getMessage());
         exception.printStackTrace();
         return null;
      }
   }
}
