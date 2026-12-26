package de.zwoyczyk.rtpsystem.gui;

import de.zwoyczyk.rtpsystem.RtpSystemPlugin;
import de.zwoyczyk.rtpsystem.util.ItemBuilder;
import de.zwoyczyk.rtpsystem.util.ResetUtil;
import de.zwoyczyk.rtpsystem.util.TextUtil;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public final class FarmweltMenu {
   private FarmweltMenu() {
   }

   public static void open(RtpSystemPlugin plugin, Player player) {
      Inventory inventory = Bukkit.createInventory(
         new OverviewHolder(), 45, TextUtil.text(plugin.getConfig().getString("menus.overview-title", "       &8Wähle eine Farmwelt..."))
      );

      for (int slot = 18; slot <= 26; slot++) {
         inventory.setItem(slot, ItemBuilder.pane());
      }

      String infoHead = plugin.getConfig().getString("heads.info", "");
      String overworldHead = plugin.getConfig().getString("heads.overworld", "");
      String netherHead = plugin.getConfig().getString("heads.nether", "");
      int size = plugin.getConfig().getInt("farmworld.size-blocks", 40000);
      String reset = ResetUtil.getMenuResetText(plugin);
      inventory.setItem(
         9,
         ItemBuilder.head(
            infoHead,
            "&2Overworld",
            List.of(
               "&8▪ &fGröße der Farmwelten:", "&8► &e&o" + number(size) + "x" + number(size) + " Blöcke", "&8▪ &fNächster Farmwelt Reset:", "&8► &b&o" + reset
            ),
            1
         )
      );
      inventory.setItem(10, ItemBuilder.pane());
      List<Map<?, ?>> overworlds = plugin.getConfig().getMapList("worlds.overworld");

      for (int i = 0; i < Math.min(4, overworlds.size()); i++) {
         inventory.setItem(11 + i, createWorld(plugin, overworlds.get(i), false, overworldHead));
      }

      inventory.setItem(
         27,
         ItemBuilder.head(
            infoHead,
            "&cNether",
            List.of(
               "&8▪ &fGröße der Farmwelten:", "&8► &e&o" + number(size) + "x" + number(size) + " Blöcke", "&8▪ &fNächster Farmwelt Reset:", "&8► &b&o" + reset
            ),
            1
         )
      );
      inventory.setItem(28, ItemBuilder.pane());
      List<Map<?, ?>> nethers = plugin.getConfig().getMapList("worlds.nether");

      for (int i = 0; i < Math.min(4, nethers.size()); i++) {
         inventory.setItem(29 + i, createWorld(plugin, nethers.get(i), true, netherHead));
      }

      player.openInventory(inventory);
   }

   private static ItemStack createWorld(RtpSystemPlugin plugin, Map<?, ?> map, boolean nether, String texture) {
      if (!booleanValue(map, "reachable", true)) {
         return ItemBuilder.head(
            texture, "&e".concat(value(map, "display-name", "Farmwelt")), List.of("&8<&c&l!&8> &cDiese Welt ist aktuell", "    &cnicht erreichbar!"), 1
         );
      }

      String displayName = value(map, "display-name", "Farmwelt");
      String worldName = value(map, "world", "");
      boolean reachable = booleanValue(map, "reachable", true);
      World world = Bukkit.getWorld(worldName);
      int players = world == null ? 0 : world.getPlayers().size();
      int maxPlayers = plugin.getConfig().getInt("farmworld.max-players", 25);
      String playerAmount;
      if (players == 0) {
         playerAmount = "&c0&8/&7" + maxPlayers;
      } else {
         playerAmount = "&e" + players + "&8/&7" + maxPlayers;
      }

      String worldType = nether ? "&cNether" : "&2Overworld";
      if (!reachable) {
         return ItemBuilder.head(
            texture, "&e" + displayName, List.of("&8► &fSpieler: " + playerAmount, "&8► &fWelttyp: " + worldType, "", "&cNicht erreichbar"), stack(players)
         );
      }

      double explored = plugin.getExplorationService().getPercentage(worldName);
      return ItemBuilder.head(
         texture,
         "&e" + displayName,
         List.of(
            "&8► &fSpieler: " + playerAmount,
            "&8► &fWelttyp: " + worldType,
            "",
            "&8► &eWelt erkundet zu: &b&o" + String.format(Locale.GERMANY, "%.2f", explored) + "%",
            "       " + progressBar(explored),
            "",
            "&8► &7&oKlicke hier, um in diese",
            "  &7&oFarmwelt zu gelangen."
         ),
         stack(players)
      );
   }

   public static String progressBar(double percentage) {
      int green;
      if (percentage >= 100.0) {
         green = 10;
      } else {
         green = (int)Math.floor(percentage / 10.0);
      }

      green = Math.max(0, Math.min(10, green));
      StringBuilder bar = new StringBuilder("&8[");

      for (int i = 0; i < 10; i++) {
         if (i < green) {
            bar.append("&a■");
         } else {
            bar.append("&c■");
         }
      }

      bar.append("&8]");
      return bar.toString();
   }

   public static String value(Map<?, ?> map, String key, String fallback) {
      Object object = map.get(key);
      return object == null ? fallback : String.valueOf(object);
   }

   public static boolean booleanValue(Map<?, ?> map, String key, boolean fallback) {
      Object object = map.get(key);
      return object == null ? fallback : Boolean.parseBoolean(String.valueOf(object));
   }

   private static int stack(int players) {
      return Math.max(1, Math.min(64, players));
   }

   private static String number(int number) {
      return String.format(Locale.GERMANY, "%,d", number);
   }
}
