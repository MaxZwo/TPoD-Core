package de.maxzwo.tpodcore.special.utility;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.destroystokyo.paper.profile.ProfileProperty;
import de.maxzwo.tpodcore.ItemText584;
import de.maxzwo.tpodcore.QuantityMenu586;
import de.maxzwo.tpodcore.TPoDCore419;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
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
import org.bukkit.inventory.meta.SkullMeta;

public class UtilityMainMenu implements Listener {
   private static final int SLOT_ITEM = 0;
   private static final int SLOT_LEFT_DECO = 1;
   private static final int SLOT_INFO = 2;
   private static final int SLOT_RIGHT_DECO = 3;
   private static final int SLOT_CHARGE = 4;
   private static final String INFO_HEAD_VALUE = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYmFkYzA0OGE3Y2U3OGY3ZGFkNzJhMDdkYTI3ZDg1YzA5MTY4ODFlNTUyMmVlZWQxZTNkYWYyMTdhMzhjMWEifX19";
   private final TPoDCore419 plugin;
   private final MiniMessage miniMessage = MiniMessage.miniMessage();

   public UtilityMainMenu(TPoDCore419 plugin) {
      this.plugin = plugin;
   }

   public void open(Player player, ItemStack utilityItem) {
      if (player != null && utilityItem != null && !utilityItem.getType().isAir()) {
         UtilityItemFactory factory = this.plugin.si573_getUtilityItemFactory();
         String type = factory.getType(utilityItem);
         if (type != null) {
            UtilityMainMenuHolder holder = new UtilityMainMenuHolder(type);
            Inventory inventory = Bukkit.createInventory(holder, InventoryType.HOPPER, this.createTitle(type));
            inventory.setItem(0, this.createCleanPreview(utilityItem));
            ItemStack decoration = this.createDecoration(type);
            inventory.setItem(1, decoration.clone());
            inventory.setItem(2, this.createInfoHead(type));
            inventory.setItem(3, decoration.clone());
            inventory.setItem(4, this.createChargeButton(type));
            player.openInventory(inventory);
         }
      }
   }

   @EventHandler
   public void onInventoryClick(InventoryClickEvent event) {
      if (event.getInventory().getHolder() instanceof UtilityMainMenuHolder holder) {
         event.setCancelled(true);
         if (event.getWhoClicked() instanceof Player player) {
            if (event.getRawSlot() < event.getInventory().getSize()) {
               if (event.getRawSlot() == 4) {
                  ItemStack utilityItem = this.findUtilityItem(player, holder.getType());
                  if (utilityItem == null) {
                     player.closeInventory();
                  } else if ("light".equals(holder.getType())) {
                     if (this.plugin.si573_getUtilityItemFactory().getCharges(utilityItem) >= 1000) {
                        QuantityMenu586.click(player, player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0F, 1.0F);
                     } else {
                        QuantityMenu586.click(player, player.getLocation(), Sound.UI_BUTTON_CLICK, 0.8F, 1.15F);
                        this.plugin.si573_getUtilityChargeMenu().openLightMaterialMenu(player);
                     }
                  } else if (!this.plugin.si573_getUtilityChargeMenu().canOpenChargeMenu(player, utilityItem)) {
                     QuantityMenu586.click(player, player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0F, 1.0F);
                  } else {
                     QuantityMenu586.click(player, player.getLocation(), Sound.UI_BUTTON_CLICK, 0.8F, 1.15F);
                     this.plugin.si573_getUtilityChargeMenu().open(player, utilityItem);
                  }
               }
            }
         }
      }
   }

   private ItemStack createCleanPreview(ItemStack source) {
      ItemStack item = source.clone();
      item.setAmount(1);
      ItemMeta meta = item.getItemMeta();
      if (meta != null) {
         meta.lore(null);
         item.setItemMeta(meta);
      }

      return item;
   }

   private ItemStack createDecoration(String type) {
      Material material = switch (type) {
         case "barrier" -> Material.RED_STAINED_GLASS_PANE;
         case "frame" -> Material.LIGHT_BLUE_STAINED_GLASS_PANE;
         case "light" -> Material.BLUE_STAINED_GLASS_PANE;
         default -> Material.GRAY_STAINED_GLASS_PANE;
      };
      ItemStack item = new ItemStack(material);
      ItemMeta meta = item.getItemMeta();
      if (meta != null) {
         ItemText584.name(meta, Component.empty());
         meta.setHideTooltip(true);
         item.setItemMeta(meta);
      }

      return item;
   }

