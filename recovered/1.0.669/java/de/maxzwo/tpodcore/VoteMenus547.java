package de.maxzwo.tpodcore;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;

public final class VoteMenus547 {
   static Object item(String var0, String var1, List<String> var2) throws Exception {
      return Vote547.core("Ui501", "item", var0.toUpperCase(Locale.ROOT), var1, var2);
   }

   static Object arrow(boolean var0, String var1) throws Exception {
      Object var2 = item("PAPER", var1, List.of());
      Object var3 = Vote547.call(var2, "getItemMeta");
      Object var4 = Vote547.stat("org.bukkit.NamespacedKey", "fromString", "minecraft:tpod/gui/arrow_" + (var0 ? "right" : "left"));
      Vote547.call(var3, "setItemModel", var4);
      Vote547.call(var2, "setItemMeta", var3);
      return var2;
   }

   static Object glass(String var0) throws Exception {
      Object var1 = item(var0 + "_STAINED_GLASS_PANE", " ", List.of());

      try {
         Object var2 = Vote547.call(var1, "getItemMeta");
         Vote547.call(var2, "setHideTooltip", true);
         Vote547.call(var1, "setItemMeta", var2);
      } catch (NoSuchMethodException var3) {
      }

      return var1;
   }

   static Object head(Object var0, String var1, List<String> var2) throws Exception {
      Object var3 = item("PLAYER_HEAD", var1, var2);
      Object var4 = Vote547.call(var3, "getItemMeta");
      Vote547.call(var4, "setOwningPlayer", var0);
      Vote547.call(var3, "setItemMeta", var4);
      return var3;
   }

   static Object icon(boolean var0, String var1, List<String> var2) throws Exception {
      return Vote547.core("GuiSkin490", "icon", item(var0 ? "GREEN_DYE" : "RED_DYE", var1, var2), "Signals536", var0 ? 4 : 0);
   }

   static VoteMenus547.Session create(Object var0, int var1, String var2) throws Exception {
      Object[] var3 = new Object[]{null};
      Object var4 = Vote547.proxy("org.bukkit.inventory.InventoryHolder", (var1x, var2x, var3x) -> var2x.getName().equals("getInventory") ? var3[0] : null);
      if (var1 == 0) {
         Enum var5 = Enum.valueOf((Class<Enum>)Vote547.cls("org.bukkit.event.inventory.InventoryType"), "HOPPER");
         var3[0] = Vote547.stat("org.bukkit.Bukkit", "createInventory", var4, var5, Vote547.component(var2));
      } else {
         var3[0] = Vote547.stat("org.bukkit.Bukkit", "createInventory", var4, var1 * 9, Vote547.component(var2));
      }

      return new VoteMenus547.Session(var3[0], var4, new HashMap<>(), var1 == 0 ? 5 : var1 * 9);
   }

   static void set(VoteMenus547.Session var0, int var1, Object var2, VoteMenus547.Action var3) throws Exception {
      Vote547.call(var0.inv, "setItem", var1, var2);
      if (var3 != null) {
         var0.actions.put(var1, var3);
      }
   }

   static void filler(VoteMenus547.Session var0, String var1, int var2, int var3) throws Exception {
      Object var4 = glass(var1);

      for (int var5 = var2; var5 < var3; var5++) {
         set(var0, var5, var4, null);
      }
   }

   static void show(Object var0, VoteMenus547.Session var1) throws Exception {
      Vote547.sessions.put(Vote547.id(var0), var1);

      try {
         Vote547.call(var0, "openInventory", var1.inv);
      } catch (Exception var3) {
         Vote547.sessions.remove(Vote547.id(var0), var1);
         throw var3;
      }
   }

   static void back(VoteMenus547.Session var0, Object var1, VoteMenus547.Action var2) throws Exception {
      set(var0, 0, item("OAK_DOOR", "&cZurück zur Übersicht", List.of()), var2);
   }

