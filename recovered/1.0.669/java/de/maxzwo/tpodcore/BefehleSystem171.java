/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  de.maxzwo.tpodcore.LogBridge380
 *  de.maxzwo.tpodcore.Reflect168
 *  de.maxzwo.tpodcore.SafeProxy329
 */
package de.maxzwo.tpodcore;

import de.maxzwo.tpodcore.LogBridge380;
import de.maxzwo.tpodcore.Reflect168;
import de.maxzwo.tpodcore.SafeProxy329;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

public final class BefehleSystem171 {
    private static Object plugin;
    private static Object executor;

    private BefehleSystem171() {
    }

    public static synchronized void start(Object object2) throws Exception {
        plugin = object2;
        Object object3 = Reflect168.call((Object)plugin, (String)"getCommand", (Object[])new Object[]{"command"});
        if (object3 == null) {
            return;
        }
        ClassLoader classLoader = plugin.getClass().getClassLoader();
        Class<?> clazz = Class.forName("org.bukkit.command.CommandExecutor", true, classLoader);
        executor = SafeProxy329.newProxyInstance((ClassLoader)classLoader, (Class[])new Class[]{clazz}, (object, method, objectArray) -> {
            if (method.getDeclaringClass() == Object.class) {
                return switch (method.getName()) {
                    case "toString" -> "TPoD-Befehle-Executor-173";
                    case "hashCode" -> System.identityHashCode(object);
                    case "equals" -> object == (objectArray == null ? null : objectArray[0]);
                    default -> null;
                };
            }
            if (!"onCommand".equals(method.getName()) || objectArray == null || objectArray.length < 1) {
                return BefehleSystem171.defaultValue(method.getReturnType());
            }
            Object object2 = objectArray[0];
            if (!BefehleSystem171.isPlayer(object2)) {
                Reflect168.send((Object)object2, (String)"&cDieser Befehl ist nur f\u00fcr Spieler.");
                return true;
            }
            try {
                BefehleSystem171.openBook(object2);
            }
            catch (Throwable throwable) {
                Reflect168.send((Object)object2, (String)"&cDas Befehlsbuch konnte nicht ge\u00f6ffnet werden.");
                BefehleSystem171.log("Befehlsbuch Fehler: " + BefehleSystem171.root(throwable));
            }
            return true;
        });
        Reflect168.call((Object)object3, (String)"setExecutor", (Object[])new Object[]{executor});
        BefehleSystem171.log("[173] /command + /befehle dynamisch gebunden; /gamemode und /gm werden ausgefiltert.");
    }

    private static boolean isPlayer(Object object) {
        try {
            Class<?> clazz = Class.forName("org.bukkit.entity.Player", true, plugin.getClass().getClassLoader());
            return clazz.isInstance(object);
        }
        catch (Throwable throwable) {
            return false;
        }
    }

