package de.maxzwo.tpodcore;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerCommandSendEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

public final class AuctionModule implements Listener, CommandExecutor, TabCompleter {
   private static final String HEAD_ALL = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOGQ1ZTljNDY5ZDUzY2ZiYjE2ZjlmNmVmY2FhYzY5ZmI3YWZjYjdiODcxMzU5MzdhODIwOThkMzRhZDEwNjliYSJ9fX0=";
   private static final String HEAD_OWN = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvN2I0YzZhNWUxY2MzYTNjYjE5NmVkZmUzMTJmZTU1YTJjMDg2MGUyZGU4YTY4OTZlYTYwOWQ5YjQ5OGM3YzUwMiJ9fX0=";
   private static final String HEAD_HISTORY = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZTViZTIyYjVkNGE4NzVkNzdkZjNmNzcxMGZmNDU3OGVmMjc5MzlhOTY4NGNiZGIzZDMxZDk3M2YxNjY4NDkifX19";
   private static final String HEAD_INFO = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMzMyNzAwOWNkNDcxODg0MTE1MjAzODYwYzFkYWY2ZDgyNWMwODQ1ZjhhNTI4YzZlZjZiZDI0ZWI4NmI0YjM4YiJ9fX0=";
   private final JavaPlugin plugin;
   private final Map<UUID, Inventory> activeInventory = new HashMap<>();
   private final Map<UUID, String> activeMenu = new HashMap<>();
   private final Map<UUID, String> activeState = new HashMap<>();
   private final Map<UUID, Integer> sortMode = new HashMap<>();
   private final Map<UUID, Long> pendingPrice = new HashMap<>();
   private final Map<UUID, Integer> boughtSlots = new HashMap<>();
   private final Map<UUID, AuctionModule.TpRequest> tpRequests = new HashMap<>();

   private AuctionModule(JavaPlugin var1) {
      this.plugin = var1;
   }

   public static void start(JavaPlugin var0) {
      AuctionModule var1 = new AuctionModule(var0);
      PluginCommand var2 = var0.getCommand("auction");
      if (var2 != null) {
         var2.setExecutor(var1);
         var2.setTabCompleter(var1);
      }

      var0.getServer().getPluginManager().registerEvents(var1, var0);
   }

   public boolean onCommand(CommandSender var1, Command var2, String var3, String[] var4) {
      String var5 = var2.getName().toLowerCase(Locale.ROOT);
      if (var5.equals("tpa") || var5.equals("tpahere") || var5.equals("tpaccept") || var5.equals("tpdeny")) {
         return this.handleTpa(var1, var5, var4);
      }

      if (!var5.equals("auction")) {
         return false;
      }

      if (var1 instanceof Player var6) {
         if (var4.length == 0) {
            this.openMain(var6);
            return true;
         }

         if (var4[0].equalsIgnoreCase("create")) {
            if (var4.length < 2) {
               var6.sendMessage(FriendChat482.string(var6, c(this.cfg("auction.menus.on-command.text-02", "&cBenutze: &7/auction create <Preis>"))));
               return true;
            } else {
               long var7 = parsePrice(var4[1]);
               if (var7 <= 0L) {
                  var6.sendMessage(FriendChat482.string(var6, c(this.cfg("auction.menus.on-command.text-03", "&cBitte gib einen gültigen Preis an."))));
                  return true;
               } else {
                  this.pendingPrice.put(var6.getUniqueId(), var7);
                  this.openDuration(var6, var7);
                  return true;
               }
            }
         } else if (var4[0].equalsIgnoreCase("search")) {
            this.openSearch(var6, var4.length >= 2 ? join(var4, 1) : "");
            return true;
         } else {
            this.openMain(var6);
            return true;
         }
      } else {
         var1.sendMessage(FriendChat482.string(var1, c(this.cfg("auction.menus.on-command.text-01", "&cNur für Spieler!"))));
         return true;
      }
   }

   public List<String> onTabComplete(CommandSender var1, Command var2, String var3, String[] var4) {
      String var5 = var2.getName().toLowerCase(Locale.ROOT);
      if (var5.equals("tpa") || var5.equals("tpahere")) {
         return var4.length == 1 ? onlineNames(var4[0]) : Collections.emptyList();
      } else if (!var5.equals("auction")) {
         return Collections.emptyList();
      } else {
         return var4.length == 1 ? match(var4[0], List.of("create", "search")) : Collections.emptyList();
      }
   }

   private boolean handleTpa(CommandSender var1, String var2, String[] var3) {
      if (var1 instanceof Player var4) {
         if (!var2.equals("tpaccept") && !var2.equals("tpdeny")) {
            if (var3.length != 1) {
               var4.sendMessage(FriendChat482.string(var4, c("&cBenutze: &7/" + var2 + " <Spieler>")));
               return true;
            }

            Player var7 = Bukkit.getPlayerExact(var3[0]);
            if (var7 == null) {
               var4.sendMessage(FriendChat482.string(var4, c("&cDieser Spieler ist nicht online!")));
               return true;
            }

            if (var7.getUniqueId().equals(var4.getUniqueId())) {
               var4.sendMessage(FriendChat482.string(var4, c("&cDu kannst dir selbst keine Teleport-Anfrage senden!")));
               return true;
            }

            boolean var8 = var2.equals("tpahere");
            this.tpRequests.put(var7.getUniqueId(), new AuctionModule.TpRequest(var4.getName(), var8));
            var4.sendMessage(FriendChat482.string(var4, c("&8<&e&lTPA&8> &7Anfrage an &f" + var7.getName() + " &7gesendet.")));
            if (var8) {
               var7.sendMessage(FriendChat482.string(var7, c("&8<&e&lTPA&8> &f" + var4.getName() + " &7möchte, dass du dich zu ihm teleportierst.")));
            } else {
               var7.sendMessage(FriendChat482.string(var7, c("&8<&e&lTPA&8> &f" + var4.getName() + " &7möchte sich zu dir teleportieren.")));
            }

            var7.sendMessage(FriendChat482.string(var7, c("&8» &a/tpaccept &8| &c/tpdeny")));
            return true;
         } else {
            AuctionModule.TpRequest var5 = this.tpRequests.get(var4.getUniqueId());
            if (var5 != null && System.currentTimeMillis() - var5.created <= 60000L) {
               Player var6 = Bukkit.getPlayerExact(var5.requesterName);
               if (var6 == null) {
                  this.tpRequests.remove(var4.getUniqueId());
                  var4.sendMessage(FriendChat482.string(var4, c("&cDer Spieler ist nicht mehr online.")));
                  return true;
               } else if (var2.equals("tpdeny")) {
                  this.tpRequests.remove(var4.getUniqueId());
                  var4.sendMessage(FriendChat482.string(var4, c("&cDu hast die Teleport-Anfrage abgelehnt.")));
                  var6.sendMessage(FriendChat482.string(var6, c("&c" + var4.getName() + " hat deine Teleport-Anfrage abgelehnt.")));
                  return true;
               } else {
                  this.tpRequests.remove(var4.getUniqueId());
                  var4.sendMessage(FriendChat482.string(var4, c("&aTeleport-Anfrage angenommen. &7Teleport in &e3 Sekunden&7...")));
                  var6.sendMessage(
                     FriendChat482.string(var6, c("&a" + var4.getName() + " hat deine Teleport-Anfrage angenommen. &7Teleport in &e3 Sekunden&7..."))
                  );
                  Bukkit.getScheduler().runTaskLater(this.plugin, () -> {
                     if (var5.here) {
                        var4.teleport(var6.getLocation());
                     } else {
                        var6.teleport(var4.getLocation());
                     }
                  }, 60L);
                  return true;
               }
            } else {
               this.tpRequests.remove(var4.getUniqueId());
               var4.sendMessage(FriendChat482.string(var4, c("&cEs wurde keine aktive Teleport-Anfrage gefunden.")));
               return true;
            }
         }
      } else {
         var1.sendMessage(FriendChat482.string(var1, c("&cNur für Spieler!")));
         return true;
      }
   }

