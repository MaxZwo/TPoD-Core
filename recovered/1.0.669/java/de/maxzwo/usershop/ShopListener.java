package de.maxzwo.usershop;

import de.maxzwo.tpodcore.Shop536;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.block.Chest;
import org.bukkit.block.Sign;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.event.player.PlayerInteractEvent;

public class ShopListener implements Listener {
   private final UserShopPlugin plugin;
   private final ShopManager shopManager;
   private final OfflineEarningsManager offlineEarningsManager;

   public ShopListener(UserShopPlugin plugin, ShopManager shopManager, OfflineEarningsManager offlineEarningsManager) {
      this.plugin = plugin;
      this.shopManager = shopManager;
      this.offlineEarningsManager = offlineEarningsManager;
   }

   @EventHandler
   public void onCreate(SignChangeEvent event) {
      String firstLine = this.clean(event.getLine(0));
      if (firstLine.equalsIgnoreCase("Usershop")) {
         int amount;
         try {
            amount = Integer.parseInt(this.clean(event.getLine(1)));
         } catch (Exception ex) {
            this.action(event.getPlayer(), this.msg("usershop.messages.invalid-amount"));
            return;
         }

         double price;
         try {
            price = Shop536.price(this.clean(event.getLine(2)).replace(",", "."));
         } catch (Exception ex) {
            this.action(event.getPlayer(), this.msg("usershop.messages.invalid-price"));
            return;
         }

         if (amount < 1 || amount > 64) {
            this.action(event.getPlayer(), this.msg("usershop.messages.invalid-amount"));
         } else if (price < 0.0) {
            this.action(event.getPlayer(), this.msg("usershop.messages.negative-price"));
         } else {
            Player player = event.getPlayer();
            Bukkit.getScheduler()
               .runTask(
                  this.plugin,
                  () -> {
                     if (event.getBlock().getState() instanceof Sign sign) {
                        Chest chest = this.shopManager.getChestBelow(sign.getBlock());
                        if (chest == null) {
                           this.action(player, this.msg("usershop.messages.no-chest"));
                        } else {
                           this.shopManager.createShop(sign, player.getUniqueId(), amount, price);
                           this.action(player, this.msg("usershop.messages.created"));
                           player.sendTitle(
                              this.shopManager.colorize(this.plugin.getConfig().getString("usershop.titles.create-title")),
                              this.shopManager.colorize(this.plugin.getConfig().getString("usershop.titles.create-subtitle")),
                              10,
                              50,
                              10
                           );
                        }
                     }
                  }
               );
         }
      }
   }

   @EventHandler
   public void onInteract(PlayerInteractEvent var1) {
      Shop536.interactShop(this, var1);
   }

   private String format(String text, int amount, Material material, double price, String buyer) {
      return this.shopManager
         .colorize(
            text.replace("%amount%", String.valueOf(amount))
               .replace("%item%", this.shopManager.nice(material))
               .replace("%price%", this.shopManager.formatPrice(price))
               .replace("%buyer%", buyer)
         );
   }

   private String clean(String text) {
      return text == null ? "" : ChatColor.stripColor(text).trim();
   }

   private String msg(String path) {
      return this.shopManager.colorize(this.plugin.getConfig().getString(path, "&cFehlende Nachricht: " + path));
   }

   private void action(Player player, String text) {
      player.sendActionBar(LegacyComponentSerializer.legacyAmpersand().deserialize(text));
   }
}
