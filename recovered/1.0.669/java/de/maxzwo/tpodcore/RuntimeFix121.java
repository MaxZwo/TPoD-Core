package de.maxzwo.tpodcore;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;

public final class RuntimeFix121 {
   private static volatile Object auctionModule;
   private static final List<Object> KEEP = new ArrayList<>();
   private static final Map<String, Integer> PURCHASE_BEFORE = new HashMap<>();
   private static final Map<String, String> PURCHASE_MENU_BEFORE = new HashMap<>();
   private static final Set<String> PURCHASE_HANDLED = new HashSet<>();

   private RuntimeFix121() {
   }

   public static void start(Object var0) {
      try {
         migrateConfig(var0);
         registerInventoryOpen(var0);
         registerInventoryProtection(var0);
         registerReloadHook(var0);
         log(var0, "info", "[Fix136] AH-Kauf, Rangfarben und Historie aktiv.");
      } catch (Throwable var2) {
         log(var0, "warning", "[Fix136] Fehler: " + var2.getClass().getSimpleName() + ": " + var2.getMessage());
      }
   }

   private static void migrateConfig(Object var0) throws Exception {
      Object var1 = invoke(var0, "getConfig");
      if (var1 != null) {
         boolean var2 = !bool(var1, "internal.migrations.1_0_134", false);
         if (var2) {
            List var3 = stringList(var1, "befehle-regeln.automessages.messages");
            ArrayList var4 = new ArrayList();
            boolean var5 = false;

            for (String var7 : var3) {
               if (var7 == null) {
                  var4.add(null);
               } else {
                  String var8 = var7.replace("\\n", "\n");
                  if (!var8.contains("/wiki") && !var8.contains("Wiki")) {
                     String[] var9 = var8.split("\n", -1);
                     StringBuilder var10 = new StringBuilder(var9.length == 0 ? "" : var9[0].stripLeading());

                     for (int var11 = 1; var11 < var9.length; var11++) {
                        var10.append("\n      ").append(var9[var11].stripLeading());
                     }

                     var8 = var10.toString();
                  } else {
                     var8 = "&8<&b✎&8> &fDu weißt nicht weiter oder brauchst &bInfos\n      &füber's Netzwerk? Schau bei unserer\n      &bWiki &fvorbei &8► &b/wiki";
                     var5 = true;
                  }

                  var4.add(var8.replace("\n", "\\n"));
               }
            }

            if (!var5) {
               var4.add(
                  0, "&8<&b✎&8> &fDu weißt nicht weiter oder brauchst &bInfos\\n      &füber's Netzwerk? Schau bei unserer\\n      &bWiki &fvorbei &8► &b/wiki"
               );
            }

            set(var1, "befehle-regeln.automessages.messages", var4);
            ArrayList var14 = stringList(var1, "commands.bug.lines");
            if (var14.isEmpty()) {
               var14 = new ArrayList<>(
                  Arrays.asList(
                     "&c&lBUG MELDEN",
                     "&7Du hast einen Bug gefunden?",
                     "   &7Erstelle dafür ein &eSupport-Ticket &7auf unserem",
                     "                     &9Discord&7.",
                     " &cSchwerwiegende Bugs bitte nicht öffentlich teilen,",
                     "              &csondern privat melden.",
                     "      &aVielen Dank für deine Hilfe! ^-^",
                     "        &9https://discord.gg/GSz9UwSCjU"
                  )
               );
            } else {
               var14 = new ArrayList(var14);

               for (int var16 = 0; var16 < var14.size(); var16++) {
                  String var18 = (String)var14.get(var16);
                  if (var18 != null && var18.toLowerCase(Locale.ROOT).contains("discord.gg/")) {
                     var14.set(var16, "        " + var18.stripLeading());
                  }
               }
            }

            set(var1, "commands.bug.lines", var14);
            setIfMissing(var1, "auction.menus.open-main.slot-info.quest-slots", 0);
            setIfMissing(var1, "auction.menus.open-main.items.slot-info.Item", "PLAYER_HEAD");
            setIfMissing(var1, "auction.menus.open-main.items.slot-info.Slot", 22);
            setIfMissing(var1, "auction.menus.open-main.items.slot-info.Clickable", false);
            setIfMissing(var1, "auction.menus.open-main.items.slot-info.Title", "&eAuktions Anzahl Information");
            setIfMissing(
               var1,
               "auction.menus.open-main.items.slot-info.Lore",
               Arrays.asList(
                  "&8► &fHier siehst du, wie sich deine",
                  "   &e%total_slots% Auktions-Slots &fzusammensetzen.",
                  "",
                  "&8► &7&oAuktions-Slots durch...",
                  "   &8• %rank_color%Rang: &7%rank_slots%",
                  "   &8• &eMünzen: &7%coin_slots%",
                  "   &8• &6Quest: &7%quest_slots%"
               )
            );
            setIfMissing(var1, "auction.menus.open-main.slot-info.title", "&eAuktions Anzahl Information");
            setIfMissing(
               var1,
               "auction.menus.open-main.slot-info.lore",
               Arrays.asList(
                  "&8► &fHier siehst du, wie sich deine",
                  "   &e%total_slots% Auktions-Slots &fzusammensetzen.",
                  "",
                  "&8► &7&oAuktions-Slots durch...",
                  "   &8• %rank_color%Rang: &7%rank_slots%",
                  "   &8• &eMünzen: &7%coin_slots%",
                  "   &8• &6Quest: &7%quest_slots%"
               )
            );
            setIfMissing(var1, "auction.menus.open-main.items.buy-slot.Item", "BEACON");
            setIfMissing(var1, "auction.menus.open-main.items.buy-slot.Slot", 23);
            setIfMissing(var1, "auction.menus.open-main.items.buy-slot.Clickable", true);
            setIfMissing(var1, "auction.menus.open-main.items.buy-slot.Title", "&bWeiteren Auktions-Slot kaufen");
            set(
               var1,
               "auction.menus.open-main.items.buy-slot.Lore",
               Arrays.asList(
                  "&8► &fKlicke hier, um einen weiteren",
                  "  &bAuktions-Slot &fzu kaufen.",
                  "",
                  "&8► &fDanach kannst du insgesamt",
                  "  &b%next_total_slots% Auktionen &ferstellen.",
                  "",
                  "&8• &fPreis: &e&o%slot_price% ⛂"
               )
            );
            setIfMissing(var1, "auction.menus.open-slot-purchase.items.buy.Item", "LIME_CONCRETE");
            setIfMissing(var1, "auction.menus.open-slot-purchase.items.buy.Slot", 6);
            setIfMissing(var1, "auction.menus.open-slot-purchase.items.buy.Clickable", true);
            setIfMissing(var1, "auction.menus.open-slot-purchase.items.buy.Title", "&aAuktions-Slot kaufen");
            set(
               var1,
               "auction.menus.open-slot-purchase.items.buy.Lore",
               Arrays.asList("&8► &fKlicke hier, um den Slot zu kaufen.", "", "&8• &fNeue Gesamtzahl: &b%next_total_slots%", "&8• &fPreis: &e&o%slot_price% ⛂")
            );
            set(var1, "auction.menus.open-main.text-01", "&6&l          Auktionen");
            set(var1, "auction.menus.open-main.items.all-auctions.Item", "PLAYER_HEAD");
            set(var1, "auction.menus.open-main.items.all-auctions.Slot", 2);
            set(var1, "auction.menus.open-main.items.all-auctions.Clickable", true);
            set(var1, "auction.menus.open-main.items.all-auctions.Title", "&6Alle Auktionen &8<&e%all_auctions% Auktionen&8>");
            set(
               var1,
               "auction.menus.open-main.items.all-auctions.Lore",
               Arrays.asList("&8► &fKlicke hier, um alle Auktionen", "  &fdes gesamten Servers", "  &fzu sehen.")
            );
            set(var1, "auction.menus.open-main.items.own-auctions.Item", "PLAYER_HEAD");
            set(var1, "auction.menus.open-main.items.own-auctions.Slot", 4);
            set(var1, "auction.menus.open-main.items.own-auctions.Clickable", true);
            set(var1, "auction.menus.open-main.items.own-auctions.Title", "&aEigene Auktionen &8<&e%own_auctions% Auktionen&8>");
            set(
               var1,
               "auction.menus.open-main.items.own-auctions.Lore",
               Arrays.asList(
                  "&8► &fKlicke hier, um deine Auktionen",
                  "  &fzu sehen.",
                  "",
                  "&8[&b&lℹ&8] &7&oIn diesem Menü kannst du den",
                  "   &7&oErtrag deiner Auktionen abholen,",
                  "   &7&osobald dieser verkauft ist."
               )
            );
            set(var1, "auction.menus.open-main.items.history.Item", "PLAYER_HEAD");
            set(var1, "auction.menus.open-main.items.history.Slot", 6);
            set(var1, "auction.menus.open-main.items.history.Clickable", true);
            set(var1, "auction.menus.open-main.items.history.Title", "&bAuktions Historie &8<&e%history_auctions% Auktionen&8>");
            set(
               var1,
               "auction.menus.open-main.items.history.Lore",
               Arrays.asList("&8► &fKlicke hier, um deine vergangenen", "  &fgekauften oder verkauften", "  &fAuktionen zu sehen.")
            );
            set(var1, "auction.menus.open-main.items.create-info.Item", "PLAYER_HEAD");
            set(var1, "auction.menus.open-main.items.create-info.Slot", 21);
            set(var1, "auction.menus.open-main.items.create-info.Clickable", false);
            set(
               var1,
               "auction.menus.open-main.head-values.create-info",
               "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvM2VkZDIwYmU5MzUyMDk0OWU2Y2U3ODlkYzRmNDNlZmFlYjI4YzcxN2VlNmJmY2JiZTAyNzgwMTQyZjcxNiJ9fX0="
            );
            set(
               var1,
               "auction.menus.open-main.items.slot-info.Lore",
               Arrays.asList(
                  "&8► &fHier siehst du, wie sich deine",
                  "  &e%total_slots% Auktions-Slots &fzusammensetzen.",
                  "",
                  "&8► &7&oAuktions-Slots durch..",
                  "  &8• %rank_color%Rang: &7%rank_slots%",
                  "  &8• &eMünzen: &7%coin_slots%",
                  "  &8• &6Quest: &7%quest_slots%"
               )
            );
            set(
               var1,
               "auction.menus.open-main.slot-info.lore",
               Arrays.asList(
                  "&8► &fHier siehst du, wie sich deine",
                  "  &e%total_slots% Auktions-Slots &fzusammensetzen.",
                  "",
                  "&8► &7&oAuktions-Slots durch..",
                  "  &8• %rank_color%Rang: &7%rank_slots%",
                  "  &8• &eMünzen: &7%coin_slots%",
                  "  &8• &6Quest: &7%quest_slots%"
               )
            );
            set(var1, "auction.menus.open-slot-purchase.text-01", "&8 Weiteren Auktions-Slot kaufen?");
            set(var1, "auction.menus.open-slot-purchase.items.cancel.Item", "RED_DYE");
            set(var1, "auction.menus.open-slot-purchase.items.cancel.Slot", 0);
            set(var1, "auction.menus.open-slot-purchase.items.cancel.Clickable", true);
            set(var1, "auction.menus.open-slot-purchase.items.cancel.Title", "&cKauf abbrechen");
            set(var1, "auction.menus.open-slot-purchase.items.cancel.Lore", Collections.emptyList());
            set(var1, "auction.menus.open-slot-purchase.items.info.Item", "BEACON");
            set(var1, "auction.menus.open-slot-purchase.items.info.Slot", 2);
            set(var1, "auction.menus.open-slot-purchase.items.info.Clickable", false);
            set(var1, "auction.menus.open-slot-purchase.items.info.Title", "&bEin weiterer Auktions-Slot");
            set(var1, "auction.menus.open-slot-purchase.items.info.Lore", Collections.emptyList());
            set(var1, "auction.menus.open-slot-purchase.items.buy.Item", "LIME_DYE");
            set(var1, "auction.menus.open-slot-purchase.items.buy.Slot", 4);
            set(var1, "auction.menus.open-slot-purchase.items.buy.Clickable", true);
            set(var1, "auction.menus.open-slot-purchase.items.buy.Title", "&aAuktions-Slot kaufen");
            set(var1, "auction.menus.open-slot-purchase.items.buy.Lore", Arrays.asList("&8► &fPreis: &e&o%slot_price% ⛂"));
            set(var1, "auction.menus.open-main.items.buy-slot.Title", "&bWeiteren Auktions-Slot kaufen");
            set(
               var1,
               "auction.menus.open-main.items.buy-slot.Lore",
               Arrays.asList(
                  "&8► &fKlicke hier, um einen weiteren",
                  "  &bAuktions-Slot &fzu kaufen.",
                  "",
                  "&8► &fDanach kannst du insgesamt",
                  "  &b%next_total_slots% Auktionen &ferstellen.",
                  "",
                  "&8• &fPreis: &e&o%slot_price% ⛂"
               )
            );
            set(var1, "auction.menus.open-history.rows", 5);
            set(var1, "auction.menus.open-history.max-entries", 27);
            set(var1, "auction.menus.open-history.Title", "&6Auktionen &8| Historie &8<&6%history_auctions%&8/27&8>");
            set(var1, "auction.menus.open-history.items.back.Item", "SPRUCE_DOOR");
            set(var1, "auction.menus.open-history.items.back.Slot", 0);
            set(var1, "auction.menus.open-history.items.back.Clickable", true);
            set(var1, "auction.menus.open-history.items.back.Title", "&cZurück zur Übersicht");
            set(var1, "auction.menus.open-history.items.back.Lore", Collections.emptyList());
            set(var1, "auction.menus.open-history.items.info.Item", "PLAYER_HEAD");
            set(var1, "auction.menus.open-history.items.info.Slot", 4);
            set(var1, "auction.menus.open-history.items.info.Clickable", false);
            set(var1, "auction.menus.open-history.items.info.Title", "&eAuktionshistorie");
            set(
               var1,
               "auction.menus.open-history.items.info.Lore",
               Arrays.asList(
                  "&8► &fHier siehst du deine letzten",
                  "  &averkauften &foder &6gekauften",
                  "  &fAuktionen.",
                  "",
                  "&8• &fIn deiner Historie werden maximal",
                  "  &fdie letzten &e27 &averkauften &foder",
                  "  &6gekauften &fAuktionen angezeigt.",
                  "",
                  "&8[&b&lℹ&8] &7&oEine Auktion gilt erst als verkauft,",
                  "  &7&osobald der Ertrag abgeholt wurde."
               )
            );
            set(var1, "auction.menus.open-history.text-02", "&cZurück zur Übersicht");
            set(var1, "auction.menus.open-history.text-03", "");
            set(var1, "auction.menus.open-history.text-04", "&eAuktionshistorie");
            set(var1, "auction.menus.open-history.text-05", "&8► &fHier siehst du deine letzten");
            set(var1, "auction.menus.open-history.text-06", "  &averkauften &foder &6gekauften");
            set(var1, "auction.menus.open-history.text-07", "  &fAuktionen.");
            set(var1, "auction.menus.open-history.text-08", "&8• &fIn deiner Historie werden maximal");
            set(var1, "auction.menus.open-history.text-09", "  &fdie letzten &e27 &averkauften &foder");
            set(var1, "auction.menus.open-history.text-10", "  &6gekauften &fAuktionen angezeigt.");
            set(var1, "auction.menus.open-history.text-11", "&cKeine Auktion gefunden...");
            set(var1, "auction.menus.open-history.text-12", "");
            set(
               var1,
               "auction.menus.open-history.head-values.history",
               "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvN2I0YzZhNWUxY2MzYTNjYjE5NmVkZmUzMTJmZTU1YTJjMDg2MGUyZGU4YTY4OTZlYTYwOWQ5YjQ5OGM3YzUwMiJ9fX0="
            );
            set(var1, "auction.menus.open-history.items.empty.Item", "BARRIER");
            set(var1, "auction.menus.open-history.items.empty.Slot", 22);
            set(var1, "auction.menus.open-history.items.empty.Clickable", false);
            set(var1, "auction.menus.open-history.items.empty.Title", "&cKeine Auktion gefunden...");
            set(var1, "auction.menus.open-history.items.empty.Lore", Collections.emptyList());
            set(var1, "auction.menus.open-history.entry-template.sold.separator", "&8&m-----------------------------");
            set(var1, "auction.menus.open-history.entry-template.sold.status", "&8► &a&lVERKAUFT &7an %buyer_colored%&7.");
            set(
               var1,
               "auction.menus.open-history.entry-template.sold.lore",
               Arrays.asList(
                  "%separator%",
                  "%status%",
                  "",
                  "&8• &7Auktion ID: &e#%auction_id%",
                  "&8• &7Festgelegter Preis: &e&o%price% ⛂",
                  "&8• &7Erstelldatum: &b&o%created_at%",
                  "",
                  "&8• &7Ertrag: &a&o%net_revenue% ⛂ &8(&c-%tax% ⛂ Steuer&8)",
                  " &8• &7Auszahlung des Ertrags: &2&o%payout_at%",
                  "&8• &7Verkaufsdatum: &a%sold_at%"
               )
            );
            set(var1, "auction.menus.open-history.entry-template.tax-percent", 2);
            set(var1, "auction.menus.open-history.entry-template.date-format", "dd.MM.yyyy, HH:mm 'Uhr'");
            set(var1, "auction.menus.open-history.entry-template.today", "Heute");
            set(var1, "auction.menus.open-history.entry-template.yesterday", "Gestern");
            set(var1, "auction.menus.buy-slot.success-title", "&a✔");
            set(var1, "auction.menus.buy-slot.success-subtitle", "&7&oWeiteren Auktions-Slot gekauft");
            set(var1, "auction.menus.buy-slot.success-fade-in", 10);
            set(var1, "auction.menus.buy-slot.success-stay", 40);
            set(var1, "auction.menus.buy-slot.success-fade-out", 10);
            setIfMissing(var1, "auction.menus.dynamic-counts.all-auctions", 0);
            setIfMissing(var1, "auction.menus.dynamic-counts.own-auctions", 0);
            setIfMissing(var1, "auction.menus.dynamic-counts.history-auctions", 0);
            set(var1, "internal.migrations.1_0_134", Boolean.TRUE);
            set(var1, "internal.migrations.1_0_133", Boolean.TRUE);
            set(var1, "internal.migrations.1_0_132", Boolean.TRUE);
            set(var1, "internal.migrations.1_0_130", Boolean.TRUE);
         }

         boolean var12 = !bool(var1, "internal.migrations.1_0_135", false) || !bool(var1, "internal.migrations.1_0_136", false);
         if (var12) {
            set(var1, "auction.menus.open-slot-purchase.text-01", "&8 Weiteren Auktions-Slot kaufen?");
            set(var1, "auction.menus.open-slot-purchase.items.cancel.Item", "RED_DYE");
            set(var1, "auction.menus.open-slot-purchase.items.cancel.Slot", 0);
            set(var1, "auction.menus.open-slot-purchase.items.cancel.Clickable", true);
            set(var1, "auction.menus.open-slot-purchase.items.cancel.Title", "&cKauf abbrechen");
            set(var1, "auction.menus.open-slot-purchase.items.cancel.Lore", Collections.emptyList());
            set(var1, "auction.menus.open-slot-purchase.items.info.Item", "BEACON");
            set(var1, "auction.menus.open-slot-purchase.items.info.Slot", 2);
            set(var1, "auction.menus.open-slot-purchase.items.info.Clickable", false);
            set(var1, "auction.menus.open-slot-purchase.items.info.Title", "&bEin weiterer Auktions-Slot");
            set(var1, "auction.menus.open-slot-purchase.items.info.Lore", Collections.emptyList());
            set(var1, "auction.menus.open-slot-purchase.items.buy.Item", "LIME_DYE");
            set(var1, "auction.menus.open-slot-purchase.items.buy.Slot", 4);
            set(var1, "auction.menus.open-slot-purchase.items.buy.Clickable", true);
            set(var1, "auction.menus.open-slot-purchase.items.buy.Title", "&aAuktions-Slot kaufen");
            set(var1, "auction.menus.open-slot-purchase.items.buy.Lore", Arrays.asList("&8► &fPreis: &e&o%slot_price% ⛂"));
            set(
               var1,
               "auction.menus.open-main.items.slot-info.Lore",
               Arrays.asList(
                  "&8► &fHier siehst du, wie sich deine",
                  "  &e%total_slots% Auktions-Slots &fzusammensetzen.",
                  "",
                  "&8► &7&oAuktions-Slots durch..",
                  "  &8• %rank_color%Rang: &7%rank_slots%",
                  "  &8• &eMünzen: &7%coin_slots%",
                  "  &8• &6Quest: &7%quest_slots%"
               )
            );
            set(var1, "auction.menus.open-history.rows", 5);
            set(var1, "auction.menus.open-history.max-entries", 27);
            set(var1, "auction.menus.open-history.Title", "&6Auktionen &8| Historie &8<&6%history_auctions%&8/27&8>");
            set(var1, "auction.menus.open-history.items.back.Item", "SPRUCE_DOOR");
            set(var1, "auction.menus.open-history.items.back.Slot", 0);
            set(var1, "auction.menus.open-history.items.back.Clickable", true);
            set(var1, "auction.menus.open-history.items.back.Title", "&cZurück zur Übersicht");
            set(var1, "auction.menus.open-history.items.back.Lore", Collections.emptyList());
            set(var1, "auction.menus.open-history.items.info.Item", "PLAYER_HEAD");
            set(var1, "auction.menus.open-history.items.info.Slot", 4);
            set(var1, "auction.menus.open-history.items.info.Clickable", false);
            set(var1, "auction.menus.open-history.items.info.Title", "&eAuktionshistorie");
            set(
               var1,
               "auction.menus.open-history.items.info.Lore",
               Arrays.asList(
                  "&8► &fHier siehst du deine letzten",
                  "  &averkauften &foder &6gekauften",
                  "  &fAuktionen.",
                  "",
                  "&8• &fIn deiner Historie werden maximal",
                  "  &fdie letzten &e27 &averkauften &foder",
                  "  &6gekauften &fAuktionen angezeigt.",
                  "",
                  "&8[&b&lℹ&8] &7&oEine Auktion gilt erst als verkauft,",
                  "  &7&osobald der Ertrag abgeholt wurde."
               )
            );
            set(
               var1,
               "auction.menus.open-history.head-values.history",
               "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvN2I0YzZhNWUxY2MzYTNjYjE5NmVkZmUzMTJmZTU1YTJjMDg2MGUyZGU4YTY4OTZlYTYwOWQ5YjQ5OGM3YzUwMiJ9fX0="
            );
            set(var1, "auction.menus.open-history.items.empty.Item", "BARRIER");
            set(var1, "auction.menus.open-history.items.empty.Slot", 22);
            set(var1, "auction.menus.open-history.items.empty.Clickable", false);
            set(var1, "auction.menus.open-history.items.empty.Title", "&cKeine Auktion gefunden...");
            set(var1, "auction.menus.open-history.items.empty.Lore", Collections.emptyList());
            set(var1, "auction.menus.open-history.entry-template.sold.separator", "&8&m-----------------------------");
            set(var1, "auction.menus.open-history.entry-template.sold.status", "&8► &a&lVERKAUFT &7an %buyer_colored%&7.");
            set(
               var1,
               "auction.menus.open-history.entry-template.sold.lore",
               Arrays.asList(
                  "%separator%",
                  "%status%",
                  "",
                  "&8• &7Auktion ID: &e#%auction_id%",
                  "&8• &7Festgelegter Preis: &e&o%price% ⛂",
                  "&8• &7Erstelldatum: &b&o%created_at%",
                  "",
                  "&8• &7Ertrag: &a&o%net_revenue% ⛂ &8(&c-%tax% ⛂ Steuer&8)",
                  " &8• &7Auszahlung des Ertrags: &2&o%payout_at%",
                  "&8• &7Verkaufsdatum: &a%sold_at%"
               )
            );
            set(var1, "auction.menus.open-history.entry-template.tax-percent", 2);
            set(var1, "auction.menus.buy-slot.success-title", "&a✔");
            set(var1, "auction.menus.buy-slot.success-subtitle", "&7&oWeiteren Auktions-Slot gekauft");
            set(var1, "internal.migrations.1_0_135", Boolean.TRUE);
            set(var1, "internal.migrations.1_0_136", Boolean.TRUE);
         }

         boolean var13 = !bool(var1, "internal.migrations.1_0_137", false);
         if (var13) {
            set(var1, "auction.menus.item-slots.open-slot-purchase.cancel.slot", 0);
            set(var1, "auction.menus.item-slots.open-slot-purchase.cancel.clickable", true);
            set(var1, "auction.menus.item-slots.open-slot-purchase.info.slot", 2);
            set(var1, "auction.menus.item-slots.open-slot-purchase.info.clickable", false);
            set(var1, "auction.menus.item-slots.open-slot-purchase.buy.slot", 4);
            set(var1, "auction.menus.item-slots.open-slot-purchase.buy.clickable", true);
            set(var1, "auction.menus.open-slot-purchase.text-01", "&8 Weiteren Auktions-Slot kaufen?");
            set(var1, "auction.menus.open-slot-purchase.text-02", "&cKauf abbrechen");
            set(var1, "auction.menus.open-slot-purchase.text-04", "&bEin weiterer Auktions-Slot");
            set(var1, "auction.menus.open-slot-purchase.text-05", "");
            set(var1, "auction.menus.open-slot-purchase.text-06", "&aAuktions-Slot kaufen");
            set(var1, "auction.menus.open-slot-purchase.items.cancel.Item", "RED_DYE");
            set(var1, "auction.menus.open-slot-purchase.items.cancel.Slot", 0);
            set(var1, "auction.menus.open-slot-purchase.items.cancel.Clickable", true);
            set(var1, "auction.menus.open-slot-purchase.items.cancel.Title", "&cKauf abbrechen");
            set(var1, "auction.menus.open-slot-purchase.items.cancel.Lore", Collections.emptyList());
            set(var1, "auction.menus.open-slot-purchase.items.info.Item", "BEACON");
            set(var1, "auction.menus.open-slot-purchase.items.info.Slot", 2);
            set(var1, "auction.menus.open-slot-purchase.items.info.Clickable", false);
            set(var1, "auction.menus.open-slot-purchase.items.info.Title", "&bEin weiterer Auktions-Slot");
            set(var1, "auction.menus.open-slot-purchase.items.info.Lore", Collections.emptyList());
            set(var1, "auction.menus.open-slot-purchase.items.buy.Item", "LIME_DYE");
            set(var1, "auction.menus.open-slot-purchase.items.buy.Slot", 4);
            set(var1, "auction.menus.open-slot-purchase.items.buy.Clickable", true);
            set(var1, "auction.menus.open-slot-purchase.items.buy.Title", "&aAuktions-Slot kaufen");
            set(var1, "auction.menus.open-slot-purchase.items.buy.Lore", Arrays.asList("&8► &fPreis: &e&o%slot_price% ⛂"));
            set(
               var1,
               "auction.menus.open-main.items.slot-info.Lore",
               Arrays.asList(
                  "&8► &fHier siehst du, wie sich deine",
                  "  &e%total_slots% Auktions-Slots &fzusammensetzen.",
                  "",
                  "&8► &7&oAuktions-Slots durch..",
                  "  &8• %rank_color%Rang: &7%rank_slots%",
                  "  &8• &eMünzen: &7%coin_slots%",
                  "  &8• &6Quest: &7%quest_slots%"
               )
            );
            set(var1, "auction.menus.open-history.rows", 5);
            set(var1, "auction.menus.open-history.max-entries", 27);
            set(var1, "auction.menus.open-history.Title", "&6Auktionen &8| Historie &8<&6%history_auctions%&8/27&8>");
            set(var1, "auction.menus.open-history.items.back.Item", "SPRUCE_DOOR");
            set(var1, "auction.menus.open-history.items.back.Slot", 0);
            set(var1, "auction.menus.open-history.items.back.Title", "&cZurück zur Übersicht");
            set(var1, "auction.menus.open-history.items.back.Lore", Collections.emptyList());
            set(var1, "auction.menus.open-history.items.info.Item", "PLAYER_HEAD");
            set(var1, "auction.menus.open-history.items.info.Slot", 4);
            set(var1, "auction.menus.open-history.items.info.Title", "&eAuktionshistorie");
            set(
               var1,
               "auction.menus.open-history.items.info.Lore",
               Arrays.asList(
                  "&8► &fHier siehst du deine letzten",
                  "  &averkauften &foder &6gekauften",
                  "  &fAuktionen.",
                  "",
                  "&8• &fIn deiner Historie werden maximal",
                  "  &fdie letzten &e27 &averkauften &foder",
                  "  &6gekauften &fAuktionen angezeigt.",
                  "",
                  "&8[&b&lℹ&8] &7&oEine Auktion gilt erst als verkauft,",
                  "  &7&osobald der Ertrag abgeholt wurde."
               )
            );
            set(
               var1,
               "auction.menus.open-history.head-values.history",
               "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvN2I0YzZhNWUxY2MzYTNjYjE5NmVkZmUzMTJmZTU1YTJjMDg2MGUyZGU4YTY4OTZlYTYwOWQ5YjQ5OGM3YzUwMiJ9fX0="
            );
            set(var1, "auction.menus.open-history.items.empty.Item", "BARRIER");
            set(var1, "auction.menus.open-history.items.empty.Slot", 22);
            set(var1, "auction.menus.open-history.items.empty.Title", "&cKeine Auktion gefunden...");
            set(var1, "auction.menus.open-history.items.empty.Lore", Collections.emptyList());
            set(var1, "auction.menus.open-history.entry-template.sold.separator", "&8&m-----------------------------");
            set(var1, "auction.menus.open-history.entry-template.sold.status", "&8► &a&lVERKAUFT &7an %buyer_colored%&7.");
            set(
               var1,
               "auction.menus.open-history.entry-template.sold.lore",
               Arrays.asList(
                  "%separator%",
                  "%status%",
                  "",
                  "&8• &7Auktion ID: &e#%auction_id%",
                  "&8• &7Festgelegter Preis: &e&o%price% ⛂",
                  "&8• &7Erstelldatum: &b&o%created_at%",
                  "",
                  "&8• &7Ertrag: &a&o%net_revenue% ⛂ &8(&c-%tax% ⛂ Steuer&8)",
                  " &8• &7Auszahlung des Ertrags: &2&o%payout_at%",
                  "&8• &7Verkaufsdatum: &a%sold_at%"
               )
            );
            set(var1, "auction.menus.open-history.entry-template.tax-percent", 2);
            set(var1, "auction.menus.buy-slot.success-title", "&a✔");
            set(var1, "auction.menus.buy-slot.success-subtitle", "&7&oWeiteren Auktions-Slot gekauft");
            set(var1, "internal.migrations.1_0_137", Boolean.TRUE);
         }

         invoke(var0, "saveConfig");
      }
   }