   private Inventory menu(int var1, String var2) {
      return Bukkit.createInventory(null, var1 * 9, c(var2));
   }

   private void show(Player var1, String var2, String var3, Inventory var4) {
      this.activeInventory.put(var1.getUniqueId(), var4);
      this.activeMenu.put(var1.getUniqueId(), var2);
      if (var3 != null) {
         this.activeState.put(var1.getUniqueId(), var3);
      }

      var1.openInventory(var4);
   }

   private void openMain(Player var1) {
      int var2 = this.rankSlots(var1);
      int var3 = this.boughtSlots.getOrDefault(var1.getUniqueId(), 0);
      int var4 = var2 + var3;
      long var5 = this.slotPrice(var3);
      Inventory var7 = this.menu(3, this.cfg("auction.menus.open-main.text-01", "&6&l           Auktionen"));
      var7.setItem(
         2,
         head(
            this.cfg(
               "auction.menus.open-main.head-values.all-auctions",
               "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOGQ1ZTljNDY5ZDUzY2ZiYjE2ZjlmNmVmY2FhYzY5ZmI3YWZjYjdiODcxMzU5MzdhODIwOThkMzRhZDEwNjliYSJ9fX0="
            ),
            this.cfg("auction.menus.open-main.text-02", "&eAlle Auktionen &8<&70 Auktionen&8>"),
            this.cfg("auction.menus.open-main.text-03", "&8► &fHier siehst du alle Auktionen"),
            this.cfg("auction.menus.open-main.text-04", "   &fdes gesamten Servers.")
         )
      );
      var7.setItem(
         4,
         head(
            this.cfg(
               "auction.menus.open-main.head-values.own-auctions",
               "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvN2I0YzZhNWUxY2MzYTNjYjE5NmVkZmUzMTJmZTU1YTJjMDg2MGUyZGU4YTY4OTZlYTYwOWQ5YjQ5OGM3YzUwMiJ9fX0="
            ),
            this.cfg("auction.menus.open-main.text-05", "&eEigene Auktionen &8<&70 Auktionen&8>"),
            this.cfg("auction.menus.open-main.text-06", "&8► &fHier siehst du deine eigenen"),
            this.cfg("auction.menus.open-main.text-07", "   &fAuktionen und Erträge."),
            "",
            this.cfg("auction.menus.open-main.text-08", "&8[&b&lℹ&8] &7&oVerkaufte Auktionen kannst du"),
            this.cfg("auction.menus.open-main.text-09", "   &7&ohier abholen.")
         )
      );
      var7.setItem(
         6,
         head(
            this.cfg(
               "auction.menus.open-main.head-values.history",
               "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZTViZTIyYjVkNGE4NzVkNzdkZjNmNzcxMGZmNDU3OGVmMjc5MzlhOTY4NGNiZGIzZDMxZDk3M2YxNjY4NDkifX19"
            ),
            this.cfg("auction.menus.open-main.text-10", "&eAuktions Historie &8<&70 Auktionen&8>"),
            this.cfg("auction.menus.open-main.text-11", "&8► &fHier siehst du deine letzten"),
            this.cfg("auction.menus.open-main.text-12", "   &fgekauften und verkauften Auktionen.")
         )
      );
      fill(var7, 9, 17, Material.ORANGE_STAINED_GLASS_PANE, " ");
      var7.setItem(
         21,
         item(
            Material.PAPER,
            this.cfg("auction.menus.open-main.text-13", "&aAuktion erstellen"),
            this.cfg("auction.menus.open-main.text-14", "&8[&b&lℹ&8] &7&oDu kannst eine Auktion mit"),
            this.cfg("auction.menus.open-main.text-15", "   &e&o/auction create &7'&e&o(Preis)&7'"),
            this.cfg("auction.menus.open-main.text-16", "   &7&oerstellen."),
            "",
            this.cfg("auction.menus.open-main.text-17", "&8[&b&lℹ&8] &7&oDas Item, welches du anbieten"),
            this.cfg("auction.menus.open-main.text-18", "   &7&omöchtest, muss dabei in deiner"),
            this.cfg("auction.menus.open-main.text-19", "   &7&oHaupthand liegen.")
         )
      );
      var7.setItem(
         22,
         head(
            this.cfg(
               "auction.menus.open-main.head-values.slot-info",
               "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMzMyNzAwOWNkNDcxODg0MTE1MjAzODYwYzFkYWY2ZDgyNWMwODQ1ZjhhNTI4YzZlZjZiZDI0ZWI4NmI0YjM4YiJ9fX0="
            ),
            this.cfg("auction.menus.open-main.text-20", "&eAuktions Anzahl Information"),
            this.cfg("auction.menus.open-main.text-21", "&8► &fHier siehst du, wie sich deine"),
            this.cfg("auction.menus.open-main.text-22", "   &fAuktions-Slots zusammensetzen."),
            this.cfg("auction.menus.open-main.text-23", "&8► ") + this.rankColor(var1) + this.cfg("auction.menus.open-main.text-24", "Rang: &7") + var2,
            this.cfg("auction.menus.open-main.text-25", "&8► &eMünzen: &7") + var3,
            this.cfg("auction.menus.open-main.text-26", "&8► &6Quest: &70"),
            this.cfg("auction.menus.open-main.text-27", "&8► &7") + var4 + this.cfg("auction.menus.open-main.text-28", "  &fAuktions-Slots insgesamt.")
         )
      );
      var7.setItem(
         23,
         item(
            Material.BEACON,
            this.cfg("auction.menus.open-main.text-29", "&eWeiteren Auktions-Slot kaufen"),
            this.cfg("auction.menus.open-main.text-30", "&8► &fKlicke hier, um einen weiteren"),
            this.cfg("auction.menus.open-main.text-31", "   &fAuktions-Slot zu kaufen."),
            "",
            this.cfg("auction.menus.open-main.text-32", "&8► &fDanach kannst du &7")
               + (var4 + 1)
               + this.cfg("auction.menus.open-main.text-33", "  &fAuktionen erstellen."),
            this.cfg("auction.menus.open-main.text-34", "&8► &fPreis: &e") + fmt(var5) + this.cfg("auction.menus.open-main.text-35", " ⛂")
         )
      );
      this.show(var1, "main", "", var7);
   }

