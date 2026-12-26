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

public final class VoteMenus548 {
   static Object item(String var0, String var1, List<String> var2) throws Exception {
      return Vote548.core("Ui501", "item", var0.toUpperCase(Locale.ROOT), var1, var2);
   }

   static Object arrow(boolean var0, String var1) throws Exception {
      Object var2 = item("PAPER", var1, List.of());
      Object var3 = Vote548.call(var2, "getItemMeta");
      Object var4 = Vote548.stat("org.bukkit.NamespacedKey", "fromString", "minecraft:tpod/gui/arrow_" + (var0 ? "right" : "left"));
      Vote548.call(var3, "setItemModel", var4);
      Vote548.call(var2, "setItemMeta", var3);
      return var2;
   }

   static Object glass(String var0) throws Exception {
      Object var1 = item(var0 + "_STAINED_GLASS_PANE", " ", List.of());

      try {
         Object var2 = Vote548.call(var1, "getItemMeta");
         Vote548.call(var2, "setHideTooltip", true);
         Vote548.call(var1, "setItemMeta", var2);
      } catch (NoSuchMethodException var3) {
      }

      return var1;
   }

   static Object head(Object var0, String var1, List<String> var2) throws Exception {
      Object var3 = item("PLAYER_HEAD", var1, var2);
      Object var4 = Vote548.call(var3, "getItemMeta");
      Vote548.call(var4, "setOwningPlayer", var0);
      Vote548.call(var3, "setItemMeta", var4);
      return var3;
   }

   static Object icon(boolean var0, String var1, List<String> var2) throws Exception {
      return Vote548.core("GuiSkin490", "icon", item(var0 ? "GREEN_DYE" : "RED_DYE", var1, var2), "Signals536", var0 ? 4 : 0);
   }

   static VoteMenus548.Session create(Object var0, int var1, String var2) throws Exception {
      Object[] var3 = new Object[]{null};
      Object var4 = Vote548.proxy("org.bukkit.inventory.InventoryHolder", (var1x, var2x, var3x) -> var2x.getName().equals("getInventory") ? var3[0] : null);
      if (var1 == 0) {
         Enum var5 = Enum.valueOf((Class<Enum>)Vote548.cls("org.bukkit.event.inventory.InventoryType"), "HOPPER");
         var3[0] = Vote548.stat("org.bukkit.Bukkit", "createInventory", var4, var5, Vote548.component(var2));
      } else {
         var3[0] = Vote548.stat("org.bukkit.Bukkit", "createInventory", var4, var1 * 9, Vote548.component(var2));
      }

      return new VoteMenus548.Session(var3[0], var4, new HashMap<>(), var1 == 0 ? 5 : var1 * 9);
   }

   static void set(VoteMenus548.Session var0, int var1, Object var2, VoteMenus548.Action var3) throws Exception {
      Vote548.call(var0.inv, "setItem", var1, var2);
      if (var3 != null) {
         var0.actions.put(var1, var3);
      }
   }

   static void filler(VoteMenus548.Session var0, String var1, int var2, int var3) throws Exception {
      Object var4 = glass(var1);

      for (int var5 = var2; var5 < var3; var5++) {
         set(var0, var5, var4, null);
      }
   }

   static void show(Object var0, VoteMenus548.Session var1) throws Exception {
      Vote548.sessions.put(Vote548.id(var0), var1);

      try {
         Vote548.call(var0, "openInventory", var1.inv);
      } catch (Exception var3) {
         Vote548.sessions.remove(Vote548.id(var0), var1);
         throw var3;
      }
   }

   static void back(VoteMenus548.Session var0, Object var1, VoteMenus548.Action var2) throws Exception {
      set(var0, 0, item("SPRUCE_DOOR", "&cZurück zur Übersicht", List.of()), var2);
   }