   private ItemStack createInfoHead(String type) {
      ItemStack item = new ItemStack(Material.PLAYER_HEAD);
      if (item.getItemMeta() instanceof SkullMeta meta) {
         PlayerProfile profile = Bukkit.createProfile(UUID.randomUUID(), null);
         profile.setProperty(
            new ProfileProperty(
               "textures",
               "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYmFkYzA0OGE3Y2U3OGY3ZGFkNzJhMDdkYTI3ZDg1YzA5MTY4ODFlNTUyMmVlZWQxZTNkYWYyMTdhMzhjMWEifX19"
            )
         );
         meta.setPlayerProfile(profile);
         ItemText584.name(
            meta,
            ((TextComponent)Component.text("Informationen über das Item", NamedTextColor.YELLOW).decoration(TextDecoration.BOLD, false))
               .decoration(TextDecoration.ITALIC, false)
         );
         meta.lore(this.createInfoLore(type));
         item.setItemMeta(meta);
         return item;
      } else {
         return item;
      }
   }

   private List<Component> createInfoLore(String type) {
      List<Component> lore = new ArrayList<>();
      if ("barrier".equals(type)) {
         lore.add(
            ((TextComponent)((TextComponent)Component.text("► ", NamedTextColor.DARK_GRAY)
                     .append(Component.text("Mit diesem Item kannst du ", NamedTextColor.WHITE)))
                  .append(Component.text("Barrieren", NamedTextColor.RED)))
               .decoration(TextDecoration.ITALIC, false)
         );
         lore.add(
            ((TextComponent)((TextComponent)((TextComponent)Component.text("   platzieren", NamedTextColor.GREEN)
                        .append(Component.text(" bzw. ", NamedTextColor.GRAY)))
                     .append(Component.text("zerstören", NamedTextColor.RED)))
                  .append(Component.text(".", NamedTextColor.GRAY)))
               .decoration(TextDecoration.ITALIC, false)
         );
         lore.add(Component.empty());
         lore.add(this.section("Wie verwende ich das Item?"));
         lore.add(this.control("'Rechtsklick'", "Barriere platzieren", NamedTextColor.GREEN));
         lore.add(this.control("'Linksklick'", "Barriere zerstören", NamedTextColor.RED));
         lore.add(Component.empty());
         lore.add(this.infoLine("Du erhältst eine Ladung zurück,"));
         lore.add(Component.text("    wenn du eine Barriere zerstörst.", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, true));
      } else if ("frame".equals(type)) {
         lore.add(
            ((TextComponent)((TextComponent)Component.text("► ", NamedTextColor.DARK_GRAY)
                     .append(Component.text("Mit diesem Stab kannst du ", NamedTextColor.WHITE)))
                  .append(Component.text("Itemrahmen", NamedTextColor.GOLD)))
               .decoration(TextDecoration.ITALIC, false)
         );
         lore.add(
            ((TextComponent)((TextComponent)((TextComponent)Component.text("   unsichtbar", NamedTextColor.AQUA)
                        .append(Component.text(" bzw. ", NamedTextColor.GRAY)))
                     .append(Component.text("sichtbar", NamedTextColor.GOLD)))
                  .append(Component.text(" machen.", NamedTextColor.GRAY)))
               .decoration(TextDecoration.ITALIC, false)
         );
         lore.add(Component.empty());
         lore.add(this.section("Wie verwende ich den Stab?"));
         lore.add(
            ((TextComponent)((TextComponent)((TextComponent)Component.text("► ", NamedTextColor.DARK_GRAY)
                        .append(Component.text("'Sneak-Rechtsklick'", NamedTextColor.YELLOW)))
                     .append(Component.text(" auf einen ", NamedTextColor.GRAY)))
                  .append(Component.text("Itemrahmen", NamedTextColor.GOLD)))
               .decoration(TextDecoration.ITALIC, false)
         );
         lore.add(Component.empty());
         lore.add(this.infoLine("Du erhältst eine Ladung zurück,"));
         lore.add(this.infoSubLine("wenn du einen Itemrahmen wieder"));
         lore.add(this.infoSubLine("sichtbar machst."));
         lore.add(Component.empty());
         lore.add(this.infoLine("Bei Zerstörung eines unsichtbaren"));
         lore.add(this.infoSubLine("Itemrahmens ohne diesen Stab erhältst"));
         lore.add(
            ((TextComponent)((TextComponent)Component.text("   du ", NamedTextColor.GRAY).append(Component.text("keine", NamedTextColor.RED)))
                  .append(Component.text(" Ladung zurück.", NamedTextColor.GRAY)))
               .decoration(TextDecoration.ITALIC, true)
         );
      } else if ("light".equals(type)) {
         lore.add(
            ((TextComponent)((TextComponent)Component.text("► ", NamedTextColor.DARK_GRAY)
                     .append(Component.text("Mit diesem Item kannst du ", NamedTextColor.WHITE)))
                  .append(Component.text("Lichtblöcke", NamedTextColor.YELLOW)))
               .decoration(TextDecoration.ITALIC, false)
         );
         lore.add(
            ((TextComponent)((TextComponent)((TextComponent)((TextComponent)((TextComponent)Component.text("   platzieren", NamedTextColor.GREEN)
                              .append(Component.text(", ", NamedTextColor.GRAY)))
                           .append(Component.text("zerstören", NamedTextColor.RED)))
                        .append(Component.text(" und ", NamedTextColor.GRAY)))
                     .append(Component.text("anpassen", NamedTextColor.YELLOW)))
                  .append(Component.text(".", NamedTextColor.GRAY)))
               .decoration(TextDecoration.ITALIC, false)
         );
         lore.add(Component.empty());
         lore.add(this.section("Wie verwende ich das Item?"));
         lore.add(this.control("'Rechtsklick'", "Licht platzieren", NamedTextColor.GREEN));
         lore.add(this.control("'Linksklick'", "Licht zerstören", NamedTextColor.RED));
         lore.add(this.control("'Sneak-Linksklick'", "Licht anpassen", NamedTextColor.GOLD));
         lore.add(Component.empty());
         lore.add(this.infoLine("Du erhältst eine Ladung zurück,"));
         lore.add(this.infoSubLine("wenn du einen Lichtblock zerstörst."));
         lore.add(Component.empty());
         lore.add(this.infoLine("Bei Zerstörung eines Lichtblocks"));
         lore.add(this.infoSubLine("ohne diesen Staub erhältst du"));
         lore.add(Component.text("   keine Ladung zurück.", NamedTextColor.RED).decoration(TextDecoration.ITALIC, true));
      }

      return lore;
   }

