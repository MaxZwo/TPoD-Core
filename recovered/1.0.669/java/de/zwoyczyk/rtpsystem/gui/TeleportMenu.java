package de.zwoyczyk.rtpsystem.gui;

import de.zwoyczyk.rtpsystem.RtpSystemPlugin;
import de.zwoyczyk.rtpsystem.util.ItemBuilder;
import de.zwoyczyk.rtpsystem.util.TextUtil;
import java.util.List;
import java.util.Locale;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

public final class TeleportMenu {
   private TeleportMenu() {
   }

   public static void open(
      RtpSystemPlugin plugin, Player player, String displayName, String worldName, boolean nether, TeleportHolder.ReturnTarget returnTarget
   ) {
      TeleportHolder holder = new TeleportHolder(displayName, worldName, nether, returnTarget);
      Inventory inventory = Bukkit.createInventory(
         holder, 27, TextUtil.text(plugin.getConfig().getString("menus.teleport-title", " &8Wähle eine Teleportmöglichkeit..."))
      );
      inventory.setItem(0, ItemBuilder.item(Material.SPRUCE_DOOR, "&cZurück zur Übersicht", null));

      for (int slot : new int[]{1, 2, 3, 5, 6, 7}) {
         inventory.setItem(slot, ItemBuilder.pane());
      }

      String head = plugin.getConfig().getString(nether ? "heads.nether" : "heads.overworld", "");
      inventory.setItem(4, ItemBuilder.head(head, "&e" + displayName, List.of("&8► " + (nether ? "&cNether" : "&2Overworld")), 1));
      inventory.setItem(11, createFreeTeleportItem(plugin, player, worldName));
      inventory.setItem(12, ItemBuilder.pane());
      inventory.setItem(13, ItemBuilder.pane());
      inventory.setItem(14, ItemBuilder.pane());
      inventory.setItem(15, createPaidHead(plugin));
      boolean hasLast = plugin.getDataStore().getLastLocation(player.getUniqueId(), worldName) != null;
      if (hasLast) {
         inventory.setItem(
            22,
            ItemBuilder.item(
               Material.LIME_BED,
               "&aLetzte Zufallsteleport Position",
               List.of(
                  "&8► &fKlicke hier, um dich zu deiner",
                  "   &fletzten Zufallsteleport Position",
                  "   &fzu teleportieren.",
                  "",
                  "&8[&b&lⓘ&8] &7&oBei der Teleportation wird nicht",
                  "    &7&oüberprüft, ob die Position sicher ist.",
                  "    &7&oDu erhältst aber dennoch &e&o10 Sekunden",
                  "    &7&oSchadensimmunität."
               )
            )
         );
      } else {
         inventory.setItem(
            22,
            ItemBuilder.item(
               Material.GRAY_BED,
               "&c&mLetzte Zufallsteleport Position",
               List.of("&8► &fWenn du einmal einen Zufallsteleport", "   &fverwendest, kannst du immer wieder", "   &fzu dieser Position zurückkehren.")
            )
         );
      }

      player.openInventory(inventory);
   }

   private static ItemStack createFreeTeleportItem(RtpSystemPlugin plugin, Player player, String worldName) {
      long now = System.currentTimeMillis();
      long until = plugin.getDataStore().getCooldown(player.getUniqueId(), worldName);
      boolean cooldown = until > now;
      ItemStack item = ItemBuilder.head(
         plugin.getConfig().getString(cooldown ? "heads.free-rtp-cooldown" : "heads.free-rtp", ""),
         cooldown ? "&c&mGratis Zufallsteleport" : "&aGratis Zufallsteleport",
         cooldown ? cooldownLore(plugin, until - now) : normalFreeLore(plugin),
         1
      );
      ItemMeta meta = item.getItemMeta();
      meta.getPersistentDataContainer().set(new NamespacedKey(plugin, "free-cooldown-head"), PersistentDataType.BYTE, (byte)(cooldown ? 1 : 0));
      item.setItemMeta(meta);
      return item;
   }

