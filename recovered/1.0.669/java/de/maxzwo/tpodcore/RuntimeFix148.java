package de.maxzwo.tpodcore;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;

public final class RuntimeFix148 {
   private static final List<Object> KEEP = new ArrayList<>();

   private RuntimeFix148() {
   }

   public static void start(Object var0) {
      try {
         migrateConfigOnce(var0);
         RuntimeFix146.start(var0);
         register(var0, "org.bukkit.event.inventory.InventoryOpenEvent", "MONITOR", var1 -> patchOpen(var0, var1));
         register(var0, "org.bukkit.event.inventory.InventoryClickEvent", "HIGHEST", var1 -> patchClick(var0, var1));
         register(var0, "org.bukkit.event.inventory.InventoryCloseEvent", "MONITOR", var1 -> patchClose(var0, var1));
         log(var0, "[Fix148] Auction-Feinschliff aktiv (History/Main/Own/Sort/Slotkauf).");
      } catch (Throwable var2) {
         log(var0, "[Fix148] Startfehler: " + root(var2));
      }
   }

   private static void migrateConfigOnce(Object var0) throws Exception {
      Object var1 = call(var0, "getConfig");
      String var2 = "internal.migrations.1_0_148";
      boolean var3 = false;

      try {
         var3 = (Boolean)call(var1, "getBoolean", var2, false);
      } catch (Throwable var5) {
      }

      if (!var3) {
         setCfg(var1, "auction.menus.category-item.text-02", "&8• &b&oIm Moment ausgewählt!");
         setCfg(var1, "auction.menus.own-tab.text-01", "&8• &b&oIm Moment ausgewählt!");
         setCfg(var1, "auction.menus.own-tab.text-03", "   &7&oKategorie aufzulisten.");
         setCfg(var1, "auction.menus.sort-item.text-02", "&7► &bErstelldatum");
         setCfg(var1, "auction.menus.sort-item.text-03", "&8• &7Erstelldatum");
         setCfg(var1, "auction.menus.sort-item.text-04", "&7► &bAblaufdatum");
         setCfg(var1, "auction.menus.sort-item.text-05", "&8• &7Ablaufdatum");
         setCfg(var1, "auction.menus.sort-item.text-06", "&7► &bHöchster Preis");
         setCfg(var1, "auction.menus.sort-item.text-07", "&8• &7Höchster Preis");
         setCfg(var1, "auction.menus.sort-item.text-08", "&7► &bNiedrigster Preis");
         setCfg(var1, "auction.menus.sort-item.text-09", "&8• &7Niedrigster Preis");
         String var4 = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNGFhM2RjMmQ0NWQzMjc5ZGI3ZGYzZjY5M2Y3YzQ5M2RkMWIyOGE0NmE3ZWZmYmMxMmQ0ZjZjZDhiNDE5MDZjZCJ9fX0=";
         setCfg(var1, "auction.menus.open-history.head-values.history", var4);
         setCfg(var1, "auction.menus.open-history.items.info.HeadValue", var4);
         setCfg(var1, "auction.menus.open-history.items.empty.Slot", 31);
         setCfg(var1, "auction.menus.item-slots.open-history.empty-info.slot", 31);
         setCfg(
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
               "    &7&osobald der Ertrag abgeholt wurde."
            )
         );
         setCfg(
            var1,
            "auction.menus.open-main.items.buy-slot.Lore",
            Arrays.asList(
               "&8► &fKlicke hier, um einen weiteren",
               " &bAuktions-Slot &fzu kaufen.",
               "",
               "&8► &fDu kannst dann insgesamt",
               "  &b%next_total_slots% Auktionen &ferstellen.",
               "",
               "&8• &fPreis: &e&o%slot_price% ⛂"
            )
         );
         setCfg(var1, "auction.menus.open-slot-purchase.items.info.Lore", Collections.emptyList());
         setCfg(var1, "auction.menus.open-main.items.all-auctions.Title", "&6Alle Auktionen &8<&e%all_auctions% Auktionen&8>");
         setCfg(
            var1,
            "auction.menus.open-main.items.all-auctions.Lore",
            Arrays.asList("&8► &fKlicke hier, um alle Auktionen", "  &fdes gesamten Servers", "  &fzu sehen.")
         );
         setCfg(var1, "auction.menus.open-main.items.own-auctions.Title", "&aEigene Auktionen &8<&e%own_auctions% Auktionen&8>");
         setCfg(
            var1,
            "auction.menus.open-main.items.own-auctions.Lore",
            Arrays.asList(
               "&8► &fKlicke hier, um deine Auktionen",
               "  &fzu sehen.",
               "",
               "&8[&b&lℹ&8] &7&oIn diesem Menü kannst du den",
               "  &7&oErtrag deiner Auktion abholen,",
               "  &7&osobald diese verkauft ist."
            )
         );
         setCfg(var1, "auction.menus.item-slots.open-own.expired.slot", 3);
         setCfg(var1, "auction.menus.item-slots.open-own.sold.slot", 5);
         setCfg(var1, "auction.menus.open-own.items.expired.Slot", 3);
         setCfg(var1, "auction.menus.open-own.items.sold.Slot", 5);
         setCfg(var1, "auction.menus.open-own.items.active.Title", "&bAktive Auktionen &8<&e%count% Auktionen&8>");
         setCfg(var1, "auction.menus.open-own.items.active.Lore", Arrays.asList("&8► &fHier sind alle deine Auktionen,", "   &fdie im Moment noch laufen."));
         setCfg(var1, "auction.menus.open-own.items.expired.Title", "&eVerfallene Auktionen &8<&e%count% Auktionen&8>");
         setCfg(var1, "auction.menus.open-own.items.expired.Lore", Arrays.asList("&8► &fHier sind alle deine Auktionen,", "   &fdie abgelaufen sind."));
         setCfg(var1, "auction.menus.open-own.items.sold.Title", "&aVerkaufte Auktionen &8<&e%count% Auktionen&8>");
         setCfg(var1, "auction.menus.open-own.items.sold.Lore", Arrays.asList("&8► &fHier sind alle deine Auktionen,", "   &fdie gekauft wurden."));
         setCfg(var1, "auction.menus.open-own.items.deleted.Title", "&cGelöschte Auktionen &8<&c%count% Auktionen&8>");
         setCfg(
            var1, "auction.menus.open-own.items.deleted.Lore", Arrays.asList("&8► &fHier sind alle deine Auktionen,", "   &fdie von Teamlern gelöscht wurden.")
         );
         setCfg(var1, var2, true);
         call(var0, "saveConfig");
      }
   }

   private static void setCfg(Object var0, String var1, Object var2) throws Exception {
      call(var0, "set", var1, var2);
   }

   private static void patchOpen(Object var0, Object var1) throws Exception {
      Object var2 = call(var1, "getPlayer");
      Object var3 = call(var1, "getInventory");
      Object var4 = auctionModule(var0);
      if (var4 != null && var2 != null && var3 != null) {
         String var5 = activeMenu(var4, var2);
         if (var5 != null) {
            switch (var5.toLowerCase(Locale.ROOT)) {
               case "main":
                  patchMain(var0, var4, var2, var3);
                  break;
               case "history":
                  patchHistory(var0, var4, var2, var3);
                  break;
               case "own":
                  patchOwn(var0, var4, var2, var3);
                  break;
               case "all":
                  patchAll(var0, var4, var2, var3);
                  break;
               case "slotbuy":
                  patchSlotBuy(var0, var4, var2, var3);
            }
         }
      }
   }

   private static void patchMain(Object var0, Object var1, Object var2, Object var3) throws Exception {
      Object var4 = call(var0, "getConfig");
      Map var5 = placeholders(var0, var1, var2);
      String var6 = String.valueOf(call(var2, "getUniqueId"));
      int var7 = countOwner(var0, var6, "ACTIVE") + countOwner(var0, var6, "SOLD") + countOwner(var0, var6, "EXPIRED") + countOwner(var0, var6, "DELETED");
      int var8 = historyCount(var0, var6);
      int var9 = activeCount(var0);
      var5.put("%own_auctions%", String.valueOf(var7));
      var5.put("%history_auctions%", String.valueOf(var8));
      var5.put("%all_auctions%", String.valueOf(var9));
      patchMainHead(var0, var4, var3, "all-auctions", "all-auctions", var5);
      patchMainHead(var0, var4, var3, "own-auctions", "own-auctions", var5);
      patchMainHead(var0, var4, var3, "history", "history", var5);
      int var10 = cfgInt(var4, "auction.menus.open-main.items.buy-slot.Slot", 23);
      if (valid(var3, var10)) {
         String var11 = replace(cfgString(var4, "auction.menus.open-main.items.buy-slot.Title", "&bWeiteren Auktions-Slot kaufen"), var5);
         List var12 = replace(cfgList(var4, "auction.menus.open-main.items.buy-slot.Lore"), var5);
         setItem(var3, var10, makeItem(var0, "BEACON", var11, var12, 1, false));
      }
   }

   private static void patchMainHead(Object var0, Object var1, Object var2, String var3, String var4, Map<String, String> var5) throws Exception {
      int var6 = cfgInt(var1, "auction.menus.open-main.items." + var3 + ".Slot", -1);
      if (valid(var2, var6)) {
         String var7 = replace(cfgString(var1, "auction.menus.open-main.items." + var3 + ".Title", ""), var5);
         List var8 = replace(cfgList(var1, "auction.menus.open-main.items." + var3 + ".Lore"), var5);
         String var9 = normalizeHead(cfgString(var1, "auction.menus.open-main.head-values." + var4, ""));
         setItem(var2, var6, makeHead(var0, var9, var7, var8));
      }
   }

   private static void patchHistory(Object var0, Object var1, Object var2, Object var3) throws Exception {
      Object var4 = call(var0, "getConfig");

      for (int var5 = 0; var5 < size(var3); var5++) {
         Object var6 = getItem(var3, var5);
         if (var6 != null && "BARRIER".equals(typeName(var6))) {
            clearSlot(var3, var5);
         }
      }

      String var12 = String.valueOf(call(var2, "getUniqueId"));
      if (historyCount(var0, var12) == 0 && valid(var3, 31)) {
         String var13 = cfgString(var4, "auction.menus.open-history.items.empty.Title", "&cKeine Auktion gefunden...");
         setItem(var3, 31, makeItem(var0, "BARRIER", var13, Collections.emptyList(), 1, false));
      }

      int var14 = cfgInt(var4, "auction.menus.open-history.items.info.Slot", 4);
      if (valid(var3, var14)) {
         String var7 = normalizeHead(
            cfgString(var4, "auction.menus.open-history.items.info.HeadValue", cfgString(var4, "auction.menus.open-history.head-values.history", ""))
         );
         String var8 = cfgString(var4, "auction.menus.open-history.items.info.Title", "&eAuktionshistorie");
         ArrayList var9 = new ArrayList<>(cfgList(var4, "auction.menus.open-history.items.info.Lore"));

         for (int var10 = 0; var10 < var9.size(); var10++) {
            String var11 = (String)var9.get(var10);
            if (var11.contains("sobald der Ertrag abgeholt wurde.")) {
               var9.set(var10, "    &7&osobald der Ertrag abgeholt wurde.");
            }
         }

         setItem(var3, var14, makeHead(var0, var7, var8, var9));
      }
   }

   private static void patchOwn(Object var0, Object var1, Object var2, Object var3) throws Exception {
      Object var4 = call(var0, "getConfig");
      String var5 = String.valueOf(call(var2, "getUniqueId"));
      String var6 = activeState(var1, var2);
      if (var6 == null) {
         var6 = "Aktiv";
      }

      int var7 = countOwner(var0, var5, "ACTIVE");
      int var8 = countOwner(var0, var5, "EXPIRED");
      int var9 = countOwner(var0, var5, "SOLD");
      int var10 = countOwner(var0, var5, "DELETED");
      int var11 = cfgInt(var4, "auction.menus.item-slots.open-own.active.slot", 2);
      int var12 = cfgInt(var4, "auction.menus.item-slots.open-own.expired.slot", 3);
      int var13 = cfgInt(var4, "auction.menus.item-slots.open-own.sold.slot", 5);
      int var14 = cfgInt(var4, "auction.menus.item-slots.open-own.deleted.slot", 6);
      setOwnTab(var0, var4, var3, var11, "BEACON", "active", "Aktiv", var7, var6, true);
      setOwnTab(var0, var4, var3, var12, var8 > 0 ? "CLOCK" : "GRAY_TERRACOTTA", "expired", "Verfallen", var8, var6, false);
      setOwnTab(var0, var4, var3, var13, var9 > 0 ? "EMERALD_BLOCK" : "GRAY_TERRACOTTA", "sold", "Verkauft", var9, var6, false);
      setOwnTab(var0, var4, var3, var14, "GRAY_TERRACOTTA", "deleted", "Gelöscht", var10, var6, false);
      int var15 = cfgInt(var4, "auction.menus.item-slots.open-own.back.slot", 0);
      if (valid(var3, var15)) {
         setItem(
            var3,
            var15,
            makeItem(
               var0, "SPRUCE_DOOR", cfgString(var4, "auction.menus.open-own.items.back.Title", "&cZurück zur Übersicht"), Collections.emptyList(), 1, false
            )
         );
      }

      for (int var16 = 18; var16 <= 44 && var16 < size(var3); var16++) {
         Object var17 = getItem(var3, var16);
         if (var17 != null && "BARRIER".equals(typeName(var17))) {
            String var18 = displayNamePlain(var17);
            setItem(
               var3,
               var16,
               makeItem(var0, "BARRIER", var18 != null && !var18.isBlank() ? var18 : "&cKeine Auktion gefunden...", Collections.emptyList(), 1, false)
            );
         }
      }
   }

   private static void setOwnTab(Object var0, Object var1, Object var2, int var3, String var4, String var5, String var6, int var7, String var8, boolean var9) throws Exception {
      if (valid(var2, var3)) {
         String var10 = switch (var5) {
            case "active" -> "&bAktive Auktionen &8<&e%count% Auktionen&8>";
            case "expired" -> "&eVerfallene Auktionen &8<&e%count% Auktionen&8>";
            case "sold" -> "&aVerkaufte Auktionen &8<&e%count% Auktionen&8>";
            default -> "&cGelöschte Auktionen &8<&c%count% Auktionen&8>";
         };
         String var15 = cfgString(var1, "auction.menus.open-own.items." + var5 + ".Title", var10).replace("%count%", String.valueOf(var7));
         ArrayList var16 = new ArrayList<>(cfgList(var1, "auction.menus.open-own.items." + var5 + ".Lore"));
         if (var16.isEmpty()) {
            switch (var5) {
               case "active":
                  var16.add("&8► &fHier sind alle deine Auktionen,");
                  var16.add("   &fdie im Moment noch laufen.");
                  break;
               case "expired":
                  var16.add("&8► &fHier sind alle deine Auktionen,");
                  var16.add("   &fdie abgelaufen sind.");
                  break;
               case "sold":
                  var16.add("&8► &fHier sind alle deine Auktionen,");
                  var16.add("   &fdie gekauft wurden.");
                  break;
               default:
                  var16.add("&8► &fHier sind alle deine Auktionen,");
                  var16.add("   &fdie von Teamlern gelöscht wurden.");
            }
         }

         var16.add("");
         boolean var17 = var8.equalsIgnoreCase(var6);
         if (var17) {
            var16.add("&8• &b&oIm Moment ausgewählt!");
         } else {
            var16.add("&8► &7&oKlicke, um die Items dieser");
            var16.add("   &7&oKategorie aufzulisten.");
         }

         int var18 = Math.max(1, Math.min(64, var7));
         setItem(var2, var3, makeItem(var0, var4, var15, var16, var18, var9 && var17));
      }
   }

   private static void patchAll(Object var0, Object var1, Object var2, Object var3) throws Exception {
      Object var4 = call(var0, "getConfig");
      int var5 = cfgInt(var4, "auction.menus.item-slots.open-all.back.slot", 0);
      if (valid(var3, var5)) {
         setItem(
            var3,
            var5,
            makeItem(var0, "SPRUCE_DOOR", cfgString(var4, "auction.menus.open-all.text-01", "&cZurück zur Übersicht"), Collections.emptyList(), 1, false)
         );
      }

      int var6 = cfgInt(var4, "auction.menus.item-slots.open-all.sort.slot", 50);
      if (valid(var3, var6)) {
         int var7 = sortMode(var1, var2);
         String[] var8 = new String[]{"Erstelldatum", "Ablaufdatum", "Höchster Preis", "Niedrigster Preis"};
         ArrayList var9 = new ArrayList();

         for (int var10 = 0; var10 < var8.length; var10++) {
            var9.add(var10 == var7 ? "&7► &b" + var8[var10] : "&8• &7" + var8[var10]);
         }

         setItem(var3, var6, makeItem(var0, "ANVIL", cfgString(var4, "auction.menus.sort-item.text-01", "&eSortiere Auktionen nach.."), var9, 1, false));
      }
   }

   private static void patchSlotBuy(Object var0, Object var1, Object var2, Object var3) throws Exception {
      Object var4 = call(var0, "getConfig");
      Map var5 = placeholders(var0, var1, var2);
      int var6 = cfgInt(var4, "auction.menus.item-slots.open-slot-purchase.info.slot", 2);
      if (valid(var3, var6)) {
         String var7 = cfgString(var4, "auction.menus.open-slot-purchase.items.info.Title", "&bEin weiterer Auktions-Slot");
         setItem(var3, var6, makeItem(var0, "BEACON", var7, Collections.emptyList(), 1, false));
      }

      int var11 = cfgInt(var4, "auction.menus.item-slots.open-slot-purchase.cancel.slot", 0);
      if (valid(var3, var11)) {
         setItem(
            var3,
            var11,
            makeItem(
               var0, "RED_DYE", cfgString(var4, "auction.menus.open-slot-purchase.items.cancel.Title", "&cKauf abbrechen"), Collections.emptyList(), 1, false
            )
         );
      }

      int var8 = cfgInt(var4, "auction.menus.item-slots.open-slot-purchase.buy.slot", 4);
      if (valid(var3, var8)) {
         String var9 = cfgString(var4, "auction.menus.open-slot-purchase.items.buy.Title", "&aAuktions-Slot kaufen");
         List var10 = replace(cfgList(var4, "auction.menus.open-slot-purchase.items.buy.Lore"), var5);
         setItem(var3, var8, makeItem(var0, "LIME_DYE", var9, var10, 1, false));
      }
   }

   private static void patchClick(Object var0, Object var1) throws Exception {
      Object var2 = call(var1, "getWhoClicked");
      Object var3 = auctionModule(var0);
      if (var3 != null && var2 != null) {
         String var4 = activeMenu(var3, var2);
         if (var4 != null) {
            int var5 = ((Number)call(var1, "getRawSlot")).intValue();
            if ("slotbuy".equalsIgnoreCase(var4)) {
               if (var5 == 0) {
                  call(var1, "setCancelled", true);
                  playClick(var2);
                  invokePrivate(var3, "openMain", var2);
               } else if (var5 == 4) {
                  call(var1, "setCancelled", true);
                  if ("slotbuy".equalsIgnoreCase(activeMenu(var3, var2))) {
                     playClick(var2);
                     callStatic(RuntimeFix138.class, "purchaseSlot", var0, var3, var2);
                  }
               }
            } else {
               if ("own".equalsIgnoreCase(var4)) {
                  if (var5 == 3) {
                     call(var1, "setCancelled", true);
                     playClick(var2);
                     invokePrivate2(var3, "openOwn", var2, "Verfallen");
                  } else if (var5 == 5) {
                     call(var1, "setCancelled", true);
                     playClick(var2);
                     invokePrivate2(var3, "openOwn", var2, "Verkauft");
                  }
               }
            }
         }
      }
   }

   private static void patchClose(Object var0, Object var1) throws Exception {
      Object var2 = call(var1, "getPlayer");
      Object var3 = auctionModule(var0);
      if (var3 != null && var2 != null) {
         try {
            Field var4 = var3.getClass().getDeclaredField("sortMode");
            var4.setAccessible(true);
            Map var5 = (Map)var4.get(var3);
            var5.put(call(var2, "getUniqueId"), 0);
         } catch (Throwable var6) {
         }
      }
   }

   private static Map<String, String> placeholders(Object var0, Object var1, Object var2) {
      try {
         return new HashMap<>((Map<? extends String, ? extends String>)callStatic(RuntimeFix138.class, "placeholders", var0, var1, var2));
      } catch (Throwable var4) {
         return new HashMap<>();
      }
   }

   private static int countOwner(Object var0, String var1, String var2) {
      try {
         return ((Number)callStatic(RuntimeFix138.class, "countOwner", var0, var1, var2)).intValue();
      } catch (Throwable var4) {
         return 0;
      }
   }

   private static int historyCount(Object var0, String var1) {
      try {
         return callStatic(RuntimeFix138.class, "historyRecords", var0, var1) instanceof Collection var3 ? var3.size() : 0;
      } catch (Throwable var4) {
         return 0;
      }
   }

   private static int activeCount(Object var0) {
      try {
         return callStatic(RuntimeFix138.class, "statusRecords", var0, "ACTIVE") instanceof Collection var2 ? var2.size() : 0;
      } catch (Throwable var3) {
         return 0;
      }
   }

   private static int sortMode(Object var0, Object var1) {
      try {
         Field var2 = var0.getClass().getDeclaredField("sortMode");
         var2.setAccessible(true);
         Map var3 = (Map)var2.get(var0);
         return var3.get(call(var1, "getUniqueId")) instanceof Number var5 ? var5.intValue() : 0;
      } catch (Throwable var6) {
         return 0;
      }
   }

   private static Object auctionModule(Object var0) throws Exception {
      Object var1 = call(var0, "getCommand", "auction");
      return var1 == null ? null : call(var1, "getExecutor");
   }

   private static String activeMenu(Object var0, Object var1) throws Exception {
      Field var2 = var0.getClass().getDeclaredField("activeMenu");
      var2.setAccessible(true);
      Map var3 = (Map)var2.get(var0);
      return (String)var3.get(call(var1, "getUniqueId"));
   }

   private static String activeState(Object var0, Object var1) throws Exception {
      Field var2 = var0.getClass().getDeclaredField("activeState");
      var2.setAccessible(true);
      Map var3 = (Map)var2.get(var0);
      return (String)var3.get(call(var1, "getUniqueId"));
   }

   private static Object makeItem(Object var0, String var1, String var2, List<String> var3, int var4, boolean var5) throws Exception {
      return GuiSkin490.icon(callStatic(RuntimeFix146.class, "makeItem", var0, var1, var2, var3, var4, var5), "de/maxzwo/tpodcore/RuntimeFix148", -1);
   }

   private static Object makeHead(Object var0, String var1, String var2, List<String> var3) throws Exception {
      return callStatic(RuntimeFix146.class, "makeHead", var0, var1, var2, var3);
   }

   private static void setItem(Object var0, int var1, Object var2) throws Exception {
      call(var0, "setItem", var1, var2);
   }

   private static Object getItem(Object var0, int var1) throws Exception {
      return call(var0, "getItem", var1);
   }

   private static void clearSlot(Object var0, int var1) throws Exception {
      call(var0, "setItem", var1, null);
   }

   private static int size(Object var0) throws Exception {
      return ((Number)call(var0, "getSize")).intValue();
   }

   private static boolean valid(Object var0, int var1) throws Exception {
      return var1 >= 0 && var1 < size(var0);
   }

   private static String typeName(Object var0) {
      try {
         return String.valueOf(call(call(var0, "getType"), "name"));
      } catch (Throwable var2) {
         return "";
      }
   }

   private static String displayNamePlain(Object var0) {
      try {
         Object var1 = call(var0, "getItemMeta");
         Object var2 = call(var1, "getDisplayName");
         return var2 == null ? "" : String.valueOf(var2);
      } catch (Throwable var3) {
         return "";
      }
   }

   private static String cfgString(Object var0, String var1, String var2) {
      try {
         Object var3 = call(var0, "getString", var1, var2);
         return var3 == null ? var2 : String.valueOf(var3);
      } catch (Throwable var4) {
         return var2;
      }
   }

   private static List<String> cfgList(Object var0, String var1) {
      try {
         return call(var0, "getStringList", var1) instanceof List var3 ? var3 : Collections.emptyList();
      } catch (Throwable var4) {
         return Collections.emptyList();
      }
   }

   private static int cfgInt(Object var0, String var1, int var2) {
      try {
         return ((Number)call(var0, "getInt", var1, var2)).intValue();
      } catch (Throwable var4) {
         return var2;
      }
   }

   private static String normalizeHead(String var0) {
      if (var0 == null) {
         return "";
      }

      var0 = var0.trim();
      return var0.startsWith("yJ0") ? "e" + var0 : var0;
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

   private static List<String> replace(List<String> var0, Map<String, String> var1) {
      ArrayList var2 = new ArrayList();

      for (String var4 : var0) {
         var2.add(replace(var4, var1));
      }

      return var2;
   }

   private static void playClick(Object var0) {
      try {
         callStatic(RuntimeFix138.class, "playSound", var0, "UI_BUTTON_CLICK", 0.22F, 1.0F);
      } catch (Throwable var2) {
      }
   }

   private static Object invokePrivate(Object var0, String var1, Object var2) throws Exception {
      return invokeDeclared(var0, var1, var2);
   }

   private static Object invokePrivate2(Object var0, String var1, Object var2, Object var3) throws Exception {
      return invokeDeclared(var0, var1, var2, var3);
   }

   private static Object invokeDeclared(Object var0, String var1, Object... var2) throws Exception {
      var2 = FriendChat482.before(var0, var1, var2);

      for (Method var6 : var0.getClass().getDeclaredMethods()) {
         if (var6.getName().equals(var1) && var6.getParameterCount() == var2.length && compatible(var6.getParameterTypes(), var2)) {
            var6.setAccessible(true);
            return GuiSkin490.invoke(var6, var0, var2);
         }
      }

      throw new NoSuchMethodException(var1);
   }

   private static Object callStatic(Class<?> var0, String var1, Object... var2) throws Exception {
      for (Method var6 : var0.getDeclaredMethods()) {
         if (Modifier.isStatic(var6.getModifiers())
            && var6.getName().equals(var1)
            && var6.getParameterCount() == var2.length
            && compatible(var6.getParameterTypes(), var2)) {
            var6.setAccessible(true);
            return GuiSkin490.invoke(var6, null, var2);
         }
      }

      throw new NoSuchMethodException(var0.getName() + "." + var1);
   }

   private static Object call(Object var0, String var1, Object... var2) throws Exception {
      var2 = FriendChat482.before(var0, var1, var2);
      if (var0 == null) {
         throw new NullPointerException(var1);
      }

      for (Method var6 : var0.getClass().getMethods()) {
         if (var6.getName().equals(var1) && var6.getParameterCount() == var2.length && compatible(var6.getParameterTypes(), var2)) {
            var6.setAccessible(true);
            return GuiSkin490.invoke(var6, var0, var2);
         }
      }

      for (Method var11 : var0.getClass().getDeclaredMethods()) {
         if (var11.getName().equals(var1) && var11.getParameterCount() == var2.length && compatible(var11.getParameterTypes(), var2)) {
            var11.setAccessible(true);
            return GuiSkin490.invoke(var11, var0, var2);
         }
      }

      throw new NoSuchMethodException(var0.getClass().getName() + "." + var1);
   }

   private static boolean compatible(Class<?>[] var0, Object[] var1) {
      for (int var2 = 0; var2 < var0.length; var2++) {
         if (var1[var2] == null) {
            if (var0[var2].isPrimitive()) {
               return false;
            }
         } else {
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
      } else if (var0 == double.class) {
         return Double.class;
      } else if (var0 == float.class) {
         return Float.class;
      } else if (var0 == short.class) {
         return Short.class;
      } else if (var0 == byte.class) {
         return Byte.class;
      } else {
         return var0 == char.class ? Character.class : var0;
      }
   }

   private static void register(Object var0, String var1, String var2, RuntimeFix148.EventFn var3) throws Exception {
      ClassLoader var4 = var0.getClass().getClassLoader();
      Class var5 = Class.forName(var1, true, var4);
      Class var6 = Class.forName("org.bukkit.event.Listener", true, var4);
      Class var7 = Class.forName("org.bukkit.plugin.EventExecutor", true, var4);
      Class var8 = Class.forName("org.bukkit.event.EventPriority", true, var4);
      Enum var9 = Enum.valueOf(var8.asSubclass(Enum.class), var2);
      Object var10 = SafeProxy329.newProxyInstance(var4, new Class[]{var6}, (var0x, var1x, var2x) -> objectMethod(var0x, var1x, var2x));
      Object var11 = SafeProxy329.newProxyInstance(var4, new Class[]{var7}, (var2x, var3x, var4x) -> {
         if ("execute".equals(var3x.getName()) && var4x != null && var4x.length >= 2) {
            try {
               var3.run(var4x[1]);
            } catch (Throwable var6x) {
               log(var0, "[Fix148] Eventfehler: " + root(var6x));
            }
         }

         return null;
      });
      KEEP.add(var10);
      KEEP.add(var11);
      Object var12 = call(call(var0, "getServer"), "getPluginManager");
      Method var13 = null;

      for (Method var17 : var12.getClass().getMethods()) {
         if (var17.getName().equals("registerEvent") && var17.getParameterCount() == 6) {
            var13 = var17;
            break;
         }
      }

      if (var13 == null) {
         throw new NoSuchMethodException("registerEvent/6");
      }

      GuiSkin490.invoke(var13, var12, new Object[]{var5, var10, var9, var11, var0, false});
   }

   private static Object objectMethod(Object var0, Method var1, Object[] var2) {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      // java.lang.RuntimeException: invalid constant type: Ljava/io/Serializable; with value RuntimeFix148Proxy
      //   at org.jetbrains.java.decompiler.modules.decompiler.exps.ConstExprent.toJava(ConstExprent.java:364)
      //   at org.jetbrains.java.decompiler.modules.decompiler.exps.SwitchExprent.toJava(SwitchExprent.java:152)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.getCastedExprent(ExprProcessor.java:1054)
      //   at org.jetbrains.java.decompiler.modules.decompiler.exps.ExitExprent.toJava(ExitExprent.java:85)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.listToJava(ExprProcessor.java:925)
      //   at org.jetbrains.java.decompiler.modules.decompiler.stats.BasicBlockStatement.toJava(BasicBlockStatement.java:87)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.jmpWrapper(ExprProcessor.java:860)
      //   at org.jetbrains.java.decompiler.modules.decompiler.stats.SequenceStatement.toJava(SequenceStatement.java:107)
      //   at org.jetbrains.java.decompiler.modules.decompiler.stats.RootStatement.toJava(RootStatement.java:36)
      //   at org.jetbrains.java.decompiler.main.ClassWriter.writeMethod(ClassWriter.java:1351)
      //
      // Bytecode:
      // 00: aload 1
      // 01: invokevirtual java/lang/reflect/Method.getName ()Ljava/lang/String;
      // 04: astore 3
      // 05: bipush -1
      // 06: istore 4
      // 08: aload 3
      // 09: invokevirtual java/lang/String.hashCode ()I
      // 0c: lookupswitch 81 3 -1776922004 36 -1295482945 68 147696667 52
      // 30: aload 3
      // 31: ldc_w "toString"
      // 34: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
      // 37: ifeq 5d
      // 3a: bipush 0
      // 3b: istore 4
      // 3d: goto 5d
      // 40: aload 3
      // 41: ldc_w "hashCode"
      // 44: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
      // 47: ifeq 5d
      // 4a: bipush 1
      // 4b: istore 4
      // 4d: goto 5d
      // 50: aload 3
      // 51: ldc_w "equals"
      // 54: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
      // 57: ifeq 5d
      // 5a: bipush 2
      // 5b: istore 4
      // 5d: iload 4
      // 5f: tableswitch 67 0 2 25 31 41
      // 78: ldc_w "RuntimeFix148Proxy"
      // 7b: goto a3
      // 7e: aload 0
      // 7f: invokestatic java/lang/System.identityHashCode (Ljava/lang/Object;)I
      // 82: invokestatic java/lang/Integer.valueOf (I)Ljava/lang/Integer;
      // 85: goto a3
      // 88: aload 0
      // 89: aload 2
      // 8a: ifnonnull 91
      // 8d: aconst_null
      // 8e: goto 94
      // 91: aload 2
      // 92: bipush 0
      // 93: aaload
      // 94: if_acmpne 9b
      // 97: bipush 1
      // 98: goto 9c
      // 9b: bipush 0
      // 9c: invokestatic java/lang/Boolean.valueOf (Z)Ljava/lang/Boolean;
      // 9f: goto a3
      // a2: aconst_null
      // a3: areturn
   }

   private static void log(Object var0, String var1) {
      try {
         Object var2 = call(var0, "getLogger");
         call(var2, "info", var1);
      } catch (Throwable var3) {
         LogBridge380.OUT.println(var1);
      }
   }

   private static String root(Throwable var0) {
      while (var0 instanceof InvocationTargetException var1 && var1.getCause() != null) {
         var0 = var1.getCause();
      }

      while (var0.getCause() != null && var0.getCause() != var0) {
         var0 = var0.getCause();
      }

      return var0.getClass().getSimpleName() + ": " + var0.getMessage();
   }

   @FunctionalInterface
   private interface EventFn {
      void run(Object var1) throws Exception;
   }
}