   private static void registerInventoryOpen(Object var0) throws Exception {
      ClassLoader var1 = var0.getClass().getClassLoader();
      Class var2 = Class.forName("org.bukkit.event.Listener", true, var1);
      Class var3 = Class.forName("org.bukkit.plugin.EventExecutor", true, var1);
      Class var4 = Class.forName("org.bukkit.event.inventory.InventoryOpenEvent", true, var1);
      Class var5 = Class.forName("org.bukkit.event.EventPriority", true, var1);
      Class var6 = Class.forName("org.bukkit.plugin.Plugin", true, var1);
      Object var7 = SafeProxy329.newProxyInstance(var1, new Class[]{var2}, (var0x, var1x, var2x) -> objectMethod(var0x, var1x, var2x, "TPoD-Fix129-Listener"));
      Object var8 = SafeProxy329.newProxyInstance(var1, new Class[]{var3}, (var1x, var2x, var3x) -> {
         Object var4x = objectMethod(var1x, var2x, var3x, "TPoD-Fix129-Executor");
         if (var2x.getDeclaringClass() == Object.class) {
            return var4x;
         }

         if ("execute".equals(var2x.getName()) && var3x != null && var3x.length >= 2) {
            try {
               handleOpen(var0, var3x[1]);
            } catch (Throwable var6x) {
               log(var0, "warning", "[Fix130] AH-Menü: " + var6x.getClass().getSimpleName() + ": " + var6x.getMessage());
            }
         }

         return null;
      });
      KEEP.add(var7);
      KEEP.add(var8);
      Object var9 = invoke(var0, "getServer");
      Object var10 = invoke(var9, "getPluginManager");
      Method var11 = var10.getClass().getMethod("registerEvent", Class.class, var2, var5, var3, var6, boolean.class);
      Enum var12 = Enum.valueOf(var5.asSubclass(Enum.class), "MONITOR");
      GuiSkin490.invoke(var11, var10, new Object[]{var4, var7, var12, var8, var0, false});
   }

