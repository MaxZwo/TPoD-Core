package de.maxzwo.usershop;

import de.maxzwo.tpodcore.Fixes537;
import de.maxzwo.tpodcore.Shop536;
import de.maxzwo.tpodcore.Signals536;
import java.util.List;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.block.Sign;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.profile.PlayerProfile;

public class SignalSignListener implements Listener {
   private final UserShopPlugin plugin;
   private final SignalSignManager manager;
   private final LuckPermsHelper luckPermsHelper;

   public SignalSignListener(UserShopPlugin plugin, SignalSignManager manager, LuckPermsHelper luckPermsHelper) {
      this.plugin = plugin;
      this.manager = manager;
      this.luckPermsHelper = luckPermsHelper;
   }

   @EventHandler
   public void onCreate(SignChangeEvent event) {
      if (this.plugin.getConfig().getBoolean("signalsign.enabled", true)) {
         String line0 = this.clean(event.getLine(0));
         if (line0.equalsIgnoreCase("Signal")) {
            int min = this.plugin.getConfig().getInt("signalsign.min-cooldown", 3);
            int max = this.plugin.getConfig().getInt("signalsign.max-cooldown", 500);

            int cooldown;
            try {
               cooldown = Integer.parseInt(this.clean(event.getLine(1)));
            } catch (Exception ex) {
               this.action(
                  event.getPlayer(),
                  this.msg("signalsign.messages.invalid-cooldown").replace("%min%", String.valueOf(min)).replace("%max%", String.valueOf(max))
               );
               return;
            }

            if (cooldown >= min && cooldown <= max) {
               double price = 0.0;
               String priceText = this.clean(event.getLine(2));
               if (!priceText.isEmpty()) {
                  try {
                     price = Shop536.price(priceText.replace(",", "."));
                  } catch (Exception ex) {
                     this.action(event.getPlayer(), this.msg("signalsign.messages.invalid-price"));
                     return;
                  }
               }

               int finalCooldown = cooldown;
               double finalPrice = price;
               Player player = event.getPlayer();
               Bukkit.getScheduler()
                  .runTask(
                     this.plugin,
                     () -> {
                        if (event.getBlock().getState() instanceof Sign sign) {
                           if (!this.manager.hasValidOutput(sign)) {
                              this.action(player, this.msg("signalsign.messages.no-output-block"));
                           } else {
                              this.manager.createSignalSign(sign, player.getUniqueId(), finalCooldown, finalPrice);
                              this.action(player, this.msg("signalsign.messages.created"));
                              player.sendTitle(
                                 this.manager.colorString(this.plugin.getConfig().getString("signalsign.titles.create-title")),
                                 this.manager.colorString(this.plugin.getConfig().getString("signalsign.titles.create-subtitle")),
                                 10,
                                 50,
                                 10
                              );
                           }
                        }
                     }
                  );
            } else {
               this.action(
                  event.getPlayer(),
                  this.msg("signalsign.messages.invalid-cooldown").replace("%min%", String.valueOf(min)).replace("%max%", String.valueOf(max))
               );
            }
         }
      }
   }

   @EventHandler
   public void onInteract(PlayerInteractEvent var1) {
      Signals536.interact(this, var1);
   }

   public void onInventoryClick(InventoryClickEvent var1) {
   }

   private void openInfoGui(Player player, Sign sign) {
      Inventory inv = Bukkit.createInventory(null, 9, this.manager.colorString(this.plugin.getConfig().getString("signalsign.gui.title")));
      ItemStack orange = this.namedItem(Material.ORANGE_STAINED_GLASS_PANE, " ");

      for (int i = 0; i < inv.getSize(); i++) {
         inv.setItem(i, orange);
      }

      ItemStack info = new ItemStack(Material.REDSTONE);
      ItemMeta infoMeta = info.getItemMeta();
      infoMeta.setDisplayName(this.manager.colorString(this.plugin.getConfig().getString("signalsign.gui.info-name")));
      infoMeta.setLore(
         List.of(
            this.manager.colorString("&8► &fAbklingzeit: &c&o" + this.manager.getCooldown(sign) + " Sekunden"),
            this.manager.colorString("&8► &fPreis pro Nutzung: &e" + this.manager.format(this.manager.getPrice(sign)) + " ⛂")
         )
      );
      info.setItemMeta(infoMeta);
      inv.setItem(3, info);
      inv.setItem(5, this.createOwnerHead(sign));
      SignalGuiSession.put(player.getUniqueId(), sign);
      player.openInventory(inv);
   }

   private void openConfirmGui(Player player, Sign sign) {
      Inventory inv = Bukkit.createInventory(null, 9, this.manager.colorString(this.plugin.getConfig().getString("signalsign.gui.confirm-title")));
      ItemStack orange = this.namedItem(Material.ORANGE_STAINED_GLASS_PANE, " ");

      for (int i = 0; i < inv.getSize(); i++) {
         inv.setItem(i, orange);
      }

      inv.setItem(4, this.createOwnerHead(sign));
      ItemStack cancel = this.namedItem(Material.RED_CONCRETE, this.manager.colorString(this.plugin.getConfig().getString("signalsign.gui.confirm-cancel")));
      ItemStack accept = this.namedItem(Material.GREEN_CONCRETE, this.manager.colorString(this.plugin.getConfig().getString("signalsign.gui.confirm-accept")));
      inv.setItem(2, cancel);
      inv.setItem(6, accept);
      SignalGuiSession.put(player.getUniqueId(), sign);
      player.openInventory(inv);
   }

   private ItemStack createOwnerHead(Sign sign) {
      ItemStack ownerHead = new ItemStack(Material.PLAYER_HEAD);
      SkullMeta skullMeta = (SkullMeta)ownerHead.getItemMeta();
      UUID ownerUuid = this.manager.getOwner(sign);
      String ownerDisplay = "&7Unbekannt";
      if (ownerUuid != null) {
         OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(ownerUuid);
         ownerDisplay = this.luckPermsHelper.getDisplayName(ownerUuid);

         try {
            PlayerProfile profile = Bukkit.createProfile(ownerUuid, offlinePlayer.getName());
            skullMeta.setOwnerProfile(profile);
         } catch (Exception ignored) {
            skullMeta.setOwningPlayer(offlinePlayer);
         }
      }

      skullMeta.setDisplayName(this.manager.colorString(this.plugin.getConfig().getString("signalsign.gui.owner-name")));
      skullMeta.setLore(
         List.of(this.manager.colorString(this.plugin.getConfig().getString("signalsign.gui.owner-lore", "&8► %owner%").replace("%owner%", ownerDisplay)))
      );
      ownerHead.setItemMeta(skullMeta);
      return ownerHead;
   }

   private ItemStack namedItem(Material material, String name) {
      ItemStack item = new ItemStack(material);
      ItemMeta meta = item.getItemMeta();
      meta.setDisplayName(name);
      item.setItemMeta(meta);
      return item;
   }

   private String clean(String text) {
      return text == null ? "" : ChatColor.stripColor(text).trim();
   }

   private String msg(String path) {
      return this.manager.colorString(this.plugin.getConfig().getString(path, "&cFehlende Nachricht: " + path));
   }

   private void action(Player var1, String var2) {
      Fixes537.created(var1, var2);
   }
}
