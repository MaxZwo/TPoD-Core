package de.maxzwo.tpodcore.special.utility;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.destroystokyo.paper.profile.ProfileProperty;
import de.maxzwo.tpodcore.ItemText584;
import de.maxzwo.tpodcore.TPoDCore419;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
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

public class UtilityInfoMenu implements Listener {
   private static final String INFO_HEAD_VALUE = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYmFkYzA0OGE3Y2U3OGY3ZGFkNzJhMDdkYTI3ZDg1YzA5MTY4ODFlNTUyMmVlZWQxZTNkYWYyMTdhMzhjMWEifX19";
   private final TPoDCore419 plugin;

   public UtilityInfoMenu(TPoDCore419 plugin) {
      this.plugin = plugin;
   }

   public void open(Player player, String type) {
      UtilityInfoMenuHolder holder = new UtilityInfoMenuHolder(type);
      Inventory inventory = Bukkit.createInventory(holder, InventoryType.HOPPER, Component.text("       Informationen", NamedTextColor.YELLOW));
      inventory.setItem(0, this.createBack());
      inventory.setItem(2, this.createInformationHead(type));
      player.openInventory(inventory);
   }

   @EventHandler
   public void onClick(InventoryClickEvent event) {
      if (event.getInventory().getHolder() instanceof UtilityInfoMenuHolder holder) {
         event.setCancelled(true);
         if (event.getWhoClicked() instanceof Player player) {
            if (event.getRawSlot() == 0) {
               ItemStack utility = this.findUtilityItem(player, holder.getType());
               if (utility == null) {
                  player.closeInventory();
               } else {
                  player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.8F, 0.9F);
                  this.plugin.si573_getUtilityMainMenu().open(player, utility);
               }
            }
         }
      }
   }

   private ItemStack createInformationHead(String type) {
      ItemStack head = new ItemStack(Material.PLAYER_HEAD);
      if (head.getItemMeta() instanceof SkullMeta skullMeta) {
         PlayerProfile profile = Bukkit.createProfile(UUID.randomUUID(), null);
         profile.setProperty(
            new ProfileProperty(
               "textures",
               "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYmFkYzA0OGE3Y2U3OGY3ZGFkNzJhMDdkYTI3ZDg1YzA5MTY4ODFlNTUyMmVlZWQxZTNkYWYyMTdhMzhjMWEifX19"
            )
         );
         skullMeta.setPlayerProfile(profile);
         ItemText584.name(skullMeta, Component.text("Informationen über das Item", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false));
         skullMeta.lore(this.informationLore(type));
         head.setItemMeta(skullMeta);
         return head;
      } else {
         return head;
      }
   }

   private List<Component> informationLore(String type) {
      List<Component> lore = new ArrayList<>();
      switch (type) {
         case "barrier":
            lore.add(
               ((TextComponent)((TextComponent)Component.text("➜ ", NamedTextColor.DARK_GRAY)
                        .append(Component.text("Mit diesem Item kannst du ", NamedTextColor.WHITE)))
                     .append(Component.text("Barrieren", NamedTextColor.RED)))
                  .decoration(TextDecoration.ITALIC, false)
            );
            lore.add(
               ((TextComponent)((TextComponent)((TextComponent)((TextComponent)Component.text("   ").append(Component.text("platzieren", NamedTextColor.GREEN)))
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
            lore.add(this.info("Du erhältst eine Ladung zurück,"));
            lore.add(this.infoText("wenn du eine Barriere zerstörst."));
            break;
         case "light":
            lore.add(
               ((TextComponent)((TextComponent)Component.text("➜ ", NamedTextColor.DARK_GRAY)
                        .append(Component.text("Mit diesem Item kannst du ", NamedTextColor.WHITE)))
                     .append(Component.text("Lichtblöcke", NamedTextColor.YELLOW)))
                  .decoration(TextDecoration.ITALIC, false)
            );
            lore.add(
               ((TextComponent)((TextComponent)((TextComponent)((TextComponent)((TextComponent)((TextComponent)Component.text("   ")
                                    .append(Component.text("platzieren", NamedTextColor.GREEN)))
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
            lore.add(this.control("'Sneak-Linksklick auf Licht'", "Licht anpassen", NamedTextColor.GOLD));
            lore.add(Component.empty());
            lore.add(this.info("Du erhältst eine Ladung zurück,"));
            lore.add(this.infoText("wenn du einen Lichtblock zerstörst."));
            lore.add(Component.empty());
            lore.add(this.info("Bei Zerstörung eines Lichtblocks"));
            lore.add(this.infoText("ohne diesen Staub, erhältst du"));
            lore.add(
               ((TextComponent)((TextComponent)Component.text("     ").append(Component.text("keine", NamedTextColor.RED)))
                     .append(Component.text(" Ladung zurück.", NamedTextColor.GRAY)))
                  .decoration(TextDecoration.ITALIC, true)
            );
            break;
         case "frame":
            lore.add(
               ((TextComponent)((TextComponent)Component.text("➜ ", NamedTextColor.DARK_GRAY)
                        .append(Component.text("Mit diesem Stab kannst du ", NamedTextColor.WHITE)))
                     .append(Component.text("Itemrahmen", NamedTextColor.GOLD)))
                  .decoration(TextDecoration.ITALIC, false)
            );
            lore.add(
               ((TextComponent)((TextComponent)((TextComponent)((TextComponent)Component.text("   ").append(Component.text("unsichtbar", NamedTextColor.AQUA)))
                           .append(Component.text(" bzw. ", NamedTextColor.GRAY)))
                        .append(Component.text("sichtbar", NamedTextColor.GOLD)))
                     .append(Component.text(" machen.", NamedTextColor.GRAY)))
                  .decoration(TextDecoration.ITALIC, false)
            );
            lore.add(Component.empty());
            lore.add(this.section("Wie verwende ich den Stab?"));
            lore.add(
               ((TextComponent)((TextComponent)((TextComponent)Component.text("» ", NamedTextColor.DARK_GRAY)
                           .append(Component.text("'Sneak-Rechtsklick'", NamedTextColor.YELLOW)))
                        .append(Component.text(" auf einen ", NamedTextColor.GRAY)))
                     .append(Component.text("Itemrahmen", NamedTextColor.GOLD)))
                  .decoration(TextDecoration.ITALIC, false)
            );
            lore.add(Component.empty());
            lore.add(this.info("Du erhältst eine Ladung zurück,"));
            lore.add(this.infoText("wenn du einen Itemrahmen wieder"));
            lore.add(this.infoText("sichtbar machst."));
            lore.add(Component.empty());
            lore.add(this.info("Bei Zerstörung eines unsichtbaren"));
            lore.add(this.infoText("Itemrahmens ohne diesen Stab, erhältst"));
            lore.add(
               ((TextComponent)((TextComponent)((TextComponent)Component.text("     ").append(Component.text("du ", NamedTextColor.GRAY)))
                        .append(Component.text("keine", NamedTextColor.RED)))
                     .append(Component.text(" Ladung zurück.", NamedTextColor.GRAY)))
                  .decoration(TextDecoration.ITALIC, true)
            );
            break;
         default:
            lore.add(Component.text("Keine Informationen vorhanden.", NamedTextColor.GRAY));
      }

      return lore;
   }

   private Component section(String text) {
      return ((TextComponent)Component.text("▪ ", NamedTextColor.DARK_GRAY).append(Component.text(text, NamedTextColor.AQUA)))
         .decoration(TextDecoration.ITALIC, true);
   }

   private Component control(String click, String result, NamedTextColor resultColor) {
      return ((TextComponent)((TextComponent)((TextComponent)Component.text("» ", NamedTextColor.DARK_GRAY)
                  .append(Component.text(click, NamedTextColor.YELLOW)))
               .append(Component.text(" » ", NamedTextColor.DARK_GRAY)))
            .append(Component.text(result, resultColor)))
         .decoration(TextDecoration.ITALIC, false);
   }

   private Component info(String text) {
      return ((TextComponent)Component.text("[ⓘ] ", NamedTextColor.DARK_GRAY).append(Component.text(text, NamedTextColor.GRAY)))
         .decoration(TextDecoration.ITALIC, true);
   }

   private Component infoText(String text) {
      return Component.text("     " + text, NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, true);
   }

   private ItemStack createBack() {
      ItemStack item = new ItemStack(Material.ARROW);
      ItemMeta meta = item.getItemMeta();
      if (meta != null) {
         ItemText584.name(meta, Component.text("Zurück", NamedTextColor.RED).decoration(TextDecoration.ITALIC, false));
         item.setItemMeta(meta);
      }

      return item;
   }

   private ItemStack findUtilityItem(Player player, String type) {
      UtilityItemFactory factory = this.plugin.si573_getUtilityItemFactory();

      for (ItemStack item : player.getInventory().getContents()) {
         if (item != null && type.equals(factory.getType(item))) {
            return item;
         }
      }

      return null;
   }
}