   private Component section(String text) {
      return ((TextComponent)Component.text("▪ ", NamedTextColor.DARK_GRAY).append(Component.text(text, NamedTextColor.AQUA)))
         .decoration(TextDecoration.ITALIC, true);
   }

   private Component control(String click, String result, NamedTextColor resultColor) {
      return ((TextComponent)((TextComponent)Component.text("► ", NamedTextColor.DARK_GRAY)
               .append(Component.text(click, NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false)))
            .append(Component.text(" ► ", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false)))
         .append(Component.text(result, resultColor).decoration(TextDecoration.ITALIC, false));
   }

   private Component infoLine(String text) {
      return ((TextComponent)((TextComponent)((TextComponent)Component.text("[", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false))
               .append(((TextComponent)Component.text("ⓘ", NamedTextColor.AQUA).decoration(TextDecoration.BOLD, true)).decoration(TextDecoration.ITALIC, false)))
            .append(
               ((TextComponent)Component.text("] ", NamedTextColor.DARK_GRAY).decoration(TextDecoration.BOLD, false)).decoration(TextDecoration.ITALIC, false)
            ))
         .append(((TextComponent)Component.text(text, NamedTextColor.GRAY).decoration(TextDecoration.BOLD, false)).decoration(TextDecoration.ITALIC, true));
   }

   private Component infoSubLine(String text) {
      return Component.text("   " + text, NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, true);
   }

