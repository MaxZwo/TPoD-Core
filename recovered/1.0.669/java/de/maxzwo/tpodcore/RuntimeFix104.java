package de.maxzwo.tpodcore;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class RuntimeFix104 {
   private static Object plugin;
   private static final List<Object> KEEP = new ArrayList<>();

   private RuntimeFix104() {
   }

   public static void start(Object var0) {
      plugin = var0;
      safe("AFK-Fruehfilter", RuntimeFix104::installEarlyAfkChatBlock);
      safe("Hologramm-Weltwechsel", RuntimeFix104::installStrongHologramRefresh);
      log("RuntimeFix 1.0.104 aktiv.");
   }

   private static void installEarlyAfkChatBlock() throws Exception {
      String[] var0 = new String[]{"io.papermc.paper.event.player.AsyncChatEvent", "org.bukkit.event.player.AsyncPlayerChatEvent"};

      for (String var4 : var0) {
         try {
            Class.forName(var4);
            registerEventFirst(var4, "LOWEST", false, var0x -> {
               Object var1 = invoke0(var0x, "getPlayer");
               if (var1 != null && isAfk(var1)) {
                  setCancelled(var0x, true);
                  clearAudience(var0x);
               }
            });
         } catch (ClassNotFoundException var6) {
         }
      }
   }

   private static void installStrongHologramRefresh() throws Exception {
      registerEvent("org.bukkit.event.player.PlayerChangedWorldEvent", "MONITOR", false, var0 -> {
         Object var1 = invoke0(var0, "getPlayer");
         if (var1 != null) {
            Object var2 = invoke0(var1, "getWorld");
            if (var2 != null) {
               String var3 = String.valueOf(invoke0(var2, "getName"));
               forceRefreshWorld(var3);
               schedule(() -> forceRefreshWorld(var3), 5L);
               schedule(() -> forceRefreshWorld(var3), 20L);
               schedule(() -> forceRefreshWorld(var3), 60L);
            }
         }
      });
   }

   private static void forceRefreshWorld(String var0) {
      try {
         Object var1 = getField(plugin, "holograms");
         if (var1 == null) {
            return;
         }

         if (getField(var1, "holos") instanceof Map var3) {
            Method var4 = findMethod(var1.getClass(), "removeOne", 1);
            Method var5 = findMethod(var1.getClass(), "spawnForWorld", 1);
            if (var4 != null) {
               var4.setAccessible(true);
            }

            if (var5 != null) {
               var5.setAccessible(true);
            }

            ArrayList var6 = new ArrayList();

            for (Object var8 : var3.values()) {
               if (var8 != null) {
                  Object var9 = getField(var8, "world");
                  Object var10 = getField(var8, "name");
                  if (var9 != null && var10 != null && var0.equalsIgnoreCase(String.valueOf(var9))) {
                     var6.add(String.valueOf(var10));
                  }
               }
            }

            if (var4 != null) {
               for (String var15 : var6) {
                  try {
                     GuiSkin490.invoke(var4, var1, new Object[]{var15});
                  } catch (Throwable var11) {
                  }
               }
            }

            if (var5 != null) {
               GuiSkin490.invoke(var5, var1, new Object[]{var0});
               return;
            }
         }

         Method var13 = findMethod(var1.getClass(), "spawnAllAvailable", 0);
         if (var13 != null) {
            var13.setAccessible(true);
            GuiSkin490.invoke(var13, var1, new Object[0]);
         }
      } catch (Throwable var12) {
         log("Hologramm-Neuladen fehlgeschlagen: " + root(var12));
      }
   }

   private static void installAuctionIntercept() throws Exception {
      registerEventFirst(
         "org.bukkit.event.player.PlayerCommandPreprocessEvent",
         "LOWEST",
         false,
         var0 -> {
            Object var1 = invoke0(var0, "getMessage");
            if (var1 != null) {
               String var2 = String.valueOf(var1).trim();
               if (var2.startsWith("/")) {
                  String var3 = var2.substring(1).trim();
                  if (!var3.isEmpty()) {
                     String[] var4 = var3.split("\\s+");
                     String var5 = var4[0].toLowerCase(Locale.ROOT);
                     if (var5.equals("auction")
                        || var5.equals("ah")
                        || var5.equals("auktion")
                        || var5.equals("tpod-core:auction")
                        || var5.equals("tpodcore:auction")) {
                        setCancelled(var0, true);
                        Object var6 = invoke0(var0, "getPlayer");
                        if (var6 != null) {
                           String[] var7 = Arrays.copyOfRange(var4, 1, var4.length);
                           runAuction(var6, var5, var7);
                        }
                     }
                  }
               }
            }
         }
      );
   }

   private static void runAuction(Object var0, String var1, String[] var2) {
      try {
         Object var3 = call(plugin, "getCommand", "auction");
         if (var3 == null) {
            log("/auction: PluginCommand nicht gefunden.");
            return;
         }

         Object var4 = invoke0(var3, "getExecutor");
         if (var4 == null || var4.getClass().getName().equals("de.maxzwo.tpodcore.TPoDCore")) {
            try {
               Class var5 = Class.forName("de.maxzwo.tpodcore.AuctionModule");
               Method var6 = findMethod(var5, "start", 1);
               if (var6 != null) {
                  var6.setAccessible(true);
                  GuiSkin490.invoke(var6, null, new Object[]{plugin});
                  var4 = invoke0(var3, "getExecutor");
               }
            } catch (Throwable var10) {
               log("/auction: Modul-Neustart fehlgeschlagen: " + root(var10));
            }
         }

         if (var4 == null) {
            log("/auction: Kein Executor vorhanden.");
            return;
         }

         Method var12 = null;

         for (Method var9 : var4.getClass().getMethods()) {
            if (var9.getName().equals("onCommand") && var9.getParameterCount() == 4) {
               var12 = var9;
               break;
            }
         }

         if (var12 == null) {
            log("/auction: onCommand nicht gefunden.");
            return;
         }

         var12.setAccessible(true);
         GuiSkin490.invoke(var12, var4, new Object[]{var0, var3, var1.contains(":") ? "auction" : var1, var2});
      } catch (Throwable var11) {
         log("/auction konnte nicht ausgefuehrt werden: " + root(var11));
      }
   }

   private static void safe(String var0, RuntimeFix104.Throwing var1) {
      try {
         var1.run();
         log(var0 + " aktiv.");
      } catch (Throwable var3) {
         log(var0 + " fehlgeschlagen: " + root(var3));
      }
   }

   private static void registerEvent(String var0, String var1, boolean var2, RuntimeFix104.EventFn var3) throws Exception {
      registerEventInternal(var0, var1, var2, var3, false);
   }

   private static void registerEventFirst(String var0, String var1, boolean var2, RuntimeFix104.EventFn var3) throws Exception {
      registerEventInternal(var0, var1, var2, var3, true);
   }

   private static void registerEventInternal(String var0, String var1, boolean var2, RuntimeFix104.EventFn var3, boolean var4) throws Exception {
      Class var5 = Class.forName(var0);
      Class var6 = Class.forName("org.bukkit.event.Listener");
      Class var7 = Class.forName("org.bukkit.plugin.EventExecutor");
      Class var8 = Class.forName("org.bukkit.event.EventPriority");
      Enum var9 = Enum.valueOf(var8.asSubclass(Enum.class), var1);
      Object var10 = GuiSkin490.invoke(Class.forName("org.bukkit.Bukkit").getMethod("getPluginManager"), null, new Object[0]);
      Object var11 = SafeProxy329.newProxyInstance(var6.getClassLoader(), new Class[]{var6}, (var0x, var1x, var2x) -> defaultValue(var1x.getReturnType()));
      Object var12 = SafeProxy329.newProxyInstance(var7.getClassLoader(), new Class[]{var7}, (var2x, var3x, var4x) -> {
         if (var3x.getName().equals("execute") && var4x != null && var4x.length >= 2) {
            try {
               var3.run(var4x[1]);
            } catch (Throwable var6x) {
               log("Event " + var0 + ": " + root(var6x));
            }
         }

         return defaultValue(var3x.getReturnType());
      });
      KEEP.add(var11);
      KEEP.add(var12);
      Object var13 = null;
      ArrayList var14 = new ArrayList();
      Method var15 = null;
      Method var16 = null;
      if (var4) {
         try {
            Method var17 = var5.getMethod("getHandlerList");
            var13 = GuiSkin490.invoke(var17, null, new Object[0]);
            Object[] var18 = (Object[])GuiSkin490.invoke(var13.getClass().getMethod("getRegisteredListeners"), var13, new Object[0]);

            for (Method var22 : var13.getClass().getMethods()) {
               if (var22.getName().equals("unregister")
                  && var22.getParameterCount() == 1
                  && var22.getParameterTypes()[0].getName().endsWith("RegisteredListener")) {
                  var15 = var22;
               }

               if (var22.getName().equals("register")
                  && var22.getParameterCount() == 1
                  && var22.getParameterTypes()[0].getName().endsWith("RegisteredListener")) {
                  var16 = var22;
               }
            }

            for (Object var37 : var18) {
               Object var23 = invoke0(var37, "getPriority");
               if (String.valueOf(var23).equals(var1) && var15 != null) {
                  var14.add(var37);
                  GuiSkin490.invoke(var15, var13, new Object[]{var37});
               }
            }
         } catch (Throwable var25) {
            var14.clear();
            var13 = null;
            Object var26 = null;
            var16 = null;
         }
      }

      Method var27 = null;

      for (Method var36 : var10.getClass().getMethods()) {
         if (var36.getName().equals("registerEvent") && var36.getParameterCount() == 6) {
            var27 = var36;
            break;
         }
      }

      if (var27 == null) {
         throw new NoSuchMethodException("PluginManager.registerEvent");
      }

      GuiSkin490.invoke(var27, var10, new Object[]{var5, var11, var9, var12, plugin, var2});
      if (var13 != null && var16 != null) {
         for (Object var32 : var14) {
            try {
               GuiSkin490.invoke(var16, var13, new Object[]{var32});
            } catch (Throwable var24) {
            }
         }
      }
   }

   private static boolean isAfk(Object var0) {
      try {
         Object var1 = invoke0(var0, "getWorld");
         return var1 != null && "afk".equalsIgnoreCase(String.valueOf(invoke0(var1, "getName")));
      } catch (Throwable var2) {
         return false;
      }
   }

   private static void clearAudience(Object var0) {
      for (String var4 : new String[]{"viewers", "getRecipients"}) {
         try {
            if (invoke0(var0, var4) instanceof Collection var6) {
               var6.clear();
            }
         } catch (Throwable var7) {
         }
      }
   }

   private static void setCancelled(Object var0, boolean var1) {
      try {
         call(var0, "setCancelled", var1);
      } catch (Throwable var3) {
      }
   }

   private static void schedule(Runnable var0, long var1) {
      try {
         Object var3 = GuiSkin490.invoke(Class.forName("org.bukkit.Bukkit").getMethod("getScheduler"), null, new Object[0]);
         Method[] var4 = var3.getClass().getMethods();

         for (int var5 = 0; var5 < var4.length; var5++) {
            Method var6 = var4[var5];
            if (var6.getName().equals("runTaskLater")) {
               Class[] var7 = var6.getParameterTypes();
               if (var7.length == 3 && var7[1] == Runnable.class) {
                  GuiSkin490.invoke(var6, var3, new Object[]{plugin, var0, var1});
                  return;
               }
            }
         }
      } catch (Throwable var8) {
         log("[Fix104] Scheduler: task scheduling failed");
      }
   }

   private static Object call(Object var0, String var1, Object... var2) throws Exception {
      var2 = FriendChat482.before(var0, var1, var2);
      Method var3 = findMethod(var0.getClass(), var1, var2.length);
      if (var3 == null) {
         throw new NoSuchMethodException(var1);
      }

      var3.setAccessible(true);

      try {
         return GuiSkin490.invoke(var3, var0, var2);
      } catch (InvocationTargetException var5) {
         throw new Exception(var5.getCause());
      }
   }

   private static Object invoke0(Object var0, String var1) throws Exception {
      return call(var0, var1);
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

   private static Object getField(Object var0, String var1) {
      if (var0 == null) {
         return null;
      }

      for (Class var2 = var0.getClass(); var2 != null; var2 = var2.getSuperclass()) {
         try {
            Field var3 = var2.getDeclaredField(var1);
            var3.setAccessible(true);
            return var3.get(var0);
         } catch (Throwable var4) {
         }
      }

      return null;
   }

   private static Object defaultValue(Class<?> var0) {
      if (var0 == void.class || !var0.isPrimitive()) {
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

      while (var1 instanceof InvocationTargetException && ((InvocationTargetException)var1).getCause() != null) {
         var1 = ((InvocationTargetException)var1).getCause();
      }

      while (var1.getCause() != null && var1.getCause() != var1) {
         var1 = var1.getCause();
      }

      return var1.getClass().getSimpleName() + (var1.getMessage() == null ? "" : ": " + var1.getMessage());
   }

   private static void log(String var0) {
      try {
         Object var1 = invoke0(plugin, "getLogger");
         call(var1, "info", "[Fix104] " + var0);
      } catch (Throwable var2) {
      }
   }

   private interface EventFn {
      void run(Object var1) throws Exception;
   }

   private interface Throwing {
      void run() throws Exception;
   }
}
