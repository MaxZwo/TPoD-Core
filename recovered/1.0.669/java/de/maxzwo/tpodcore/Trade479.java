package de.maxzwo.tpodcore;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public final class Trade479 {
   private static Object plugin;
   private static final Map<UUID, Trade479.Session> active = new HashMap<>();
   private static final Map<UUID, Trade479.Request> requests = new HashMap<>();
   private static final int[] LEFT = new int[]{9, 10, 11, 12, 18, 19, 20, 21, 27, 28, 29, 30};
   private static final int[] RIGHT = new int[]{14, 15, 16, 17, 23, 24, 25, 26, 32, 33, 34, 35};
   private static final long[] MONEY = new long[]{10L, 100L, 500L, 1000L, 5000L, 10000L, 50000L, 100000L, 500000L};
   private static final long MAX = 1000000000000L;

   private static Object call(Object var0, String var1, Object... var2) throws Exception {
      return PlayerSystems479.call(var0, var1, var2);
   }

   private static Object stat(String var0, String var1, Object... var2) throws Exception {
      return PlayerSystems479.stat(var0, var1, var2);
   }

   private static UUID id(Object var0) throws Exception {
      return PlayerSystems479.id(var0);
   }

   private static String name(Object var0) throws Exception {
      return PlayerSystems479.name(var0);
   }

   private static void msg(Object var0, String var1) {
      PlayerSystems479.msg(var0, var1);
   }

   private static Object economy() throws Exception {
      return call(plugin, "economy");
   }

   private static Object copy(Object var0) throws Exception {
      return var0 == null ? null : call(var0, "clone");
   }

   private static boolean empty(Object var0) throws Exception {
      return var0 == null || String.valueOf(call(var0, "getType")).equals("AIR") || ((Number)call(var0, "getAmount")).intValue() <= 0;
   }

   private static Object stack(String var0, String var1, List<String> var2) throws Exception {
      Class var3 = Class.forName("org.bukkit.Material");
      Enum var4 = Enum.valueOf(var3, var0);
      Object var5 = Class.forName("org.bukkit.inventory.ItemStack").getConstructor(var3).newInstance(var4);
      Object var6 = call(var5, "getItemMeta");
      call(var6, "setDisplayName", var1.replace('&', '§'));
      ArrayList var7 = new ArrayList();

      for (String var8 : var2) {
         var7.add(var8.replace('&', '§'));
      }

      call(var6, "setLore", var7);
      if (var1.equals(" ")) {
         call(var6, "setHideTooltip", true);
      }

      call(var5, "setItemMeta", var6);
      return GuiSkin490.icon(var5, "de/maxzwo/tpodcore/Trade479", -1);
   }

   private static void put(Object var0, int var1, String var2, String var3, List<String> var4) throws Exception {
      call(var0, "setItem", var1, stack(var2, var3, var4));
   }

   private static Object head(Object var0, String var1) throws Exception {
      Object var2 = stack("PLAYER_HEAD", var1, List.of());
      Object var3 = call(var2, "getItemMeta");
      call(var3, "setOwningPlayer", var0);
      call(var2, "setItemMeta", var3);
      return var2;
   }

   public static void install(Object var0) throws Exception {
      plugin = var0;
      Object var1 = call(var0, "getCommand", "trade");
      call(
         var1,
         "setExecutor",
         PlayerSystems479.proxy(
            "org.bukkit.command.CommandExecutor",
            (var0x, var1x, var2x) -> var1x.getName().equals("onCommand")
               ? command(var2x[0], (String[])var2x[3])
               : PlayerSystems479.objectMethod(var0x, var1x, var2x)
         )
      );
      call(
         var1,
         "setTabCompleter",
         PlayerSystems479.proxy(
            "org.bukkit.command.TabCompleter",
            (var0x, var1x, var2x) -> {
               if (!var1x.getName().equals("onTabComplete")) {
                  return PlayerSystems479.objectMethod(var0x, var1x, var2x);
               }

               ArrayList var3 = new ArrayList();
               String[] var4 = (String[])var2x[3];
               if (var4.length > 0 && var4.length <= 2 && Class.forName("org.bukkit.entity.Player").isInstance(var2x[0])) {
                  for (Object var5 : (Collection)stat("org.bukkit.Bukkit", "getOnlinePlayers")) {
                     if (!id(var5).equals(id(var2x[0]))
                        && Boolean.TRUE.equals(call(var2x[0], "canSee", var5))
                        && name(var5).toLowerCase(Locale.ROOT).startsWith(var4[var4.length - 1].toLowerCase(Locale.ROOT))) {
                        var3.add(name(var5));
                     }
                  }
               }

               return var3;
            }
         )
      );
      PlayerSystems479.event("org.bukkit.event.inventory.InventoryClickEvent", Trade479::click);
      PlayerSystems479.event("org.bukkit.event.inventory.InventoryDragEvent", var0x -> {
         protect(var0x);
         PlayerSystems479.protectInspection(var0x);
      });
      PlayerSystems479.event("org.bukkit.event.inventory.InventoryCloseEvent", var0x -> {
         close(var0x);
         PlayerSystems479.closeInspection(var0x);
      });
      PlayerSystems479.event("org.bukkit.event.player.PlayerQuitEvent", var0x -> {
         try {
            depart(call(var0x, "getPlayer"), null);
         } catch (Exception var2x) {
            PlayerSystems479.error(var2x);
         }
      });
      PlayerSystems479.event("org.bukkit.event.entity.PlayerDeathEvent", var0x -> {
         try {
            depart(call(var0x, "getEntity"), var0x);
         } catch (Exception var2x) {
            PlayerSystems479.error(var2x);
         }
      });
      Object var2 = stat("org.bukkit.Bukkit", "getScheduler");
      GuiSkin490.invoke(
         Class.forName("org.bukkit.scheduler.BukkitScheduler")
            .getMethod("runTaskTimer", Class.forName("org.bukkit.plugin.Plugin"), Runnable.class, long.class, long.class),
         var2,
         new Object[]{var0, Trade479::tick, 1L, 1L}
      );
   }

   private static boolean command(Object var0, String[] var1) {
      try {
         if (!Class.forName("org.bukkit.entity.Player").isInstance(var0)) {
            msg(var0, "&cDieser Befehl ist nur im Spiel verfügbar.");
            return true;
         }

         if (var1.length == 1 && (var1[0].equalsIgnoreCase("abbrechen") || var1[0].equalsIgnoreCase("cancel"))) {
            Trade479.Session var12 = active.get(id(var0));
            if (var12 != null) {
               cancel(var12, "&cDer Handel wurde abgebrochen.", null, null);
            }

            requests.entrySet().removeIf(var1x -> same(var1x.getValue().from, var0) || same(var1x.getValue().to, var0));
            return true;
         }

         boolean var2 = var1.length == 2 && (var1[0].equalsIgnoreCase("accept") || var1[0].equalsIgnoreCase("annehmen"));
         boolean var3 = var1.length == 2 && (var1[0].equalsIgnoreCase("deny") || var1[0].equalsIgnoreCase("ablehnen"));
         if (var1.length != 1 && !var2 && !var3) {
            msg(var0, "&cBenutze: &7'/trade Spielername'");
            return true;
         }

         String var4 = var1[var1.length - 1];
         if (!var4.matches("[A-Za-z0-9_]{1,16}")) {
            msg(var0, "&cBenutze: &7'/trade Spielername'");
            return true;
         }

         Object var5 = PlayerSystems479.online(var0, var4);
         if (var5 == null) {
            return true;
         }

         if (id(var5).equals(id(var0))) {
            msg(var0, "&cDu kannst nicht mit dir selbst handeln.");
            return true;
         }

         Trade479.Request var6 = requests.get(id(var0));
         boolean var7 = var6 != null && id(var6.from).equals(id(var5)) && var6.until > System.currentTimeMillis();
         if (var3) {
            if (var7) {
               requests.remove(id(var0));
               msg(var5, "&cDeine Handelsanfrage wurde abgelehnt.");
               msg(var0, "&cDu hast die Handelsanfrage abgelehnt.");
            } else {
               msg(var0, "&cEs liegt keine gültige Handelsanfrage vor.");
            }

            return true;
         }

         if (!PlayerSystems479.near(var0, var5)) {
            PlayerSystems479.villager(var0);
            return true;
         }

         if (active.containsKey(id(var0)) || active.containsKey(id(var5))) {
            msg(var0, "&cEiner von euch befindet sich bereits in einem Handel.");
            return true;
         }

         if (var7) {
            requests.remove(id(var0));
            start(var6.from, var0);
            return true;
         }

         if (var2) {
            msg(var0, "&cEs liegt keine gültige Handelsanfrage vor.");
            return true;
         }

         Trade479.Request var8 = requests.get(id(var5));
         if (var8 != null && var8.until > System.currentTimeMillis()) {
            msg(
               var0,
               same(var8.from, var0)
                  ? "&cDu hast diesem Spieler bereits eine Handelsanfrage gesendet."
                  : "&cBei diesem Spieler liegt bereits eine Handelsanfrage vor."
            );
            return true;
         }

         requests.entrySet().removeIf(var1x -> same(var1x.getValue().from, var0));
         requests.put(id(var5), new Trade479.Request(var0, var5, System.currentTimeMillis() + 60000L));
         msg(var0, "&aDu hast " + PlayerSystems479.simple(var5) + " &aeine Handelsanfrage gesendet.");
         Object var9 = RankCommands.component("§eDer Spieler " + PlayerSystems479.simple(var0) + " §emöchte mit dir handeln.\n");
         Object var10 = call(
            RankCommands.component("§7<§aAnnehmen§7>"),
            "clickEvent",
            stat("net.kyori.adventure.text.event.ClickEvent", "runCommand", "/trade accept " + name(var0))
         );
         var10 = call(
            var10,
            "hoverEvent",
            stat("net.kyori.adventure.text.event.HoverEvent", "showText", RankCommands.component("§b§oKlicke hier, um die Handelsanfrage anzunehmen."))
         );
         call(var5, "sendMessage", call(var9, "append", var10));
      } catch (Exception var11) {
         PlayerSystems479.error(var11);
         msg(var0, "&cDer Handel konnte nicht geöffnet werden.");
      }

      return true;
   }

   private static boolean same(Object var0, Object var1) {
      try {
         return id(var0).equals(id(var1));
      } catch (Exception var2) {
         return false;
      }
   }

   private static void start(Object var0, Object var1) throws Exception {
      Trade479.Session var2 = new Trade479.Session(var0, var1);

      for (int var3 = 0; var3 < 2; var3++) {
         Object[] var4 = new Object[1];
         Object var5 = PlayerSystems479.proxy(
            "org.bukkit.inventory.InventoryHolder",
            (var1x, var2x, var3x) -> var2x.getName().equals("getInventory") ? var4[0] : PlayerSystems479.objectMethod(var1x, var2x, var3x)
         );
         var4[0] = stat(
            "org.bukkit.Bukkit", "createInventory", var5, 54, RankCommands.component("§8Handel mit " + PlayerSystems479.simple(var2.players[1 - var3]))
         );
         var2.menus[var3] = var4[0];
      }

      active.put(id(var0), var2);
      active.put(id(var1), var2);
      requests.entrySet()
         .removeIf(
            var2x -> same(var2x.getValue().from, var0)
               || same(var2x.getValue().from, var1)
               || same(var2x.getValue().to, var0)
               || same(var2x.getValue().to, var1)
         );

      try {
         render(var2);

         for (int var7 = 0; var7 < 2; var7++) {
            call(var2.players[var7], "openInventory", var2.menus[var7]);
         }
      } catch (Exception var6) {
         cancel(var2, "&cDer Handel wurde abgebrochen.", null, null);
         throw var6;
      }
   }

   private static int side(Trade479.Session var0, Object var1) {
      return same(var0.players[0], var1) ? 0 : 1;
   }

   private static void render(Trade479.Session var0) throws Exception {
      var0.lastCountdown = var0.deadline == 0L ? 0 : Math.max(1, (int)Math.ceil((var0.deadline - System.currentTimeMillis()) / 1000.0));

      for (int var1 = 0; var1 < 2; var1++) {
         Object var2 = var0.menus[var1];
         call(var2, "setItem", 0, head(var0.players[var1], "§eDu"));
         call(var2, "setItem", 8, head(var0.players[1 - var1], "§e" + name(var0.players[1 - var1])));
         put(var2, 4, "OAK_SIGN", "&e&l           TIPP", List.of("&a*Rechtsklick* &8► &f1x das Item", "&a*Linksklick*  &8► &fKompletter Stack"));
         int[] var6;
         int var5 = (var6 = new int[]{13, 22, 31, 36, 37, 38, 39, 40, 41, 42, 43, 44}).length;

         for (int var4 = 0; var4 < var5; var4++) {
            int var3 = var6[var4];
            put(var2, var3, "GRAY_STAINED_GLASS_PANE", " ", List.of());
         }

         int var7 = var0.deadline == 0L ? 0 : Math.max(1, (int)Math.ceil((var0.deadline - System.currentTimeMillis()) / 1000.0));
         put(
            var2,
            3,
            var7 > 0 ? "YELLOW_WOOL" : (var0.accepted[var1] ? "GREEN_WOOL" : "YELLOW_WOOL"),
            var7 > 0 ? "&e" + var7 : (var0.accepted[var1] ? "&7Status: &aAkzeptiert" : "&eKlicke, um zu akzeptieren"),
            List.of()
         );
         if (var7 > 0) {
            call(call(var2, "getItem", 3), "setAmount", var7);
         }

         put(
            var2,
            5,
            var7 > 0 ? "YELLOW_WOOL" : (var0.accepted[1 - var1] ? "GREEN_WOOL" : "YELLOW_WOOL"),
            var0.accepted[1 - var1] ? "&7Status: &aAkzeptiert" : "&7Status: &eHandelt",
            List.of()
         );
         if (var7 > 0) {
            Object var8 = call(var2, "getItem", 5);
            Object var11 = call(var8, "getItemMeta");
            call(var8, "setAmount", var7);
            call(var11, "setDisplayName", "§e" + var7);
            call(var8, "setItemMeta", var11);
         }

         if (var0.coins[var1] > 0L) {
            put(
               var2,
               1,
               "GOLD_NUGGET",
               "&e" + format(var0.coins[var1]) + " ⛂",
               List.of(" &8► &fDiese Münzen erhält dein", "   &fGegenüber, sobald der", "   &fTausch abgeschlossen ist.")
            );
         } else {
            call(var2, "setItem", 1, null);
         }

         if (var0.coins[1 - var1] > 0L) {
            put(
               var2,
               7,
               "GOLD_NUGGET",
               "&e" + format(var0.coins[1 - var1]) + " ⛂",
               List.of(" &8► &fDiese Münzen erhältst du,", "   &fsobald der Tausch", "   &fabgeschlossen ist.")
            );
         } else {
            call(var2, "setItem", 7, null);
         }

         for (int var9 = 0; var9 < 12; var9++) {
            call(var2, "setItem", LEFT[var9], copy(var0.offers[var1][var9]));
            call(var2, "setItem", RIGHT[var9], copy(var0.offers[1 - var1][var9]));
         }

         for (int var10 = 0; var10 < 9; var10++) {
            put(
               var2,
               45 + var10,
               var10 < 3 ? "GOLD_NUGGET" : (var10 < 7 ? "GOLD_INGOT" : "GOLD_BLOCK"),
               "&e&o" + format(MONEY[var10]) + " ⛂",
               List.of(
                  " &8• &fDu &8» &e&o" + format(var0.coins[var1]) + " ⛂",
                  " &8• &fPartner &8» &e&o" + format(var0.coins[1 - var1]) + " ⛂",
                  "",
                  "&fInteraktionen:",
                  "&7&o\"Linksklick\"  &f► &eMünzen hinzufügen",
                  "&7&o\"Rechtsklick\" &f► &cMünzen entfernen"
               )
            );
         }
      }
   }

   private static boolean hasOffer(Trade479.Session var0) throws Exception {
      if (var0.coins[0] <= 0L && var0.coins[1] <= 0L) {
         Object[][] var4 = var0.offers;
         int var3 = var0.offers.length;

         for (int var2 = 0; var2 < var3; var2++) {
            Object[] var1 = var4[var2];
            Object[] var8 = var1;
            int var7 = var1.length;

            for (int var6 = 0; var6 < var7; var6++) {
               Object var5 = var8[var6];
               if (!empty(var5)) {
                  return true;
               }
            }
         }

         return false;
      } else {
         return true;
      }
   }

   private static String format(long var0) {
      return String.format(Locale.GERMANY, "%,d", var0);
   }

   private static void reset(Trade479.Session var0) {
      var0.accepted[0] = var0.accepted[1] = false;
      var0.deadline = 0L;
      var0.lastCountdown = 0;
      var0.revision++;
   }

   private static void protect(Object var0) {
      try {
         Object var1 = call(var0, "getWhoClicked");
         Trade479.Session var2 = active.get(id(var1));
         if (var2 != null && call(call(var0, "getView"), "getTopInventory") == var2.menus[side(var2, var1)]) {
            call(var0, "setCancelled", true);
         }
      } catch (Exception var3) {
         PlayerSystems479.error(var3);
      }
   }

   private static void click(Object var0) {
      PlayerSystems479.protectInspection(var0);

      try {
         Object var1 = call(var0, "getWhoClicked");
         Trade479.Session var2 = active.get(id(var1));
         if (var2 == null) {
            return;
         }

         int var3 = side(var2, var1);
         if (call(call(var0, "getView"), "getTopInventory") != var2.menus[var3]) {
            return;
         }

         call(var0, "setCancelled", true);
         String var4 = String.valueOf(call(var0, "getClick"));
         if (!var4.equals("LEFT") && !var4.equals("RIGHT")) {
            return;
         }

         int var5 = ((Number)call(var0, "getRawSlot")).intValue();
         int var6 = ((Number)call(var0, "getSlot")).intValue();
         if (var5 < 0 || var5 >= 90 || !empty(call(var0, "getCursor"))) {
            return;
         }

         PlayerSystems479.later(() -> {
            try {
               if (var2.ended || call(call(var1, "getOpenInventory"), "getTopInventory") != var2.menus[var3]) {
                  return;
               }

               act(var2, var3, var5, var6, var4.equals("RIGHT"));
            } catch (Exception var9) {
               PlayerSystems479.error(var9);

               try {
                  cancel(var2, "&cDer Handel wurde abgebrochen.", null, null);
               } catch (Exception var8) {
                  PlayerSystems479.error(var8);
               }
            }
         });
      } catch (Exception var7) {
         PlayerSystems479.error(var7);
      }
   }

   private static void act(Trade479.Session var0, int var1, int var2, int var3, boolean var4) throws Exception {
      if (!PlayerSystems479.near(var0.players[0], var0.players[1])) {
         cancel(var0, "&cDer Spieler steht nicht in deiner Nähe! &8<10 Blöcke>", null, null);
      } else if (var2 == 3) {
         if (!hasOffer(var0)) {
            PlayerSystems479.villager(var0.players[var1]);
         } else {
            Sounds485.play(var0.players[var1], "click");
            var0.accepted[var1] = !var0.accepted[var1];
            var0.deadline = var0.accepted[0] && var0.accepted[1] ? System.currentTimeMillis() + 5000L : 0L;
            var0.revision++;
            render(var0);
         }
      } else if (var2 >= 45 && var2 < 54) {
         long var13 = var0.coins[var1];
         long var17 = MONEY[var2 - 45];
         long var21 = var4 ? Math.max(0L, var13 - var17) : Math.min(1000000000000L, var13 + var17);
         if (var21 != var13) {
            if (var21 > balance(var0.players[var1])) {
               msg(var0.players[var1], "&cDu hast nicht genügend Münzen.");
            } else {
               Sounds485.play(var0.players[var1], "click");
               var0.coins[var1] = var21;
               reset(var0);
               render(var0);
            }
         }
      } else {
         int var5 = -1;

         for (int var6 = 0; var6 < 12; var6++) {
            if (var2 == LEFT[var6]) {
               var5 = var6;
            }
         }

         if (var5 >= 0) {
            Object var15 = var0.offers[var1][var5];
            if (var15 != null) {
               Object var16 = copy(var15);
               int var18 = ((Number)call(var15, "getAmount")).intValue();
               int var20 = var4 ? 1 : var18;
               call(var16, "setAmount", var20);
               Object[] var22 = storage(var0.players[var1]);
               if (!fit(var22, List.of(var16))) {
                  msg(var0.players[var1], "&cDein Inventar ist voll.");
               } else {
                  call(call(var0.players[var1], "getInventory"), "setStorageContents", (Object)var22);
                  if (var20 == var18) {
                     var0.offers[var1][var5] = null;
                  } else {
                     call(var15, "setAmount", var18 - var20);
                  }

                  Sounds485.play(var0.players[var1], "click");
                  reset(var0);
                  render(var0);
               }
            }
         } else if (var2 >= 54 && var3 >= 0 && var3 < 36) {
            Object var14 = call(var0.players[var1], "getInventory");
            Object var7 = call(var14, "getItem", var3);
            if (!empty(var7)) {
               int var8 = -1;

               for (int var9 = 0; var9 < 12; var9++) {
                  if (var0.offers[var1][var9] == null) {
                     var8 = var9;
                     break;
                  }
               }

               if (var8 < 0) {
                  msg(var0.players[var1], "&cDeine Angebotsseite ist voll.");
               } else {
                  int var19 = ((Number)call(var7, "getAmount")).intValue();
                  int var10 = var4 ? 1 : var19;
                  Object var11 = copy(var7);
                  call(var11, "setAmount", var10);
                  var0.offers[var1][var8] = var11;
                  Sounds485.play(var0.players[var1], "click");
                  if (var10 == var19) {
                     call(var14, "setItem", var3, null);
                  } else {
                     Object var12 = copy(var7);
                     call(var12, "setAmount", var19 - var10);
                     call(var14, "setItem", var3, var12);
                  }

                  reset(var0);
                  render(var0);
               }
            }
         }
      }
   }

   private static double balance(Object var0) throws Exception {
      return ((Number)call(economy(), "balance", id(var0), name(var0), "muenzen")).doubleValue();
   }

   private static Object[] storage(Object var0) throws Exception {
      Object[] var1 = (Object[])call(call(var0, "getInventory"), "getStorageContents");
      Object[] var2 = (Object[])var1.clone();

      for (int var3 = 0; var3 < var2.length; var3++) {
         var2[var3] = copy(var2[var3]);
      }

      return var2;
   }

   static boolean fit(Object[] var0, List<Object> var1) throws Exception {
      for (Object var2 : var1) {
         if (!empty(var2)) {
            int var4 = ((Number)call(var2, "getAmount")).intValue();
            int var5 = ((Number)call(var2, "getMaxStackSize")).intValue();

            for (int var6 = 0; var6 < var0.length && var4 > 0; var6++) {
               if (!empty(var0[var6]) && Boolean.TRUE.equals(call(var0[var6], "isSimilar", var2))) {
                  int var7 = ((Number)call(var0[var6], "getAmount")).intValue();
                  int var8 = Math.max(0, Math.min(var4, var5 - var7));
                  call(var0[var6], "setAmount", var7 + var8);
                  var4 -= var8;
               }
            }

            for (int var9 = 0; var9 < var0.length && var4 > 0; var9++) {
               if (empty(var0[var9])) {
                  var0[var9] = copy(var2);
                  int var10 = Math.min(var4, var5);
                  call(var0[var9], "setAmount", var10);
                  var4 -= var10;
               }
            }

            if (var4 > 0) {
               return false;
            }
         }
      }

      return true;
   }

   private static List<Object> offered(Trade479.Session var0, int var1) {
      ArrayList var2 = new ArrayList();
      Object[] var6;
      int var5 = (var6 = var0.offers[var1]).length;

      for (int var4 = 0; var4 < var5; var4++) {
         Object var3 = var6[var4];
         if (var3 != null) {
            var2.add(var3);
         }
      }

      return var2;
   }

   private static void complete(Trade479.Session var0) throws Exception {
      if (!var0.ended) {
         if (!hasOffer(var0)) {
            reset(var0);
            render(var0);
         } else if (!PlayerSystems479.near(var0.players[0], var0.players[1])) {
            cancel(var0, "&cDer Handel wurde abgebrochen.", null, null);
         } else {
            Object[][] var1 = new Object[][]{storage(var0.players[0]), storage(var0.players[1])};
            Object[][] var2 = new Object[][]{(Object[])var1[0].clone(), (Object[])var1[1].clone()};

            for (int var3 = 0; var3 < 2; var3++) {
               for (int var4 = 0; var4 < var2[var3].length; var4++) {
                  var2[var3][var4] = copy(var2[var3][var4]);
               }
            }

            if (fit(var2[0], offered(var0, 1)) && fit(var2[1], offered(var0, 0))) {
               Object var13 = economy();
               double[] var14 = new double[]{balance(var0.players[0]), balance(var0.players[1])};
               synchronized (var13) {
                  for (int var6 = 0; var6 < 2; var6++) {
                     if (!Double.isFinite(var14[var6]) || var14[var6] < var0.coins[var6]) {
                        cancel(var0, "&cEs sind nicht mehr genügend Münzen vorhanden.", null, null);
                        return;
                     }
                  }

                  try {
                     for (int var15 = 0; var15 < 2; var15++) {
                        call(
                           var13,
                           "set",
                           id(var0.players[var15]),
                           name(var0.players[var15]),
                           "muenzen",
                           var14[var15] - var0.coins[var15] + var0.coins[1 - var15]
                        );
                     }

                     for (int var16 = 0; var16 < 2; var16++) {
                        call(call(var0.players[var16], "getInventory"), "setStorageContents", (Object)var2[var16]);
                     }
                  } catch (Exception var11) {
                     for (int var7 = 0; var7 < 2; var7++) {
                        try {
                           call(var13, "set", id(var0.players[var7]), name(var0.players[var7]), "muenzen", var14[var7]);
                           call(call(var0.players[var7], "getInventory"), "setStorageContents", (Object)var1[var7]);
                        } catch (Exception var10) {
                           PlayerSystems479.error(var10);
                        }
                     }

                     throw var11;
                  }
               }

               Object[][] var5 = new Object[][]{(Object[])var0.offers[0].clone(), (Object[])var0.offers[1].clone()};
               int[] var17 = new int[2];

               for (int var18 = 0; var18 < 2; var18++) {
                  for (Object var8 : offered(var0, var18)) {
                     var17[var18] += ((Number)call(var8, "getAmount")).intValue();
                  }
               }

               var0.offers = new Object[2][12];
               finish(var0);

               for (int var19 = 0; var19 < 2; var19++) {
                  Object var20 = var0.players[var19];
                  StringBuilder var21 = new StringBuilder("&e&lTrade " + (var0.coins[0] <= 0L && var0.coins[1] <= 0L ? "" : "Münzen ") + "Zusammenfassung\n");
                  if (var0.coins[var19] > 0L) {
                     var21.append("\n &8► &fDeine gezahlten Münzen: &e&o").append(format(var0.coins[var19])).append(" ⛂");
                  }

                  if (var0.coins[1 - var19] > 0L) {
                     var21.append("\n &8► &fDeine erhaltenen Münzen: &e&o").append(format(var0.coins[1 - var19])).append(" ⛂");
                  }

                  var21.append("\n &8► &fDeine gegebenen Items: &e&o")
                     .append(var17[var19])
                     .append("\n &8► &fDeine erhaltenen Items: &e&o")
                     .append(var17[1 - var19]);
                  var21.append("\n &8• &7Gegeben: ").append(itemSummary(var5[var19])).append("\n &8• &7Erhalten: ").append(itemSummary(var5[1 - var19]));
                  msg(var20, var21.toString());
                  call(var20, "sendTitle", "", "§eTausch abgeschlossen", 5, 50, 10);
                  call(var20, "playSound", call(var20, "getLocation"), "minecraft:entity.player.levelup", 1.0F, 1.0F);
               }
            } else {
               cancel(var0, "&cEin Inventar hat nicht genügend Platz. Der Handel wurde abgebrochen.", null, null);
            }
         }
      }
   }

   static String itemSummary(Object[] var0) throws Exception {
      ArrayList var1 = new ArrayList();
      Object[] var5 = var0;
      int var4 = var0.length;

      for (int var3 = 0; var3 < var4; var3++) {
         Object var2 = var5[var3];
         if (!empty(var2)) {
            String var6 = String.valueOf(call(var2, "getType"));
            String var7 = null;
            Object var8 = call(var2, "getItemMeta");

            try {
               if (Boolean.TRUE.equals(call(var8, "hasDisplayName"))) {
                  var7 = String.valueOf(call(var8, "getDisplayName"));
               }
            } catch (Exception var14) {
            }

            if (var7 == null || var7.isBlank()) {
               StringBuilder var9 = new StringBuilder();
               String[] var13;
               int var12 = (var13 = var6.toLowerCase(Locale.ROOT).split("_")).length;

               for (int var11 = 0; var11 < var12; var11++) {
                  String var10 = var13[var11];
                  if (var9.length() > 0) {
                     var9.append(' ');
                  }

                  var9.append(Character.toUpperCase(var10.charAt(0))).append(var10.substring(1));
               }

               var7 = var9.toString();
            }

            var1.add("&e" + call(var2, "getAmount") + "× &f" + var7);
         }
      }

      return var1.isEmpty() ? "&7-/-" : String.join("&8, ", var1);
   }

   private static void give(Object var0, Object var1) throws Exception {
      Object var2 = Array.newInstance(Class.forName("org.bukkit.inventory.ItemStack"), 1);
      Array.set(var2, 0, var1);
      Map var3 = (Map)call(call(var0, "getInventory"), "addItem", var2);

      for (Object var4 : var3.values()) {
         call(call(var0, "getWorld"), "dropItemNaturally", call(var0, "getLocation"), var4);
      }
   }

   private static void cancel(Trade479.Session var0, String var1, Object var2, Object var3) throws Exception {
      if (!var0.ended) {
         var0.ended = true;
         Object[] var7 = var0.players;
         int var6 = var0.players.length;

         for (int var5 = 0; var5 < var6; var5++) {
            Object var4 = var7[var5];
            active.remove(id(var4));
         }

         for (int var8 = 0; var8 < 2; var8++) {
            for (int var10 = 0; var10 < 12; var10++) {
               Object var11 = var0.offers[var8][var10];
               if (var11 != null) {
                  if (var2 != null && same(var2, var0.players[var8])) {
                     List var12 = (List)call(var3, "getDrops");
                     var12.add(var11);
                  } else {
                     give(var0.players[var8], var11);
                  }

                  var0.offers[var8][var10] = null;
               }
            }

            msg(var0.players[var8], var1);
         }

         for (int var9 = 0; var9 < 2; var9++) {
            if (call(call(var0.players[var9], "getOpenInventory"), "getTopInventory") == var0.menus[var9]) {
               call(var0.players[var9], "closeInventory");
            }
         }
      }
   }

   private static void finish(Trade479.Session var0) throws Exception {
      var0.ended = true;
      Object[] var4 = var0.players;
      int var3 = var0.players.length;

      for (int var2 = 0; var2 < var3; var2++) {
         Object var1 = var4[var2];
         active.remove(id(var1));
      }

      for (int var5 = 0; var5 < 2; var5++) {
         if (call(call(var0.players[var5], "getOpenInventory"), "getTopInventory") == var0.menus[var5]) {
            call(var0.players[var5], "closeInventory");
         }
      }
   }

   private static void close(Object var0) {
      try {
         Object var1 = call(var0, "getPlayer");
         Trade479.Session var2 = active.get(id(var1));
         if (var2 != null && call(var0, "getInventory") == var2.menus[side(var2, var1)]) {
            cancel(var2, "&cDer Handel wurde abgebrochen.", null, null);
         }
      } catch (Exception var3) {
         PlayerSystems479.error(var3);
      }
   }

   private static void depart(Object var0, Object var1) throws Exception {
      Trade479.Session var2 = active.get(id(var0));
      if (var2 != null) {
         cancel(var2, "&cDer Handel wurde abgebrochen.", var1 == null ? null : var0, var1);
      }

      requests.entrySet().removeIf(var1x -> same(var1x.getValue().from, var0) || same(var1x.getValue().to, var0));
   }

   private static void tick() {
      long var0 = System.currentTimeMillis();

      try {
         requests.entrySet().removeIf(var2x -> var2x.getValue().until <= var0);

         for (Trade479.Session var2 : new HashSet<>(active.values())) {
            try {
               if (!var2.ended) {
                  if (!Boolean.TRUE.equals(call(var2.players[0], "isOnline"))
                     || !Boolean.TRUE.equals(call(var2.players[1], "isOnline"))
                     || !PlayerSystems479.near(var2.players[0], var2.players[1])) {
                     cancel(var2, "&cDer Handel wurde abgebrochen.", null, null);
                  } else if (var2.deadline > 0L) {
                     int var4 = Math.max(1, (int)Math.ceil((var2.deadline - var0) / 1000.0));
                     if (var0 >= var2.deadline) {
                        if (var2.lastCountdown != 1) {
                           render(var2);
                           var2.deadline = var0 + 1000L;
                        } else {
                           complete(var2);
                        }
                     } else if (var4 != var2.lastCountdown) {
                        render(var2);
                     }
                  }
               }
            } catch (Exception var5) {
               PlayerSystems479.error(var5);
               cancel(var2, "&cDer Handel wurde abgebrochen.", null, null);
            }
         }
      } catch (Exception var6) {
         PlayerSystems479.error(var6);
      }
   }

   public static void shutdown() {
      for (Trade479.Session var0 : new HashSet<>(active.values())) {
         try {
            cancel(var0, "&cDer Handel wurde wegen des Serverstopps abgebrochen.", null, null);
         } catch (Exception var3) {
            PlayerSystems479.error(var3);
         }
      }

      requests.clear();
   }

   private record Request(Object from, Object to, long until) {
   }

   private static final class Session {
      Object[] players = new Object[2];
      Object[] menus = new Object[2];
      Object[][] offers = new Object[2][12];
      long[] coins = new long[2];
      boolean[] accepted = new boolean[2];
      boolean ended;
      long deadline;
      int lastCountdown;
      int revision;

      Session(Object var1, Object var2) {
         this.players[0] = var1;
         this.players[1] = var2;
      }
   }
}