   static List<String> statsLore(Object var0) throws Exception {
      int var1 = Vote547.normalMaximum();
      return new ArrayList<>(
         List.of(
            "&7Deine Coins:",
            " &8• &bVotecoins: " + Vote547.points(var0) + (var1 > 0 ? " &8<&7max: &b" + var1 + "&8>" : ""),
            " &8• &6Goldene Votecoins: " + Vote547.store.gold(Vote547.id(var0)) + " &8<&7max: &6" + Vote547.cap() + "&8>",
            "",
            "&fDu hast bereits &e" + Vote547.call(Vote547.user(var0), "getAllTimeTotal") + "× &ffür",
            "&funser Netzwerk gevotet!",
            "&eVielen Dank! ◕‿◕"
         )
      );
   }

   public static void main(Object var0) throws Exception {
      VoteMenus547.Session var1 = create(var0, 3, "          &b&lVOTE-SYSTEM");
      filler(var1, "LIGHT_BLUE", 9, 18);
      set(
         var1,
         2,
         item("POWERED_RAIL", "&eDein Vote-Fortschritt", List.of("&7Sieh dir deine Votes im Kalender an.", "", "&8► &fKlicke, um den Kalender zu öffnen.")),
         () -> calendar(var0, YearMonth.now(ZoneId.of("Europe/Berlin")))
      );
      set(var1, 4, head(var0, "&bDeine Statistiken", statsLore(var0)), () -> statistics(var0));
      set(
         var1,
         6,
         item("GOLD_BLOCK", "&dVote-Shops", List.of("&7Gib deine Votecoins für Belohnungen aus.", "", "&8► &fKlicke, um die Shops zu öffnen.")),
         () -> overview(var0)
      );

      for (int var2 = 0; var2 < 2; var2++) {
         int var3 = var2;
         Object var4 = Vote547.site(Vote547.service(var2));
         boolean var5 = var4 != null && Boolean.TRUE.equals(Vote547.call(Vote547.user(var0), "canVoteSite", var4));
         List var6 = new ArrayList<>(
            List.of(var5 ? "&bDu kannst jetzt voten." : "&cDu hast bereits gevotet.", "", "&7&oKlicke, um den Votelink im", "&7&oChat anzeigen zu lassen.")
         );
         if (var4 == null) {
            var6 = List.of("&cDiese Vote-Seite ist momentan nicht verfügbar.");
         } else if (!var5) {
            var6.add("&7Erneut möglich in: &e" + duration(((Number)Vote547.call(Vote547.user(var0), "voteNextDurationTime", var4)).longValue()));
         }

         set(var1, 21 + var2 * 2, item("PAPER", "&b" + Vote547.siteName(var2), var6), () -> {
            if (Vote547.site(Vote547.service(var3)) == null) {
               Vote547.no(var0);
            } else {
               Vote547.link(var0, var3);
            }
         });
      }

      set(
         var1,
         22,
         item(
            "CHEST",
            "&eDeine Vote-Belohnungen",
            List.of(
               "&7Heute pro Vote: &b" + Vote547.rewardToday(var0) + " Votecoin" + (Vote547.perVote() == 1 ? "" : "s"),
               "",
               "&8► &fKlicke hier für weitere Informationen."
            )
         ),
         () -> rewards(var0)
      );
      show(var0, var1);
   }

   static String duration(long var0) {
      var0 = Math.max(0L, var0);
      long var2 = var0 / 86400L;
      long var4 = var0 / 3600L % 24L;
      long var6 = var0 / 60L % 60L;
      long var8 = var0 % 60L;
      if (var2 > 0L) {
         return var2 + (var2 == 1L ? " Tag" : " Tage") + (var4 > 0L ? " " + var4 + (var4 == 1L ? " Stunde" : " Stunden") : "");
      } else if (var4 > 0L) {
         return var4 + (var4 == 1L ? " Stunde" : " Stunden") + (var6 > 0L ? " " + var6 + (var6 == 1L ? " Minute" : " Minuten") : "");
      } else {
         return var6 > 0L
            ? var6 + (var6 == 1L ? " Minute" : " Minuten") + (var8 > 0L ? " " + var8 + (var8 == 1L ? " Sekunde" : " Sekunden") : "")
            : var8 + (var8 == 1L ? " Sekunde" : " Sekunden");
      }
   }

