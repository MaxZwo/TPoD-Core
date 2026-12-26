/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  de.maxzwo.tpodcore.ChatColors509
 *  de.maxzwo.tpodcore.FriendChat482
 *  de.maxzwo.tpodcore.GuiSkin490
 *  de.maxzwo.tpodcore.LogBridge380
 *  de.maxzwo.tpodcore.Patch280
 *  de.maxzwo.tpodcore.SafeProxy329
 */
package de.maxzwo.tpodcore;

import de.maxzwo.tpodcore.ChatColors509;
import de.maxzwo.tpodcore.FriendChat482;
import de.maxzwo.tpodcore.GuiSkin490;
import de.maxzwo.tpodcore.LogBridge380;
import de.maxzwo.tpodcore.Patch280;
import de.maxzwo.tpodcore.SafeProxy329;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class Patch281 {
    private static final List<Object> KEEP = new ArrayList<Object>();
    private static Object plugin;
    private static final Object NO;

    private Patch281() {
    }

    public static void sendShopClickable(Object object) {
        Patch280.sendShopClickable((Object)object);
    }

    public static void broadcastPvp(boolean bl) {
        Patch280.broadcastPvp((boolean)bl);
    }

    public static void hideAllOpenPaneTooltips() {
        Patch280.hideAllOpenPaneTooltips();
    }

    public static void start(Object object) {
        plugin = object;
        try {
            Patch280.start((Object)object);
        }
        catch (Throwable throwable) {
            Patch281.log("[282] Patch280: " + Patch281.root(throwable));
        }
        try {
            Patch281.applyHeadValues();
        }
        catch (Throwable throwable) {
            Patch281.log("[282] HeadValues sofort: " + Patch281.root(throwable));
        }
        try {
            Patch281.schedule(20L, () -> {
                try {
                    Patch281.applyHeadValues();
                }
                catch (Throwable throwable) {
                    // empty catch block
                }
            });
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        try {
            Patch281.ensureAutoMessages();
        }
        catch (Throwable throwable) {
            Patch281.log("[282] AutoMessages: " + Patch281.root(throwable));
        }
        try {
            Patch281.register("org.bukkit.event.player.PlayerQuitEvent", "LOWEST", Patch281::onQuit);
        }
        catch (Throwable throwable) {
            Patch281.log("[282] AFK-Quit-Hook: " + Patch281.root(throwable));
        }
        try {
            Patch281.register("org.bukkit.event.player.PlayerJoinEvent", "MONITOR", Patch281::onJoin);
        }
        catch (Throwable throwable) {
            Patch281.log("[282] AFK-Join-Hook: " + Patch281.root(throwable));
        }
        Patch281.log("[282] HeadValues + volle Config + AFK-Logout-Rueckkehr aktiv.");
    }

    private static void applyHeadValues() throws Exception {
        Object object = Patch281.call(plugin, "getConfig", new Object[0]);
        LinkedHashMap<String, String> linkedHashMap = new LinkedHashMap<String, String>();
        linkedHashMap.put("black", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNzYyN2U5NjdmZWJlNTQ5YmFhOWE0M2ZlMGMyNDViNjA3MTAyZTk3YWI5MDdmNzUyMzZhOTZlNTc0MThlNjJmNCJ9fX0=");
        linkedHashMap.put("dark_blue", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvM2UyYjVkZTljNmUyYjVmYTIwYzgyYzBlODlhMTc3MmFhMGQwYzIyZjk4N2VhN2QwMzg4Y2Y5MDE1MDg1ODkzYSJ9fX0=");
        linkedHashMap.put("dark_green", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvN2U3MDIwODJhZmI4MDE2ZGUyZTE5MDE0MzYwNWEwOGJlMDVjNGU2NmI2YTE5ODM5MDVhYjgxOTAxZGVkNDQ2NiJ9fX0=");
        linkedHashMap.put("dark_aqua", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNDA2NjZlYTFjNzQ4OWE3ODVkNWIyNDY5ODM3MTc4NmFkMjBmNWFmYTJlNDQwYTk3NzE4NTk3MDQ1ZTUyNGFmOSJ9fX0=");
        linkedHashMap.put("dark_red", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZDNmN2I5YzljOTNkMDBhNGI5NzQwZDZiYzUyODdjYTRlOTRmYzdjZjM4MDI1NDdiM2VlYmE4MzVkMmQ2MGUxYSJ9fX0=");
        linkedHashMap.put("dark_purple", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNDE3Yjc2YjE4OTljMjZkNGRhMjcwN2ZkMGNkZjNmOGViYmRjNjMyMDliOGNlYWUzNmQ2OGM3YjI5NjVkNjFlMCJ9fX0=");
        linkedHashMap.put("gold", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNzg4OGQ1NTM3OTMxMmU5MDA1YmNkNDczMThmN2ZiZDM2OWVjMmRiN2FjMzA0ODY3OTQyZmNkMGRjYzg4MzA5In19fQ==");
        linkedHashMap.put("gray", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOWY4NWVjY2Y5ZjU2ZDc3Y2Y4NWM2M2JiYWU4YTQwMDYwMzJmODhiNzJlZTYwN2RkMGM4NDdlZDRkMWE4YTIzYyJ9fX0=");
        linkedHashMap.put("dark_gray", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZWZiY2E3ODMzNDk4NjVkZDBkNjM5YTBiNTdlNGI3NzA3MDczOTk4M2U3ZDQ5ZjBjOWUxZTllYWY4NzExNDk3OCJ9fX0=");
        linkedHashMap.put("blue", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNThlODllODk5NTcwOGFlZGU2MWExMjYwODUwMTQyM2E5OTc3YzkxN2QyOGI3OTA0MGExMGZiZDk1MjliM2EwMSJ9fX0=");
        linkedHashMap.put("green", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvN2IzMTIzZjBjMDc1ZmRmMzNiNDZhNWU1MzQ1ZDA1M2Q3NTExZTI3MmRhMzM1MzYyNTJkYzU2NmU5Mjc2MzRmMCJ9fX0=");
        linkedHashMap.put("aqua", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMjM2Y2ExMTdlNDRlNzMwNTIzMmZlZmE3YmJiMjc3NmUxNTgyMGI2MGNlOWMwOWMwOGRjYzJiMmYxZjljMTNkZiJ9fX0=");
        linkedHashMap.put("red", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNWRlZDY5N2JjNzdkNTFkN2ZkYTVhNDQ1MTU2YzgwMWE4YjIyNzNhZmVlZGE0MDY2ZDQ5NWU0M2QwYzk0MTEyMSJ9fX0=");
        linkedHashMap.put("light_purple", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNGY0ZjQwZGU5YTEzYTRhODM0YWRlMWJlN2UxZmIwYWFmZWEyNjQ2ZWVhNzljNDBhMTM2ZGRiZWQwYmQ5ODRkNiJ9fX0=");
        linkedHashMap.put("yellow", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZjYxZThiNWExODY2ZDZjOGUyNDM4Y2E4NDAzZjZlYzc2Njg2ODFjMDFkYzdjNGNlNzMwZjhmZmY4Y2EyYThkZCJ9fX0=");
        linkedHashMap.put("white", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZjJmZTA0NzkwMzRkZjJhODYyMTZlZGY4NjUxNzNkN2U3MzhiNTRjZmQwZTQ5NDAyOTUyYTE5Mjg3NTZhYTBiYiJ9fX0=");
        linkedHashMap.put("l", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNmFkY2Y5NjEwNjYxM2EzM2QzZDJhNDY0YWRiMWIxYTVjNWUwY2IxMWRjZTcyOTI2YjU5OTk0M2UzNjNkZiJ9fX0=");
        linkedHashMap.put("m", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvN2Y4MzM0MTUxYzIzNGY0MTY0NzExM2JlM2VhZGYyODdkMTgxNzExNWJhYzk0NDVmZmJiYmU5Y2IyYjI4NGIwIn19fQ==");
        linkedHashMap.put("n", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYmM0ZDc1Yjk5ZmFlYzVlMTJhZDJmOTJkYTYxYWM0OTI2MjZlNTA1YjZhODRmNmQ2OWJiZjI0OTllN2I4NDQyNyJ9fX0=");
        linkedHashMap.put("o", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvN2JmZjgyMTFlM2Q5ZDE2YjRjYTJjMjBjZDJhNmY5OWNjZThmZTRkOThlZjVjYTU1MTZmNTFmMjVjZjFjMzEifX19");
        linkedHashMap.put("r", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzMzOTg4NmE5MTQ4MTkzNjQ4NTk4MzcwMjRjNGJjZmE4NTNkODZiZDgyYmU1NDE3ZDY4YzA1N2I4NDMzIn19");
        linkedHashMap.put("g", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvODU3ODg0MTdhNzBhYmYzMGY3MjNhNWQzYWNjYTQzOTY0NDQ5ODAzOGUwYmZlNzJjZjdiOWRmOTQwY2Q0MDNmNiJ9fX0=");
        linkedHashMap.put("h", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvY2FiNjFmMjhiNTBjMWM2N2UwNTliNWU0NTcyYmE1YmRiMjg4MzI0N2JkODQ1MzllZTg0Y2Y4NDdmYzgxZTIzNiJ9fX0=");
        linkedHashMap.put("i", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZDhkNTVkODIzYzhiOWNmZjRiYTQwMmU2NDNjYjg0MTU2MWYzOThmNjk3MDcwZGZlZWQ0NzEyNGE1YTc2NGQwNiJ9fX0=");
        linkedHashMap.put("j", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNDYxYTU2OTFjMjNhOWIxZmE4ODhhYzgxNGNmZjA1MWFkYmRlOTNmZTMwYjVmYTAzZmZiZGRjYzQ0MmU2Nzc2In19fQ==");
        linkedHashMap.put("p", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOGQ3YmRjNzRiYzkyNGRhN2FhYzYzNGQzN2YzOGRmNWQ1M2E5M2RkNDdiZmY5ZDBlZTQxYWVhZGEzMWQ2MGY1NiJ9fX0=");
        linkedHashMap.put("q", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZDhhYTM2YzdhODk4MWRjODk5ZDZkN2RlZDFiMTBkYmNmYzBlNmNhNGU5YWVhMjFmZjk3OTFhMzMwYTNhZTkzMiJ9fX0=");
        for (Map.Entry entry : linkedHashMap.entrySet()) {
            Patch281.set(object, "befehle-regeln.chatcolors.items." + (String)entry.getKey() + ".head-value", entry.getValue());
            Patch281.set(object, "befehle-regeln.chatcolors.items." + (String)entry.getKey() + ".texture-url", null);
        }
        Patch281.call(plugin, "saveConfig", new Object[0]);
        Patch281.log("[282] 27 ChatColor-HeadValues aus den gelieferten Werten gesetzt.");
        ChatColors509.prepare((Object)plugin);
    }

    private static void ensureAutoMessages() throws Exception {
        Object object = Patch281.call(plugin, "getConfig", new Object[0]);
        Object object2 = Patch281.call(object, "getStringList", "befehle-regeln.automessages.messages");
        ArrayList<String> arrayList = new ArrayList<String>();
        if (object2 instanceof List) {
            for (Object e : (List)object2) {
                arrayList.add(String.valueOf(e));
            }
        }
        Patch281.replaceByMarker(arrayList, "/plot check", "&a\u2302 &8| &fDu m\u00f6chtest ein &besetztes Grundst\u00fcck &f\u00fcbernehmen? Pr\u00fcfe, ob du es beanspruchen kannst &8\u00bb &a/plot check");
        Patch281.replaceByMarker(arrayList, "/plot merge", "&e\u2750 &8| &fDu m\u00f6chtest deine &eGrundst\u00fccke vereinen&f? &8\u00bb &e/plot merge");
        Patch281.addIfMissing(arrayList, "/wiki", "&b\u270e &8| &fDu brauchst Hilfe? Antworten findest du in unserer &bWiki &8\u00bb &b/wiki");
        Patch281.set(object, "befehle-regeln.automessages.messages", arrayList);
        Patch281.call(plugin, "saveConfig", new Object[0]);
    }

    private static void addIfMissing(List<String> list, String string, String string2) {
        for (String string3 : list) {
            if (string3 == null || !string3.contains(string)) continue;
            return;
        }
        list.add(string2);
    }

    private static void replaceByMarker(List<String> list, String string, String string2) {
        for (int i = 0; i < list.size(); ++i) {
            String string3 = list.get(i);
            if (string3 == null || !string3.contains(string)) continue;
            list.set(i, string2);
            return;
        }
        list.add(0, string2);
    }

    private static void onQuit(Object object) throws Exception {
        Object object2 = Patch281.call(object, "getPlayer", new Object[0]);
        if (!Patch281.isAfkWorld(object2)) {
            return;
        }
        Object object3 = Patch281.findAfkReturn(object2);
        if (object3 != null) {
            Patch281.call(object2, "teleport", object3);
            Patch281.log("[282] AFK-Logout: Rueckkehrort vor Logout wiederhergestellt fuer " + String.valueOf(Patch281.call(object2, "getName", new Object[0])));
        }
    }

    private static void onJoin(Object object) throws Exception {
        Object object2;
        Object object3 = Patch281.call(object, "getPlayer", new Object[0]);
        if (!Patch281.isAfkWorld(object3)) {
            return;
        }
        Class<?> clazz = Class.forName("org.bukkit.Bukkit", true, plugin.getClass().getClassLoader());
        Object object4 = Patch281.invokeStatic(clazz, "getWorld", "world");
        if (object4 != null && (object2 = Patch281.call(object4, "getSpawnLocation", new Object[0])) != null) {
            Patch281.call(object3, "teleport", object2);
        }
    }

    private static boolean isAfkWorld(Object object) {
        try {
            Object object2 = Patch281.call(plugin, "getConfig", new Object[0]);
            String string = String.valueOf(Patch281.call(object2, "getString", "afk.world", "afk"));
            Object object3 = Patch281.call(object, "getWorld", new Object[0]);
            return object3 != null && string.equalsIgnoreCase(String.valueOf(Patch281.call(object3, "getName", new Object[0])));
        }
        catch (Throwable throwable) {
            return false;
        }
    }

    private static Object findAfkReturn(Object object) {
        try {
            Field field = Patch281.findField(plugin.getClass(), "befehleRegeln");
            if (field == null) {
                return null;
            }
            field.setAccessible(true);
            Object object2 = field.get(plugin);
            if (object2 == null) {
                return null;
            }
            Field field2 = Patch281.findField(object2.getClass(), "afkReturn");
            if (field2 == null) {
                return null;
            }
            field2.setAccessible(true);
            Object object3 = field2.get(object2);
            if (!(object3 instanceof Map)) {
                return null;
            }
            Object object4 = Patch281.call(object, "getUniqueId", new Object[0]);
            return ((Map)object3).get(object4);
        }
        catch (Throwable throwable) {
            return null;
        }
    }

    private static Field findField(Class<?> clazz, String string) {
        for (Class<?> clazz2 = clazz; clazz2 != null; clazz2 = clazz2.getSuperclass()) {
            try {
                return clazz2.getDeclaredField(string);
            }
            catch (Throwable throwable) {
                continue;
            }
        }
        return null;
    }

    private static void register(String string, String string2, Fn fn) throws Exception {
        ClassLoader classLoader = plugin.getClass().getClassLoader();
        Class<?> clazz = Class.forName("org.bukkit.event.Listener", true, classLoader);
        Object object2 = SafeProxy329.newProxyInstance((ClassLoader)classLoader, (Class[])new Class[]{clazz}, (object, method, objectArray) -> Patch281.objectMethod(object, method, objectArray));
        Class<?> clazz2 = Class.forName("org.bukkit.plugin.EventExecutor", true, classLoader);
        Object object3 = SafeProxy329.newProxyInstance((ClassLoader)classLoader, (Class[])new Class[]{clazz2}, (object, method, objectArray) -> {
            Object object2 = Patch281.objectMethod(object, method, objectArray);
            if (object2 != NO) {
                return object2;
            }
            if (method.getName().equals("execute") && objectArray != null && objectArray.length >= 2) {
                try {
                    fn.run(objectArray[1]);
                }
                catch (Throwable throwable) {
                    // empty catch block
                }
                return null;
            }
            return Patch281.defaultValue(method.getReturnType());
        });
        Object object4 = Patch281.invokeStatic(Class.forName("org.bukkit.Bukkit", true, classLoader), "getPluginManager", new Object[0]);
        Class<?> clazz3 = Class.forName(string, true, classLoader);
        Class<?> clazz4 = Class.forName("org.bukkit.event.EventPriority", true, classLoader);
        Object obj = Enum.valueOf(clazz4, string2);
        Class<?> clazz5 = Class.forName("org.bukkit.plugin.Plugin", true, classLoader);
        Method method2 = object4.getClass().getMethod("registerEvent", Class.class, clazz, clazz4, clazz2, clazz5, Boolean.TYPE);
        GuiSkin490.invoke((Method)method2, (Object)object4, (Object[])new Object[]{clazz3, object2, obj, object3, plugin, false});
        KEEP.add(object2);
        KEEP.add(object3);
    }

    private static void schedule(long l, Runnable runnable) throws Exception {
        ClassLoader classLoader = plugin.getClass().getClassLoader();
        Object object = Patch281.invokeStatic(Class.forName("org.bukkit.Bukkit", true, classLoader), "getScheduler", new Object[0]);
        Patch281.call(object, "runTaskLater", plugin, runnable, l);
    }

    private static Object objectMethod(Object object, Method method, Object[] objectArray) {
        return switch (method.getName()) {
            case "equals" -> objectArray != null && objectArray.length == 1 && object == objectArray[0];
            case "hashCode" -> System.identityHashCode(object);
            case "toString" -> "TPoD-Patch282-Proxy";
            default -> NO;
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

    private static void set(Object object, String string, Object object2) throws Exception {
        Patch281.call(object, "set", string, object2);
    }

    private static Object invokeStatic(Class<?> clazz, String string, Object ... objectArray) throws Exception {
        Method method = Patch281.findCompatible(clazz, string, objectArray);
        if (method == null) {
            throw new NoSuchMethodException(String.valueOf(clazz) + "." + string);
        }
        method.setAccessible(true);
        return GuiSkin490.invoke((Method)method, null, (Object[])objectArray);
    }

    private static Object call(Object object, String string, Object ... objectArray) throws Exception {
        objectArray = FriendChat482.before((Object)object, (String)string, (Object[])objectArray);
        if (object == null) {
            throw new NullPointerException(string);
        }
        Method method = Patch281.findCompatible(object.getClass(), string, objectArray);
        if (method == null) {
            throw new NoSuchMethodException(String.valueOf(object.getClass()) + "." + string);
        }
        method.setAccessible(true);
        return GuiSkin490.invoke((Method)method, (Object)object, (Object[])objectArray);
    }

    /*
     * WARNING - void declaration
     */
    private static Method findCompatible(Class<?> methodArray, String string, Object[] objectArray) {
        int n;
        Class<?>[] classArray;
        void var3_4;
        Method[] object = methodArray;
        while (var3_4 != null) {
            Method[] methodArray2 = var3_4.getDeclaredMethods();
            int n2 = methodArray2.length;
            for (int i = 0; i < n2; ++i) {
                classArray = methodArray2[i];
                if (!classArray.getName().equals(string) || classArray.getParameterCount() != objectArray.length) continue;
                Class<?>[] classArray2 = classArray.getParameterTypes();
                n = 1;
                for (int j = 0; j < classArray2.length; ++j) {
                    if (objectArray[j] == null || Patch281.wrap(classArray2[j]).isAssignableFrom(objectArray[j].getClass())) continue;
                    n = 0;
                    break;
                }
                if (n == 0) continue;
                return classArray;
            }
            Class clazz = var3_4.getSuperclass();
        }
        for (Method method : methodArray.getMethods()) {
            if (!method.getName().equals(string) || method.getParameterCount() != objectArray.length) continue;
            classArray = method.getParameterTypes();
            boolean bl = true;
            for (n = 0; n < classArray.length; ++n) {
                if (objectArray[n] == null || Patch281.wrap(classArray[n]).isAssignableFrom(objectArray[n].getClass())) continue;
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
        if (clazz == Boolean.TYPE) {
            return Boolean.class;
        }
        if (clazz == Byte.TYPE) {
            return Byte.class;
        }
        if (clazz == Short.TYPE) {
            return Short.class;
        }
        if (clazz == Integer.TYPE) {
            return Integer.class;
        }
        if (clazz == Long.TYPE) {
            return Long.class;
        }
        if (clazz == Float.TYPE) {
            return Float.class;
        }
        if (clazz == Double.TYPE) {
            return Double.class;
        }
        if (clazz == Character.TYPE) {
            return Character.class;
        }
        return clazz;
    }

    private static String root(Throwable throwable) {
        while (throwable.getCause() != null) {
            throwable = throwable.getCause();
        }
        return throwable.getClass().getSimpleName() + ": " + String.valueOf(throwable.getMessage());
    }

    private static void log(String string) {
        try {
            Object object = Patch281.call(plugin, "getLogger", new Object[0]);
            Patch281.call(object, "info", string);
        }
        catch (Throwable throwable) {
            LogBridge380.OUT.println("[TPoD-Core] " + string);
        }
    }

    static {
        NO = new Object();
    }

    private static interface Fn {
        public void run(Object var1) throws Exception;
    }
}