   private void openSlotPurchase(Player var1) {
      int var2 = this.rankSlots(var1) + this.boughtSlots.getOrDefault(var1.getUniqueId(), 0) + 1;
      long var3 = this.slotPrice(var2 - this.rankSlots(var1) - 1);
      Inventory var5 = Bukkit.createInventory(
         null, InventoryType.HOPPER, c(this.cfg("auction.menus.open-slot-purchase.text-01", "&8Weiteren Auktions-Slot kaufen?"))
      );
      var5.setItem(0, item(Material.RED_DYE, this.cfg("auction.menus.open-slot-purchase.text-02", "&cKauf abbrechen")));
      var5.setItem(
         2,
         item(
            Material.BEACON,
            this.cfg("auction.menus.open-slot-purchase.text-04", "&bEin weiterer Auktions-Slot"),
            this.cfg("auction.menus.open-slot-purchase.text-05", "&8► &fDu kannst danach insgesamt"),
            "&8► &fDanach insgesamt: &b" + var2 + " Auktionen"
         )
      );
      var5.setItem(
         4, item(Material.LIME_DYE, this.cfg("auction.menus.open-slot-purchase.text-06", "&aAuktions-Slot kaufen"), "&8► &fPreis: &e&o" + fmt(var3) + " ⛂")
      );
      this.show(var1, "slotbuy", null, var5);
   }

   private void buySlot(Player var1) {
      int var2 = this.rankSlots(var1) + this.boughtSlots.getOrDefault(var1.getUniqueId(), 0) + 1;
      long var3 = this.slotPrice(var2 - this.rankSlots(var1) - 1);
      boolean var5 = true;
      if (this.plugin instanceof TPoDCore var6) {
         try {
            var5 = var6.economy().withdraw(var1.getUniqueId(), var1.getName(), "muenzen", var3);
         } catch (Throwable var8) {
            var5 = true;
         }
      }

      if (!var5) {
         var1.sendMessage(FriendChat482.string(var1, c(this.cfg("auction.menus.buy-slot.text-01", "&cDu hast nicht genügend Münzen."))));
      } else {
         this.boughtSlots.merge(var1.getUniqueId(), 1, Integer::sum);
         var1.sendMessage(FriendChat482.string(var1, c(this.cfg("auction.menus.buy-slot.text-02", "&aDu hast einen weiteren Auktions-Slot gekauft."))));
         this.openMain(var1);
      }
   }

   private long slotPrice(int var1) {
      return 20000L + Math.max(0, var1) * 10000L;
   }

