package de.maxzwo.tpodcore.special.specialitem;

import de.maxzwo.tpodcore.ItemText584;
import de.maxzwo.tpodcore.TPoDCore419;
import java.util.ArrayList;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

public class SpecialItemFactory {
   private final NamespacedKey soulboundBookKey = new NamespacedKey("specialitems", "soulbound_book");
   private final NamespacedKey soulboundItemKey = new NamespacedKey("specialitems", "soulbound_item");
   private final NamespacedKey emeraldToolKey = new NamespacedKey("specialitems", "emerald_tool");
   private final NamespacedKey winterMagnetKey = new NamespacedKey("specialitems", "winter_magnet");
   private final NamespacedKey winterMagnetActiveKey = new NamespacedKey("specialitems", "winter_magnet_active");

   public SpecialItemFactory(TPoDCore419 plugin) {
   }

   public ItemStack createSoulboundBook() {
      ItemStack book = new ItemStack(Material.ENCHANTED_BOOK);
      ItemMeta meta = book.getItemMeta();
      if (meta == null) {
         return ItemText584.soulbound(book);
      }

      meta.lore(List.of((TextComponent)((TextComponent)Component.text("Seelengebunden").color(NamedTextColor.YELLOW)).decoration(TextDecoration.ITALIC, false)));
      this.markSoulboundBook(meta);
      book.setItemMeta(meta);
      return ItemText584.soulbound(book);
   }

   public ItemStack createSoulboundEnchanterBook() {
      ItemStack book = new ItemStack(Material.ENCHANTED_BOOK);
      ItemMeta meta = book.getItemMeta();
      if (meta == null) {
         return book;
      }

      ItemText584.name(meta, ((TextComponent)Component.text("Seelengebunden").color(NamedTextColor.YELLOW)).decoration(TextDecoration.ITALIC, false));
      List<Component> lore = new ArrayList<>();
      lore.add(
         ((TextComponent)((TextComponent)((TextComponent)((TextComponent)Component.text("[").color(NamedTextColor.DARK_GRAY))
                     .append(Component.text("⚒").color(NamedTextColor.GOLD)))
                  .append(Component.text("] ").color(NamedTextColor.DARK_GRAY)))
               .append(Component.text("Herstellung:").color(NamedTextColor.GOLD)))
            .decoration(TextDecoration.ITALIC, false)
      );
      lore.add(
         ((TextComponent)((TextComponent)Component.text("  ► ").color(NamedTextColor.DARK_GRAY))
               .append(Component.text("/rezept seelengebunden_verzauberung").color(NamedTextColor.GOLD)))
            .decoration(TextDecoration.ITALIC, false)
      );
      lore.add(Component.empty());
      lore.add(
         ((TextComponent)((TextComponent)((TextComponent)((TextComponent)Component.text("[").color(NamedTextColor.DARK_GRAY))
                     .append(Component.text("ⓘ").color(NamedTextColor.AQUA)))
                  .append(Component.text("] ").color(NamedTextColor.DARK_GRAY)))
               .append(Component.text("Information:").color(NamedTextColor.AQUA)))
            .decoration(TextDecoration.ITALIC, false)
      );
      lore.add(
         ((TextComponent)((TextComponent)Component.text("  ► ").color(NamedTextColor.DARK_GRAY))
               .append(Component.text("Items mit dieser Verzauberung").color(NamedTextColor.GRAY)))
            .decoration(TextDecoration.ITALIC, false)
      );
      lore.add(
         ((TextComponent)((TextComponent)((TextComponent)Component.text("    bleiben beim ").color(NamedTextColor.GRAY))
                  .append(Component.text("Tod").color(NamedTextColor.RED)))
               .append(Component.text(" im Inventar.").color(NamedTextColor.GRAY)))
            .decoration(TextDecoration.ITALIC, false)
      );
      lore.add(Component.empty());
      lore.add(
         ((TextComponent)((TextComponent)((TextComponent)((TextComponent)Component.text("[").color(NamedTextColor.DARK_GRAY))
                     .append(Component.text("✔").color(NamedTextColor.GREEN)))
                  .append(Component.text("] ").color(NamedTextColor.DARK_GRAY)))
               .append(Component.text("Anwendbar auf:").color(NamedTextColor.GREEN)))
            .decoration(TextDecoration.ITALIC, false)
      );
      lore.add(
         ((TextComponent)((TextComponent)Component.text("  ► ").color(NamedTextColor.DARK_GRAY))
               .append(Component.text("Alle Rüstungsteile").color(NamedTextColor.AQUA)))
            .decoration(TextDecoration.ITALIC, false)
      );
      lore.add(
         ((TextComponent)((TextComponent)Component.text("  ► ").color(NamedTextColor.DARK_GRAY))
               .append(Component.text("Alle Werkzeuge / Waffen").color(NamedTextColor.RED)))
            .decoration(TextDecoration.ITALIC, false)
      );
      lore.add(
         ((TextComponent)((TextComponent)Component.text("  ► ").color(NamedTextColor.DARK_GRAY))
               .append(Component.text("Spielerköpfe").color(NamedTextColor.YELLOW)))
            .decoration(TextDecoration.ITALIC, false)
      );
      meta.lore(lore);
      this.markSoulboundBook(meta);
      book.setItemMeta(meta);
      return book;
   }