   public static void statistics(Object var0) throws Exception {
      VoteMenus547.Session var1 = create(var0, 3, "        &bDeine Vote-Statistiken");
      filler(var1, "LIGHT_BLUE", 9, 18);
      back(var1, var0, () -> main(var0));
      set(var1, 4, head(var0, "&bDeine Statistiken", statsLore(var0)), null);
      Object var2 = Vote547.user(var0);
      set(
         var1,
         20,
         item(
            "CLOCK",
            "&eDeine Votes",
            List.of(
               "&7Heute: &e" + Vote547.call(var2, "getDailyTotal"),
               "&7Diese Woche: &e" + Vote547.call(var2, "getWeeklyTotal"),
               "&7Diesen Monat: &e" + Vote547.call(var2, "getMonthTotal"),
               "&7Insgesamt: &e" + Vote547.call(var2, "getAllTimeTotal")
            )
         ),
         null
      );
      set(
         var1,
         22,
         item("POWERED_RAIL", "&eDein Vote-Fortschritt", List.of("&8► &fKlicke, um den Kalender zu öffnen.")),
         () -> calendar(var0, YearMonth.now(ZoneId.of("Europe/Berlin")))
      );
      set(var1, 24, item("CHEST", "&dVote-Shops", List.of("&8► &fKlicke, um die Shops zu öffnen.")), () -> overview(var0));
      show(var0, var1);
   }

   static void rewards(Object var0) throws Exception {
      VoteMenus547.Session var1 = create(var0, 3, "          &eVote-Belohnungen");
      back(var1, var0, () -> main(var0));
      filler(var1, "YELLOW", 9, 18);
      set(
         var1,
         3,
         item(
            "NETHER_STAR",
            "&bVotecoins",
            List.of(
               "&7Pro bestätigtem Vote erhältst du",
               "&b2 Votecoins&7.",
               "",
               "&7Jeder 7. Vote-Tag: &b8 pro Vote&7.",
               "&7Pausentage setzen nichts zurück.",
               "",
               "&7Mit diesen Coins kannst du im",
               "&bVotecoins-Shop &7einkaufen."
            )
         ),
         () -> shop(var0, false, 0)
      );
      List var2 = Vote547.bonus() > 0
         ? List.of(
            "&7Wenn du am selben Tag auf beiden",
            "&7Vote-Seiten votest, erhältst du",
            "&6" + Vote547.bonus() + " goldene Votecoins&7.",
            "",
            "&7Maximaler Kontostand: &6" + Vote547.cap()
         )
         : List.of("&7Goldene Votecoins sind besondere", "&7Coins für den goldenen Vote-Shop.", "", "&7Aktuell ist kein täglicher Bonus aktiv.");
      set(var1, 5, item("GOLD_INGOT", "&6Goldene Votecoins", var2), () -> shop(var0, true, 0));
      show(var0, var1);
   }

   public static void overview(Object var0) throws Exception {
      VoteMenus547.Session var1 = create(var0, 2, "    &d&lVOTE-SHOPS ÜBERSICHT");
      back(var1, var0, () -> main(var0));
      filler(var1, "PURPLE", 9, 18);
      set(
         var1,
         3,
         item(
            "NETHER_STAR",
            "&bVotecoins-Shop",
            List.of(
               "&7Hier kannst du deine &bVotecoins",
               "&7gegen Belohnungen eintauschen.",
               "",
               "&7Du hast &b" + Vote547.points(var0) + " Votecoins&7.",
               "",
               "&8► &fKlicke, um den Shop zu öffnen."
            )
         ),
         () -> shop(var0, false, 0)
      );
      set(
         var1,
         5,
         item(
            "GOLD_INGOT",
            "&6Goldene Votecoins-Shop",
            List.of(
               "&7Hier kannst du deine &6goldenen",
               "&6Votecoins &7gegen Belohnungen eintauschen.",
               "",
               "&7Du hast &6" + Vote547.store.gold(Vote547.id(var0)) + " goldene Votecoins&7.",
               "",
               "&8► &fKlicke, um den Shop zu öffnen."
            )
         ),
         () -> shop(var0, true, 0)
      );
      show(var0, var1);
   }

   static Object manager() throws Exception {
      return Vote547.call(Vote547.voting, "getVoteShopManager");
   }