   private void openAll(Player var1, String var2) {
      String var3 = var2 == null ? "Unsortiert" : var2;
      Inventory var4 = this.menu(6, "&6Auktionen &8| " + this.categoryColor(var3) + var3 + " &8<&61/1&8>");
      var4.setItem(
         0,
         item(
            Material.SPRUCE_DOOR,
            this.cfg("auction.menus.open-all.text-01", "&cZurück zur Übersicht"),
            this.cfg("auction.menus.open-all.text-02", "&8► &fKlicke, um zur Übersicht zurückzukehren.")
         )
      );
      var4.setItem(
         1,
         this.categoryItem(
            Material.BRICKS,
            this.cfg("auction.menus.open-all.text-03", "Blöcke"),
            var3,
            this.cfg("auction.menus.open-all.text-04", "&falle Items, die ein"),
            this.cfg("auction.menus.open-all.text-05", "&fBlock sind.")
         )
      );
      var4.setItem(
         2,
         this.categoryItem(
            Material.COOKED_BEEF,
            this.cfg("auction.menus.open-all.text-06", "Essen"),
            var3,
            this.cfg("auction.menus.open-all.text-07", "&falle Items, die essbar"),
            this.cfg("auction.menus.open-all.text-08", "&fsind.")
         )
      );
      var4.setItem(
         3,
         this.categoryItem(
            Material.DIAMOND_SWORD,
            this.cfg("auction.menus.open-all.text-09", "Rüstung"),
            var3,
            this.cfg("auction.menus.open-all.text-10", "&fWerkzeuge oder Rüstung"),
            this.cfg("auction.menus.open-all.text-11", "&fenthalten.")
         )
      );
      var4.setItem(
         4,
         this.categoryItem(
            Material.CRAFTING_TABLE,
            this.cfg("auction.menus.open-all.text-12", "Möbel"),
            var3,
            this.cfg("auction.menus.open-all.text-13", "&falle Möbel und"),
            this.cfg("auction.menus.open-all.text-14", "&fDekorationen.")
         )
      );
      var4.setItem(
         5,
         this.categoryItem(
            Material.BOOK,
            this.cfg("auction.menus.open-all.text-15", "Bücher"),
            var3,
            this.cfg("auction.menus.open-all.text-16", "&fverzauberte und normale"),
            this.cfg("auction.menus.open-all.text-17", "&fBücher.")
         )
      );
      var4.setItem(
         6,
         this.categoryItem(
            Material.BUNDLE,
            this.cfg("auction.menus.open-all.text-18", "Sonstiges"),
            var3,
            this.cfg("auction.menus.open-all.text-19", "&falle übrigen"),
            this.cfg("auction.menus.open-all.text-20", "&fItems.")
         )
      );
      var4.setItem(
         7,
         this.categoryItem(
            Material.BEACON,
            this.cfg("auction.menus.open-all.text-21", "Besonderes"),
            var3,
            this.cfg("auction.menus.open-all.text-22", "&fbesondere und seltene"),
            this.cfg("auction.menus.open-all.text-23", "&fItems.")
         )
      );
      var4.setItem(
         8,
         this.categoryItem(
            Material.PLAYER_HEAD,
            this.cfg("auction.menus.open-all.text-24", "Köpfe"),
            var3,
            this.cfg("auction.menus.open-all.text-25", "&fSpielerköpfe und"),
            this.cfg("auction.menus.open-all.text-26", "&fDekoköpfe.")
         )
      );
      fill(var4, 9, 17, Material.ORANGE_STAINED_GLASS_PANE, " ");
      var4.setItem(
         31,
         item(
            Material.BARRIER,
            this.cfg("auction.menus.open-all.text-27", "&cKeine Auktionen gefunden."),
            this.cfg("auction.menus.open-all.text-28", "&8► &fIn dieser Kategorie sind aktuell"),
            this.cfg("auction.menus.open-all.text-29", "  &fkeine Auktionen vorhanden.")
         )
      );
      var4.setItem(45, item(Material.ARROW, this.cfg("auction.menus.open-all.text-30", "&eZurück zur 1. Seite")));
      var4.setItem(
         48,
         item(
            Material.OAK_SIGN,
            this.cfg("auction.menus.open-all.text-31", "&eNach Auktionen durchsuchen"),
            this.cfg("auction.menus.open-all.text-32", "&8► &fKlicke hier, um nach Auktionen"),
            this.cfg("auction.menus.open-all.text-33", "  &fdurch ihren Namen oder die"),
            this.cfg("auction.menus.open-all.text-34", "  &fVerzauberung zu suchen."),
            "",
            this.cfg("auction.menus.open-all.text-35", "&8[&b&lℹ&8] &7&oFarbcodes werden bei der"),
            this.cfg("auction.menus.open-all.text-36", "  &7&oSuche ignoriert.")
         )
      );
      var4.setItem(50, this.sortItem(var1));
      var4.setItem(
         53,
         item(
            Material.ARROW,
            this.cfg("auction.menus.open-all.text-37", "&eZur 2. Seite"),
            this.cfg("auction.menus.open-all.text-38", "&8► &fEs gibt nur &eeine Seite&f.")
         )
      );
      this.show(var1, "all", var3, var4);
   }

   private ItemStack categoryItem(Material var1, String var2, String var3, String var4, String var5) {
      boolean var6 = var2.equalsIgnoreCase(var3);
      ArrayList var7 = new ArrayList();
      var7.add(this.cfg("auction.menus.category-item.text-01", "&8► &fIn dieser Kategorie sind"));
      var7.add(" " + var4);
      var7.add(" " + var5);
      var7.add("");
      var7.add(
         var6
            ? this.cfg("auction.menus.category-item.text-02", "&8► &b&oIm Moment ausgewählt!")
            : this.cfg("auction.menus.category-item.text-03", "&8► &7&oKlicke, um die Items dieser")
      );
      if (!var6) {
         var7.add(this.cfg("auction.menus.category-item.text-04", "  &7&oKategorie aufzulisten."));
      }

      return itemList(
         var1,
         (var6 ? this.cfg("auction.menus.category-item.text-05", "&b") : this.cfg("auction.menus.category-item.text-06", "&e")) + var2 + " &8<&e0 Auktionen&8>",
         var7
      );
   }

   private ItemStack sortItem(Player var1) {
      int var2 = this.sortMode.getOrDefault(var1.getUniqueId(), 0);
      return item(
         Material.ANVIL,
         this.cfg("auction.menus.sort-item.text-01", "&eSortiere Auktionen nach.."),
         var2 == 0 ? this.cfg("auction.menus.sort-item.text-02", "&b► &bErstelldatum") : this.cfg("auction.menus.sort-item.text-03", "&8► &7Erstelldatum"),
         var2 == 1 ? this.cfg("auction.menus.sort-item.text-04", "&b► &bAblaufdatum") : this.cfg("auction.menus.sort-item.text-05", "&8► &7Ablaufdatum"),
         var2 == 2 ? this.cfg("auction.menus.sort-item.text-06", "&b► &bHöchster Preis") : this.cfg("auction.menus.sort-item.text-07", "&8► &7Höchster Preis"),
         var2 == 3
            ? this.cfg("auction.menus.sort-item.text-08", "&b► &bNiedrigster Preis")
            : this.cfg("auction.menus.sort-item.text-09", "&8► &7Niedrigster Preis")
      );
   }