    private static void openBook(Object object) throws Exception {
        ClassLoader classLoader = plugin.getClass().getClassLoader();
        Class<?> clazz = Class.forName("org.bukkit.Material", true, classLoader);
        Enum enum_ = Enum.valueOf(clazz.asSubclass(Enum.class), "WRITTEN_BOOK");
        Class<?> clazz2 = Class.forName("org.bukkit.inventory.ItemStack", true, classLoader);
        Object obj = clazz2.getConstructor(clazz).newInstance(enum_);
        Object object2 = Reflect168.call(obj, (String)"getItemMeta", (Object[])new Object[0]);
        Object object3 = Reflect168.call((Object)plugin, (String)"getConfig", (Object[])new Object[0]);
        String string = BefehleSystem171.cfgString(object3, "befehle-regeln.commands-book.title", "Befehle");
        String string2 = BefehleSystem171.cfgString(object3, "befehle-regeln.commands-book.author", "Server");
        Reflect168.call((Object)object2, (String)"setTitle", (Object[])new Object[]{Reflect168.color((String)string)});
        Reflect168.call((Object)object2, (String)"setAuthor", (Object[])new Object[]{Reflect168.color((String)string2)});
        List<String> list = BefehleSystem171.collectCommandLines(object3);
        int n = list.size();
        int n2 = BefehleSystem171.cfgInt(object3, "befehle-regeln.commands-book.lines-per-page", 12);
        int n3 = Math.max(1, n2 - 2);
        String string3 = BefehleSystem171.findFirstHeader(object3);
        if (string3 == null || string3.isBlank()) {
            string3 = BefehleSystem171.cfgString(object3, "befehle-regeln.commands-book.header", "&9&lAlle Befehle &8<Zahl>");
        }
        string3 = BefehleSystem171.withCount(string3, n);
        String string4 = BefehleSystem171.findSeparator(object3);
        if (string4 == null || string4.isBlank()) {
            string4 = "&0\u02d7\u02d7\u02d7\u02d7\u02d7\u02d7\u02d7\u02d7\u02d7\u02d7\u02d7\u02d7\u02d7\u02d7\u02d7\u02d7\u02d7\u02d7\u02d7\u02d7\u02d7\u02d7\u02d7\u02d7\u02d7\u02d7\u02d7\u02d7\u02d7\u02d7\u02d7\u02d7\u02d7\u02d7";
        }
        ArrayList<String> arrayList = new ArrayList<String>();
        if (list.isEmpty()) {
            arrayList.add(Reflect168.color((String)(string3 + "\n\n&cKeine Eintr\u00e4ge gefunden.")));
        } else {
            int n4 = 0;
            int n5 = 0;
            while (n4 < list.size()) {
                int n6 = Math.min(list.size(), n4 + n3);
                StringBuilder stringBuilder = new StringBuilder();
                stringBuilder.append(Reflect168.color((String)(n5 == 0 ? string3 : string4))).append('\n').append('\n');
                for (int i = n4; i < n6; ++i) {
                    if (i > n4) {
                        stringBuilder.append('\n');
                    }
                    stringBuilder.append(Reflect168.color((String)list.get(i)));
                }
                arrayList.add(stringBuilder.toString());
                n4 += n3;
                ++n5;
            }
        }
        Reflect168.call((Object)object2, (String)"addPage", (Object[])new Object[]{arrayList.toArray(new String[0])});
        Reflect168.call(obj, (String)"setItemMeta", (Object[])new Object[]{object2});
        Reflect168.call((Object)object, (String)"openBook", (Object[])new Object[]{obj});
    }

    private static List<String> collectCommandLines(Object object) {
        String string;
        Object e;
        Iterator iterator;
        Object object2;
        Object object3;
        ArrayList<String> arrayList = new ArrayList<String>();
        for (int i = 1; i <= 100; ++i) {
            try {
                object3 = Reflect168.call((Object)object, (String)"getStringList", (Object[])new Object[]{"befehle-regeln.commands-book.pages.page-" + i});
            }
            catch (Throwable throwable) {
                break;
            }
            if (!(object3 instanceof List) || (object2 = (List)object3).isEmpty()) {
                if (i != 1) break;
                continue;
            }
            iterator = object2.iterator();
            while (iterator.hasNext()) {
                e = iterator.next();
                string = String.valueOf(e);
                if (!BefehleSystem171.looksLikeCommandLine(string) || BefehleSystem171.isGamemodeLine(string)) continue;
                arrayList.add(string);
            }
        }
        if (arrayList.isEmpty()) {
            try {
                Object object4 = Reflect168.call((Object)object, (String)"getStringList", (Object[])new Object[]{"befehle-regeln.commands-book.commands"});
                if (object4 instanceof List) {
                    object3 = (List)object4;
                    object2 = BefehleSystem171.cfgString(object, "befehle-regeln.commands-book.command-prefix", "\u25ba ");
                    iterator = object3.iterator();
                    while (iterator.hasNext()) {
                        e = iterator.next();
                        string = String.valueOf(e).trim();
                        if (string.isEmpty() || BefehleSystem171.isGamemodeCommand(string)) continue;
                        arrayList.add("&9" + (String)object2 + "&0&o" + string);
                    }
                }
            }
            catch (Throwable throwable) {
                // empty catch block
            }
        }
        return arrayList;
    }

    private static boolean looksLikeCommandLine(String string) {
        String string2 = BefehleSystem171.stripLegacy(string).trim();
        int n = string2.indexOf(47);
        if (n < 0) {
            return false;
        }
        return n <= 6;
    }

