package de.maxzwo.tpodcore;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public final class AuctionMigration157 {
   private AuctionMigration157() {
   }

   public static void start(Object var0) {
      try {
         Object var1 = GuiSkin490.invoke(var0.getClass().getMethod("getConfig"), var0, new Object[0]);
         Method var2 = var1.getClass().getMethod("getBoolean", String.class, boolean.class);
         if ((Boolean)GuiSkin490.invoke(var2, var1, new Object[]{"internal.migrations.1_0_158", false})) {
            return;
         }

         Method var3 = var1.getClass().getMethod("set", String.class, Object.class);
         GuiSkin490.invoke(var3, var1, new Object[]{"auction.menus.open-main.slot-info", null});
         LinkedHashMap var4 = new LinkedHashMap();
         var4.put("auction.sounds.click.sound", "UI_BUTTON_CLICK");
         var4.put("auction.sounds.click.volume", 0.1);
         var4.put("auction.sounds.click.pitch", 1.0);
         var4.put("auction.sounds.upgrade.sound", "BLOCK_NOTE_BLOCK_PLING");
         var4.put("auction.sounds.upgrade.volume", 0.55);
         var4.put("auction.sounds.upgrade.pitch", 1.75);
         var4.put("auction.menus.open-main.Title", "&6&l          Auktionen");
         putMain(var4);
         putSlotBuy(var4);
         putOwn(var4);
         putAll(var4);
         putHistory(var4);

         for (Entry var6 : var4.entrySet()) {
            GuiSkin490.invoke(var3, var1, new Object[]{var6.getKey(), var6.getValue()});
         }

         GuiSkin490.invoke(var3, var1, new Object[]{"internal.migrations.1_0_158", Boolean.TRUE});
         GuiSkin490.invoke(var0.getClass().getMethod("saveConfig"), var0, new Object[0]);
         log(var0, "[Auction158] Auction-Menues/Sounds/Navigation aktualisiert.");
      } catch (Throwable var7) {
         log(var0, "[Auction157] Config-Migration Fehler: " + root(var7));
      }
   }

   private static void putMain(Map<String, Object> var0) {
      String var1 = "auction.menus.open-main.items.";
      item(
         var0,
         var1 + "slot-info",
         "PLAYER_HEAD",
         22,
         "&eAuktions Anzahl Information",
         list(
            "&8► &fHier siehst du, wie sich deine",
            "  &e%total_slots% Auktions-Slots &fzusammensetzen.",
            "",
            "&8► &7&oAuktions-Slots durch..",
            "  &8• %rank_color%Rang: &7%rank_slots%",
            "  &8• &eMünzen: &7%coin_slots%",
            "  &8• &6Quest: &7%quest_slots%"
         )
      );
      var0.put(
         var1 + "slot-info.HeadValue",
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMzMyNzAwOWNkNDcxODg0MTE1MjAzODYwYzFkYWY2ZDgyNWMwODQ1ZjhhNTI4YzZlZjZiZDI0ZWI4NmI0YjM4YiJ9fX0="
      );
      item(
         var0,
         var1 + "all-auctions",
         "PLAYER_HEAD",
         2,
         "&6Alle Auktionen &8<&e%all_auctions% Auktionen&8>",
         list("&8► &fKlicke hier, um alle Auktionen", "  &fdes gesamten Servers", "  &fzu sehen.")
      );
      var0.put(
         var1 + "all-auctions.HeadValue",
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOGQ1ZTljNDY5ZDUzY2ZiYjE2ZjlmNmVmY2FhYzY5ZmI3YWZjYjdiODcxMzU5MzdhODIwOThkMzRhZDEwNjliYSJ9fX0="
      );
      item(
         var0,
         var1 + "own-auctions",
         "PLAYER_HEAD",
         4,
         "&aEigene Auktionen &8<&e%own_auctions% Auktionen&8>",
         list(
            "&8► &fKlicke hier, um deine Auktionen",
            "  &fzu sehen.",
            "",
            "&8[&b&lℹ&8] &7&oIn diesem Menü kannst du den",
            "  &7&oErtrag deiner Auktion abholen,",
            "  &7&osobald diese verkauft ist."
         )
      );
      var0.put(
         var1 + "own-auctions.HeadValue",
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvN2I0YzZhNWUxY2MzYTNjYjE5NmVkZmUzMTJmZTU1YTJjMDg2MGUyZGU4YTY4OTZlYTYwOWQ5YjQ5OGM3YzUwMiJ9fX0="
      );
      item(
         var0,
         var1 + "history",
         "PLAYER_HEAD",
         6,
         "&bAuktions Historie &8<&e%history_auctions% Auktionen&8>",
         list("&8► &fKlicke hier, um deine vergangenen", "  &fgekauften oder verkauften", "  &fAuktionen zu sehen.")
      );
      var0.put(
         var1 + "history.HeadValue",
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZTViZTIyYjVkNGE4NzVkNzdkZjNmNzcxMGZmNDU3OGVmMjc5MzlhOTY4NGNiZGIzZDMxZDk3M2YxNjY4NDkifX19"
      );
      item(
         var0,
         var1 + "create-info",
         "PLAYER_HEAD",
         21,
         "&aAuktion erstellen",
         list(
            "&8► &fDu kannst eine Auktion mit",
            "  &7&o'&e&o/auction create &e&o(Preis)&7'",
            "  &ferstellen.",
            "",
            "&8[&b&lℹ&8] &7&oDas Item, welches du anbieten",
            "    &7&omöchtest, muss dabei in deiner",
            "    &e&oHaupthand &7&oliegen."
         )
      );
      var0.put(
         var1 + "create-info.HeadValue",
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNWZmMzE0MzFkNjQ1ODdmZjZlZjk4YzA2NzU4MTA2ODFmOGMxM2JmOTZmNTFkOWNiMDdlZDc4NTJiMmZmZDEifX19"
      );
      item(
         var0,
         var1 + "buy-slot",
         "BEACON",
         23,
         "&bWeiteren Auktions-Slot kaufen",
         list(
            "&8► &fKlicke hier, um einen weiteren",
            "  &bAuktions-Slot &fzu kaufen.",
            "",
            "&8► &fDu kannst dann insgesamt",
            "  &b%next_total_slots% Auktionen &ferstellen.",
            "",
            "&8• &fPreis: &e&o%slot_price% ⛂"
         )
      );
   }

   private static void putSlotBuy(Map<String, Object> var0) {
      var0.put("auction.menus.open-slot-purchase.Title", "&8 Weiteren Auktions-Slot kaufen?");
      item(var0, "auction.menus.open-slot-purchase.items.cancel", "RED_DYE", 0, "&cKauf abbrechen", list());
      item(var0, "auction.menus.open-slot-purchase.items.info", "BEACON", 2, "&bEin weiterer Auktions-Slot", list());
      item(var0, "auction.menus.open-slot-purchase.items.buy", "LIME_DYE", 4, "&aAuktions-Slot kaufen", list("&8► &fPreis: &e&o%slot_price% ⛂"));
      var0.put("auction.menus.buy-slot.success-title", "&a✔");
      var0.put("auction.menus.buy-slot.success-subtitle", "&7&oWeiteren Auktions-Slot gekauft");
   }

   private static void putOwn(Map<String, Object> var0) {
      String var1 = "auction.menus.open-own.items.";
      var0.put("auction.menus.open-own.Title", "&6Auktionen &8| Eigene Auktionen");
      item(var0, var1 + "back", "SPRUCE_DOOR", 0, "&cZurück zur Übersicht", list());
      item(
         var0,
         var1 + "active",
         "BEACON",
         2,
         "&bAktive Auktionen &8[&e%count%&8]",
         list("&8► &fHier sind alle deine Auktionen,", " &fdie im Moment noch laufen.")
      );
      item(
         var0,
         var1 + "expired",
         "GRAY_TERRACOTTA",
         3,
         "&eVerfallene Auktionen &8[&e%count%&8]",
         list("&8► &fHier sind alle deine Auktionen,", " &fdie abgelaufen sind.")
      );
      item(
         var0,
         var1 + "sold",
         "GRAY_TERRACOTTA",
         5,
         "&aVerkaufte Auktionen &8[&e%count%&8]",
         list("&8► &fHier sind alle deine Auktionen,", " &fdie gekauft wurden.")
      );
      item(
         var0,
         var1 + "deleted",
         "GRAY_TERRACOTTA",
         6,
         "&cGelöschte Auktionen &8[&c%count%&8]",
         list("&8► &fHier sind alle deine Auktionen,", " &fdie von Teamlern gelöscht wurden.")
      );
      var0.put(var1 + "selected-line", "&8• &b&oIm Moment ausgewählt!");
      var0.put(var1 + "click-line-1", "&8► &7&oKlicke, um die Items dieser");
      var0.put(var1 + "click-line-2", "  &7&oKategorie aufzulisten.");
   }

   private static void putAll(Map<String, Object> var0) {
      String var1 = "auction.menus.open-all.items.";
      var0.put("auction.menus.open-all.Title", "&6Auktionen &8| Alle Auktionen");
      item(var0, var1 + "back", "SPRUCE_DOOR", 0, "&cZurück zur Übersicht", list());
      category(
         var0,
         var1,
         "unsorted",
         "CLAY",
         1,
         "&8Unsortiert &8<&e%count% Auktionen&8>",
         list("&8► &fIn dieser Kategorie sind", "  &falle Items, die keine eigenen", "  &fKategorie besitzen.")
      );
      category(
         var0,
         var1,
         "blocks",
         "SAND",
         2,
         "&eBlöcke &8<&e%count% Auktionen&8>",
         list("&8► &fIn dieser Kategorie sind", "  &falle Items, die ein", "  &fBlock sind.")
      );
      category(var0, var1, "food", "APPLE", 3, "&cEssen &8<&e%count% Auktionen&8>", list("&8► &fIn dieser Kategorie sind", "  &falle Items, die essbar sind."));
      category(
         var0,
         var1,
         "equipment",
         "GOLDEN_CHESTPLATE",
         4,
         "&eAusrüstung &8<&e%count% Auktionen&8>",
         list("&8► &fIn dieser Kategorie sind", "  &falle Items, die ein Werkzeug", "  &foder eine Rüstung sind.")
      );
      category(var0, var1, "books", "BOOK", 5, "&5Bücher &8<&e%count% Auktionen&8>", list("&8► &fIn dieser Kategorie sind", "  &fnur verzauberte Bücher."));
      category(
         var0,
         var1,
         "jobs",
         "JIGSAW",
         6,
         "&cJob Items &8<&e%count% Auktionen&8>",
         list("&8► &fIn dieser Kategorie sind", "  &falle Items, die ein", "  &fJob Item sind.")
      );
      category(var0, var1, "special", "BEACON", 7, "&5Spezialitems &8<&e%count% Auktionen&8>", list("&8► &fIn dieser Kategorie sind", "  &fnur Spezialitems."));
      category(var0, var1, "furniture", "BOOKSHELF", 8, "#5645BCMöbel &8<&e%count% Auktionen&8>", list("&8► &fIn dieser Kategorie sind", "  &fnur Möbel."));
      var0.put(var1 + "selected-line", "&8• &b&oIm Moment ausgewählt!");
      var0.put(var1 + "click-line-1", "&8► &7&oKlicke, um die Items dieser");
      var0.put(var1 + "click-line-2", "  &7&oKategorie aufzulisten.");
      item(var0, var1 + "search", "OAK_SIGN", 48, "&eNach Auktionen durchsuchen", list());
      item(var0, var1 + "sort", "ANVIL", 50, "&eSortiere Auktionen nach..", list());
      item(var0, var1 + "previous", "ARROW", 45, "&eZurück zur %page%. Seite", list());
      item(var0, var1 + "next", "ARROW", 53, "&eZur %page%. Seite", list());
   }

   private static void putHistory(Map<String, Object> var0) {
      var0.put("auction.menus.open-history.Title", "&6Auktionen &8| Historie &8<&6%history_auctions%&8/27&8>");
      var0.put("auction.menus.open-history.rows", 5);
      var0.put("auction.menus.open-history.max-entries", 27);
      item(var0, "auction.menus.open-history.items.back", "SPRUCE_DOOR", 0, "&cZurück zur Übersicht", list());
      item(
         var0,
         "auction.menus.open-history.items.info",
         "PLAYER_HEAD",
         4,
         "&eAuktionshistorie",
         list(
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
         )
      );
      var0.put(
         "auction.menus.open-history.items.info.HeadValue",
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYmFkYzA0OGE3Y2U3OGY3ZGFkNzJhMDdkYTI3ZDg1YzA5MTY4ODFlNTUyMmVlZWQxZTNkYWYyMTdhMzhjMWEifX19"
      );
      item(var0, "auction.menus.open-history.items.empty", "BARRIER", 31, "&cKeine Auktion gefunden...", list());
   }

   private static void item(Map<String, Object> var0, String var1, String var2, int var3, String var4, List<String> var5) {
      var0.put(var1 + ".Item", var2);
      var0.put(var1 + ".Slot", var3);
      var0.put(var1 + ".Clickable", !var1.endsWith("slot-info") && !var1.endsWith("create-info") && !var1.endsWith(".info"));
      var0.put(var1 + ".Title", var4);
      var0.put(var1 + ".Lore", var5);
   }

   private static void category(Map<String, Object> var0, String var1, String var2, String var3, int var4, String var5, List<String> var6) {
      var0.put(var1 + var2 + ".Item", var3);
      var0.put(var1 + var2 + ".Slot", var4);
      var0.put(var1 + var2 + ".Title", var5);
      var0.put(var1 + var2 + ".Description", var6);
   }

   private static List<String> list(String... var0) {
      return Arrays.asList(var0);
   }

   private static String root(Throwable var0) {
      while (var0.getCause() != null) {
         var0 = var0.getCause();
      }

      return var0.getClass().getSimpleName() + ": " + var0.getMessage();
   }

   private static void log(Object var0, String var1) {
      try {
         Object var2 = GuiSkin490.invoke(var0.getClass().getMethod("getLogger"), var0, new Object[0]);
         GuiSkin490.invoke(var2.getClass().getMethod("info", String.class), var2, new Object[]{var1});
      } catch (Throwable var3) {
      }
   }
}