   private void openOwn(Player var1, String var2) {
      if (var2 == null) {
         var2 = "Aktiv";
      }
      String var3 = switch (var2) {
         case "Aktiv" -> this.cfg("auction.menus.open-own.text-01", "&b");
         case "Verfallen" -> this.cfg("auction.menus.open-own.text-02", "&e");
         case "Verkauft" -> this.cfg("auction.menus.open-own.text-03", "&a");
         default -> this.cfg("auction.menus.open-own.text-04", "&c");
      };
      Inventory var10 = this.menu(6, "&6Auktionen &8| Eigene [&r" + var3 + var2 + "&7]");
      var10.setItem(
         0,
         item(
            Material.SPRUCE_DOOR,
            this.cfg("auction.menus.open-own.text-05", "&cZurück zur Übersicht"),
            this.cfg("auction.menus.open-own.text-06", "&8► &fKlicke, um zur Übersicht zurückzukehren.")
         )
      );
      byte var11 = 0;
      ItemStack var6 = item(
         Material.BEACON,
         "&bAktive Auktionen &8<&e" + var11 + "&8>",
         this.cfg("auction.menus.open-own.text-07", "&8► &fHier sind alle deine Auktionen,"),
         this.cfg("auction.menus.open-own.text-08", "  &fdie im Moment noch laufen."),
         "",
         var2.equals("Aktiv")
            ? this.cfg("auction.menus.open-own.text-09", "&8► &b&oIm Moment ausgewählt!")
            : this.cfg("auction.menus.open-own.text-10", "&8► &7&oKlicke, um die Items dieser"),
         var2.equals("Aktiv") ? "" : this.cfg("auction.menus.open-own.text-11", "  &7&oKategorie aufzulisten.")
      );
      var6.setAmount(Math.max(1, Math.min(64, var11)));
      if (var2.equalsIgnoreCase("Aktiv")) {
         var6 = glow(var6);
      }

      var10.setItem(2, var6);
      var10.setItem(
         3,
         this.ownTab(
            Material.BROWN_TERRACOTTA,
            this.cfg("auction.menus.open-own.text-12", "Verfallene Auktionen"),
            "Verfallen",
            var2,
            this.cfg("auction.menus.open-own.text-13", "Hier sind alle deine Auktionen,"),
            this.cfg("auction.menus.open-own.text-14", "die abgelaufen sind.")
         )
      );
      var10.setItem(
         5,
         this.ownTab(
            Material.GRAY_TERRACOTTA,
            this.cfg("auction.menus.open-own.text-15", "Verkaufte Auktionen"),
            "Verkauft",
            var2,
            this.cfg("auction.menus.open-own.text-16", "Hier sind alle deine Auktionen,"),
            this.cfg("auction.menus.open-own.text-17", "die gekauft wurden.")
         )
      );
      var10.setItem(
         6,
         this.ownTab(
            Material.PURPLE_TERRACOTTA,
            this.cfg("auction.menus.open-own.text-18", "Gelöschte Auktionen"),
            "Gelöscht",
            var2,
            this.cfg("auction.menus.open-own.text-19", "Hier sind alle deine Auktionen,"),
            this.cfg("auction.menus.open-own.text-20", "die von Teamlern gelöscht wurden.")
         )
      );

      Material var7 = switch (var2) {
         case "Aktiv" -> Material.LIGHT_BLUE_STAINED_GLASS_PANE;
         case "Verfallen" -> Material.YELLOW_STAINED_GLASS_PANE;
         case "Verkauft" -> Material.LIME_STAINED_GLASS_PANE;
         default -> Material.RED_STAINED_GLASS_PANE;
      };
      fill(var10, 9, 17, var7, " ");
      var10.setItem(
         31,
         item(
            Material.BARRIER,
            this.cfg("auction.menus.open-own.text-21", "&cKeine Auktion gefunden."),
            this.cfg("auction.menus.open-own.text-22", "&8► &fHier sind aktuell keine Auktionen"),
            this.cfg("auction.menus.open-own.text-23", "  &fin dieser Kategorie vorhanden.")
         )
      );
      this.show(var1, "own", var2, var10);
   }

   private ItemStack ownTab(Material var1, String var2, String var3, String var4, String var5, String var6) {
      boolean var7 = var3.equalsIgnoreCase(var4);
      ArrayList var8 = new ArrayList();
      var8.add("&8► &f" + var5);
      var8.add(" &f" + var6);
      var8.add("");
      if (var7) {
         var8.add(this.cfg("auction.menus.own-tab.text-01", "&8► &b&oIm Moment ausgewählt!"));
      } else {
         var8.add(this.cfg("auction.menus.own-tab.text-02", "&8► &7&oKlicke, um die Items dieser"));
         var8.add(this.cfg("auction.menus.own-tab.text-03", "  &7&oKategorie aufzulisten."));
      }

      String var9 = var3.equals("Gelöscht")
         ? this.cfg("auction.menus.own-tab.text-04", "&c")
         : (
            var3.equals("Verkauft")
               ? this.cfg("auction.menus.own-tab.text-05", "&a")
               : (var3.equals("Verfallen") ? this.cfg("auction.menus.own-tab.text-06", "&e") : this.cfg("auction.menus.own-tab.text-07", "&b"))
         );
      ItemStack var10 = itemList(var1, var9 + var2 + " &8<&c0&8>", var8);
      if (var7) {
         var10 = glow(var10);
      }

      return var10;
   }

   private void openHistory(Player var1) {
      Inventory var2 = this.menu(5, this.cfg("auction.menus.open-history.text-01", "&6Auktionen &8| Historie &8<&61/1&8>"));
      var2.setItem(
         0,
         item(
            Material.SPRUCE_DOOR,
            this.cfg("auction.menus.open-history.text-02", "&cZurück zur Übersicht"),
            this.cfg("auction.menus.open-history.text-03", "&8► &fKlicke, um zur Übersicht zurückzukehren.")
         )
      );
      fill(var2, 9, 17, Material.ORANGE_STAINED_GLASS_PANE, " ");
      var2.setItem(
         4,
         head(
            this.cfg(
               "auction.menus.open-history.head-values.history",
               "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYmFkYzA0OGE3Y2U3OGY3ZGFkNzJhMDdkYTI3ZDg1YzA5MTY4ODFlNTUyMmVlZWQxZTNkYWYyMTdhMzhjMWEifX19"
            ),
            this.cfg("auction.menus.open-history.text-04", "&eAuktionshistorie"),
            this.cfg("auction.menus.open-history.text-05", "&8► &fHier siehst du deine letzten"),
            this.cfg("auction.menus.open-history.text-06", "  &fverkauften oder gekauften"),
            this.cfg("auction.menus.open-history.text-07", "  &fAuktionen."),
            "",
            this.cfg("auction.menus.open-history.text-08", "&8[&b&lℹ&8] &7&oIn deiner Historie werden maximal"),
            this.cfg("auction.menus.open-history.text-09", "  &7&odie letzten 27 verkauften oder"),
            this.cfg("auction.menus.open-history.text-10", "  &7&ogekauften Auktionen angezeigt.")
         )
      );
      var2.setItem(
         31,
         item(
            Material.BARRIER,
            this.cfg("auction.menus.open-history.text-11", "&cKeine Auktion gefunden."),
            this.cfg("auction.menus.open-history.text-12", "&8► &fDeine Historie ist aktuell leer.")
         )
      );
      this.show(var1, "history", null, var2);
   }

