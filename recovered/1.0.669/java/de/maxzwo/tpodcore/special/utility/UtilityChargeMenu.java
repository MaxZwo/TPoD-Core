package de.maxzwo.tpodcore.special.utility;

import de.maxzwo.tpodcore.ItemText584;
import de.maxzwo.tpodcore.QuantityMenu586;
import de.maxzwo.tpodcore.TPoDCore419;
import java.time.Duration;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.title.Title;
import net.kyori.adventure.title.Title.Times;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class UtilityChargeMenu implements Listener {
   private static final int SLOT_CANCEL = 0;
   private static final int SLOT_MINUS = 1;
   private static final int SLOT_CENTER = 2;
   private static final int SLOT_PLUS = 3;
   private static final int SLOT_CONFIRM = 4;
   private static final int LIGHT_BACK = 0;
   private static final int LIGHT_SEPARATOR = 1;
   private static final int LIGHT_GLOWSTONE = 2;
   private static final int LIGHT_SEA_LANTERN = 3;
   private static final int LIGHT_BEACON = 4;
   private static final String PAYMENT_DEFAULT = "default";
   private static final String PAYMENT_GLOWSTONE = "glowstone";
   private static final String PAYMENT_SEA_LANTERN = "sea_lantern";
   private static final String PAYMENT_BEACON = "beacon";
   private static final int FRAME_COST = 5;
   private static final int BARRIER_COST = 192;
   private static final int LIGHT_GLOWSTONE_COST = 256;
   private static final int LIGHT_SEA_LANTERN_COST = 128;
   private static final int LIGHT_BEACON_COST = 3;
   private final TPoDCore419 plugin;

   public UtilityChargeMenu(TPoDCore419 plugin) {
      this.plugin = plugin;
   }

   public void open(Player player, ItemStack utilityItem) {
      if (player != null && utilityItem != null && !utilityItem.getType().isAir()) {
         UtilityItemFactory factory = this.plugin.si573_getUtilityItemFactory();
         String type = factory.getType(utilityItem);
         if (type != null) {
            if (factory.getCharges(utilityItem) >= 1000) {
               this.villagerNo(player);
            } else if ("light".equals(type)) {
               this.openLightMaterialMenu(player);
            } else if (!this.canPay(player, type, "default", 1)) {
               this.villagerNo(player);
            } else {
               this.openAmountMenu(player, type, "default");
            }
         }
      }
   }

   public boolean canOpenChargeMenu(Player player, ItemStack utilityItem) {
      if (player != null && utilityItem != null && !utilityItem.getType().isAir()) {
         UtilityItemFactory factory = this.plugin.si573_getUtilityItemFactory();
         String type = factory.getType(utilityItem);
         if (type == null) {
            return false;
         } else if (factory.getCharges(utilityItem) >= 1000) {
            return false;
         } else {
            return "light".equals(type) ? true : this.canPay(player, type, "default", 1);
         }
      } else {
         return false;
      }
   }

   private void openAmountMenu(Player player, String type, String paymentType) {
      UtilityChargeMenuHolder holder = new UtilityChargeMenuHolder(type, paymentType);
      Inventory inventory = QuantityMenu586.create(holder, InventoryType.HOPPER, this.createAmountTitle(type), player);
      this.updateAmountMenu(inventory, holder);
      player.openInventory(inventory);
   }

   private Component createAmountTitle(String type) {
      if ("barrier".equals(type)) {
         return Component.text("        Ladungen aufladen", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false);
      } else {
         return "frame".equals(type)
            ? Component.text("        Ladungen aufladen", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false)
            : Component.text("        Ladungen aufladen", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false);
      }
   }

   private void updateAmountMenu(Inventory inventory, UtilityChargeMenuHolder holder) {
      inventory.clear();
      QuantityMenu586.set(inventory, 0, this.createCancel());
      QuantityMenu586.set(inventory, 1, this.createMinus());
      QuantityMenu586.set(inventory, 2, this.createCenterItem(holder));
      QuantityMenu586.set(inventory, 3, this.createPlus());
      QuantityMenu586.set(inventory, 4, this.createConfirm(holder));
   }

   public void openLightMaterialMenu(Player player) {
      ItemStack lightDust = this.findUtilityItem(player, "light");
      if (lightDust != null) {
         if (this.plugin.si573_getUtilityItemFactory().getCharges(lightDust) >= 1000) {
            this.villagerNo(player);
         } else {
            UtilityLightChargeMenuHolder holder = new UtilityLightChargeMenuHolder();
            Inventory inventory = Bukkit.createInventory(
               holder, InventoryType.HOPPER, Component.text("      Leuchtstaub aufladen", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false)
            );
            QuantityMenu586.set(inventory, 0, this.createBackButton());
            QuantityMenu586.set(inventory, 1, this.createBlueSeparator());
            QuantityMenu586.set(inventory, 2, this.createGlowstoneOption());
            QuantityMenu586.set(inventory, 3, this.createSeaLanternOption());
            QuantityMenu586.set(inventory, 4, this.createBeaconOption());
            player.openInventory(inventory);
         }
      }
   }

   @EventHandler
   public void onInventoryClick(InventoryClickEvent event) {
      if (event.getInventory().getHolder() instanceof UtilityLightChargeMenuHolder) {
         event.setCancelled(true);
         if (event.getWhoClicked() instanceof Player player) {
            if (QuantityMenu586.raw(event) < event.getInventory().getSize()) {
               int slot = QuantityMenu586.raw(event);
               if (slot == 0) {
                  ItemStack item = this.findUtilityItem(player, "light");
                  if (item != null) {
                     QuantityMenu586.legacyClick(player, player.getLocation(), Sound.UI_BUTTON_CLICK, 0.8F, 0.9F);
                     this.plugin.si573_getUtilityMainMenu().open(player, item);
                  }
               } else if (slot == 2) {
                  this.tryOpenLightAmountMenu(player, "glowstone");
               } else if (slot == 3) {
                  this.tryOpenLightAmountMenu(player, "sea_lantern");
               } else {
                  if (slot == 4) {
                     this.tryOpenLightAmountMenu(player, "beacon");
                  }
               }
            }
         }
      } else if (event.getInventory().getHolder() instanceof UtilityChargeMenuHolder holder) {
         event.setCancelled(true);
         if (event.getWhoClicked() instanceof Player player) {
            if (QuantityMenu586.raw(event) < event.getInventory().getSize()) {
               int slot = QuantityMenu586.raw(event);
               if (slot == 0) {
                  player.closeInventory();
                  QuantityMenu586.legacyClick(player, player.getLocation(), Sound.UI_BUTTON_CLICK, 0.8F, 0.8F);
               } else if (slot == 1) {
                  if (event.isShiftClick()) {
                     holder.setAmount(1);
                  } else {
                     holder.setAmount(Math.max(1, holder.getAmount() - 1));
                  }

                  QuantityMenu586.legacyClick(player, player.getLocation(), Sound.UI_BUTTON_CLICK, 0.8F, 0.8F);
                  this.updateAmountMenu(event.getInventory(), holder);
               } else if (slot == 3) {
                  int maximum = this.getMaximumAmount(player, holder.getType(), holder.getPaymentType());
                  if (event.isShiftClick()) {
                     holder.setAmount(maximum);
                  } else {
                     holder.setAmount(Math.min(maximum, holder.getAmount() + 1));
                  }

                  QuantityMenu586.legacyClick(player, player.getLocation(), Sound.UI_BUTTON_CLICK, 0.8F, 1.2F);
                  this.updateAmountMenu(event.getInventory(), holder);
               } else {
                  if (slot == 4) {
                     this.purchase(player, holder);
                  }
               }
            }
         }
      }
   }

   private void tryOpenLightAmountMenu(Player player, String paymentType) {
      if (!this.canPay(player, "light", paymentType, 1)) {
         this.villagerNo(player);
      } else {
         QuantityMenu586.legacyClick(player, player.getLocation(), Sound.UI_BUTTON_CLICK, 0.8F, 1.15F);
         this.openAmountMenu(player, "light", paymentType);
      }
   }

   private ItemStack createCancel() {
      ItemStack item = new ItemStack(Material.RED_DYE);
      ItemMeta meta = item.getItemMeta();
      if (meta == null) {
         return item;
      }

      ItemText584.name(meta, Component.text("Aufladen abbrechen", NamedTextColor.RED).decoration(TextDecoration.ITALIC, false));
      meta.lore(null);
      item.setItemMeta(meta);
      return item;
   }

   private ItemStack createMinus() {
      ItemStack item = new ItemStack(Material.RED_DYE);
      ItemMeta meta = item.getItemMeta();
      if (meta == null) {
         return item;
      }

      ItemText584.name(meta, Component.text("Anzahl reduzieren", NamedTextColor.RED).decoration(TextDecoration.ITALIC, false));
      meta.lore(
         List.of(
            (TextComponent)((TextComponent)Component.text("▪ ", NamedTextColor.DARK_GRAY)
                  .append(Component.text("Linksklick: ", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false)))
               .append(Component.text("Anzahl um 1", NamedTextColor.WHITE).decoration(TextDecoration.ITALIC, true)),
            (TextComponent)((TextComponent)Component.text("▪ ", NamedTextColor.DARK_GRAY)
                  .append(Component.text("Shift + Linksklick: ", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false)))
               .append(Component.text("Minimale Anzahl", NamedTextColor.WHITE).decoration(TextDecoration.ITALIC, true))
         )
      );
      item.setItemMeta(meta);
      return item;
   }

   private ItemStack createPlus() {
      ItemStack item = new ItemStack(Material.LIME_DYE);
      ItemMeta meta = item.getItemMeta();
      if (meta == null) {
         return item;
      }

      ItemText584.name(meta, Component.text("Anzahl erhöhen", NamedTextColor.GREEN).decoration(TextDecoration.ITALIC, false));
      meta.lore(
         List.of(
            (TextComponent)((TextComponent)Component.text("▪ ", NamedTextColor.DARK_GRAY)
                  .append(Component.text("Linksklick: ", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false)))
               .append(Component.text("Anzahl um 1", NamedTextColor.WHITE).decoration(TextDecoration.ITALIC, true)),
            (TextComponent)((TextComponent)Component.text("▪ ", NamedTextColor.DARK_GRAY)
                  .append(Component.text("Shift + Linksklick: ", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false)))
               .append(Component.text("Maximale Anzahl", NamedTextColor.WHITE).decoration(TextDecoration.ITALIC, true))
         )
      );
      item.setItemMeta(meta);
      return item;
   }

   private ItemStack createCenterItem(UtilityChargeMenuHolder holder) {
      Material material = switch (holder.getType()) {
         case "barrier" -> Material.BARRIER;
         case "frame" -> Material.ECHO_SHARD;
         case "light" -> Material.LIGHT;
         default -> Material.PAPER;
      };
      int amount = holder.getAmount();
      int visibleAmount = Math.max(1, Math.min(amount, 64));
      ItemStack item = new ItemStack(material, visibleAmount);
      ItemMeta meta = item.getItemMeta();
      if (meta == null) {
         return item;
      }

      ItemText584.name(meta, Component.text(amount + " " + this.chargeWord(amount), NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
      meta.lore(null);
      meta.setEnchantmentGlintOverride(true);
      item.setItemMeta(meta);
      item.setAmount(visibleAmount);
      return item;
   }

   private ItemStack createConfirm(UtilityChargeMenuHolder holder) {
      ItemStack item = new ItemStack(Material.LIME_DYE);
      ItemMeta meta = item.getItemMeta();
      if (meta == null) {
         return item;
      }

      int amount = holder.getAmount();
      ItemText584.name(
         meta, Component.text(amount + " " + this.chargeWord(amount) + " aufladen", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false)
      );
      meta.lore(List.of(this.createPriceLore(holder.getType(), holder.getPaymentType(), amount)));
      item.setItemMeta(meta);
      return item;
   }

   private Component createPriceLore(String type, String paymentType, int amount) {
      Component prefix = Component.text("► ", NamedTextColor.DARK_GRAY)
         .append(Component.text("Preis: ", NamedTextColor.WHITE).decoration(TextDecoration.ITALIC, false));
      if ("frame".equals(type)) {
         return prefix.append(Component.text(5 * amount + " Phantomhaut", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
      } else if ("barrier".equals(type)) {
         return prefix.append(Component.text(3 * amount + " Stacks getöntes Glas", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
      } else if ("glowstone".equals(paymentType)) {
         return prefix.append(Component.text(4 * amount + " Stacks Leuchtstein", NamedTextColor.GOLD).decoration(TextDecoration.ITALIC, false));
      } else if ("sea_lantern".equals(paymentType)) {
         return prefix.append(Component.text(2 * amount + " Stacks Seelaternen", NamedTextColor.AQUA).decoration(TextDecoration.ITALIC, false));
      } else {
         return "beacon".equals(paymentType)
            ? prefix.append(Component.text(3 * amount + " Leuchtfeuer", NamedTextColor.AQUA).decoration(TextDecoration.ITALIC, false))
            : prefix;
      }
   }

   private ItemStack createBlueSeparator() {
      ItemStack item = new ItemStack(Material.BLUE_STAINED_GLASS_PANE);
      ItemMeta meta = item.getItemMeta();
      if (meta != null) {
         ItemText584.name(meta, Component.empty());
         meta.setHideTooltip(true);
         item.setItemMeta(meta);
      }

      return item;
   }

   private ItemStack createBackButton() {
      ItemStack item = new ItemStack(Material.SPRUCE_DOOR);
      ItemMeta meta = item.getItemMeta();
      if (meta == null) {
         return item;
      }

      ItemText584.name(meta, Component.text("Zurück zu Übersicht", NamedTextColor.RED).decoration(TextDecoration.ITALIC, false));
      meta.lore(null);
      item.setItemMeta(meta);
      return item;
   }

   private ItemStack createGlowstoneOption() {
      return this.createLightMaterialOption(Material.GLOWSTONE, "Leuchtstein", NamedTextColor.GOLD, "4 Stacks Leuchtstein");
   }

   private ItemStack createSeaLanternOption() {
      return this.createLightMaterialOption(Material.SEA_LANTERN, "Seelaternen", NamedTextColor.AQUA, "2 Stacks Seelaternen");
   }

   private ItemStack createBeaconOption() {
      return this.createLightMaterialOption(Material.BEACON, "Leuchtfeuer", NamedTextColor.AQUA, "3 Leuchtfeuer");
   }

   private ItemStack createLightMaterialOption(Material material, String materialName, NamedTextColor materialColor, String cost) {
      ItemStack item = new ItemStack(material);
      ItemMeta meta = item.getItemMeta();
      if (meta == null) {
         return item;
      }

      ItemText584.name(meta, Component.text("Ladungen aufladen", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
      meta.lore(
         List.of(
            (TextComponent)((TextComponent)((TextComponent)Component.text("► ", NamedTextColor.DARK_GRAY)
                     .append(Component.text("Durch ", NamedTextColor.WHITE).decoration(TextDecoration.ITALIC, false)))
                  .append(Component.text(materialName, materialColor).decoration(TextDecoration.ITALIC, false)))
               .append(Component.text(" lassen sich", NamedTextColor.WHITE).decoration(TextDecoration.ITALIC, false)),
            (TextComponent)((TextComponent)Component.text("   neue ", NamedTextColor.WHITE)
                  .append(Component.text("Ladungen", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false)))
               .append(Component.text(" aufladen.", NamedTextColor.WHITE).decoration(TextDecoration.ITALIC, false)),
            Component.empty(),
            (TextComponent)Component.text("▪ ", NamedTextColor.DARK_GRAY)
               .append(Component.text("Kosten pro Ladung:", NamedTextColor.WHITE).decoration(TextDecoration.ITALIC, false)),
            (TextComponent)((TextComponent)((TextComponent)Component.text("   1 Ladung ", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false))
                  .append(Component.text("► ", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false)))
               .append(Component.text(cost, materialColor).decoration(TextDecoration.ITALIC, false))
         )
      );
      item.setItemMeta(meta);
      return item;
   }

   private void purchase(Player player, UtilityChargeMenuHolder holder) {
      ItemStack utility = this.findUtilityItem(player, holder.getType());
      if (utility == null) {
         player.closeInventory();
      } else {
         UtilityItemFactory factory = this.plugin.si573_getUtilityItemFactory();
         int free = 1000 - factory.getCharges(utility);
         if (free <= 0) {
            this.villagerNo(player);
            player.closeInventory();
         } else {
            int amount = Math.min(holder.getAmount(), free);
            if (!this.canPay(player, holder.getType(), holder.getPaymentType(), amount)) {
               this.villagerNo(player);
               int maximum = this.getMaximumAmount(player, holder.getType(), holder.getPaymentType());
               holder.setAmount(maximum);
               this.updateAmountMenu(player.getOpenInventory().getTopInventory(), holder);
            } else {
               this.takePayment(player, holder.getType(), holder.getPaymentType(), amount);
               factory.addCharges(utility, amount);
               player.closeInventory();
               QuantityMenu586.legacyClick(player, player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0F, 1.4F);
               player.showTitle(
                  Title.title(
                     Component.text("✔", NamedTextColor.GREEN),
                     Component.text(amount + " " + this.chargeWord(amount) + " aufgeladen!", NamedTextColor.YELLOW),
                     Times.times(Duration.ofMillis(100L), Duration.ofMillis(1000L), Duration.ofMillis(250L))
                  )
               );
            }
         }
      }
   }

   private boolean canPay(Player player, String type, String paymentType, int amount) {
      if (amount <= 0) {
         return false;
      }

      if ("frame".equals(type)) {
         return this.countMaterial(player, Material.PHANTOM_MEMBRANE) >= 5 * amount;
      }

      if ("barrier".equals(type)) {
         return this.countMaterial(player, Material.TINTED_GLASS) >= 192 * amount;
      }

      if ("light".equals(type)) {
         return switch (paymentType) {
            case "glowstone" -> this.countMaterial(player, Material.GLOWSTONE) >= 256 * amount;
            case "sea_lantern" -> this.countMaterial(player, Material.SEA_LANTERN) >= 128 * amount;
            case "beacon" -> this.countMaterial(player, Material.BEACON) >= 3 * amount;
            default -> false;
         };
      } else {
         return false;
      }
   }

   private void takePayment(Player player, String type, String paymentType, int amount) {
      if ("frame".equals(type)) {
         this.removeMaterial(player, Material.PHANTOM_MEMBRANE, 5 * amount);
      } else if ("barrier".equals(type)) {
         this.removeMaterial(player, Material.TINTED_GLASS, 192 * amount);
      } else {
         if ("light".equals(type)) {
            switch (paymentType) {
               case "glowstone":
                  this.removeMaterial(player, Material.GLOWSTONE, 256 * amount);
                  return;
               case "sea_lantern":
                  this.removeMaterial(player, Material.SEA_LANTERN, 128 * amount);
                  return;
               case "beacon":
                  this.removeMaterial(player, Material.BEACON, 3 * amount);
                  return;
            }
         }
      }
   }

   private int getMaximumAmount(Player player, String type, String paymentType) {
      ItemStack utility = this.findUtilityItem(player, type);
      if (utility == null) {
         return 1;
      }

      int free = 1000 - this.plugin.si573_getUtilityItemFactory().getCharges(utility);
      if (free <= 0) {
         return 1;
      }

      int affordable = 0;
      if ("frame".equals(type)) {
         affordable = this.countMaterial(player, Material.PHANTOM_MEMBRANE) / 5;
      } else if ("barrier".equals(type)) {
         affordable = this.countMaterial(player, Material.TINTED_GLASS) / 192;
      } else if ("light".equals(type)) {
         affordable = switch (paymentType) {
            case "glowstone" -> this.countMaterial(player, Material.GLOWSTONE) / 256;
            case "sea_lantern" -> this.countMaterial(player, Material.SEA_LANTERN) / 128;
            case "beacon" -> this.countMaterial(player, Material.BEACON) / 3;
            default -> 0;
         };
      }

      return Math.max(1, Math.min(free, affordable));
   }

   private int countMaterial(Player player, Material material) {
      int amount = 0;

      for (ItemStack item : player.getInventory().getContents()) {
         if (item != null && item.getType() == material) {
            amount += item.getAmount();
         }
      }

      return amount;
   }

   private void removeMaterial(Player player, Material material, int amount) {
      int remaining = amount;

      for (int slot = 0; slot < player.getInventory().getSize(); slot++) {
         ItemStack stack = player.getInventory().getItem(slot);
         if (stack != null && stack.getType() == material) {
            int take = Math.min(remaining, stack.getAmount());
            remaining -= take;
            int newAmount = stack.getAmount() - take;
            if (newAmount <= 0) {
               player.getInventory().setItem(slot, null);
            } else {
               stack.setAmount(newAmount);
            }

            if (remaining <= 0) {
               return;
            }
         }
      }
   }

   private ItemStack findUtilityItem(Player player, String type) {
      UtilityItemFactory factory = this.plugin.si573_getUtilityItemFactory();

      for (ItemStack item : player.getInventory().getContents()) {
         if (item != null && !item.getType().isAir() && type.equals(factory.getType(item))) {
            return item;
         }
      }

      return null;
   }

   private void villagerNo(Player player) {
      QuantityMenu586.legacyClick(player, player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0F, 1.0F);
   }

   private String chargeWord(int amount) {
      return amount == 1 ? "Ladung" : "Ladungen";
   }
}
