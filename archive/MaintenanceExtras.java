/*
 * Decompiled with CFR 0.152.
 */
package de.maxzwo.tpodcore.maintenance;

import de.maxzwo.tpodcore.FriendChat482;
import de.maxzwo.tpodcore.GuiSkin490;
import de.maxzwo.tpodcore.MotdColors469;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public final class MaintenanceExtras {
    private MaintenanceExtras() {
    }

    private static Object field(Object object, String string) {
        try {
            Field field = object.getClass().getDeclaredField(string);
            field.setAccessible(true);
            return field.get(object);
        }
        catch (Exception exception) {
            return null;
        }
    }

    private static Object call(Object object, String string, Object ... objectArray) throws Exception {
        objectArray = FriendChat482.before(object, string, objectArray);
        for (Method method : object.getClass().getMethods()) {
            if (!method.getName().equals(string) || method.getParameterCount() != objectArray.length) continue;
            try {
                return GuiSkin490.invoke(method, object, objectArray);
            }
            catch (IllegalArgumentException illegalArgumentException) {
                // empty catch block
            }
        }
        return null;
    }

    private static String color(String string) {
        return MotdColors469.render(string);
    }

    private static int pixel(String string) {
        String string2 = MaintenanceExtras.color(string).replaceAll("(?i)\u00a7x(\u00a7[0-9a-f]){6}", "").replaceAll("\u00a7[0-9a-fk-or]", "");
        int n = 0;
        for (char c : string2.toCharArray()) {
            n += c == ' ' ? 4 : ("il.,:;!|'".indexOf(c) >= 0 ? 2 : ("tIfk".indexOf(c) >= 0 ? 4 : 6));
        }
        return n;
    }

    private static String center(String string) {
        return " ".repeat(Math.max(0, Math.min(75, (260 - MaintenanceExtras.pixel(string)) / 8))) + string;
    }

    private static String shiftLeft(String string, int n) {
        int n2;
        for (n2 = 0; n2 < n && n2 < string.length() && string.charAt(n2) == ' '; ++n2) {
        }
        return string.substring(n2);
    }

    private static int maintenanceWidth(String string) {
        String string2 = MaintenanceExtras.color(string);
        boolean bl = false;
        int n = 0;
        for (int i = 0; i < string2.length(); ++i) {
            int n2;
            char c = string2.charAt(i);
            if (c == '\u00a7' && i + 1 < string2.length()) {
                if ((n2 = (int)Character.toLowerCase(string2.charAt(++i))) == 108) {
                    bl = true;
                    continue;
                }
                if ("0123456789abcdefrx".indexOf(n2) < 0) continue;
                bl = false;
                continue;
            }
            n2 = c == ' ' ? 4 : (c == '\u26a0' ? 9 : ("il.,:;!|'".indexOf(c) >= 0 ? 2 : (c == 'I' || c == 't' ? 4 : (c == 'f' || c == 'k' ? 5 : 6))));
            n += n2 + (bl ? 1 : 0);
        }
        return n;
    }

    private static String centerMaintenance(String string) {
        return " ".repeat(Math.max(0, (260 - MaintenanceExtras.maintenanceWidth(string)) / 8)) + string;
    }

    public static String motd(Object object) {
        boolean bl = Boolean.TRUE.equals(MaintenanceExtras.field(object, "closed"));
        if (bl) {
            if(Boolean.TRUE.equals(field(object,"counting")))return MaintenanceExtras.centerMaintenance("&4⚠ &c&lTPoD NETZWERK &4⚠")+"\n"+MaintenanceExtras.centerMaintenance("&cDas Netzwerk startet gleich neu!");
            return MaintenanceExtras.centerMaintenance("&4\u26a0 &c&lTPoD NETZWERK &4\u26a0") + "\n" + MaintenanceExtras.centerMaintenance("&cWir sind aktuell in Wartung!");
        }
        return MaintenanceExtras.center(String.valueOf(MaintenanceExtras.field(object, "line1"))) + "\n" + MaintenanceExtras.center(String.valueOf(MaintenanceExtras.field(object, "line2")));
    }

    public static String kick() {
        return MaintenanceExtras.color("&cDas Netzwerk startet im Moment neu!\n\n&7&oIn K\u00fcrze sollte das Netzwerk wieder online sein.");
    }

    public static String kickJoin(Object object) {
        if (Boolean.TRUE.equals(field(object,"counting"))) return kick();
        return MaintenanceExtras.color("&cAktuell befindet sich TPoD in Wartungen!\n\n&7F\u00fcr weitere Informationen im Bezug auf die Wartungsarbeiten\n&7kannst du dich in unserem &bDiscord &7informieren.\n\n&7Einladungslink zu unserem Discord:\n&bdiscord.gg/udgwSGF26");
    }

    public static List<String> tab(Object object, String string, Object object2, String[] stringArray) {
        try {
            if (!Boolean.TRUE.equals(MaintenanceExtras.call(object2, "hasPermission", "tpodcore.maintenance.admin")) && !Boolean.TRUE.equals(MaintenanceExtras.call(object2, "isOp", new Object[0]))) {
                return Collections.emptyList();
            }
            ArrayList<String> arrayList = new ArrayList<String>();
            if (stringArray.length == 1) {
                if (string.equals("adminserverneustart")) {
                    arrayList.addAll(Arrays.asList("close", "open"));
                }
                if (string.equals("adminwhitelist")) {
                    arrayList.addAll(Arrays.asList("add", "remove", "list"));
                }
                if (string.equals("adminmotd")) {
                    arrayList.addAll(Arrays.asList("1", "2", "line1", "line2"));
                }
            } else if (stringArray.length == 2 && string.equals("adminserverneustart") && stringArray[0].equalsIgnoreCase("close")) {
                for (int i = 1; i <= 15; ++i) {
                    arrayList.add(Integer.toString(i));
                }
            } else if (stringArray.length == 2 && string.equals("adminwhitelist")) {
                for (Object e : (Collection)GuiSkin490.invoke(Class.forName("org.bukkit.Bukkit").getMethod("getOnlinePlayers", new Class[0]), null, new Object[0])) {
                    arrayList.add(String.valueOf(MaintenanceExtras.call(e, "getName", new Object[0])));
                }
            }
            String string3 = stringArray.length == 0 ? "" : stringArray[stringArray.length - 1].toLowerCase(Locale.ROOT);
            arrayList.removeIf(string2 -> !string2.toLowerCase(Locale.ROOT).startsWith(string3));
            return arrayList;
        }
        catch (Exception exception) {
            return Collections.emptyList();
        }
    }

    private static void say(String string) throws Exception {
        GuiSkin490.invoke(Class.forName("org.bukkit.Bukkit").getMethod("broadcastMessage", String.class), null, new Object[]{MaintenanceExtras.color(string)});
    }

    public static boolean announced(int n){return n>0&&(n%60==0||n==30||n<=5);}
    public static void deliver(Object state,int n,Collection<?> viewers,java.util.function.Consumer<String> sink){
        if(!announced(n))return;
        MaintenanceGate.activate(state,n);
        String remaining=n>=60?n/60+(n==60?" Minute":" Minuten"):n+(n==1?" Sekunde":" Sekunden");
        if(n==30)sink.accept(MaintenanceExtras.color(" \n \n&c&lDas Netzwerk startet gleich neu!\n&8• &7&oBeim Neustart werden alle Daten extra gesichert!\n \n&8• &7&oAlle Spieler werden der Reihe nach in Kürze &c&ogekickt&7&o!\n \n "));
        else sink.accept(MaintenanceExtras.color(" \n \n&c&lDas Netzwerk startet gleich neu!\n&cNeustart in: &e"+remaining+"\n \n "));
        for(Object player:viewers){
            try{MaintenanceExtras.call(player,"sendTitle",color("&c&lSERVER NEUSTART"),color("&7&oin &e&o"+remaining),0,30,10);}catch(Exception ignored){}
            if(n!=30)try{MaintenanceExtras.call(player,"playSound",MaintenanceExtras.call(player,"getLocation"),"minecraft:block.note_block.pling",1.0f,1.0f);}catch(Exception ignored){}
        }
    }
    public static void countdown(Object state,int n){
        if(!announced(n))return;
        try{Collection<?> players=(Collection<?>)GuiSkin490.invoke(Class.forName("org.bukkit.Bukkit").getMethod("getOnlinePlayers"),null,new Object[0]);
            deliver(state,n,players,message->org.bukkit.Bukkit.broadcast(net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer.legacySection().deserialize(message)));
        }catch(Exception ex){java.util.logging.Logger.getLogger("TPoD-Core").warning("Neustart-Ankündigung fehlgeschlagen: "+ex.getClass().getSimpleName());}
    }

    public static void start(Object object) {
        Object object2 = MaintenanceExtras.field(object, "seconds");
        if (object2 instanceof Number) {
            MaintenanceExtras.countdown(object, ((Number)object2).intValue());
        }
    }

    // Per-ping snapshot, so later protocol listeners cannot undo maintenance.
    private static final java.util.Map<com.destroystokyo.paper.event.server.PaperServerListPingEvent,String> CLOSED_PINGS = java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());
    private static void applyClosed(com.destroystokyo.paper.event.server.PaperServerListPingEvent event, String text) {
        event.setMotd(text);
        event.setProtocolVersion(-1);
        event.setVersion("§cWARTUNGSARBEITEN");
        event.setMaxPlayers(-1);
        event.getListedPlayers().clear();
    }
    public static boolean restoreMaintenancePing(com.destroystokyo.paper.event.server.PaperServerListPingEvent event) {
        String text = CLOSED_PINGS.get(event);
        if (text == null) return false;
        applyClosed(event, text);
        return true;
    }
    public static void ping(Object object, Object object2) {
        String text = color(motd(object));
        if (object2 instanceof com.destroystokyo.paper.event.server.PaperServerListPingEvent event) {
            if (Boolean.TRUE.equals(field(object, "closed"))) {
                CLOSED_PINGS.put(event, text);
                applyClosed(event, text);
            } else {
                CLOSED_PINGS.remove(event);
                event.setMotd(text);
            }
        } else if (object2 instanceof org.bukkit.event.server.ServerListPingEvent event) {
            event.setMotd(text);
        }
    }
}