   void openSearch(Player var1, String var2) {
      Inventory var3 = this.menu(3, this.cfg("auction.menus.open-search.text-01", "&6Auktionssuche"));
      fill(var3, 9, 17, Material.ORANGE_STAINED_GLASS_PANE, " ");
      var3.setItem(
         4,
         item(
            Material.OAK_SIGN,
            this.cfg("auction.menus.open-search.text-02", "&eAngegebener Suchparameter"),
            "&8► &f" + (var2 != null && !var2.isBlank() ? var2 : this.cfg("auction.menus.open-search.text-03", "Keiner")),
            "",
            this.cfg("auction.menus.open-search.text-04", "&8[&b&lℹ&8] &7&oFarbcodes werden bei der"),
            this.cfg("auction.menus.open-search.text-05", "  &7&oSuche ignoriert.")
         )
      );
      var3.setItem(
         13,
         item(
            Material.BARRIER,
            this.cfg("auction.menus.open-search.text-06", "&cDüster hier..."),
            this.cfg("auction.menus.open-search.text-07", "&8► &fEs konnten keine Auktionen"),
            this.cfg("auction.menus.open-search.text-08", "  &fgefunden werden für deine"),
            " &fSuchanfrage" + (var2 != null && !var2.isBlank() ? " &e" + var2 + "&f." : this.cfg("auction.menus.open-search.text-09", "."))
         )
      );
      var3.setItem(
         18,
         item(
            Material.ARROW,
            this.cfg("auction.menus.open-search.text-10", "&cZurück"),
            this.cfg("auction.menus.open-search.text-11", "&8► &fKlicke, um zu allen Auktionen zurückzukehren.")
         )
      );
      this.show(var1, "search", var2, var3);
   }

   private void openDuration(Player var1, long var2) {
      Inventory var4 = this.menu(3, this.cfg("auction.menus.open-duration.text-01", "&6Wähle die Dauer der Auktion..."));
      var4.setItem(10, this.duration("12 Stunden", 75L, var2));
      var4.setItem(12, this.duration("1 Tag", 250L, var2));
      var4.setItem(14, this.duration("3 Tage", 900L, var2));
      var4.setItem(16, this.duration("1 Woche", 2500L, var2));
      var4.setItem(
         22,
         item(
            Material.BOOK,
            this.cfg("auction.menus.open-duration.text-02", "&eAuktions Informationen"),
            "&8► &fFestgelegter Preis: &e" + fmt(var2) + " ⛂",
            "&8► &fDu erhältst bei Verkauf: &a" + fmt(Math.round(var2 * 0.98)) + " ⛂",
            "",
            this.cfg("auction.menus.open-duration.text-03", "&8[&b&lℹ&8] &7&oBei jeder Auktion erhebt der"),
            this.cfg("auction.menus.open-duration.text-04", "  &7&oServer 2% Steuer."),
            this.cfg("auction.menus.open-duration.text-05", "  &7&oDie Steuer fällt erst bei Verkauf an.")
         )
      );
      this.show(var1, "duration", String.valueOf(var2), var4);
   }

   private ItemStack duration(String var1, long var2, long var4) {
      return item(
         Material.CLOCK,
         "&e" + var1,
         this.cfg("auction.menus.duration.text-01", "&8► &fDeine Auktion wird für"),
         " &e" + var1 + " &ffür alle Spieler",
         this.cfg("auction.menus.duration.text-02", "  &fim Auktionshaus existieren."),
         "",
         "&8► &fPreis: &e" + fmt(var2) + " ⛂"
      );
   }