   private void markSoulboundBook(ItemMeta meta) {
      meta.getPersistentDataContainer().set(this.soulboundBookKey, PersistentDataType.BYTE, (byte)1);
   }

   public boolean isSoulboundBook(ItemStack item) {
      if (item != null && item.getType() == Material.ENCHANTED_BOOK) {
         ItemMeta meta = item.getItemMeta();
         return meta == null ? false : meta.getPersistentDataContainer().has(this.soulboundBookKey, PersistentDataType.BYTE);
      } else {
         return false;
      }
   }

   public boolean isSoulbound(ItemStack item) {
      if (item == null) {
         return false;
      }

      ItemMeta meta = item.getItemMeta();
      return meta == null ? false : meta.getPersistentDataContainer().has(this.soulboundItemKey, PersistentDataType.BYTE);
   }

   public boolean canApplySoulbound(ItemStack item) {
      if (item != null && !item.getType().isAir() && !this.isSoulbound(item)) {
         Material material = item.getType();
         String name = material.name();
         if (name.endsWith("_HELMET") || name.endsWith("_CHESTPLATE") || name.endsWith("_LEGGINGS") || name.endsWith("_BOOTS")) {
            return true;
         } else if (name.endsWith("_SWORD") || name.endsWith("_PICKAXE") || name.endsWith("_AXE") || name.endsWith("_SHOVEL") || name.endsWith("_HOE")) {
            return true;
         } else {
            return material != Material.BOW
                  && material != Material.CROSSBOW
                  && material != Material.TRIDENT
                  && material != Material.FISHING_ROD
                  && material != Material.SHEARS
                  && material != Material.MACE
                  && material != Material.ELYTRA
                  && material != Material.SHIELD
               ? material == Material.PLAYER_HEAD
               : true;
         }
      } else {
         return false;
      }
   }

   public ItemStack applySoulbound(ItemStack original) {
      if (!this.canApplySoulbound(original)) {
         return null;
      }

      ItemStack result = original.clone();
      ItemMeta meta = result.getItemMeta();
      if (meta == null) {
         return null;
      }

      meta.getPersistentDataContainer().set(this.soulboundItemKey, PersistentDataType.BYTE, (byte)1);
      List<Component> lore = meta.lore();
      if (lore == null) {
         lore = new ArrayList<>();
      } else {
         lore = new ArrayList<>(lore);
      }

      lore.add(((TextComponent)Component.text("Seelengebunden").color(NamedTextColor.YELLOW)).decoration(TextDecoration.ITALIC, false));
      meta.lore(lore);
      result.setItemMeta(meta);
      return result;
   }

   public ItemStack createEmeraldSword() {
      ItemStack item = this.createEmeraldTool(Material.DIAMOND_SWORD, "sword", "Schwert", "Dieses");
      item.addUnsafeEnchantment(Enchantment.SHARPNESS, 6);
      return item;
   }

   public ItemStack createEmeraldPickaxe() {
      ItemStack item = this.createEmeraldTool(Material.DIAMOND_PICKAXE, "pickaxe", "Spitzhacke", "Diese");
      item.addUnsafeEnchantment(Enchantment.EFFICIENCY, 6);
      return item;
   }

   public ItemStack createEmeraldAxe() {
      ItemStack item = this.createEmeraldTool(Material.DIAMOND_AXE, "axe", "Axt", "Diese");
      item.addUnsafeEnchantment(Enchantment.EFFICIENCY, 6);
      return item;
   }

