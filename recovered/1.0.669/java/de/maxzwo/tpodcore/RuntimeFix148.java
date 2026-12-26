/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  de.maxzwo.tpodcore.FriendChat482
 *  de.maxzwo.tpodcore.GuiSkin490
 *  de.maxzwo.tpodcore.LogBridge380
 *  de.maxzwo.tpodcore.RuntimeFix138
 *  de.maxzwo.tpodcore.RuntimeFix146
 *  de.maxzwo.tpodcore.SafeProxy329
 */
package de.maxzwo.tpodcore;

import de.maxzwo.tpodcore.FriendChat482;
import de.maxzwo.tpodcore.GuiSkin490;
import de.maxzwo.tpodcore.LogBridge380;
import de.maxzwo.tpodcore.RuntimeFix138;
import de.maxzwo.tpodcore.RuntimeFix146;
import de.maxzwo.tpodcore.SafeProxy329;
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

public final class RuntimeFix148 {
    private static final List<Object> KEEP = new ArrayList<Object>();

    private RuntimeFix148() {
    }

    public static void start(Object object) {
        try {
            RuntimeFix148.migrateConfigOnce(object);
            RuntimeFix146.start((Object)object);
            RuntimeFix148.register(object, "org.bukkit.event.inventory.InventoryOpenEvent", "MONITOR", object2 -> RuntimeFix148.patchOpen(object, object2));
            RuntimeFix148.register(object, "org.bukkit.event.inventory.InventoryClickEvent", "HIGHEST", object2 -> RuntimeFix148.patchClick(object, object2));
            RuntimeFix148.register(object, "org.bukkit.event.inventory.InventoryCloseEvent", "MONITOR", object2 -> RuntimeFix148.patchClose(object, object2));
            RuntimeFix148.log(object, "[Fix148] Auction-Feinschliff aktiv (History/Main/Own/Sort/Slotkauf).");
        }
        catch (Throwable throwable) {
            RuntimeFix148.log(object, "[Fix148] Startfehler: " + RuntimeFix148.root(throwable));
        }
    }

