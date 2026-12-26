package de.maxzwo.tpodcore;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public final class RuntimeFix103 {
   private static Object plugin;
   private static final List<Object> KEEP = new ArrayList<>();

   private RuntimeFix103() {
   }

   public static void start(Object var0) {
      plugin = var0;

      try {
         installAfkChatShield();
         log("AFK-Chat-Sperre aktiv.");
      } catch (Throwable var4) {
         log("AFK-Chat-Sperre Fehler: " + root(var4));
      }

      try {
         installHologramWorldRefresh();
         log("Hologramm-Weltwechsel-Fix aktiv.");
      } catch (Throwable var3) {
         log("Hologramm-Fix Fehler: " + root(var3));
      }

      try {
         applyHologramOffsets();
      } catch (Throwable var2) {
         log("Hologramm-Offset Fehler: " + root(var2));
      }
   }

   private static void installAfkChatShield() throws Exception {
      for (String var3 : new String[]{"io.papermc.paper.event.player.AsyncChatEvent", "org.bukkit.event.player.AsyncPlayerChatEvent"}) {
         try {
            Class.forName(var3);

            for (String var7 : new String[]{"LOWEST", "HIGH", "HIGHEST", "MONITOR"}) {
               registerEvent(var3, var7, false, RuntimeFix103::handleChat);
            }
         } catch (ClassNotFoundException var8) {
         }
      }
   }

   private static void handleChat(Object var0) throws Exception {
      Object var1 = invoke0(var0, "getPlayer");
      if (var1 != null) {
         if (isAfk(var1)) {
            setCancelled(var0, true);
            clearAudience(var0);
         } else {
            removeAfkAudience(var0);
         }
      }
   }

   private static void clearAudience(Object var0) {
      try {
         Object var1 = invoke0(var0, "viewers");
         if (var1 instanceof Collection) {
            ((Collection)var1).clear();
         }
      } catch (Throwable var3) {
      }

      try {
         Object var4 = invoke0(var0, "getRecipients");
         if (var4 instanceof Collection) {
            ((Collection)var4).clear();
         }
      } catch (Throwable var2) {
      }
   }

   private static void removeAfkAudience(Object var0) {
      try {
         if (invoke0(var0, "viewers") instanceof Collection var2) {
            ArrayList var3 = new ArrayList();

            for (Object var5 : var2) {
               if (isAfkQuiet(var5)) {
                  var3.add(var5);
               }
            }

            var2.removeAll(var3);
         }
      } catch (Throwable var7) {
      }

      try {
         if (invoke0(var0, "getRecipients") instanceof Collection var9) {
            ArrayList var10 = new ArrayList();

            for (Object var12 : var9) {
               if (isAfkQuiet(var12)) {
                  var10.add(var12);
               }
            }

            var9.removeAll(var10);
         }
      } catch (Throwable var6) {
      }
   }

   private static void installHologramWorldRefresh() throws Exception {
      registerEvent("org.bukkit.event.player.PlayerChangedWorldEvent", "MONITOR", false, var0 -> {
         try {
            Object var1 = invoke0(var0, "getPlayer");
            Object var2 = var1 == null ? null : invoke0(var1, "getWorld");
            String var3 = var2 == null ? "" : String.valueOf(invoke0(var2, "getName"));
            refreshHolograms(var3);
            schedule(() -> refreshHolograms(var3), 5L);
            schedule(() -> refreshHolograms(var3), 20L);
         } catch (Throwable var4) {
            log("Hologramm-Refresh: " + root(var4));
         }
      });
   }

   private static void refreshHolograms(String var0) {
      try {
         Object var1 = getField(plugin, "holograms");
         if (var1 == null) {
            return;
         }

         try {
            Method var2 = var1.getClass().getDeclaredMethod("spawnForWorld", String.class);
            var2.setAccessible(true);
            GuiSkin490.invoke(var2, var1, new Object[]{var0});
         } catch (Throwable var4) {
            Method var3 = var1.getClass().getMethod("spawnAllAvailable");
            GuiSkin490.invoke(var3, var1, new Object[0]);
         }
      } catch (Throwable var5) {
         log("Hologramm-Refresh intern: " + root(var5));
      }
   }

   private static void applyHologramOffsets() throws Exception {
      Object var0 = invoke0(plugin, "getConfig");
      setConfig(var0, "holograms.y-offsets.portal_farmwelt_Klein", 0.1875);
      setConfig(var0, "holograms.y-offsets.portal_farmwelt_Groß", 0.1875);
      setConfig(var0, "holograms.y-offsets.portal_farmwelt_Gro?", 0.1875);

      try {
         invoke0(plugin, "saveConfig");
      } catch (Throwable var2) {
      }

      schedule(() -> refreshHolograms("CBSMALL"), 2L);
      schedule(() -> refreshHolograms("CBBIG"), 2L);
   }

   private static void setConfig(Object var0, String var1, Object var2) throws Exception {
      Method var3 = findMethod(var0.getClass(), "set", 2);
      if (var3 != null) {
         var3.setAccessible(true);
         GuiSkin490.invoke(var3, var0, new Object[]{var1, var2});
      }
   }

   private static void registerEvent(String var0, String var1, boolean var2, RuntimeFix103.EventFn var3) throws Exception {
      Class var4 = Class.forName("org.bukkit.Bukkit");
      Object var5 = GuiSkin490.invoke(var4.getMethod("getPluginManager"), null, new Object[0]);
      Class var6 = Class.forName(var0);
      Class var7 = Class.forName("org.bukkit.event.Listener");
      Class var8 = Class.forName("org.bukkit.event.EventPriority");
      Class var9 = Class.forName("org.bukkit.plugin.EventExecutor");
      Class var10 = Class.forName("org.bukkit.plugin.Plugin");
      Enum var11 = Enum.valueOf(var8, var1);
      Object var12 = SafeProxy329.newProxyInstance(
         RuntimeFix103.class.getClassLoader(), new Class[]{var7}, (var0x, var1x, var2x) -> defaultValue(var1x.getReturnType())
      );
      Object var13 = SafeProxy329.newProxyInstance(RuntimeFix103.class.getClassLoader(), new Class[]{var9}, (var2x, var3x, var4x) -> {
         if (var3x.getName().equals("execute") && var4x != null && var4x.length >= 2) {
            try {
               var3.run(var4x[1]);
            } catch (Throwable var6x) {
               log("Event " + var0 + ": " + root(var6x));
            }
         }

         return null;
      });
      Method var14 = var5.getClass().getMethod("registerEvent", Class.class, var7, var8, var9, var10, boolean.class);
      GuiSkin490.invoke(var14, var5, new Object[]{var6, var12, var11, var13, plugin, var2});
      KEEP.add(var12);
      KEEP.add(var13);
   }

   private static void schedule(Runnable var0, long var1) {
      try {
         Class var3 = Class.forName("org.bukkit.Bukkit");
         Object var4 = GuiSkin490.invoke(var3.getMethod("getScheduler"), null, new Object[0]);
         Class var5 = Class.forName("org.bukkit.plugin.Plugin");
         Method var6 = var4.getClass().getMethod("runTaskLater", var5, Runnable.class, long.class);
         GuiSkin490.invoke(var6, var4, new Object[]{plugin, var0, var1});
      } catch (Throwable var7) {
         log("Scheduler: " + root(var7));
      }
   }

   private static boolean isAfk(Object var0) throws Exception {
      Object var1 = invoke0(var0, "getWorld");
      return var1 == null ? false : "afk".equalsIgnoreCase(String.valueOf(invoke0(var1, "getName")));
   }

   private static boolean isAfkQuiet(Object var0) {
      try {
         return isAfk(var0);
      } catch (Throwable var2) {
         return false;
      }
   }

   private static void setCancelled(Object var0, boolean var1) {
      try {
         Method var2 = var0.getClass().getMethod("setCancelled", boolean.class);
         GuiSkin490.invoke(var2, var0, new Object[]{var1});
      } catch (Throwable var3) {
      }
   }

   private static Object invoke0(Object var0, String var1) throws Exception {
      Method var2 = findMethod(var0.getClass(), var1, 0);
      if (var2 == null) {
         throw new NoSuchMethodException(var1);
      }

      var2.setAccessible(true);
      return GuiSkin490.invoke(var2, var0, new Object[0]);
   }

   private static Method findMethod(Class<?> var0, String var1, int var2) {
      for (Class var3 = var0; var3 != null; var3 = var3.getSuperclass()) {
         for (Method var7 : var3.getDeclaredMethods()) {
            if (var7.getName().equals(var1) && var7.getParameterCount() == var2) {
               return var7;
            }
         }
      }

      for (Method var11 : var0.getMethods()) {
         if (var11.getName().equals(var1) && var11.getParameterCount() == var2) {
            return var11;
         }
      }

      return null;
   }

   private static Object getField(Object var0, String var1) throws Exception {
      for (Class var2 = var0.getClass(); var2 != null; var2 = var2.getSuperclass()) {
         try {
            Field var3 = var2.getDeclaredField(var1);
            var3.setAccessible(true);
            return var3.get(var0);
         } catch (NoSuchFieldException var4) {
         }
      }

      return null;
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

   private static String root(Throwable var0) {
      Throwable var1 = var0;

      while (var1.getCause() != null && var1.getCause() != var1) {
         var1 = var1.getCause();
      }

      return var1.getClass().getSimpleName() + ": " + var1.getMessage();
   }

   private static void log(String var0) {
      try {
         Object var1 = invoke0(plugin, "getLogger");
         Method var2 = findMethod(var1.getClass(), "info", 1);
         if (var2 != null) {
            var2.setAccessible(true);
            GuiSkin490.invoke(var2, var1, new Object[]{"[1.0.103] " + var0});
         }
      } catch (Throwable var3) {
      }
   }

   @FunctionalInterface
   private interface EventFn {
      void run(Object var1) throws Exception;
   }
}
