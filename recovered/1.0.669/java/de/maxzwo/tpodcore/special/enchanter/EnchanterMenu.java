package de.maxzwo.tpodcore.special.enchanter;

import de.maxzwo.tpodcore.ItemText584;
import de.maxzwo.tpodcore.TPoDCore419;
import java.util.HashMap;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class EnchanterMenu implements Listener {
   private static final int ITEM_SLOT = 10;
   private static final int BOOK_SLOT = 13;
   private static final int RESULT_SLOT = 16;
   private static final int OVERVIEW_SLOT = 31;
   private static final int BACK_SLOT = 0;
   private final TPoDCore419 plugin;
   private final MiniMessage miniMessage = MiniMessage.miniMessage();

   public EnchanterMenu(TPoDCore419 plugin) {
      this.plugin = plugin;
   }

   public void openMainMenu(Player player) {
      EnchanterMenuHolder holder = new EnchanterMenuHolder(player.getUniqueId(), EnchanterMenuHolder.MenuType.ENCHANTER);
      Inventory inventory = Bukkit.createInventory(holder, 36, this.createTitle());
      this.fillInventoryWithGrayGlass(inventory);
      inventory.setItem(10, this.createInputPlaceholder("&7Itemablage"));
      inventory.setItem(13, this.createInputPlaceholder("&7Buchablage"));
      inventory.setItem(16, this.createInputPlaceholder("&7Ergebnis"));
      inventory.setItem(31, this.createOverviewButton());
      player.openInventory(inventory);
   }

   public void openOverview(Player player) {
      EnchanterMenuHolder holder = new EnchanterMenuHolder(player.getUniqueId(), EnchanterMenuHolder.MenuType.OVERVIEW);
      Inventory inventory = Bukkit.createInventory(holder, 45, this.createTitle());
      this.fillInventoryWithGrayGlass(inventory);
      inventory.setItem(0, this.createBackButton());
      inventory.setItem(4, new ItemStack(Material.ENCHANTED_BOOK));
      inventory.setItem(19, this.plugin.si573_getItemFactory().createSoulboundEnchanterBook());
      inventory.setItem(20, this.plugin.si573_getItemFactory().createEmeraldGreenBook());
      inventory.setItem(21, this.plugin.si573_getItemFactory().createValentinesBook());
      inventory.setItem(23, this.plugin.si573_getItemFactory().createEasterBook());
      inventory.setItem(24, this.plugin.si573_getItemFactory().createAnniversaryBook());
      inventory.setItem(25, this.plugin.si573_getItemFactory().createSummerBook());
      inventory.setItem(30, this.plugin.si573_getItemFactory().createChristmasBook());
      inventory.setItem(32, this.plugin.si573_getItemFactory().createHalloweenBook());
      player.openInventory(inventory);
   }

   @EventHandler
   public void onInventoryClick(InventoryClickEvent event) {
      if (event.getWhoClicked() instanceof Player player) {
         if (event.getInventory().getHolder() instanceof EnchanterMenuHolder holder) {
            if (holder.getMenuType() == EnchanterMenuHolder.MenuType.OVERVIEW) {
               event.setCancelled(true);
               if (event.getRawSlot() == 0) {
                  this.openMainMenu(player);
               }
            } else {
               Inventory inventory = event.getInventory();
               int slot = event.getRawSlot();
               if (slot >= inventory.getSize()) {
                  if (event.isShiftClick()) {
                     event.setCancelled(true);
                  }
               } else if (slot == 10) {
                  ItemStack current = inventory.getItem(10);
                  if (this.isPlaceholder(current)) {
                     inventory.setItem(10, null);
                  }

                  event.setCancelled(false);
                  Bukkit.getScheduler().runTask(this.plugin, () -> {
                     this.restorePlaceholders(inventory);
                     this.updateResult(inventory);
                  });
               } else if (slot == 13) {
                  ItemStack current = inventory.getItem(13);
                  if (this.isPlaceholder(current)) {
                     inventory.setItem(13, null);
                  }

                  event.setCancelled(false);
                  Bukkit.getScheduler().runTask(this.plugin, () -> {
                     this.restorePlaceholders(inventory);
                     this.updateResult(inventory);
                  });
               } else {
                  event.setCancelled(true);
                  if (slot == 16) {
                     this.takeResult(player, inventory);
                  } else {
                     if (slot == 31) {
                        this.returnInputs(player, inventory);
                        this.openOverview(player);
                     }
                  }
               }
            }
         }
      }
   }

   @EventHandler
   public void onInventoryDrag(InventoryDragEvent event) {
      if (event.getInventory().getHolder() instanceof EnchanterMenuHolder) {
         for (int slot : event.getRawSlots()) {
            if (slot < event.getInventory().getSize()) {
               event.setCancelled(true);
               return;
            }
         }
      }
   }

   private void updateResult(Inventory inventory) {
      ItemStack item = this.getRealItem(inventory.getItem(10));
      ItemStack book = this.getRealItem(inventory.getItem(13));
      if (item != null && book != null) {
         if (!this.plugin.si573_getItemFactory().isSoulboundBook(book)) {
            inventory.setItem(16, this.createInputPlaceholder("&cFalsches Buch"));
         } else if (!this.plugin.si573_getItemFactory().canApplySoulbound(item)) {
            inventory.setItem(16, this.createInputPlaceholder("&cNicht anwendbar"));
         } else {
            ItemStack result = this.plugin.si573_getItemFactory().applySoulbound(item);
            if (result == null) {
               inventory.setItem(16, this.createInputPlaceholder("&cNicht anwendbar"));
            } else {
               inventory.setItem(16, result);
            }
         }
      } else {
         inventory.setItem(16, this.createInputPlaceholder("&7Ergebnis"));
      }
   }

   private void takeResult(Player player, Inventory inventory) {
      ItemStack result = inventory.getItem(16);
      if (result != null && !result.getType().isAir() && !this.isPlaceholder(result)) {
         ItemStack input = this.getRealItem(inventory.getItem(10));
         ItemStack book = this.getRealItem(inventory.getItem(13));
         if (input != null && book != null) {
            inventory.setItem(10, this.createInputPlaceholder("&7Itemablage"));
            if (book.getAmount() > 1) {
               book.setAmount(book.getAmount() - 1);
               inventory.setItem(13, book);
            } else {
               inventory.setItem(13, this.createInputPlaceholder("&7Buchablage"));
            }

            inventory.setItem(16, this.createInputPlaceholder("&7Ergebnis"));
            HashMap<Integer, ItemStack> leftover = player.getInventory().addItem(new ItemStack[]{result});
            if (!leftover.isEmpty()) {
               leftover.values().forEach(leftoverItem -> player.getWorld().dropItemNaturally(player.getLocation(), leftoverItem));
            }

            player.sendMessage(
               ((TextComponent)((TextComponent)Component.text("Dein Item wurde mit ").color(NamedTextColor.GREEN))
                     .append(Component.text("Seelengebunden").color(NamedTextColor.YELLOW)))
                  .append(Component.text(".").color(NamedTextColor.GREEN))
            );
            Bukkit.getScheduler().runTask(this.plugin, () -> this.updateResult(inventory));
         }
      }
   }

   @EventHandler
   public void onInventoryClose(InventoryCloseEvent event) {
      if (event.getPlayer() instanceof Player player) {
         if (event.getInventory().getHolder() instanceof EnchanterMenuHolder holder) {
            if (holder.getMenuType() == EnchanterMenuHolder.MenuType.ENCHANTER) {
               this.returnInputs(player, event.getInventory());
            }
         }
      }
   }

   private void returnInputs(Player player, Inventory inventory) {
      this.returnItem(player, inventory, 10);
      this.returnItem(player, inventory, 13);
      inventory.setItem(16, this.createInputPlaceholder("&7Ergebnis"));
   }

   private void returnItem(Player player, Inventory inventory, int slot) {
      ItemStack item = this.getRealItem(inventory.getItem(slot));
      if (item != null) {
         inventory.setItem(slot, this.createNormalGlass());
         HashMap<Integer, ItemStack> leftover = player.getInventory().addItem(new ItemStack[]{item});
         if (!leftover.isEmpty()) {
            leftover.values().forEach(leftoverItem -> player.getWorld().dropItemNaturally(player.getLocation(), leftoverItem));
         }
      }
   }

   private void restorePlaceholders(Inventory inventory) {
      ItemStack item = inventory.getItem(10);
      if (item == null || item.getType().isAir()) {
         inventory.setItem(10, this.createInputPlaceholder("&7Itemablage"));
      }

      ItemStack book = inventory.getItem(13);
      if (book == null || book.getType().isAir()) {
         inventory.setItem(13, this.createInputPlaceholder("&7Buchablage"));
      }
   }

   private Component createTitle() {
      return this.miniMessage.deserialize("<bold><gradient:#4B166E:#7A2FA3>     TPoD Verzauberer     </gradient></bold>");
   }

   private ItemStack createOverviewButton() {
      ItemStack item = new ItemStack(Material.ENCHANTED_BOOK);
      ItemMeta meta = item.getItemMeta();
      if (meta == null) {
         return item;
      }

      ItemText584.name(
         meta,
         this.miniMessage
            .deserialize("<bold><gradient:#4B166E:#7A2FA3>TPoD Verzauberungen Übersicht</gradient></bold>")
            .decoration(TextDecoration.ITALIC, false)
      );
      meta.lore(
         List.of(
            (TextComponent)((TextComponent)((TextComponent)Component.text("► ").color(NamedTextColor.DARK_GRAY))
                  .append(Component.text("Klicke hier, um alle TPoD").color(NamedTextColor.GRAY)))
               .decoration(TextDecoration.ITALIC, false),
            (TextComponent)((TextComponent)Component.text("  Verzauberungen zu sehen.").color(NamedTextColor.GRAY)).decoration(TextDecoration.ITALIC, false)
         )
      );
      item.setItemMeta(meta);
      return item;
   }

   private ItemStack createBackButton() {
      ItemStack item = new ItemStack(Material.ARROW);
      ItemMeta meta = item.getItemMeta();
      if (meta == null) {
         return item;
      }

      ItemText584.name(meta, ((TextComponent)Component.text("← Zurück").color(NamedTextColor.RED)).decoration(TextDecoration.ITALIC, false));
      item.setItemMeta(meta);
      return item;
   }

   private void fillInventoryWithGrayGlass(Inventory inventory) {
      for (int slot = 0; slot < inventory.getSize(); slot++) {
         inventory.setItem(slot, this.createNormalGlass());
      }
   }

   private ItemStack createNormalGlass() {
      ItemStack glass = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
      ItemMeta meta = glass.getItemMeta();
      if (meta != null) {
         ItemText584.name(meta, Component.text(" ").decoration(TextDecoration.ITALIC, false));
         glass.setItemMeta(meta);
      }

      return glass;
   }

   private ItemStack createInputPlaceholder(String name) {
      ItemStack glass = new ItemStack(Material.LIGHT_GRAY_STAINED_GLASS_PANE);
      ItemMeta meta = glass.getItemMeta();
      if (meta == null) {
         return glass;
      }

      NamedTextColor color;
      if (name.startsWith("&c")) {
         color = NamedTextColor.RED;
      } else {
         color = NamedTextColor.GRAY;
      }

      String clean = name.replace("&7", "").replace("&c", "");
      ItemText584.name(meta, ((TextComponent)Component.text(clean).color(color)).decoration(TextDecoration.ITALIC, false));
      meta.setCustomModelData(10001);
      glass.setItemMeta(meta);
      return glass;
   }

   private boolean isPlaceholder(ItemStack item) {
      if (item != null && item.getType() == Material.LIGHT_GRAY_STAINED_GLASS_PANE) {
         ItemMeta meta = item.getItemMeta();
         return meta != null && meta.hasCustomModelData() ? meta.getCustomModelData() == 10001 : false;
      } else {
         return false;
      }
   }

   private ItemStack getRealItem(ItemStack item) {
      return item != null && !item.getType().isAir() && !this.isPlaceholder(item) ? item : null;
   }
}