    private static void migrateConfigOnce(Object object) throws Exception {
        Object object2 = RuntimeFix148.call(object, "getConfig", new Object[0]);
        String string = "internal.migrations.1_0_148";
        boolean bl = false;
        try {
            bl = (Boolean)RuntimeFix148.call(object2, "getBoolean", string, false);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        if (bl) {
            return;
        }
        RuntimeFix148.setCfg(object2, "auction.menus.category-item.text-02", "&8\u2022 &b&oIm Moment ausgew\u00e4hlt!");
        RuntimeFix148.setCfg(object2, "auction.menus.own-tab.text-01", "&8\u2022 &b&oIm Moment ausgew\u00e4hlt!");
        RuntimeFix148.setCfg(object2, "auction.menus.own-tab.text-03", "   &7&oKategorie aufzulisten.");
        RuntimeFix148.setCfg(object2, "auction.menus.sort-item.text-02", "&7\u25ba &bErstelldatum");
        RuntimeFix148.setCfg(object2, "auction.menus.sort-item.text-03", "&8\u2022 &7Erstelldatum");
        RuntimeFix148.setCfg(object2, "auction.menus.sort-item.text-04", "&7\u25ba &bAblaufdatum");
        RuntimeFix148.setCfg(object2, "auction.menus.sort-item.text-05", "&8\u2022 &7Ablaufdatum");
        RuntimeFix148.setCfg(object2, "auction.menus.sort-item.text-06", "&7\u25ba &bH\u00f6chster Preis");
        RuntimeFix148.setCfg(object2, "auction.menus.sort-item.text-07", "&8\u2022 &7H\u00f6chster Preis");
        RuntimeFix148.setCfg(object2, "auction.menus.sort-item.text-08", "&7\u25ba &bNiedrigster Preis");
        RuntimeFix148.setCfg(object2, "auction.menus.sort-item.text-09", "&8\u2022 &7Niedrigster Preis");
        String string2 = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNGFhM2RjMmQ0NWQzMjc5ZGI3ZGYzZjY5M2Y3YzQ5M2RkMWIyOGE0NmE3ZWZmYmMxMmQ0ZjZjZDhiNDE5MDZjZCJ9fX0=";
        RuntimeFix148.setCfg(object2, "auction.menus.open-history.head-values.history", string2);
        RuntimeFix148.setCfg(object2, "auction.menus.open-history.items.info.HeadValue", string2);
        RuntimeFix148.setCfg(object2, "auction.menus.open-history.items.empty.Slot", 31);
        RuntimeFix148.setCfg(object2, "auction.menus.item-slots.open-history.empty-info.slot", 31);
        RuntimeFix148.setCfg(object2, "auction.menus.open-history.items.info.Lore", Arrays.asList("&8\u25ba &fHier siehst du deine letzten", "  &averkauften &foder &6gekauften", "  &fAuktionen.", "", "&8\u2022 &fIn deiner Historie werden maximal", "  &fdie letzten &e27 &averkauften &foder", "  &6gekauften &fAuktionen angezeigt.", "", "&8[&b&l\u2139&8] &7&oEine Auktion gilt erst als verkauft,", "    &7&osobald der Ertrag abgeholt wurde."));
        RuntimeFix148.setCfg(object2, "auction.menus.open-main.items.buy-slot.Lore", Arrays.asList("&8\u25ba &fKlicke hier, um einen weiteren", " &bAuktions-Slot &fzu kaufen.", "", "&8\u25ba &fDu kannst dann insgesamt", "  &b%next_total_slots% Auktionen &ferstellen.", "", "&8\u2022 &fPreis: &e&o%slot_price% \u26c2"));
        RuntimeFix148.setCfg(object2, "auction.menus.open-slot-purchase.items.info.Lore", Collections.emptyList());
        RuntimeFix148.setCfg(object2, "auction.menus.open-main.items.all-auctions.Title", "&6Alle Auktionen &8<&e%all_auctions% Auktionen&8>");
        RuntimeFix148.setCfg(object2, "auction.menus.open-main.items.all-auctions.Lore", Arrays.asList("&8\u25ba &fKlicke hier, um alle Auktionen", "  &fdes gesamten Servers", "  &fzu sehen."));
        RuntimeFix148.setCfg(object2, "auction.menus.open-main.items.own-auctions.Title", "&aEigene Auktionen &8<&e%own_auctions% Auktionen&8>");
        RuntimeFix148.setCfg(object2, "auction.menus.open-main.items.own-auctions.Lore", Arrays.asList("&8\u25ba &fKlicke hier, um deine Auktionen", "  &fzu sehen.", "", "&8[&b&l\u2139&8] &7&oIn diesem Men\u00fc kannst du den", "  &7&oErtrag deiner Auktion abholen,", "  &7&osobald diese verkauft ist."));
        RuntimeFix148.setCfg(object2, "auction.menus.item-slots.open-own.expired.slot", 3);
        RuntimeFix148.setCfg(object2, "auction.menus.item-slots.open-own.sold.slot", 5);
        RuntimeFix148.setCfg(object2, "auction.menus.open-own.items.expired.Slot", 3);
        RuntimeFix148.setCfg(object2, "auction.menus.open-own.items.sold.Slot", 5);
        RuntimeFix148.setCfg(object2, "auction.menus.open-own.items.active.Title", "&bAktive Auktionen &8<&e%count% Auktionen&8>");
        RuntimeFix148.setCfg(object2, "auction.menus.open-own.items.active.Lore", Arrays.asList("&8\u25ba &fHier sind alle deine Auktionen,", "   &fdie im Moment noch laufen."));
        RuntimeFix148.setCfg(object2, "auction.menus.open-own.items.expired.Title", "&eVerfallene Auktionen &8<&e%count% Auktionen&8>");
        RuntimeFix148.setCfg(object2, "auction.menus.open-own.items.expired.Lore", Arrays.asList("&8\u25ba &fHier sind alle deine Auktionen,", "   &fdie abgelaufen sind."));
        RuntimeFix148.setCfg(object2, "auction.menus.open-own.items.sold.Title", "&aVerkaufte Auktionen &8<&e%count% Auktionen&8>");
        RuntimeFix148.setCfg(object2, "auction.menus.open-own.items.sold.Lore", Arrays.asList("&8\u25ba &fHier sind alle deine Auktionen,", "   &fdie gekauft wurden."));
        RuntimeFix148.setCfg(object2, "auction.menus.open-own.items.deleted.Title", "&cGel\u00f6schte Auktionen &8<&c%count% Auktionen&8>");
        RuntimeFix148.setCfg(object2, "auction.menus.open-own.items.deleted.Lore", Arrays.asList("&8\u25ba &fHier sind alle deine Auktionen,", "   &fdie von Teamlern gel\u00f6scht wurden."));
        RuntimeFix148.setCfg(object2, string, true);
        RuntimeFix148.call(object, "saveConfig", new Object[0]);
    }

    private static void setCfg(Object object, String string, Object object2) throws Exception {
        RuntimeFix148.call(object, "set", string, object2);
    }

    private static void patchOpen(Object object, Object object2) throws Exception {
        Object object3 = RuntimeFix148.call(object2, "getPlayer", new Object[0]);
        Object object4 = RuntimeFix148.call(object2, "getInventory", new Object[0]);
        Object object5 = RuntimeFix148.auctionModule(object);
        if (object5 == null || object3 == null || object4 == null) {
            return;
        }
        String string = RuntimeFix148.activeMenu(object5, object3);
        if (string == null) {
            return;
        }
        switch (string.toLowerCase(Locale.ROOT)) {
            case "main": {
                RuntimeFix148.patchMain(object, object5, object3, object4);
                break;
            }
            case "history": {
                RuntimeFix148.patchHistory(object, object5, object3, object4);
                break;
            }
            case "own": {
                RuntimeFix148.patchOwn(object, object5, object3, object4);
                break;
            }
            case "all": {
                RuntimeFix148.patchAll(object, object5, object3, object4);
                break;
            }
            case "slotbuy": {
                RuntimeFix148.patchSlotBuy(object, object5, object3, object4);
            }
        }
    }

    private static void patchMain(Object object, Object object2, Object object3, Object object4) throws Exception {
        Object object5 = RuntimeFix148.call(object, "getConfig", new Object[0]);
        Map<String, String> map = RuntimeFix148.placeholders(object, object2, object3);
        String string = String.valueOf(RuntimeFix148.call(object3, "getUniqueId", new Object[0]));
        int n = RuntimeFix148.countOwner(object, string, "ACTIVE") + RuntimeFix148.countOwner(object, string, "SOLD") + RuntimeFix148.countOwner(object, string, "EXPIRED") + RuntimeFix148.countOwner(object, string, "DELETED");
        int n2 = RuntimeFix148.historyCount(object, string);
        int n3 = RuntimeFix148.activeCount(object);
        map.put("%own_auctions%", String.valueOf(n));
        map.put("%history_auctions%", String.valueOf(n2));
        map.put("%all_auctions%", String.valueOf(n3));
        RuntimeFix148.patchMainHead(object, object5, object4, "all-auctions", "all-auctions", map);
        RuntimeFix148.patchMainHead(object, object5, object4, "own-auctions", "own-auctions", map);
        RuntimeFix148.patchMainHead(object, object5, object4, "history", "history", map);
        int n4 = RuntimeFix148.cfgInt(object5, "auction.menus.open-main.items.buy-slot.Slot", 23);
        if (RuntimeFix148.valid(object4, n4)) {
            String string2 = RuntimeFix148.replace(RuntimeFix148.cfgString(object5, "auction.menus.open-main.items.buy-slot.Title", "&bWeiteren Auktions-Slot kaufen"), map);
            List<String> list = RuntimeFix148.replace(RuntimeFix148.cfgList(object5, "auction.menus.open-main.items.buy-slot.Lore"), map);
            RuntimeFix148.setItem(object4, n4, RuntimeFix148.makeItem(object, "BEACON", string2, list, 1, false));
        }
    }

    private static void patchMainHead(Object object, Object object2, Object object3, String string, String string2, Map<String, String> map) throws Exception {
        int n = RuntimeFix148.cfgInt(object2, "auction.menus.open-main.items." + string + ".Slot", -1);
        if (!RuntimeFix148.valid(object3, n)) {
            return;
        }
        String string3 = RuntimeFix148.replace(RuntimeFix148.cfgString(object2, "auction.menus.open-main.items." + string + ".Title", ""), map);
        List<String> list = RuntimeFix148.replace(RuntimeFix148.cfgList(object2, "auction.menus.open-main.items." + string + ".Lore"), map);
        String string4 = RuntimeFix148.normalizeHead(RuntimeFix148.cfgString(object2, "auction.menus.open-main.head-values." + string2, ""));
        RuntimeFix148.setItem(object3, n, RuntimeFix148.makeHead(object, string4, string3, list));
    }

    private static void patchHistory(Object object, Object object2, Object object3, Object object4) throws Exception {
        int n;
        Object object5;
        Object object6 = RuntimeFix148.call(object, "getConfig", new Object[0]);
        for (int i = 0; i < RuntimeFix148.size(object4); ++i) {
            object5 = RuntimeFix148.getItem(object4, i);
            if (object5 == null || !"BARRIER".equals(RuntimeFix148.typeName(object5))) continue;
            RuntimeFix148.clearSlot(object4, i);
        }
        String string = String.valueOf(RuntimeFix148.call(object3, "getUniqueId", new Object[0]));
        if (RuntimeFix148.historyCount(object, string) == 0 && RuntimeFix148.valid(object4, 31)) {
            object5 = RuntimeFix148.cfgString(object6, "auction.menus.open-history.items.empty.Title", "&cKeine Auktion gefunden...");
            RuntimeFix148.setItem(object4, 31, RuntimeFix148.makeItem(object, "BARRIER", (String)object5, Collections.emptyList(), 1, false));
        }
        if (RuntimeFix148.valid(object4, n = RuntimeFix148.cfgInt(object6, "auction.menus.open-history.items.info.Slot", 4))) {
            String string2 = RuntimeFix148.normalizeHead(RuntimeFix148.cfgString(object6, "auction.menus.open-history.items.info.HeadValue", RuntimeFix148.cfgString(object6, "auction.menus.open-history.head-values.history", "")));
            String string3 = RuntimeFix148.cfgString(object6, "auction.menus.open-history.items.info.Title", "&eAuktionshistorie");
            ArrayList<String> arrayList = new ArrayList<String>(RuntimeFix148.cfgList(object6, "auction.menus.open-history.items.info.Lore"));
            for (int i = 0; i < arrayList.size(); ++i) {
                String string4 = (String)arrayList.get(i);
                if (!string4.contains("sobald der Ertrag abgeholt wurde.")) continue;
                arrayList.set(i, "    &7&osobald der Ertrag abgeholt wurde.");
            }
            RuntimeFix148.setItem(object4, n, RuntimeFix148.makeHead(object, string2, string3, arrayList));
        }
    }

    private static void patchOwn(Object object, Object object2, Object object3, Object object4) throws Exception {
        Object object5 = RuntimeFix148.call(object, "getConfig", new Object[0]);
        String string = String.valueOf(RuntimeFix148.call(object3, "getUniqueId", new Object[0]));
        String string2 = RuntimeFix148.activeState(object2, object3);
        if (string2 == null) {
            string2 = "Aktiv";
        }
        int n = RuntimeFix148.countOwner(object, string, "ACTIVE");
        int n2 = RuntimeFix148.countOwner(object, string, "EXPIRED");
        int n3 = RuntimeFix148.countOwner(object, string, "SOLD");
        int n4 = RuntimeFix148.countOwner(object, string, "DELETED");
        int n5 = RuntimeFix148.cfgInt(object5, "auction.menus.item-slots.open-own.active.slot", 2);
        int n6 = RuntimeFix148.cfgInt(object5, "auction.menus.item-slots.open-own.expired.slot", 3);
        int n7 = RuntimeFix148.cfgInt(object5, "auction.menus.item-slots.open-own.sold.slot", 5);
        int n8 = RuntimeFix148.cfgInt(object5, "auction.menus.item-slots.open-own.deleted.slot", 6);
        RuntimeFix148.setOwnTab(object, object5, object4, n5, "BEACON", "active", "Aktiv", n, string2, true);
        RuntimeFix148.setOwnTab(object, object5, object4, n6, n2 > 0 ? "CLOCK" : "GRAY_TERRACOTTA", "expired", "Verfallen", n2, string2, false);
        RuntimeFix148.setOwnTab(object, object5, object4, n7, n3 > 0 ? "EMERALD_BLOCK" : "GRAY_TERRACOTTA", "sold", "Verkauft", n3, string2, false);
        RuntimeFix148.setOwnTab(object, object5, object4, n8, "GRAY_TERRACOTTA", "deleted", "Gel\u00f6scht", n4, string2, false);
        int n9 = RuntimeFix148.cfgInt(object5, "auction.menus.item-slots.open-own.back.slot", 0);
        if (RuntimeFix148.valid(object4, n9)) {
            RuntimeFix148.setItem(object4, n9, RuntimeFix148.makeItem(object, "SPRUCE_DOOR", RuntimeFix148.cfgString(object5, "auction.menus.open-own.items.back.Title", "&cZur\u00fcck zur \u00dcbersicht"), Collections.emptyList(), 1, false));
        }
        for (int i = 18; i <= 44 && i < RuntimeFix148.size(object4); ++i) {
            Object object6 = RuntimeFix148.getItem(object4, i);
            if (object6 == null || !"BARRIER".equals(RuntimeFix148.typeName(object6))) continue;
            String string3 = RuntimeFix148.displayNamePlain(object6);
            RuntimeFix148.setItem(object4, i, RuntimeFix148.makeItem(object, "BARRIER", string3 == null || string3.isBlank() ? "&cKeine Auktion gefunden..." : string3, Collections.emptyList(), 1, false));
        }
    }

    private static void setOwnTab(Object object, Object object2, Object object3, int n, String string, String string2, String string3, int n2, String string4, boolean bl) throws Exception {
        if (!RuntimeFix148.valid(object3, n)) {
            return;
        }
        String string5 = switch (string2) {
            case "active" -> "&bAktive Auktionen &8<&e%count% Auktionen&8>";
            case "expired" -> "&eVerfallene Auktionen &8<&e%count% Auktionen&8>";
            case "sold" -> "&aVerkaufte Auktionen &8<&e%count% Auktionen&8>";
            default -> "&cGel\u00f6schte Auktionen &8<&c%count% Auktionen&8>";
        };
        String string6 = RuntimeFix148.cfgString(object2, "auction.menus.open-own.items." + string2 + ".Title", string5).replace("%count%", String.valueOf(n2));
        ArrayList<String> arrayList = new ArrayList<String>(RuntimeFix148.cfgList(object2, "auction.menus.open-own.items." + string2 + ".Lore"));
        if (arrayList.isEmpty()) {
            switch (string2) {
                case "active": {
                    arrayList.add("&8\u25ba &fHier sind alle deine Auktionen,");
                    arrayList.add("   &fdie im Moment noch laufen.");
                    break;
                }
                case "expired": {
                    arrayList.add("&8\u25ba &fHier sind alle deine Auktionen,");
                    arrayList.add("   &fdie abgelaufen sind.");
                    break;
                }
                case "sold": {
                    arrayList.add("&8\u25ba &fHier sind alle deine Auktionen,");
                    arrayList.add("   &fdie gekauft wurden.");
                    break;
                }
                default: {
                    arrayList.add("&8\u25ba &fHier sind alle deine Auktionen,");
                    arrayList.add("   &fdie von Teamlern gel\u00f6scht wurden.");
                }
            }
        }
        arrayList.add("");
        boolean bl2 = string4.equalsIgnoreCase(string3);
        if (bl2) {
            arrayList.add("&8\u2022 &b&oIm Moment ausgew\u00e4hlt!");
        } else {
            arrayList.add("&8\u25ba &7&oKlicke, um die Items dieser");
            arrayList.add("   &7&oKategorie aufzulisten.");
        }
        int n3 = Math.max(1, Math.min(64, n2));
        RuntimeFix148.setItem(object3, n, RuntimeFix148.makeItem(object, string, string6, arrayList, n3, bl && bl2));
    }

    private static void patchAll(Object object, Object object2, Object object3, Object object4) throws Exception {
        int n;
        Object object5 = RuntimeFix148.call(object, "getConfig", new Object[0]);
        int n2 = RuntimeFix148.cfgInt(object5, "auction.menus.item-slots.open-all.back.slot", 0);
        if (RuntimeFix148.valid(object4, n2)) {
            RuntimeFix148.setItem(object4, n2, RuntimeFix148.makeItem(object, "SPRUCE_DOOR", RuntimeFix148.cfgString(object5, "auction.menus.open-all.text-01", "&cZur\u00fcck zur \u00dcbersicht"), Collections.emptyList(), 1, false));
        }
        if (RuntimeFix148.valid(object4, n = RuntimeFix148.cfgInt(object5, "auction.menus.item-slots.open-all.sort.slot", 50))) {
            int n3 = RuntimeFix148.sortMode(object2, object3);
            String[] stringArray = new String[]{"Erstelldatum", "Ablaufdatum", "H\u00f6chster Preis", "Niedrigster Preis"};
            ArrayList<String> arrayList = new ArrayList<String>();
            for (int i = 0; i < stringArray.length; ++i) {
                arrayList.add(i == n3 ? "&7\u25ba &b" + stringArray[i] : "&8\u2022 &7" + stringArray[i]);
            }
            RuntimeFix148.setItem(object4, n, RuntimeFix148.makeItem(object, "ANVIL", RuntimeFix148.cfgString(object5, "auction.menus.sort-item.text-01", "&eSortiere Auktionen nach.."), arrayList, 1, false));
        }
    }

    private static void patchSlotBuy(Object object, Object object2, Object object3, Object object4) throws Exception {
        int n;
        int n2;
        Object object5 = RuntimeFix148.call(object, "getConfig", new Object[0]);
        Map<String, String> map = RuntimeFix148.placeholders(object, object2, object3);
        int n3 = RuntimeFix148.cfgInt(object5, "auction.menus.item-slots.open-slot-purchase.info.slot", 2);
        if (RuntimeFix148.valid(object4, n3)) {
            String string = RuntimeFix148.cfgString(object5, "auction.menus.open-slot-purchase.items.info.Title", "&bEin weiterer Auktions-Slot");
            RuntimeFix148.setItem(object4, n3, RuntimeFix148.makeItem(object, "BEACON", string, Collections.emptyList(), 1, false));
        }
        if (RuntimeFix148.valid(object4, n2 = RuntimeFix148.cfgInt(object5, "auction.menus.item-slots.open-slot-purchase.cancel.slot", 0))) {
            RuntimeFix148.setItem(object4, n2, RuntimeFix148.makeItem(object, "RED_DYE", RuntimeFix148.cfgString(object5, "auction.menus.open-slot-purchase.items.cancel.Title", "&cKauf abbrechen"), Collections.emptyList(), 1, false));
        }
        if (RuntimeFix148.valid(object4, n = RuntimeFix148.cfgInt(object5, "auction.menus.item-slots.open-slot-purchase.buy.slot", 4))) {
            String string = RuntimeFix148.cfgString(object5, "auction.menus.open-slot-purchase.items.buy.Title", "&aAuktions-Slot kaufen");
            List<String> list = RuntimeFix148.replace(RuntimeFix148.cfgList(object5, "auction.menus.open-slot-purchase.items.buy.Lore"), map);
            RuntimeFix148.setItem(object4, n, RuntimeFix148.makeItem(object, "LIME_DYE", string, list, 1, false));
        }
    }

    private static void patchClick(Object object, Object object2) throws Exception {
        Object object3 = RuntimeFix148.call(object2, "getWhoClicked", new Object[0]);
        Object object4 = RuntimeFix148.auctionModule(object);
        if (object4 == null || object3 == null) {
            return;
        }
        String string = RuntimeFix148.activeMenu(object4, object3);
        if (string == null) {
            return;
        }
        int n = ((Number)RuntimeFix148.call(object2, "getRawSlot", new Object[0])).intValue();
        if ("slotbuy".equalsIgnoreCase(string)) {
            if (n == 0) {
                RuntimeFix148.call(object2, "setCancelled", true);
                RuntimeFix148.playClick(object3);
                RuntimeFix148.invokePrivate(object4, "openMain", object3);
            } else if (n == 4) {
                RuntimeFix148.call(object2, "setCancelled", true);
                if ("slotbuy".equalsIgnoreCase(RuntimeFix148.activeMenu(object4, object3))) {
                    RuntimeFix148.playClick(object3);
                    RuntimeFix148.callStatic(RuntimeFix138.class, "purchaseSlot", object, object4, object3);
                }
            }
            return;
        }
        if ("own".equalsIgnoreCase(string)) {
            if (n == 3) {
                RuntimeFix148.call(object2, "setCancelled", true);
                RuntimeFix148.playClick(object3);
                RuntimeFix148.invokePrivate2(object4, "openOwn", object3, "Verfallen");
            } else if (n == 5) {
                RuntimeFix148.call(object2, "setCancelled", true);
                RuntimeFix148.playClick(object3);
                RuntimeFix148.invokePrivate2(object4, "openOwn", object3, "Verkauft");
            }
        }
    }

    private static void patchClose(Object object, Object object2) throws Exception {
        Object object3 = RuntimeFix148.call(object2, "getPlayer", new Object[0]);
        Object object4 = RuntimeFix148.auctionModule(object);
        if (object4 == null || object3 == null) {
            return;
        }
        try {
            Field field = object4.getClass().getDeclaredField("sortMode");
            field.setAccessible(true);
            Map map = (Map)field.get(object4);
            map.put(RuntimeFix148.call(object3, "getUniqueId", new Object[0]), 0);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static Map<String, String> placeholders(Object object, Object object2, Object object3) {
        try {
            return new HashMap<String, String>((Map)RuntimeFix148.callStatic(RuntimeFix138.class, "placeholders", object, object2, object3));
        }
        catch (Throwable throwable) {
            return new HashMap<String, String>();
        }
    }

    private static int countOwner(Object object, String string, String string2) {
        try {
            return ((Number)RuntimeFix148.callStatic(RuntimeFix138.class, "countOwner", object, string, string2)).intValue();
        }
        catch (Throwable throwable) {
            return 0;
        }
    }

    private static int historyCount(Object object, String string) {
        try {
            int n;
            Object object2 = RuntimeFix148.callStatic(RuntimeFix138.class, "historyRecords", object, string);
            if (object2 instanceof Collection) {
                Collection collection = (Collection)object2;
                n = collection.size();
            } else {
                n = 0;
            }
            return n;
        }
        catch (Throwable throwable) {
            return 0;
        }
    }

    private static int activeCount(Object object) {
        try {
            int n;
            Object object2 = RuntimeFix148.callStatic(RuntimeFix138.class, "statusRecords", object, "ACTIVE");
            if (object2 instanceof Collection) {
                Collection collection = (Collection)object2;
                n = collection.size();
            } else {
                n = 0;
            }
            return n;
        }
        catch (Throwable throwable) {
            return 0;
        }
    }

    private static int sortMode(Object object, Object object2) {
        try {
            int n;
            Field field = object.getClass().getDeclaredField("sortMode");
            field.setAccessible(true);
            Map map = (Map)field.get(object);
            Object v = map.get(RuntimeFix148.call(object2, "getUniqueId", new Object[0]));
            if (v instanceof Number) {
                Number number = (Number)v;
                n = number.intValue();
            } else {
                n = 0;
            }
            return n;
        }
        catch (Throwable throwable) {
            return 0;
        }
    }

    private static Object auctionModule(Object object) throws Exception {
        Object object2 = RuntimeFix148.call(object, "getCommand", "auction");
        return object2 == null ? null : RuntimeFix148.call(object2, "getExecutor", new Object[0]);
    }

    private static String activeMenu(Object object, Object object2) throws Exception {
        Field field = object.getClass().getDeclaredField("activeMenu");
        field.setAccessible(true);
        Map map = (Map)field.get(object);
        return (String)map.get(RuntimeFix148.call(object2, "getUniqueId", new Object[0]));
    }

    private static String activeState(Object object, Object object2) throws Exception {
        Field field = object.getClass().getDeclaredField("activeState");
        field.setAccessible(true);
        Map map = (Map)field.get(object);
        return (String)map.get(RuntimeFix148.call(object2, "getUniqueId", new Object[0]));
    }

    private static Object makeItem(Object object, String string, String string2, List<String> list, int n, boolean bl) throws Exception {
        return GuiSkin490.icon((Object)RuntimeFix148.callStatic(RuntimeFix146.class, "makeItem", object, string, string2, list, n, bl), (String)"de/maxzwo/tpodcore/RuntimeFix148", (int)-1);
    }

    private static Object makeHead(Object object, String string, String string2, List<String> list) throws Exception {
        return RuntimeFix148.callStatic(RuntimeFix146.class, "makeHead", object, string, string2, list);
    }

    private static void setItem(Object object, int n, Object object2) throws Exception {
        RuntimeFix148.call(object, "setItem", n, object2);
    }

    private static Object getItem(Object object, int n) throws Exception {
        return RuntimeFix148.call(object, "getItem", n);
    }

    private static void clearSlot(Object object, int n) throws Exception {
        RuntimeFix148.call(object, "setItem", n, null);
    }

    private static int size(Object object) throws Exception {
        return ((Number)RuntimeFix148.call(object, "getSize", new Object[0])).intValue();
    }

    private static boolean valid(Object object, int n) throws Exception {
        return n >= 0 && n < RuntimeFix148.size(object);
    }

    private static String typeName(Object object) {
        try {
            return String.valueOf(RuntimeFix148.call(RuntimeFix148.call(object, "getType", new Object[0]), "name", new Object[0]));
        }
        catch (Throwable throwable) {
            return "";
        }
    }

    private static String displayNamePlain(Object object) {
        try {
            Object object2 = RuntimeFix148.call(object, "getItemMeta", new Object[0]);
            Object object3 = RuntimeFix148.call(object2, "getDisplayName", new Object[0]);
            return object3 == null ? "" : String.valueOf(object3);
        }
        catch (Throwable throwable) {
            return "";
        }
    }

    private static String cfgString(Object object, String string, String string2) {
        try {
            Object object2 = RuntimeFix148.call(object, "getString", string, string2);
            return object2 == null ? string2 : String.valueOf(object2);
        }
        catch (Throwable throwable) {
            return string2;
        }
    }

    private static List<String> cfgList(Object object, String string) {
        try {
            List list;
            Object object2 = RuntimeFix148.call(object, "getStringList", string);
            return object2 instanceof List ? (list = (List)object2) : Collections.emptyList();
        }
        catch (Throwable throwable) {
            return Collections.emptyList();
        }
    }

    private static int cfgInt(Object object, String string, int n) {
        try {
            return ((Number)RuntimeFix148.call(object, "getInt", string, n)).intValue();
        }
        catch (Throwable throwable) {
            return n;
        }
    }

    private static String normalizeHead(String string) {
        if (string == null) {
            return "";
        }
        if ((string = string.trim()).startsWith("yJ0")) {
            return "e" + string;
        }
        return string;
    }

    private static String replace(String string, Map<String, String> map) {
        if (string == null) {
            return "";
        }
        for (Map.Entry<String, String> entry : map.entrySet()) {
            string = string.replace(entry.getKey(), entry.getValue());
        }
        return string;
    }

    private static List<String> replace(List<String> list, Map<String, String> map) {
        ArrayList<String> arrayList = new ArrayList<String>();
        for (String string : list) {
            arrayList.add(RuntimeFix148.replace(string, map));
        }
        return arrayList;
    }

    private static void playClick(Object object) {
        try {
            RuntimeFix148.callStatic(RuntimeFix138.class, "playSound", object, "UI_BUTTON_CLICK", Float.valueOf(0.22f), Float.valueOf(1.0f));
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static Object invokePrivate(Object object, String string, Object object2) throws Exception {
        return RuntimeFix148.invokeDeclared(object, string, object2);
    }

    private static Object invokePrivate2(Object object, String string, Object object2, Object object3) throws Exception {
        return RuntimeFix148.invokeDeclared(object, string, object2, object3);
    }

    private static Object invokeDeclared(Object object, String string, Object ... objectArray) throws Exception {
        objectArray = FriendChat482.before((Object)object, (String)string, (Object[])objectArray);
        for (Method method : object.getClass().getDeclaredMethods()) {
            if (!method.getName().equals(string) || method.getParameterCount() != objectArray.length || !RuntimeFix148.compatible(method.getParameterTypes(), objectArray)) continue;
            method.setAccessible(true);
            return GuiSkin490.invoke((Method)method, (Object)object, (Object[])objectArray);
        }
        throw new NoSuchMethodException(string);
    }

    private static Object callStatic(Class<?> clazz, String string, Object ... objectArray) throws Exception {
        for (Method method : clazz.getDeclaredMethods()) {
            if (!Modifier.isStatic(method.getModifiers()) || !method.getName().equals(string) || method.getParameterCount() != objectArray.length || !RuntimeFix148.compatible(method.getParameterTypes(), objectArray)) continue;
            method.setAccessible(true);
            return GuiSkin490.invoke((Method)method, null, (Object[])objectArray);
        }
        throw new NoSuchMethodException(clazz.getName() + "." + string);
    }

    private static Object call(Object object, String string, Object ... objectArray) throws Exception {
        objectArray = FriendChat482.before((Object)object, (String)string, (Object[])objectArray);
        if (object == null) {
            throw new NullPointerException(string);
        }
        for (Method method : object.getClass().getMethods()) {
            if (!method.getName().equals(string) || method.getParameterCount() != objectArray.length || !RuntimeFix148.compatible(method.getParameterTypes(), objectArray)) continue;
            method.setAccessible(true);
            return GuiSkin490.invoke((Method)method, (Object)object, (Object[])objectArray);
        }
        for (Method method : object.getClass().getDeclaredMethods()) {
            if (!method.getName().equals(string) || method.getParameterCount() != objectArray.length || !RuntimeFix148.compatible(method.getParameterTypes(), objectArray)) continue;
            method.setAccessible(true);
            return GuiSkin490.invoke((Method)method, (Object)object, (Object[])objectArray);
        }
        throw new NoSuchMethodException(object.getClass().getName() + "." + string);
    }

    private static boolean compatible(Class<?>[] classArray, Object[] objectArray) {
        for (int i = 0; i < classArray.length; ++i) {
            Class<?> clazz;
            if (!(objectArray[i] == null ? classArray[i].isPrimitive() : !(clazz = RuntimeFix148.box(classArray[i])).isAssignableFrom(objectArray[i].getClass()))) continue;
            return false;
        }
        return true;
    }

    private static Class<?> box(Class<?> clazz) {
        if (!clazz.isPrimitive()) {
            return clazz;
        }
        if (clazz == Integer.TYPE) {
            return Integer.class;
        }
        if (clazz == Long.TYPE) {
            return Long.class;
        }
        if (clazz == Boolean.TYPE) {
            return Boolean.class;
        }
        if (clazz == Double.TYPE) {
            return Double.class;
        }
        if (clazz == Float.TYPE) {
            return Float.class;
        }
        if (clazz == Short.TYPE) {
            return Short.class;
        }
        if (clazz == Byte.TYPE) {
            return Byte.class;
        }
        if (clazz == Character.TYPE) {
            return Character.class;
        }
        return clazz;
    }

    private static void register(Object object3, String string, String string2, EventFn eventFn) throws Exception {
        ClassLoader classLoader = object3.getClass().getClassLoader();
        Class<?> clazz = Class.forName(string, true, classLoader);
        Class<?> clazz2 = Class.forName("org.bukkit.event.Listener", true, classLoader);
        Class<?> clazz3 = Class.forName("org.bukkit.plugin.EventExecutor", true, classLoader);
        Class<?> clazz4 = Class.forName("org.bukkit.event.EventPriority", true, classLoader);
        Enum enum_ = Enum.valueOf(clazz4.asSubclass(Enum.class), string2);
        Object object4 = SafeProxy329.newProxyInstance((ClassLoader)classLoader, (Class[])new Class[]{clazz2}, (object, method, objectArray) -> RuntimeFix148.objectMethod(object, method, objectArray));
        Object object5 = SafeProxy329.newProxyInstance((ClassLoader)classLoader, (Class[])new Class[]{clazz3}, (object2, method, objectArray) -> {
            if ("execute".equals(method.getName()) && objectArray != null && objectArray.length >= 2) {
                try {
                    eventFn.run(objectArray[1]);
                }
                catch (Throwable throwable) {
                    RuntimeFix148.log(object3, "[Fix148] Eventfehler: " + RuntimeFix148.root(throwable));
                }
            }
            return null;
        });
        KEEP.add(object4);
        KEEP.add(object5);
        Object object6 = RuntimeFix148.call(RuntimeFix148.call(object3, "getServer", new Object[0]), "getPluginManager", new Object[0]);
        Method method2 = null;
        for (Method method3 : object6.getClass().getMethods()) {
            if (!method3.getName().equals("registerEvent") || method3.getParameterCount() != 6) continue;
            method2 = method3;
            break;
        }
        if (method2 == null) {
            throw new NoSuchMethodException("registerEvent/6");
        }
        GuiSkin490.invoke((Method)method2, (Object)object6, (Object[])new Object[]{clazz, object4, enum_, object5, object3, false});
    }

    private static Object objectMethod(Object object, Method method, Object[] objectArray) {
        return switch (method.getName()) {
            case "toString" -> "RuntimeFix148Proxy";
            case "hashCode" -> System.identityHashCode(object);
            case "equals" -> object == (objectArray == null ? null : objectArray[0]);
            default -> null;
        };
    }

    private static void log(Object object, String string) {
        try {
            Object object2 = RuntimeFix148.call(object, "getLogger", new Object[0]);
            RuntimeFix148.call(object2, "info", string);
        }
        catch (Throwable throwable) {
            LogBridge380.OUT.println(string);
        }
    }

    private static String root(Throwable throwable) {
        InvocationTargetException invocationTargetException;
        while (throwable instanceof InvocationTargetException && (invocationTargetException = (InvocationTargetException)throwable).getCause() != null) {
            throwable = invocationTargetException.getCause();
        }
        while (throwable.getCause() != null && throwable.getCause() != throwable) {
            throwable = throwable.getCause();
        }
        return throwable.getClass().getSimpleName() + ": " + throwable.getMessage();
    }

    @FunctionalInterface
    private static interface EventFn {
        public void run(Object var1) throws Exception;
    }
}

