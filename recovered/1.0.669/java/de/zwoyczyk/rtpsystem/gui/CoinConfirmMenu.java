package de.zwoyczyk.rtpsystem.gui;

import de.zwoyczyk.rtpsystem.RtpSystemPlugin;
import de.zwoyczyk.rtpsystem.util.ItemBuilder;
import de.zwoyczyk.rtpsystem.util.TextUtil;
import java.util.List;
import java.util.Locale;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;

public final class CoinConfirmMenu {
   private CoinConfirmMenu() {
   }

   public static void open(
      RtpSystemPlugin plugin, Player player, String displayName, String worldName, boolean nether, TeleportHolder.ReturnTarget returnTarget
   ) {
      Inventory inventory = Bukkit.createInventory(
         new CoinConfirmHolder(displayName, worldName, nether, returnTarget),
         InventoryType.HOPPER,
         TextUtil.text(plugin.getConfig().getString("menus.coins-confirm-title", "   &8Münzen Teleport benutzen?"))
      );
      inventory.setItem(0, ItemBuilder.item(Material.RED_DYE, "&cKauf abbrechen", List.of("&8► &fKlicke, um den Kauf", "  &fabzubrechen.")));
      inventory.setItem(2, TeleportMenu.createPaidHead(plugin));
      double price = plugin.getConfig().getDouble("rtp.paid.price", 1000.0);
      inventory.setItem(4, ItemBuilder.item(Material.LIME_DYE, "&aMünzen Zufallsteleport kaufen", List.of("&8► &fPreis: &e&o" + money(price) + " ⛂")));
      player.openInventory(inventory);
   }

   private static String money(double amount) {
      return String.format(Locale.GERMANY, "%,.0f", amount);
   }
}