   private static void registerReloadHook(Object var0) throws Exception {
      ClassLoader var1 = var0.getClass().getClassLoader();
      Class var2 = Class.forName("org.bukkit.event.Listener", true, var1);
      Class var3 = Class.forName("org.bukkit.plugin.EventExecutor", true, var1);
      Class var4 = Class.forName("org.bukkit.event.player.PlayerCommandPreprocessEvent", true, var1);
      Class var5 = Class.forName("org.bukkit.event.EventPriority", true, var1);
      Class var6 = Class.forName("org.bukkit.plugin.Plugin", true, var1);
      Object var7 = SafeProxy329.newProxyInstance(var1, new Class[]{var2}, (var0x, var1x, var2x) -> objectMethod(var0x, var1x, var2x, "TPoD-Fix134-Reload"));
      Object var8 = SafeProxy329.newProxyInstance(var1, new Class[]{var3}, (var1x, var2x, var3x) -> {
         Object var4x = objectMethod(var1x, var2x, var3x, "TPoD-Fix134-ReloadExec");
         if (var2x.getDeclaringClass() == Object.class) {
            return var4x;
         }

         if ("execute".equals(var2x.getName()) && var3x != null && var3x.length >= 2) {
            try {
               String var5x = String.valueOf(invoke(var3x[1], "getMessage")).trim().toLowerCase(Locale.ROOT);
               if (var5x.equals("/tpodcore reload") || var5x.equals("/tcore reload") || var5x.equals("/befehleregelnreload")) {
                  Object var6x = invoke(invoke(var0, "getServer"), "getScheduler");
                  Runnable var7x = () -> {
                     try {
                        invoke(var0, "reloadConfig");
                        log(var0, "info", "[Fix134] config.yml neu geladen.");
                     } catch (Throwable var2xx) {
                     }
                  };
                  Method var8x = findCompatible(var6x.getClass(), "runTaskLater", new Object[]{var0, var7x, 1L});
                  if (var8x != null) {
                     GuiSkin490.invoke(var8x, var6x, new Object[]{var0, var7x, 1L});
                  } else {
                     var7x.run();
                  }
               }
            } catch (Throwable var9x) {
            }
         }

         return null;
      });
      KEEP.add(var7);
      KEEP.add(var8);
      Object var9 = invoke(invoke(var0, "getServer"), "getPluginManager");
      Method var10 = var9.getClass().getMethod("registerEvent", Class.class, var2, var5, var3, var6, boolean.class);
      Enum var11 = Enum.valueOf(var5.asSubclass(Enum.class), "MONITOR");
      GuiSkin490.invoke(var10, var9, new Object[]{var4, var7, var11, var8, var0, false});
   }

