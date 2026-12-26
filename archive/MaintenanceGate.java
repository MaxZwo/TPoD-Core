/*
 * Decompiled with CFR 0.152.
 */
package de.maxzwo.tpodcore.maintenance;

import de.maxzwo.tpodcore.GuiSkin490;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.logging.Logger;

public final class MaintenanceGate {
    private MaintenanceGate() {
    }

    public static boolean blockJoin(Object instance,Object event){
        try {Field count=instance.getClass().getDeclaredField("counting"),seconds=instance.getClass().getDeclaredField("seconds");count.setAccessible(true);seconds.setAccessible(true);
            if(!count.getBoolean(instance)||seconds.getInt(instance)>60)return false;
            if(event instanceof org.bukkit.event.player.PlayerLoginEvent login){login.disallow(org.bukkit.event.player.PlayerLoginEvent.Result.KICK_OTHER,MaintenanceExtras.kick());return true;}
        }catch(Exception ex){Logger.getLogger("TPoD-Core").warning("Neustart-Join-Sperre: "+ex.getClass().getSimpleName());}return false;
    }
    public static void activate(Object object, int n) {
        if (n < 1 || n > 60) {
            return;
        }
        try {
            Field field = object.getClass().getDeclaredField("closed");
            field.setAccessible(true);
            if(field.getBoolean(object)) return;
            field.setBoolean(object, true);
            Method method = object.getClass().getDeclaredMethod("save", new Class[0]);
            method.setAccessible(true);
            GuiSkin490.invoke(method, object, new Object[0]);
        }
        catch (Exception reflectiveOperationException) {
            Logger.getLogger("TPoD-Core").warning("Wartungsmodus konnte nicht ab einer Minute aktiviert werden: " + String.valueOf(reflectiveOperationException));
        }
    }
}

