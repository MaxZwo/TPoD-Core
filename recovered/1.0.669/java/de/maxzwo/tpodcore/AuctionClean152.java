package de.maxzwo.tpodcore;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public final class AuctionClean152 implements Listener, CommandExecutor, TabCompleter {
   private final TPoDCore plugin;
   private final CommandExecutor original;
   private final TabCompleter originalTab;
   private final Map<UUID, String> ownState = new HashMap<>();
   private final Map<UUID, String> allCategory = new HashMap<>();
   private final Map<UUID, Integer> allPage = new HashMap<>();
   private final Map<UUID, Integer> sortMode = new HashMap<>();
   private static final Pattern HEX = Pattern.compile("#([A-Fa-f0-9]{6})");

   private AuctionClean152(TPoDCore var1) {
      this.plugin = var1;
      PluginCommand var2 = var1.getCommand("auction");
      this.original = var2 == null ? null : var2.getExecutor();
      this.originalTab = this.original instanceof TabCompleter ? (TabCompleter)this.original : null;
      this.migrateConfig();
      if (var2 != null) {
         var2.setExecutor(this);
         var2.setTabCompleter(this);
      }

      Bukkit.getPluginManager().registerEvents(this, var1);
      var1.getLogger().info("[Auction152] Sauberes Auction-GUI aktiv; Config ist die einzige GUI-Quelle.");
      Auction159Hooks.migrate(this);
   }

   public static void start(Object var0) {
      if (var0 instanceof TPoDCore) {
         new AuctionClean152((TPoDCore)var0);
      }
   }

   private void migrateConfig() {
      FileConfiguration var1 = this.plugin.getConfig();
      if (!var1.getBoolean("internal.migrations.1_0_152", false)) {
         var1.set("auction.menus.open-main.slot-info", null);
         this.def(var1, "auction.sounds.click.sound", "UI_BUTTON_CLICK");
         this.def(var1, "auction.sounds.click.volume", 0.2);
         this.def(var1, "auction.sounds.click.pitch", 1.25);
         this.def(var1, "auction.sounds.upgrade.sound", "BLOCK_NOTE_BLOCK_PLING");
         this.def(var1, "auction.sounds.upgrade.volume", 0.55);
         this.def(var1, "auction.sounds.upgrade.pitch", 1.75);
         String var2 = "auction.menus.open-all.items.";
         this.def(var1, var2 + "back.Item", "SPRUCE_DOOR");
         this.def(var1, var2 + "back.Slot", 0);
         this.def(var1, var2 + "back.Title", "&cZurück zur Übersicht");
         this.def(var1, var2 + "back.Lore", List.of());
         String[][] var3 = new String[][]{
            {"unsorted", "CLAY", "1", "&8Unsortiert", "&8► &fIn dieser Kategorie sind|  &falle Items, die keine eigenen|  &fKategorie besitzen."},
            {"blocks", "SAND", "2", "&eBlöcke", "&8► &fIn dieser Kategorie sind|  &falle Items, die ein|  &fBlock sind."},
            {"food", "APPLE", "3", "&cEssen", "&8► &fIn dieser Kategorie sind|  &falle Items, die essbar sind."},
            {
                  "equipment",
                  "GOLDEN_CHESTPLATE",
                  "4",
                  "&eAusrüstung",
                  "&8► &fIn dieser Kategorie sind|  &falle Items, die ein Werkzeug|  &foder eine Rüstung sind."
            },
            {"books", "BOOK", "5", "&5Bücher", "&8► &fIn dieser Kategorie sind|  &fnur verzauberte Bücher."},
            {"jobs", "JIGSAW", "6", "&cJob Items", "&8► &fIn dieser Kategorie sind|  &falle Items, die ein|  &fJob Item sind."},
            {"special", "BEACON", "7", "&5Spezialitems", "&8► &fIn dieser Kategorie sind|  &fnur Spezialitems."},
            {"furniture", "BOOKSHELF", "8", "#5645BCMöbel", "&8► &fIn dieser Kategorie sind|  &fnur Möbel."}
         };

         for (String[] var7 : var3) {
            String var8 = var2 + var7[0] + ".";
            this.def(var1, var8 + "Item", var7[1]);
            this.def(var1, var8 + "Slot", Integer.parseInt(var7[2]));
            this.def(var1, var8 + "Title", var7[3] + " &8<&e%count% Auktionen&8>");
            this.def(var1, var8 + "Description", List.of(var7[4].split("\\|")));
         }

         this.def(var1, var2 + "selected-line", "&8• &b&oIm Moment ausgewählt!");
         this.def(var1, var2 + "click-line-1", "&8► &7&oKlicke, um die Items dieser");
         this.def(var1, var2 + "click-line-2", "  &7&oKategorie aufzulisten.");
         this.def(var1, var2 + "search.Item", "OAK_SIGN");
         this.def(var1, var2 + "search.Slot", 48);
         this.def(var1, var2 + "search.Title", "&eNach Auktionen durchsuchen");
         this.def(var1, var2 + "sort.Item", "COMPASS");
         this.def(var1, var2 + "sort.Slot", 50);
         this.def(var1, var2 + "sort.Title", "&eSortiere Auktionen nach..");
         this.def(var1, var2 + "previous.Item", "ARROW");
         this.def(var1, var2 + "previous.Slot", 45);
         this.def(var1, var2 + "previous.Title", "&eZurück zur %page%. Seite");
         this.def(var1, var2 + "next.Item", "ARROW");
         this.def(var1, var2 + "next.Slot", 53);
         this.def(var1, var2 + "next.Title", "&eZur %page%. Seite");
         var1.set("internal.migrations.1_0_152", true);
         this.plugin.saveConfig();
      }
   }

   public boolean onCommand(CommandSender var1, Command var2, String var3, String[] var4) {
      if (!(var1 instanceof Player var5)) {
         var1.sendMessage(FriendChat482.string(var1, this.color("&cNur für Spieler!")));
         return true;
      } else {
         if (var4.length > 0) {
            return this.original != null ? this.original.onCommand(var1, var2, var3, var4) : true;
         }

         this.openMain(var5);
         return true;
      }
   }

   public List<String> onTabComplete(CommandSender var1, Command var2, String var3, String[] var4) {
      if (this.originalTab != null) {
         List var5 = this.originalTab.onTabComplete(var1, var2, var3, var4);
         if (var5 != null) {
            return var5;
         }
      }

      return var4.length == 1 && "create".startsWith(var4[0].toLowerCase(Locale.ROOT)) ? List.of("create") : Collections.emptyList();
   }

   private Inventory inv(int var1, String var2, String var3) {
      AuctionClean152.Holder var4 = new AuctionClean152.Holder(var3);
      var4.inv = Bukkit.createInventory(var4, var1 * 9, this.color(var2));
      return var4.inv;
   }

   private Inventory hopper(String var1, String var2) {
      AuctionClean152.Holder var3 = new AuctionClean152.Holder(var2);
      var3.inv = Bukkit.createInventory(var3, InventoryType.HOPPER, this.color(var1));
      return var3.inv;
   }

   private String id(Inventory var1) {
      InventoryHolder var2 = var1.getHolder();
      return var2 instanceof AuctionClean152.Holder ? ((AuctionClean152.Holder)var2).id : "";
   }

   private String cfg(String var1, String var2) {
      return this.plugin.getConfig().getString(var1, var2);
   }

   private List<String> cfgLore(String var1, List<String> var2) {
      List var3 = this.plugin.getConfig().getStringList(var1);
      return var3 != null && !var3.isEmpty() ? var3 : var2;
   }

   private int cfgSlot(String var1, int var2) {
      return this.plugin.getConfig().getInt(var1, var2);
   }

   private void def(FileConfiguration var1, String var2, Object var3) {
      if (!var1.contains(var2)) {
         var1.set(var2, var3);
      }
   }

   private void openMain(Player var1) {
      Inventory var2 = this.inv(3, this.cfg("auction.menus.open-main.Title", "&6&l          Auktionen"), "main");
      int var3 = this.count("all-auctions");
      int var4 = this.count("own-auctions");
      int var5 = this.count("history-auctions");
      int var6 = this.rankSlots(var1);
      int var7 = this.bought(var1);
      int var8 = this.plugin.getConfig().getInt("auction.menus.open-main.items.slot-info.quest-slots", 0);
      int var9 = var6 + var7 + var8;
      long var10 = this.slotPrice(var7);
      this.setConfiguredHead(var2, "all-auctions", Map.of("%all_auctions%", String.valueOf(var3)));
      this.setConfiguredHead(var2, "own-auctions", Map.of("%own_auctions%", String.valueOf(var4)));
      this.setConfiguredHead(var2, "history", Map.of("%history_auctions%", String.valueOf(var5)));
      this.setConfiguredHead(var2, "create-info", Collections.emptyMap());
      HashMap var12 = new HashMap();
      var12.put("%rank_slots%", String.valueOf(var6));
      var12.put("%coin_slots%", String.valueOf(var7));
      var12.put("%quest_slots%", String.valueOf(var8));
      var12.put("%total_slots%", String.valueOf(var9));
      var12.put("%next_total_slots%", String.valueOf(var9 + 1));
      var12.put("%next_coin_slots%", String.valueOf(var7 + 1));
      var12.put("%slot_price%", this.fmt(var10));
      var12.put("%rank_color%", this.rankColor(var1));
      this.setConfiguredHead(var2, "slot-info", var12);
      this.setConfiguredItem(var2, "buy-slot", var12);
      Auction159Hooks.decorate(this, var1, var2, "main", "");
      AuctionOpenCompat.open(var1, var2);
   }

   private void setConfiguredHead(Inventory var1, String var2, Map<String, String> var3) {
      String var4 = "auction.menus.open-main.items." + var2 + ".";
      int var5 = this.cfgSlot(var4 + "Slot", this.cfgSlot("auction.menus.item-slots.open-main." + var2 + ".slot", 0));
      String var6 = this.replace(this.cfg(var4 + "Title", " "), var3);
      List var7 = this.replace(this.cfgLore(var4 + "Lore", Collections.emptyList()), var3);
      String var8 = this.cfg(var4 + "HeadValue", this.cfg("auction.menus.open-main.head-values." + var2, ""));
      ItemStack var9 = this.head(var8, var6, var7, false);
      if (var5 >= 0 && var5 < var1.getSize()) {
         var1.setItem(var5, var9);
      }
   }

   private void setConfiguredItem(Inventory var1, String var2, Map<String, String> var3) {
      String var4 = "auction.menus.open-main.items." + var2 + ".";
      int var5 = this.cfgSlot(var4 + "Slot", 23);
      Material var6 = this.material(this.cfg(var4 + "Item", "BEACON"), Material.BEACON);
      ItemStack var7 = this.item(
         var6, this.replace(this.cfg(var4 + "Title", " "), var3), this.replace(this.cfgLore(var4 + "Lore", Collections.emptyList()), var3), false, 1
      );
      if (var5 >= 0 && var5 < var1.getSize()) {
         var1.setItem(var5, var7);
      }
   }

   private void openSlotBuy(Player var1) {
      int var2 = this.rankSlots(var1);
      int var3 = this.bought(var1);
      int var4 = this.plugin.getConfig().getInt("auction.menus.open-main.items.slot-info.quest-slots", 0);
      int var5 = var2 + var3 + var4;
      long var6 = this.slotPrice(var3);
      Map var8 = Map.of("%slot_price%", this.fmt(var6), "%next_total_slots%", String.valueOf(var5 + 1), "%next_coin_slots%", String.valueOf(var3 + 1));
      Inventory var9 = this.hopper(this.cfg("auction.menus.open-slot-purchase.Title", "&8 Weiteren Auktions-Slot kaufen?"), "slotbuy");
      String var10 = "auction.menus.open-slot-purchase.items.";
      var9.setItem(
         this.cfgSlot(var10 + "cancel.Slot", 0),
         this.item(
            this.material(this.cfg(var10 + "cancel.Item", "RED_DYE"), Material.RED_DYE),
            this.replace(this.cfg(var10 + "cancel.Title", "&cKauf abbrechen"), var8),
            this.replace(this.cfgLore(var10 + "cancel.Lore", Collections.emptyList()), var8),
            false,
            1
         )
      );
      var9.setItem(
         this.cfgSlot(var10 + "info.Slot", 2),
         this.item(Material.BEACON, this.replace(this.cfg(var10 + "info.Title", "&bEin weiterer Auktions-Slot"), var8), Collections.emptyList(), false, 1)
      );
      var9.setItem(
         this.cfgSlot(var10 + "buy.Slot", 4),
         this.item(
            this.material(this.cfg(var10 + "buy.Item", "LIME_DYE"), Material.LIME_DYE),
            this.replace(this.cfg(var10 + "buy.Title", "&aAuktions-Slot kaufen"), var8),
            this.replace(this.cfgLore(var10 + "buy.Lore", List.of("&8► &fPreis: &e&o%slot_price% ⛂")), var8),
            false,
            1
         )
      );
      AuctionOpenCompat.open(var1, var9);
   }

   private void buySlot(Player var1) {
      int var2 = this.bought(var1);
      long var3 = this.slotPrice(var2);
      boolean var5 = false;

      try {
         var5 = this.plugin.economy().withdraw(var1.getUniqueId(), var1.getName(), "muenzen", var3);
      } catch (Throwable var7) {
      }

      if (!var5) {
         var1.sendMessage(FriendChat482.string(var1, this.color(this.cfg("auction.menus.buy-slot.text-01", "&cDu hast nicht genügend Münzen."))));
      } else {
         this.plugin.getConfig().set("auction.purchased-slots." + var1.getUniqueId(), var2 + 1);
         this.plugin.saveConfig();
         var1.closeInventory();
         var1.sendTitle(
            this.color(this.cfg("auction.menus.buy-slot.success-title", "&a✔")),
            this.color(this.cfg("auction.menus.buy-slot.success-subtitle", "&7&oWeiteren Auktions-Slot gekauft")),
            8,
            36,
            10
         );
         this.pling(var1);
         Bukkit.getScheduler().runTaskLater(this.plugin, () -> this.pling(var1), 4L);
      }
   }

   private void openOwn(Player var1, String var2) {
      this.ownState.put(var1.getUniqueId(), var2);
      Inventory var3 = this.inv(5, this.cfg("auction.menus.open-own.Title", "&6Auktionen &8| Eigene Auktionen"), "own");
      String var4 = "auction.menus.open-own.items.";
      var3.setItem(
         this.cfgSlot(var4 + "back.Slot", 0),
         this.item(
            this.material(this.cfg(var4 + "back.Item", "SPRUCE_DOOR"), Material.SPRUCE_DOOR),
            this.cfg(var4 + "back.Title", "&cZurück zur Übersicht"),
            this.cfgLore(var4 + "back.Lore", Collections.emptyList()),
            false,
            1
         )
      );
      byte var5 = 0;
      byte var6 = 0;
      byte var7 = 0;
      byte var8 = 0;
      this.putOwnCfg(var3, "active", var5, var2.equals("active"), Material.BEACON);
      this.putOwnCfg(var3, "expired", var6, var2.equals("expired"), var6 > 0 ? Material.CLOCK : Material.GRAY_TERRACOTTA);
      this.putOwnCfg(var3, "sold", var7, var2.equals("sold"), var7 > 0 ? Material.EMERALD_BLOCK : Material.GRAY_TERRACOTTA);
      this.putOwnCfg(var3, "deleted", var8, var2.equals("deleted"), Material.GRAY_TERRACOTTA);
      if (var5 + var6 + var7 + var8 == 0) {
         var3.setItem(31, this.item(Material.BARRIER, "&cKeine Auktion gefunden...", Collections.emptyList(), false, 1));
      }

      Auction159Hooks.decorate(this, var1, var2, "own", var2);
      AuctionPane158.fill(var3, var2);
      AuctionOpenCompat.open(var1, var3);
   }

   private void putOwnCfg(Inventory var1, String var2, int var3, boolean var4, Material var5) {
      String var6 = "auction.menus.open-own.items." + var2 + ".";
      int var7 = this.cfgSlot(var6 + "Slot", var2.equals("active") ? 2 : (var2.equals("expired") ? 3 : (var2.equals("sold") ? 5 : 6)));
      Material var8 = var5;
      String var9 = this.replace(this.cfg(var6 + "Title", "&fAuktionen &8[&e%count%&8]"), Map.of("%count%", String.valueOf(var3)));
      ArrayList var10 = new ArrayList<>(this.cfgLore(var6 + "Lore", Collections.emptyList()));
      var10.add("");
      if (var4) {
         var10.add(this.cfg("auction.menus.open-own.items.selected-line", "&8• &b&oIm Moment ausgewählt!"));
      } else {
         var10.add(this.cfg("auction.menus.open-own.items.click-line-1", "&8► &7&oKlicke, um die Items dieser"));
         var10.add(this.cfg("auction.menus.open-own.items.click-line-2", "  &7&oKategorie aufzulisten."));
      }

      var1.setItem(var7, this.item(var8, var9, var10, var4, Math.max(1, Math.min(64, var3))));
   }

   private void openHistory(Player var1) {
      int var2 = this.count("history-auctions");
      Inventory var3 = this.inv(
         5,
         this.replace(
            this.cfg("auction.menus.open-history.Title", "&6Auktionen &8| Historie &8<&6%history_auctions%&8/27&8>"),
            Map.of("%history_auctions%", String.valueOf(var2))
         ),
         "history"
      );
      var3.setItem(0, this.item(Material.SPRUCE_DOOR, "&cZurück zur Übersicht", Collections.emptyList(), false, 1));
      String var4 = "auction.menus.open-history.items.info.";
      String var5 = this.cfg(var4 + "HeadValue", this.cfg("auction.menus.open-history.head-values.history", ""));
      List var6 = List.of(
         "&8► &fHier siehst du deine letzten",
         "  &averkauften &foder &6gekauften",
         "  &fAuktionen.",
         "",
         "&8• &fIn deiner Historie werden maximal",
         "  &fdie letzten &e27 &averkauften &foder",
         "  &6gekauften &fAuktionen angezeigt.",
         "",
         "&8[&b&lℹ&8] &7&oEine Auktion gilt erst als verkauft,",
         "   &7&osobald der Ertrag abgeholt wurde."
      );
      var3.setItem(this.cfgSlot(var4 + "Slot", 4), this.head(var5, this.cfg(var4 + "Title", "&eAuktionshistorie"), this.cfgLore(var4 + "Lore", var6), false));
      if (var2 <= 0) {
         var3.setItem(31, this.item(Material.BARRIER, "&cKeine Auktion gefunden...", Collections.emptyList(), false, 1));
      }

      Auction159Hooks.decorate(this, var1, var3, "history", "");
      AuctionOpenCompat.open(var1, var3);
   }

   private void openAll(Player var1, String var2, int var3) {
      this.allCategory.put(var1.getUniqueId(), var2);
      this.allPage.put(var1.getUniqueId(), var3);
      this.sortMode.putIfAbsent(var1.getUniqueId(), 0);
      int var4 = this.count("all-auctions");
      Auction159Hooks.prepareAll(this, var1, var2, var4);
      Inventory var5 = this.inv(6, this.cfg("auction.menus.open-all.Title", "&6Auktionen &8| Alle Auktionen"), "all");
      String var6 = "auction.menus.open-all.items.";
      var5.setItem(
         this.cfgSlot(var6 + "back.Slot", 0),
         this.item(
            this.material(this.cfg(var6 + "back.Item", "SPRUCE_DOOR"), Material.SPRUCE_DOOR),
            this.cfg(var6 + "back.Title", "&cZurück zur Übersicht"),
            this.cfgLore(var6 + "back.Lore", Collections.emptyList()),
            false,
            1
         )
      );
      this.putCategoryCfg(var5, "unsorted", var4, var2);
      this.putCategoryCfg(var5, "blocks", 0, var2);
      this.putCategoryCfg(var5, "food", 0, var2);
      this.putCategoryCfg(var5, "equipment", 0, var2);
      this.putCategoryCfg(var5, "books", 0, var2);
      this.putCategoryCfg(var5, "jobs", 0, var2);
      this.putCategoryCfg(var5, "special", 0, var2);
      this.putCategoryCfg(var5, "furniture", 0, var2);
      if (var4 <= 0) {
         var5.setItem(31, this.item(Material.BARRIER, "&cKeine Auktion gefunden...", Collections.emptyList(), false, 1));
      }

      String var7 = "auction.menus.open-all.items.";
      var5.setItem(
         this.cfgSlot(var7 + "search.Slot", 48),
         this.item(
            this.material(this.cfg(var7 + "search.Item", "OAK_SIGN"), Material.OAK_SIGN),
            this.cfg(var7 + "search.Title", "&eNach Auktionen durchsuchen"),
            List.of(
               "&8► &fKlicke hier, um nach Auktionen",
               "  &fdurch ihren Namen oder die",
               "  &fVerzauberung zu suchen.",
               "",
               "&8[&b&lℹ&8] &7&oFarbcodes werden bei der",
               "   &7&oSuche ignoriert."
            ),
            false,
            1
         )
      );
      var5.setItem(this.cfgSlot(var7 + "sort.Slot", 50), this.sortItem(this.sortMode.getOrDefault(var1.getUniqueId(), 0)));
      int var8 = Math.max(1, (int)Math.ceil(var4 / 27.0));
      if (var3 > 1) {
         var5.setItem(
            this.cfgSlot(var7 + "previous.Slot", 45),
            this.item(
               this.material(this.cfg(var7 + "previous.Item", "ARROW"), Material.ARROW),
               this.replace(this.cfg(var7 + "previous.Title", "&eZurück zur %page%. Seite"), Map.of("%page%", String.valueOf(var3 - 1))),
               Collections.emptyList(),
               false,
               1
            )
         );
      }

      if (var3 < var8) {
         var5.setItem(
            this.cfgSlot(var7 + "next.Slot", 53),
            this.item(
               this.material(this.cfg(var7 + "next.Item", "ARROW"), Material.ARROW),
               this.replace(this.cfg(var7 + "next.Title", "&eZur %page%. Seite"), Map.of("%page%", String.valueOf(var3 + 1))),
               Collections.emptyList(),
               false,
               1
            )
         );
      }

      Auction159Hooks.decorate(this, var1, var5, "all", var2);
      AuctionOpenCompat.open(var1, var5);
   }

   private void putCategoryCfg(Inventory var1, String var2, int var3, String var4) {
      String var5 = "auction.menus.open-all.items." + var2 + ".";
      int var6 = this.cfgSlot(var5 + "Slot", 1);
      Material var7 = this.material(this.cfg(var5 + "Item", "CLAY"), Material.CLAY);
      String var8 = this.replace(this.cfg(var5 + "Title", "&fKategorie &8<&e%count% Auktionen&8>"), Map.of("%count%", String.valueOf(var3)));
      ArrayList var9 = new ArrayList<>(this.cfgLore(var5 + "Description", Collections.emptyList()));
      var9.add("");
      boolean var10 = var2.equals(var4);
      if (var10) {
         var9.add(this.cfg("auction.menus.open-all.items.selected-line", "&8• &b&oIm Moment ausgewählt!"));
      } else {
         var9.add(this.cfg("auction.menus.open-all.items.click-line-1", "&8► &7&oKlicke, um die Items dieser"));
         var9.add(this.cfg("auction.menus.open-all.items.click-line-2", "  &7&oKategorie aufzulisten."));
      }

      var1.setItem(var6, this.item(var7, var8, var9, var10, 1));
   }

   private ItemStack sortItem(int var1) {
      String[] var2 = new String[]{"Erstelldatum", "Ablaufdatum", "Höchster Preis", "Niedrigster Preis"};
      ArrayList var3 = new ArrayList();

      for (int var4 = 0; var4 < 4; var4++) {
         var3.add(var4 == var1 ? "&7► &b" + var2[var4] : "&8• &7" + var2[var4]);
      }

      return this.item(Material.ANVIL, "&eSortiere Auktionen nach..", var3, false, 1);
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
   public void onClick(InventoryClickEvent var1) {
      if (var1.getWhoClicked() instanceof Player) {
         Player var2 = (Player)var1.getWhoClicked();
         Inventory var3 = var1.getView().getTopInventory();
         String var4 = this.id(var3);
         if (!var4.isEmpty()) {
            var1.setCancelled(true);
            if (var1.getClickedInventory() == var3) {
               int var5 = var1.getRawSlot();
               if (!Auction159Hooks.handleClick(this, var1, var2, var3, var4, var5)) {
                  this.click(var2);
                  if (var4.equals("main")) {
                     String var6 = "auction.menus.open-main.items.";
                     if (var5 == this.cfgSlot(var6 + "all-auctions.Slot", 2)) {
                        this.openAll(var2, "unsorted", 1);
                     } else if (var5 == this.cfgSlot(var6 + "own-auctions.Slot", 4)) {
                        this.openOwn(var2, "active");
                     } else if (var5 == this.cfgSlot(var6 + "history.Slot", 6)) {
                        this.openHistory(var2);
                     } else if (var5 == this.cfgSlot(var6 + "buy-slot.Slot", 23)) {
                        this.openSlotBuy(var2);
                     }
                  } else if (var4.equals("slotbuy")) {
                     String var13 = "auction.menus.open-slot-purchase.items.";
                     if (var5 == this.cfgSlot(var13 + "cancel.Slot", 0)) {
                        var2.closeInventory();
                     } else if (var5 == this.cfgSlot(var13 + "buy.Slot", 4)) {
                        this.buySlot(var2);
                     }
                  } else if (var4.equals("own")) {
                     String var14 = "auction.menus.open-own.items.";
                     if (var5 == this.cfgSlot(var14 + "back.Slot", 0)) {
                        this.openMain(var2);
                     } else if (var5 == this.cfgSlot(var14 + "active.Slot", 2)) {
                        this.openOwn(var2, "active");
                     } else if (var5 == this.cfgSlot(var14 + "expired.Slot", 3)) {
                        this.openOwn(var2, "expired");
                     } else if (var5 == this.cfgSlot(var14 + "sold.Slot", 5)) {
                        this.openOwn(var2, "sold");
                     } else if (var5 == this.cfgSlot(var14 + "deleted.Slot", 6)) {
                        this.openOwn(var2, "deleted");
                     }
                  } else if (var4.equals("history")) {
                     if (var5 == this.cfgSlot("auction.menus.open-history.items.back.Slot", 0)) {
                        this.openMain(var2);
                     }
                  } else if (var4.equals("all")) {
                     String var15 = "auction.menus.open-all.items.";
                     if (var5 == this.cfgSlot(var15 + "back.Slot", 0)) {
                        this.openMain(var2);
                     } else {
                        String[] var7 = new String[]{"unsorted", "blocks", "food", "equipment", "books", "jobs", "special", "furniture"};
                        boolean var8 = false;

                        for (String var12 : var7) {
                           if (var5 == this.cfgSlot(var15 + var12 + ".Slot", -99)) {
                              this.openAll(var2, var12, 1);
                              var8 = true;
                              break;
                           }
                        }

                        if (!var8) {
                           if (var5 == this.cfgSlot(var15 + "sort.Slot", 50)) {
                              int var16 = (this.sortMode.getOrDefault(var2.getUniqueId(), 0) + 1) % 4;
                              this.sortMode.put(var2.getUniqueId(), var16);
                              this.openAll(
                                 var2, this.allCategory.getOrDefault(var2.getUniqueId(), "unsorted"), this.allPage.getOrDefault(var2.getUniqueId(), 1)
                              );
                           } else if (var5 == this.cfgSlot(var15 + "previous.Slot", 45)) {
                              int var17 = Math.max(1, this.allPage.getOrDefault(var2.getUniqueId(), 1) - 1);
                              this.openAll(var2, this.allCategory.getOrDefault(var2.getUniqueId(), "unsorted"), var17);
                           } else if (var5 == this.cfgSlot(var15 + "next.Slot", 53)) {
                              int var18 = this.allPage.getOrDefault(var2.getUniqueId(), 1) + 1;
                              this.openAll(var2, this.allCategory.getOrDefault(var2.getUniqueId(), "unsorted"), var18);
                           } else if (var5 == this.cfgSlot(var15 + "search.Slot", 48)) {
                              AuctionSearchBridge158.begin(this.original, var2);
                              this.openOriginalSearch(var2);
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
   public void onDrag(InventoryDragEvent var1) {
      if (!this.id(var1.getView().getTopInventory()).isEmpty()) {
         var1.setCancelled(true);
      }
   }

   @EventHandler
   public void onClose(InventoryCloseEvent var1) {
   }

   private void openOriginalSearch(Player var1) {
      if (this.original != null) {
         try {
            Method var2 = this.original.getClass().getDeclaredMethod("openSearch", Player.class, String.class);
            var2.setAccessible(true);
            GuiSkin490.invoke(var2, this.original, new Object[]{var1, ""});
         } catch (Throwable var3) {
         }
      }
   }

   private int count(String var1) {
      return this.plugin.getConfig().getInt("auction.menus.dynamic-counts." + var1, 0);
   }

   private int bought(Player var1) {
      return this.plugin.getConfig().getInt("auction.purchased-slots." + var1.getUniqueId(), 0);
   }

   private long slotPrice(int var1) {
      return 20000L + Math.max(0, var1) * 10000L;
   }

   private int rankSlots(Player var1) {
      if (var1.isOp()) {
         return 100;
      }

      String[] var2 = new String[]{
         "op",
         "admin",
         "administrator",
         "developer",
         "dev",
         "moderatorplus",
         "modplus",
         "moderator",
         "mod",
         "supporterplus",
         "supportplus",
         "supporter",
         "support",
         "jrsupporter",
         "juniorsupporter",
         "builder",
         "streamer",
         "youtuber",
         "youtube",
         "legend",
         "legende",
         "platin",
         "platinum",
         "hero"
      };
      int[] var3 = new int[]{100, 50, 50, 50, 50, 35, 35, 35, 35, 35, 35, 35, 35, 35, 35, 30, 25, 25, 25, 20, 20, 20, 20, 8};

      for (int var4 = 0; var4 < var2.length; var4++) {
         if (var1.hasPermission("group." + var2[var4]) || var1.hasPermission("luckperms.group." + var2[var4]) || var1.hasPermission("rank." + var2[var4])) {
            return var3[var4];
         }
      }

      return 5;
   }

   private String rankColor(Player var1) {
      return Auction159Hooks.rankColor(var1);
   }

   private ItemStack item(Material var1, String var2, List<String> var3, boolean var4, int var5) {
      ItemStack var6 = new ItemStack(var1);
      ItemMeta var7 = var6.getItemMeta();
      if (var7 != null) {
         var7.setDisplayName(this.color(var2));
         ArrayList var8 = new ArrayList();

         for (String var10 : var3) {
            var8.add(this.color(var10));
         }

         var7.setLore(var8.isEmpty() ? null : var8);
         if (var4) {
            var7.addEnchant(Enchantment.UNBREAKING, 1, true);
            var7.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ENCHANTS});
         }

         var6.setItemMeta(var7);
      }

      if (var5 > 1) {
         var6.setAmount(var5);
      }

      return (ItemStack)GuiSkin490.icon(var6, "de/maxzwo/tpodcore/AuctionClean152", -1);
   }

   private ItemStack head(String var1, String var2, List<String> var3, boolean var4) {
      ItemStack var5 = this.item(Material.PLAYER_HEAD, var2, var3, var4, 1);
      HeadValueCompat.apply(var5, var1);
      return var5;
   }

   private Material material(String var1, Material var2) {
      try {
         return Material.valueOf(var1.toUpperCase(Locale.ROOT));
      } catch (Throwable var4) {
         return var2;
      }
   }

   private void click(Player var1) {
      try {
         Sound var2 = Sound.valueOf(this.cfg("auction.sounds.click.sound", "UI_BUTTON_CLICK"));
         float var3 = (float)this.plugin.getConfig().getDouble("auction.sounds.click.volume", 0.2);
         float var4 = (float)this.plugin.getConfig().getDouble("auction.sounds.click.pitch", 1.25);
         var1.playSound(var1.getLocation(), var2, var3, var4);
      } catch (Throwable var6) {
         try {
            var1.playSound(var1.getLocation(), Sound.UI_BUTTON_CLICK, 0.2F, 1.25F);
         } catch (Throwable var5) {
         }
      }
   }

   private void pling(Player var1) {
      try {
         Sound var2 = Sound.valueOf(this.cfg("auction.sounds.upgrade.sound", "BLOCK_NOTE_BLOCK_PLING"));
         float var3 = (float)this.plugin.getConfig().getDouble("auction.sounds.upgrade.volume", 0.55);
         float var4 = (float)this.plugin.getConfig().getDouble("auction.sounds.upgrade.pitch", 1.75);
         var1.playSound(var1.getLocation(), var2, var3, var4);
      } catch (Throwable var5) {
      }
   }

   private String fmt(long var1) {
      return String.format(Locale.GERMANY, "%,d", var1).replace(' ', '.');
   }

   private String replace(String var1, Map<String, String> var2) {
      String var3 = var1;

      for (Entry var5 : var2.entrySet()) {
         var3 = var3.replace((CharSequence)var5.getKey(), (CharSequence)var5.getValue());
      }

      return var3;
   }

   private List<String> replace(List<String> var1, Map<String, String> var2) {
      ArrayList var3 = new ArrayList();

      for (String var5 : var1) {
         var3.add(this.replace(var5, var2));
      }

      return var3;
   }

   private String color(String var1) {
      if (var1 == null) {
         return "";
      }

      Matcher var2 = HEX.matcher(var1);
      StringBuffer var3 = new StringBuffer();

      while (var2.find()) {
         String var4 = var2.group(1);
         StringBuilder var5 = new StringBuilder("§x");

         for (char var9 : var4.toCharArray()) {
            var5.append('§').append(var9);
         }

         var2.appendReplacement(var3, Matcher.quoteReplacement(var5.toString()));
      }

      var2.appendTail(var3);
      return ChatColor.translateAlternateColorCodes('&', var3.toString());
   }

   private static final class Holder implements InventoryHolder {
      final String id;
      Inventory inv;

      Holder(String var1) {
         this.id = var1;
      }

      public Inventory getInventory() {
         return this.inv;
      }
   }
}