   private static void registerInventoryProtection(Object var0) throws Exception {
      ClassLoader var1 = var0.getClass().getClassLoader();
      Class var2 = Class.forName("org.bukkit.event.Listener", true, var1);
      Class var3 = Class.forName("org.bukkit.plugin.EventExecutor", true, var1);
      Class var4 = Class.forName("org.bukkit.event.EventPriority", true, var1);
      Class var5 = Class.forName("org.bukkit.plugin.Plugin", true, var1);
      Object var6 = invoke(var0, "getServer");
      Object var7 = invoke(var6, "getPluginManager");
      Method var8 = var7.getClass().getMethod("registerEvent", Class.class, var2, var4, var3, var5, boolean.class);
      Enum var9 = Enum.valueOf(var4.asSubclass(Enum.class), "LOWEST");
      Enum var10 = Enum.valueOf(var4.asSubclass(Enum.class), "HIGHEST");
      Class var11 = Class.forName("org.bukkit.event.inventory.InventoryClickEvent", true, var1);
      Object var12 = SafeProxy329.newProxyInstance(
         var1, new Class[]{var2}, (var0x, var1x, var2x) -> objectMethod(var0x, var1x, var2x, "TPoD-Fix133-PurchasePre")
      );
      Object var13 = SafeProxy329.newProxyInstance(var1, new Class[]{var3}, (var1x, var2x, var3x) -> {
         Object var4x = objectMethod(var1x, var2x, var3x, "TPoD-Fix133-PurchasePreExec");
         if (var2x.getDeclaringClass() == Object.class) {
            return var4x;
         }

         if ("execute".equals(var2x.getName()) && var3x != null && var3x.length >= 2) {
            try {
               Object var5x = var3x[1];
               Object var6x = clicker(var5x);
               Object var7x = findAuctionModuleForPlayer(var0, var6x);
               String var8x = String.valueOf(invoke(var6x, "getUniqueId"));
               String var9x = activeMenuId(var7x, var6x);
               if (var9x == null) {
                  var9x = menuFromView(var5x);
               }

               if (var9x != null) {
                  PURCHASE_MENU_BEFORE.put(var8x, var9x);
               }

               if (var7x != null && "slotbuy".equalsIgnoreCase(var9x)) {
                  int var10x = ((Number)invoke(var5x, "getRawSlot")).intValue();
                  int var11x = coinSlots(var7x, var6x);
                  PURCHASE_BEFORE.put(var8x, var11x);
                  if (var10x == 0 || var10x == 4) {
                     PURCHASE_HANDLED.add(var8x);
                     invoke(var5x, "setCancelled", true);
                     setActiveMenu(var7x, var6x, "__fix135_slotbuy__");
                     if (var10x == 0) {
                        invokeDeclared(var7x, "openMain", var6x);
                     } else {
                        invokeDeclared(var7x, "buySlot", var6x);
                        int var12x = coinSlots(var7x, var6x);
                        if (var12x > var11x) {
                           saveBoughtSlots(var0, var6x, var12x);
                           showPurchaseSuccess(var0, var6x);
                           playPurchaseSound(var0, var6x);
                        }
                     }
                  }
               }
            } catch (Throwable var13x) {
            }
         }

         return null;
      });
      KEEP.add(var12);
      KEEP.add(var13);
      GuiSkin490.invoke(var8, var7, new Object[]{var11, var12, var9, var13, var0, false});
      Object var14 = SafeProxy329.newProxyInstance(var1, new Class[]{var2}, (var0x, var1x, var2x) -> objectMethod(var0x, var1x, var2x, "TPoD-Fix133-Protect"));
      Object var15 = SafeProxy329.newProxyInstance(var1, new Class[]{var3}, (var1x, var2x, var3x) -> {
         Object var4x = objectMethod(var1x, var2x, var3x, "TPoD-Fix133-ProtectExec");
         if (var2x.getDeclaringClass() == Object.class) {
            return var4x;
         }

         if ("execute".equals(var2x.getName()) && var3x != null && var3x.length >= 2) {
            try {
               Object var5x = var3x[1];
               Object var6x = clicker(var5x);
               Object var7x = findAuctionModuleForPlayer(var0, var6x);
               String var8x = String.valueOf(invoke(var6x, "getUniqueId"));
               String var9x = PURCHASE_MENU_BEFORE.remove(var8x);
               if (var9x == null) {
                  var9x = activeMenuId(var7x, var6x);
               }

               if (var9x == null) {
                  var9x = menuFromView(var5x);
               }

               if (var9x != null) {
                  invoke(var5x, "setCancelled", true);
               }

               if (var7x != null && PURCHASE_HANDLED.remove(var8x)) {
                  int var10x = ((Number)invoke(var5x, "getRawSlot")).intValue();
                  int var11x = PURCHASE_BEFORE.containsKey(var8x) ? PURCHASE_BEFORE.remove(var8x) : coinSlots(var7x, var6x);
                  int var12x = coinSlots(var7x, var6x);
                  if (var10x == 4 && var12x <= var11x && "__fix135_slotbuy__".equalsIgnoreCase(activeMenuId(var7x, var6x))) {
                     setActiveMenu(var7x, var6x, "slotbuy");
                  }

                  return null;
               }

               PURCHASE_BEFORE.remove(var8x);
            } catch (Throwable var13x) {
               log(var0, "warning", "[Fix134] Kauf/Schutz: " + var13x.getClass().getSimpleName() + ": " + var13x.getMessage());
            }
         }

         return null;
      });
      KEEP.add(var14);
      KEEP.add(var15);
      GuiSkin490.invoke(var8, var7, new Object[]{var11, var14, var10, var15, var0, false});
      Class var16 = Class.forName("org.bukkit.event.inventory.InventoryDragEvent", true, var1);
      Object var17 = SafeProxy329.newProxyInstance(var1, new Class[]{var2}, (var0x, var1x, var2x) -> objectMethod(var0x, var1x, var2x, "TPoD-Fix133-Drag"));
      Object var18 = SafeProxy329.newProxyInstance(var1, new Class[]{var3}, (var1x, var2x, var3x) -> {
         Object var4x = objectMethod(var1x, var2x, var3x, "TPoD-Fix133-DragExec");
         if (var2x.getDeclaringClass() == Object.class) {
            return var4x;
         }

         if ("execute".equals(var2x.getName()) && var3x != null && var3x.length >= 2) {
            try {
               Object var5x = var3x[1];
               Object var6x = clicker(var5x);
               Object var7x = findAuctionModuleForPlayer(var0, var6x);
               String var8x = activeMenuId(var7x, var6x);
               if (var8x == null) {
                  var8x = menuFromView(var5x);
               }

               if (var8x != null) {
                  invoke(var5x, "setCancelled", true);
               }
            } catch (Throwable var9x) {
            }
         }

         return null;
      });
      KEEP.add(var17);
      KEEP.add(var18);
      GuiSkin490.invoke(var8, var7, new Object[]{var16, var17, var10, var18, var0, false});
   }