   static List<VoteMenus547.Product> products(Object var0, boolean var1) throws Exception {
      ArrayList var2 = new ArrayList();
      if (var1) {
         Object var9 = Vote547.call(Vote547.config, "getConfigurationSection", "golden-shop.items");
         if (var9 == null) {
            return var2;
         }

         for (Object var13 : (Set)Vote547.call(var9, "getKeys", false)) {
            String var14 = "golden-shop.items." + var13 + ".";
            if (Boolean.TRUE.equals(Vote547.cfg(var14 + "enabled", false))) {
               int var15 = Vote547.number(var14 + "cost", 0, 1000000);
               String var16 = Vote547.cfg(var14 + "command", "").toString().strip();
               if (var15 > 0 && !var16.isEmpty()) {
                  var2.add(
                     new VoteMenus547.Product(
                        var13.toString(),
                        "",
                        Vote547.cfg(var14 + "name", var13).toString(),
                        Vote547.cfg(var14 + "material", "CHEST").toString(),
                        var15,
                        true,
                        var16
                     )
                  );
               }
            }
         }

         return var2;
      } else {
         Object var3 = Vote547.call(manager(), "getDefinition");

         for (Object var5 : ((Map)Vote547.call(var3, "getMainEntries")).values()) {
            addNative(var2, var0, var5, "");
         }

         for (Entry var12 : ((Map)Vote547.call(var3, "getCategories")).entrySet()) {
            Object var6 = Vote547.call(var12.getValue(), "getEntries");

            for (Object var8 : ((Map)var6).values()) {
               addNative(var2, var0, var8, var12.getKey().toString());
            }
         }

         return var2;
      }
   }

   static void addNative(List<VoteMenus547.Product> var0, Object var1, Object var2, String var3) throws Exception {
      if (var2.getClass().getSimpleName().equals("VoteShopItem") && !Boolean.TRUE.equals(Vote547.call(var2, "isNotBuyable"))) {
         String var4 = String.valueOf(Vote547.call(var2, "getPermission"));
         if (var4 == null
            || var4.isBlank()
            || var4.equals("null")
            || !Boolean.TRUE.equals(Vote547.call(var2, "isHideOnNoPermission"))
            || Boolean.TRUE.equals(Vote547.call(var1, "hasPermission", var4))) {
            Object var5 = Vote547.call(var2, "getDisplaySection");
            String var6 = var5 == null ? "CHEST" : String.valueOf(Vote547.call(var5, "getString", "Material", "CHEST"));
            String var7 = var5 == null
               ? Vote547.call(var2, "getIdentifierName").toString()
               : String.valueOf(Vote547.call(var5, "getString", "Name", Vote547.call(var2, "getIdentifierName")));
            var0.add(
               new VoteMenus547.Product(
                  Vote547.call(var2, "getIdentifier").toString(), var3, var7, var6, ((Number)Vote547.call(var2, "getCost")).intValue(), false, ""
               )
            );
         }
      }
   }

   static Object nativeProduct(VoteMenus547.Product var0) throws Exception {
      return var0.category.isEmpty() ? Vote547.call(manager(), "getMainEntry", var0.id) : Vote547.call(manager(), "getCategoryEntry", var0.category, var0.id);
   }

   static String cost(VoteMenus547.Product var0) {
      return (var0.gold ? "&6" : "&b") + var0.cost + (var0.gold ? " goldene Votecoins" : " Votecoins");
   }

