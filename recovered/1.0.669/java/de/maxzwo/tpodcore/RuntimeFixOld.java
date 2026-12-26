/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  de.maxzwo.tpodcore.FriendChat482
 *  de.maxzwo.tpodcore.GuiSkin490
 *  de.maxzwo.tpodcore.LogBridge380
 *  de.maxzwo.tpodcore.SafeProxy329
 */
package de.maxzwo.tpodcore;

import de.maxzwo.tpodcore.FriendChat482;
import de.maxzwo.tpodcore.GuiSkin490;
import de.maxzwo.tpodcore.LogBridge380;
import de.maxzwo.tpodcore.SafeProxy329;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class RuntimeFixOld {
    private static Object plugin;
    private static final List<Object> KEEP;
    private static final Map<UUID, Request> REQUESTS;
    private static final Map<UUID, Long> CLICK_CD;
    private static final Map<UUID, Long> LAST_GENERAL;
    private static final Map<UUID, Long> LAST_TRADE;
    private static final Map<UUID, Map<String, Long>> RECENT;
    private static final Pattern HEX;

    private RuntimeFixOld() {
    }

    public static void start(Object object) {
        plugin = object;
        RuntimeFixOld.safe("chat", RuntimeFixOld::installChat);
        RuntimeFixOld.safe("tpa", RuntimeFixOld::installTpa);
        RuntimeFixOld.safe("bug", RuntimeFixOld::installBug);
        RuntimeFixOld.safe("collision", RuntimeFixOld::installCollision);
        RuntimeFixOld.safe("holograms", RuntimeFixOld::installHologramAdjustments);
        RuntimeFixOld.log("RuntimeFix 1.0.102 aktiv.");
    }

    private static void installChat() throws Exception {
        Object object2;
        try {
            object2 = RuntimeFixOld.field(plugin, "befehleRegeln");
            Class<?> clazz = RuntimeFixOld.cls("de.maxzwo.tpodcore.ChatPatch");
            Method method = clazz.getDeclaredMethod("ensureRegistered", Object.class);
            method.setAccessible(true);
            GuiSkin490.invoke((Method)method, null, (Object[])new Object[]{object2});
            Field field = clazz.getDeclaredField("listenerProxy");
            field.setAccessible(true);
            Object object3 = field.get(null);
            if (object3 != null) {
                RuntimeFixOld.unregisterListener(object3);
            }
        }
        catch (Throwable throwable) {
            RuntimeFixOld.log("ChatPatch Vorbereitung: " + RuntimeFixOld.root(throwable));
        }
        RuntimeFixOld.setExecutor("handelchat", (object, stringArray) -> {
            if (!RuntimeFixOld.isPlayer(object)) {
                return true;
            }
            if (RuntimeFixOld.isAfk(object)) {
                return true;
            }
            if (stringArray.length == 0) {
                RuntimeFixOld.send(object, "&cBenutze: &7'/handelchat <Nachricht>'");
                return true;
            }
            if (!RuntimeFixOld.tradeEnabled(object)) {
                RuntimeFixOld.sendTradeDisabled(object);
                return true;
            }
            String string = String.join((CharSequence)" ", stringArray).trim();
            if (string.isEmpty()) {
                return true;
            }
            if (!RuntimeFixOld.canSend(object, string, true)) {
                return true;
            }
            RuntimeFixOld.broadcast(object, string, true);
            RuntimeFixOld.remember(object, string, true);
            return true;
        });
        object2 = "io.papermc.paper.event.player.AsyncChatEvent";
        try {
            RuntimeFixOld.cls((String)object2);
            RuntimeFixOld.registerEvent((String)object2, "LOWEST", false, RuntimeFixOld::onModernChat);
        }
        catch (Throwable throwable) {
            RuntimeFixOld.registerEvent("org.bukkit.event.player.AsyncPlayerChatEvent", "LOWEST", false, RuntimeFixOld::onLegacyChat);
        }
    }

    private static void onModernChat(Object object) throws Exception {
        Object object2 = RuntimeFixOld.call0(object, "getPlayer");
        RuntimeFixOld.setCancelled(object, true);
        if (object2 == null || RuntimeFixOld.isAfk(object2)) {
            return;
        }
        Object object3 = RuntimeFixOld.call0(object, "message");
        String string = RuntimeFixOld.plain(object3);
        RuntimeFixOld.schedule(() -> RuntimeFixOld.processChat(object2, string));
    }

    private static void onLegacyChat(Object object) throws Exception {
        Object object2 = RuntimeFixOld.call0(object, "getPlayer");
        RuntimeFixOld.setCancelled(object, true);
        if (object2 == null || RuntimeFixOld.isAfk(object2)) {
            return;
        }
        String string = String.valueOf(RuntimeFixOld.call0(object, "getMessage"));
        RuntimeFixOld.schedule(() -> RuntimeFixOld.processChat(object2, string));
    }

    private static void processChat(Object object, String string) {
        try {
            if (object == null || RuntimeFixOld.isAfk(object) || string == null) {
                return;
            }
            String string2 = string.trim();
            if (string2.isEmpty()) {
                return;
            }
            boolean bl = string2.startsWith("$");
            if (bl) {
                if (!RuntimeFixOld.tradeEnabled(object)) {
                    RuntimeFixOld.sendTradeDisabled(object);
                    return;
                }
                if ((string2 = string2.substring(1).stripLeading()).isEmpty()) {
                    return;
                }
            }
            if (!RuntimeFixOld.canSend(object, string2, bl)) {
                return;
            }
            RuntimeFixOld.broadcast(object, string2, bl);
            RuntimeFixOld.remember(object, string2, bl);
        }
        catch (Throwable throwable) {
            RuntimeFixOld.log("Chat: " + RuntimeFixOld.root(throwable));
        }
    }

    private static void broadcast(Object object, String string, boolean bl) throws Exception {
        String string2 = RuntimeFixOld.rankColoredName(object);
        String string3 = (bl ? "&8[&6\u26c2&8] " : "") + string2 + " &8\u00bb &r" + string;
        for (Object object2 : RuntimeFixOld.onlinePlayers()) {
            if (RuntimeFixOld.isAfk(object2)) continue;
            RuntimeFixOld.send(object2, string3);
        }
    }

    private static boolean canSend(Object object, String string, boolean bl) throws Exception {
        Object object2;
        Map<UUID, Long> map;
        UUID uUID2 = RuntimeFixOld.uuid(object);
        long l = System.currentTimeMillis();
        long l2 = bl ? 5000L : 2000L;
        String string2 = bl ? "tpodcore.chat.bypass.tradecooldown" : "tpodcore.chat.bypass.generalcooldown";
        Map<UUID, Long> map2 = map = bl ? LAST_TRADE : LAST_GENERAL;
        if (!RuntimeFixOld.hasPerm(object, string2) && (object2 = map.get(uUID2)) != null && l - (Long)object2 < l2) {
            RuntimeFixOld.send(object, "&cDu musst kurz warten, bevor du erneut eine Nachricht senden darfst!");
            return false;
        }
        if (!RuntimeFixOld.hasPerm(object, "tpodcore.chat.bypass.duplicate")) {
            object2 = RECENT.computeIfAbsent(uUID2, uUID -> new ConcurrentHashMap());
            object2.entrySet().removeIf(entry -> l - (Long)entry.getValue() > 900000L);
            String string3 = (bl ? "T:" : "G:") + RuntimeFixOld.normalize(string);
            Long l3 = (Long)object2.get(string3);
            if (l3 != null && l - l3 <= 900000L) {
                RuntimeFixOld.send(object, "&cWiederhole dich bitte nicht!");
                return false;
            }
        }
        return true;
    }

    private static void remember(Object object, String string, boolean bl) throws Exception {
        UUID uUID2 = RuntimeFixOld.uuid(object);
        long l = System.currentTimeMillis();
        (bl ? LAST_TRADE : LAST_GENERAL).put(uUID2, l);
        RECENT.computeIfAbsent(uUID2, uUID -> new ConcurrentHashMap()).put((bl ? "T:" : "G:") + RuntimeFixOld.normalize(string), l);
    }

    private static String normalize(String string) {
        return string == null ? "" : string.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }

    private static boolean tradeEnabled(Object object) {
        try {
            Set set;
            Object object2 = RuntimeFixOld.call0(object, "getScoreboardTags");
            return !(object2 instanceof Set) || !(set = (Set)object2).contains("tpodcore_tradechat_off");
        }
        catch (Throwable throwable) {
            return true;
        }
    }

    private static void sendTradeDisabled(Object object) {
        RuntimeFixOld.send(object, "&cDu hast den &6Handels Chat &cdeaktiviert!");
        RuntimeFixOld.send(object, "&c\u00dcber den &e&o*/chat* &cBefehl kannst du diesen aktivieren.");
    }

    private static void installTpa() throws Exception {
        RuntimeFixOld.setExecutor("tpa", (object, stringArray) -> RuntimeFixOld.request(object, stringArray, false));
        RuntimeFixOld.setExecutor("tpahere", (object, stringArray) -> RuntimeFixOld.request(object, stringArray, true));
        RuntimeFixOld.setExecutor("tpaccept", RuntimeFixOld::acceptCommand);
    }

    private static boolean request(Object object, String[] stringArray, boolean bl) throws Exception {
        if (!RuntimeFixOld.isPlayer(object)) {
            return true;
        }
        if (RuntimeFixOld.isAfk(object)) {
            RuntimeFixOld.send(object, "&cDu bist aktuell nicht im CityBuild!");
            return true;
        }
        if (stringArray.length < 1) {
            RuntimeFixOld.send(object, bl ? "&cBenutze: &7/tpahere <Spieler>" : "&cBenutze: &7/tpa <Spieler>");
            return true;
        }
        Object object2 = RuntimeFixOld.playerExact(stringArray[0]);
        if (object2 == null) {
            RuntimeFixOld.send(object, "&cDieser Spieler ist aktuell nicht online!");
            return true;
        }
        if (RuntimeFixOld.uuid(object).equals(RuntimeFixOld.uuid(object2))) {
            RuntimeFixOld.send(object, "&cDas ergibt doch kein Sinn..");
            return true;
        }
        if (RuntimeFixOld.isAfk(object2)) {
            RuntimeFixOld.send(object, "&cDer Spieler befindet sich aktuell nicht auf dem CityBuild!");
            return true;
        }
        Request request = new Request(RuntimeFixOld.uuid(object), RuntimeFixOld.uuid(object2), RuntimeFixOld.playerName(object), bl, System.currentTimeMillis());
        REQUESTS.put(RuntimeFixOld.uuid(object2), request);
        String string = bl ? "&8<&eTPAHERE&8> " : "&8<&eTPA&8> ";
        RuntimeFixOld.send(object, string + "&eErfolgreich eine Anfrage an " + RuntimeFixOld.rankColoredName(object2) + " &egesendet.");
        if (bl) {
            RuntimeFixOld.send(object2, string + RuntimeFixOld.rankColoredName(object) + " " + RuntimeFixOld.worldDisplay(object) + " &em\u00f6chte dich zu sich teleportieren.");
        } else {
            RuntimeFixOld.send(object2, string + RuntimeFixOld.rankColoredName(object) + " &em\u00f6chte sich zu dir teleportieren.");
        }
        RuntimeFixOld.sendRequestButtons(object2, request);
        return true;
    }

    private static void sendRequestButtons(Object object, Request request) {
        try {
            String string = RuntimeFixOld.playerName(object);
            String string2 = request.requesterName.replace("\\", "\\\\").replace("'", "\\'");
            String string3 = "/tpaccept accept " + string2;
            String string4 = "/tpaccept deny " + string2;
            String string5 = "[{text:'    \u00bb     ',color:'dark_gray'},{text:'<',color:'dark_gray'},{text:'ANNEHMEN',color:'green',click_event:{action:'run_command',command:'" + string3 + "'},hover_event:{action:'show_text',value:{text:'Klicke hier, um die Teleportanfrage anzunehmen',color:'aqua',italic:true}}},{text:'>',color:'dark_gray'},{text:'      '},{text:'<',color:'dark_gray'},{text:'ABLEHNEN',color:'red',click_event:{action:'run_command',command:'" + string4 + "'},hover_event:{action:'show_text',value:{text:'Klicke hier, um die Teleportanfrage abzulehnen',color:'aqua',italic:true}}},{text:'>',color:'dark_gray'}]";
            Object object2 = RuntimeFixOld.call0(plugin, "getServer");
            RuntimeFixOld.call(object2, "dispatchCommand", RuntimeFixOld.call0(object2, "getConsoleSender"), "tellraw " + string + " " + string5);
        }
        catch (Throwable throwable) {
            RuntimeFixOld.send(object, "&8    \u00bb    <&aANNEHMEN&8>    <&cABLEHNEN&8>");
            RuntimeFixOld.log("TPA Buttons: " + RuntimeFixOld.root(throwable));
        }
    }

    private static boolean acceptCommand(Object object, String[] stringArray) throws Exception {
        String string;
        Request request;
        String string2;
        String string3;
        if (!RuntimeFixOld.isPlayer(object)) {
            return true;
        }
        UUID uUID = RuntimeFixOld.uuid(object);
        long l = System.currentTimeMillis();
        Long l2 = CLICK_CD.get(uUID);
        if (l2 != null && l - l2 < 500L) {
            return true;
        }
        CLICK_CD.put(uUID, l);
        String string4 = string3 = stringArray.length > 0 ? stringArray[0].toLowerCase(Locale.ROOT) : "accept";
        String string5 = stringArray.length > 1 ? stringArray[1] : (string2 = stringArray.length == 1 && !string3.equals("accept") && !string3.equals("deny") ? stringArray[0] : null);
        if (!string3.equals("deny") && !string3.equals("accept")) {
            string3 = "accept";
        }
        if ((request = REQUESTS.get(uUID)) == null || l - request.created > 60000L || string2 != null && !request.requesterName.equalsIgnoreCase(string2)) {
            String string6 = string2 == null ? "" : " von " + (RuntimeFixOld.playerExact(string2) != null ? RuntimeFixOld.rankColoredName(RuntimeFixOld.playerExact(string2)) : string2);
            RuntimeFixOld.send(object, "&cDu hast keine offene Tpa oder Tpahere-Anfrage" + string6 + "&c!");
            if (request != null && l - request.created > 60000L) {
                REQUESTS.remove(uUID);
            }
            return true;
        }
        REQUESTS.remove(uUID);
        Object object2 = RuntimeFixOld.playerByUuid(request.requester);
        if (object2 == null) {
            RuntimeFixOld.send(object, "&cDer Spieler ist nicht mehr online!");
            return true;
        }
        String string7 = string = request.here ? "&8<&eTPAHERE&8> " : "&8<&eTPA&8> ";
        if (string3.equals("deny")) {
            RuntimeFixOld.send(object, "&aErfolgreich die " + (request.here ? "Tpahere" : "Tpa") + "-Anfrage von " + RuntimeFixOld.rankColoredName(object2) + " &aabgelehnt!");
            RuntimeFixOld.send(object2, string + RuntimeFixOld.rankColoredName(object) + " &chat deine Teleportanfrage abgelehnt.");
            return true;
        }
        if (request.here) {
            RuntimeFixOld.call(object, "teleport", RuntimeFixOld.call0(object2, "getLocation"));
        } else {
            RuntimeFixOld.call(object2, "teleport", RuntimeFixOld.call0(object, "getLocation"));
        }
        RuntimeFixOld.send(object, "&aErfolgreich die " + (request.here ? "Tpahere" : "Tpa") + "-Anfrage von " + RuntimeFixOld.rankColoredName(object2) + " &aangenommen!");
        RuntimeFixOld.send(object2, string + RuntimeFixOld.rankColoredName(object) + " &ahat deine Teleportanfrage angenommen.");
        return true;
    }

    private static void installAuction() throws Exception {
        Class<?> clazz = RuntimeFixOld.cls("de.maxzwo.tpodcore.AuctionModule");
        Method method = null;
        for (Method method2 : clazz.getDeclaredMethods()) {
            if (!method2.getName().equals("start") || !Modifier.isStatic(method2.getModifiers()) || method2.getParameterCount() != 1) continue;
            method = method2;
            break;
        }
        if (method == null) {
            throw new NoSuchMethodException("AuctionModule.start");
        }
        method.setAccessible(true);
        GuiSkin490.invoke((Method)method, null, (Object[])new Object[]{plugin});
        RuntimeFixOld.log("Auktionshaus direkt \u00fcber AuctionModule.start registriert.");
    }

    private static void installBug() throws Exception {
        RuntimeFixOld.setExecutor("bug", (object, stringArray) -> {
            RuntimeFixOld.send(object, "&c&lBUG MELDEN");
            RuntimeFixOld.send(object, "       &fDann melde ihn bitte bei uns!");
            RuntimeFixOld.send(object, "   &7Erstelle daf\u00fcr ein &eSupport-Ticket &7auf unserem");
            RuntimeFixOld.send(object, "                     &9Discord&7.");
            RuntimeFixOld.send(object, " &cSchwerwiegende Bugs bitte nicht \u00f6ffentlich teilen,");
            RuntimeFixOld.send(object, "              &csondern privat melden.");
            RuntimeFixOld.send(object, "      &aVielen Dank f\u00fcr deine Hilfe! ^-^");
            RuntimeFixOld.send(object, "   &9https://discord.gg/GSz9UwSCjU");
            return true;
        });
    }

    private static void installCollision() throws Exception {
        for (Object object2 : RuntimeFixOld.onlinePlayers()) {
            RuntimeFixOld.setCollidable(object2, false);
        }
        RuntimeFixOld.registerEvent("org.bukkit.event.player.PlayerJoinEvent", "MONITOR", false, object -> {
            Object object2 = RuntimeFixOld.call0(object, "getPlayer");
            RuntimeFixOld.setCollidable(object2, false);
        });
        RuntimeFixOld.registerEvent("org.bukkit.event.player.PlayerChangedWorldEvent", "MONITOR", false, object -> {
            Object object2 = RuntimeFixOld.call0(object, "getPlayer");
            RuntimeFixOld.setCollidable(object2, false);
        });
    }

    private static void installHologramAdjustments() throws Exception {
        Object object = RuntimeFixOld.call0(plugin, "getConfig");
        RuntimeFixOld.call(object, "set", "holograms.y-offsets.Community_Chest", 0.0625);
        RuntimeFixOld.call(object, "set", "holograms.y-offsets.Community_Chest_name", -0.1875);
        RuntimeFixOld.call(object, "set", "holograms.y-offsets.Farmwelt", 0.0);
        try {
            RuntimeFixOld.call0(plugin, "saveConfig");
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        RuntimeFixOld.scheduleLater(() -> {
            try {
                Object object = RuntimeFixOld.field(plugin, "holograms");
                if (object != null) {
                    RuntimeFixOld.call0(object, "reload");
                }
            }
            catch (Throwable throwable) {
                RuntimeFixOld.log("Hologram reload: " + RuntimeFixOld.root(throwable));
            }
        }, 40L);
    }

    private static String worldDisplay(Object object) throws Exception {
        String string;
        return switch (string = String.valueOf(RuntimeFixOld.call0(RuntimeFixOld.call0(object, "getWorld"), "getName"))) {
            case "Lobby", "Ikea" -> "&8<&9Spawn&8>";
            case "CBSMALL" -> "&8<&2Plot Aqua Klein&8>";
            case "CBBIG" -> "&8<&ePlot Aqua Gro\u00df&8>";
            case "Farmwelt", "Farmwelt_nether", "Farmwelt_the_end" -> "&8<&eFarmwelt&8>";
            case "SurvivalWelt" -> "&8<&2Survival&8>";
            case "SurvivalWelt_nether" -> "&8<&cNether&8>";
            case "SurvivalWelt_the_end" -> "&8<&#E6DDACEnde&8>";
            case "PVP" -> "&8<&4PVP&8>";
            default -> "&8<&f" + string + "&8>";
        };
    }

    private static boolean isAfk(Object object) {
        try {
            String string = String.valueOf(RuntimeFixOld.call0(RuntimeFixOld.call0(object, "getWorld"), "getName"));
            return string.equalsIgnoreCase("afk");
        }
        catch (Throwable throwable) {
            return false;
        }
    }

    private static String rankColoredName(Object object) {
        try {
            Object object2 = RuntimeFixOld.call(plugin, "rankColoredName", object);
            if (object2 != null) {
                return String.valueOf(object2);
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        try {
            return String.valueOf(RuntimeFixOld.call0(object, "getName"));
        }
        catch (Throwable throwable) {
            return "Spieler";
        }
    }

    private static boolean isPlayer(Object object) {
        if (object == null) {
            return false;
        }
        try {
            return RuntimeFixOld.cls("org.bukkit.entity.Player").isInstance(object);
        }
        catch (Throwable throwable) {
            return false;
        }
    }

    private static String playerName(Object object) throws Exception {
        return String.valueOf(RuntimeFixOld.call0(object, "getName"));
    }

    private static UUID uuid(Object object) throws Exception {
        return (UUID)RuntimeFixOld.call0(object, "getUniqueId");
    }

    private static Object playerExact(String string) {
        try {
            Class<?> clazz = RuntimeFixOld.cls("org.bukkit.Bukkit");
            Method method = clazz.getMethod("getPlayerExact", String.class);
            Object object = GuiSkin490.invoke((Method)method, null, (Object[])new Object[]{string});
            if (object != null) {
                return object;
            }
            method = clazz.getMethod("getPlayer", String.class);
            return GuiSkin490.invoke((Method)method, null, (Object[])new Object[]{string});
        }
        catch (Throwable throwable) {
            return null;
        }
    }

    private static Object playerByUuid(UUID uUID) {
        try {
            return GuiSkin490.invoke((Method)RuntimeFixOld.cls("org.bukkit.Bukkit").getMethod("getPlayer", UUID.class), null, (Object[])new Object[]{uUID});
        }
        catch (Throwable throwable) {
            return null;
        }
    }

    private static List<Object> onlinePlayers() {
        try {
            Object object = GuiSkin490.invoke((Method)RuntimeFixOld.cls("org.bukkit.Bukkit").getMethod("getOnlinePlayers", new Class[0]), null, (Object[])new Object[0]);
            if (object instanceof Collection) {
                Collection collection = (Collection)object;
                return new ArrayList<Object>(collection);
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        return Collections.emptyList();
    }

    private static void setCollidable(Object object, boolean bl) {
        try {
            RuntimeFixOld.call(object, "setCollidable", bl);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static boolean hasPerm(Object object, String string) {
        try {
            return Boolean.TRUE.equals(RuntimeFixOld.call(object, "hasPermission", string));
        }
        catch (Throwable throwable) {
            return false;
        }
    }

    private static void setCancelled(Object object, boolean bl) {
        try {
            RuntimeFixOld.call(object, "setCancelled", bl);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static String plain(Object object) {
        if (object == null) {
            return "";
        }
        try {
            Class<?> clazz = RuntimeFixOld.cls("net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer");
            Object object2 = GuiSkin490.invoke((Method)clazz.getMethod("plainText", new Class[0]), null, (Object[])new Object[0]);
            for (Method method : object2.getClass().getMethods()) {
                if (!method.getName().equals("serialize") || method.getParameterCount() != 1) continue;
                return String.valueOf(GuiSkin490.invoke((Method)method, (Object)object2, (Object[])new Object[]{object}));
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        return String.valueOf(object);
    }

    private static void send(Object object, String string) {
        if (object == null) {
            return;
        }
        try {
            RuntimeFixOld.call(object, "sendMessage", RuntimeFixOld.color(string));
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static String color(String string) {
        String string2;
        if (string == null) {
            return "";
        }
        Matcher matcher = HEX.matcher(string);
        StringBuffer stringBuffer = new StringBuffer();
        while (matcher.find()) {
            string2 = matcher.group(1);
            StringBuilder stringBuilder = new StringBuilder("\u00a7x");
            for (char c : string2.toCharArray()) {
                stringBuilder.append('\u00a7').append(c);
            }
            matcher.appendReplacement(stringBuffer, Matcher.quoteReplacement(stringBuilder.toString()));
        }
        matcher.appendTail(stringBuffer);
        string2 = stringBuffer.toString();
        string2 = string2.replaceAll("(?i)&([0-9A-FK-OR])", "\u00a7$1");
        return string2;
    }

    private static void setExecutor(String string, Cmd cmd) throws Exception {
        Object object2 = RuntimeFixOld.call(plugin, "getCommand", string);
        if (object2 == null) {
            return;
        }
        Class<?> clazz = RuntimeFixOld.cls("org.bukkit.command.CommandExecutor");
        Object object3 = SafeProxy329.newProxyInstance((ClassLoader)clazz.getClassLoader(), (Class[])new Class[]{clazz}, (object, method, objectArray) -> {
            if (method.getName().equals("onCommand")) {
                try {
                    return cmd.run(objectArray[0], (String[])objectArray[3]);
                }
                catch (Throwable throwable) {
                    RuntimeFixOld.log(string + ": " + RuntimeFixOld.root(throwable));
                    return Boolean.TRUE;
                }
            }
            return RuntimeFixOld.objectMethod(object, method, objectArray);
        });
        RuntimeFixOld.call(object2, "setExecutor", object3);
        KEEP.add(object3);
    }

    private static void registerEvent(String string, String string2, boolean bl, EH eH) throws Exception {
        Class<?> clazz = RuntimeFixOld.cls("org.bukkit.event.Listener");
        Class<?> clazz2 = RuntimeFixOld.cls("org.bukkit.plugin.EventExecutor");
        Class<?> clazz3 = RuntimeFixOld.cls(string);
        Class<?> clazz4 = RuntimeFixOld.cls("org.bukkit.event.EventPriority");
        Enum enum_ = Enum.valueOf(clazz4.asSubclass(Enum.class), string2);
        Object object2 = SafeProxy329.newProxyInstance((ClassLoader)clazz.getClassLoader(), (Class[])new Class[]{clazz}, RuntimeFixOld::objectMethod);
        Object object3 = SafeProxy329.newProxyInstance((ClassLoader)clazz2.getClassLoader(), (Class[])new Class[]{clazz2}, (object, method, objectArray) -> {
            if (method.getName().equals("execute") && objectArray != null && objectArray.length >= 2) {
                try {
                    eH.run(objectArray[1]);
                }
                catch (Throwable throwable) {
                    RuntimeFixOld.log(string + ": " + RuntimeFixOld.root(throwable));
                }
                return null;
            }
            return RuntimeFixOld.objectMethod(object, method, objectArray);
        });
        KEEP.add(object2);
        KEEP.add(object3);
        Object object4 = RuntimeFixOld.call0(RuntimeFixOld.call0(plugin, "getServer"), "getPluginManager");
        Method method2 = null;
        for (Method method3 : object4.getClass().getMethods()) {
            if (!method3.getName().equals("registerEvent") || method3.getParameterCount() != 6) continue;
            method2 = method3;
            break;
        }
        if (method2 == null) {
            throw new NoSuchMethodException("registerEvent");
        }
        GuiSkin490.invoke((Method)method2, (Object)object4, (Object[])new Object[]{clazz3, object2, enum_, object3, plugin, bl});
    }

    private static void unregisterListener(Object object) throws Exception {
        Class<?> clazz = RuntimeFixOld.cls("org.bukkit.event.Listener");
        Method method = RuntimeFixOld.cls("org.bukkit.event.HandlerList").getMethod("unregisterAll", clazz);
        GuiSkin490.invoke((Method)method, null, (Object[])new Object[]{object});
    }

    private static void schedule(Runnable runnable) {
        try {
            Object object = RuntimeFixOld.call0(RuntimeFixOld.call0(plugin, "getServer"), "getScheduler");
            RuntimeFixOld.call(object, "runTask", plugin, runnable);
        }
        catch (Throwable throwable) {
            runnable.run();
        }
    }

    private static void scheduleLater(Runnable runnable, long l) {
        try {
            Object object = RuntimeFixOld.call0(RuntimeFixOld.call0(plugin, "getServer"), "getScheduler");
            RuntimeFixOld.call(object, "runTaskLater", plugin, runnable, l);
        }
        catch (Throwable throwable) {
            runnable.run();
        }
    }

    private static Object field(Object object, String string) throws Exception {
        for (Class<?> clazz = object.getClass(); clazz != null; clazz = clazz.getSuperclass()) {
            try {
                Field field = clazz.getDeclaredField(string);
                field.setAccessible(true);
                return field.get(object);
            }
            catch (NoSuchFieldException noSuchFieldException) {
                continue;
            }
        }
        throw new NoSuchFieldException(string);
    }

    private static Class<?> cls(String string) throws ClassNotFoundException {
        return Class.forName(string, true, plugin.getClass().getClassLoader());
    }

    private static Object call0(Object object, String string) throws Exception {
        return RuntimeFixOld.call(object, string, new Object[0]);
    }

    private static Object call(Object object, String string, Object ... objectArray) throws Exception {
        objectArray = FriendChat482.before((Object)object, (String)string, (Object[])objectArray);
        Method method = RuntimeFixOld.findCompatible(object.getClass(), string, objectArray);
        method.setAccessible(true);
        return GuiSkin490.invoke((Method)method, (Object)object, (Object[])objectArray);
    }

    private static Method findCompatible(Class<?> clazz, String string, Object[] objectArray) throws NoSuchMethodException {
        Object object = clazz.getMethods();
        int n = ((Method[])object).length;
        for (int i = 0; i < n; ++i) {
            Method method = object[i];
            if (!RuntimeFixOld.compatible(method, string, objectArray)) continue;
            return method;
        }
        for (object = clazz; object != null; object = ((Class)object).getSuperclass()) {
            for (Method method : ((Class)object).getDeclaredMethods()) {
                if (!RuntimeFixOld.compatible(method, string, objectArray)) continue;
                return method;
            }
        }
        throw new NoSuchMethodException(clazz.getName() + "." + string + "/" + objectArray.length);
    }

    private static boolean compatible(Method method, String string, Object[] objectArray) {
        if (!method.getName().equals(string) || method.getParameterCount() != objectArray.length) {
            return false;
        }
        Class<?>[] classArray = method.getParameterTypes();
        for (int i = 0; i < classArray.length; ++i) {
            if (objectArray[i] == null || RuntimeFixOld.wrap(classArray[i]).isAssignableFrom(objectArray[i].getClass())) continue;
            return false;
        }
        return true;
    }

    private static Class<?> wrap(Class<?> clazz) {
        if (!clazz.isPrimitive()) {
            return clazz;
        }
        if (clazz == Boolean.TYPE) {
            return Boolean.class;
        }
        if (clazz == Integer.TYPE) {
            return Integer.class;
        }
        if (clazz == Long.TYPE) {
            return Long.class;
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

    private static Object objectMethod(Object object, Method method, Object[] objectArray) {
        return switch (method.getName()) {
            case "toString" -> "TPoD-Core RuntimeFix Proxy";
            case "hashCode" -> System.identityHashCode(object);
            case "equals" -> object == (objectArray == null || objectArray.length == 0 ? null : objectArray[0]);
            default -> RuntimeFixOld.defaultValue(method.getReturnType());
        };
    }

    private static Object defaultValue(Class<?> clazz) {
        if (!clazz.isPrimitive()) {
            return null;
        }
        if (clazz == Boolean.TYPE) {
            return false;
        }
        if (clazz == Character.TYPE) {
            return Character.valueOf('\u0000');
        }
        if (clazz == Byte.TYPE) {
            return (byte)0;
        }
        if (clazz == Short.TYPE) {
            return (short)0;
        }
        if (clazz == Integer.TYPE) {
            return 0;
        }
        if (clazz == Long.TYPE) {
            return 0L;
        }
        if (clazz == Float.TYPE) {
            return Float.valueOf(0.0f);
        }
        if (clazz == Double.TYPE) {
            return 0.0;
        }
        return null;
    }

    private static void safe(String string, Throwing throwing) {
        try {
            throwing.run();
        }
        catch (Throwable throwable) {
            RuntimeFixOld.log(string + " konnte nicht geladen werden: " + RuntimeFixOld.root(throwable));
        }
    }

    private static String root(Throwable throwable) {
        Throwable throwable2;
        for (throwable2 = throwable; throwable2.getCause() != null && throwable2.getCause() != throwable2; throwable2 = throwable2.getCause()) {
        }
        return throwable2.getClass().getSimpleName() + ": " + String.valueOf(throwable2.getMessage());
    }

    private static void log(String string) {
        try {
            Object object = RuntimeFixOld.call0(plugin, "getLogger");
            RuntimeFixOld.call(object, "info", "[TPoD-Core] " + string);
        }
        catch (Throwable throwable) {
            LogBridge380.OUT.println("[TPoD-Core] " + string);
        }
    }

    static {
        KEEP = new CopyOnWriteArrayList<Object>();
        REQUESTS = new ConcurrentHashMap<UUID, Request>();
        CLICK_CD = new ConcurrentHashMap<UUID, Long>();
        LAST_GENERAL = new ConcurrentHashMap<UUID, Long>();
        LAST_TRADE = new ConcurrentHashMap<UUID, Long>();
        RECENT = new ConcurrentHashMap<UUID, Map<String, Long>>();
        HEX = Pattern.compile("(?i)#([0-9a-f]{6})");
    }

    private static interface Throwing {
        public void run() throws Exception;
    }

    private static interface Cmd {
        public boolean run(Object var1, String[] var2) throws Exception;
    }

    private static interface EH {
        public void run(Object var1) throws Exception;
    }

    private record Request(UUID requester, UUID target, String requesterName, boolean here, long created) {
    }
}