   public ItemStack createEmeraldHoe() {
      ItemStack item = this.createEmeraldTool(Material.DIAMOND_HOE, "hoe", "Feldhacke", "Diese");
      item.addUnsafeEnchantment(Enchantment.FORTUNE, 4);
      return item;
   }

   public ItemStack createEmeraldFishingRod() {
      ItemStack item = this.createEmeraldTool(Material.FISHING_ROD, "fishing_rod", "Angel", "Diese");
      item.addUnsafeEnchantment(Enchantment.UNBREAKING, 4);
      return item;
   }

   public ItemStack createEmeraldBow() {
      ItemStack item = this.createEmeraldTool(Material.BOW, "bow", "Bogen", "Dieser");
      item.addUnsafeEnchantment(Enchantment.POWER, 6);
      return item;
   }

   private ItemStack createEmeraldTool(Material material, String type, String germanName, String article) {
      ItemStack item = new ItemStack(material);
      ItemMeta meta = item.getItemMeta();
      if (meta == null) {
         return item;
      }

      Component name = ((TextComponent)((TextComponent)((TextComponent)((TextComponent)((TextComponent)((TextComponent)((TextComponent)((TextComponent)Component.text(
                                    "GG "
                                 )
                                 .color(NamedTextColor.GREEN))
                              .decorate(TextDecoration.OBFUSCATED))
                           .decoration(TextDecoration.BOLD, false))
                        .append(
                           ((TextComponent)((TextComponent)Component.text("[").color(NamedTextColor.GOLD)).decoration(TextDecoration.OBFUSCATED, false))
                              .decorate(TextDecoration.BOLD)
                        ))
                     .append(
                        ((TextComponent)((TextComponent)Component.text("Smaragdgrün").color(NamedTextColor.GREEN)).decoration(TextDecoration.OBFUSCATED, false))
                           .decorate(TextDecoration.BOLD)
                     ))
                  .append(
                     ((TextComponent)((TextComponent)Component.text("] ").color(NamedTextColor.GOLD)).decoration(TextDecoration.OBFUSCATED, false))
                        .decorate(TextDecoration.BOLD)
                  ))
               .append(
                  ((TextComponent)((TextComponent)Component.text(germanName).color(NamedTextColor.GREEN)).decoration(TextDecoration.OBFUSCATED, false))
                     .decorate(TextDecoration.BOLD)
               ))
            .append(
               ((TextComponent)((TextComponent)Component.text(" GG").color(NamedTextColor.GREEN)).decorate(TextDecoration.OBFUSCATED))
                  .decoration(TextDecoration.BOLD, false)
            ))
         .decoration(TextDecoration.ITALIC, false);
      ItemText584.name(meta, name);
      List<Component> lore = new ArrayList<>();
      lore.add(
         ((TextComponent)((TextComponent)Component.text("Smaragdgrün").color(NamedTextColor.YELLOW)).decoration(TextDecoration.BOLD, false))
            .decoration(TextDecoration.ITALIC, false)
      );
      lore.add(Component.empty());
      lore.add(
         ((TextComponent)((TextComponent)((TextComponent)Component.text("▪ ").color(NamedTextColor.GRAY)).decoration(TextDecoration.BOLD, false))
               .decoration(TextDecoration.ITALIC, false))
            .append(
               ((TextComponent)((TextComponent)Component.text("Mit Smaragden verfeinert...").color(NamedTextColor.GREEN))
                     .decoration(TextDecoration.BOLD, false))
                  .decoration(TextDecoration.ITALIC, false)
            )
      );
      lore.add(
         ((TextComponent)((TextComponent)Component.text("►  ").color(NamedTextColor.GRAY))
               .append(Component.text(article + " " + germanName + " besitzt eine kleine").color(NamedTextColor.WHITE)))
            .decoration(TextDecoration.ITALIC, false)
      );
      lore.add(((TextComponent)Component.text("   Chance während der Nutzung").color(NamedTextColor.WHITE)).decoration(TextDecoration.ITALIC, false));
      lore.add(
         ((TextComponent)((TextComponent)Component.text("   ").append(Component.text("Smaragde").color(NamedTextColor.GREEN)))
               .append(Component.text(" fallen zu lassen!").color(NamedTextColor.WHITE)))
            .decoration(TextDecoration.ITALIC, false)
      );
      meta.lore(lore);
      meta.getPersistentDataContainer().set(this.emeraldToolKey, PersistentDataType.STRING, type);
      item.setItemMeta(meta);
      return item;
   }

