package de.maxzwo.tpodcore.maintenance;

import de.maxzwo.tpodcore.GuiSkin490;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.logging.Logger;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.event.player.PlayerLoginEvent.Result;

public final class MaintenanceGate {
   private MaintenanceGate() {
   }

   public static boolean blockJoin(Object var0, Object var1) {
      try {
         Field var2 = var0.getClass().getDeclaredField("counting");
         Field var3 = var0.getClass().getDeclaredField("seconds");
         var2.setAccessible(true);
         var3.setAccessible(true);
         if (!var2.getBoolean(var0) || var3.getInt(var0) > 60) {
            return false;
         }

         if (var1 instanceof PlayerLoginEvent var4) {
            var4.disallow(Result.KICK_OTHER, MaintenanceExtras.kick());
            return true;
         }
      } catch (Exception var5) {
         Logger.getLogger("TPoD-Core").warning("Neustart-Join-Sperre: " + var5.getClass().getSimpleName());
      }

      return false;
   }

   public static void activate(Object var0, int var1) {
      if (var1 >= 1 && var1 <= 60) {
         try {
            Field var2 = var0.getClass().getDeclaredField("closed");
            var2.setAccessible(true);
            if (var2.getBoolean(var0)) {
               return;
            }

            var2.setBoolean(var0, true);
            Method var3 = var0.getClass().getDeclaredMethod("save");
            var3.setAccessible(true);
            GuiSkin490.invoke(var3, var0, new Object[0]);
         } catch (Exception var4) {
            Logger.getLogger("TPoD-Core").warning("Wartungsmodus konnte nicht ab einer Minute aktiviert werden: " + var4);
         }
      }
   }
}