   private static Object clicker(Object var0) throws Exception {
      try {
         return invoke(var0, "getWhoClicked");
      } catch (Throwable var4) {
         Object var1 = invoke(var0, "getView");

         try {
            return invoke(var1, "getPlayer");
         } catch (Throwable var3) {
            return invoke(var1, "getHumanEntity");
         }
      }
   }

   private static String menuFromView(Object var0) {
      try {
         Object var1 = invoke(var0, "getView");
         String var2 = stripColor(String.valueOf(invoke(var1, "getTitle"))).toLowerCase(Locale.ROOT);
         if (var2.contains("weiteren auktions-slot")) {
            return "slotbuy";
         }

         if (var2.contains("historie") && var2.contains("auktion")) {
            return "history";
         }

         if (var2.contains("auktion")) {
            return "main";
         }
      } catch (Throwable var3) {
      }

      return null;
   }

   private static int coinSlots(Object var0, Object var1) {
      try {
         Field var2 = var0.getClass().getDeclaredField("boughtSlots");
         var2.setAccessible(true);
         Object var3 = ((Map)var2.get(var0)).get(invoke(var1, "getUniqueId"));
         return var3 instanceof Number ? ((Number)var3).intValue() : 0;
      } catch (Throwable var4) {
         return 0;
      }
   }

   private static void saveBoughtSlots(Object var0, Object var1, int var2) {
      try {
         Object var3 = invoke(var0, "getConfig");
         String var4 = String.valueOf(invoke(var1, "getUniqueId"));
         set(var3, "auction.data.bought-slots." + var4, var2);
         invoke(var0, "saveConfig");
      } catch (Throwable var5) {
      }
   }

   private static void showPurchaseSuccess(Object var0, Object var1) {
      try {
         Object var2 = invoke(var0, "getConfig");
         String var3 = color(string(var2, "auction.menus.buy-slot.success-title", "&a✔"));
         String var4 = color(string(var2, "auction.menus.buy-slot.success-subtitle", "&7&oWeiteren Auktions-Slot gekauft"));
         int var5 = integer(var2, "auction.menus.buy-slot.success-fade-in", 10);
         int var6 = integer(var2, "auction.menus.buy-slot.success-stay", 40);
         int var7 = integer(var2, "auction.menus.buy-slot.success-fade-out", 10);
         Method var8 = findCompatible(var1.getClass(), "sendTitle", new Object[]{var3, var4, var5, var6, var7});
         if (var8 != null) {
            GuiSkin490.invoke(var8, var1, new Object[]{var3, var4, var5, var6, var7});
         }
      } catch (Throwable var9) {
      }
   }

   private static void playPurchaseSound(Object var0, Object var1) {
      try {
         ClassLoader var2 = var0.getClass().getClassLoader();
         Class var3 = Class.forName("org.bukkit.Sound", true, var2);
         Enum var4 = Enum.valueOf(var3.asSubclass(Enum.class), "ENTITY_PLAYER_LEVELUP");
         Object var5 = invoke(var1, "getLocation");
         Method var6 = findCompatible(var1.getClass(), "playSound", new Object[]{var5, var4, 0.8F, 1.35F});
         if (var6 != null) {
            GuiSkin490.invoke(var6, var1, new Object[]{var5, var4, 0.8F, 1.35F});
         }
      } catch (Throwable var7) {
      }
   }

   private static Object objectMethod(Object var0, Method var1, Object[] var2, String var3) {
      if (var1.getDeclaringClass() != Object.class) {
         return null;
      } else if ("hashCode".equals(var1.getName())) {
         return System.identityHashCode(var0);
      } else if (!"equals".equals(var1.getName())) {
         return "toString".equals(var1.getName()) ? var3 : null;
      } else {
         return var2 != null && var2.length == 1 && var0 == var2[0];
      }
   }

   private static void handleOpen(Object var0, Object var1) throws Exception {
      Object var2 = invoke(var1, "getView");
      String var3 = String.valueOf(invoke(var2, "getTitle"));
      Object var4 = invoke(var2, "getTopInventory");
      Object var5 = invoke(var1, "getPlayer");
      Object var6 = invoke(var0, "getConfig");
      Object var7 = findAuctionModuleForPlayer(var0, var5);
      String var8 = activeMenuId(var7, var5);
      String var9 = menuConfigName(var8, var3);
      if (var9 != null) {
         Map var10 = placeholders(var0, var6, var5, var7);
         if ("open-history".equals(var9)) {
            int var15 = ((Number)invoke(var4, "getSize")).intValue();
            if (var15 != 45) {
               scheduleHistoryMenu(var0, var5, var7);
            } else {
               populateHistoryMenu(var0, var6, var4, var5, var7, var10);
            }
         } else {
            syncAndApplyItems(var0, var6, var4, var9, var10);
            if ("open-main".equals(var9)) {
               updateSlotInfo(var0, var6, var4, var5);
               int var11 = ((Number)invoke(var4, "getSize")).intValue();
               if (var11 == 27 && bool(var6, "auction.menus.force-head-values", true)) {
                  forceHead(var0, var6, var4, 2, "auction.menus.open-main.head-values.all-auctions");
                  forceHead(var0, var6, var4, 4, "auction.menus.open-main.head-values.own-auctions");
                  forceHead(var0, var6, var4, 6, "auction.menus.open-main.head-values.history");
                  forceHead(var0, var6, var4, 21, "auction.menus.open-main.head-values.create-info");
                  forceHead(var0, var6, var4, 22, "auction.menus.open-main.head-values.slot-info");
               }

               try {
                  invoke(var2, "setTitle", color(string(var6, "auction.menus.open-main.text-01", "&6&l         Auktionen")));
               } catch (Throwable var14) {
               }
            } else if ("open-slot-purchase".equals(var9)) {
               try {
                  invoke(var2, "setTitle", color(string(var6, "auction.menus.open-slot-purchase.text-01", "&8 Weiteren Auktions-Slot kaufen?")));
               } catch (Throwable var13) {
               }
            }
         }
      }
   }

   private static void scheduleHistoryMenu(Object var0, Object var1, Object var2) {
      try {
         Object var3 = invoke(invoke(var0, "getServer"), "getScheduler");
         Runnable var4 = () -> {
            try {
               openCustomHistory(var0, var1, var2);
            } catch (Throwable var4x) {
               log(var0, "warning", "[Fix134] Historie: " + var4x.getClass().getSimpleName() + ": " + var4x.getMessage());
            }
         };
         Method var5 = findCompatible(var3.getClass(), "runTask", new Object[]{var0, var4});
         if (var5 != null) {
            GuiSkin490.invoke(var5, var3, new Object[]{var0, var4});
         } else {
            var4.run();
         }
      } catch (Throwable var6) {
         log(var0, "warning", "[Fix134] Historie-Scheduler: " + var6.getMessage());
      }
   }

   private static void openCustomHistory(Object var0, Object var1, Object var2) throws Exception {
      Object var3 = invoke(var0, "getConfig");
      Map var4 = placeholders(var0, var3, var1, var2);
      String var5 = color(replace(string(var3, "auction.menus.open-history.Title", "&6Auktionen &8| Historie &8<&6%history_auctions%&8/27&8>"), var4));
      ClassLoader var6 = var0.getClass().getClassLoader();
      Class var7 = Class.forName("org.bukkit.Bukkit", true, var6);
      Class var8 = Class.forName("org.bukkit.inventory.InventoryHolder", true, var6);
      Method var9 = var7.getMethod("createInventory", var8, int.class, String.class);
      Object var10 = GuiSkin490.invoke(var9, null, new Object[]{null, 45, var5});
      populateHistoryMenu(var0, var3, var10, var1, var2, var4);
      if (var2 != null) {
         Object var11 = invoke(var1, "getUniqueId");
         Field var12 = var2.getClass().getDeclaredField("activeInventory");
         var12.setAccessible(true);
         ((Map)var12.get(var2)).put(var11, var10);
         Field var13 = var2.getClass().getDeclaredField("activeMenu");
         var13.setAccessible(true);
         ((Map)var13.get(var2)).put(var11, "history");
      }

      invoke(var1, "openInventory", var10);
   }

   private static void populateHistoryMenu(Object var0, Object var1, Object var2, Object var3, Object var4, Map<String, String> var5) throws Exception {
      putConfiguredNewItem(var0, var1, var2, "auction.menus.open-history.items.back", var5);
      putConfiguredNewItem(var0, var1, var2, "auction.menus.open-history.items.info", var5);
      int var6 = renderConfiguredHistory(var0, var1, var2, var3, var5);
      int var7 = var6;
      if (var7 <= 0) {
         try {
            var7 = Integer.parseInt(var5.getOrDefault("%history_auctions%", "0"));
         } catch (Throwable var9) {
         }
      }

      if (var7 <= 0) {
         putConfiguredNewItem(var0, var1, var2, "auction.menus.open-history.items.empty", var5);
      }

      forceHead(var0, var1, var2, integer(var1, "auction.menus.open-history.items.info.Slot", 4), "auction.menus.open-history.head-values.history");
   }