   public boolean isEmeraldTool(ItemStack item) {
      return !this.getEmeraldToolType(item).isEmpty();
   }

   public boolean isEmeraldTool(ItemStack item, String type) {
      return this.getEmeraldToolType(item).equalsIgnoreCase(type);
   }

   public String getEmeraldToolType(ItemStack item) {
      if (item != null && !item.getType().isAir()) {
         ItemMeta meta = item.getItemMeta();
         if (meta == null) {
            return "";
         }

         String value = (String)meta.getPersistentDataContainer().get(this.emeraldToolKey, PersistentDataType.STRING);
         return value == null ? "" : value;
      } else {
         return "";
      }
   }

   public ItemStack upgradeEmeraldToolToNetherite(ItemStack original) {
      if (original != null && !original.getType().isAir() && this.isEmeraldTool(original)) {
         Material newMaterial = switch (original.getType()) {
            case DIAMOND_SWORD -> Material.NETHERITE_SWORD;
            case DIAMOND_PICKAXE -> Material.NETHERITE_PICKAXE;
            case DIAMOND_AXE -> Material.NETHERITE_AXE;
            case DIAMOND_HOE -> Material.NETHERITE_HOE;
            default -> null;
         };
         if (newMaterial == null) {
            return null;
         }

         ItemStack upgraded = original.clone();
         upgraded.setType(newMaterial);
         return upgraded;
      } else {
         return null;
      }
   }

   public ItemStack createEmeraldGreenBook() {
      List<Component> information = new ArrayList<>();
      information.add(this.normalGray("Werkzeuge mit dieser Verzauberung"));
      information.add(
         ((TextComponent)((TextComponent)((TextComponent)Component.text("befinden sich in der ").color(NamedTextColor.GRAY))
                  .append(Component.text("/crate").color(NamedTextColor.DARK_PURPLE)))
               .append(Component.text(" und").color(NamedTextColor.GRAY)))
            .decoration(TextDecoration.ITALIC, false)
      );
      information.add(
         ((TextComponent)((TextComponent)Component.text("droppen zufällig ").color(NamedTextColor.GRAY))
               .append(Component.text("Smaragde").color(NamedTextColor.GREEN)))
            .decoration(TextDecoration.ITALIC, false)
      );
      information.add(this.normalGray("während der Benutzung."));
      return this.createEventInfoBook("Smaragdgrün", information);
   }

   public ItemStack createValentinesBook() {
      return this.createAutomaticEventBook("Valentinstag");
   }

   public ItemStack createEasterBook() {
      return this.createAutomaticEventBook("Ostern");
   }

   public ItemStack createAnniversaryBook() {
      return this.createAutomaticEventBook("Jubiläum");
   }

   public ItemStack createSummerBook() {
      return this.createAutomaticEventBook("Sommer");
   }

   public ItemStack createChristmasBook() {
      return this.createAutomaticEventBook("Weihnachten");
   }

   public ItemStack createHalloweenBook() {
      return this.createAutomaticEventBook("Halloween");
   }

   private ItemStack createAutomaticEventBook(String name) {
      List<Component> information = new ArrayList<>();
      information.add(this.normalGray("Ist auf gewissen Items dieses"));
      information.add(this.normalGray("Events automatisch verzaubert."));
      return this.createEventInfoBook(name, information);
   }