   public static void refreshFreeTeleport(RtpSystemPlugin plugin, Player player, TeleportHolder holder, Inventory inventory) {
      ItemStack item = inventory.getItem(11);
      if (item == null) {
         inventory.setItem(11, createFreeTeleportItem(plugin, player, holder.getWorldName()));
      } else {
         long now = System.currentTimeMillis();
         long until = plugin.getDataStore().getCooldown(player.getUniqueId(), holder.getWorldName());
         boolean cooldown = until > now;
         NamespacedKey key = new NamespacedKey(plugin, "free-cooldown-head");
         ItemMeta meta = item.getItemMeta();
         Byte stored = (Byte)meta.getPersistentDataContainer().get(key, PersistentDataType.BYTE);
         boolean oldCooldown = stored != null && stored == 1;
         if (cooldown != oldCooldown) {
            inventory.setItem(11, createFreeTeleportItem(plugin, player, holder.getWorldName()));
         } else {
            if (cooldown) {
               meta.displayName(TextUtil.text("&c&mGratis Zufallsteleport"));
               meta.lore(cooldownLore(plugin, until - now).stream().map(TextUtil::text).toList());
               item.setItemMeta(meta);
            }
         }
      }
   }

   private static List<String> normalFreeLore(RtpSystemPlugin plugin) {
      int min = plugin.getConfig().getInt("rtp.free.min-radius", 3000);
      int max = plugin.getConfig().getInt("rtp.free.max-radius", 8000);
      return List.of(
         "&8▪ &a&lKOSTENLOS &8&o<&7&o5 Minuten Abklingzeit&8&o>",
         "",
         "&8▪ &fMöglicher Radius vom Spawn:",
         "&8► &e&o" + number(min) + "&8&o-&e&o" + number(max) + " Blöcke",
         "",
         "&8[&b&lⓘ&8] &7&oDer Spawn der Farmwelten liegt",
         "    &7&obei den Koordinaten &r&ex:0 &7&ound &r&ez:0&7&o."
      );
   }

   private static List<String> cooldownLore(RtpSystemPlugin plugin, long remaining) {
      int min = plugin.getConfig().getInt("rtp.free.min-radius", 3000);
      int max = plugin.getConfig().getInt("rtp.free.max-radius", 8000);
      return List.of(
         "&8▪ &cAbklingzeit: &7&o" + TextUtil.cooldownTime(remaining),
         "",
         "&8▪ &fMöglicher Radius vom Spawn:",
         "&8► &e&o" + number(min) + "&8&o-&e&o" + number(max) + " Blöcke",
         "",
         "&8[&b&lⓘ&8] &7&oDer Spawn der Farmwelten liegt",
         "    &7&obei den Koordinaten &r&ex:0 &7&ound &r&ez:0&7&o."
      );
   }

   public static ItemStack createPaidHead(RtpSystemPlugin plugin) {
      double price = plugin.getConfig().getDouble("rtp.paid.price", 1000.0);
      int min = plugin.getConfig().getInt("rtp.paid.min-radius", 6000);
      int max = plugin.getConfig().getInt("rtp.paid.max-radius", 11000);
      return ItemBuilder.head(
         plugin.getConfig().getString("heads.paid-rtp", ""),
         "&6Münzen Zufallsteleport",
         List.of(
            "&8▪ &fPreis: &e&o" + money(price) + " ⛂",
            "",
            "&8▪ &fMöglicher Radius vom Spawn:",
            "&8► &e&o" + number(min) + "&8&o-&e&o" + number(max) + " Blöcke",
            "",
            "&8[&b&lⓘ&8] &7&oDer Spawn der Farmwelten liegt",
            "    &7&obei den Koordinaten &r&ex:0 &7&ound &r&ez:0&7&o."
         ),
         1
      );
   }

   private static String number(int number) {
      return String.format(Locale.GERMANY, "%,d", number);
   }

   private static String money(double amount) {
      return String.format(Locale.GERMANY, "%,.0f", amount);
   }
}