   private static int renderConfiguredHistory(Object var0, Object var1, Object var2, Object var3, Map<String, String> var4) {
      try {
         String var5 = "auction.data.history." + invoke(var3, "getUniqueId");
         Object var6 = invoke(var1, "getConfigurationSection", var5);
         if (var6 == null) {
            return 0;
         }

         Object var7 = invoke(var6, "getKeys", false);
         if (!(var7 instanceof Set)) {
            return 0;
         }

         ArrayList var8 = new ArrayList();

         for (Object var10 : (Set)var7) {
            var8.add(String.valueOf(var10));
         }

         Collections.sort(var8, (var0x, var1x) -> {
            try {
               return Integer.compare(Integer.parseInt(var1x), Integer.parseInt(var0x));
            } catch (Throwable var3x) {
               return var1x.compareTo(var0x);
            }
         });
         int var35 = 18;
         int var36 = 0;

         for (String var12 : var8) {
            if (var36 >= 27 || var35 > 44) {
               break;
            }

            LinkedHashMap var13 = new LinkedHashMap(var4);
            String var14 = var5 + "." + var12;
            var13.put("%auction_id%", string(var1, var14 + ".id", var12));
            var13.put("%buyer_colored%", string(var1, var14 + ".buyer-colored", string(var1, var14 + ".buyer", "Unbekannt")));
            String var15 = string(var1, var14 + ".price", "0");
            var13.put("%price%", formatMaybeNumber(var15));
            var13.put("%created_at%", string(var1, var14 + ".created-at", "-"));
            long var16 = parseFormattedLong(var15);
            long var18 = Math.round(var16 * (integer(var1, "auction.menus.open-history.entry-template.tax-percent", 2) / 100.0));
            long var20 = Math.max(0L, var16 - var18);
            var13.put("%net_revenue%", formatMaybeNumber(string(var1, var14 + ".net-revenue", String.valueOf(var20))));
            var13.put("%tax%", formatMaybeNumber(string(var1, var14 + ".tax", String.valueOf(var18))));
            var13.put("%payout_at%", string(var1, var14 + ".payout-at", "-"));
            var13.put("%sold_at%", string(var1, var14 + ".sold-at", "-"));
            String var22 = string(var1, var14 + ".material", "PAPER");
            ClassLoader var23 = var0.getClass().getClassLoader();
            Class var24 = Class.forName("org.bukkit.Material", true, var23);
            Enum var25 = Enum.valueOf(var24.asSubclass(Enum.class), var22.toUpperCase(Locale.ROOT));
            Class var26 = Class.forName("org.bukkit.inventory.ItemStack", true, var23);
            Object var27 = var26.getConstructor(var24).newInstance(var25);
            Object var28 = invoke(var27, "getItemMeta");
            if (var28 != null) {
               String var29 = string(var1, var14 + ".title", string(var1, var14 + ".item-name", "&fAuktion #" + var12));
               invoke(var28, "setDisplayName", color(replace(var29, var13)));
               List var30 = stringList(var1, "auction.menus.open-history.entry-template.sold.lore");
               ArrayList var31 = new ArrayList();

               for (String var33 : var30) {
                  var31.add(color(replace(var33, var13)));
               }

               invoke(var28, "setLore", var31);
               invoke(var27, "setItemMeta", var28);
            }

            invoke(var2, "setItem", var35++, var27);
            var36++;
         }

         return var36;
      } catch (Throwable var34) {
         return 0;
      }
   }

   private static void putConfiguredNewItem(Object var0, Object var1, Object var2, String var3, Map<String, String> var4) throws Exception {
      String var5 = string(var1, var3 + ".Item", "STONE");
      int var6 = integer(var1, var3 + ".Slot", 0);
      ClassLoader var7 = var0.getClass().getClassLoader();
      Class var8 = Class.forName("org.bukkit.Material", true, var7);
      Enum var9 = Enum.valueOf(var8.asSubclass(Enum.class), var5.toUpperCase(Locale.ROOT));
      Class var10 = Class.forName("org.bukkit.inventory.ItemStack", true, var7);
      Object var11 = var10.getConstructor(var8).newInstance(var9);
      Object var12 = invoke(var11, "getItemMeta");
      if (var12 != null) {
         String var13 = replace(string(var1, var3 + ".Title", ""), var4);
         if (!var13.isEmpty()) {
            invoke(var12, "setDisplayName", color(var13));
         }

         List var14 = stringList(var1, var3 + ".Lore");
         ArrayList var15 = new ArrayList();

         for (String var17 : var14) {
            var15.add(color(replace(var17, var4)));
         }

         invoke(var12, "setLore", var15);
         invoke(var11, "setItemMeta", var12);
      }

      invoke(var2, "setItem", var6, var11);
   }

   private static String activeMenuId(Object var0, Object var1) {
      if (var0 != null && var1 != null) {
         try {
            Field var2 = var0.getClass().getDeclaredField("activeMenu");
            var2.setAccessible(true);
            Object var3 = var2.get(var0);
            Object var4 = invoke(var1, "getUniqueId");
            Object var5 = ((Map)var3).get(var4);
            return var5 == null ? null : String.valueOf(var5);
         } catch (Throwable var6) {
            return null;
         }
      } else {
         return null;
      }
   }

   private static void setActiveMenu(Object var0, Object var1, String var2) {
      if (var0 != null && var1 != null) {
         try {
            Field var3 = var0.getClass().getDeclaredField("activeMenu");
            var3.setAccessible(true);
            ((Map)var3.get(var0)).put(invoke(var1, "getUniqueId"), var2);
         } catch (Throwable var4) {
         }
      }
   }

   private static String menuConfigName(String var0, String var1) {
      if (var0 != null) {
         switch (var0.toLowerCase(Locale.ROOT)) {
            case "main":
               return "open-main";
            case "slotbuy":
               return "open-slot-purchase";
            case "all":
               return "open-all";
            case "own":
               return "open-own";
            case "history":
               return "open-history";
            case "search":
               return "open-search";
            case "duration":
               return "open-duration";
            case "confirm":
               return "open-create-confirm";
         }
      }

      String var4 = stripColor(var1).toLowerCase(Locale.ROOT);
      if (var4.contains("auktionen") && !var4.contains("suche") && !var4.contains("dauer")) {
         return "open-main";
      } else if (var4.contains("suche")) {
         return "open-search";
      } else {
         return var4.contains("dauer") ? "open-duration" : null;
      }
   }

   private static Map<String, String> placeholders(Object var0, Object var1, Object var2, Object var3) {
      LinkedHashMap var4 = new LinkedHashMap();
      String var5 = "";

      try {
         var5 = String.valueOf(invoke(var2, "getName"));
      } catch (Throwable var24) {
      }

      String var6 = luckPermsPrimaryGroup(var2);
      if (var6 == null || var6.isEmpty()) {
         try {
            if (var3 != null) {
               var6 = String.valueOf(invokeDeclared(var3, "primaryGroup", var2));
            }
         } catch (Throwable var23) {
         }
      }

      if (var6 == null || var6.isEmpty() || "default".equalsIgnoreCase(var6)) {
         var6 = "spieler";
      }

      String var7 = normalizeRank(var6);
      String var8 = prettyRank(var7);
      String var9 = null;

      try {
         String var10 = rankColorFromPrefix(luckPermsPrefix(var2));
         if (var10 != null && !var10.isEmpty()) {
            var9 = var10;
         }
      } catch (Throwable var22) {
      }

      if (var9 == null || var9.isEmpty()) {
         var9 = coreRankColor(var0, var2, var5);
      }

      if (var9 == null || var9.isEmpty()) {
         var9 = "&7";
      }

      int var26 = rankSlotsForGroup(var7);

      try {
         if (Boolean.TRUE.equals(invoke(var2, "isOp"))) {
            var26 = 100;
         }
      } catch (Throwable var21) {
      }

      try {
         if (Boolean.TRUE.equals(invoke(var2, "hasPermission", "group.op"))) {
            var7 = "op";
            var8 = "Inhaber";
            var26 = 100;
         }
      } catch (Throwable var20) {
      }

      int var11 = 0;

      try {
         if (var3 != null) {
            Field var12 = var3.getClass().getDeclaredField("boughtSlots");
            var12.setAccessible(true);
            Map var13 = (Map)var12.get(var3);
            Object var14 = invoke(var2, "getUniqueId");
            Object var15 = var13.get(var14);
            if (var15 instanceof Number) {
               var11 = ((Number)var15).intValue();
            }

            int var16 = integer(var1, "auction.data.bought-slots." + var14, 0);
            if (var16 > var11) {
               var11 = var16;
               var13.put(var14, var16);
            }
         }
      } catch (Throwable var19) {
      }

      int var27 = integer(var1, "auction.menus.open-main.slot-info.quest-slots", 0);
      int var28 = var26 + var11 + var27;
      long var29 = 20000L + Math.max(0, var11) * 10000L;
      var4.put("%player%", var5);
      var4.put("%rank%", var8);
      var4.put("%rank_color%", var9);
      var4.put("%rank_colored%", var9 + var8);
      var4.put("%rank_slots%", String.valueOf(var26));
      var4.put("%coin_slots%", String.valueOf(var11));
      var4.put("%quest_slots%", String.valueOf(var27));
      var4.put("%total_slots%", String.valueOf(var28));
      var4.put("%next_total_slots%", String.valueOf(var28 + 1));
      var4.put("%next_coin_slots%", String.valueOf(var11 + 1));
      var4.put("%slot_price%", String.format(Locale.GERMANY, "%,d", var29));
      int var30 = historyCount(var1, var2);
      int var17 = integer(var1, "auction.menus.dynamic-counts.all-auctions", 0);
      int var18 = integer(var1, "auction.menus.dynamic-counts.own-auctions", 0);
      if (var30 <= 0) {
         var30 = integer(var1, "auction.menus.dynamic-counts.history-auctions", 0);
      }

      var4.put("%all_auctions%", String.valueOf(var17));
      var4.put("%own_auctions%", String.valueOf(var18));
      var4.put("%history_auctions%", String.valueOf(Math.min(27, Math.max(0, var30))));
      return var4;
   }

   private static String luckPermsPrimaryGroup(Object var0) {
      try {
         Class var1 = Class.forName("net.luckperms.api.LuckPermsProvider", true, var0.getClass().getClassLoader());
         Object var2 = GuiSkin490.invoke(var1.getMethod("get"), null, new Object[0]);
         Object var3 = invoke(var2, "getUserManager");
         Object var4 = invoke(var3, "getUser", invoke(var0, "getUniqueId"));
         if (var4 == null) {
            return "";
         }

         Object var5 = invoke(var4, "getPrimaryGroup");
         return var5 == null ? "" : String.valueOf(var5);
      } catch (Throwable var6) {
         return "";
      }
   }

   private static String normalizeRank(String var0) {
      if (var0 == null) {
         return "spieler";
      } else {
         String var1 = var0.toLowerCase(Locale.ROOT).replace("+", "plus").replace("_", "").replace("-", "").replace(" ", "");
         if (var1.equals("default")) {
            return "spieler";
         } else if (var1.equals("administrator")) {
            return "admin";
         } else if (var1.equals("dev")) {
            return "developer";
         } else if (var1.equals("modplus")) {
            return "moderatorplus";
         } else if (var1.equals("mod")) {
            return "moderator";
         } else if (var1.equals("supportplus")) {
            return "supporterplus";
         } else if (var1.equals("support")) {
            return "supporter";
         } else if (var1.equals("juniorsupporter")) {
            return "jrsupporter";
         } else if (var1.equals("youtube")) {
            return "youtuber";
         } else if (var1.equals("legende")) {
            return "legend";
         } else {
            return var1.equals("platinum") ? "platin" : var1;
         }
      }
   }