    private static boolean isGamemodeLine(String string) {
        String string2 = BefehleSystem171.stripLegacy(string).toLowerCase(Locale.ROOT).trim();
        int n = string2.indexOf(47);
        if (n < 0) {
            return false;
        }
        String string3 = string2.substring(n).trim();
        return BefehleSystem171.isGamemodeCommand(string3);
    }

    private static boolean isGamemodeCommand(String string) {
        String string2 = string.toLowerCase(Locale.ROOT).trim();
        if (string2.startsWith("/gamemode")) {
            return string2.length() == 9 || BefehleSystem171.isBoundary(string2.charAt(9));
        }
        if (string2.startsWith("/gm")) {
            return string2.length() == 3 || BefehleSystem171.isBoundary(string2.charAt(3));
        }
        return false;
    }

    private static boolean isBoundary(char c) {
        return Character.isWhitespace(c) || "|,;:)]}>".indexOf(c) >= 0;
    }

    private static String findFirstHeader(Object object) {
        try {
            Object object2 = Reflect168.call((Object)object, (String)"getStringList", (Object[])new Object[]{"befehle-regeln.commands-book.pages.page-1"});
            if (object2 instanceof List) {
                List list = (List)object2;
                for (Object e : list) {
                    String string = String.valueOf(e);
                    if (!BefehleSystem171.stripLegacy(string).toLowerCase(Locale.ROOT).contains("alle befehle")) continue;
                    return string;
                }
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        return null;
    }

    private static String findSeparator(Object object) {
        for (int i = 2; i <= 20; ++i) {
            try {
                Object object2 = Reflect168.call((Object)object, (String)"getStringList", (Object[])new Object[]{"befehle-regeln.commands-book.pages.page-" + i});
                if (!(object2 instanceof List)) continue;
                List list = (List)object2;
                for (Object e : list) {
                    String string = String.valueOf(e);
                    String string2 = BefehleSystem171.stripLegacy(string).trim();
                    if (string2.isEmpty() || string2.indexOf(47) >= 0) continue;
                    return string;
                }
                continue;
            }
            catch (Throwable throwable) {
                // empty catch block
            }
        }
        return null;
    }

    private static String withCount(String string, int n) {
        String string2 = string.replace("<Zahl>", "<" + n + ">").replace("<zahl>", "<" + n + ">");
        return string2.replaceFirst("<\\d+>", "<" + n + ">");
    }

    private static String stripLegacy(String string) {
        if (string == null) {
            return "";
        }
        return string.replaceAll("(?i)[&\u00a7][0-9A-FK-ORX]", "");
    }

    private static String cfgString(Object object, String string, String string2) {
        try {
            Object object2 = Reflect168.call((Object)object, (String)"getString", (Object[])new Object[]{string, string2});
            return object2 == null ? string2 : String.valueOf(object2);
        }
        catch (Throwable throwable) {
            try {
                Object object3 = Reflect168.call((Object)object, (String)"getString", (Object[])new Object[]{string});
                return object3 == null ? string2 : String.valueOf(object3);
            }
            catch (Throwable throwable2) {
                return string2;
            }
        }
    }

    private static int cfgInt(Object object, String string, int n) {
        try {
            int n2;
            Object object2 = Reflect168.call((Object)object, (String)"getInt", (Object[])new Object[]{string, n});
            if (object2 instanceof Number) {
                Number number = (Number)object2;
                n2 = number.intValue();
            } else {
                n2 = n;
            }
            return n2;
        }
        catch (Throwable throwable) {
            return n;
        }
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

    private static String root(Throwable throwable) {
        Throwable throwable2;
        for (throwable2 = throwable; throwable2.getCause() != null && throwable2.getCause() != throwable2; throwable2 = throwable2.getCause()) {
        }
        return throwable2.getClass().getSimpleName() + (String)(throwable2.getMessage() == null ? "" : ": " + throwable2.getMessage());
    }

    private static void log(String string) {
        try {
            Object object = Reflect168.call((Object)plugin, (String)"getLogger", (Object[])new Object[0]);
            Reflect168.call((Object)object, (String)"info", (Object[])new Object[]{string});
        }
        catch (Throwable throwable) {
            LogBridge380.OUT.println("[TPoD-Core] " + string);
        }
    }
}

