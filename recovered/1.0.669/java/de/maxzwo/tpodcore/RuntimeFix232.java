/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  de.maxzwo.tpodcore.GuiSkin490
 *  de.maxzwo.tpodcore.RuntimeFix138
 *  de.maxzwo.tpodcore.SafeProxy329
 *  de.maxzwo.tpodcore.SchedulerCompat
 */
package de.maxzwo.tpodcore;

import de.maxzwo.tpodcore.GuiSkin490;
import de.maxzwo.tpodcore.RuntimeFix138;
import de.maxzwo.tpodcore.SafeProxy329;
import de.maxzwo.tpodcore.SchedulerCompat;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.time.Duration;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class RuntimeFix232 {
    private static Object plugin;
    private static final Set<String> ping59;
    private static final List<Object> keep;

    private RuntimeFix232() {
    }

    public static void start(Object object) {
        plugin = object;
        try {
            RuntimeFix138.start((Object)object);
        }
        catch (Throwable throwable) {
            RuntimeFix232.log("alter Start", throwable);
        }
        try {
            RuntimeFix232.applyReferenceSoundConfig();
        }
        catch (Throwable throwable) {
            RuntimeFix232.log("Sound-Config", throwable);
        }
        try {
            RuntimeFix232.repairClearLagSpawnListener();
        }
        catch (Throwable throwable) {
            RuntimeFix232.log("ClearLag Spawn-Listener", throwable);
        }
        try {
            SchedulerCompat.runTaskTimer((Object)object, RuntimeFix232::tick, (long)1L, (long)2L);
            RuntimeFix232.info("[237] ClearLag: 20er-Bossbar aktiv; kein zusaetzlicher Ping bei 59 Sekunden.");
        }
        catch (Throwable throwable) {
            RuntimeFix232.log("Timer", throwable);
        }
    }

    private static void tick() {
        try {
            RuntimeFix232.forceSegmentedBossBar();
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static void applyReferenceSoundConfig() throws Exception {
        Object object = GuiSkin490.invoke((Method)plugin.getClass().getMethod("getConfig", new Class[0]), (Object)plugin, (Object[])new Object[0]);
        Method method = object.getClass().getMethod("set", String.class, Object.class);
        GuiSkin490.invoke((Method)method, (Object)object, (Object[])new Object[]{"clearlag.sounds.minute-warning.sound", "BLOCK_NOTE_BLOCK_CHIME"});
        GuiSkin490.invoke((Method)method, (Object)object, (Object[])new Object[]{"clearlag.sounds.minute-warning.volume", 1.0});
        GuiSkin490.invoke((Method)method, (Object)object, (Object[])new Object[]{"clearlag.sounds.minute-warning.pitch", 1.2});
        GuiSkin490.invoke((Method)method, (Object)object, (Object[])new Object[]{"clearlag.sounds.countdown.sound", "BLOCK_NOTE_BLOCK_CHIME"});
        GuiSkin490.invoke((Method)method, (Object)object, (Object[])new Object[]{"clearlag.sounds.countdown.volume", 1.0});
        GuiSkin490.invoke((Method)method, (Object)object, (Object[])new Object[]{"clearlag.sounds.countdown.pitch-5", 0.9});
        GuiSkin490.invoke((Method)method, (Object)object, (Object[])new Object[]{"clearlag.sounds.countdown.pitch-4", 1.1});
        GuiSkin490.invoke((Method)method, (Object)object, (Object[])new Object[]{"clearlag.sounds.countdown.pitch-3", 1.3});
        GuiSkin490.invoke((Method)method, (Object)object, (Object[])new Object[]{"clearlag.sounds.countdown.pitch-2", 1.5});
        GuiSkin490.invoke((Method)method, (Object)object, (Object[])new Object[]{"clearlag.sounds.countdown.pitch-1", 1.7});
        GuiSkin490.invoke((Method)method, (Object)object, (Object[])new Object[]{"clearlag.sounds.finish.first-sound", "BLOCK_NOTE_BLOCK_CHIME"});
        GuiSkin490.invoke((Method)method, (Object)object, (Object[])new Object[]{"clearlag.sounds.finish.first-volume", 1.0});
        GuiSkin490.invoke((Method)method, (Object)object, (Object[])new Object[]{"clearlag.sounds.finish.first-pitch", 1.6});
        GuiSkin490.invoke((Method)method, (Object)object, (Object[])new Object[]{"clearlag.sounds.finish.second-sound", "BLOCK_NOTE_BLOCK_CHIME"});
        GuiSkin490.invoke((Method)method, (Object)object, (Object[])new Object[]{"clearlag.sounds.finish.second-volume", 1.0});
        GuiSkin490.invoke((Method)method, (Object)object, (Object[])new Object[]{"clearlag.sounds.finish.second-pitch", 2.0});
        List<String> list = List.of("&a\ud83c\udf37 &8| &fDu brauchst neue &aRessourcen &ff\u00fcr deine Projekte? Ab in die Farmwelt &8\u00bb &a/farmwelt", "&b\u2726 &8| &fHol dir t\u00e4gliche &bkostenlose Belohnungen &8\u00bb &b/vote");
        GuiSkin490.invoke((Method)method, (Object)object, (Object[])new Object[]{"befehleregeln.automessages.messages", list});
        try {
            GuiSkin490.invoke((Method)plugin.getClass().getMethod("saveConfig", new Class[0]), (Object)plugin, (Object[])new Object[0]);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static void forceSegmentedBossBar() throws Exception {
        Class<?> clazz = Class.forName("de.maxzwo.tpodcore.ClearLagModule", true, plugin.getClass().getClassLoader());
        Field field = clazz.getDeclaredField("bossBar");
        field.setAccessible(true);
        Object object = field.get(null);
        if (object == null) {
            return;
        }
        Class<?> clazz2 = Class.forName("org.bukkit.boss.BarStyle", true, plugin.getClass().getClassLoader());
        Enum enum_ = Enum.valueOf(clazz2.asSubclass(Enum.class), "SEGMENTED_20");
        Method method = object.getClass().getMethod("setStyle", clazz2);
        Object object2 = GuiSkin490.invoke((Method)object.getClass().getMethod("getStyle", new Class[0]), (Object)object, (Object[])new Object[0]);
        if (!String.valueOf(object2).equals("SEGMENTED_20")) {
            GuiSkin490.invoke((Method)method, (Object)object, (Object[])new Object[]{enum_});
        }
    }

    private static void pingAt59() throws Exception {
        Class<?> clazz = Class.forName("de.maxzwo.tpodcore.ClearLagModule", true, plugin.getClass().getClassLoader());
        ZonedDateTime zonedDateTime = ZonedDateTime.now();
        RuntimeFix232.checkTime(clazz, "manualClearTime", zonedDateTime, "manual");
        RuntimeFix232.checkTime(clazz, "nextAutoClear", zonedDateTime, "auto");
    }

    private static void checkTime(Class<?> clazz, String string, ZonedDateTime zonedDateTime, String string3) throws Exception {
        Field field = clazz.getDeclaredField(string);
        field.setAccessible(true);
        Object object = field.get(null);
        if (!(object instanceof ZonedDateTime)) {
            return;
        }
        ZonedDateTime zonedDateTime2 = (ZonedDateTime)object;
        long l = Duration.between(zonedDateTime, zonedDateTime2).toMillis();
        if (l <= 58000L || l > 59000L) {
            return;
        }
        String string4 = string3 + ":" + zonedDateTime2.toInstant().toEpochMilli();
        if (!ping59.add(string4)) {
            return;
        }
        RuntimeFix232.playPing(clazz);
        if (ping59.size() > 20) {
            ping59.removeIf(string2 -> !string2.equals(string4));
        }
    }

    private static void playPing(Class<?> clazz) {
        try {
            Method method = clazz.getDeclaredMethod("playSoundAll", String.class, Float.TYPE, Float.TYPE);
            method.setAccessible(true);
            GuiSkin490.invoke((Method)method, null, (Object[])new Object[]{"BLOCK_NOTE_BLOCK_CHIME", Float.valueOf(1.0f), Float.valueOf(1.2f)});
        }
        catch (Throwable throwable) {
            try {
                Method method = clazz.getDeclaredMethod("playConfigured", String.class, Float.TYPE);
                method.setAccessible(true);
                GuiSkin490.invoke((Method)method, null, (Object[])new Object[]{"minute-warning", Float.valueOf(1.2f)});
            }
            catch (Throwable throwable2) {
                // empty catch block
            }
        }
    }

    private static void repairClearLagSpawnListener() throws Exception {
        Object object2;
        Object object3;
        ClassLoader classLoader = plugin.getClass().getClassLoader();
        Class<?> clazz2 = Class.forName("org.bukkit.event.entity.CreatureSpawnEvent", true, classLoader);
        Class<?> clazz3 = Class.forName("org.bukkit.event.entity.EntitySpawnEvent", true, classLoader);
        Class<?> clazz4 = Class.forName("org.bukkit.event.Listener", true, classLoader);
        Class<?> clazz5 = Class.forName("org.bukkit.plugin.EventExecutor", true, classLoader);
        Class<?> clazz6 = Class.forName("org.bukkit.event.EventPriority", true, classLoader);
        Object object4 = GuiSkin490.invoke((Method)clazz3.getMethod("getHandlerList", new Class[0]), null, (Object[])new Object[0]);
        Object[] objectArray2 = (Object[])GuiSkin490.invoke((Method)object4.getClass().getMethod("getRegisteredListeners", new Class[0]), (Object)object4, (Object[])new Object[0]);
        Method method2 = object4.getClass().getMethod("unregister", clazz4);
        for (Object object5 : objectArray2) {
            try {
                object3 = GuiSkin490.invoke((Method)object5.getClass().getMethod("getPlugin", new Class[0]), (Object)object5, (Object[])new Object[0]);
                object2 = GuiSkin490.invoke((Method)object5.getClass().getMethod("getListener", new Class[0]), (Object)object5, (Object[])new Object[0]);
                if (object3 != plugin || !Proxy.isProxyClass(object2.getClass())) continue;
                GuiSkin490.invoke((Method)method2, (Object)object4, (Object[])new Object[]{object2});
            }
            catch (Throwable throwable) {
                // empty catch block
            }
        }
        InvocationHandler invocationHandler = (object, method, objectArray) -> RuntimeFix232.objectMethod(object, method, objectArray);
        Object object6 = SafeProxy329.newProxyInstance((ClassLoader)classLoader, (Class[])new Class[]{clazz4}, (InvocationHandler)invocationHandler);
        Object object7 = SafeProxy329.newProxyInstance((ClassLoader)classLoader, (Class[])new Class[]{clazz5}, (object, method, objectArray) -> {
            if (method.getName().equals("execute") && objectArray != null && objectArray.length == 2) {
                Object object2 = objectArray[1];
                if (clazz2.isInstance(object2)) {
                    RuntimeFix232.invokeCreatureSpawn(object2);
                }
                return null;
            }
            return RuntimeFix232.objectMethod(object, method, objectArray);
        });
        keep.add(object6);
        keep.add(object7);
        Class<?> clazz = Class.forName("org.bukkit.Bukkit", true, classLoader);
        object3 = GuiSkin490.invoke((Method)clazz.getMethod("getPluginManager", new Class[0]), null, (Object[])new Object[0]);
        object2 = Enum.valueOf(clazz6.asSubclass(Enum.class), "NORMAL");
        Method method3 = null;
        for (Method method4 : object3.getClass().getMethods()) {
            if (!method4.getName().equals("registerEvent") || method4.getParameterCount() != 6) continue;
            method3 = method4;
            break;
        }
        if (method3 == null) {
            throw new NoSuchMethodException("registerEvent/6");
        }
        GuiSkin490.invoke((Method)method3, (Object)object3, (Object[])new Object[]{clazz2, object6, object2, object7, plugin, false});
    }

    private static Object objectMethod(Object object, Method method, Object[] objectArray) {
        return switch (method.getName()) {
            case "equals" -> objectArray != null && objectArray.length == 1 && object == objectArray[0];
            case "hashCode" -> System.identityHashCode(object);
            case "toString" -> "TPoD-ClearLag-233-Proxy";
            default -> null;
        };
    }

    private static void invokeCreatureSpawn(Object object) {
        try {
            Class<?> clazz = Class.forName("de.maxzwo.tpodcore.ClearLagModule", true, plugin.getClass().getClassLoader());
            Method method = clazz.getDeclaredMethod("onCreatureSpawn", Object.class);
            method.setAccessible(true);
            GuiSkin490.invoke((Method)method, null, (Object[])new Object[]{object});
        }
        catch (Throwable throwable) {
            RuntimeFix232.log("Spawn-Ei Markierung", throwable);
        }
    }

    private static void info(String string) {
        try {
            Object object = GuiSkin490.invoke((Method)plugin.getClass().getMethod("getLogger", new Class[0]), (Object)plugin, (Object[])new Object[0]);
            GuiSkin490.invoke((Method)object.getClass().getMethod("info", String.class), (Object)object, (Object[])new Object[]{string});
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static void log(String string, Throwable throwable) {
        try {
            Object object = GuiSkin490.invoke((Method)plugin.getClass().getMethod("getLogger", new Class[0]), (Object)plugin, (Object[])new Object[0]);
            GuiSkin490.invoke((Method)object.getClass().getMethod("warning", String.class), (Object)object, (Object[])new Object[]{"[TPoD-Core] [233] Fehler bei " + string + ": " + String.valueOf(throwable)});
        }
        catch (Throwable throwable2) {
            // empty catch block
        }
    }

    static {
        ping59 = ConcurrentHashMap.newKeySet();
        keep = new ArrayList<Object>();
    }
}