   public static void shop(Object var0, boolean var1, int var2) throws Exception {
      List var3 = products(var0, var1);
      int var4 = Math.max(1, (var3.size() + 6) / 7);
      int var5 = Math.max(0, Math.min(var2, var4 - 1));
      String var6 = (var1 ? "&6Goldene Votecoins Shop" : "&bVotecoins Shop")
         + " &8<&7"
         + (var1 ? Vote547.store.gold(Vote547.id(var0)) : Vote547.points(var0))
         + "&8>";
      VoteMenus547.Session var7 = create(var0, 3, var6);
      back(var7, var0, () -> overview(var0));
      filler(var7, var1 ? "ORANGE" : "LIGHT_BLUE", 9, 18);
      set(var7, 3, item("NETHER_STAR", "&bVotecoins-Shop", List.of("&7Deine Votecoins: &b" + Vote547.points(var0))), () -> shop(var0, false, 0));
      set(
         var7,
         5,
         item("GOLD_INGOT", "&6Goldene Votecoins-Shop", List.of("&7Deine goldenen Votecoins: &6" + Vote547.store.gold(Vote547.id(var0)))),
         () -> shop(var0, true, 0)
      );
      if (var5 > 0) {
         set(var7, 7, arrow(false, "&e◄ Vorherige Seite"), () -> shop(var0, var1, var5 - 1));
      }

      if (var5 + 1 < var4) {
         set(var7, 8, arrow(true, "&eNächste Seite ►"), () -> shop(var0, var1, var5 + 1));
      }

      int var8 = Math.min(7, var3.size() - var5 * 7);
      int var9 = 18 + (9 - Math.max(0, var8)) / 2;

      for (int var10 = 0; var10 < var8; var10++) {
         VoteMenus547.Product var11 = (VoteMenus547.Product)var3.get(var5 * 7 + var10);
         set(
            var7,
            var9 + var10,
            item(var11.material, var11.name, List.of("&7Preis: " + cost(var11), "", "&8► &fKlicke hier, um den Kauf", "  &fzu bestätigen.")),
            () -> confirm(var0, var11, var5)
         );
      }

      if (var3.isEmpty()) {
         set(var7, 22, item("BARRIER", "&7Keine Artikel verfügbar", List.of("&7Zurzeit werden in diesem Shop", "&7keine Artikel angeboten.")), null);
      }

      show(var0, var7);
   }

   static boolean commandsReady(Object var0, Object var1) throws Exception {
      String var2 = Vote547.call(var1, "getRewardsPath").toString();
      Object var3 = Vote547.call(Vote547.call(Vote547.voting, "getShopFile"), "getData");

      for (Object var5 : (List)Vote547.call(var3, "getStringList", var2 + ".Commands")) {
         if (!commandExists(var5.toString())) {
            Vote547.msg(var0, "&cDiese Belohnung ist gerade nicht verfügbar.");
            Vote547.no(var0);
            return false;
         }
      }

      return true;
   }

   static boolean commandExists(String var0) throws Exception {
      String var1 = var0.strip().replaceFirst("^/", "").split("\\s+", 2)[0];
      return !var1.isEmpty() && Vote547.call(Vote547.call(Vote547.stat("org.bukkit.Bukkit", "getServer"), "getCommandMap"), "getCommand", var1) != null;
   }

   static void confirm(Object var0, VoteMenus547.Product var1, int var2) throws Exception {
      if (var1.gold && Vote547.store.gold(Vote547.id(var0)) < var1.cost || !var1.gold && Vote547.points(var0) < var1.cost) {
         Vote547.msg(var0, "&cDu hast nicht genügend " + (var1.gold ? "goldene Votecoins" : "Votecoins") + "!");
         Vote547.no(var0);
      } else {
         VoteMenus547.Session var3 = create(var0, 0, "       &6Kauf bestätigen?");
         filler(var3, "PURPLE", 0, 5);
         set(var3, 0, icon(false, "&cAbbrechen", List.of()), () -> {
            Vote547.no(var0);
            shop(var0, var1.gold, var2);
         });
         set(var3, 2, item(var1.material, var1.name, List.of("&7Preis: " + cost(var1))), null);
         set(var3, 4, icon(true, "&aKaufen", List.of("&8► &fKlicke, um den Kauf zu bestätigen.")), () -> purchase(var0, var1, var2));
         show(var0, var3);
      }
   }

