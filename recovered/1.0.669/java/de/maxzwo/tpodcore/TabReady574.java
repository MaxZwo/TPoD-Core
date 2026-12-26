package de.maxzwo.tpodcore;

import java.lang.reflect.InvocationTargetException;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import java.util.logging.Level;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;

public final class TabReady574 {
   public static boolean ready() {
      try {
         Plugin var0 = Bukkit.getPluginManager().getPlugin("TAB");
         return var0 != null && var0.isEnabled() ? instance(Class.forName("me.neznamy.tab.api.TabAPI", true, var0.getClass().getClassLoader())) != null : false;
      } catch (Exception var1) {
         if (!unavailable(var1)) {
            Bukkit.getLogger().log(Level.FINE, "TAB-Anbindung noch nicht verfügbar", var1);
         }

         return false;
      }
   }

   public static Object instance(Class<?> var0) throws Exception {
      try {
         return var0.getMethod("getInstance").invoke(null);
      } catch (InvocationTargetException var2) {
         if (unavailable(var2)) {
            return null;
         } else {
            throw var2;
         }
      }
   }

   public static boolean unavailable(Throwable var0) {
      Set var1 = Collections.newSetFromMap(new IdentityHashMap());

      while (var0 != null && var1.add(var0)) {
         if (var0 instanceof IllegalStateException
            && var0.getMessage() != null
            && (var0.getMessage().contains("API instance is null") || var0.getMessage().contains("This player is not loaded yet"))) {
            return true;
         }

         var0 = var0.getCause();
      }

      return false;
   }
}
