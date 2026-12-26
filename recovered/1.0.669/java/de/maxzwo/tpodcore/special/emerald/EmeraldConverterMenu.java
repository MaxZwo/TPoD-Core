package de.maxzwo.tpodcore.special.emerald;

import de.maxzwo.tpodcore.ItemText584;
import de.maxzwo.tpodcore.TPoDCore419;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class EmeraldConverterMenu implements Listener {
   private static final int SIZE = 36;
   private static final int INPUT_SLOT = 11;
   private static final int ARROW_SLOT = 13;
   private static final int OUTPUT_SLOT = 15;
   private static final int DIAMOND_SLOT = 29;
   private static final int INFO_SLOT = 31;
   private static final int NETHERITE_SLOT = 33;
   private final TPoDCore419 plugin;

   public EmeraldConverterMenu(TPoDCore419 plugin) {
      this.plugin = plugin;
   }

   public void open(Player player) {
      Inventory inventory = Bukkit.createInventory(
         new EmeraldConverterHolder(),
         36,
         ((TextComponent)Component.text("      Werkzeug upgraden...").color(NamedTextColor.DARK_GRAY)).decoration(TextDecoration.ITALIC, false)
      );
      this.buildLayout(inventory);
      player.openInventory(inventory);
   }

   private void buildLayout(Inventory inventory) {
      for (int slot = 0; slot < 36; slot++) {
         inventory.setItem(slot, this.createPane(Material.GRAY_STAINED_GLASS_PANE));
      }

      int[] blueSlots = new int[]{1, 2, 3, 10, 11, 12, 19, 20, 21};

      for (int slot : blueSlots) {
         inventory.setItem(slot, this.createPane(Material.LIGHT_BLUE_STAINED_GLASS_PANE));
      }

      int[] redSlots = new int[]{5, 6, 7, 14, 15, 16, 23, 24, 25};

      for (int slot : redSlots) {
         inventory.setItem(slot, this.createPane(Material.RED_STAINED_GLASS_PANE));
      }

      inventory.setItem(11, this.createInputPlaceholder());
      inventory.setItem(13, this.createArrow());
      inventory.setItem(15, this.createWaitingBarrier());
      inventory.setItem(29, this.createGlowingItem(Material.DIAMOND));
      inventory.setItem(31, this.createInfoBook());
      inventory.setItem(33, this.createGlowingItem(Material.NETHERITE_INGOT));
   }

   @EventHandler
   public void onClick(InventoryClickEvent event) {
      if (event.getInventory().getHolder() instanceof EmeraldConverterHolder) {
         if (event.getWhoClicked() instanceof Player player) {
            Inventory var6 = event.getInventory();
            int rawSlot = event.getRawSlot();
            if (rawSlot >= var6.getSize()) {
               if (event.isShiftClick()) {
                  event.setCancelled(true);
               }
            } else if (rawSlot == 11) {
               ItemStack current = var6.getItem(11);
               if (this.isInputPlaceholder(current)) {
                  var6.setItem(11, null);
               }

               event.setCancelled(false);
               Bukkit.getScheduler().runTask(this.plugin, () -> {
                  this.restoreInputPlaceholder(var6);
                  this.refresh(player, var6);
               });
            } else {
               event.setCancelled(true);
               if (rawSlot == 15) {
                  this.performUpgrade(player, var6);
               }
            }
         }
      }
   }

   @EventHandler
   public void onDrag(InventoryDragEvent event) {
      if (event.getInventory().getHolder() instanceof EmeraldConverterHolder) {
         for (int slot : event.getRawSlots()) {
            if (slot < event.getInventory().getSize()) {
               event.setCancelled(true);
               return;
            }
         }
      }
   }

   private void refresh(Player player, Inventory inventory) {
      ItemStack input = this.getRealInputItem(inventory.getItem(11));
      if (input == null) {
         inventory.setItem(15, this.createWaitingBarrier());
      } else if (!this.plugin.si573_getItemFactory().isEmeraldTool(input)) {
         inventory.setItem(15, this.createWrongItemBarrier());
      } else {
         Material netheriteMaterial = this.getNetheriteMaterial(input.getType());
         if (netheriteMaterial == null) {
            inventory.setItem(15, this.createCannotUpgradeBarrier());
         } else {
            inventory.setItem(15, this.createUpgradePreview(player, input));
         }
      }
   }

   private void performUpgrade(Player player, Inventory inventory) {
      ItemStack input = this.getRealInputItem(inventory.getItem(11));
      if (input != null) {
         if (this.plugin.si573_getItemFactory().isEmeraldTool(input)) {
            if (this.getNetheriteMaterial(input.getType()) != null) {
               boolean hasEmeraldBlocks = this.hasAmount(player, Material.EMERALD_BLOCK, 2);
               boolean hasNetheriteBlocks = this.hasAmount(player, Material.NETHERITE_BLOCK, 2);
               if (hasEmeraldBlocks && hasNetheriteBlocks) {
                  this.removeItems(player, Material.EMERALD_BLOCK, 2);
                  this.removeItems(player, Material.NETHERITE_BLOCK, 2);
                  ItemStack upgraded = this.plugin.si573_getItemFactory().upgradeEmeraldToolToNetherite(input);
                  if (upgraded != null) {
                     inventory.setItem(11, this.createInputPlaceholder());
                     inventory.setItem(15, this.createWaitingBarrier());
                     Map<Integer, ItemStack> leftovers = player.getInventory().addItem(new ItemStack[]{upgraded});
                     if (!leftovers.isEmpty()) {
                        leftovers.values().forEach(item -> player.getWorld().dropItemNaturally(player.getLocation(), item));
                     }

                     player.sendMessage(
                        ((TextComponent)Component.text("Dein Smaragdgrün Werkzeug wurde erfolgreich aufgewertet!").color(NamedTextColor.GREEN))
                           .decoration(TextDecoration.ITALIC, false)
                     );
                  }
               } else {
                  this.refresh(player, inventory);
               }
            }
         }
      }
   }

   private ItemStack createUpgradePreview(Player player, ItemStack input) {
      ItemStack preview = this.plugin.si573_getItemFactory().upgradeEmeraldToolToNetherite(input);
      if (preview == null) {
         return this.createCannotUpgradeBarrier();
      }

      ItemMeta meta = preview.getItemMeta();
      if (meta == null) {
         return preview;
      }

      List<Component> lore = meta.lore();
      if (lore == null) {
         lore = new ArrayList<>();
      } else {
         lore = new ArrayList<>(lore);
      }

      lore.add(Component.empty());
      lore.add(
         ((TextComponent)((TextComponent)Component.text("► ").color(NamedTextColor.DARK_GRAY))
               .append(Component.text("Das Upgraden kostet:").color(NamedTextColor.YELLOW)))
            .decoration(TextDecoration.ITALIC, false)
      );
      lore.add(
         ((TextComponent)((TextComponent)Component.text(" • ").color(NamedTextColor.DARK_GRAY))
               .append(Component.text("2 Smaragdblöcke").color(NamedTextColor.GREEN)))
            .decoration(TextDecoration.ITALIC, false)
      );
      lore.add(
         ((TextComponent)((TextComponent)Component.text(" • ").color(NamedTextColor.DARK_GRAY))
               .append(Component.text("2 Netheriteblöcke").color(NamedTextColor.DARK_GRAY)))
            .decoration(TextDecoration.ITALIC, false)
      );
      boolean enough = this.hasAmount(player, Material.EMERALD_BLOCK, 2) && this.hasAmount(player, Material.NETHERITE_BLOCK, 2);
      lore.add(Component.empty());
      if (enough) {
         lore.add(
            ((TextComponent)((TextComponent)Component.text("► ").color(NamedTextColor.DARK_GRAY))
                  .append(Component.text("Klicke hier zum Upgraden!").color(NamedTextColor.GREEN)))
               .decoration(TextDecoration.ITALIC, false)
         );
      } else {
         lore.add(
            ((TextComponent)((TextComponent)Component.text("► ").color(NamedTextColor.DARK_GRAY))
                  .append(Component.text("Du hast die benötigten Items zum").color(NamedTextColor.RED)))
               .decoration(TextDecoration.ITALIC, true)
         );
         lore.add(((TextComponent)Component.text("  Upgraden nicht im Inventar!").color(NamedTextColor.RED)).decoration(TextDecoration.ITALIC, true));
      }

      meta.lore(lore);
      preview.setItemMeta(meta);
      return preview;
   }

   private ItemStack createInfoBook() {
      ItemStack book = new ItemStack(Material.KNOWLEDGE_BOOK);
      ItemMeta meta = book.getItemMeta();
      if (meta == null) {
         return book;
      }

      ItemText584.name(meta, ((TextComponent)Component.text("Information").color(NamedTextColor.GREEN)).decoration(TextDecoration.ITALIC, false));
      List<Component> lore = new ArrayList<>();
      lore.add(
         ((TextComponent)((TextComponent)Component.text("► ").color(NamedTextColor.DARK_GRAY))
               .append(Component.text("In diesem Menü kannst du alte").color(NamedTextColor.WHITE)))
            .decoration(TextDecoration.ITALIC, false)
      );
      lore.add(
         ((TextComponent)((TextComponent)Component.text("  ").append(Component.text("Smaragdgrün Werkzeuge").color(NamedTextColor.GREEN)))
               .append(Component.text(" aus").color(NamedTextColor.WHITE)))
            .decoration(TextDecoration.ITALIC, false)
      );
      lore.add(
         ((TextComponent)((TextComponent)((TextComponent)((TextComponent)Component.text("  ").append(Component.text("Diamanten").color(NamedTextColor.AQUA)))
                     .append(Component.text(" zu ").color(NamedTextColor.WHITE)))
                  .append(Component.text("Netherite").color(NamedTextColor.DARK_GRAY)))
               .append(Component.text(" upgraden.").color(NamedTextColor.WHITE)))
            .decoration(TextDecoration.ITALIC, false)
      );
      lore.add(Component.empty());
      lore.add(
         ((TextComponent)((TextComponent)Component.text("► ").color(NamedTextColor.DARK_GRAY))
               .append(Component.text("Das Upgraden kostet:").color(NamedTextColor.YELLOW)))
            .decoration(TextDecoration.ITALIC, false)
      );
      lore.add(
         ((TextComponent)((TextComponent)Component.text(" • ").color(NamedTextColor.DARK_GRAY))
               .append(Component.text("2 Smaragdblöcke").color(NamedTextColor.GREEN)))
            .decoration(TextDecoration.ITALIC, false)
      );
      lore.add(
         ((TextComponent)((TextComponent)Component.text(" • ").color(NamedTextColor.DARK_GRAY))
               .append(Component.text("2 Netheriteblöcke").color(NamedTextColor.DARK_GRAY)))
            .decoration(TextDecoration.ITALIC, false)
      );
      lore.add(Component.empty());
      lore.add(
         ((TextComponent)((TextComponent)((TextComponent)Component.text("[").color(NamedTextColor.DARK_GRAY))
                  .append(Component.text("ⓘ").color(NamedTextColor.AQUA)))
               .append(Component.text("] ").color(NamedTextColor.DARK_GRAY)))
            .append(((TextComponent)Component.text("Sofern ein altes Werkzeug").color(NamedTextColor.GRAY)).decoration(TextDecoration.ITALIC, true))
      );
      lore.add(((TextComponent)Component.text("   eine kaputte Verzauberung").color(NamedTextColor.GRAY)).decoration(TextDecoration.ITALIC, true));
      lore.add(((TextComponent)Component.text("   hat, wird diese beim Upgraden").color(NamedTextColor.GRAY)).decoration(TextDecoration.ITALIC, true));
      lore.add(((TextComponent)Component.text("   repariert.").color(NamedTextColor.GRAY)).decoration(TextDecoration.ITALIC, true));
      meta.lore(lore);
      book.setItemMeta(meta);
      return book;
   }

   private ItemStack createInputPlaceholder() {
      ItemStack frame = new ItemStack(Material.ITEM_FRAME);
      ItemMeta meta = frame.getItemMeta();
      if (meta == null) {
         return frame;
      }

      ItemText584.name(meta, ((TextComponent)Component.text("Itemablage").color(NamedTextColor.AQUA)).decoration(TextDecoration.ITALIC, false));
      meta.lore(
         List.of(
            (TextComponent)((TextComponent)((TextComponent)((TextComponent)Component.text("► ").color(NamedTextColor.DARK_GRAY))
                     .append(Component.text("Lege hier ein ").color(NamedTextColor.WHITE)))
                  .append(Component.text("Smaragdgrün Werkzeug").color(NamedTextColor.GREEN)))
               .decoration(TextDecoration.ITALIC, false),
            (TextComponent)((TextComponent)((TextComponent)((TextComponent)Component.text("  aus ").color(NamedTextColor.WHITE))
                     .append(Component.text("Diamanten").color(NamedTextColor.AQUA)))
                  .append(Component.text(" hinein, welches du").color(NamedTextColor.WHITE)))
               .decoration(TextDecoration.ITALIC, false),
            (TextComponent)((TextComponent)((TextComponent)((TextComponent)Component.text("  zu ").color(NamedTextColor.WHITE))
                     .append(Component.text("Netherite").color(NamedTextColor.RED)))
                  .append(Component.text(" upgraden möchtest.").color(NamedTextColor.WHITE)))
               .decoration(TextDecoration.ITALIC, false)
         )
      );
      meta.setCustomModelData(20001);
      frame.setItemMeta(meta);
      return frame;
   }

   private boolean isInputPlaceholder(ItemStack item) {
      if (item != null && item.getType() == Material.ITEM_FRAME) {
         ItemMeta meta = item.getItemMeta();
         return meta != null && meta.hasCustomModelData() ? meta.getCustomModelData() == 20001 : false;
      } else {
         return false;
      }
   }

   private ItemStack getRealInputItem(ItemStack item) {
      return item != null && !item.getType().isAir() && !this.isInputPlaceholder(item) ? item : null;
   }

   private void restoreInputPlaceholder(Inventory inventory) {
      ItemStack item = inventory.getItem(11);
      if (item == null || item.getType().isAir()) {
         inventory.setItem(11, this.createInputPlaceholder());
      }
   }

   private Material getNetheriteMaterial(Material material) {
      return switch (material) {
         case DIAMOND_SWORD -> Material.NETHERITE_SWORD;
         case DIAMOND_PICKAXE -> Material.NETHERITE_PICKAXE;
         case DIAMOND_AXE -> Material.NETHERITE_AXE;
         case DIAMOND_HOE -> Material.NETHERITE_HOE;
         default -> null;
      };
   }

   private boolean hasAmount(Player player, Material material, int amount) {
      int found = 0;

      for (ItemStack item : player.getInventory().getContents()) {
         if (item != null && item.getType() == material) {
            found += item.getAmount();
            if (found >= amount) {
               return true;
            }
         }
      }

      return false;
   }

   private void removeItems(Player player, Material material, int amount) {
      int remaining = amount;
      ItemStack[] contents = player.getInventory().getContents();

      for (int i = 0; i < contents.length; i++) {
         ItemStack item = contents[i];
         if (item != null && item.getType() == material) {
            if (item.getAmount() <= remaining) {
               remaining -= item.getAmount();
               player.getInventory().setItem(i, null);
            } else {
               item.setAmount(item.getAmount() - remaining);
               remaining = 0;
            }

            if (remaining <= 0) {
               break;
            }
         }
      }
   }

   @EventHandler
   public void onClose(InventoryCloseEvent event) {
      if (event.getInventory().getHolder() instanceof EmeraldConverterHolder) {
         if (event.getPlayer() instanceof Player player) {
            ItemStack input = this.getRealInputItem(event.getInventory().getItem(11));
            if (input != null) {
               event.getInventory().setItem(11, null);
               Map<Integer, ItemStack> leftovers = player.getInventory().addItem(new ItemStack[]{input});
               if (!leftovers.isEmpty()) {
                  leftovers.values().forEach(item -> player.getWorld().dropItemNaturally(player.getLocation(), item));
               }
            }
         }
      }
   }

   private ItemStack createPane(Material material) {
      ItemStack item = new ItemStack(material);
      ItemMeta meta = item.getItemMeta();
      if (meta != null) {
         ItemText584.name(meta, Component.text(" ").decoration(TextDecoration.ITALIC, false));
         item.setItemMeta(meta);
      }

      return item;
   }

   private ItemStack createArrow() {
      ItemStack arrow = new ItemStack(Material.ARROW);
      ItemMeta meta = arrow.getItemMeta();
      if (meta == null) {
         return arrow;
      }

      ItemText584.name(
         meta,
         ((TextComponent)((TextComponent)Component.text("➜").color(NamedTextColor.GREEN)).decorate(TextDecoration.BOLD))
            .decoration(TextDecoration.ITALIC, false)
      );
      arrow.setItemMeta(meta);
      return arrow;
   }

   private ItemStack createGlowingItem(Material material) {
      ItemStack item = new ItemStack(material);
      ItemMeta meta = item.getItemMeta();
      if (meta == null) {
         return item;
      }

      meta.addEnchant(Enchantment.UNBREAKING, 1, true);
      meta.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ENCHANTS});
      ItemText584.name(meta, Component.text(" ").decoration(TextDecoration.ITALIC, false));
      item.setItemMeta(meta);
      return item;
   }

   private ItemStack createWaitingBarrier() {
      ItemStack barrier = new ItemStack(Material.BARRIER);
      ItemMeta meta = barrier.getItemMeta();
      if (meta == null) {
         return barrier;
      }

      ItemText584.name(
         meta, ((TextComponent)Component.text("Lege ein Smaragdgrün Werkzeug aus").color(NamedTextColor.RED)).decoration(TextDecoration.ITALIC, false)
      );
      meta.lore(
         List.of(
            (TextComponent)((TextComponent)Component.text("Diamanten in den linken Slot.").color(NamedTextColor.RED)).decoration(TextDecoration.ITALIC, false)
         )
      );
      barrier.setItemMeta(meta);
      return barrier;
   }

   private ItemStack createWrongItemBarrier() {
      ItemStack barrier = new ItemStack(Material.BARRIER);
      ItemMeta meta = barrier.getItemMeta();
      if (meta != null) {
         ItemText584.name(
            meta, ((TextComponent)Component.text("Kein Smaragdgrün Werkzeug!").color(NamedTextColor.RED)).decoration(TextDecoration.ITALIC, false)
         );
         barrier.setItemMeta(meta);
      }

      return barrier;
   }

   private ItemStack createCannotUpgradeBarrier() {
      ItemStack barrier = new ItemStack(Material.BARRIER);
      ItemMeta meta = barrier.getItemMeta();
      if (meta != null) {
         ItemText584.name(
            meta,
            ((TextComponent)Component.text("Dieses Werkzeug kann nicht aufgewertet werden!").color(NamedTextColor.RED))
               .decoration(TextDecoration.ITALIC, false)
         );
         meta.lore(
            List.of(
               (TextComponent)((TextComponent)Component.text("Angel und Bogen besitzen keine Netherite-Version.").color(NamedTextColor.GRAY))
                  .decoration(TextDecoration.ITALIC, false)
            )
         );
         barrier.setItemMeta(meta);
      }

      return barrier;
   }
}