   private static int rankSlotsForGroup(String var0) {
      String var1 = normalizeRank(var0);
      if (var1.equals("op")) {
         return 100;
      } else if (var1.equals("admin") || var1.equals("developer")) {
         return 50;
      } else if (var1.equals("moderatorplus")
         || var1.equals("moderator")
         || var1.equals("supporterplus")
         || var1.equals("supporter")
         || var1.equals("jrsupporter")) {
         return 35;
      } else if (var1.equals("builder")) {
         return 30;
      } else if (var1.equals("streamer") || var1.equals("youtuber")) {
         return 25;
      } else if (var1.equals("legend") || var1.equals("platin")) {
         return 20;
      } else {
         return var1.equals("hero") ? 8 : 5;
      }
   }

   private static int historyCount(Object var0, Object var1) {
      try {
         String var2 = "auction.data.history." + invoke(var1, "getUniqueId");
         Object var3 = invoke(var0, "getConfigurationSection", var2);
         if (var3 == null) {
            return 0;
         }

         Object var4 = invoke(var3, "getKeys", false);
         return var4 instanceof Set ? Math.min(27, ((Set)var4).size()) : 0;
      } catch (Throwable var5) {
         return 0;
      }
   }

   private static String ampColor(String var0) {
      return var0 == null ? "" : var0.replace('§', '&');
   }

   private static void syncAndApplyItems(Object var0, Object var1, Object var2, String var3, Map<String, String> var4) {
      try {
         String var5 = "auction.menus.item-slots." + var3;
         Object var6 = invoke(var1, "getConfigurationSection", var5);
         if (var6 == null) {
            return;
         }

         Object var7 = invoke(var6, "getKeys", false);
         if (!(var7 instanceof Set)) {
            return;
         }

         boolean var8 = false;

         for (Object var10 : (Set)var7) {
            String var11 = String.valueOf(var10);
            String var12 = var5 + "." + var11;
            int var13 = integer(var1, var12 + ".slot", -1);
            if (var13 >= 0) {
               boolean var14 = bool(var1, var12 + ".clickable", false);
               Object var15 = invoke(var2, "getItem", var13);
               if (var15 != null) {
                  String var16 = "auction.menus." + var3 + ".items." + var11;
                  if (!contains(var1, var16 + ".Item")) {
                     set(var1, var16 + ".Item", String.valueOf(invoke(invoke(var15, "getType"), "name")));
                     var8 = true;
                  }

                  if (!contains(var1, var16 + ".Slot")) {
                     set(var1, var16 + ".Slot", var13);
                     var8 = true;
                  }

                  if (!contains(var1, var16 + ".Clickable")) {
                     set(var1, var16 + ".Clickable", var14);
                     var8 = true;
                  }

                  Object var17 = invoke(var15, "getItemMeta");
                  if (var17 != null) {
                     boolean var18 = false;

                     try {
                        var18 = Boolean.TRUE.equals(invoke(var17, "hasDisplayName"));
                     } catch (Throwable var25) {
                     }

                     if (var18 && !contains(var1, var16 + ".Title")) {
                        set(var1, var16 + ".Title", ampColor(String.valueOf(invoke(var17, "getDisplayName"))));
                        var8 = true;
                     }

                     boolean var19 = false;

                     try {
                        var19 = Boolean.TRUE.equals(invoke(var17, "hasLore"));
                     } catch (Throwable var24) {
                     }

                     if (var19 && !contains(var1, var16 + ".Lore")) {
                        Object var20 = invoke(var17, "getLore");
                        ArrayList var21 = new ArrayList();
                        if (var20 instanceof List) {
                           for (Object var23 : (List)var20) {
                              var21.add(ampColor(String.valueOf(var23)));
                           }
                        }

                        set(var1, var16 + ".Lore", var21);
                        var8 = true;
                     }
                  }

                  applyConfiguredItem(var1, var2, var16, var15, var13, var4);
               }
            }
         }

         if (var8) {
            invoke(var0, "saveConfig");
         }
      } catch (Throwable var26) {
         log(var0, "warning", "[Fix130] Item-Config " + var3 + ": " + var26.getClass().getSimpleName() + ": " + var26.getMessage());
      }
   }

   private static void applyConfiguredItem(Object var0, Object var1, String var2, Object var3, int var4, Map<String, String> var5) throws Exception {
      int var6 = integer(var0, var2 + ".Slot", var4);
      String var7 = string(var0, var2 + ".Item", "");
      Object var8 = var3;
      if (!var7.isEmpty()) {
         try {
            Class var9 = Class.forName("org.bukkit.Material", true, var3.getClass().getClassLoader());
            Enum var10 = Enum.valueOf(var9.asSubclass(Enum.class), var7.toUpperCase(Locale.ROOT));
            Class var11 = Class.forName("org.bukkit.inventory.ItemStack", true, var3.getClass().getClassLoader());
            Constructor var12 = var11.getConstructor(var9);
            var8 = var12.newInstance(var10);
         } catch (Throwable var15) {
            var8 = var3;
         }
      }

      Object var16 = invoke(var8, "getItemMeta");
      if (var16 != null) {
         String var17 = string(var0, var2 + ".Title", "");
         if (!var17.isEmpty()) {
            invoke(var16, "setDisplayName", color(replace(var17, var5)));
         }

         if (contains(var0, var2 + ".Lore")) {
            List var18 = stringList(var0, var2 + ".Lore");
            ArrayList var19 = new ArrayList();

            for (String var14 : var18) {
               var19.add(color(replace(var14, var5)));
            }

            invoke(var16, "setLore", var19);
         }

         invoke(var8, "setItemMeta", var16);
      }

      if (var6 != var4) {
         invoke(var1, "setItem", var4, null);
      }

      invoke(var1, "setItem", var6, var8);
   }

   private static void updateSlotInfo(Object var0, Object var1, Object var2, Object var3) throws Exception {
      byte var4 = 22;
      int var5 = integer(var1, "auction.menus.open-main.items.slot-info.Slot", var4);
      Object var6 = invoke(var2, "getItem", var5);
      if (var6 == null) {
         var6 = invoke(var2, "getItem", Integer.valueOf(var4));
      }

      if (var6 != null) {
         Object var7 = findAuctionModule(var0);
         Map var8 = placeholders(var0, var1, var3, var7);
         String var9 = "auction.menus.open-main.items.slot-info";
         String var10 = string(var1, var9 + ".Title", string(var1, "auction.menus.open-main.slot-info.title", "&eAuktions Anzahl Information"));
         List var11 = stringList(var1, var9 + ".Lore");
         if (var11.isEmpty()) {
            var11 = stringList(var1, "auction.menus.open-main.slot-info.lore");
         }

         if (var11.isEmpty()) {
            var11 = Arrays.asList(
               "&8► &fHier siehst du, wie sich deine",
               "   &e%total_slots% Auktions-Slots &fzusammensetzen.",
               "",
               "&8► &7&oAuktions-Slots durch...",
               "   &8• %rank_color%Rang: &7%rank_slots%",
               "   &8• &eMünzen: &7%coin_slots%",
               "   &8• &6Quest: &7%quest_slots%"
            );
         }

         ArrayList var12 = new ArrayList();

         for (String var14 : var11) {
            var12.add(color(replace(var14, var8)));
         }

         Object var15 = invoke(var6, "getItemMeta");
         if (var15 != null) {
            invoke(var15, "setDisplayName", color(replace(var10, var8)));
            invoke(var15, "setLore", var12);
            invoke(var6, "setItemMeta", var15);
            invoke(var2, "setItem", var5, var6);
         }
      }
   }

   private static void forceHead(Object var0, Object var1, Object var2, int var3, String var4) {
      try {
         String var5 = string(var1, var4, "");
         if (var5.isEmpty()) {
            return;
         }

         Object var6 = invoke(var2, "getItem", var3);
         if (var6 == null) {
            return;
         }

         try {
            Class var17 = Class.forName("de.maxzwo.tpodcore.HeadValueCompat", true, var0.getClass().getClassLoader());
            GuiSkin490.invoke(var17.getMethod("apply", Object.class, String.class), null, new Object[]{var6, var5});
            invoke(var2, "setItem", var3, var6);
            return;
         } catch (Throwable var15) {
            String var7 = extractTextureUrl(var5);
            if (var7 == null || var7.isEmpty()) {
               return;
            }

            Object var8 = invoke(var6, "getItemMeta");
            if (var8 == null) {
               return;
            }

            Class var9 = Class.forName("org.bukkit.Bukkit", true, var0.getClass().getClassLoader());
            Object var10 = null;

            for (Method var14 : var9.getMethods()) {
               if (var14.getName().equals("createPlayerProfile") && var14.getParameterCount() == 1 && var14.getParameterTypes()[0] == UUID.class) {
                  var10 = GuiSkin490.invoke(var14, null, new Object[]{UUID.randomUUID()});
                  break;
               }
            }

            if (var10 == null) {
               return;
            }

            Object var18 = invoke(var10, "getTextures");
            invoke(var18, "setSkin", new URL(var7));
            invoke(var10, "setTextures", var18);
            Method var19 = findCompatible(var8.getClass(), "setPlayerProfile", new Object[]{var10});
            if (var19 == null) {
               return;
            }

            GuiSkin490.invoke(var19, var8, new Object[]{var10});
            invoke(var6, "setItemMeta", var8);
            invoke(var2, "setItem", var3, var6);
         }
      } catch (Throwable var16) {
      }
   }

   private static String extractTextureUrl(String var0) {
      try {
         String var1 = new String(Base64.getDecoder().decode(var0.trim()), StandardCharsets.UTF_8);
         int var2 = var1.indexOf("\"url\"");
         if (var2 < 0) {
            return null;
         }

         var2 = var1.indexOf(58, var2);
         if (var2 < 0) {
            return null;
         }

         int var3 = var1.indexOf(34, var2 + 1);
         if (var3 < 0) {
            return null;
         }

         int var4 = var1.indexOf(34, var3 + 1);
         return var4 < 0 ? null : var1.substring(var3 + 1, var4).replace("\\/", "/");
      } catch (Throwable var5) {
         return null;
      }
   }