   static void purchase(Object var0, VoteMenus547.Product var1, int var2) throws Exception {
      if (!Vote547.ready(var0)) {
         Vote547.call(var0, "closeInventory");
      } else {
         UUID var3 = Vote547.id(var0);
         if (Vote547.busy.add(var3)) {
            try {
               List var4 = products(var0, var1.gold);
               VoteMenus547.Product var5 = var4.stream()
                  .filter(var1x -> var1x.id.equals(var1.id) && var1x.category.equals(var1.category))
                  .findFirst()
                  .orElse(null);
               if (var5 == null) {
                  Vote547.msg(var0, "&cDieser Artikel ist gerade nicht verfügbar.");
                  Vote547.no(var0);
                  shop(var0, var1.gold, var2);
               } else if (var5.cost != var1.cost || !var5.command.equals(var1.command)) {
                  Vote547.msg(var0, "&eDas Angebot hat sich geändert. Bitte bestätige den Kauf erneut.");
                  confirm(var0, var5, var2);
               } else {
                  if (var5.gold) {
                     if (!commandExists(var5.command)) {
                        Vote547.msg(var0, "&cDiese Belohnung ist gerade nicht verfügbar.");
                        Vote547.no(var0);
                        shop(var0, true, var2);
                        return;
                     }

                     UUID var6 = Vote547.store.reserve(var3, var5.id, var5.cost);
                     if (var6 == null) {
                        Vote547.msg(var0, "&cDu hast nicht genügend goldene Votecoins!");
                        Vote547.no(var0);
                        shop(var0, true, var2);
                        return;
                     }

                     boolean var7;
                     try {
                        var7 = Boolean.TRUE
                           .equals(
                              Vote547.stat(
                                 "org.bukkit.Bukkit",
                                 "dispatchCommand",
                                 Vote547.stat("org.bukkit.Bukkit", "getConsoleSender"),
                                 var5.command.replace("%player%", Vote547.call(var0, "getName").toString()).replaceFirst("^/", "")
                              )
                           );
                     } catch (Exception var12) {
                        Vote547.log(var12);
                        Vote547.msg(var0, "&cDer Kauf konnte nicht vollständig geprüft werden. Bitte melde dich beim Team.");
                        Vote547.no(var0);
                        shop(var0, true, var2);
                        return;
                     }

                     Vote547.store.finish(var6, var7);
                     if (var7) {
                        Vote547.msg(var0, "&8► &aDu hast " + var5.name + " &afür " + cost(var5) + " &agekauft.");
                     } else {
                        Vote547.msg(var0, "&cDie Belohnung konnte nicht ausgegeben werden. Deine Coins wurden zurückgebucht.");
                        Vote547.no(var0);
                     }
                  } else {
                     Object var14 = nativeProduct(var5);
                     if (var14 == null || !commandsReady(var0, var14)) {
                        shop(var0, false, var2);
                        return;
                     }

                     Object var15 = Vote547.call(manager(), "purchase", var0, Vote547.user(var0), var14);
                     if (!var15.toString().equals("SUCCESS")) {
                        Vote547.msg(
                           var0,
                           var15.toString().equals("NOT_ENOUGH_POINTS")
                              ? "&cDu hast nicht genügend Votecoins!"
                              : "&cDieser Artikel kann gerade nicht gekauft werden."
                        );
                        Vote547.no(var0);
                     }
                  }

                  shop(var0, var5.gold, var2);
               }
            } finally {
               Vote547.busy.remove(var3);
            }
         }
      }
   }

   static int daySlot(YearMonth var0, int var1) {
      int var2 = var0.atDay(1).getDayOfWeek().getValue() - 1;
      int var3 = var2 + var1 - 1;
      return var3 / 7 * 9 + 1 + var3 % 7;
   }

   public static void calendar(Object var0, YearMonth var1) throws Exception {
      YearMonth var2 = YearMonth.now(ZoneId.of("Europe/Berlin"));
      if (!var1.isBefore(var2.minusMonths(24L)) && !var1.isAfter(var2.plusMonths(1L))) {
         VoteMenus547.Session var3 = create(
            var0, 6, "&e&lVOTE-FORTSCHRITT &8<&7" + var1.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.GERMAN)) + "&8>"
         );
         filler(var3, "GRAY", 0, 54);
         back(var3, var0, () -> main(var0));
         if (var1.isAfter(var2.minusMonths(24L))) {
            set(var3, 8, arrow(false, "&e◄ Vorheriger Monat"), () -> calendar(var0, var1.minusMonths(1L)));
         }

         if (var1.isBefore(var2.plusMonths(1L))) {
            set(var3, 17, arrow(true, "&eNächster Monat ►"), () -> calendar(var0, var1.plusMonths(1L)));
         }

         LocalDate var4 = LocalDate.now(ZoneId.of("Europe/Berlin"));
         LocalDate var5 = Vote547.store.started();