   static List<String> statsLore(Object var0) throws Exception {
      int var1 = Vote548.normalMaximum();
      return new ArrayList<>(
         List.of(
            "&8► &fDeine Coins:",
            " &8• &bVotecoins: " + Vote548.points(var0) + (var1 > 0 ? " &8<&7max: &b" + var1 + "&8>" : ""),
            " &8• &6Goldene Votecoins: " + Vote548.store.gold(Vote548.id(var0)) + " &8<&7max: &6" + Vote548.cap() + "&8>",
            "",
            "&8► &fDu hast bereits &e" + Vote548.store.total(Vote548.id(var0), "all") + "× &ffür",
            "  &funser Netzwerk gevotet!",
            "    &eVielen Dank! ◕‿◕"
         )
      );
   }

   public static void main(Object var0) throws Exception {
      VoteMenus548.Session var1 = create(var0, 3, "          &b&lVOTE-SYSTEM");
      filler(var1, "GRAY", 0, 27);
      filler(var1, "LIGHT_BLUE", 9, 18);
      set(
         var1,
         2,
         item(
            "POWERED_RAIL",
            "&eVote-Fortschritt",
            List.of(
               "&8► &fVerschaffe dir einen Überblick",
               "  &füber die &eVote-Belohnungen&f.",
               "",
               "&8► &fJe nachdem, wie oft du &bvotest&f,",
               "  &ferhältst du an besonderen",
               "  &fVote-Tagen extra &eBelohnungen&f.",
               "",
               "&7&oPausentage setzen nichts zurück."
            )
         ),
         () -> calendar(var0, YearMonth.now(ZoneId.of("Europe/Berlin")))
      );
      set(var1, 4, head(var0, "&bDeine Statistiken", statsLore(var0)), () -> statistics(var0));
      set(
         var1,
         6,
         item(
            "GOLD_BLOCK",
            "&5Vote-Shop",
            List.of("&8► &fTausche hier deine &bVotecoins", "  &foder &6goldenen Votecoins &ffür", "  &fspezielle Belohnungen ein.")
         ),
         () -> overview(var0)
      );

      for (int var2 = 0; var2 < 2; var2++) {
         int var3 = var2;
         boolean var4 = Vote548.canVote(var0, var2);
         ArrayList var5 = new ArrayList<>(
            List.of(
               var4 ? "&8► &bHeute noch nicht gevotet." : "&8► &aDu hast bereits gevotet.",
               "",
               "&8• &7&oKlicke, um den Votelink im",
               "  &7&oChat anzeigen zu lassen."
            )
         );
         if (!var4) {
            var5.add("&7Erneut möglich in: &e" + duration(Vote548.nextVote(var0, var2)));
         }

         set(var1, 21 + var2 * 2, item("PAPER", "&b" + Vote548.siteName(var2), var5), () -> Vote548.link(var0, var3));
      }

      set(
         var1,
         22,
         item(
            "CHEST",
            "&eDeine Vote-Belohnungen",
            List.of(
               "&8► &fHeute: &b" + Vote548.rewardToday(var0) + " Votecoins pro Vote",
               "&8► &fJeder 7. Vote-Tag: &b8 pro Vote",
               "",
               "&7&oKlicke für weitere Informationen."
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
      VoteMenus548.Session var1 = create(var0, 3, "        &bDeine Vote-Statistiken");
      filler(var1, "LIGHT_BLUE", 9, 18);
      back(var1, var0, () -> main(var0));
      set(var1, 4, head(var0, "&bDeine Statistiken", statsLore(var0)), null);
      set(
         var1,
         20,
         item(
            "CLOCK",
            "&eDeine Votes",
            List.of(
               "&7Heute: &e" + Vote548.store.total(Vote548.id(var0), "day"),
               "&7Diese Woche: &e" + Vote548.store.total(Vote548.id(var0), "week"),
               "&7Diesen Monat: &e" + Vote548.store.total(Vote548.id(var0), "month"),
               "&7Insgesamt: &e" + Vote548.store.total(Vote548.id(var0), "all")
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
      VoteMenus548.Session var1 = create(var0, 3, "          &eVote-Belohnungen");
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
      List var2 = Vote548.bonus() > 0
         ? List.of(
            "&7Wenn du am selben Tag auf beiden",
            "&7Vote-Seiten votest, erhältst du",
            "&6" + Vote548.bonus() + " goldene Votecoins&7.",
            "",
            "&7Maximaler Kontostand: &6" + Vote548.cap()
         )
         : List.of("&7Goldene Votecoins sind besondere", "&7Coins für den goldenen Vote-Shop.", "", "&7Aktuell ist kein täglicher Bonus aktiv.");
      set(var1, 5, item("GOLD_INGOT", "&6Goldene Votecoins", var2), () -> shop(var0, true, 0));
      show(var0, var1);
   }

   public static void overview(Object var0) throws Exception {
      VoteMenus548.Session var1 = create(var0, 2, "    &d&lVOTE-SHOPS ÜBERSICHT");
      back(var1, var0, () -> main(var0));
      filler(var1, "GRAY", 1, 9);
      filler(var1, "PURPLE", 9, 18);
      set(
         var1,
         3,
         item(
            "NETHER_STAR",
            "&bVotecoins-Shop",
            List.of(
               "&8► &fIn diesem Shop kannst du",
               "  &fdeine &bVotecoins &fin Items",
               "  &fumwandeln.",
               "",
               "&8► &fWährung: &bVotecoins",
               "  &7&o(Du hast " + Vote548.points(var0) + " Votecoins)",
               "",
               "&7&oKlicke, um die Items dieses",
               "&7&oShops zu sehen."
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
               "&8► &fIn diesem Shop kannst du",
               "  &fdeine &6goldenen Votecoins",
               "  &fin Items umwandeln.",
               "",
               "&8► &fWährung: &6goldene Votecoins",
               "  &7&o(Du hast " + Vote548.store.gold(Vote548.id(var0)) + " goldene Votecoins)",
               "",
               "&7&oKlicke, um die Items dieses",
               "&7&oShops zu sehen."
            )
         ),
         () -> shop(var0, true, 0)
      );
      show(var0, var1);
   }

   static List<VoteMenus548.Product> products(Object var0, boolean var1) throws Exception {
      ArrayList var2 = new ArrayList();
      String var3 = var1 ? "golden-shop.items" : "normal-shop.items";
      Object var4 = Vote548.call(Vote548.config, "getConfigurationSection", var3);
      if (var4 == null) {
         return var2;
      }

      for (Object var6 : (Set)Vote548.call(var4, "getKeys", false)) {
         String var7 = var3 + "." + var6 + ".";
         if (Boolean.TRUE.equals(Vote548.cfg(var7 + "enabled", false))) {
            int var8 = Vote548.number(var7 + "cost", 0, 1000000);
            String var9 = Vote548.cfg(var7 + "command", "").toString().strip();
            if (var8 > 0 && !var9.isEmpty()) {
               var2.add(
                  new VoteMenus548.Product(
                     var6.toString(), "", Vote548.cfg(var7 + "name", var6).toString(), Vote548.cfg(var7 + "material", "CHEST").toString(), var8, var1, var9
                  )
               );
            }
         }
      }

      return var2;
   }

   static String cost(VoteMenus548.Product var0) {
      return (var0.gold ? "&6" : "&b") + var0.cost + (var0.gold ? " goldene Votecoins" : " Votecoins");
   }

   public static void shop(Object var0, boolean var1, int var2) throws Exception {
      List var3 = products(var0, var1);
      int var4 = Math.max(1, (var3.size() + 6) / 7);
      int var5 = Math.max(0, Math.min(var2, var4 - 1));
      String var6 = (var1 ? "&6Goldene Votecoins Shop" : "&bVotecoins Shop")
         + " &8<&7"
         + (var1 ? Vote548.store.gold(Vote548.id(var0)) : Vote548.points(var0))
         + "&8>";
      VoteMenus548.Session var7 = create(var0, 3, var6);
      back(var7, var0, () -> overview(var0));
      filler(var7, var1 ? "ORANGE" : "LIGHT_BLUE", 9, 18);
      set(var7, 3, item("NETHER_STAR", "&bVotecoins-Shop", List.of("&7Deine Votecoins: &b" + Vote548.points(var0))), () -> shop(var0, false, 0));
      set(
         var7,
         5,
         item("GOLD_INGOT", "&6Goldene Votecoins-Shop", List.of("&7Deine goldenen Votecoins: &6" + Vote548.store.gold(Vote548.id(var0)))),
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
         VoteMenus548.Product var11 = (VoteMenus548.Product)var3.get(var5 * 7 + var10);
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

   static boolean commandExists(String var0) throws Exception {
      String var1 = var0.strip().replaceFirst("^/", "").split("\\s+", 2)[0];
      return !var1.isEmpty() && Vote548.call(Vote548.call(Vote548.stat("org.bukkit.Bukkit", "getServer"), "getCommandMap"), "getCommand", var1) != null;
   }

   static void confirm(Object var0, VoteMenus548.Product var1, int var2) throws Exception {
      if (var1.gold && Vote548.store.gold(Vote548.id(var0)) < var1.cost || !var1.gold && Vote548.points(var0) < var1.cost) {
         Vote548.msg(var0, "&cDu hast nicht genügend " + (var1.gold ? "goldene Votecoins" : "Votecoins") + "!");
         Vote548.no(var0);
      } else {
         VoteMenus548.Session var3 = create(var0, 0, "       &6Kauf bestätigen?");
         filler(var3, "PURPLE", 0, 5);
         set(var3, 0, icon(false, "&cAbbrechen", List.of()), () -> {
            Vote548.no(var0);
            shop(var0, var1.gold, var2);
         });
         set(var3, 2, item(var1.material, var1.name, List.of("&7Preis: " + cost(var1))), null);
         set(var3, 4, icon(true, "&aKaufen", List.of("&8► &fKlicke, um den Kauf zu bestätigen.")), () -> purchase(var0, var1, var2));
         show(var0, var3);
      }
   }

   static void purchase(Object var0, VoteMenus548.Product var1, int var2) throws Exception {
      if (!Vote548.ready(var0)) {
         Vote548.call(var0, "closeInventory");
      } else {
         UUID var3 = Vote548.id(var0);
         if (Vote548.busy.add(var3)) {
            try {
               List var4 = products(var0, var1.gold);
               VoteMenus548.Product var5 = var4.stream()
                  .filter(var1x -> var1x.id.equals(var1.id) && var1x.category.equals(var1.category))
                  .findFirst()
                  .orElse(null);
               if (var5 == null) {
                  Vote548.msg(var0, "&cDieser Artikel ist gerade nicht verfügbar.");
                  Vote548.no(var0);
                  shop(var0, var1.gold, var2);
               } else if (var5.cost != var1.cost || !var5.command.equals(var1.command)) {
                  Vote548.msg(var0, "&eDas Angebot hat sich geändert. Bitte bestätige den Kauf erneut.");
                  confirm(var0, var5, var2);
               } else if (!commandExists(var5.command)) {
                  Vote548.msg(var0, "&cDiese Belohnung ist gerade nicht verfügbar.");
                  Vote548.no(var0);
                  shop(var0, var5.gold, var2);
               } else {
                  UUID var6 = Vote548.store.reserveCore(var3, var5.id, var5.cost, var5.gold);
                  if (var6 == null) {
                     Vote548.msg(var0, "&cDu hast nicht genügend " + (var5.gold ? "goldene Votecoins" : "Votecoins") + "!");
                     Vote548.no(var0);
                     shop(var0, var5.gold, var2);
                  } else {
                     boolean var7;
                     try {
                        var7 = Boolean.TRUE
                           .equals(
                              Vote548.stat(
                                 "org.bukkit.Bukkit",
                                 "dispatchCommand",
                                 Vote548.stat("org.bukkit.Bukkit", "getConsoleSender"),
                                 var5.command.replace("%player%", Vote548.call(var0, "getName").toString()).replaceFirst("^/", "")
                              )
                           );
                     } catch (Exception var12) {
                        Vote548.log(var12);
                        Vote548.msg(var0, "&cDer Kauf konnte nicht vollständig geprüft werden. Bitte melde dich beim Team.");
                        Vote548.no(var0);
                        shop(var0, var5.gold, var2);
                        return;
                     }

                     Vote548.store.finishCore(var6, var7);
                     if (var7) {
                        Vote548.msg(var0, "&8► &aDu hast " + var5.name + " &afür " + cost(var5) + " &agekauft.");
                     } else {
                        Vote548.msg(var0, "&cDie Belohnung konnte nicht ausgegeben werden. Deine Coins wurden zurückgebucht.");
                        Vote548.no(var0);
                     }

                     shop(var0, var5.gold, var2);
                  }
               }
            } finally {
               Vote548.busy.remove(var3);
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
         VoteMenus548.Session var3 = create(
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
         LocalDate var5 = Vote548.store.started();

         for (int var6 = 1; var6 <= var1.lengthOfMonth(); var6++) {
            LocalDate var7 = var1.atDay(var6);
            Set var8 = Vote548.votes(var0, var7);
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
                  var13.add((var8.contains(Vote548.service(var14)) ? "&a✔ " : "&c✖ ") + Vote548.siteName(var14));
               }
            }

            var13.add("");
            var13.add("&7Aktuelle Belohnung pro Vote:");
            var13.add(" &b2 Votecoins &8/ &b8 am 7. Vote-Tag");
            if (Vote548.bonus() > 0) {
               var13.add("&7Bonus für beide Seiten: &6" + Vote548.bonus() + " goldene Coins");
            }

            Object var15 = item(var12, var11 + var7.format(DateTimeFormatter.ofPattern("d. MMMM", Locale.GERMAN)), var13);
            Vote548.call(var15, "setAmount", var6);
            set(var3, daySlot(var1, var6), var15, var7.equals(var4) ? () -> main(var0) : null);
         }

         set(var3, 53, head(var0, "&bDeine Statistiken", statsLore(var0)), () -> statistics(var0));
         show(var0, var3);
      }
   }

   static boolean owns(Object var0, VoteMenus548.Session var1) throws Exception {
      return var1 != null && (Vote548.call(var0, "getHolder") == var1.holder || Objects.equals(var0, var1.inv));
   }

   public static void clickEvent(Object var0) {
      Vote548.safe(() -> {
         Object var1 = Vote548.call(var0, "getWhoClicked");
         VoteMenus548.Session var2 = Vote548.sessions.get(Vote548.id(var1));
         Object var3 = Vote548.call(Vote548.call(var0, "getView"), "getTopInventory");
         if (owns(var3, var2)) {
            Vote548.call(var0, "setCancelled", true);
            int var4 = ((Number)Vote548.call(var0, "getRawSlot")).intValue();
            String var5 = Vote548.call(var0, "getClick").toString();
            if (var4 >= 0 && var4 < var2.size && Set.of("LEFT", "RIGHT").contains(var5)) {
               VoteMenus548.Action var6 = var2.actions.remove(var4);
               if (var6 != null) {
                  Vote548.safe(() -> Vote548.click(var1));
                  Vote548.later(() -> Vote548.safe(() -> {
                     if (Vote548.sessions.get(Vote548.id(var1)) == var2) {
                        try {
                           var6.run();
                        } catch (Exception var4x) {
                           Vote548.log(var4x);
                           Vote548.msg(var1, "&cDie Aktion konnte nicht ausgeführt werden. Bitte versuche es erneut.");
                           Vote548.call(var1, "closeInventory");
                        }
                     }
                  }));
               }
            }
         }
      });
   }

   public static void dragEvent(Object var0) {
      Vote548.safe(() -> {
         Object var1 = Vote548.call(var0, "getWhoClicked");
         if (owns(Vote548.call(Vote548.call(var0, "getView"), "getTopInventory"), Vote548.sessions.get(Vote548.id(var1)))) {
            Vote548.call(var0, "setCancelled", true);
         }
      });
   }

   public static void closeEvent(Object var0) {
      Vote548.safe(() -> {
         Object var1 = Vote548.call(var0, "getPlayer");
         VoteMenus548.Session var2 = Vote548.sessions.get(Vote548.id(var1));
         if (owns(Vote548.call(var0, "getInventory"), var2)) {
            Vote548.sessions.remove(Vote548.id(var1), var2);
         }
      });
   }

   interface Action {
      void run() throws Exception;
   }

   record Product(String id, String category, String name, String material, int cost, boolean gold, String command) {
   }

   record Session(Object inv, Object holder, Map<Integer, VoteMenus548.Action> actions, int size) {
   }
}
