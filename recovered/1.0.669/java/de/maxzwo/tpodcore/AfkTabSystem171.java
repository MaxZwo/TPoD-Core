package de.maxzwo.tpodcore;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

public final class AfkTabSystem171 {
   private static Object plugin;
   private static final List<Object> KEEP = new ArrayList<>();

   private AfkTabSystem171() {
   }

   public static synchronized void start(Object var0) throws Exception {
      plugin = var0;
      register("org.bukkit.event.player.PlayerJoinEvent");
      register("org.bukkit.event.player.PlayerChangedWorldEvent");
      scheduleLater(5L, AfkTabSystem171::refreshAll);
      scheduleTimer(40L, 40L, AfkTabSystem171::refreshAll);
      log("AFK-Tab-Isolation aktiv: AFK sieht nur sich selbst; andere sehen AFK nicht.");
   }

   private static void register(String var0) throws Exception {
      ClassLoader var1 = plugin.getClass().getClassLoader();
      Class var2 = Class.forName(var0, true, var1);
      Class var3 = Class.forName("org.bukkit.event.Listener", true, var1);
      Object var4 = SafeProxy329.newProxyInstance(var1, new Class[]{var3}, (var0x, var1x, var2x) -> defaultValue(var1x.getReturnType()));
      KEEP.add(var4);
      Class var5 = Class.forName("org.bukkit.event.EventPriority", true, var1);
      Enum var6 = Enum.valueOf(var5.asSubclass(Enum.class), "MONITOR");
      Class var7 = Class.forName("org.bukkit.plugin.EventExecutor", true, var1);
      Object var8 = SafeProxy329.newProxyInstance(var1, new Class[]{var7}, (var0x, var1x, var2x) -> {
         if ("execute".equals(var1x.getName())) {
            scheduleLater(3L, AfkTabSystem171::refreshAll);
         }

         return null;
      });
      KEEP.add(var8);
      Object var9 = Reflect168.call(Reflect168.call(plugin, "getServer"), "getPluginManager");

      for (Method var13 : var9.getClass().getMethods()) {
         if (var13.getName().equals("registerEvent") && var13.getParameterCount() == 6) {
            GuiSkin490.invoke(var13, var9, new Object[]{var2, var4, var6, var8, plugin, true});
            return;
         }
      }
   }

   private static void refreshAll() {
      try {
         Object var0 = Reflect168.call(Reflect168.call(plugin, "getServer"), "getOnlinePlayers");
         if (!(var0 instanceof Iterable)) {
            return;
         }

         ArrayList var1 = new ArrayList();

         for (Object var3 : (Iterable)var0) {
            var1.add(var3);
         }

         for (Object var12 : var1) {
            boolean var4 = isAfk(var12);

            for (Object var6 : var1) {
               if (var12 != var6) {
                  boolean var7 = var4 || isAfk(var6);

                  try {
                     Reflect168.call(var12, var7 ? "hidePlayer" : "showPlayer", plugin, var6);
                  } catch (Throwable var9) {
                  }
               }
            }
         }
      } catch (Throwable var10) {
      }
   }

   private static boolean isAfk(Object var0) {
      try {
         Object var1 = Reflect168.call(var0, "getWorld");
         String var2 = String.valueOf(Reflect168.call(var1, "getName"));
         return "afk".equalsIgnoreCase(var2);
      } catch (Throwable var3) {
         return false;
      }
   }

   private static void scheduleLater(long var0, Runnable var2) {
      try {
         Object var3 = Reflect168.call(Reflect168.call(plugin, "getServer"), "getScheduler");
         Reflect168.call(var3, "runTaskLater", plugin, var2, var0);
      } catch (Throwable var4) {
      }
   }

   private static void scheduleTimer(long var0, long var2, Runnable var4) {
      try {
         Object var5 = Reflect168.call(Reflect168.call(plugin, "getServer"), "getScheduler");
         Reflect168.call(var5, "runTaskTimer", plugin, var4, var0, var2);
      } catch (Throwable var6) {
      }
   }

   private static Object defaultValue(Class<?> var0) {
      if (!var0.isPrimitive()) {
         return null;
      } else if (var0 == boolean.class) {
         return false;
      } else if (var0 == char.class) {
         return '\u0000';
      } else if (var0 == byte.class) {
         return (byte)0;
      } else if (var0 == short.class) {
         return (short)0;
      } else if (var0 == int.class) {
         return 0;
      } else if (var0 == long.class) {
         return 0L;
      } else if (var0 == float.class) {
         return 0.0F;
      } else {
         return var0 == double.class ? 0.0 : null;
      }
   }

   private static void log(String var0) {
      try {
         Object var1 = Reflect168.call(plugin, "getLogger");
         Reflect168.call(var1, "info", "[AFKTab171] " + var0);
      } catch (Throwable var2) {
      }
   }
}