   private void openCreateConfirm(Player var1, String var2, long var3) {
      long var5 = this.pendingPrice.getOrDefault(var1.getUniqueId(), 0L);
      Inventory var7 = this.menu(1, this.cfg("auction.menus.open-create-confirm.text-01", "&8Auktion erstellen?"));
      var7.setItem(
         2,
         item(
            Material.BARRIER,
            this.cfg("auction.menus.open-create-confirm.text-02", "&cAuktion nicht erstellen"),
            this.cfg("auction.menus.open-create-confirm.text-03", "&8► &fKlicke, um abzubrechen.")
         )
      );
      var7.setItem(
         4,
         item(
            Material.PAPER,
            this.cfg("auction.menus.open-create-confirm.text-04", "&eDein Auktions-Item"),
            this.cfg("auction.menus.open-create-confirm.text-05", "&8► &fDas Item aus deiner Haupthand.")
         )
      );
      var7.setItem(
         6,
         item(
            Material.PAPER,
            this.cfg("auction.menus.open-create-confirm.text-06", "&aAuktion erstellen"),
            this.cfg("auction.menus.open-create-confirm.text-07", "&8► &fZusammenfassung der Auktion"),
            "&8► &fFestgelegter Preis: &e" + fmt(var5) + " ⛂",
            this.cfg("auction.menus.open-create-confirm.text-08", "&8► &fServer-Steuer: &e2%"),
            "&8► &fDauer: &e" + var2,
            "",
            this.cfg("auction.menus.open-create-confirm.text-09", "&8► &fKlicke, um die Auktion für"),
            " &e" + fmt(var3) + " ⛂ &fzu erstellen."
         )
      );
      this.show(var1, "confirm", var2 + ":" + var3, var7);
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void onClick(InventoryClickEvent var1) {
      if (var1.getWhoClicked() instanceof Player var2) {
         Inventory var9 = this.activeInventory.get(var2.getUniqueId());
         if (var9 != null && var1.getView().getTopInventory() == var9) {
            var1.setCancelled(true);
            int var4 = var1.getRawSlot();
            if (var4 >= 0 && var4 < this.activeSize(var9)) {
               String var5 = this.activeMenu.get(var2.getUniqueId());
               if (var5 != null) {
                  try {
                     if (var1.getCurrentItem() != null && (Material)GuiSkin490.material(var1.getCurrentItem()) != Material.AIR && isClickableSlot(var5, var4)) {
                        var2.playSound(var2.getLocation(), Sound.UI_BUTTON_CLICK, 1.0F, 1.0F);
                     }

                     switch (var5) {
                        case "main":
                           if (var4 == 2) {
                              this.openAll(var2, "Unsortiert");
                           } else if (var4 == 4) {
                              this.openOwn(var2, "Aktiv");
                           } else if (var4 == 6) {
                              this.openHistory(var2);
                           } else if (var4 == 23) {
                              this.openSlotPurchase(var2);
                           }
                           break;
                        case "slotbuy":
                           if (var4 == 0) {
                              this.openMain(var2);
                           } else if (var4 == 4) {
                              this.buySlot(var2);
                           }
                           break;
                        case "all":
                           if (var4 == 0) {
                              this.openMain(var2);
                           } else if (var4 >= 1 && var4 <= 8) {
                              this.openAll(var2, this.categoryId(var4));
                           } else if (var4 == 48) {
                              this.activeState.put(var2.getUniqueId(), "__search__");
                              var2.closeInventory();
                              var2.sendMessage(
                                 FriendChat482.string(var2, c(this.cfg("auction.menus.on-click.text-01", "&8► &fSchreibe deinen &eSuchbegriff &fin den Chat.")))
                              );
                              var2.sendMessage(
                                 FriendChat482.string(
                                    var2, c(this.cfg("auction.menus.on-click.text-02", "&8► &fSchreibe &cAbbruch&f, um die Suche abzubrechen."))
                                 )
                              );
                           } else if (var4 == 50) {
                              this.sortMode.put(var2.getUniqueId(), (this.sortMode.getOrDefault(var2.getUniqueId(), 0) + 1) % 4);
                              this.openAll(var2, this.activeState.getOrDefault(var2.getUniqueId(), "Unsortiert"));
                           }
                           break;
                        case "own":
                           if (var4 == 0) {
                              this.openMain(var2);
                           } else if (var4 == 2) {
                              this.openOwn(var2, "Aktiv");
                           } else if (var4 == 3) {
                              this.openOwn(var2, "Verfallen");
                           } else if (var4 == 5) {
                              this.openOwn(var2, "Verkauft");
                           } else if (var4 == 6) {
                              this.openOwn(var2, "Gelöscht");
                           }
                           break;
                        case "history":
                           if (var4 == 0) {
                              this.openMain(var2);
                           }
                           break;
                        case "search":
                           if (var4 == 18) {
                              this.openAll(var2, "Unsortiert");
                           }
                           break;
                        case "duration":
                           if (var4 == 10) {
                              this.openCreateConfirm(var2, "12 Stunden", 75L);
                           } else if (var4 == 12) {
                              this.openCreateConfirm(var2, "1 Tag", 250L);
                           } else if (var4 == 14) {
                              this.openCreateConfirm(var2, "3 Tage", 900L);
                           } else if (var4 == 16) {
                              this.openCreateConfirm(var2, "1 Woche", 2500L);
                           }
                           break;
                        case "confirm":
                           if (var4 == 0) {
                              this.openMain(var2);
                           } else if (var4 == 6) {
                              var2.closeInventory();
                              var2.sendMessage(FriendChat482.string(var2, c(this.cfg("auction.menus.on-click.text-03", "&aAuktion erstellt!"))));
                           }
                     }
                  } catch (Throwable var8) {
                     var2.sendMessage(
                        FriendChat482.string(var2, c("&cAuktionshaus-Fehler beim Klicken: &7" + var8.getClass().getSimpleName() + ": " + var8.getMessage()))
                     );
                     this.plugin.getLogger().warning("Auction click error: " + var8);
                  }
               }
            }
         }
      }
   }

   private int activeSize(Inventory var1) {
      try {
         return (Integer)GuiSkin490.invoke(var1.getClass().getMethod("getSize"), var1, new Object[0]);
      } catch (Throwable var3) {
         return 54;
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void onDrag(InventoryDragEvent var1) {
      if (var1.getWhoClicked() instanceof Player var2) {
         Inventory var4 = this.activeInventory.get(var2.getUniqueId());
         if (var4 != null && var1.getView().getTopInventory() == var4) {
            var1.setCancelled(true);
         }
      }
   }

   @EventHandler
   public void onClose(InventoryCloseEvent var1) {
      if (var1.getPlayer() instanceof Player var2) {
         Inventory var4 = this.activeInventory.get(var2.getUniqueId());
         if (var4 == var1.getInventory()) {
            this.activeInventory.remove(var2.getUniqueId());
            this.activeMenu.remove(var2.getUniqueId());
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void onLobbyCommand(PlayerCommandPreprocessEvent var1) {
      String var2 = var1.getMessage();
      if (var2 != null) {
         String var3 = var2.trim().toLowerCase(Locale.ROOT);
         if (var3.equals("/lobby") || var3.startsWith("/lobby ") || var3.equals("/tpod-core:lobby") || var3.startsWith("/tpod-core:lobby ")) {
            var1.setCancelled(true);
            Player var10000 = var1.getPlayer();
            var10000.sendMessage(FriendChat482.string(var10000, c("&cDieser Befehl existiert nicht.")));
         }
      }
   }

   @EventHandler
   public void onCommandSend(PlayerCommandSendEvent var1) {
      var1.getCommands().removeIf(var0 -> var0.equalsIgnoreCase("lobby") || var0.toLowerCase(Locale.ROOT).endsWith(":lobby"));
   }

   private String categoryId(int var1) {
      return switch (var1) {
         case 1 -> "Blöcke";
         case 2 -> "Essen";
         case 3 -> "Rüstung";
         case 4 -> "Möbel";
         case 5 -> "Bücher";
         case 6 -> "Sonstiges";
         case 7 -> "Besonderes";
         case 8 -> "Köpfe";
         default -> "Unsortiert";
      };
   }

   private String categoryColor(String var1) {
      return "&8";
   }

   private int rankSlots(Player var1) {
      if (this.normalizeGroup(this.primaryGroup(var1)).equals("op")) {
         return 50;
      }

      if (var1.isOp()) {
         return 100;
      }

      String var2 = this.normalizeGroup(this.primaryGroup(var1));
      if (var2.isEmpty()) {
         for (String var4 : List.of(
            "op",
            "admin",
            "developer",
            "moderatorplus",
            "moderator",
            "supporterplus",
            "supporter",
            "jrsupporter",
            "builder",
            "youtuber",
            "streamer",
            "platin",
            "legend",
            "hero",
            "spieler"
         )) {
            if (var1.hasPermission("group." + var4) || var1.hasPermission("rank." + var4) || var1.hasPermission("tpod.rank." + var4)) {
               var2 = var4;
               break;
            }
         }
      }
      return switch (var2) {
         case "op" -> 100;
         case "admin", "administrator", "developer", "dev" -> 50;
         case "moderatorplus", "modplus", "moderator", "mod", "supporterplus", "supportplus", "supporter", "support", "jrsupporter", "juniorsupporter" -> 35;
         case "builder" -> 30;
         case "streamer", "youtuber", "youtube" -> 25;
         case "legend", "legende", "platin", "platinum" -> 20;
         case "hero" -> 8;
         default -> 5;
      };
   }

   private String primaryGroup(Player var1) {
      try {
         Class var2 = Class.forName("net.luckperms.api.LuckPermsProvider");
         Object var3 = GuiSkin490.invoke(var2.getMethod("get"), null, new Object[0]);
         Object var4 = GuiSkin490.invoke(var3.getClass().getMethod("getUserManager"), var3, new Object[0]);
         Object var5 = GuiSkin490.invoke(var4.getClass().getMethod("getUser", UUID.class), var4, new Object[]{var1.getUniqueId()});
         if (var5 != null) {
            Object var6 = GuiSkin490.invoke(var5.getClass().getMethod("getPrimaryGroup"), var5, new Object[0]);
            if (var6 != null) {
               return String.valueOf(var6);
            }
         }
      } catch (Throwable var7) {
      }

      return "";
   }

   private String normalizeGroup(String var1) {
      return var1 == null ? "" : var1.toLowerCase(Locale.ROOT).replace("+", "plus").replace("_", "").replace("-", "").replace(" ", "");
   }

   private String rankColor(Player var1) {
      if (this.normalizeGroup(this.primaryGroup(var1)).equals("op")) {
         return c("&3");
      }

      try {
         if (this.plugin instanceof TPoDCore var2) {
            String var7 = var2.rankColoredName(var1);
            String var4 = var1.getName();
            int var5 = var7.lastIndexOf(var4);
            if (var5 > 0) {
               return var7.substring(0, var5);
            }
         }
      } catch (Throwable var6) {
      }

      return c("&f");
   }

   private static long parsePrice(String var0) {
      try {
         return Long.parseLong(var0.replace(".", "").replace(",", ""));
      } catch (Exception var2) {
         return -1L;
      }
   }

   private static String fmt(long var0) {
      return String.format(Locale.GERMANY, "%,d", var0).replace(',', '.');
   }

   private static String join(String[] var0, int var1) {
      StringBuilder var2 = new StringBuilder();

      for (int var3 = var1; var3 < var0.length; var3++) {
         if (var2.length() > 0) {
            var2.append(' ');
         }

         var2.append(var0[var3]);
      }

      return var2.toString();
   }

   private static List<String> match(String var0, List<String> var1) {
      String var2 = var0.toLowerCase(Locale.ROOT);
      ArrayList var3 = new ArrayList();

      for (String var5 : var1) {
         if (var5.toLowerCase(Locale.ROOT).startsWith(var2)) {
            var3.add(var5);
         }
      }

      return var3;
   }

   private static List<String> onlineNames(String var0) {
      return Collections.emptyList();
   }

   private static void fill(Inventory var0, int var1, int var2, Material var3, String var4) {
      for (int var5 = var1; var5 <= var2; var5++) {
         var0.setItem(var5, item(var3, var4));
      }
   }

   private static ItemStack item(Material var0, String var1, String... var2) {
      return (ItemStack)GuiSkin490.icon(itemList(var0, var1, Arrays.asList(var2)), "de/maxzwo/tpodcore/AuctionModule", -1);
   }

   private static ItemStack itemList(Material var0, String var1, List<String> var2) {
      ItemStack var3 = new ItemStack(var0);
      ItemMeta var4 = var3.getItemMeta();
      if (var4 != null) {
         var4.setDisplayName(c(var1));
         ArrayList var5 = new ArrayList();

         for (String var7 : var2) {
            var5.add(c(var7));
         }

         var4.setLore(var5);
         var3.setItemMeta(var4);
      }

      return (ItemStack)GuiSkin490.icon(var3, "de/maxzwo/tpodcore/AuctionModule", -1);
   }

   private static ItemStack head(String var0, String var1, String... var2) {
      ItemStack var3 = item(Material.PLAYER_HEAD, var1, var2);
      HeadValueCompat.apply(var3, var0);
      return var3;
   }

   private static String c(String var0) {
      return ChatColor.translateAlternateColorCodes('&', var0 == null ? "" : var0);
   }

   @EventHandler
   public void onSearchChat(AsyncPlayerChatEvent var1) {
      Player var2 = var1.getPlayer();
      if ("__search__".equals(this.activeState.get(var2.getUniqueId()))) {
         var1.setCancelled(true);
         this.activeState.remove(var2.getUniqueId());
         String var3 = var1.getMessage();
         Bukkit.getScheduler().runTask(this.plugin, new AuctionSearchRunnable(this, var2, var3));
      }
   }

   public void cancelSearch(Player var1) {
      var1.sendMessage(FriendChat482.string(var1, c(this.cfg("auction.menus.cancel-search.text-01", "&8► &cAuktionssuche abgebrochen."))));
      this.openAll(var1, "Unsortiert");
   }

   private static ItemStack glow(ItemStack var0) {
      return var0;
   }

   private String cfg(String var1, String var2) {
      return this.plugin.getConfig().getString(var1, var2);
   }

   private static boolean isClickableSlot(String var0, int var1) {
      return ";main:2;main:4;main:6;main:23;slotbuy:2;slotbuy:6;all:0;all:1;all:2;all:3;all:4;all:5;all:6;all:7;all:8;all:48;all:50;own:0;own:2;own:3;own:5;own:6;history:0;search:18;duration:10;duration:12;duration:14;duration:16;confirm:2;confirm:6;"
         .contains(";" + var0 + ":" + var1 + ";");
   }

   private record TpRequest(String requesterName, boolean here, long created) {
      TpRequest(String var1, boolean var2) {
         this(var1, var2, System.currentTimeMillis());
      }
   }
}