         for (int var6 = 1; var6 <= var1.lengthOfMonth(); var6++) {
            LocalDate var7 = var1.atDay(var6);
            Set var8 = Vote547.votes(var0, var7);
            boolean var9 = var7.isAfter(var4);
            boolean var10 = var7.isBefore(var5) && var8.size() < 2;
            String var11 = !var9 && !var10 ? (var8.size() == 2 ? "&a" : (var8.isEmpty() ? "&c" : "&6")) : "&7";
            String var12 = !var9 && !var10
               ? (var8.size() == 2 ? "LIME_CONCRETE" : (var8.isEmpty() ? "RED_CONCRETE" : "ORANGE_CONCRETE"))
               : "LIGHT_GRAY_STAINED_GLASS_PANE";
            ArrayList var13 = new ArrayList();
            if (var9) {
               var13.add("&7Dieser Tag liegt noch in der Zukunft.");
            } else if (var10) {
               var13.add("&7Für diesen Tag liegen keine vollständigen Daten vor.");
            } else {
               var13.add("&7Deine Votes: &b" + var8.size() + "&8/&b2");

               for (int var14 = 0; var14 < 2; var14++) {
                  var13.add((var8.contains(Vote547.service(var14)) ? "&a✔ " : "&c✖ ") + Vote547.siteName(var14));
               }
            }

            var13.add("");
            var13.add("&7Aktuelle Belohnung pro Vote:");
            var13.add(" &b2 Votecoins &8/ &b8 am 7. Vote-Tag");
            if (Vote547.bonus() > 0) {
               var13.add("&7Bonus für beide Seiten: &6" + Vote547.bonus() + " goldene Coins");
            }

            Object var15 = item(var12, var11 + var7.format(DateTimeFormatter.ofPattern("d. MMMM", Locale.GERMAN)), var13);
            Vote547.call(var15, "setAmount", var6);
            set(var3, daySlot(var1, var6), var15, var7.equals(var4) ? () -> main(var0) : null);
         }

         set(var3, 53, head(var0, "&bDeine Statistiken", statsLore(var0)), () -> statistics(var0));
         show(var0, var3);
      }
   }

   static boolean owns(Object var0, VoteMenus547.Session var1) throws Exception {
      return var1 != null && (Vote547.call(var0, "getHolder") == var1.holder || Objects.equals(var0, var1.inv));
   }

   public static void clickEvent(Object var0) {
      Vote547.safe(() -> {
         Object var1 = Vote547.call(var0, "getWhoClicked");
         VoteMenus547.Session var2 = Vote547.sessions.get(Vote547.id(var1));
         Object var3 = Vote547.call(Vote547.call(var0, "getView"), "getTopInventory");
         if (owns(var3, var2)) {
            Vote547.call(var0, "setCancelled", true);
            int var4 = ((Number)Vote547.call(var0, "getRawSlot")).intValue();
            String var5 = Vote547.call(var0, "getClick").toString();
            if (var4 >= 0 && var4 < var2.size && Set.of("LEFT", "RIGHT").contains(var5)) {
               VoteMenus547.Action var6 = var2.actions.get(var4);
               if (var6 != null) {
                  var2.actions.remove(var4);
                  Vote547.click(var1);

                  try {
                     var6.run();
                  } catch (Exception var8) {
                     Vote547.log(var8);
                     Vote547.msg(var1, "&cDie Aktion konnte nicht ausgeführt werden. Bitte versuche es erneut.");
                     Vote547.call(var1, "closeInventory");
                  }
               }
            }
         }
      });
   }

   public static void dragEvent(Object var0) {
      Vote547.safe(() -> {
         Object var1 = Vote547.call(var0, "getWhoClicked");
         if (owns(Vote547.call(Vote547.call(var0, "getView"), "getTopInventory"), Vote547.sessions.get(Vote547.id(var1)))) {
            Vote547.call(var0, "setCancelled", true);
         }
      });
   }

   public static void closeEvent(Object var0) {
      Vote547.safe(() -> {
         Object var1 = Vote547.call(var0, "getPlayer");
         VoteMenus547.Session var2 = Vote547.sessions.get(Vote547.id(var1));
         if (owns(Vote547.call(var0, "getInventory"), var2)) {
            Vote547.sessions.remove(Vote547.id(var1), var2);
         }
      });
   }

   interface Action {
      void run() throws Exception;
   }

   record Product(String id, String category, String name, String material, int cost, boolean gold, String command) {
   }

   record Session(Object inv, Object holder, Map<Integer, VoteMenus547.Action> actions, int size) {
   }
}
