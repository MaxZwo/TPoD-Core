/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  de.maxzwo.tpodcore.FriendChat482
 *  de.maxzwo.tpodcore.GuiSkin490
 *  de.maxzwo.tpodcore.SafeProxy329
 *  de.maxzwo.tpodcore.Settings503
 */
package de.maxzwo.tpodcore;

import de.maxzwo.tpodcore.FriendChat482;
import de.maxzwo.tpodcore.GuiSkin490;
import de.maxzwo.tpodcore.SafeProxy329;
import de.maxzwo.tpodcore.Settings503;
import java.lang.reflect.Method;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class ChatMenuFix {
    private static Object plugin;
    private static final List<Object> KEEP;

    private ChatMenuFix() {
    }

    public static synchronized void start(Object object) {
        if (object == null || plugin != null) {
            return;
        }
        plugin = object;
        try {
            ChatMenuFix.register("org.bukkit.event.inventory.InventoryClickEvent", ChatMenuFix::onClick);
        }
        catch (Throwable throwable) {
            ChatMenuFix.log("InventoryClick: " + ChatMenuFix.root(throwable));
        }
        try {
            ChatMenuFix.register("org.bukkit.event.inventory.InventoryDragEvent", ChatMenuFix::onDrag);
        }
        catch (Throwable throwable) {
            ChatMenuFix.log("InventoryDrag: " + ChatMenuFix.root(throwable));
        }
    }

    private static void onClick(Object object) throws Exception {
        Object object2;
        Object object3 = ChatMenuFix.call0(object, "getView");
        if (!ChatMenuFix.isChatsView(object3)) {
            return;
        }
        ChatMenuFix.call(object, "setCancelled", Boolean.TRUE);
        int n = ((Number)ChatMenuFix.call0(object, "getRawSlot")).intValue();
        if (n != 3) {
            return;
        }
        String string = String.valueOf(ChatMenuFix.call0(object, "getClick"));
        if (!string.contains("LEFT") && !string.contains("RIGHT")) {
            return;
        }
        boolean bl = ChatMenuFix.tradeEnabled(object2 = ChatMenuFix.call0(object, "getWhoClicked"));
        ChatMenuFix.setTradeEnabled(object2, !bl);
        try {
            ChatMenuFix.invokeChatPatch("playToggleSounds", new Class[]{Object.class, Boolean.TYPE}, object2, !bl);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        try {
            ChatMenuFix.invokeChatPatch("openChatMenu", new Class[]{Object.class}, object2);
        }
        catch (Throwable throwable) {
            ChatMenuFix.log("openChatMenu: " + ChatMenuFix.root(throwable));
        }
    }

    private static void onDrag(Object object) throws Exception {
        Object object2 = ChatMenuFix.call0(object, "getView");
        if (ChatMenuFix.isChatsView(object2)) {
            ChatMenuFix.call(object, "setCancelled", Boolean.TRUE);
        }
    }

    private static boolean isChatsView(Object object) {
        try {
            String string = String.valueOf(ChatMenuFix.call0(object, "getTitle"));
            string = string.replaceAll("(?i)\u00a7[0-9A-FK-ORX]", "").trim();
            return string.equalsIgnoreCase("Chats") || string.endsWith("Chats");
        }
        catch (Throwable throwable) {
            return false;
        }
    }

    private static boolean tradeEnabled(Object object) {
        return Settings503.trade((Object)object);
    }

    private static void setTradeEnabled(Object object, boolean bl) {
        Settings503.trade((Object)object, (boolean)bl);
    }

    private static Object invokeChatPatch(String string, Class<?>[] classArray, Object ... objectArray) throws Exception {
        Class<?> clazz = Class.forName("de.maxzwo.tpodcore.ChatPatch", true, plugin.getClass().getClassLoader());
        Method method = clazz.getDeclaredMethod(string, classArray);
        method.setAccessible(true);
        return GuiSkin490.invoke((Method)method, null, (Object[])objectArray);
    }

    private static void register(String string, Handler handler) throws Exception {
        ClassLoader classLoader = plugin.getClass().getClassLoader();
        Class<?> clazz = Class.forName("org.bukkit.event.Listener", true, classLoader);
        Class<?> clazz2 = Class.forName("org.bukkit.plugin.EventExecutor", true, classLoader);
        Class<?> clazz3 = Class.forName(string, true, classLoader);
        Class<?> clazz4 = Class.forName("org.bukkit.event.EventPriority", true, classLoader);
        Enum enum_ = Enum.valueOf(clazz4.asSubclass(Enum.class), "HIGHEST");
        Object object2 = SafeProxy329.newProxyInstance((ClassLoader)clazz.getClassLoader(), (Class[])new Class[]{clazz}, ChatMenuFix::objectMethod);
        Object object3 = SafeProxy329.newProxyInstance((ClassLoader)clazz2.getClassLoader(), (Class[])new Class[]{clazz2}, (object, method, objectArray) -> {
            if (method.getName().equals("execute") && objectArray != null && objectArray.length >= 2) {
                try {
                    handler.run(objectArray[1]);
                }
                catch (Throwable throwable) {
                    ChatMenuFix.log(string + ": " + ChatMenuFix.root(throwable));
                }
                return null;
            }
            return ChatMenuFix.objectMethod(object, method, objectArray);
        });
        KEEP.add(object2);
        KEEP.add(object3);
        Object object4 = ChatMenuFix.call0(plugin, "getServer");
        Object object5 = ChatMenuFix.call0(object4, "getPluginManager");
        Method method2 = null;
        for (Method method3 : object5.getClass().getMethods()) {
            if (!method3.getName().equals("registerEvent") || method3.getParameterCount() != 6) continue;
            method2 = method3;
            break;
        }
        if (method2 == null) {
            throw new NoSuchMethodException("registerEvent");
        }
        GuiSkin490.invoke((Method)method2, (Object)object5, (Object[])new Object[]{clazz3, object2, enum_, object3, plugin, Boolean.FALSE});
    }

    private static Object call0(Object object, String string) throws Exception {
        return ChatMenuFix.call(object, string, new Object[0]);
    }

    private static Object call(Object object, String string, Object ... objectArray) throws Exception {
        objectArray = FriendChat482.before((Object)object, (String)string, (Object[])objectArray);
        Method method = ChatMenuFix.find(object.getClass(), string, objectArray);
        method.setAccessible(true);
        return GuiSkin490.invoke((Method)method, (Object)object, (Object[])objectArray);
    }

    private static Method find(Class<?> clazz, String string, Object[] objectArray) throws NoSuchMethodException {
        Object object = clazz.getMethods();
        int n = ((Method[])object).length;
        for (int i = 0; i < n; ++i) {
            Method method = object[i];
            if (!ChatMenuFix.ok(method, string, objectArray)) continue;
            return method;
        }
        for (object = clazz; object != null; object = ((Class)object).getSuperclass()) {
            for (Method method : ((Class)object).getDeclaredMethods()) {
                if (!ChatMenuFix.ok(method, string, objectArray)) continue;
                return method;
            }
        }
        throw new NoSuchMethodException(clazz.getName() + "." + string);
    }

    private static boolean ok(Method method, String string, Object[] objectArray) {
        if (!method.getName().equals(string) || method.getParameterCount() != objectArray.length) {
            return false;
        }
        Class<?>[] classArray = method.getParameterTypes();
        for (int i = 0; i < classArray.length; ++i) {
            if (objectArray[i] == null || ChatMenuFix.wrap(classArray[i]).isAssignableFrom(objectArray[i].getClass())) continue;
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
            case "toString" -> "TPoD ChatMenuFix";
            case "hashCode" -> System.identityHashCode(object);
            case "equals" -> object == (objectArray == null || objectArray.length == 0 ? null : objectArray[0]);
            default -> null;
        };
    }

    private static String root(Throwable throwable) {
        Throwable throwable2;
        for (throwable2 = throwable; throwable2.getCause() != null && throwable2.getCause() != throwable2; throwable2 = throwable2.getCause()) {
        }
        return throwable2.getClass().getSimpleName() + ": " + String.valueOf(throwable2.getMessage());
    }

    private static void log(String string) {
        try {
            Object object = ChatMenuFix.call0(plugin, "getLogger");
            ChatMenuFix.call(object, "info", "[TPoD-Core] ChatMenuFix " + string);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    static {
        KEEP = new CopyOnWriteArrayList<Object>();
    }

    private static interface Handler {
        public void run(Object var1) throws Exception;
    }
}