   private ItemStack createChargeButton(String type) {
      ItemStack item = new ItemStack(Material.BREWING_STAND);
      ItemMeta meta = item.getItemMeta();
      if (meta == null) {
         return item;
      }

      ItemText584.name(meta, Component.text("Ladungen aufladen", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
      if ("light".equals(type)) {
         meta.lore(
            List.of(
               (TextComponent)((TextComponent)Component.text("► ", NamedTextColor.DARK_GRAY)
                     .append(Component.text("Durch verschiedene Blöcke", NamedTextColor.WHITE)))
                  .decoration(TextDecoration.ITALIC, false),
               (TextComponent)((TextComponent)((TextComponent)Component.text("   lassen sich neue ", NamedTextColor.WHITE)
                        .append(Component.text("Ladungen", NamedTextColor.YELLOW)))
                     .append(Component.text(" aufladen.", NamedTextColor.WHITE)))
                  .decoration(TextDecoration.ITALIC, false),
               Component.empty(),
               (TextComponent)Component.text("► ", NamedTextColor.DARK_GRAY)
                  .append(Component.text("Klicke, um zur Auswahl", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, true)),
               (TextComponent)Component.text("  zu gelangen.", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, true)
            )
         );
      } else if ("frame".equals(type)) {
         meta.lore(
            List.of(
               (TextComponent)((TextComponent)((TextComponent)((TextComponent)Component.text("► ", NamedTextColor.DARK_GRAY)
                           .append(Component.text("Durch ", NamedTextColor.WHITE)))
                        .append(Component.text("Phantomhaut", NamedTextColor.YELLOW)))
                     .append(Component.text(" lassen sich", NamedTextColor.WHITE)))
                  .decoration(TextDecoration.ITALIC, false),
               (TextComponent)((TextComponent)((TextComponent)Component.text("   neue ", NamedTextColor.WHITE)
                        .append(Component.text("Ladungen", NamedTextColor.YELLOW)))
                     .append(Component.text(" aufladen.", NamedTextColor.WHITE)))
                  .decoration(TextDecoration.ITALIC, false),
               Component.empty(),
               (TextComponent)((TextComponent)Component.text("▪ ", NamedTextColor.DARK_GRAY).append(Component.text("Kosten pro Ladung:", NamedTextColor.WHITE)))
                  .decoration(TextDecoration.ITALIC, false),
               (TextComponent)((TextComponent)((TextComponent)Component.text("   1 Ladung ", NamedTextColor.YELLOW)
                        .append(Component.text("► ", NamedTextColor.DARK_GRAY)))
                     .append(Component.text("5 Phantomhaut", NamedTextColor.YELLOW)))
                  .decoration(TextDecoration.ITALIC, false)
            )
         );
      } else {
         meta.lore(
            List.of(
               (TextComponent)((TextComponent)Component.text("► ", NamedTextColor.DARK_GRAY)
                     .append(Component.text("Durch getöntes Glas lassen sich", NamedTextColor.WHITE)))
                  .decoration(TextDecoration.ITALIC, false),
               (TextComponent)((TextComponent)((TextComponent)Component.text("   neue ", NamedTextColor.WHITE)
                        .append(Component.text("Ladungen", NamedTextColor.YELLOW)))
                     .append(Component.text(" aufladen.", NamedTextColor.WHITE)))
                  .decoration(TextDecoration.ITALIC, false),
               Component.empty(),
               (TextComponent)((TextComponent)Component.text("▪ ", NamedTextColor.DARK_GRAY).append(Component.text("Kosten pro Ladung:", NamedTextColor.WHITE)))
                  .decoration(TextDecoration.ITALIC, false),
               (TextComponent)((TextComponent)((TextComponent)Component.text("   1 Ladung ", NamedTextColor.YELLOW)
                        .append(Component.text("► ", NamedTextColor.DARK_GRAY)))
                     .append(Component.text("3 Stacks getöntes Glas", NamedTextColor.YELLOW)))
                  .decoration(TextDecoration.ITALIC, false)
            )
         );
      }

      item.setItemMeta(meta);
      return item;
   }

   private Component createTitle(String type) {
      return (Component)(switch (type) {
         case "barrier" -> this.miniMessage
            .deserialize("<gradient:#ff5555:#ff9b9b>           Barrieren Glas</gradient>")
            .decoration(TextDecoration.BOLD, false)
            .decoration(TextDecoration.ITALIC, false);
         case "frame" -> this.miniMessage
            .deserialize("<gradient:#55ffff:#006b7d>          Itemrahmen Stab</gradient>")
            .decoration(TextDecoration.BOLD, false)
            .decoration(TextDecoration.ITALIC, false);
         case "light" -> this.miniMessage
            .deserialize("<gradient:#55ffff:#2387ff>            Leuchtstaub</gradient>")
            .decoration(TextDecoration.BOLD, false)
            .decoration(TextDecoration.ITALIC, false);
         default -> (TextComponent)Component.text("SpecialItem", NamedTextColor.WHITE).decoration(TextDecoration.ITALIC, false);
      });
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
}