   private ItemStack createEventInfoBook(String name, List<Component> information) {
      ItemStack book = new ItemStack(Material.ENCHANTED_BOOK);
      ItemMeta meta = book.getItemMeta();
      if (meta == null) {
         return book;
      }

      ItemText584.name(meta, ((TextComponent)Component.text(name).color(NamedTextColor.YELLOW)).decoration(TextDecoration.ITALIC, false));
      List<Component> lore = new ArrayList<>();
      lore.add(
         ((TextComponent)((TextComponent)((TextComponent)((TextComponent)Component.text("[").color(NamedTextColor.DARK_GRAY))
                     .append(Component.text("⚒").color(NamedTextColor.GOLD)))
                  .append(Component.text("] ").color(NamedTextColor.DARK_GRAY)))
               .append(Component.text("Herstellung:").color(NamedTextColor.GOLD)))
            .decoration(TextDecoration.ITALIC, false)
      );
      lore.add(
         ((TextComponent)Component.text("  ► ").color(NamedTextColor.DARK_GRAY))
            .append(((TextComponent)Component.text("Nicht möglich").color(NamedTextColor.RED)).decoration(TextDecoration.ITALIC, true))
      );
      lore.add(Component.empty());
      lore.add(
         ((TextComponent)((TextComponent)((TextComponent)((TextComponent)Component.text("[").color(NamedTextColor.DARK_GRAY))
                     .append(Component.text("ⓘ").color(NamedTextColor.AQUA)))
                  .append(Component.text("] ").color(NamedTextColor.DARK_GRAY)))
               .append(Component.text("Information:").color(NamedTextColor.AQUA)))
            .decoration(TextDecoration.ITALIC, false)
      );

      for (int i = 0; i < information.size(); i++) {
         if (i == 0) {
            lore.add(
               ((TextComponent)((TextComponent)Component.text("  ► ").color(NamedTextColor.DARK_GRAY)).append(information.get(i)))
                  .decoration(TextDecoration.ITALIC, false)
            );
         } else {
            lore.add(((TextComponent)Component.text("    ").append(information.get(i))).decoration(TextDecoration.ITALIC, false));
         }
      }

      meta.lore(lore);
      book.setItemMeta(meta);
      return book;
   }

   private Component normalGray(String text) {
      return ((TextComponent)Component.text(text).color(NamedTextColor.GRAY)).decoration(TextDecoration.ITALIC, false);
   }

