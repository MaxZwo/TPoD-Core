package de.maxzwo.tpodcore;

import java.lang.reflect.Array;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Auction167 {
   private static Auction167 INSTANCE;
   private final Object plugin;
   private final ClassLoader cl;
   private final List<Object> keep = new ArrayList<>();
   private Object commandProxy;
   private final Map<UUID, String> menu = new ConcurrentHashMap<>();
   private final Map<UUID, String> ownState = new ConcurrentHashMap<>();
   private final Map<UUID, String> allCategory = new ConcurrentHashMap<>();
   private final Map<UUID, Integer> allPage = new ConcurrentHashMap<>();
   private final Map<UUID, Integer> sortMode = new ConcurrentHashMap<>();
   private final Map<UUID, String> searchTerm = new ConcurrentHashMap<>();
   private final Map<UUID, Auction167.Pending> pending = new ConcurrentHashMap<>();
   private final Map<UUID, Integer> detailAuction = new ConcurrentHashMap<>();
   private final Map<UUID, Integer> confirmBuyAuction = new ConcurrentHashMap<>();
   private final Map<UUID, Integer> confirmDeleteAuction = new ConcurrentHashMap<>();
   private final Map<UUID, Map<Integer, Integer>> displaySlots = new ConcurrentHashMap<>();
   private final Set<UUID> searching = ConcurrentHashMap.newKeySet();
   private final Set<UUID> suppressClose = ConcurrentHashMap.newKeySet();
   private static final String[] CATS = new String[]{"unsorted", "blocks", "food", "equipment", "books", "jobs", "special", "furniture"};
   private static final String[] SORTS = new String[]{"Erstelldatum", "Ablaufdatum", "Höchster Preis", "Niedrigster Preis"};
   private static final Pattern LEGACY = Pattern.compile("(?i)§[0-9A-FK-OR]");
   private static final Pattern HEX = Pattern.compile("(?i)#([0-9A-F]{6})");
   private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd.MM.yyyy, HH:mm 'Uhr'");
   private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm 'Uhr'");
   private static final DecimalFormat NUM;
   private static final Map<Integer, Integer> DISPLAY_IDS = new ConcurrentHashMap<>();

   private Auction167(Object var1) {
      this.plugin = var1;
      this.cl = var1.getClass().getClassLoader();
   }

   public static void start(Object var0) {
      try {
         INSTANCE = new Auction167(var0);
         INSTANCE.migrate();
         INSTANCE.removeOldAuctionListeners();
         INSTANCE.installCommand();
         INSTANCE.registerEvents();
         INSTANCE.startTicker();
         INSTANCE.log("Auction167 aktiv: Auction-System 1.0.167 geladen.");
      } catch (Throwable var4) {
         Throwable var1 = var4;

         try {
            INSTANCE.log("Auction167 Startfehler: " + root(var1));
         } catch (Throwable var3) {
         }
      }
   }

   private void removeOldAuctionListeners() {
      try {
         Class var1 = this.cls("org.bukkit.event.HandlerList");
         Object var2 = invokeStatic(var1, "getRegisteredListeners", this.plugin);
         ArrayList var3 = new ArrayList();
         if (var2 != null && var2.getClass().isArray()) {
            int var11 = Array.getLength(var2);

            for (int var13 = 0; var13 < var11; var13++) {
               var3.add(Array.get(var2, var13));
            }
         } else if (var2 instanceof Iterable) {
            for (Object var6 : (Iterable)var2) {
               var3.add(var6);
            }
         }

         Set var10 = Collections.newSetFromMap(new IdentityHashMap());

         for (Object var14 : var3) {
            Object var7 = invoke(var14, "getListener");
            if (var7 != null && var10.add(var7)) {
               String var8 = var7.getClass().getName();
               if (var8.equals("de.maxzwo.tpodcore.AuctionModule")
                  || var8.equals("de.maxzwo.tpodcore.AuctionClean152")
                  || var8.startsWith("de.maxzwo.tpodcore.Auction15")
                  || var8.startsWith("de.maxzwo.tpodcore.Auction16")) {
                  invokeStatic(var1, "unregisterAll", var7);
               }
            }
         }
      } catch (Throwable var9) {
         "Alte Auction-Listener konnten nicht vollstaendig entfernt werden: " + root(var9);
      }
   }

   private void installCommand() throws Exception {
      Object var1 = invoke(this.plugin, "getCommand", "auction");
      if (var1 != null) {
         Class var2 = this.cls("org.bukkit.command.CommandExecutor");
         this.commandProxy = SafeProxy329.newProxyInstance(var2.getClassLoader(), new Class[]{var2}, (var1x, var2x, var3x) -> {
            if (var2x.getName().equals("onCommand") && var3x != null && var3x.length == 4) {
               Object var4x = var3x[0];
               String var5x = String.valueOf(var3x[2]);
               String[] var6 = (String[])var3x[3];
               return this.onCommand(var4x, var5x, var6);
            } else {
               return defaultValue(var2x.getReturnType());
            }
         });
         invoke(var1, "setExecutor", this.commandProxy);
         this.keep.add(this.commandProxy);

         try {
            Class var3 = this.cls("org.bukkit.command.TabCompleter");
            Object var4 = SafeProxy329.newProxyInstance(var3.getClassLoader(), new Class[]{var3}, (var0, var1x, var2x) -> {
               if (var1x.getName().equals("onTabComplete") && var2x != null && var2x.length == 4) {
                  String[] var3x = (String[])var2x[3];
                  if (var3x.length == 1) {
                     String var4x = var3x[0].toLowerCase(Locale.ROOT);
                     ArrayList var5x = new ArrayList();

                     for (String var7 : List.of("create", "history", "list", "mylist", "search")) {
                        if (var7.startsWith(var4x)) {
                           var5x.add(var7);
                        }
                     }

                     return var5x;
                  } else {
                     return Collections.emptyList();
                  }
               } else {
                  return defaultValue(var1x.getReturnType());
               }
            });
            invoke(var1, "setTabCompleter", var4);
            this.keep.add(var4);
         } catch (Throwable var5) {
         }
      }
   }

   private void registerEvents() throws Exception {
      this.register("org.bukkit.event.inventory.InventoryClickEvent", "HIGHEST", false, this::onClick);
      this.register("org.bukkit.event.inventory.InventoryDragEvent", "HIGHEST", false, this::onDrag);
      this.register("org.bukkit.event.inventory.InventoryCloseEvent", "MONITOR", false, this::onClose);
      this.register("org.bukkit.event.player.AsyncPlayerChatEvent", "HIGHEST", false, this::onChat);
      this.register("org.bukkit.event.player.PlayerQuitEvent", "MONITOR", false, this::onQuit);
   }

   private void register(String var1, String var2, boolean var3, Auction167.EventFn var4) throws Exception {
      Class var5 = this.cls(var1);
      Class var6 = this.cls("org.bukkit.event.Listener");
      Class var7 = this.cls("org.bukkit.plugin.EventExecutor");
      Class var8 = this.cls("org.bukkit.event.EventPriority");
      Class var9 = this.cls("org.bukkit.plugin.Plugin");
      Object var10 = SafeProxy329.newProxyInstance(var6.getClassLoader(), new Class[]{var6}, (var0, var1x, var2x) -> defaultValue(var1x.getReturnType()));
      Object var11 = SafeProxy329.newProxyInstance(var7.getClassLoader(), new Class[]{var7}, (var3x, var4x, var5x) -> {
         if (var4x.getName().equals("execute") && var5x != null && var5x.length >= 2) {
            try {
               var4.run(var5x[1]);
            } catch (Throwable var7x) {
               this.log("Eventfehler " + var1 + ": " + root(var7x));
            }
         }

         return defaultValue(var4x.getReturnType());
      });
      Enum var12 = Enum.valueOf(var8.asSubclass(Enum.class), var2);
      Object var13 = invokeStatic(this.cls("org.bukkit.Bukkit"), "getPluginManager");
      Method var14 = var13.getClass().getMethod("registerEvent", Class.class, var6, var8, var7, var9, boolean.class);
      GuiSkin490.invoke(var14, var13, new Object[]{var5, var10, var12, var11, this.plugin, var3});
      this.keep.add(var10);
      this.keep.add(var11);
   }

   private boolean onCommand(Object var1, String var2, String[] var3) {
      if (ProfileActions478.auctionCommand(this, var1, var3)) {
         return true;
      }

      if (!this.isPlayer(var1)) {
         this.send(var1, "&cNur für Spieler!");
         return true;
      }

      Object var4 = var1;

      try {
         if (var3.length == 0) {
            this.openMain(var4);
            return true;
         }

         String var5 = var3[0].toLowerCase(Locale.ROOT);
         switch (var5) {
            case "create":
               if (var3.length != 2) {
                  this.send(var4, "&cBenutze: &7'/auction create (Preis)'");
                  return true;
               } else {
                  long var11 = this.parsePrice(var3[1]);
                  if (var11 <= 0L) {
                     this.send(var4, "&cBitte gib einen gültigen Preis an.");
                     return true;
                  } else if (var11 < 100L) {
                     this.send(var4, "&cDer Preis einer Auktion muss mindestens &e100 ⛂ &cbetragen!");
                     return true;
                  } else {
                     if (var11 > 100000000L) {
                        this.send(var4, "&cDer Preis einer Auktion darf nicht mehr als &e100.000.000 ⛂ &cbetragen!");
                        return true;
                     }

                     this.beginCreate(var4, var11);
                     return true;
                  }
               }
            case "history":
               this.openHistory(var4);
               return true;
            case "list":
               this.sortMode.put(this.uuid(var4), 0);
               this.openAll(var4, "unsorted", 1, null);
               return true;
            case "mylist":
               this.openOwn(var4, var3.length <= 1 || !var3[1].equalsIgnoreCase("sold") && !var3[1].equalsIgnoreCase("verkauft") ? "active" : "sold");
               return true;
            case "search":
               if (var3.length < 2) {
                  this.send(var4, "&cBenutze: &7'/auction search (Name)'");
                  return true;
               }

               String var8 = String.join(" ", Arrays.copyOfRange(var3, 1, var3.length)).trim();
               this.openAll(var4, "unsorted", 1, var8);
               return true;
            default:
               this.send(var4, "&cBenutze: &7'/auction (create|history|list|mylist|search)'");
               return true;
         }
      } catch (Throwable var10) {
         this.log("Commandfehler: " + root(var10));
         return true;
      }
   }

   private void openMain(Object var1) throws Exception {
      this.refreshExpired();
      Object var2 = this.inventory(27, this.cfgStr("auction.menus.open-main.Title", "&6&l          Auktionen"));
      Map var3 = this.mainPlaceholders(var1);
      this.setConfigItem(var2, "auction.menus.open-main.items.all-auctions", var3);
      this.setConfigItem(var2, "auction.menus.open-main.items.own-auctions", var3);
      this.setConfigItem(var2, "auction.menus.open-main.items.history", var3);
      this.setConfigItem(var2, "auction.menus.open-main.items.create-info", var3);
      this.setConfigItem(var2, "auction.menus.open-main.items.slot-info", var3);
      this.setConfigItem(var2, "auction.menus.open-main.items.buy-slot", var3);
      this.fill(var2, 9, 17, "ORANGE_STAINED_GLASS_PANE");
      this.openTracked(var1, var2, "main");
   }

   private Map<String, String> mainPlaceholders(Object var1) {
      HashMap var2 = new HashMap();
      int var3 = this.countOwn(var1, "active");
      int var4 = this.boughtSlots(var1);
      int var5 = this.rankSlots(var1);
      int var6 = var5 + var4;
      var2.put("%all_auctions%", String.valueOf(this.activeAuctions(null).size()));
      var2.put("%own_auctions%", String.valueOf(var3));
      var2.put("%history_auctions%", String.valueOf(this.historyCount(var1)));
      var2.put("%rank_slots%", String.valueOf(var5));
      var2.put("%coin_slots%", String.valueOf(var4));
      var2.put("%quest_slots%", "0");
      var2.put("%total_slots%", String.valueOf(var6));
      var2.put("%next_total_slots%", String.valueOf(var6 + 1));
      var2.put("%next_coin_slots%", String.valueOf(var4 + 1));
      var2.put("%slot_price%", this.fmt(this.slotPrice(var4)));
      var2.put("%rank_color%", this.rankColor(var1));
      var2.put("%player%", this.name(var1));
      return var2;
   }

   private void openSlotBuy(Object var1) throws Exception {
      int var2 = this.boughtSlots(var1);
      long var3 = this.slotPrice(var2);
      Object var5 = this.hopperInventory(this.cfgStr("auction.menus.open-slot-purchase.Title", "&8 Weiteren Auktions-Slot kaufen?"));
      Map var6 = Map.of("%slot_price%", this.fmt(var3));
      this.setConfigItem(var5, "auction.menus.open-slot-purchase.items.cancel", var6);
      this.setConfigItem(var5, "auction.menus.open-slot-purchase.items.info", var6);
      this.setConfigItem(var5, "auction.menus.open-slot-purchase.items.buy", var6);
      this.openTracked(var1, var5, "slot-buy");
   }

   private void buySlot(Object var1) throws Exception {
      int var2 = this.boughtSlots(var1);
      long var3 = this.slotPrice(var2);
      if (!this.withdraw(var1, var3)) {
         this.selectedSound(var1);
      } else {
         this.cfgSet("auction.purchased-slots." + this.uuid(var1), var2 + 1);
         this.saveConfig();
         this.menu.remove(this.uuid(var1));
         this.suppressClose.add(this.uuid(var1));
         invoke(var1, "closeInventory");
         this.successSound(var1);
         this.sendTitle(var1, "&a✔", "&7&oWeiteren Auktions-Slot gekauft");
      }
   }

   private void beginCreate(Object var1, long var2) throws Exception {
      this.refreshExpired();
      int var4 = this.rankSlots(var1) + this.boughtSlots(var1);
      if (this.usedAuctionSlots(var1) >= var4) {
         this.sendSlotLimit(var1, var4);
      } else {
         Object var5 = invoke(var1, "getInventory");
         Object var6 = invoke(var5, "getItemInMainHand");
         if (var6 != null && !"AIR".equals(this.materialName(invoke(var6, "getType")))) {
            Object var7 = invoke(var6, "clone");
            invoke(var5, "setItemInMainHand", this.newItem("AIR", 1));
            Auction167.Pending var8 = new Auction167.Pending();
            var8.item = var7;
            var8.price = var2;
            var8.category = this.category(var7);
            var8.created = System.currentTimeMillis();
            this.pending.put(this.uuid(var1), var8);
            this.openDuration(var1, var8);
         } else {
            this.send(var1, "&cDu musst das Item, welches du verkaufen möchtest, in der Haupthand halten.");
         }
      }
   }

   private void openDuration(Object var1, Auction167.Pending var2) throws Exception {
      Object var3 = this.inventory(27, "&8  Wähle die Dauer der Auktion...");
      String var4 = this.categoryMat(var2.category);
      String var5 = this.categoryTitle(var2.category, false);
      this.setItem(var3, 2, this.makeItem(var4, var5, List.of("&8[&b&lℹ&8] &7&oDie Kategorie wird", "    &7&ovom Server definiert."), false, 1));
      this.setItem(var3, 4, this.cloneItem(var2.item));
      long var6 = Math.round(var2.price * 0.02);
      long var8 = var2.price - var6;
      this.setItem(
         var3,
         6,
         this.makeItem(
            "GOLD_INGOT",
            "&eFestgelegter Preis: &e&o" + this.fmt(var2.price) + " ⛂",
            List.of(
               "&8► &fDu erhältst bei Verkauf: &e" + this.fmt(var8) + " ⛂",
               "",
               "&8• &fBei jeder Auktion erhebt der",
               "  &fServer &c2% Steuern&f, bei deinem",
               "  &ffestgelegtem Preis sind dies",
               "  &c" + this.fmt(var6) + " ⛂&f.",
               "",
               "&8[&b&lℹ&8] &7&oDie Server-Steuer fällt erst",
               "    &7&obei erfolgtem Verkauf an."
            ),
            false,
            1
         )
      );
      this.fill(var3, 9, 17, "YELLOW_STAINED_GLASS_PANE");
      long[] var10000 = new long[]{21600000L, 43200000L, 86400000L, 259200000L, 604800000L};
      long[] var11 = new long[]{0L, 75L, 250L, 900L, 2500L};
      String[] var12 = new String[]{"6 Stunden", "12 Stunden", "1 Tag", "3 Tage", "1 Woche"};
      int[] var13 = new int[]{20, 21, 22, 23, 24};

      for (int var14 = 0; var14 < 5; var14++) {
         String var15 = var11[var14] == 0L ? "&a&lKOSTENLOS" : "&e&o" + this.fmt(var11[var14]) + " ⛂";
         this.setItem(
            var3,
            var13[var14],
            this.makeItem(
               "CLOCK",
               "&e" + var12[var14],
               List.of(
                  "&8► &fDeine Auktion wird für",
                  "  &e" + var12[var14] + " &ffür alle Spieler",
                  "  &fim Auktionshaus existieren.",
                  "",
                  "&8• &fPreis: " + var15,
                  "",
                  "&8[&b&lℹ&8] &7&oKlicke, um diese Dauer für",
                  "    &7&odie Auktion auszuwählen."
               ),
               false,
               1
            )
         );
      }

      this.openTrackedTransition(var1, var3, "create-duration");
   }

   private void chooseDuration(Object var1, int var2) throws Exception {
      Auction167.Pending var3 = this.pending.get(this.uuid(var1));
      if (var3 != null) {
         long[] var4 = new long[]{21600000L, 43200000L, 86400000L, 259200000L, 604800000L};
         long[] var5 = new long[]{0L, 75L, 250L, 900L, 2500L};
         String[] var6 = new String[]{"6 Stunden", "12 Stunden", "1 Tag", "3 Tage", "1 Woche"};
         var3.durationMs = var4[var2];
         var3.durationCost = var5[var2];
         var3.durationName = var6[var2];
         var3.expires = var3.created + var3.durationMs;
         this.openCreateConfirm(var1, var3);
      }
   }

   private void openCreateConfirm(Object var1, Auction167.Pending var2) throws Exception {
      AuctionUI168.openCreateConfirm(this, var1, var2);
   }

   private void confirmCreate(Object var1) throws Exception {
      UUID var2 = this.uuid(var1);
      Auction167.Pending var3 = this.pending.get(var2);
      if (var3 != null) {
         if (var3.durationCost > 0L && !this.withdraw(var1, var3.durationCost)) {
            this.send(var1, "&cDu hast nicht genügend Münzen für diese Auktionsdauer.");
         } else {
            int var4 = this.nextId();
            String var5 = "auction.data.items." + var4;
            this.cfgSet(var5 + ".owner-uuid", var2.toString());
            this.cfgSet(var5 + ".owner-name", this.name(var1));
            this.cfgSet(var5 + ".owner-color", this.rankColor(var1));
            this.cfgSet(var5 + ".price", var3.price);
            this.cfgSet(var5 + ".category", var3.category);
            this.cfgSet(var5 + ".status", "active");
            this.cfgSet(var5 + ".created", var3.created);
            this.cfgSet(var5 + ".expires", var3.expires);
            this.cfgSet(var5 + ".duration-name", var3.durationName);
            this.cfgSet(var5 + ".item", var3.item);
            this.cfgSet("auction.data.next-id", var4 + 1);
            this.saveConfig();
            this.pending.remove(var2);
            this.menu.remove(var2);
            this.suppressClose.add(var2);
            invoke(var1, "closeInventory");
            this.successSound(var1);
            this.sendTitle(var1, "&a✔", "&a&oAuktion erstellt!");
         }
      }
   }

   private void cancelCreate(Object var1, boolean var2) throws Exception {
      UUID var3 = this.uuid(var1);
      Auction167.Pending var4 = this.pending.remove(var3);
      if (var4 != null) {
         this.returnItem(var1, var4.item);
         this.menu.remove(var3);
         this.suppressClose.add(var3);

         try {
            invoke(var1, "closeInventory");
         } catch (Throwable var6) {
         }

         if (var2) {
            this.send(var1, "&cDu hast die Erstellung der Auktion abgebrochen!");
         }
      }
   }

   private void openAll(Object var1, String var2, int var3, String var4) throws Exception {
      this.refreshExpired();
      UUID var5 = this.uuid(var1);
      if (var2 == null) {
         var2 = this.allCategory.getOrDefault(var5, "unsorted");
      }

      this.allCategory.put(var5, var2);
      this.allPage.put(var5, Math.max(1, var3));
      if (var4 != null) {
         this.searchTerm.put(var5, var4);
      } else {
         this.searchTerm.remove(var5);
      }

      List var6 = this.activeAuctions(var4);
      if (var4 == null) {
         String var7 = var2;
         var6.removeIf(var1x -> !var7.equals(var1x.category));
      }

      this.sort(var6, this.sortMode.getOrDefault(var5, 0));
      byte var19 = 27;
      int var8 = Math.max(1, (var6.size() + var19 - 1) / var19);
      int var9 = var8;
      var3 = Math.min(Math.max(1, var3), var9);
      this.allPage.put(var5, var3);
      String var10 = var4 == null
         ? "&6Auktionen &8| " + this.categoryTitle(var2, false) + " &8<&6" + var3 + "&8/&8" + var9 + "&8>"
         : "&6Auktionssuche &8<&6" + var3 + "&8/&8" + var9 + "&8>";
      Object var11 = this.inventory(54, var10);
      this.setItem(var11, 0, this.makeItem("SPRUCE_DOOR", "&cZurück zur Übersicht", List.of(), false, 1));
      if (var4 == null) {
         for (int var12 = 0; var12 < CATS.length; var12++) {
            String var13 = CATS[var12];
            int var14 = this.activeCategoryCount(var13);
            boolean var15 = var13.equals(var2);
            ArrayList var16 = new ArrayList<>(this.categoryDesc(var13));
            var16.add("");
            if (var15) {
               var16.add("&8• &b&oIm Moment ausgewählt!");
            } else {
               var16.add("&8► &7&oKlicke, um die Items dieser");
               var16.add("  &7&oKategorie aufzulisten.");
            }

            this.setItem(
               var11,
               var12 + 1,
               this.makeItem(
                  this.categoryMat(var13),
                  this.categoryTitle(var13, true).replace("%count%", String.valueOf(var14)),
                  var16,
                  var15,
                  Math.max(1, Math.min(64, var14 == 0 ? 1 : var14))
               )
            );
         }
      }

      this.fill(var11, 9, 17, "ORANGE_STAINED_GLASS_PANE");
      int var20 = (var3 - 1) * var19;
      int var21 = Math.min(var6.size(), var20 + var19);
      int var22 = 18;
      HashMap var23 = new HashMap();

      for (int var24 = var20; var24 < var21; var24++) {
         Auction167.Auc var17 = (Auction167.Auc)var6.get(var24);
         var23.put(var22, var17.id);
         this.setItem(var11, var22++, this.auctionDisplay(var17, var1, false));
      }

      this.displaySlots.put(var5, var23);
      if (var3 > 1) {
         this.setItem(var11, 45, this.makeItem("ARROW", "&eZurück zur " + (var3 - 1) + ". Seite", List.of(), false, 1));
      }

      this.setItem(
         var11, 48, this.makeItem("OAK_SIGN", "&eNach Auktionen durchsuchen", var4 == null ? List.of() : List.of("&8► &fSuchbegriff: &e" + var4), false, 1)
      );
      this.setItem(var11, 50, this.sortItem(this.sortMode.getOrDefault(var5, 0)));
      if (var3 < var9) {
         this.setItem(var11, 53, this.makeItem("ARROW", "&eZur " + (var3 + 1) + ". Seite", List.of(), false, 1));
      }

      AuctionMenu317.apply(var11, var6);
      this.openTrackedTransition(var1, var11, "all");
      ProfileActions478.auctionMenu(this, var1, var4);
   }

   private Object sortItem(int var1) throws Exception {
      ArrayList var2 = new ArrayList();

      for (int var3 = 0; var3 < SORTS.length; var3++) {
         var2.add((var3 == var1 ? "&7► &b" : "&8• &7") + SORTS[var3]);
      }

      return this.makeItem("ANVIL", "&eSortiere Auktionen nach..", var2, false, 1);
   }

   private void beginSearch(Object var1) throws Exception {
      AuctionSearchDialog451.open(this, var1);
   }

   private void openOwn(Object var1, String var2) throws Exception {
      this.refreshExpired();
      UUID var3 = this.uuid(var1);
      this.ownState.put(var3, var2);

      String var4 = switch (var2) {
         case "sold" -> "&aVerkauft";
         case "expired" -> "&eVerfallen";
         case "deleted" -> "&cGelöscht";
         default -> "&bAktive";
      };
      Object var15 = this.inventory(54, "&6Auktionen &8| Eigene &8[" + var4 + "&8]");
      this.setItem(var15, 0, this.makeItem("SPRUCE_DOOR", "&cZurück zur Übersicht", List.of(), false, 1));
      int var16 = this.countOwn(var1, "active");
      int var7 = this.countOwn(var1, "sold");
      int var8 = this.countOwn(var1, "expired");
      int var9 = this.countOwn(var1, "deleted");
      this.putOwnHeader(var15, 2, "active", var16, var2.equals("active"));
      this.putOwnHeader(var15, 3, "sold", var7, var2.equals("sold"));
      this.putOwnHeader(var15, 5, "expired", var8, var2.equals("expired"));
      this.putOwnHeader(var15, 6, "deleted", var9, var2.equals("deleted"));

      this.fill(var15, 9, 17, switch (var2) {
         case "sold" -> "LIME_STAINED_GLASS_PANE";
         case "expired" -> "YELLOW_STAINED_GLASS_PANE";
         case "deleted" -> "RED_STAINED_GLASS_PANE";
         default -> "LIGHT_BLUE_STAINED_GLASS_PANE";
      });
      List var17 = this.ownAuctions(var1, var2);
      int var18 = 18;
      HashMap var12 = new HashMap();

      for (Auction167.Auc var14 : var17) {
         if (var18 >= 54) {
            break;
         }

         var12.put(var18, var14.id);
         this.setItem(var15, var18++, this.auctionDisplay(var14, var1, true));
      }

      if (var17.isEmpty()) {
         this.setItem(var15, 31, this.makeItem("BARRIER", "&cKeine Auktion gefunden...", List.of(), false, 1));
      }

      this.displaySlots.put(var3, var12);
      this.openTrackedTransition(var1, var15, "own");
   }

   private void putOwnHeader(Object var1, int var2, String var3, int var4, boolean var5) throws Exception {
      String var6;
      if (var4 == 0) {
         var6 = "GRAY_TERRACOTTA";
      } else if (var3.equals("active")) {
         var6 = "BEACON";
      } else if (var3.equals("sold")) {
         var6 = "EMERALD_BLOCK";
      } else if (var3.equals("expired")) {
         var6 = "CLOCK";
      } else {
         var6 = "GRAY_TERRACOTTA";
      }
      String var7 = switch (var3) {
         case "sold" -> "&aVerkaufte Auktionen &8[&e" + var4 + "&8]";
         case "expired" -> "&eVerfallene Auktionen &8[&e" + var4 + "&8]";
         case "deleted" -> "&cGelöschte Auktionen &8[&c" + var4 + "&8]";
         default -> "&bAktive Auktionen &8[&e" + var4 + "&8]";
      };

      String var11 = switch (var3) {
         case "sold" -> "  &fdie gekauft wurden.";
         case "expired" -> "  &fdie abgelaufen sind.";
         case "deleted" -> "  &fdie von Teamlern gelöscht wurden.";
         default -> "  &fdie im Moment noch laufen.";
      };
      ArrayList var13 = new ArrayList<>(List.of("&8► &fHier sind alle deine Auktionen,", var11, ""));
      if (var5) {
         var13.add("&8• &b&oIm Moment ausgewählt!");
      } else {
         var13.add("&8► &7&oKlicke, um die Items dieser");
         var13.add("  &7&oKategorie aufzulisten.");
      }

      this.setItem(var1, var2, this.makeItem(var6, var7, var13, var5, var4 > 0 ? Math.min(64, var4) : 1));
   }

   private void openDetail(Object var1, int var2) throws Exception {
      Auction167.Auc var3 = this.auction(var2);
      if (var3 != null && "active".equals(var3.status)) {
         this.detailAuction.put(this.uuid(var1), var2);
         boolean var4 = this.isShulkerBox(var3.item);
         Object var5 = this.inventory(var4 ? 54 : 27, "&6Auktion &8| &e#" + var2);
         this.setItem(var5, 0, this.makeItem("SPRUCE_DOOR", "&cZurück zur Übersicht aller Auktionen", List.of(), false, 1));
         Object var6 = this.cloneItem(var3.item);
         this.hideEnchantText(var6);
         this.setItem(var5, 4, var6);
         if (var4) {
            List var7 = this.shulkerContents(var3.item);

            for (int var8 = 0; var8 < Math.min(27, var7.size()); var8++) {
               Object var9 = var7.get(var8);
               if (var9 != null) {
                  try {
                     if ("AIR".equals(this.materialName(invoke(var9, "getType")))) {
                        continue;
                     }
                  } catch (Throwable var11) {
                  }

                  this.setItem(var5, 9 + var8, this.cloneItem(var9));
               }
            }

            this.fill(var5, 36, 44, "ORANGE_STAINED_GLASS_PANE");
            this.setItem(var5, 47, this.clockItem(var3));
            this.setItem(var5, 49, this.sellerHead(var3));
            this.setItem(
               var5,
               51,
               this.makeItem(
                  "LIME_DYE",
                  "&aAuktion kaufen",
                  List.of("&8► &fKlicke, um die Auktion", "  &fzu kaufen.", "", "&8• &fPreis: &e&o" + this.fmt(var3.price) + " ⛂"),
                  false,
                  1
               )
            );
         } else {
            this.fill(var5, 9, 17, "ORANGE_STAINED_GLASS_PANE");
            this.setItem(var5, 20, this.clockItem(var3));
            this.setItem(var5, 22, this.sellerHead(var3));
            this.setItem(
               var5,
               24,
               this.makeItem(
                  "LIME_DYE",
                  "&aAuktion kaufen",
                  List.of("&8► &fKlicke, um die Auktion", "  &fzu kaufen.", "", "&8• &fPreis: &e&o" + this.fmt(var3.price) + " ⛂"),
                  false,
                  1
               )
            );
         }

         this.openTrackedTransition(var1, var5, "detail");
      } else {
         this.send(var1, "&cDiese Auktion ist nicht mehr verfügbar.");
         this.openAll(
            var1,
            this.allCategory.getOrDefault(this.uuid(var1), "unsorted"),
            this.allPage.getOrDefault(this.uuid(var1), 1),
            this.searchTerm.get(this.uuid(var1))
         );
      }
   }

   private boolean isShulkerBox(Object var1) {
      try {
         return this.materialName(invoke(var1, "getType")).endsWith("SHULKER_BOX");
      } catch (Throwable var3) {
         return false;
      }
   }

   private List<Object> shulkerContents(Object var1) {
      ArrayList var2 = new ArrayList();

      try {
         Object var3 = invoke(var1, "getItemMeta");
         if (var3 == null) {
            return var2;
         }

         Object var4 = invoke(var3, "getBlockState");
         if (var4 == null) {
            return var2;
         }

         Object var5 = invoke(var4, "getInventory");
         Object var6 = invoke(var5, "getContents");
         if (var6 != null && var6.getClass().isArray()) {
            int var7 = Array.getLength(var6);

            for (int var8 = 0; var8 < var7; var8++) {
               var2.add(Array.get(var6, var8));
            }
         }
      } catch (Throwable var9) {
      }

      return var2;
   }

   private Object clockItem(Auction167.Auc var1) throws Exception {
      return this.makeItem(
         "CLOCK",
         "&eAuktion läuft ab in:",
         List.of("&8► &b" + this.remaining(var1.expires), "", "&8[&b&lℹ&8] &7&oErstellt: &e&o" + this.displayDate(var1.created)),
         false,
         1
      );
   }

   private Object sellerHead(Auction167.Auc var1) throws Exception {
      Object var2 = this.makeItem("PLAYER_HEAD", "&eVerkäufer: " + var1.ownerColor + var1.ownerName, List.of(), false, 1);

      try {
         Object var3 = invoke(var2, "getItemMeta");
         Object var4 = invokeStatic(this.cls("org.bukkit.Bukkit"), "getOfflinePlayer", UUID.fromString(var1.ownerUuid));
         invoke(var3, "setOwningPlayer", var4);
         invoke(var2, "setItemMeta", var3);
      } catch (Throwable var5) {
      }

      return var2;
   }

   private void openDeleteConfirm(Object var1, int var2) throws Exception {
      Auction167.Auc var3 = this.auction(var2);
      if (var3 != null && "active".equals(var3.status)) {
         this.confirmDeleteAuction.put(this.uuid(var1), var2);
         Object var4 = this.hopperInventory("&8          Auktion löschen?");
         this.setItem(var4, 0, this.makeItem("RED_DYE", "&cAuktion nicht löschen", List.of(), false, 1));
         Object var5 = this.cloneItem(var3.item);
         this.suppressGlint(var5);
         this.setItem(var4, 2, var5);
         this.setItem(
            var4,
            4,
            this.makeItem("LIME_DYE", "&cAuktion löschen", List.of("&8► &fDie Auktion wird gelöscht und du", "  &ferhältst dein Item zurück."), false, 1)
         );
         this.openTrackedTransition(var1, var4, "delete-confirm");
      } else {
         this.openOwn(var1, "active");
      }
   }

   private void confirmDelete(Object var1) throws Exception {
      UUID var2 = this.uuid(var1);
      Integer var3 = this.confirmDeleteAuction.remove(var2);
      if (var3 != null) {
         Auction167.Auc var4 = this.auction(var3);
         if (var4 != null && "active".equals(var4.status) && var2.toString().equals(var4.ownerUuid)) {
            this.returnItem(var1, var4.item);
            this.cfgSet("auction.data.items." + var3, null);
            this.saveConfig();
            this.menu.remove(var2);
            this.suppressClose.add(var2);

            try {
               invoke(var1, "closeInventory");
            } catch (Throwable var6) {
            }

            this.deleteSound(var1);
            this.sendTitle(var1, "&e&l✔", "&e&oAuktion erfolgreich gelöscht!");
            this.refreshOpenAuctionLists();
         } else {
            this.selectedSound(var1);
            this.openOwn(var1, "active");
         }
      }
   }

   private void openBuyConfirm(Object var1, int var2) throws Exception {
      Auction167.Auc var3 = this.auction(var2);
      if (var3 != null) {
         this.confirmBuyAuction.put(this.uuid(var1), var2);
         Object var4 = this.hopperInventory("&8           Auktion kaufen?");
         this.setItem(var4, 0, this.makeItem("RED_DYE", "&cAuktion nicht kaufen", List.of(), false, 1));
         Object var5 = this.cloneItem(var3.item);
         this.hideEnchantText(var5);
         this.setItem(var4, 2, var5);
         this.setItem(
            var4,
            4,
            this.makeItem(
               "LIME_DYE",
               "&aAuktion kaufen",
               List.of("&8► &fKlicke, um die Auktion", "  &fzu kaufen.", "", "&8• &fPreis: &e&o" + this.fmt(var3.price) + " ⛂"),
               false,
               1
            )
         );
         this.openTrackedTransition(var1, var4, "buy-confirm");
      }
   }

   private void confirmBuy(Object var1) throws Exception {
      UUID var2 = this.uuid(var1);
      Integer var3 = this.confirmBuyAuction.get(var2);
      if (var3 != null) {
         Auction167.Auc var4 = this.auction(var3);
         if (var4 != null && "active".equals(var4.status)) {
            if (var4.ownerUuid.equals(var2.toString())) {
               this.selectedSound(var1);
            } else if (!this.withdraw(var1, var4.price)) {
               this.selectedSound(var1);
            } else {
               long var5 = System.currentTimeMillis();
               long var7 = Math.round(var4.price * 0.02);
               long var9 = var4.price - var7;
               String var11 = "auction.data.items." + var3;
               this.cfgSet(var11 + ".status", "sold");
               this.cfgSet(var11 + ".buyer-uuid", var2.toString());
               this.cfgSet(var11 + ".buyer-name", this.name(var1));
               this.cfgSet(var11 + ".buyer-color", this.rankColor(var1));
               this.cfgSet(var11 + ".sold-at", var5);
               this.cfgSet(var11 + ".tax", var7);
               this.cfgSet(var11 + ".net-revenue", var9);
               this.cfgSet(var11 + ".payout-collected", false);
               this.saveConfig();
               this.giveItem(var1, var4.item);
               this.confirmBuyAuction.remove(var2);
               this.menu.remove(var2);
               this.suppressClose.add(var2);
               invoke(var1, "closeInventory");
               this.successSound(var1);
               this.sendTitle(var1, "&e&l✔", "&7&oKauf abgeschlossen!");
               this.notifySellerSold(var4, var1, var9);
               this.refreshOpenAuctionLists();
               int var12 = this.intv(invoke(var4.item, "getAmount"), 1);
               String var13 = this.chatItemName(var4);
               String var14 = var12 > 1 ? " &8[&7" + var12 + "x&8]" : "";
               this.send(var1, "&aDu hast erfolgreich das Item " + var13 + var14 + " &afür &e" + this.fmt(var4.price) + " ⛂ &aim Auktionshaus gekauft.");
            }
         } else {
            this.send(var1, "&cDiese Auktion ist nicht mehr verfügbar.");
         }
      }
   }

   private void collectSold(Object var1, Auction167.Auc var2) throws Exception {
      if ("sold".equals(var2.status) && !var2.payoutCollected) {
         this.deposit(var1, var2.netRevenue);
         String var3 = "auction.data.items." + var2.id;
         long var4 = System.currentTimeMillis();
         this.cfgSet(var3 + ".payout-collected", true);
         this.cfgSet(var3 + ".payout-at", var4);
         this.saveConfig();
         var2.payoutCollected = true;
         var2.payoutAt = var4;
         this.displaySlots.remove(this.uuid(var1));
         this.payoutSound(var1);
         this.openOwn(var1, "sold");
      }
   }

   private void openHistory(Object var1) throws Exception {
      List var2 = this.historyAuctions(var1);
      int var3 = Math.min(27, var2.size());
      Object var4 = this.inventory(45, "&6Auktionen &8| Historie &8<&6" + var3 + "&8/27&8>");
      this.setItem(var4, 0, this.makeItem("SPRUCE_DOOR", "&cZurück zur Übersicht", List.of(), false, 1));
      Object var5 = this.makeItem(
         "PLAYER_HEAD",
         "&eAuktionshistorie",
         List.of(
            "&8► &fHier siehst du deine letzten",
            "  &averkauften &foder &6gekauften",
            "  &fAuktionen.",
            "",
            "&8• &fIn deiner Historie werden maximal",
            "  &fdie letzten &e27 &averkauften &foder",
            "  &6gekauften &fAuktionen angezeigt.",
            "",
            "&8[&b&lℹ&8] &7&oEine Auktion gilt erst als verkauft,",
            "    &7&osobald der Ertrag abgeholt wurde."
         ),
         false,
         1
      );

      try {
         HeadValueCompat.apply(var5, this.cfgStr("auction.menus.open-history.items.info.HeadValue", ""));
      } catch (Throwable var8) {
      }

      this.setItem(var4, 4, var5);
      this.fill(var4, 9, 17, "ORANGE_STAINED_GLASS_PANE");
      if (var3 == 0) {
         this.setItem(var4, 31, this.makeItem("BARRIER", "&cKeine Auktion gefunden...", List.of(), false, 1));
      } else {
         int var6 = 18;

         for (int var7 = 0; var7 < var3 && var6 < 45; var7++) {
            this.setItem(var4, var6++, this.historyDisplay((Auction167.Auc)var2.get(var7), var1));
         }
      }

      this.openTrackedTransition(var1, var4, "history");
   }

   private void onClick(Object var1) throws Throwable {
      Object var2 = invoke(var1, "getWhoClicked");
      if (this.isPlayer(var2)) {
         UUID var3 = this.uuid(var2);
         String var4 = this.menu.get(var3);
         if (var4 != null) {
            invoke(var1, "setCancelled", true);
            int var5 = this.intv(invoke(var1, "getRawSlot"), -1);
            Object var6 = invoke(var1, "getClick");
            String var7 = var6 == null ? "" : String.valueOf(var6);
            Object var8 = invoke(invoke(var1, "getView"), "getTopInventory");
            int var9 = this.intv(invoke(var8, "getSize"), 0);
            if (var5 >= 0 && var5 < var9) {
               Object var10 = invoke(var8, "getItem", var5);
               if (var10 != null && !"AIR".equals(this.materialName(invoke(var10, "getType")))) {
                  switch (var4) {
                     case "main":
                        if (var5 == this.cfgInt("auction.menus.open-main.items.all-auctions.Slot", 2)) {
                           this.clickSound(var2);
                           this.sortMode.put(var3, 0);
                           this.openAll(var2, "unsorted", 1, null);
                        } else if (var5 == this.cfgInt("auction.menus.open-main.items.own-auctions.Slot", 4)) {
                           this.clickSound(var2);
                           this.openOwn(var2, "active");
                        } else if (var5 == this.cfgInt("auction.menus.open-main.items.history.Slot", 6)) {
                           this.clickSound(var2);
                           this.openHistory(var2);
                        } else if (var5 == this.cfgInt("auction.menus.open-main.items.buy-slot.Slot", 23)) {
                           this.clickSound(var2);
                           this.openSlotBuy(var2);
                        }
                        break;
                     case "slot-buy":
                        if (var5 == 0) {
                           this.clickSound(var2);
                           this.openMain(var2);
                        } else if (var5 == 4) {
                           this.clickSound(var2);
                           this.buySlot(var2);
                        }
                        break;
                     case "create-duration":
                        byte var22 = switch (var5) {
                           case 20 -> 0;
                           case 21 -> 1;
                           case 22 -> 2;
                           case 23 -> 3;
                           case 24 -> 4;
                           default -> -1;
                        };
                        if (var22 >= 0) {
                           this.clickSound(var2);
                           this.chooseDuration(var2, var22);
                        }
                        break;
                     case "create-confirm":
                        if (var5 == 0) {
                           this.clickSound(var2);
                           this.cancelCreate(var2, true);
                        } else if (var5 == 4) {
                           this.clickSound(var2);
                           this.confirmCreate(var2);
                        }
                        break;
                     case "all":
                        if (var5 == 0) {
                           this.clickSound(var2);
                           this.openMain(var2);
                        } else if (this.searchTerm.get(var3) == null && var5 >= 1 && var5 <= 8) {
                           String var21 = CATS[var5 - 1];
                           if (var21.equals(this.allCategory.getOrDefault(var3, "unsorted"))) {
                              this.selectedSound(var2);
                           } else {
                              this.clickSound(var2);
                              this.openAll(var2, var21, 1, null);
                           }
                        } else if (var5 >= 18 && var5 <= 44) {
                           Integer var20 = this.displaySlots.getOrDefault(var3, Collections.emptyMap()).get(var5);
                           if (var20 != null) {
                              Auction167.Auc var26 = this.auction(var20);
                              if (var26 != null && var3.toString().equals(var26.ownerUuid)) {
                                 this.selectedSound(var2);
                              } else {
                                 this.clickSound(var2);
                                 this.openDetail(var2, var20);
                              }
                           }
                        } else if (var5 == 45 && this.allPage.getOrDefault(var3, 1) > 1) {
                           this.clickSound(var2);
                           this.openAll(var2, this.allCategory.getOrDefault(var3, "unsorted"), this.allPage.get(var3) - 1, this.searchTerm.get(var3));
                        } else if (var5 == 53) {
                           int var18 = this.allPage.getOrDefault(var3, 1);
                           int var24 = this.maxPages(var2);
                           if (var18 < var24) {
                              this.clickSound(var2);
                              this.openAll(var2, this.allCategory.getOrDefault(var3, "unsorted"), var18 + 1, this.searchTerm.get(var3));
                           }
                        } else if (var5 == 48) {
                           this.clickSound(var2);
                           this.beginSearch(var2);
                        } else if (var5 == 50) {
                           int var19 = this.sortMode.getOrDefault(var3, 0);
                           int var25 = var7.contains("RIGHT") ? (var19 - 1 + SORTS.length) % SORTS.length : (var19 + 1) % SORTS.length;
                           this.sortMode.put(var3, var25);
                           this.clickSound(var2);
                           this.openAll(var2, this.allCategory.getOrDefault(var3, "unsorted"), 1, this.searchTerm.get(var3));
                        }
                        break;
                     case "own":
                        if (var5 == 0) {
                           this.clickSound(var2);
                           this.openMain(var2);
                        } else if (var5 == 2) {
                           if ("active".equals(this.ownState.get(var3))) {
                              this.selectedSound(var2);
                           } else {
                              this.clickSound(var2);
                              this.openOwn(var2, "active");
                           }
                        } else if (var5 == 3) {
                           if ("sold".equals(this.ownState.get(var3))) {
                              this.selectedSound(var2);
                           } else {
                              this.clickSound(var2);
                              this.openOwn(var2, "sold");
                           }
                        } else if (var5 == 5) {
                           if ("expired".equals(this.ownState.get(var3))) {
                              this.selectedSound(var2);
                           } else {
                              this.clickSound(var2);
                              this.openOwn(var2, "expired");
                           }
                        } else if (var5 == 6) {
                           if ("deleted".equals(this.ownState.get(var3))) {
                              this.selectedSound(var2);
                           } else {
                              this.clickSound(var2);
                              this.openOwn(var2, "deleted");
                           }
                        } else if (var5 >= 18) {
                           Integer var17 = this.displaySlots.getOrDefault(var3, Collections.emptyMap()).get(var5);
                           if (var17 != null) {
                              Auction167.Auc var23 = this.auction(var17);
                              if (var23 != null && "sold".equals(var23.status) && !var23.payoutCollected) {
                                 this.collectSold(var2, var23);
                              } else if (var23 != null && "active".equals(var23.status)) {
                                 this.clickSound(var2);
                                 this.openDeleteConfirm(var2, var17);
                              } else if (var23 != null && "expired".equals(var23.status)) {
                                 if (var7.contains("RIGHT")) {
                                    this.clickSound(var2);
                                    this.renewExpired(var2, var23);
                                 } else {
                                    this.clickSound(var2);
                                    this.collectExpired(var2, var23);
                                 }
                              }
                           }
                        }
                        break;
                     case "detail":
                        if (var5 == 0) {
                           this.clickSound(var2);
                           this.openAll(var2, this.allCategory.getOrDefault(var3, "unsorted"), this.allPage.getOrDefault(var3, 1), this.searchTerm.get(var3));
                        } else if (var5 == 24 || var5 == 51) {
                           Integer var16 = this.detailAuction.get(var3);
                           if (var16 != null) {
                              Auction167.Auc var14 = this.auction(var16);
                              if (var14 != null && var14.ownerUuid.equals(var3.toString())) {
                                 this.selectedSound(var2);
                              } else {
                                 this.clickSound(var2);
                                 this.openBuyConfirm(var2, var16);
                              }
                           }
                        }
                        break;
                     case "buy-confirm":
                        if (var5 == 0) {
                           this.clickSound(var2);
                           Integer var15 = this.confirmBuyAuction.remove(var3);
                           if (var15 != null) {
                              this.openDetail(var2, var15);
                           }
                        } else if (var5 == 4) {
                           this.clickSound(var2);
                           this.confirmBuy(var2);
                        }
                        break;
                     case "delete-confirm":
                        if (var5 == 0) {
                           this.clickSound(var2);
                           Integer var13 = this.confirmDeleteAuction.remove(var3);
                           if (var13 != null) {
                              this.openOwn(var2, "active");
                           }
                        } else if (var5 == 4) {
                           this.clickSound(var2);
                           this.confirmDelete(var2);
                        }
                        break;
                     case "history":
                        if (var5 == 0) {
                           this.clickSound(var2);
                           this.openMain(var2);
                        }
                  }
               }
            }
         }
      }
   }

   private void onDrag(Object var1) throws Throwable {
      Object var2 = invoke(var1, "getWhoClicked");
      if (this.isPlayer(var2) && this.menu.containsKey(this.uuid(var2))) {
         invoke(var1, "setCancelled", true);
      }
   }

   private void onClose(Object var1) throws Throwable {
      Object var2 = invoke(var1, "getPlayer");
      if (this.isPlayer(var2)) {
         UUID var3 = this.uuid(var2);
         if (!this.suppressClose.remove(var3)) {
            String var4 = this.menu.remove(var3);
            if (("create-duration".equals(var4) || "create-confirm".equals(var4)) && this.pending.containsKey(var3)) {
               Auction167.Pending var5 = this.pending.remove(var3);
               if (var5 != null) {
                  this.returnItem(var2, var5.item);
               }

               this.send(var2, "&cDu hast die Erstellung der Auktion abgebrochen!");
            }

            this.detailAuction.remove(var3);
            this.confirmBuyAuction.remove(var3);
            this.confirmDeleteAuction.remove(var3);
            this.displaySlots.remove(var3);
         }
      }
   }

   private void onChat(Object var1) throws Throwable {
      Object var2 = invoke(var1, "getPlayer");
      if (this.isPlayer(var2)) {
         UUID var3 = this.uuid(var2);
         if (this.searching.contains(var3)) {
            invoke(var1, "setCancelled", true);
            String var4 = String.valueOf(invoke(var1, "getMessage")).trim();
            this.searching.remove(var3);
            if (var4.equalsIgnoreCase("abbruch")) {
               this.runSync(() -> {
                  try {
                     this.openAll(var2, this.allCategory.getOrDefault(var3, "unsorted"), 1, null);
                  } catch (Throwable var4x) {
                  }
               });
            } else {
               this.runSync(() -> {
                  try {
                     this.openAll(var2, "unsorted", 1, var4);
                  } catch (Throwable var4x) {
                     this.log("Suchfehler: " + root(var4x));
                  }
               });
            }
         }
      }
   }

   private void onQuit(Object var1) throws Throwable {
      Object var2 = invoke(var1, "getPlayer");
      UUID var3 = this.uuid(var2);
      if (this.pending.containsKey(var3)) {
         this.returnItem(var2, this.pending.remove(var3).item);
      }

      this.menu.remove(var3);
      this.searching.remove(var3);
      this.confirmDeleteAuction.remove(var3);
   }

   private void startTicker() {
      this.runTimer(20L, 20L, () -> {
         try {
            for (Entry var2 : new ArrayList<>(this.detailAuction.entrySet())) {
               Object var3 = this.player((UUID)var2.getKey());
               if (var3 != null && "detail".equals(this.menu.get(var2.getKey()))) {
                  Auction167.Auc var4 = this.auction((Integer)var2.getValue());
                  if (var4 != null) {
                     Object var5 = this.currentTop(var3);
                     if (var5 != null) {
                        int var6 = this.intv(invoke(var5, "getSize"), 27);
                        this.setItem(var5, var6 >= 54 ? 47 : 20, this.clockItem(var4));
                     }
                  }
               }
            }

            this.refreshExpired();
         } catch (Throwable var7) {
         }
      });
   }

   private Auction167.Auc auction(int var1) {
      String var2 = "auction.data.items." + var1;
      Object var3 = this.cfgGet(var2 + ".item");
      if (var3 == null) {
         AuctionFurniture621.normalize(null);
         return null;
      } else {
         Auction167.Auc var4 = new Auction167.Auc();
         var4.id = var1;
         var4.item = var3;
         var4.ownerUuid = this.cfgStr(var2 + ".owner-uuid", "");
         var4.ownerName = this.cfgStr(var2 + ".owner-name", "Unbekannt");
         var4.ownerColor = this.cfgStr(var2 + ".owner-color", "&7");
         var4.category = this.cfgStr(var2 + ".category", "unsorted");
         var4.status = this.cfgStr(var2 + ".status", "active");
         var4.price = this.cfgLong(var2 + ".price", 0L);
         var4.created = this.cfgLong(var2 + ".created", 0L);
         var4.expires = this.cfgLong(var2 + ".expires", 0L);
         var4.buyerUuid = this.cfgStr(var2 + ".buyer-uuid", "");
         var4.buyerName = this.cfgStr(var2 + ".buyer-name", "");
         var4.buyerColor = this.cfgStr(var2 + ".buyer-color", "&7");
         var4.soldAt = this.cfgLong(var2 + ".sold-at", 0L);
         var4.tax = this.cfgLong(var2 + ".tax", 0L);
         var4.netRevenue = this.cfgLong(var2 + ".net-revenue", 0L);
         var4.payoutCollected = this.cfgBool(var2 + ".payout-collected", false);
         var4.payoutAt = this.cfgLong(var2 + ".payout-at", 0L);
         AuctionFurniture621.normalize(var4);
         return var4;
      }
   }

   private Set<String> auctionIds() {
      try {
         Object var1 = invoke(this.cfg(), "getConfigurationSection", "auction.data.items");
         if (var1 == null) {
            return Collections.emptySet();
         }

         Object var2 = invoke(var1, "getKeys", false);
         LinkedHashSet var3 = new LinkedHashSet();

         for (Object var5 : (Set)var2) {
            var3.add(String.valueOf(var5));
         }

         return var3;
      } catch (Throwable var6) {
         return Collections.emptySet();
      }
   }

   private List<Auction167.Auc> allAuctions() {
      ArrayList var1 = new ArrayList();

      for (String var3 : this.auctionIds()) {
         try {
            Auction167.Auc var4 = this.auction(Integer.parseInt(var3));
            if (var4 != null) {
               var1.add(var4);
            }
         } catch (Exception var5) {
         }
      }

      return var1;
   }

   private List<Auction167.Auc> activeAuctions(String var1) {
      List var10000 = ProfileActions478.ownerAuctions(this, var1);
      if (var10000 != null) {
         return var10000;
      }

      ArrayList var2 = new ArrayList();
      String var3 = var1 == null ? null : this.strip(var1).toLowerCase(Locale.ROOT);

      for (Auction167.Auc var5 : this.allAuctions()) {
         if ("active".equals(var5.status) && (var3 == null || this.searchText(var5).contains(var3))) {
            var2.add(var5);
         }
      }

      return var2;
   }

   private String searchText(Auction167.Auc var1) {
      StringBuilder var2 = new StringBuilder();
      var2.append(this.prettyMaterial(var1.item)).append(' ');

      try {
         Object var3 = invoke(var1.item, "getItemMeta");
         if (var3 != null) {
            Object var4 = invoke(var3, "getDisplayName");
            if (var4 != null) {
               var2.append(this.strip(String.valueOf(var4))).append(' ');
            }

            Object var5 = invoke(var3, "getLore");
            if (var5 instanceof List) {
               for (Object var8 : (List)var5) {
                  var2.append(this.strip(String.valueOf(var8))).append(' ');
               }
            }
         }
      } catch (Throwable var9) {
      }

      return var2.toString().toLowerCase(Locale.ROOT);
   }

   private List<Auction167.Auc> ownAuctions(Object var1, String var2) {
      String var3 = this.uuid(var1).toString();
      ArrayList var4 = new ArrayList();

      for (Auction167.Auc var6 : this.allAuctions()) {
         if (var3.equals(var6.ownerUuid) && var2.equals(var6.status) && (!"sold".equals(var2) || !var6.payoutCollected)) {
            var4.add(var6);
         }
      }

      var4.sort(Comparator.<Auction167.Auc>comparingLong(var0 -> var0.created).reversed());
      return var4;
   }

   private List<Auction167.Auc> historyAuctions(Object var1) {
      String var2 = this.uuid(var1).toString();
      ArrayList var3 = new ArrayList();

      for (Auction167.Auc var5 : this.allAuctions()) {
         if (var2.equals(var5.ownerUuid) && var5.payoutCollected || var2.equals(var5.buyerUuid) && "sold".equals(var5.status)) {
            var3.add(var5);
         }
      }

      var3.sort(Comparator.<Auction167.Auc>comparingLong(var0 -> Math.max(var0.soldAt, var0.payoutAt)).reversed());
      return var3;
   }

   private int historyCount(Object var1) {
      return Math.min(27, this.historyAuctions(var1).size());
   }

   private int countOwn(Object var1, String var2) {
      return this.ownAuctions(var1, var2).size();
   }

   private int usedAuctionSlots(Object var1) {
      String var2 = this.uuid(var1).toString();
      int var3 = 0;

      for (Auction167.Auc var5 : this.allAuctions()) {
         if (var2.equals(var5.ownerUuid)
            && (
               "active".equals(var5.status)
                  || "expired".equals(var5.status)
                  || "deleted".equals(var5.status)
                  || "sold".equals(var5.status) && !var5.payoutCollected
            )) {
            var3++;
         }
      }

      return var3;
   }

   private int activeCategoryCount(String var1) {
      int var2 = 0;

      for (Auction167.Auc var4 : this.activeAuctions(null)) {
         if (var1.equals(var4.category)) {
            var2++;
         }
      }

      return var2;
   }

   private void sort(List<Auction167.Auc> var1, int var2) {
      switch (var2) {
         case 1:
            var1.sort(Comparator.comparingLong(var0 -> var0.expires));
            break;
         case 2:
            var1.sort(Comparator.<Auction167.Auc>comparingLong(var0 -> var0.price).reversed());
            break;
         case 3:
            var1.sort(Comparator.comparingLong(var0 -> var0.price));
            break;
         default:
            var1.sort(Comparator.<Auction167.Auc>comparingLong(var0 -> var0.created).reversed());
      }
   }

   private int maxPages(Object var1) {
      String var2 = this.searchTerm.get(this.uuid(var1));
      String var3 = this.allCategory.getOrDefault(this.uuid(var1), "unsorted");
      int var4 = 0;

      for (Auction167.Auc var6 : this.activeAuctions(var2)) {
         if (var2 != null || var3.equals(var6.category)) {
            var4++;
         }
      }

      return Math.max(1, (var4 + 26) / 27);
   }

   private void refreshExpired() {
      long var1 = System.currentTimeMillis();
      boolean var3 = false;

      for (Auction167.Auc var5 : this.allAuctions()) {
         if ("active".equals(var5.status) && var5.expires > 0L && var5.expires <= var1) {
            this.cfgSet("auction.data.items." + var5.id + ".status", "expired");
            var3 = true;
         }
      }

      if (var3) {
         this.saveConfig();
      }
   }

   private Object auctionDisplay(Auction167.Auc var1, Object var2, boolean var3) throws Exception {
      Object var4 = this.cloneItem(var1.item);
      this.hideEnchantText(var4);
      Object var5 = invoke(var4, "getItemMeta");
      ArrayList var6 = new ArrayList();
      var6.add("&8&m------------------");
      if (var3 && "sold".equals(var1.status) && !var1.payoutCollected) {
         var6.add("&8• &fFestgelegter Preis: &e&o" + this.fmt(var1.price) + " ⛂");
         var6.add("&8• &fErtrag: &a&o" + this.fmt(var1.netRevenue) + " ⛂ &8(&c-" + this.fmt(var1.tax) + " ⛂ Steuern&8)");
         var6.add("&8• &fErstelldatum: &b&o" + this.displayDate(var1.created));
         var6.add("&8• &fKaufdatum: &a" + this.displayDate(var1.soldAt));
         var6.add("");
         var6.add("&8• &7&o*Linksklick* &7um den Ertrag &aauszuzahlen");
      } else if (var3 && "expired".equals(var1.status)) {
         var6.add("&8• &fPreis: &e&o" + this.fmt(var1.price) + " ⛂");
         var6.add("&8• &fErstelldatum: &b&o" + this.displayDate(var1.created));
         var6.add("&8• &fAblaufdatum: &b&o" + this.displayDate(var1.expires));
         var6.add("");
         var6.add("&8• &7&o*Linksklick* &7für &eItemabholung");
         var6.add("&8• &7&o*Rechtsklick* &7für &aVerlängerung");
      } else {
         var6.add("&8• &fPreis: &e&o" + this.fmt(var1.price) + " ⛂");
         if ("active".equals(var1.status)) {
            var6.add("&8• &fLäuft ab in: &b" + this.remaining(var1.expires));
         }

         var6.add("&8• &fErstelldatum: &b&o" + this.displayDate(var1.created));
         var6.add("");
         if (var3 && "active".equals(var1.status)) {
            var6.add("&8• &7&o*Linksklick* &7zum &cLöschen");
         } else if (var1.ownerUuid.equals(this.uuid(var2).toString())) {
            var6.add("&8[&b&lℹ&8] &7&oDiese Auktion gehört dir!");
         } else {
            var6.add("&8• &7&o*Linksklick*  &7zum &eAnsehen");
         }
      }

      this.setLore(var5, var6);
      invoke(var4, "setItemMeta", var5);
      this.tagAuction(var5, var4, var1.id);
      return var4;
   }

   private Object historyDisplay(Auction167.Auc var1, Object var2) throws Exception {
      Object var3 = this.cloneItem(var1.item);
      this.hideEnchantText(var3);
      Object var4 = invoke(var3, "getItemMeta");
      ArrayList var5 = new ArrayList();
      var5.add("&8&m------------------");
      boolean var6 = this.uuid(var2).toString().equals(var1.ownerUuid);
      if (var6) {
         var5.add("&8► &a&lVERKAUFT &7an " + this.cc(var1.buyerColor + var1.buyerName) + "&7.");
         var5.add("");
         var5.add("&8• &7Auktion ID: &e#" + var1.id);
         var5.add("&8• &7Festgelegter Preis: &e&o" + this.fmt(var1.price) + " ⛂");
         var5.add("&8• &7Erstelldatum: &b&o" + this.displayDate(var1.created));
         var5.add("");
         var5.add("&8• &7Ertrag: &a&o" + this.fmt(var1.netRevenue) + " ⛂ &8(&c-" + this.fmt(var1.tax) + " ⛂ Steuer&8)");
         var5.add(" &8• &7Auszahlung des Ertrags: &2&o" + this.displayDate(var1.payoutAt));
         var5.add("&8• &7Verkaufsdatum: &a" + this.displayDate(var1.soldAt));
      } else {
         var5.add("&8► &6&lGEKAUFT &7von " + this.cc(var1.ownerColor + var1.ownerName) + "&7.");
         var5.add("");
         var5.add("&8• &7Auktion ID: &e#" + var1.id);
         var5.add("&8• &7Bezahlter Preis: &e&o" + this.fmt(var1.price) + " ⛂");
         var5.add("&8• &7Kaufdatum: &6" + this.displayDate(var1.soldAt));
      }

      this.setLore(var4, var5);
      invoke(var3, "setItemMeta", var4);
      return var3;
   }

   private void tagAuction(Object var1, Object var2, int var3) {
      try {
         String var4 = String.valueOf(invoke(var1, "getDisplayName"));
         if (var4 == null) {
            var4 = "";
         }
      } catch (Throwable var5) {
      }

      DISPLAY_IDS.put(System.identityHashCode(var2), var3);
   }

   private Integer idAtDisplay(Object var1) {
      Integer var2 = DISPLAY_IDS.get(System.identityHashCode(var1));
      if (var2 != null) {
         return var2;
      }

      try {
         Object var3 = invoke(var1, "getItemMeta");
         Object var4 = invoke(var3, "getLore");
         if (var4 instanceof List) {
            for (Object var7 : (List)var4) {
               String var8 = this.strip(String.valueOf(var7));
               int var9 = var8.indexOf("Auktion ID: #");
               if (var9 >= 0) {
                  return Integer.parseInt(var8.substring(var9 + 13).trim());
               }
            }
         }
      } catch (Throwable var10) {
      }

      return null;
   }

   private String category(Object var1) {
      if (AuctionFurniture621.furniture(var1)) {
         return "furniture";
      }

      try {
         Object var2 = invoke(var1, "getType");
         String var3 = this.materialName(var2);
         if (var3.endsWith("SHULKER_BOX")) {
            return "blocks";
         } else if (var3.equals("END_PORTAL_FRAME") || var3.equals("DRAGON_EGG")) {
            return "special";
         } else if (this.hasColoredName(var1)) {
            return "special";
         } else if (this.isBlock(var2)) {
            return "blocks";
         } else if (this.isEdible(var2)) {
            return "food";
         } else if (var3.equals("ENCHANTED_BOOK")) {
            return "books";
         } else {
            return this.isEquipment(var3) ? "equipment" : "unsorted";
         }
      } catch (Throwable var4) {
         return "unsorted";
      }
   }

   private boolean hasColoredName(Object var1) {
      try {
         Object var2 = invoke(var1, "getItemMeta");
         if (var2 != null && this.boolVal(invoke(var2, "hasDisplayName"))) {
            String var3 = String.valueOf(invoke(var2, "getDisplayName"));
            return LEGACY.matcher(var3).find() || HEX.matcher(var3).find();
         } else {
            return false;
         }
      } catch (Throwable var4) {
         return false;
      }
   }

   private boolean isBlock(Object var1) {
      try {
         return this.boolVal(invoke(var1, "isBlock"));
      } catch (Throwable var3) {
         return false;
      }
   }

   private boolean isEdible(Object var1) {
      try {
         return this.boolVal(invoke(var1, "isEdible"));
      } catch (Throwable var4) {
         String var3 = this.materialName(var1);
         return var3.contains("APPLE")
            || var3.contains("BREAD")
            || var3.contains("BEEF")
            || var3.contains("PORKCHOP")
            || var3.contains("CHICKEN")
            || var3.contains("MUTTON")
            || var3.contains("RABBIT")
            || var3.contains("COOKIE")
            || var3.contains("CARROT")
            || var3.contains("POTATO")
            || var3.contains("MELON")
            || var3.contains("BERRIES");
      }
   }

   private boolean isEquipment(String var1) {
      return var1.endsWith("_SWORD")
         || var1.endsWith("_PICKAXE")
         || var1.endsWith("_AXE")
         || var1.endsWith("_SHOVEL")
         || var1.endsWith("_HOE")
         || var1.endsWith("_HELMET")
         || var1.endsWith("_CHESTPLATE")
         || var1.endsWith("_LEGGINGS")
         || var1.endsWith("_BOOTS")
         || List.of("ELYTRA", "SHIELD", "BOW", "CROSSBOW", "TRIDENT", "MACE", "FISHING_ROD", "SHEARS", "FLINT_AND_STEEL").contains(var1);
   }

   private String categoryMat(String var1) {
      return switch (var1) {
         case "blocks" -> "SAND";
         case "food" -> "APPLE";
         case "equipment" -> "GOLDEN_CHESTPLATE";
         case "books" -> "BOOK";
         case "jobs" -> "JIGSAW";
         case "special" -> "BEACON";
         case "furniture" -> "BOOKSHELF";
         default -> "CLAY";
      };
   }

   private String categoryTitle(String var1, boolean var2) {
      String var3 = switch (var1) {
         case "blocks" -> "&eBlöcke";
         case "food" -> "&cEssen";
         case "equipment" -> "&eAusrüstung";
         case "books" -> "&5Bücher";
         case "jobs" -> "&cJob Items";
         case "special" -> "&5Spezialitems";
         case "furniture" -> "&#5645BCMöbel";
         default -> "&8Unsortiert";
      };
      if (var2) {
         var3 = var3 + " &8<&" + (var1.equals("food") ? "c" : "e") + "%count% Auktionen&8>";
      }

      return var3;
   }

   private List<String> categoryDesc(String var1) {
      return switch (var1) {
         case "blocks" -> List.of("&8► &fIn dieser Kategorie sind", "  &falle Items, die ein", "  &fBlock sind.");
         case "food" -> List.of("&8► &fIn dieser Kategorie sind", "  &falle Items, die essbar sind.");
         case "equipment" -> List.of("&8► &fIn dieser Kategorie sind", "  &falle Items, die ein Werkzeug", "  &foder eine Rüstung sind.");
         case "books" -> List.of("&8► &fIn dieser Kategorie sind", "  &fnur verzauberte Bücher.");
         case "jobs" -> List.of("&8► &fIn dieser Kategorie sind", "  &falle Items, die ein", "  &fJob Item sind.");
         case "special" -> List.of("&8► &fIn dieser Kategorie sind", "  &fnur Spezialitems.");
         case "furniture" -> List.of("&8► &fIn dieser Kategorie sind", "  &fnur Möbel.");
         default -> List.of("&8► &fIn dieser Kategorie sind", "  &falle Items, die keine eigenen", "  &fKategorie besitzen.");
      };
   }

   private Object inventory(int var1, String var2) throws Exception {
      return invokeStatic(this.cls("org.bukkit.Bukkit"), "createInventory", null, var1, this.cc(var2));
   }

   private Object hopperInventory(String var1) throws Exception {
      Class var2 = this.cls("org.bukkit.event.inventory.InventoryType");
      Enum var3 = Enum.valueOf(var2.asSubclass(Enum.class), "HOPPER");
      return invokeStatic(this.cls("org.bukkit.Bukkit"), "createInventory", null, var3, this.cc(var1));
   }

   private void openTracked(Object var1, Object var2, String var3) throws Exception {
      UUID var4 = this.uuid(var1);
      if (this.menu.containsKey(var4)) {
         this.suppressClose.add(var4);
      }

      this.menu.put(var4, var3);
      invoke(var1, "openInventory", var2);
   }

   private void openTrackedTransition(Object var1, Object var2, String var3) throws Exception {
      UUID var4 = this.uuid(var1);
      if (this.menu.containsKey(var4)) {
         this.suppressClose.add(var4);
      }

      this.menu.put(var4, var3);
      invoke(var1, "openInventory", var2);
   }

   private Object currentTop(Object var1) {
      try {
         return invoke(invoke(var1, "getOpenInventory"), "getTopInventory");
      } catch (Throwable var3) {
         return null;
      }
   }

   private void setItem(Object var1, int var2, Object var3) throws Exception {
      var3 = AuctionFurniture621.decorate(var3, var2);
      invoke(var1, "setItem", var2, var3);
   }

   private void fill(Object var1, int var2, int var3, String var4) throws Exception {
      for (int var5 = var2; var5 <= var3; var5++) {
         this.setItem(var1, var5, this.makeItem(var4, " ", List.of(), false, 1));
      }
   }

   private Object cloneItem(Object var1) throws Exception {
      return invoke(var1, "clone");
   }

   private Object newItem(String var1, int var2) throws Exception {
      Class var3 = this.cls("org.bukkit.inventory.ItemStack");
      Class var4 = this.cls("org.bukkit.Material");
      Enum var5 = Enum.valueOf(var4.asSubclass(Enum.class), var1);

      try {
         return var3.getConstructor(var4, int.class).newInstance(var5, var2);
      } catch (NoSuchMethodException var8) {
         Object var7 = var3.getConstructor(var4).newInstance(var5);
         invoke(var7, "setAmount", var2);
         return var7;
      }
   }

   private Object makeItem(String var1, String var2, List<String> var3, boolean var4, int var5) throws Exception {
      Object var6 = this.newItem(var1, Math.max(1, Math.min(64, var5)));
      Object var7 = invoke(var6, "getItemMeta");
      if (var7 != null) {
         invoke(var7, "setDisplayName", this.cc(var2));
         this.setLore(var7, var3);
         if (var4) {
            this.addGlow(var7);
         }

         invoke(var6, "setItemMeta", var7);
      }

      return GuiSkin490.icon(var6, "de/maxzwo/tpodcore/Auction167", -1);
   }

   private void setLore(Object var1, List<String> var2) throws Exception {
      ArrayList var3 = new ArrayList();

      for (String var5 : var2) {
         var3.add(this.cc(var5));
      }

      invoke(var1, "setLore", var3);
   }

   private void suppressGlint(Object var1) {
      try {
         Object var2 = invoke(var1, "getItemMeta");
         if (var2 == null) {
            return;
         }

         try {
            invoke(var2, "setEnchantmentGlintOverride", Boolean.FALSE);
         } catch (Throwable var4) {
         }

         invoke(var1, "setItemMeta", var2);
      } catch (Throwable var5) {
      }
   }

   private void addGlow(Object var1) {
      try {
         invoke(var1, "setEnchantmentGlintOverride", Boolean.TRUE);
      } catch (Throwable var3) {
      }
   }

   private void setConfigItem(Object var1, String var2, Map<String, String> var3) throws Exception {
      String var4 = this.cfgStr(var2 + ".Item", "STONE");
      String var5 = this.replace(this.cfgStr(var2 + ".Title", " "), var3);
      String var6 = this.cfgStr(var2 + ".HeadValue", "");
      int var7 = this.cfgInt(var2 + ".Slot", 0);
      List var8 = this.replace(this.cfgList(var2 + ".Lore"), var3);
      Object var9 = this.makeItem(var4, var5, var8, false, 1);
      if (!var6.isBlank()) {
         try {
            HeadValueCompat.apply(var9, var6);
         } catch (Throwable var11) {
         }
      }

      this.setItem(var1, var7, var9);
   }

   private boolean withdraw(Object var1, long var2) {
      try {
         Object var4 = invoke(this.plugin, "economy");
         Object var5 = invoke(var4, "withdraw", this.uuid(var1), this.name(var1), "muenzen", (double)var2);
         return this.boolVal(var5);
      } catch (Throwable var6) {
         return false;
      }
   }

   private void deposit(Object var1, long var2) {
      try {
         Object var4 = invoke(this.plugin, "economy");
         invoke(var4, "deposit", this.uuid(var1), this.name(var1), "muenzen", (double)var2);
      } catch (Throwable var5) {
      }
   }

   private int boughtSlots(Object var1) {
      try {
         if ("MaxZwo".equalsIgnoreCase(this.name(var1)) && !this.cfgBool("internal.migrations.reset_maxzwo_slots_1_0_165", false)) {
            this.cfgSet("auction.purchased-slots." + this.uuid(var1), 0);
            this.cfgSet("internal.migrations.reset_maxzwo_slots_1_0_165", true);
            this.saveConfig();
            return 0;
         }
      } catch (Throwable var3) {
      }

      return this.cfgInt("auction.purchased-slots." + this.uuid(var1), 0);
   }

   private long slotPrice(int var1) {
      return 20000L + Math.max(0, var1) * 10000L;
   }

   private String primaryGroup(Object var1) {
      try {
         Class var2 = Class.forName("net.luckperms.api.LuckPermsProvider");
         Object var3 = invokeStatic(var2, "get");
         Object var4 = invoke(var3, "getUserManager");
         Object var5 = invoke(var4, "getUser", this.uuid(var1));
         if (var5 != null) {
            Object var6 = invoke(var5, "getPrimaryGroup");
            if (var6 != null && !String.valueOf(var6).isBlank()) {
               return this.normalizeGroup(String.valueOf(var6));
            }
         }
      } catch (Throwable var15) {
      }

      try {
         Class var17 = Class.forName("net.luckperms.api.LuckPerms");
         Object var21 = invokeStatic(this.cls("org.bukkit.Bukkit"), "getServicesManager");
         Object var26 = invoke(var21, "load", var17);
         if (var26 != null) {
            Object var31 = invoke(var26, "getUserManager");
            Object var36 = invoke(var31, "getUser", this.uuid(var1));
            if (var36 != null) {
               Object var7 = invoke(var36, "getPrimaryGroup");
               if (var7 != null && !String.valueOf(var7).isBlank()) {
                  return this.normalizeGroup(String.valueOf(var7));
               }
            }
         }
      } catch (Throwable var14) {
      }

      for (String var22 : List.of("%luckperms_primary_group_name%", "%luckperms_primary_group%")) {
         try {
            Object var27 = invokeStatic(this.cls("me.clip.placeholderapi.PlaceholderAPI"), "setPlaceholders", var1, var22);
            String var32 = var27 == null ? "" : String.valueOf(var27);
            if (!var32.isBlank() && !var32.contains("%luckperms_")) {
               return this.normalizeGroup(this.strip(var32));
            }
         } catch (Throwable var13) {
         }
      }

      try {
         Class var19 = Class.forName("net.milkbowl.vault.permission.Permission");
         Object var23 = invokeStatic(this.cls("org.bukkit.Bukkit"), "getServicesManager");
         Object var28 = invoke(var23, "getRegistration", var19);
         Object var33 = var28 == null ? null : invoke(var28, "getProvider");
         if (var33 != null) {
            Object var37 = null;

            try {
               var37 = invoke(var33, "getPrimaryGroup", var1);
            } catch (Throwable var11) {
            }

            if (var37 == null) {
               try {
                  var37 = invoke(var33, "getPrimaryGroup", invoke(var1, "getWorld"), this.name(var1));
               } catch (Throwable var10) {
               }
            }

            if (var37 != null && !String.valueOf(var37).isBlank()) {
               return this.normalizeGroup(String.valueOf(var37));
            }
         }
      } catch (Throwable var12) {
      }

      String[][] var20 = new String[][]{
         {"op", "op"},
         {"admin", "admin"},
         {"administrator", "admin"},
         {"developer", "developer"},
         {"dev", "developer"},
         {"moderator+", "moderator+"},
         {"mod+", "moderator+"},
         {"moderatorplus", "moderator+"},
         {"modplus", "moderator+"},
         {"moderator", "moderator"},
         {"mod", "moderator"},
         {"supporter+", "supporter+"},
         {"sup+", "supporter+"},
         {"supporterplus", "supporter+"},
         {"supplus", "supporter+"},
         {"supporter", "supporter"},
         {"sup", "supporter"},
         {"jr-sup", "jr-sup"},
         {"jr-support", "jr-sup"},
         {"jrsup", "jr-sup"},
         {"jrsupport", "jr-sup"},
         {"builder", "builder"},
         {"youtuber", "youtuber"},
         {"youtube", "youtuber"},
         {"streamer", "streamer"},
         {"platin", "platin"},
         {"platinum", "platin"},
         {"legend", "legend"},
         {"hero", "hero"}
      };

      for (String[] var38 : var20) {
         try {
            if (this.boolVal(invoke(var1, "hasPermission", "group." + var38[0]))) {
               return var38[1];
            }
         } catch (Throwable var9) {
         }
      }

      try {
         Object var25 = invokeStatic(this.cls("me.clip.placeholderapi.PlaceholderAPI"), "setPlaceholders", var1, "%luckperms_prefix%");
         String var30 = this.normalizeGroup(this.strip(String.valueOf(var25)).replace("[", "").replace("]", "").replace("|", ""));

         for (String[] var8 : var20) {
            if (var30.contains(this.normalizeGroup(var8[0]))) {
               return var8[1];
            }
         }
      } catch (Throwable var16) {
      }

      return "spieler";
   }

   private String normalizeGroup(String var1) {
      return var1 == null ? "spieler" : var1.toLowerCase(Locale.ROOT).trim().replace('_', '-').replace(" ", "");
   }

   private int rankSlots(Object var1) {
      return AuctionRank168.slots(var1);
   }

   private String rankColor(Object var1) {
      return AuctionRank168.color(var1);
   }

   private void clickSound(Object var1) {
      this.playKey(
         var1,
         this.cfgStr("auction.sounds.ui.sound", "UI_BUTTON_CLICK"),
         this.cfgFloat("auction.sounds.ui.volume", 0.45F),
         this.cfgFloat("auction.sounds.ui.pitch", 1.0F)
      );
   }

   private void selectedSound(Object var1) {
      this.playKey(
         var1,
         this.cfgStr("auction.sounds.reselected.sound", "ENTITY_VILLAGER_NO"),
         this.cfgFloat("auction.sounds.reselected.volume", 0.9F),
         this.cfgFloat("auction.sounds.reselected.pitch", 1.0F)
      );
   }

   private void successSound(Object var1) {
      AuctionSound168.success(var1);
   }

   private void payoutSound(Object var1) {
      this.playKey(
         var1,
         this.cfgStr("auction.sounds.payout.sound", "ENTITY_PLAYER_LEVELUP"),
         this.cfgFloat("auction.sounds.payout.volume", 0.8F),
         this.cfgFloat("auction.sounds.payout.pitch", 1.0F)
      );
   }

   private void deleteSound(Object var1) {
      this.playKey(
         var1,
         this.cfgStr("auction.sounds.delete.sound", "ENTITY_ITEM_BREAK"),
         this.cfgFloat("auction.sounds.delete.volume", 0.72F),
         this.cfgFloat("auction.sounds.delete.pitch", 1.0F)
      );
   }

   private void playKey(Object var1, String var2, float var3, float var4) {
      try {
         Object var13 = invoke(var1, "getLocation");
         Class var14 = this.cls("org.bukkit.Location");
         Class var7 = this.cls("org.bukkit.Sound");

         Object var8;
         try {
            var8 = Enum.valueOf(var7.asSubclass(Enum.class), var2.toUpperCase(Locale.ROOT).replace('.', '_'));
         } catch (Throwable var11) {
            var8 = var7.getField(var2.toUpperCase(Locale.ROOT).replace('.', '_')).get(null);
         }

         Method var9 = var1.getClass().getMethod("playSound", var14, var7, float.class, float.class);
         GuiSkin490.invoke(var9, var1, new Object[]{var13, var8, var3, var4});
      } catch (Throwable var12) {
         try {
            Object var5 = invoke(var1, "getLocation");
            String var6 = var2.toLowerCase(Locale.ROOT).replace('_', '.');
            invoke(var1, "playSound", var5, "minecraft:" + var6, var3, var4);
         } catch (Throwable var10) {
         }
      }
   }

   private void sendTitle(Object var1, String var2, String var3) {
      try {
         invoke(var1, "sendTitle", this.cc(var2), this.cc(var3), 10, 40, 10);
      } catch (Throwable var7) {
         try {
            invoke(var1, "sendTitle", this.cc(var2), this.cc(var3));
         } catch (Throwable var6) {
         }
      }
   }

   private void returnItem(Object var1, Object var2) {
      try {
         Object var3 = invoke(var1, "getInventory");
         Object var4 = invoke(var3, "getItemInMainHand");
         if (var4 != null && !"AIR".equals(this.materialName(invoke(var4, "getType")))) {
            this.giveItem(var1, var2);
         } else {
            invoke(var3, "setItemInMainHand", var2);
         }
      } catch (Throwable var5) {
      }
   }

   private void giveItem(Object var1, Object var2) {
      try {
         Object var3 = invoke(var1, "getInventory");
         Method var4 = null;

         for (Method var8 : var3.getClass().getMethods()) {
            if (var8.getName().equals("addItem")) {
               var4 = var8;
               break;
            }
         }

         if (var4 == null) {
            this.returnItem(var1, var2);
            return;
         }

         Class var14 = var4.getParameterTypes()[0].getComponentType();
         Object var15 = Array.newInstance(var14, 1);
         Array.set(var15, 0, var2);
         if (GuiSkin490.invoke(var4, var3, new Object[]{var15}) instanceof Map var17 && !var17.isEmpty()) {
            for (Object var10 : var17.values()) {
               Object var11 = invoke(var1, "getLocation");
               Object var12 = invoke(var1, "getWorld");
               invoke(var12, "dropItemNaturally", var11, var10);
            }
         }
      } catch (Throwable var13) {
      }
   }

   private String chatItemName(Auction167.Auc var1) {
      try {
         Object var2 = invoke(var1.item, "getItemMeta");
         if (var2 != null && this.boolVal(invoke(var2, "hasDisplayName"))) {
            String var3 = String.valueOf(invoke(var2, "getDisplayName"));
            if ("special".equals(var1.category)) {
               return var3;
            }

            return this.categoryChatColor(var1.category) + this.strip(var3);
         }
      } catch (Throwable var4) {
      }

      return this.categoryChatColor(var1.category) + this.prettyMaterial(var1.item);
   }

   private String categoryChatColor(String var1) {
      return switch (var1) {
         case "food" -> "&c";
         case "books" -> "&5";
         case "special" -> "&5";
         case "blocks", "equipment" -> "&e";
         default -> "&7";
      };
   }

   private String prettyMaterial(Object var1) {
      try {
         String var2 = this.materialName(invoke(var1, "getType"));
         String[] var3 = var2.toLowerCase(Locale.ROOT).split("_");
         StringBuilder var4 = new StringBuilder();

         for (String var8 : var3) {
            if (var4.length() > 0) {
               var4.append(' ');
            }

            var4.append(Character.toUpperCase(var8.charAt(0))).append(var8.substring(1));
         }

         return var4.toString();
      } catch (Throwable var9) {
         return "Item";
      }
   }

   private void notifySellerSold(Auction167.Auc var1, Object var2, long var3) {
      try {
         Object var5 = this.player(UUID.fromString(var1.ownerUuid));
         if (var5 == null) {
            return;
         }

         int var6 = this.intv(invoke(var1.item, "getAmount"), 1);
         String var7 = var6 > 1 ? " &8[&7" + var6 + "x&8]" : "";
         this.send(var5, "&a&lEine deiner Auktionen wurde gekauft!");
         this.send(var5, "&8► &fVerkaufte Auktion: " + this.chatItemName(var1) + var7);
         this.send(var5, " &8• &fKäufer der Auktion: " + this.rankColor(var2) + this.name(var2));
         this.send(var5, "");
         this.send(var5, "&8[&b&lℹ&8] &7&oDen Ertrag &8<&e&o" + this.fmt(var3) + " ⛂&8> &7&okannst du hier abholen:");
         this.sendClickableSold(var5);
      } catch (Throwable var8) {
      }
   }

   private void sendClickableSold(Object var1) {
      try {
         Class var2 = this.cls("net.kyori.adventure.text.Component");
         Class var3 = this.cls("net.kyori.adventure.text.event.ClickEvent");
         Class var4 = this.cls("net.kyori.adventure.text.event.HoverEvent");
         Object var5 = invokeStatic(var2, "text", this.cc("&8► &b&l*KLICKE HIER*"));
         Object var6 = invokeStatic(var3, "runCommand", "/auction mylist sold");
         Object var7 = invokeStatic(var2, "text", this.cc("&bKlicke hier, um deine Verkaufsliste aufzurufen"));
         Object var8 = invokeStatic(var4, "showText", var7);
         var5 = invoke(var5, "clickEvent", var6);
         var5 = invoke(var5, "hoverEvent", var8);
         invoke(var1, "sendMessage", var5);
      } catch (Throwable var9) {
         this.send(var1, "&8► &b&l*KLICKE HIER*");
      }
   }

   private void sendSlotLimit(Object var1, int var2) {
      this.send(var1, "&cDu hast bereits alle deine &e&o" + var2 + " Auktionsplätze &cin Verwendung");
      this.send(var1, "&cund kannst demnach keine weitere Auktion erstellen!");
      if (this.hasResolvableEnded(var1)) {
         this.send(var1, "&8► &7&oDu kannst jedoch bereits beendete Auktionen auflösen.");

         try {
            Class var3 = this.cls("net.kyori.adventure.text.Component");
            Class var4 = this.cls("net.kyori.adventure.text.event.ClickEvent");
            Class var5 = this.cls("net.kyori.adventure.text.event.HoverEvent");
            Object var6 = invokeStatic(var3, "text", this.cc("&8► &b&l*KLICKE HIER*"));
            Object var7 = invokeStatic(var4, "runCommand", "/auction mylist sold");
            Object var8 = invokeStatic(var3, "text", this.cc("&bKlicke hier, um deine Auktionen aufzurufen"));
            Object var9 = invokeStatic(var5, "showText", var8);
            var6 = invoke(var6, "clickEvent", var7);
            var6 = invoke(var6, "hoverEvent", var9);
            invoke(var1, "sendMessage", var6);
         } catch (Throwable var10) {
            this.send(var1, "&8► &b&l*KLICKE HIER*");
         }
      }
   }

   private boolean hasResolvableEnded(Object var1) {
      String var2 = this.uuid(var1).toString();

      for (Auction167.Auc var4 : this.allAuctions()) {
         if (var2.equals(var4.ownerUuid)
            && ("expired".equals(var4.status) || "deleted".equals(var4.status) || "sold".equals(var4.status) && !var4.payoutCollected)) {
            return true;
         }
      }

      return false;
   }

   private void refreshOpenAuctionLists() {
      for (UUID var2 : new ArrayList<>(this.menu.keySet())) {
         if ("all".equals(this.menu.get(var2))) {
            Object var3 = this.player(var2);
            if (var3 != null) {
               try {
                  this.openAll(var3, this.allCategory.getOrDefault(var2, "unsorted"), this.allPage.getOrDefault(var2, 1), this.searchTerm.get(var2));
               } catch (Throwable var5) {
               }
            }
         }
      }
   }

   private void hideEnchantText(Object var1) {
      try {
         Object var2 = invoke(var1, "getItemMeta");
         if (var2 == null) {
            return;
         }

         Class var3 = this.cls("org.bukkit.inventory.ItemFlag");
         Enum var4 = Enum.valueOf(var3.asSubclass(Enum.class), "HIDE_ENCHANTS");
         Object var5 = Array.newInstance(var3, 1);
         Array.set(var5, 0, var4);

         for (Method var9 : var2.getClass().getMethods()) {
            if (var9.getName().equals("addItemFlags")) {
               GuiSkin490.invoke(var9, var2, new Object[]{var5});
               break;
            }
         }

         try {
            invoke(var2, "setEnchantmentGlintOverride", Boolean.FALSE);
         } catch (Throwable var10) {
         }

         invoke(var1, "setItemMeta", var2);
      } catch (Throwable var11) {
      }
   }

   private void collectExpired(Object var1, Auction167.Auc var2) throws Exception {
      if (var2 != null && "expired".equals(var2.status) && this.uuid(var1).toString().equals(var2.ownerUuid)) {
         this.returnItem(var1, var2.item);
         this.cfgSet("auction.data.items." + var2.id, null);
         this.saveConfig();
         this.openOwn(var1, "expired");
      }
   }

   private void renewExpired(Object var1, Auction167.Auc var2) throws Exception {
      if (var2 != null && "expired".equals(var2.status) && this.uuid(var1).toString().equals(var2.ownerUuid)) {
         Auction167.Pending var3 = new Auction167.Pending();
         var3.item = this.cloneItem(var2.item);
         var3.price = var2.price;
         var3.category = var2.category;
         var3.created = System.currentTimeMillis();
         this.pending.put(this.uuid(var1), var3);
         this.cfgSet("auction.data.items." + var2.id, null);
         this.saveConfig();
         this.openDuration(var1, var3);
      }
   }

   private void ensureTestExpired(Object var1) {
      try {
         if (!"MaxZwo".equalsIgnoreCase(this.name(var1))) {
            return;
         }

         for (Auction167.Auc var3 : this.allAuctions()) {
            if (this.uuid(var1).toString().equals(var3.ownerUuid) && "expired".equals(var3.status)) {
               return;
            }
         }

         int var8 = this.nextId();
         long var9 = System.currentTimeMillis();
         String var5 = "auction.data.items." + var8;
         Object var6 = this.newItem("BAKED_POTATO", 1);
         this.cfgSet(var5 + ".owner-uuid", this.uuid(var1).toString());
         this.cfgSet(var5 + ".owner-name", this.name(var1));
         this.cfgSet(var5 + ".owner-color", this.rankColor(var1));
         this.cfgSet(var5 + ".price", 350L);
         this.cfgSet(var5 + ".category", "food");
         this.cfgSet(var5 + ".status", "expired");
         this.cfgSet(var5 + ".created", var9 - 10800000L);
         this.cfgSet(var5 + ".expires", var9 - 3600000L);
         this.cfgSet(var5 + ".duration-name", "2 Stunden");
         this.cfgSet(var5 + ".item", var6);
         this.cfgSet("auction.data.next-id", var8 + 1);
         this.saveConfig();
      } catch (Throwable var7) {
         this.log("Test-Verfallsauktion konnte nicht angelegt werden: " + root(var7));
      }
   }

   private String displayDate(long var1) {
      if (var1 <= 0L) {
         return "Unbekannt";
      } else {
         ZonedDateTime var3 = Instant.ofEpochMilli(var1).atZone(ZoneId.systemDefault());
         LocalDate var4 = var3.toLocalDate();
         LocalDate var5 = LocalDate.now();
         if (var4.equals(var5)) {
            return "Heute, " + var3.format(TIME);
         } else {
            return var4.equals(var5.minusDays(1L)) ? "Gestern, " + var3.format(TIME) : var3.format(DATE_TIME);
         }
      }
   }

   private String remaining(long var1) {
      long var3 = var1 - System.currentTimeMillis();
      if (var3 <= 0L) {
         return "0 Sekunden";
      } else {
         long var5 = var3 / 1000L;
         if (var5 < 86400L) {
            long var13 = var5 / 3600L;
            long var14 = var5 % 3600L / 60L;
            long var11 = var5 % 60L;
            return String.format(Locale.ROOT, "%02d:%02d:%02d", var13, var14, var11);
         } else {
            long var7 = var5 / 86400L;
            long var9 = var5 % 86400L / 3600L;
            return var7 + " " + (var7 == 1L ? "Tag" : "Tage") + (var9 > 0L ? " und " + var9 + " Stunden" : "");
         }
      }
   }

   private void migrate() {
      if (!this.cfgBool("internal.migrations.1_0_167", false)) {
         try {
            for (Auction167.Auc var2 : this.allAuctions()) {
               if ("MaxZwo".equalsIgnoreCase(var2.ownerName) && "expired".equals(var2.status) && var2.price == 350L && "food".equals(var2.category)) {
                  String var3 = this.cfgStr("auction.data.items." + var2.id + ".duration-name", "");
                  String var4 = this.materialName(invoke(var2.item, "getType"));
                  if ("2 Stunden".equals(var3) && "BAKED_POTATO".equals(var4)) {
                     this.cfgSet("auction.data.items." + var2.id, null);
                  }
               }
            }
         } catch (Throwable var5) {
         }

         this.cfgSet("auction.sounds.ui.sound", "UI_BUTTON_CLICK");
         this.cfgSet("auction.sounds.ui.volume", 0.45);
         this.cfgSet("auction.sounds.ui.pitch", 1.0);
         this.cfgSet("auction.sounds.reselected.sound", "ENTITY_VILLAGER_NO");
         this.cfgSet("auction.sounds.reselected.volume", 0.9);
         this.cfgSet("auction.sounds.reselected.pitch", 1.0);
         this.cfgSet("auction.sounds.purchase.sound", "ENTITY_PLAYER_LEVELUP");
         this.cfgSet("auction.sounds.purchase.volume", 0.65);
         this.cfgSet("auction.sounds.purchase.pitch-1", 0.85);
         this.cfgSet("auction.sounds.purchase.pitch-2", 1.0);
         this.cfgSet("auction.sounds.purchase.delay-ticks", 1);
         this.cfgSet("auction.sounds.payout.sound", "ENTITY_PLAYER_LEVELUP");
         this.cfgSet("auction.sounds.payout.volume", 0.8);
         this.cfgSet("auction.sounds.payout.pitch", 1.0);
         this.cfgSet("auction.sounds.delete.sound", "ENTITY_ITEM_BREAK");
         this.cfgSet("auction.sounds.delete.volume", 0.72);
         this.cfgSet("auction.sounds.delete.pitch", 1.0);
         this.cfgSet("internal.migrations.1_0_167", true);
         this.saveConfig();
      }
   }

   private Object cfg() {
      try {
         return invoke(this.plugin, "getConfig");
      } catch (Throwable var2) {
         return null;
      }
   }

   private Object cfgGet(String var1) {
      try {
         return invoke(this.cfg(), "get", var1);
      } catch (Throwable var3) {
         return null;
      }
   }

   private String cfgStr(String var1, String var2) {
      try {
         Object var3 = invoke(this.cfg(), "getString", var1);
         return var3 == null ? var2 : String.valueOf(var3);
      } catch (Throwable var4) {
         return var2;
      }
   }

   private int cfgInt(String var1, int var2) {
      try {
         Object var3 = invoke(this.cfg(), "getInt", var1, var2);
         return this.intv(var3, var2);
      } catch (Throwable var6) {
         try {
            return this.intv(invoke(this.cfg(), "getInt", var1), var2);
         } catch (Throwable var5) {
            return var2;
         }
      }
   }

   private long cfgLong(String var1, long var2) {
      return this.cfgGet(var1) instanceof Number var5 ? var5.longValue() : var2;
   }

   private float cfgFloat(String var1, float var2) {
      return this.cfgGet(var1) instanceof Number var4 ? var4.floatValue() : var2;
   }

   private boolean cfgBool(String var1, boolean var2) {
      return this.cfgGet(var1) instanceof Boolean var4 ? var4 : var2;
   }

   private List<String> cfgList(String var1) {
      try {
         Object var2 = invoke(this.cfg(), "getStringList", var1);
         ArrayList var3 = new ArrayList();
         if (var2 instanceof List) {
            for (Object var6 : (List)var2) {
               var3.add(String.valueOf(var6));
            }
         }

         return var3;
      } catch (Throwable var7) {
         return new ArrayList<>();
      }
   }

   private void cfgSet(String var1, Object var2) {
      try {
         invoke(this.cfg(), "set", var1, var2);
      } catch (Throwable var4) {
      }
   }

   private void saveConfig() {
      try {
         invoke(this.plugin, "saveConfig");
      } catch (Throwable var2) {
      }
   }

   private int nextId() {
      int var1 = this.cfgInt("auction.data.next-id", 1);

      while (this.cfgGet("auction.data.items." + var1 + ".item") != null) {
         var1++;
      }

      return var1;
   }

   private UUID uuid(Object var1) {
      try {
         Object var2 = invoke(var1, "getUniqueId");
         return (UUID)var2;
      } catch (Throwable var3) {
         return UUID.randomUUID();
      }
   }

   private String name(Object var1) {
      try {
         return String.valueOf(invoke(var1, "getName"));
      } catch (Throwable var3) {
         return "Spieler";
      }
   }

   private boolean isPlayer(Object var1) {
      try {
         return this.cls("org.bukkit.entity.Player").isInstance(var1);
      } catch (Throwable var3) {
         return false;
      }
   }

   private Object player(UUID var1) {
      try {
         return invokeStatic(this.cls("org.bukkit.Bukkit"), "getPlayer", var1);
      } catch (Throwable var3) {
         return null;
      }
   }

   private String materialName(Object var1) {
      return var1 == null ? "AIR" : String.valueOf(var1);
   }

   private String fmt(long var1) {
      synchronized (NUM) {
         return NUM.format(var1);
      }
   }

   private long parsePrice(String var1) {
      try {
         return Long.parseLong(var1.replace(".", "").replace(",", ""));
      } catch (Exception var3) {
         return -1L;
      }
   }

   private int intv(Object var1, int var2) {
      return var1 instanceof Number var3 ? var3.intValue() : var2;
   }

   private boolean boolVal(Object var1) {
      return var1 instanceof Boolean var2 && var2;
   }

   private String strip(String var1) {
      if (var1 == null) {
         return "";
      }

      var1 = LEGACY.matcher(var1).replaceAll("");
      return var1.replaceAll("(?i)§x(?:§[0-9a-f]){6}", "");
   }

   private String cc(String var1) {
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
      return var3.toString().replace('&', '§');
   }

   private String replace(String var1, Map<String, String> var2) {
      if (var1 == null) {
         return "";
      }

      for (Entry var4 : var2.entrySet()) {
         var1 = var1.replace((CharSequence)var4.getKey(), (CharSequence)var4.getValue());
      }

      return var1;
   }

   private List<String> replace(List<String> var1, Map<String, String> var2) {
      ArrayList var3 = new ArrayList();

      for (String var5 : var1) {
         var3.add(this.replace(var5, var2));
      }

      return var3;
   }

   private void send(Object var1, String var2) {
      try {
         invoke(var1, "sendMessage", this.cc(var2));
      } catch (Throwable var4) {
      }
   }

   private void runSync(Runnable var1) {
      try {
         Object var2 = invokeStatic(this.cls("org.bukkit.Bukkit"), "getScheduler");
         invoke(var2, "runTask", this.plugin, var1);
      } catch (Throwable var3) {
         var1.run();
      }
   }

   private void runLater(long var1, Runnable var3) {
      try {
         Object var4 = invokeStatic(this.cls("org.bukkit.Bukkit"), "getScheduler");
         invoke(var4, "runTaskLater", this.plugin, var3, var1);
      } catch (Throwable var5) {
      }
   }

   private void runTimer(long var1, long var3, Runnable var5) {
      try {
         Object var6 = invokeStatic(this.cls("org.bukkit.Bukkit"), "getScheduler");
         invoke(var6, "runTaskTimer", this.plugin, var5, var1, var3);
      } catch (Throwable var7) {
         this.log("Ticker konnte nicht gestartet werden: " + root(var7));
      }
   }

   private void log(String var1) {
      try {
         Object var2 = invoke(this.plugin, "getLogger");
         invoke(var2, "info", "[Auction166] " + var1);
      } catch (Throwable var3) {
      }
   }

   private static String root(Throwable var0) {
      while (var0 instanceof InvocationTargetException && ((InvocationTargetException)var0).getTargetException() != null) {
         var0 = ((InvocationTargetException)var0).getTargetException();
      }

      while (var0.getCause() != null && var0.getCause() != var0) {
         var0 = var0.getCause();
      }

      return var0.getClass().getSimpleName() + ": " + var0.getMessage();
   }

   private Class<?> cls(String var1) throws ClassNotFoundException {
      return Class.forName(var1, true, this.cl);
   }

   private static Object defaultValue(Class<?> var0) {
      if (var0 == void.class) {
         return null;
      } else if (var0 == boolean.class) {
         return false;
      } else if (var0 == byte.class) {
         return (byte)0;
      } else if (var0 == short.class) {
         return (short)0;
      } else if (var0 == int.class) {
         return 0;
      } else if (var0 == long.class) {
         return 0L;
      } else if (var0 == float.class) {
         return 0.0F;
      } else if (var0 == double.class) {
         return 0.0;
      } else {
         return var0 == char.class ? '\u0000' : null;
      }
   }

   private static Class<?> wrap(Class<?> var0) {
      if (!var0.isPrimitive()) {
         return var0;
      } else if (var0 == int.class) {
         return Integer.class;
      } else if (var0 == long.class) {
         return Long.class;
      } else if (var0 == double.class) {
         return Double.class;
      } else if (var0 == float.class) {
         return Float.class;
      } else if (var0 == boolean.class) {
         return Boolean.class;
      } else if (var0 == byte.class) {
         return Byte.class;
      } else if (var0 == short.class) {
         return Short.class;
      } else {
         return var0 == char.class ? Character.class : var0;
      }
   }

   private static boolean compatible(Class<?>[] var0, Object[] var1) {
      if (var0.length != var1.length) {
         return false;
      }

      for (int var2 = 0; var2 < var0.length; var2++) {
         if (var1[var2] == null) {
            if (var0[var2].isPrimitive()) {
               return false;
            }
         } else if (!wrap(var0[var2]).isAssignableFrom(var1[var2].getClass())
            && (!Number.class.isAssignableFrom(wrap(var0[var2])) || !(var1[var2] instanceof Number))) {
            return false;
         }
      }

      return true;
   }

   private static Object invoke(Object var0, String var1, Object... var2) throws Exception {
      var2 = FriendChat482.before(var0, var1, var2);
      if (var0 == null) {
         throw new NullPointerException(var1);
      }

      Class var3 = var0.getClass();

      for (Method var7 : var3.getMethods()) {
         if (var7.getName().equals(var1) && compatible(var7.getParameterTypes(), var2)) {
            var7.setAccessible(true);
            return GuiSkin490.invoke(var7, var0, var2);
         }
      }

      for (Class var10 = var3; var10 != null; var10 = var10.getSuperclass()) {
         for (Method var8 : var10.getDeclaredMethods()) {
            if (var8.getName().equals(var1) && compatible(var8.getParameterTypes(), var2)) {
               var8.setAccessible(true);
               return GuiSkin490.invoke(var8, var0, var2);
            }
         }
      }

      throw new NoSuchMethodException(var3.getName() + "." + var1 + "/" + var2.length);
   }

   private static Object invokeStatic(Class<?> var0, String var1, Object... var2) throws Exception {
      for (Method var6 : var0.getMethods()) {
         if (Modifier.isStatic(var6.getModifiers()) && var6.getName().equals(var1) && compatible(var6.getParameterTypes(), var2)) {
            var6.setAccessible(true);
            return GuiSkin490.invoke(var6, null, var2);
         }
      }

      for (Method var10 : var0.getDeclaredMethods()) {
         if (Modifier.isStatic(var10.getModifiers()) && var10.getName().equals(var1) && compatible(var10.getParameterTypes(), var2)) {
            var10.setAccessible(true);
            return GuiSkin490.invoke(var10, null, var2);
         }
      }

      throw new NoSuchMethodException(var0.getName() + "." + var1 + "/" + var2.length);
   }

   static {
      DecimalFormatSymbols var0 = new DecimalFormatSymbols(Locale.GERMANY);
      var0.setGroupingSeparator('.');
      NUM = new DecimalFormat("#,##0", var0);
   }

   private static final class Auc {
      int id;
      String ownerUuid;
      String ownerName;
      String ownerColor;
      String category;
      String status;
      String buyerUuid;
      String buyerName;
      String buyerColor;
      long price;
      long created;
      long expires;
      long soldAt;
      long tax;
      long netRevenue;
      long payoutAt;
      boolean payoutCollected;
      Object item;
   }

   private interface EventFn {
      void run(Object var1) throws Throwable;
   }

   private static final class Pending {
      Object item;
      long price;
      long created;
      long expires;
      long durationMs;
      long durationCost;
      String category;
      String durationName;
   }
}
