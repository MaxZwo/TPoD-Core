package de.zwoyczyk.rtpsystem.gui;

import de.zwoyczyk.rtpsystem.RtpSystemPlugin;
import de.zwoyczyk.rtpsystem.util.ItemBuilder;
import de.zwoyczyk.rtpsystem.util.TextUtil;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public final class PortalWorldMenu {
   private static final String END_HEAD_VALUE = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZjVmODMxOTZjZmRjODI3NjMyNGRhMjRkNGY5NTE0MTgxZDk3MzU1MWRiZTI3NmJhZTMwZTY4ZDM5ODczNTZkMyJ9fX0=";

   private PortalWorldMenu() {
   }

   public static void open(RtpSystemPlugin plugin, Player player, PortalMenuHolder.Type type) {
      boolean end = type == PortalMenuHolder.Type.END;
      String title = plugin.getConfig()
         .getString(
            end ? "menus.end-portal-title" : "menus.nether-portal-title", end ? "            &8Farmwelt | &5Ende" : "             &8Farmwelt | &cNether"
         );
      Inventory inventory = Bukkit.createInventory(new PortalMenuHolder(type), InventoryType.HOPPER, TextUtil.text(title));
      List<Map<?, ?>> worlds = plugin.getConfig().getMapList(end ? "worlds.end" : "worlds.nether");

      for (int i = 0; i < Math.min(4, worlds.size()); i++) {
         inventory.setItem(i, createWorldHead(plugin, worlds.get(i), type));
      }

      player.openInventory(inventory);
   }

   private static ItemStack createWorldHead(RtpSystemPlugin plugin, Map<?, ?> map, PortalMenuHolder.Type type) {
      if (!FarmweltMenu.booleanValue(map, "reachable", true)) {
         return createHead(
            plugin, type, "&e".concat(FarmweltMenu.value(map, "display-name", "Farmwelt")), List.of("&cDiese Welt ist aktuell", "&cnicht erreichbar!"), 1
         );
      }

      String displayName = FarmweltMenu.value(map, "display-name", "Farmwelt");
      String worldName = FarmweltMenu.value(map, "world", "");
      boolean reachable = FarmweltMenu.booleanValue(map, "reachable", true);
      World world = Bukkit.getWorld(worldName);
      int players = world == null ? 0 : world.getPlayers().size();
      int maxPlayers = plugin.getConfig().getInt("farmworld.max-players", 25);
      String playerAmount;
      if (players == 0) {
         playerAmount = "&c0&8/&7" + maxPlayers;
      } else {
         playerAmount = "&e" + players + "&8/&7" + maxPlayers;
      }

      if (!reachable) {
         return createHead(plugin, type, "&e" + displayName, List.of("&8► &fSpieler: " + playerAmount, "", "&cNicht erreichbar"), players);
      }

      double explored = plugin.getExplorationService().getPercentage(worldName);
      List<String> lore = List.of(
         "&8► &fSpieler: " + playerAmount,
         "",
         "&8► &eWelt erkundet zu: &b&o" + String.format(Locale.GERMANY, "%.2f", explored) + "%",
         "       " + FarmweltMenu.progressBar(explored),
         "",
         "&8► &7&oKlicke hier, um diese",
         "  &7&oFarmwelt auszuwählen."
      );
      return createHead(plugin, type, "&e" + displayName, lore, players);
   }

   private static ItemStack createHead(RtpSystemPlugin plugin, PortalMenuHolder.Type type, String name, List<String> lore, int players) {
      int amount = Math.max(1, Math.min(64, players));
      if (type == PortalMenuHolder.Type.END) {
         return ItemBuilder.head(
            "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZjVmODMxOTZjZmRjODI3NjMyNGRhMjRkNGY5NTE0MTgxZDk3MzU1MWRiZTI3NmJhZTMwZTY4ZDM5ODczNTZkMyJ9fX0=",
            name,
            lore,
            amount
         );
      }

      String netherHead = plugin.getConfig().getString("heads.nether", "");
      return ItemBuilder.head(netherHead, name, lore, amount);
   }
}