   private static Object findAuctionModuleForPlayer(Object var0, Object var1) {
      try {
         ClassLoader var2 = var0.getClass().getClassLoader();
         Class var3 = Class.forName("org.bukkit.event.HandlerList", true, var2);
         Class var4 = Class.forName("org.bukkit.plugin.Plugin", true, var2);
         Object var5 = GuiSkin490.invoke(var3.getMethod("getRegisteredListeners", var4), null, new Object[]{var0});
         Object var6 = var1 == null ? null : invoke(var1, "getUniqueId");
         Object var7 = null;
         int var8 = Array.getLength(var5);

         for (int var9 = 0; var9 < var8; var9++) {
            Object var10 = Array.get(var5, var9);
            Object var11 = invoke(var10, "getListener");
            if (var11 != null && var11.getClass().getName().equals("de.maxzwo.tpodcore.AuctionModule")) {
               var7 = var11;
               if (var6 != null) {
                  try {
                     Field var12 = var11.getClass().getDeclaredField("activeInventory");
                     var12.setAccessible(true);
                     Object var13 = ((Map)var12.get(var11)).get(var6);
                     if (var13 != null) {
                        return var11;
                     }

                     Field var14 = var11.getClass().getDeclaredField("activeMenu");
                     var14.setAccessible(true);
                     Object var15 = ((Map)var14.get(var11)).get(var6);
                     if (var15 != null) {
                        return var11;
                     }
                  } catch (Throwable var16) {
                  }
               }
            }
         }

         return var7;
      } catch (Throwable var17) {
         return null;
      }
   }

   private static Object findAuctionModule(Object var0) {
      return findAuctionModuleForPlayer(var0, null);
   }

   private static String coreRankColor(Object var0, Object var1, String var2) {
      try {
         Method var3 = findCompatible(var0.getClass(), "rankColoredName", new Object[]{var1});
         if (var3 == null) {
            return null;
         }

         String var4 = String.valueOf(GuiSkin490.invoke(var3, var0, new Object[]{var1}));
         int var5 = var4.lastIndexOf(var2);
         if (var5 <= 0) {
            return null;
         }

         String var6 = ampColor(var4.substring(0, var5));
         String var7 = firstColorCode(var6);
         return var7 != null && !var7.isEmpty() ? var7 : null;
      } catch (Throwable var8) {
         return null;
      }
   }

   private static long parseFormattedLong(String var0) {
      if (var0 == null) {
         return 0L;
      }

      try {
         return Long.parseLong(var0.replace(".", "").replace(",", "").replace(" ", "").trim());
      } catch (Throwable var2) {
         return 0L;
      }
   }

   private static String formatMaybeNumber(String var0) {
      long var1 = parseFormattedLong(var0);
      return var1 <= 0L && var0 != null && !var0.trim().matches("[0., ]+") ? var0 : String.format(Locale.GERMANY, "%,d", var1);
   }

   private static String luckPermsPrefix(Object var0) {
      try {
         Class var1 = Class.forName("net.luckperms.api.LuckPermsProvider", true, var0.getClass().getClassLoader());
         Object var2 = GuiSkin490.invoke(var1.getMethod("get"), null, new Object[0]);
         Object var3 = invoke(var2, "getUserManager");
         Object var4 = invoke(var3, "getUser", invoke(var0, "getUniqueId"));
         if (var4 == null) {
            return "";
         }

         Object var5 = invoke(var4, "getCachedData");
         Object var6 = invoke(var5, "getMetaData");
         Object var7 = invoke(var6, "getPrefix");
         return var7 == null ? "" : ampColor(String.valueOf(var7));
      } catch (Throwable var8) {
         return "";
      }
   }

   private static String rankColorFromPrefix(String var0) {
      if (var0 == null) {
         return null;
      }

      var0 = ampColor(var0);
      String var1 = null;

      for (int var2 = 0; var2 + 1 < var0.length(); var2++) {
         if (var0.charAt(var2) == '&') {
            char var3 = Character.toLowerCase(var0.charAt(var2 + 1));
            if ("0123456789abcdef".indexOf(var3) >= 0) {
               String var4 = "&" + var3;
               var1 = var4;
               if (var3 != '7' && var3 != '8' && var3 != 'f') {
                  return var4;
               }
            } else if (var3 == 'x' && var2 + 13 < var0.length()) {
               return var0.substring(var2, var2 + 14);
            }
         }
      }

      return var1;
   }

   private static String firstColorCode(String var0) {
      if (var0 == null) {
         return null;
      }

      var0 = ampColor(var0);

      for (int var1 = 0; var1 + 1 < var0.length(); var1++) {
         if (var0.charAt(var1) == '&') {
            char var2 = Character.toLowerCase(var0.charAt(var1 + 1));
            if ("0123456789abcdef".indexOf(var2) >= 0) {
               return "&" + var2;
            }

            if (var2 == 'x' && var1 + 13 < var0.length()) {
               return var0.substring(var1, var1 + 14);
            }
         }
      }

      return null;
   }

   private static String prettyRank(String var0) {
      if (var0 == null || var0.isEmpty()) {
         return "Spieler";
      } else {
         return var0.equalsIgnoreCase("default") ? "Spieler" : Character.toUpperCase(var0.charAt(0)) + var0.substring(1);
      }
   }

   private static String replace(String var0, Map<String, String> var1) {
      if (var0 == null) {
         return "";
      }

      for (Entry var3 : var1.entrySet()) {
         var0 = var0.replace((CharSequence)var3.getKey(), (CharSequence)var3.getValue());
      }

      return var0;
   }

   private static String stripColor(String var0) {
      return var0 == null ? "" : var0.replaceAll("(?i)§[0-9A-FK-ORX]", "");
   }

   private static String color(String var0) {
      try {
         Class var1 = Class.forName("org.bukkit.ChatColor");
         Method var2 = var1.getMethod("translateAlternateColorCodes", char.class, String.class);
         return String.valueOf(GuiSkin490.invoke(var2, null, new Object[]{'&', var0 == null ? "" : var0}));
      } catch (Throwable var3) {
         return var0 == null ? "" : var0.replace('&', '§');
      }
   }

   private static void setIfMissing(Object var0, String var1, Object var2) throws Exception {
      if (!contains(var0, var1)) {
         set(var0, var1, var2);
      }
   }

   private static boolean contains(Object var0, String var1) {
      try {
         Object var2 = invoke(var0, "contains", var1);
         return Boolean.TRUE.equals(var2);
      } catch (Throwable var3) {
         return false;
      }
   }

   private static void set(Object var0, String var1, Object var2) throws Exception {
      invoke(var0, "set", var1, var2);
   }

   private static String string(Object var0, String var1, String var2) {
      try {
         Object var3 = invoke(var0, "getString", var1, var2);
         return var3 == null ? var2 : String.valueOf(var3);
      } catch (Throwable var6) {
         try {
            Object var4 = invoke(var0, "getString", var1);
            return var4 == null ? var2 : String.valueOf(var4);
         } catch (Throwable var5) {
            return var2;
         }
      }
   }

   private static List<String> stringList(Object var0, String var1) {
      try {
         Object var2 = invoke(var0, "getStringList", var1);
         return var2 instanceof List ? new ArrayList<>((List)var2) : new ArrayList<>();
      } catch (Throwable var3) {
         return new ArrayList<>();
      }
   }

   private static int integer(Object var0, String var1, int var2) {
      try {
         Object var3 = invoke(var0, "getInt", var1, var2);
         return ((Number)var3).intValue();
      } catch (Throwable var4) {
         return var2;
      }
   }

   private static boolean bool(Object var0, String var1, boolean var2) {
      try {
         Object var3 = invoke(var0, "getBoolean", var1, var2);
         return Boolean.TRUE.equals(var3);
      } catch (Throwable var4) {
         return var2;
      }
   }

   private static Object invokeDeclared(Object var0, String var1, Object... var2) throws Exception {
      var2 = FriendChat482.before(var0, var1, var2);
      Class var3 = var0.getClass();

      Method var4;
      for (var4 = null; var3 != null && var4 == null; var3 = var3.getSuperclass()) {
         for (Method var8 : var3.getDeclaredMethods()) {
            if (var8.getName().equals(var1) && compatible(var8.getParameterTypes(), var2)) {
               var4 = var8;
               break;
            }
         }
      }

      if (var4 == null) {
         throw new NoSuchMethodException(var1);
      }

      var4.setAccessible(true);
      return GuiSkin490.invoke(var4, var0, var2);
   }

   private static Object invoke(Object var0, String var1, Object... var2) throws Exception {
      var2 = FriendChat482.before(var0, var1, var2);
      if (var0 == null) {
         throw new NullPointerException(var1);
      }

      Method var3 = findCompatible(var0.getClass(), var1, var2);
      if (var3 == null) {
         throw new NoSuchMethodException(var0.getClass().getName() + "." + var1);
      }

      var3.setAccessible(true);
      return GuiSkin490.invoke(var3, var0, var2);
   }

   private static Method findCompatible(Class<?> var0, String var1, Object[] var2) {
      for (Method var6 : var0.getMethods()) {
         if (var6.getName().equals(var1) && compatible(var6.getParameterTypes(), var2)) {
            return var6;
         }
      }

      for (Method var10 : var0.getDeclaredMethods()) {
         if (var10.getName().equals(var1) && compatible(var10.getParameterTypes(), var2)) {
            return var10;
         }
      }

      return null;
   }

   private static boolean compatible(Class<?>[] var0, Object[] var1) {
      if (var0.length != (var1 == null ? 0 : var1.length)) {
         return false;
      }

      for (int var2 = 0; var2 < var0.length; var2++) {
         if (var1[var2] != null) {
            Class var3 = box(var0[var2]);
            if (!var3.isAssignableFrom(var1[var2].getClass())) {
               return false;
            }
         }
      }

      return true;
   }

   private static Class<?> box(Class<?> var0) {
      if (!var0.isPrimitive()) {
         return var0;
      } else if (var0 == int.class) {
         return Integer.class;
      } else if (var0 == long.class) {
         return Long.class;
      } else if (var0 == boolean.class) {
         return Boolean.class;
      } else if (var0 == char.class) {
         return Character.class;
      } else if (var0 == byte.class) {
         return Byte.class;
      } else if (var0 == short.class) {
         return Short.class;
      } else if (var0 == float.class) {
         return Float.class;
      } else {
         return var0 == double.class ? Double.class : var0;
      }
   }

   private static void log(Object var0, String var1, String var2) {
      try {
         Object var3 = invoke(var0, "getLogger");
         invoke(var3, var1, var2);
      } catch (Throwable var4) {
      }
   }
}
