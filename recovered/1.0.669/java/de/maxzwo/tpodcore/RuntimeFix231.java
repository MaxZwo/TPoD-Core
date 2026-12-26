package de.maxzwo.tpodcore;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public final class RuntimeFix231 {
   private static Object plugin;
   private static long lastAfkSweep = 0L;
   private static final Map<Object, Long> forcedAfk = new HashMap<>();

   private RuntimeFix231() {
   }

   public static void start(Object var0) {
      plugin = var0;

      try {
         SchedulerCompat.runTaskTimer(var0, RuntimeFix231::tick, 1L, 20L);
         log("[233] AFK-10-Minuten-Fix aktiv; alte Bossbar-/Sound-Patches deaktiviert.");
      } catch (Throwable var2) {
         log("[233] AFK-Startfehler: " + root(var2));
      }
   }

   private static void tick() {
      long var0 = System.currentTimeMillis();
      if (var0 - lastAfkSweep >= 1000L) {
         lastAfkSweep = var0;

         try {
            enforceAutoAfk(var0);
         } catch (Throwable var3) {
            log("[233] AFK-Fix: " + root(var3));
         }
      }
   }

   private static void enforceAutoAfk(long var0) throws Exception {
      Field var2 = findField(plugin.getClass(), "befehleRegeln");
      if (var2 != null) {
         var2.setAccessible(true);
         Object var3 = var2.get(plugin);
         if (var3 != null) {
            Field var4 = findField(var3.getClass(), "lastActivity");
            if (var4 != null) {
               var4.setAccessible(true);
               if (var4.get(var3) instanceof Map var6) {
                  Class var7 = Class.forName("org.bukkit.entity.Player", true, plugin.getClass().getClassLoader());
                  Method var8 = var3.getClass().getDeclaredMethod("enterAfk", var7);
                  var8.setAccessible(true);
                  Class var9 = Class.forName("org.bukkit.Bukkit", true, plugin.getClass().getClassLoader());
                  Object var10 = GuiSkin490.invoke(var9.getMethod("getOnlinePlayers"), null, new Object[0]);
                  if (var10 instanceof Collection) {
                     for (Object var13 : (Collection)var10) {
                        Object var14 = invoke0(var13, "getUniqueId");
                        Object var15 = invoke0(var13, "getWorld");
                        String var16 = String.valueOf(invoke0(var15, "getName"));
                        if ("afk".equalsIgnoreCase(var16)) {
                           forcedAfk.remove(var14);
                        } else {
                           long var18 = var6.get(var14) instanceof Number var20 ? var20.longValue() : var0;
                           if (var0 - var18 < 600000L) {
                              forcedAfk.remove(var14);
                           } else {
                              long var26 = forcedAfk.getOrDefault(var14, 0L);
                              if (var0 - var26 >= 30000L) {
                                 forcedAfk.put(var14, var0);

                                 try {
                                    GuiSkin490.invoke(var8, var3, new Object[]{var13});
                                    var6.put(var14, var0);
                                 } catch (InvocationTargetException var25) {
                                    if (var25.getTargetException() instanceof Exception var24) {
                                       throw var24;
                                    }

                                    throw var25;
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static Field findField(Class<?> var0, String var1) {
      for (Class var2 = var0; var2 != null; var2 = var2.getSuperclass()) {
         try {
            return var2.getDeclaredField(var1);
         } catch (NoSuchFieldException var4) {
         }
      }

      return null;
   }

   private static Object invoke0(Object var0, String var1) throws Exception {
      return GuiSkin490.invoke(var0.getClass().getMethod(var1), var0, new Object[0]);
   }

   private static void log(String var0) {
      try {
         Object var1 = GuiSkin490.invoke(plugin.getClass().getMethod("getLogger"), plugin, new Object[0]);
         GuiSkin490.invoke(var1.getClass().getMethod("info", String.class), var1, new Object[]{var0});
      } catch (Throwable var2) {
      }
   }

   private static String root(Throwable var0) {
      while (var0.getCause() != null) {
         var0 = var0.getCause();
      }

      return var0.getClass().getSimpleName() + ": " + var0.getMessage();
   }
}
