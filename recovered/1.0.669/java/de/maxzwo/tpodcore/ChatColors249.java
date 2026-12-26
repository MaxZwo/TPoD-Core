/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  de.maxzwo.tpodcore.ChatColorHexDisplayFix397
 *  de.maxzwo.tpodcore.ChatColors509
 *  de.maxzwo.tpodcore.ChatSmileysSystem170
 *  de.maxzwo.tpodcore.FriendChat482
 *  de.maxzwo.tpodcore.GuiSkin490
 *  de.maxzwo.tpodcore.SafeProxy329
 *  de.maxzwo.tpodcore.TooltipCompat
 *  de.maxzwo.tpodcore.Ui501
 */
package de.maxzwo.tpodcore;

import de.maxzwo.tpodcore.ChatColorHexDisplayFix397;
import de.maxzwo.tpodcore.ChatColors509;
import de.maxzwo.tpodcore.ChatSmileysSystem170;
import de.maxzwo.tpodcore.FriendChat482;
import de.maxzwo.tpodcore.GuiSkin490;
import de.maxzwo.tpodcore.SafeProxy329;
import de.maxzwo.tpodcore.TooltipCompat;
import de.maxzwo.tpodcore.Ui501;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class ChatColors249 {
    private static final ThreadLocal<Set<Character>> ALLOWED = ThreadLocal.withInitial(HashSet::new);
    private static final Map<Character, String> MAP = new LinkedHashMap<Character, String>();
    private static final List<Object> KEEP = new ArrayList<Object>();
    private static Object plugin;
    private static boolean started;

    private ChatColors249() {
    }

    public static synchronized void start(Object object) {
        if (started) {
            return;
        }
        plugin = object;
        try {
            ChatColors249.forceBundledChatColorConfig();
        }
        catch (Throwable throwable) {
            ChatColors249.log("HeadValue config migration: " + ChatColors249.root(throwable));
        }
        try {
            ChatColors249.registerModernContext();
        }
        catch (Throwable throwable) {
            ChatColors249.log("Modern chat marker: " + ChatColors249.root(throwable));
        }
        try {
            ChatColors249.registerLegacyContext();
        }
        catch (Throwable throwable) {
            ChatColors249.log("Legacy chat marker: " + ChatColors249.root(throwable));
        }
        try {
            ChatColors249.registerSign();
        }
        catch (Throwable throwable) {
            ChatColors249.log("Sign transform: " + ChatColors249.root(throwable));
        }
        try {
            ChatColors249.registerChatColorCommand();
        }
        catch (Throwable throwable) {
            ChatColors249.log("ChatColor command: " + ChatColors249.root(throwable));
        }
        started = true;
    }

    private static void forceBundledChatColorConfig() {
    }

    public static String replaceSmileys(String string) {
        if ((string = ChatSmileysSystem170.replaceSmileys((String)string)) == null) {
            return null;
        }
        for (Map.Entry<Character, String> entry : MAP.entrySet()) {
            String string2 = "\ue000" + String.valueOf(entry.getKey()) + "\ue001";
            string = string.replace(string2, ChatColors249.legacyHex(entry.getValue()));
        }
        return string;
    }

    private static String replaceCode(String string, char c, String string2) {
        string = string.replace("&" + c, string2);
        string = string.replace("&" + Character.toUpperCase(c), string2);
        return string;
    }

    private static String legacyHex(String string) {
        StringBuilder stringBuilder = new StringBuilder("\u00a7x");
        for (char c : string.toCharArray()) {
            stringBuilder.append('\u00a7').append(c);
        }
        return stringBuilder.toString();
    }

    private static String color(String object) {
        if (object == null) {
            return "";
        }
        int n = 0;
        while (n + 7 < ((String)object).length()) {
            String string;
            if (((String)object).charAt(n) == '&' && ((String)object).charAt(n + 1) == '#' && (string = ((String)object).substring(n + 2, n + 8)).matches("[0-9A-Fa-f]{6}")) {
                object = ((String)object).substring(0, n) + ChatColors249.legacyHex(string.toUpperCase(Locale.ROOT)) + ((String)object).substring(n + 8);
                n += 13;
            }
            ++n;
        }
        return ((String)object).replace('&', '\u00a7');
    }

    private static void registerModernContext() throws Exception {
        ChatColors249.register("io.papermc.paper.event.player.AsyncChatEvent", "LOWEST", object -> {
            Object object2 = ChatColors249.callPublic(object, "io.papermc.paper.event.player.AsyncChatEvent", "getPlayer", new Object[0]);
            Object object3 = ChatColors249.callPublic(object, "io.papermc.paper.event.player.AsyncChatEvent", "message", new Object[0]);
            if (object3 == null) {
                return;
            }
            String string = ChatColors249.componentToPlain(object3);
            String string2 = ChatColors249.markAllowedCodes(string, object2);
            if (string2.equals(string)) {
                return;
            }
            ClassLoader classLoader = plugin.getClass().getClassLoader();
            Class<?> clazz = Class.forName("net.kyori.adventure.text.Component", true, classLoader);
            Object object4 = GuiSkin490.invoke((Method)clazz.getMethod("text", String.class), null, (Object[])new Object[]{string2});
            ChatColors249.callPublic(object, "io.papermc.paper.event.player.AsyncChatEvent", "message", object4);
        });
    }

    private static void registerLegacyContext() throws Exception {
        ChatColors249.register("org.bukkit.event.player.AsyncPlayerChatEvent", "LOWEST", object -> {
            Object object2 = ChatColors249.callPublic(object, "org.bukkit.event.player.AsyncPlayerChatEvent", "getPlayer", new Object[0]);
            Object object3 = ChatColors249.callPublic(object, "org.bukkit.event.player.AsyncPlayerChatEvent", "getMessage", new Object[0]);
            if (object3 == null) {
                return;
            }
            String string = String.valueOf(object3);
            String string2 = ChatColors249.markAllowedCodes(string, object2);
            if (!string2.equals(string)) {
                ChatColors249.callPublic(object, "org.bukkit.event.player.AsyncPlayerChatEvent", "setMessage", string2);
            }
        });
    }

    private static String markAllowedCodes(String string, Object object) throws Exception {
        if (string == null) {
            return null;
        }
        String string2 = string;
        boolean bl = Boolean.TRUE.equals(ChatColors249.call(object, "isOp", new Object[0]));
        for (Map.Entry<Character, String> entry : MAP.entrySet()) {
            char c = entry.getKey().charValue();
            if (!bl && !Boolean.TRUE.equals(ChatColors249.call(object, "hasPermission", "tpodcore.chatcolor." + c))) continue;
            String string3 = "\ue000" + c + "\ue001";
            string2 = string2.replace("&" + c, string3).replace("&" + Character.toUpperCase(c), string3);
        }
        return string2;
    }

    private static Set<Character> allowedCodes(Object object) throws Exception {
        HashSet<Character> hashSet = new HashSet<Character>();
        boolean bl = Boolean.TRUE.equals(ChatColors249.call(object, "isOp", new Object[0]));
        for (char c : MAP.keySet()) {
            if (!bl && !Boolean.TRUE.equals(ChatColors249.call(object, "hasPermission", "tpodcore.chatcolor." + c))) continue;
            hashSet.add(Character.valueOf(c));
        }
        return hashSet;
    }

    private static String translateAllAllowed(String string, Object object) throws Exception {
        char c;
        if (string == null) {
            return null;
        }
        String string2 = string;
        boolean bl = Boolean.TRUE.equals(ChatColors249.call(object, "isOp", new Object[0]));
        for (Map.Entry<Character, String> entry : MAP.entrySet()) {
            c = entry.getKey().charValue();
            if (!bl && !Boolean.TRUE.equals(ChatColors249.call(object, "hasPermission", "tpodcore.chatcolor." + c))) continue;
            string2 = ChatColors249.replaceCode(string2, c, ChatColors249.legacyHex(entry.getValue()));
        }
        String string3 = "0123456789abcdeflmnor";
        for (int i = 0; i < string3.length(); ++i) {
            c = string3.charAt(i);
            if (!bl && !Boolean.TRUE.equals(ChatColors249.call(object, "hasPermission", "tpodcore.chatcolor." + c))) continue;
            string2 = string2.replace("&" + c, "\u00a7" + c).replace("&" + Character.toUpperCase(c), "\u00a7" + c);
        }
        return string2;
    }

    private static void registerLegacyChatTransform() throws Exception {
        ChatColors249.register("org.bukkit.event.player.AsyncPlayerChatEvent", "HIGHEST", object -> {
            Object object2 = ChatColors249.call(object, "getPlayer", new Object[0]);
            Object object3 = ChatColors249.call(object, "getMessage", new Object[0]);
            if (object3 == null) {
                return;
            }
            String string = ChatColors249.translateAllAllowed(String.valueOf(object3), object2);
            ChatColors249.call(object, "setMessage", string);
        });
    }

    private static Object plainSerializer() throws Exception {
        Class<?> clazz = Class.forName("net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer", true, plugin.getClass().getClassLoader());
        return GuiSkin490.invoke((Method)clazz.getMethod("plainText", new Class[0]), null, (Object[])new Object[0]);
    }

    private static Object legacySerializer() throws Exception {
        Class<?> clazz = Class.forName("net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer", true, plugin.getClass().getClassLoader());
        return GuiSkin490.invoke((Method)clazz.getMethod("legacySection", new Class[0]), null, (Object[])new Object[0]);
    }

    private static String componentToPlain(Object object) throws Exception {
        ClassLoader classLoader = plugin.getClass().getClassLoader();
        Class<?> clazz = Class.forName("net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer", true, classLoader);
        Class<?> clazz2 = Class.forName("net.kyori.adventure.text.Component", true, classLoader);
        Object object2 = GuiSkin490.invoke((Method)clazz.getMethod("plainText", new Class[0]), null, (Object[])new Object[0]);
        Method method = clazz.getMethod("serialize", clazz2);
        return String.valueOf(GuiSkin490.invoke((Method)method, (Object)object2, (Object[])new Object[]{object}));
    }

    private static Object legacyToComponent(String string) throws Exception {
        ClassLoader classLoader = plugin.getClass().getClassLoader();
        Class<?> clazz = Class.forName("net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer", true, classLoader);
        Object object = GuiSkin490.invoke((Method)clazz.getMethod("legacySection", new Class[0]), null, (Object[])new Object[0]);
        Method method = clazz.getMethod("deserialize", String.class);
        return GuiSkin490.invoke((Method)method, (Object)object, (Object[])new Object[]{string});
    }

    private static void registerAdventureChatTransform() throws Exception {
        ChatColors249.register("io.papermc.paper.event.player.AsyncChatEvent", "HIGHEST", object -> {
            Object object2 = ChatColors249.call(object, "getPlayer", new Object[0]);
            Object object3 = ChatColors249.call(object, "message", new Object[0]);
            if (object3 == null) {
                return;
            }
            String string = ChatColors249.componentToPlain(object3);
            String string2 = ChatColors249.translateAllAllowed(string, object2);
            if (string2.equals(string)) {
                return;
            }
            Object object4 = ChatColors249.legacyToComponent(string2);
            ChatColors249.call(object, "message", object4);
        });
    }

    private static void registerSign() throws Exception {
        ChatColors249.register("org.bukkit.event.block.SignChangeEvent", "HIGHEST", object -> {
            Object object2 = ChatColors249.call(object, "getPlayer", new Object[0]);
            for (int i = 0; i < 4; ++i) {
                String string;
                Object object3;
                boolean bl = false;
                try {
                    object3 = ChatColors249.call(object, "line", i);
                    if (object3 != null) {
                        string = ChatColors249.componentToPlain(object3);
                        String string2 = ChatColors249.translateAllAllowed(string, object2);
                        if (!string2.equals(string)) {
                            ChatColors249.call(object, "line", i, ChatColors249.legacyToComponent(string2));
                        }
                        bl = true;
                    }
                }
                catch (Throwable throwable) {
                    // empty catch block
                }
                if (bl) continue;
                try {
                    object3 = ChatColors249.call(object, "getLine", i);
                    String string3 = string = object3 == null ? null : String.valueOf(object3);
                    if (string == null) continue;
                    string = ChatColors249.translateAllAllowed(string, object2);
                    ChatColors249.call(object, "setLine", i, string);
                    continue;
                }
                catch (Throwable throwable) {
                    // empty catch block
                }
            }
        });
    }

    private static void registerChatColorCommand() throws Exception {
        ChatColors249.register("org.bukkit.event.player.PlayerCommandPreprocessEvent", "LOWEST", object -> {
            String string = String.valueOf(ChatColors249.call(object, "getMessage", new Object[0]));
            String string2 = string.trim().toLowerCase(Locale.ROOT);
            if (!string2.equals("/chatcolores") && !string2.equals("/chatcolors")) {
                return;
            }
            ChatColors249.call(object, "setCancelled", true);
            Object object2 = ChatColors249.call(object, "getPlayer", new Object[0]);
            ChatColors249.openMenu(object2);
        });
    }

    private static void openMenu(Object object) throws Exception {
        String[] stringArray;
        String[] stringArray2;
        int n2;
        ChatColors509.prepare((Object)plugin);
        ClassLoader classLoader = plugin.getClass().getClassLoader();
        Object object3 = ChatColors249.call(plugin, "getConfig", new Object[0]);
        String string = ChatColors249.cfgString(object3, "befehle-regeln.chatcolors.title", "&8Chatfarben");
        Class<?> clazz = Class.forName("de.maxzwo.befehleregeln.gui.ChatColorMenuHolder", true, classLoader);
        Object obj = clazz.getConstructor(new Class[0]).newInstance(new Object[0]);
        Class<?> clazz2 = Class.forName("org.bukkit.inventory.InventoryHolder", true, classLoader);
        Class<?> clazz3 = Class.forName("org.bukkit.Bukkit", true, classLoader);
        Object object4 = GuiSkin490.invoke((Method)clazz3.getMethod("createInventory", clazz2, Integer.TYPE, String.class), null, (Object[])new Object[]{obj, 54, ChatColors249.color(string)});
        ChatColors249.call(obj, "setInventory", object4);
        String string2 = ChatColors249.cfgString(object3, "befehle-regeln.chatcolors.filler.material", "WHITE_STAINED_GLASS_PANE");
        String string3 = ChatColors249.cfgString(object3, "befehle-regeln.chatcolors.filler.name", " ");
        Object object5 = ChatColors249.makeSimpleItem(classLoader, string2, ChatColors249.color(string3));
        for (n2 = 0; n2 <= 3; ++n2) {
            ChatColors249.invSet(object4, n2, object5);
        }
        for (n2 = 5; n2 <= 8; ++n2) {
            ChatColors249.invSet(object4, n2, object5);
        }
        String string4 = ChatColors249.cfgString(object3, "befehle-regeln.chatcolors.minecraft-info-item.material", "CREEPER_BANNER_PATTERN");
        int n3 = ChatColors249.cfgInt(object3, "befehle-regeln.chatcolors.minecraft-info-item.slot", 4);
        String string5 = ChatColors249.cfgString(object3, "befehle-regeln.chatcolors.minecraft-info-item.name", "&2Minecraft Farben");
        Object object6 = ChatColors249.makeSimpleItem(classLoader, string4, ChatColors249.color(string5));
        if (n3 >= 0 && n3 < 54) {
            ChatColors249.invSet(object4, n3, object6);
        }
        String[] object7 = stringArray2 = new String[]{"black", "dark_blue", "dark_green", "dark_aqua", "dark_red", "dark_purple", "gold", "gray", "dark_gray", "blue", "green", "aqua", "red", "light_purple", "yellow", "white", "l", "m", "n", "o", "r"};
        int object8 = object7.length;
        for (int stringArray22 = 0; stringArray22 < object8; ++stringArray22) {
            String string6 = object7[stringArray22];
            ChatColors249.addConfiguredItem(object3, object4, object, string6, false);
        }
        Object object2 = ChatColors249.makeSimpleItem(classLoader, "PURPLE_STAINED_GLASS_PANE", " ");
        for (object8 = 36; object8 <= 39; ++object8) {
            ChatColors249.invSet(object4, object8, object2);
        }
        for (object8 = 41; object8 <= 44; ++object8) {
            ChatColors249.invSet(object4, object8, object2);
        }
        Object object9 = ChatColors249.makeSimpleItem(classLoader, "NETHER_STAR", ChatColors249.color("&eTPoD Farben"));
        ChatColors249.invSet(object4, 40, object9);
        for (String string7 : stringArray = new String[]{"g", "h", "i", "j", "p", "q"}) {
            ChatColors249.addConfiguredItem(object3, object4, object, string7, true);
        }
        Class<?> clazz4 = Class.forName("org.bukkit.entity.Player", true, classLoader);
        Class<?> clazz5 = Class.forName("org.bukkit.inventory.Inventory", true, classLoader);
        GuiSkin490.invoke((Method)clazz4.getMethod("openInventory", clazz5), (Object)object, (Object[])new Object[]{object4});
        ChatColors509.extra((Object)object);
    }

    private static void addConfiguredItem(Object object, Object object2, Object object3, String string, boolean bl) throws Exception {
        String string2;
        Object object4;
        Object object5;
        Object object6;
        if (ChatColors509.hidden((Object)object, (String)string)) {
            return;
        }
        String string3 = "befehle-regeln.chatcolors.items." + string + ".";
        int n = ChatColors249.cfgInt(object, string3 + "slot", -1);
        if (n < 0 || n >= 54) {
            return;
        }
        String string4 = ChatColors249.cfgString(object, string3 + "permission", "");
        boolean bl2 = Boolean.TRUE.equals(ChatColors509.previewCall((Object)object3, (String)"isOp", (Object[])new Object[0]));
        if (bl && !bl2 && !string4.isEmpty() && !Boolean.TRUE.equals(ChatColors509.previewCall((Object)object3, (String)"hasPermission", (Object[])new Object[]{string4}))) {
            return;
        }
        String string5 = ChatColors249.cfgString(object, string3 + "head-value", "");
        if (string5.isBlank()) {
            string5 = ChatColors249.cfgString(object, string3 + "headvalue", "");
        }
        if (string5.isBlank()) {
            string5 = ChatColors249.cfgString(object, string3 + "value", "");
        }
        if (string5.isBlank()) {
            string5 = ChatColors249.cfgString(object, string3 + "texture-url", "");
        }
        if ((object6 = ChatColors509.previewCall((Object)(object5 = ChatColors249.makeHead(plugin.getClass().getClassLoader(), string5)), (String)"getItemMeta", (Object[])new Object[0])) == null) {
            return;
        }
        String string6 = ChatColors249.cfgString(object, string3 + "code", "");
        String string7 = ChatColors249.cfgString(object, string3 + "example-text", "&fEinen wundersch\u00f6nen Tag!");
        String string8 = ChatColors249.cfgString(object, string3 + "apply-text", "&8[&e\u2b50&8] &7Anwendbar mit: &bHero");
        String string9 = ChatColors249.cfgString(object, string3 + "hex", "");
        string9 = ChatColorHexDisplayFix397.canonicalHex((boolean)bl, (String)string6, (String)string9);
        if (bl && string9.isBlank() && string6.length() == 2 && string6.charAt(0) == '&') {
            string9 = MAP.get(Character.valueOf(Character.toLowerCase(string6.charAt(1))));
        }
        if (bl && !string9.isBlank() && string6.length() == 2 && string6.charAt(0) == '&') {
            Object object7 = object4 = string9.startsWith("#") ? string9.substring(1) : string9;
            string2 = ((String)object4).matches("[0-9A-Fa-f]{6}") ? "\u00a77Chatcode: " + ChatColors249.legacyHex(((String)object4).toUpperCase(Locale.ROOT)) + string6 : "\u00a77Chatcode: \u00a7f" + string6;
        } else {
            char c;
            string2 = string6.length() == 2 && string6.charAt(0) == '&' ? ("0123456789abcdef".indexOf(c = Character.toLowerCase(string6.charAt(1))) >= 0 ? "\u00a77Chatcode: \u00a7" + c + string6 : "\u00a77Chatcode: \u00a7f" + string6) : "\u00a77Chatcode: \u00a7f" + string6;
        }
        ChatColors509.previewCall((Object)object6, (String)"setDisplayName", (Object[])new Object[]{string2});
        object4 = Arrays.asList(ChatColors249.color("&7Beispieltext: " + string7), "", ChatColors249.color(string8));
        ChatColors509.previewCall((Object)object6, (String)"setLore", (Object[])new Object[]{object4});
        ChatColors509.previewCall((Object)object5, (String)"setItemMeta", (Object[])new Object[]{object6});
        ChatColors249.invSet(object2, n, object5);
    }

    private static Object makeHead(ClassLoader classLoader, String string) throws Exception {
        return Ui501.head((String)string);
    }

    private static String decodeTextureUrl(String string) {
        if (string == null || string.isBlank()) {
            return "";
        }
        String string2 = string.trim();
        if (string2.startsWith("http://") || string2.startsWith("https://")) {
            return string2.replace("http://textures.minecraft.net/", "https://textures.minecraft.net/").replace("texttures.minecraft.net", "textures.minecraft.net").replace("/textture/", "/texture/");
        }
        try {
            String string3 = new String(Base64.getDecoder().decode(string2), StandardCharsets.UTF_8);
            int n = string3.indexOf("\"url\"");
            if (n < 0) {
                return "";
            }
            n = string3.indexOf(58, n);
            int n2 = string3.indexOf(34, n + 1);
            int n3 = string3.indexOf(34, n2 + 1);
            if (n2 < 0 || n3 < 0) {
                return "";
            }
            return string3.substring(n2 + 1, n3).replace("\\/", "/").replace("http://textures.minecraft.net/", "https://textures.minecraft.net/").replace("texttures.minecraft.net", "textures.minecraft.net").replace("/textture/", "/texture/");
        }
        catch (Throwable throwable) {
            return "";
        }
    }

    private static Object makeSimpleItem(ClassLoader classLoader, String string, String string2) throws Exception {
        Object object;
        Class<?> clazz = Class.forName("org.bukkit.Material", true, classLoader);
        try {
            object = GuiSkin490.invoke((Method)clazz.getMethod("valueOf", String.class), null, (Object[])new Object[]{string});
        }
        catch (Throwable throwable) {
            object = GuiSkin490.invoke((Method)clazz.getMethod("valueOf", String.class), null, (Object[])new Object[]{"PLAYER_HEAD"});
        }
        Class<?> clazz2 = Class.forName("org.bukkit.inventory.ItemStack", true, classLoader);
        Object obj = clazz2.getConstructor(clazz).newInstance(object);
        Object object2 = ChatColors249.call(obj, "getItemMeta", new Object[0]);
        TooltipCompat.hideIfPane((Object)object2, (String)string);
        if (object2 != null) {
            ChatColors249.call(object2, "setDisplayName", string2);
            ChatColors249.call(obj, "setItemMeta", object2);
        }
        return GuiSkin490.icon(obj, (String)"de/maxzwo/tpodcore/ChatColors249", (int)-1);
    }

    private static void invSet(Object object, int n, Object object2) throws Exception {
        ClassLoader classLoader = plugin.getClass().getClassLoader();
        Class<?> clazz = Class.forName("org.bukkit.inventory.Inventory", true, classLoader);
        Class<?> clazz2 = Class.forName("org.bukkit.inventory.ItemStack", true, classLoader);
        GuiSkin490.invoke((Method)clazz.getMethod("setItem", Integer.TYPE, clazz2), (Object)object, (Object[])new Object[]{n, object2});
    }

    private static String cfgString(Object object, String string, String string2) {
        try {
            Object object2 = ChatColors249.call(object, "getString", string, string2);
            return object2 == null ? string2 : String.valueOf(object2);
        }
        catch (Throwable throwable) {
            return string2;
        }
    }

    private static int cfgInt(Object object, String string, int n) {
        try {
            Object object2 = ChatColors249.call(object, "getInt", string, n);
            return object2 instanceof Number ? ((Number)object2).intValue() : n;
        }
        catch (Throwable throwable) {
            return n;
        }
    }

    private static void register(String string, String string2, Fn fn) throws Exception {
        ClassLoader classLoader = plugin.getClass().getClassLoader();
        Class<?> clazz = Class.forName(string, true, classLoader);
        Class<?> clazz2 = Class.forName("org.bukkit.event.Listener", true, classLoader);
        Class<?> clazz3 = Class.forName("org.bukkit.plugin.EventExecutor", true, classLoader);
        Class<?> clazz4 = Class.forName("org.bukkit.event.EventPriority", true, classLoader);
        Object object2 = SafeProxy329.newProxyInstance((ClassLoader)classLoader, (Class[])new Class[]{clazz2}, (object, method, objectArray) -> ChatColors249.obj(object, method, objectArray));
        Object object3 = SafeProxy329.newProxyInstance((ClassLoader)classLoader, (Class[])new Class[]{clazz3}, (object, method, objectArray) -> {
            if (method.getName().equals("execute")) {
                fn.run(objectArray[1]);
                return null;
            }
            return ChatColors249.obj(object, method, objectArray);
        });
        KEEP.add(object2);
        KEEP.add(object3);
        Object object4 = GuiSkin490.invoke((Method)Class.forName("org.bukkit.Bukkit", true, classLoader).getMethod("getPluginManager", new Class[0]), null, (Object[])new Object[0]);
        Method method2 = null;
        for (Method method3 : object4.getClass().getMethods()) {
            if (!method3.getName().equals("registerEvent") || method3.getParameterCount() != 6) continue;
            method2 = method3;
            break;
        }
        Enum enum_ = Enum.valueOf(clazz4.asSubclass(Enum.class), string2);
        GuiSkin490.invoke((Method)method2, (Object)object4, (Object[])new Object[]{clazz, object2, enum_, object3, plugin, false});
    }

    private static Object obj(Object object, Method method, Object[] objectArray) {
        return switch (method.getName()) {
            case "toString" -> "ChatColors249";
            case "hashCode" -> System.identityHashCode(object);
            case "equals" -> object == (objectArray == null ? null : objectArray[0]);
            default -> null;
        };
    }

    private static Object callPublic(Object object, String string, String string2, Object ... objectArray) throws Exception {
        ClassLoader classLoader = plugin.getClass().getClassLoader();
        Class<?> clazz = Class.forName(string, true, classLoader);
        Method method = null;
        block0: for (Method method2 : clazz.getMethods()) {
            if (!method2.getName().equals(string2) || method2.getParameterCount() != objectArray.length) continue;
            Class<?>[] classArray = method2.getParameterTypes();
            for (int i = 0; i < classArray.length; ++i) {
                if (objectArray[i] != null && !ChatColors249.wrap(classArray[i]).isAssignableFrom(objectArray[i].getClass())) continue block0;
            }
            method = method2;
            break;
        }
        if (method == null) {
            throw new NoSuchMethodException(string + "." + string2);
        }
        return GuiSkin490.invoke(method, (Object)object, (Object[])objectArray);
    }

    private static Object call(Object object, String string, Object ... objectArray) throws Exception {
        objectArray = FriendChat482.before((Object)object, (String)string, (Object[])objectArray);
        Method method = null;
        block4: for (Method method2 : object.getClass().getMethods()) {
            if (!method2.getName().equals(string) || method2.getParameterCount() != objectArray.length) continue;
            Class<?>[] object2 = method2.getParameterTypes();
            for (int method3 = 0; method3 < object2.length; ++method3) {
                Class<?> clazz;
                if (objectArray[method3] != null && !(clazz = ChatColors249.wrap(object2[method3])).isAssignableFrom(objectArray[method3].getClass())) continue block4;
            }
            method = method2;
            break;
        }
        if (method == null) {
            throw new NoSuchMethodException(String.valueOf(object.getClass()) + "." + string);
        }
        try {
            return GuiSkin490.invoke(method, (Object)object, (Object[])objectArray);
        }
        catch (IllegalAccessException illegalAccessException) {
            for (Class<?> clazz : object.getClass().getInterfaces()) {
                try {
                    Method method2 = clazz.getMethod(string, method.getParameterTypes());
                    return GuiSkin490.invoke((Method)method2, (Object)object, (Object[])objectArray);
                }
                catch (NoSuchMethodException noSuchMethodException) {
                }
            }
            throw illegalAccessException;
        }
    }

    private static Method findCompatible(Class<?> clazz, String string, Object[] objectArray) {
        for (Method method : clazz.getMethods()) {
            if (!method.getName().equals(string) || method.getParameterCount() != objectArray.length) continue;
            Class<?>[] classArray = method.getParameterTypes();
            boolean bl = true;
            for (int i = 0; i < classArray.length; ++i) {
                Class<?> clazz2;
                if (objectArray[i] == null || (clazz2 = ChatColors249.wrap(classArray[i])).isAssignableFrom(objectArray[i].getClass())) continue;
                bl = false;
                break;
            }
            if (!bl) continue;
            return method;
        }
        return null;
    }

    private static Class<?> wrap(Class<?> clazz) {
        if (!clazz.isPrimitive()) {
            return clazz;
        }
        if (clazz == Integer.TYPE) {
            return Integer.class;
        }
        if (clazz == Boolean.TYPE) {
            return Boolean.class;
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

    private static void log(String string) {
        try {
            Object object = ChatColors249.call(plugin, "getLogger", new Object[0]);
            ChatColors249.call(object, "warning", "[263] ChatColors: " + string);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static String root(Throwable throwable) {
        while (throwable instanceof InvocationTargetException && ((InvocationTargetException)throwable).getTargetException() != null) {
            throwable = ((InvocationTargetException)throwable).getTargetException();
        }
        return throwable.getClass().getSimpleName() + ": " + throwable.getMessage();
    }

    static {
        MAP.put(Character.valueOf('g'), "0088FF");
        MAP.put(Character.valueOf('h'), "85D344");
        MAP.put(Character.valueOf('i'), "5A0CEC");
        MAP.put(Character.valueOf('j'), "E8CE9B");
        MAP.put(Character.valueOf('p'), "712E36");
        MAP.put(Character.valueOf('q'), "FC5E1F");
        MAP.put(Character.valueOf('s'), "6340A3");
    }

    private static interface Fn {
        public void run(Object var1) throws Exception;
    }
}