   public ItemStack createWinterMagnet() {
      ItemStack magnet = new ItemStack(Material.IRON_INGOT);
      ItemMeta meta = magnet.getItemMeta();
      if (meta == null) {
         return magnet;
      }

      meta.getPersistentDataContainer().set(this.winterMagnetKey, PersistentDataType.BYTE, (byte)1);
      meta.getPersistentDataContainer().set(this.winterMagnetActiveKey, PersistentDataType.BYTE, (byte)0);
      meta.getPersistentDataContainer().set(this.soulboundItemKey, PersistentDataType.BYTE, (byte)1);
      meta.addEnchant(Enchantment.UNBREAKING, 1, true);
      meta.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ENCHANTS});
      ItemText584.name(meta, this.createWinterMagnetName(false));
      List<Component> lore = new ArrayList<>();
      lore.add(((TextComponent)Component.text("Seelengebunden").color(NamedTextColor.YELLOW)).decoration(TextDecoration.ITALIC, false));
      lore.add(Component.empty());
      lore.add(
         ((TextComponent)((TextComponent)Component.text("▪ ").color(NamedTextColor.GRAY)).decoration(TextDecoration.BOLD, false))
            .append(((TextComponent)Component.text("1, 2, 3 - Item komm herbei!").color(NamedTextColor.GREEN)).decoration(TextDecoration.ITALIC, true))
      );
      lore.add(Component.empty());
      lore.add(
         ((TextComponent)((TextComponent)((TextComponent)Component.text("► ").color(NamedTextColor.DARK_GRAY))
                  .append(Component.text("Dieser Magnet wurde mit ").color(NamedTextColor.WHITE)))
               .append(Component.text("Spekulatius").color(TextColor.color(16747520))))
            .decoration(TextDecoration.ITALIC, false)
      );
      lore.add(((TextComponent)Component.text("  verfeinert, sodass er sämtliche Items").color(NamedTextColor.WHITE)).decoration(TextDecoration.ITALIC, false));
      lore.add(
         ((TextComponent)((TextComponent)((TextComponent)Component.text("  in einem ").color(NamedTextColor.WHITE))
                  .append(Component.text("5-Block Radius").color(NamedTextColor.YELLOW)))
               .append(Component.text(" anzieht,").color(NamedTextColor.WHITE)))
            .decoration(TextDecoration.ITALIC, false)
      );
      lore.add(((TextComponent)Component.text("  während er gehalten wird!").color(NamedTextColor.WHITE)).decoration(TextDecoration.ITALIC, false));
      meta.lore(lore);
      magnet.setItemMeta(meta);
      return magnet;
   }

   private Component createWinterMagnetName(boolean active) {
      NamedTextColor statusColor = active ? NamedTextColor.GREEN : NamedTextColor.RED;
      return ((TextComponent)((TextComponent)((TextComponent)((TextComponent)((TextComponent)((TextComponent)((TextComponent)((TextComponent)((TextComponent)((TextComponent)((TextComponent)((TextComponent)((TextComponent)((TextComponent)Component.text(
                                                      "GG "
                                                   )
                                                   .color(NamedTextColor.DARK_RED))
                                                .decorate(TextDecoration.OBFUSCATED))
                                             .decoration(TextDecoration.BOLD, false))
                                          .append(
                                             ((TextComponent)((TextComponent)Component.text("[").color(NamedTextColor.WHITE)).decorate(TextDecoration.BOLD))
                                                .decoration(TextDecoration.OBFUSCATED, false)
                                          ))
                                       .append(
                                          ((TextComponent)((TextComponent)Component.text("Winter ").color(NamedTextColor.AQUA)).decorate(TextDecoration.BOLD))
                                             .decoration(TextDecoration.OBFUSCATED, false)
                                       ))
                                    .append(
                                       ((TextComponent)((TextComponent)Component.text("'23").color(NamedTextColor.RED)).decorate(TextDecoration.BOLD))
                                          .decoration(TextDecoration.OBFUSCATED, false)
                                    ))
                                 .append(
                                    ((TextComponent)((TextComponent)Component.text("] ").color(NamedTextColor.WHITE)).decorate(TextDecoration.BOLD))
                                       .decoration(TextDecoration.OBFUSCATED, false)
                                 ))
                              .append(
                                 ((TextComponent)((TextComponent)Component.text("Spekulatius ").color(TextColor.color(16747520))).decorate(TextDecoration.BOLD))
                                    .decoration(TextDecoration.OBFUSCATED, false)
                              ))
                           .append(
                              ((TextComponent)((TextComponent)Component.text("Mag").color(NamedTextColor.DARK_RED)).decorate(TextDecoration.BOLD))
                                 .decoration(TextDecoration.OBFUSCATED, false)
                           ))
                        .append(
                           ((TextComponent)((TextComponent)Component.text("net ").color(NamedTextColor.DARK_BLUE)).decorate(TextDecoration.BOLD))
                              .decoration(TextDecoration.OBFUSCATED, false)
                        ))
                     .append(
                        ((TextComponent)((TextComponent)Component.text("[").color(NamedTextColor.DARK_GRAY)).decoration(TextDecoration.BOLD, false))
                           .decoration(TextDecoration.OBFUSCATED, false)
                     ))
                  .append(
                     ((TextComponent)((TextComponent)Component.text("▪").color(statusColor)).decorate(TextDecoration.BOLD))
                        .decoration(TextDecoration.OBFUSCATED, false)
                  ))
               .append(
                  ((TextComponent)((TextComponent)Component.text("] ").color(NamedTextColor.DARK_GRAY)).decoration(TextDecoration.BOLD, false))
                     .decoration(TextDecoration.OBFUSCATED, false)
               ))
            .append(
               ((TextComponent)((TextComponent)Component.text("GG").color(NamedTextColor.DARK_RED)).decorate(TextDecoration.OBFUSCATED))
                  .decoration(TextDecoration.BOLD, false)
            ))
         .decoration(TextDecoration.ITALIC, false);
   }

   public boolean isWinterMagnet(ItemStack item) {
      if (item != null && item.getType() == Material.IRON_INGOT) {
         ItemMeta meta = item.getItemMeta();
         return meta == null ? false : meta.getPersistentDataContainer().has(this.winterMagnetKey, PersistentDataType.BYTE);
      } else {
         return false;
      }
   }

   public boolean isWinterMagnetActive(ItemStack item) {
      if (!this.isWinterMagnet(item)) {
         return false;
      }

      ItemMeta meta = item.getItemMeta();
      if (meta == null) {
         return false;
      }

      Byte value = (Byte)meta.getPersistentDataContainer().get(this.winterMagnetActiveKey, PersistentDataType.BYTE);
      return value != null && value == 1;
   }

   public void setWinterMagnetActive(ItemStack item, boolean active) {
      if (this.isWinterMagnet(item)) {
         ItemMeta meta = item.getItemMeta();
         if (meta != null) {
            meta.getPersistentDataContainer().set(this.winterMagnetActiveKey, PersistentDataType.BYTE, Byte.valueOf((byte)(active ? 1 : 0)));
            ItemText584.name(meta, this.createWinterMagnetName(active));
            item.setItemMeta(meta);
         }
      }
   }
}
