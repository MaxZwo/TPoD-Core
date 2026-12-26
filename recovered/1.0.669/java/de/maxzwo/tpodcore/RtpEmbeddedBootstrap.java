package de.maxzwo.tpodcore;

import java.io.File;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Logger;

public final class RtpEmbeddedBootstrap {
   private static final AtomicBoolean STARTED = new AtomicBoolean(false);
   private static volatile Object embedded;
   private static volatile Object expansion;
   private static volatile Object hostPlugin;

   private RtpEmbeddedBootstrap() {
   }

   public static void start(Object var0) {
      if (var0 != null && STARTED.compareAndSet(false, true)) {
         hostPlugin = var0;

         try {
            if (!configBoolean(var0, "systems.rtp.enabled", true)) {
               log(var0, "[RTP] Integriertes RTP-System ist in der Config deaktiviert.");
               return;
            }

            ClassLoader var1 = var0.getClass().getClassLoader();
            Class var2 = Class.forName("de.zwoyczyk.rtpsystem.RtpSystemPlugin", true, var1);
            Object var3 = allocateWithoutConstructor(var2);
            copyJavaPluginState(var0, var3);
            migrateStandaloneData(var0);
            embedded = var3;
            Class var4 = Class.forName("de.zwoyczyk.rtpsystem.service.DataStore", true, var1);
            Object var5 = construct(var4, var3);
            setField(var3, "dataStore", var5);
            Class var6 = Class.forName("de.zwoyczyk.rtpsystem.service.ExplorationService", true, var1);
            Object var7 = construct(var6, var3);
            setField(var3, "explorationService", var7);
            Class var8 = Class.forName("de.zwoyczyk.rtpsystem.service.RtpService", true, var1);
            Object var9 = construct(var8, var3, var5);
            setField(var3, "rtpService", var9);
            registerCommands(var0, var3, var1);
            registerListeners(var0, var3, var9, var1);
            invoke(var7, "start");
            startTeleportMenuRefresh(var0, var3, var1);
            registerPlaceholderExpansion(var0, var3, var1);
            registerDisableHook(var0, var3, var1);
            log(var0, "[RTP] RTP-System 1.0.0 wurde vollständig in TPoD-Core integriert und aktiviert.");
         } catch (Throwable var10) {
            STARTED.set(false);
            log(var0, "[RTP] Integration konnte nicht gestartet werden: " + root(var10));
            var10.printStackTrace();
         }
      }
   }

   private static void registerCommands(Object var0, Object var1, ClassLoader var2) throws Exception {
      Class var3 = Class.forName("de.zwoyczyk.rtpsystem.command.FarmweltCommand", true, var2);
      Object var4 = construct(var3, var1);
      setCommandExecutor(var0, "farmwelt", var4, null);
      setCommandExecutor(var0, "freebuild", var4, null);
      Class var5 = Class.forName("de.zwoyczyk.rtpsystem.command.RtpSystemCommand", true, var2);
      Object var6 = construct(var5, var1);
      setCommandExecutor(var0, "rtpsystem", var6, var6);
   }

   private static void setCommandExecutor(Object var0, String var1, Object var2, Object var3) throws Exception {
      Object var4 = invoke(var0, "getCommand", var1);
      if (var4 == null) {
         throw new IllegalStateException("Befehl /" + var1 + " fehlt in plugin.yml");
      }

      invokeCompatible(var4, "setExecutor", var2);
      if (var3 != null) {
         invokeCompatible(var4, "setTabCompleter", var3);
      }
   }

   private static void registerListeners(Object var0, Object var1, Object var2, ClassLoader var3) throws Exception {
      Object var4 = invoke(var0, "getServer");
      Object var5 = invoke(var4, "getPluginManager");
      Object var6 = construct(Class.forName("de.zwoyczyk.rtpsystem.gui.MenuListener", true, var3), var1);
      Object var7 = construct(Class.forName("de.zwoyczyk.rtpsystem.service.DamageProtectionListener", true, var3), var2);
      Object var8 = construct(Class.forName("de.zwoyczyk.rtpsystem.service.PortalListener", true, var3), var1);
      registerEvents(var5, var6, var1);
      registerEvents(var5, var7, var1);
      registerEvents(var5, var8, var1);
   }

   private static void registerEvents(Object var0, Object var1, Object var2) throws Exception {
      for (Method var6 : var0.getClass().getMethods()) {
         if (var6.getName().equals("registerEvents") && var6.getParameterCount() == 2) {
            GuiSkin490.invoke(var6, var0, new Object[]{var1, var2});
            return;
         }
      }

      throw new NoSuchMethodException("PluginManager.registerEvents");
   }

   private static void startTeleportMenuRefresh(Object var0, Object var1, ClassLoader var2) throws Exception {
      Class var3 = Class.forName("de.zwoyczyk.rtpsystem.gui.TeleportHolder", true, var2);
      Class var4 = Class.forName("de.zwoyczyk.rtpsystem.gui.TeleportMenu", true, var2);
      Method var5 = null;

      for (Method var9 : var4.getDeclaredMethods()) {
         if (var9.getName().equals("refreshFreeTeleport") && var9.getParameterCount() == 4) {
            var5 = var9;
            break;
         }
      }

      if (var5 == null) {
         throw new NoSuchMethodException("TeleportMenu.refreshFreeTeleport");
      }

      var5.setAccessible(true);
      Method var10 = var5;
      Runnable var11 = () -> {
         try {
            Object var4x = invoke(var0, "getServer");
            Object var5x = invoke(var4x, "getOnlinePlayers");
            if (!(var5x instanceof Iterable)) {
               return;
            }

            for (Object var8 : (Iterable)var5x) {
               Object var9x = invoke(var8, "getOpenInventory");
               Object var10x = invoke(var9x, "getTopInventory");
               Object var11x = invoke(var10x, "getHolder");
               if (var11x != null && var3.isInstance(var11x)) {
                  GuiSkin490.invoke(var10, null, new Object[]{var1, var8, var11x, var10x});
               }
            }
         } catch (Throwable var12x) {
         }
      };
      Object var12 = invoke(var0, "getServer");
      Object var13 = invoke(var12, "getScheduler");
      invokeSchedulerTimer(var13, var0, var11, 20L, 20L);
   }

   private static void invokeSchedulerTimer(Object var0, Object var1, Runnable var2, long var3, long var5) throws Exception {
      SchedulerCompat.runTaskTimer(var1, var2, var3, var5);
   }

   private static void registerPlaceholderExpansion(Object var0, Object var1, ClassLoader var2) {
      try {
         Object var3 = invoke(invoke(var0, "getServer"), "getPluginManager");
         if (!(invoke(var3, "isPluginEnabled", "PlaceholderAPI") instanceof Boolean var5 && var5)) {
            log(var0, "[RTP] PlaceholderAPI nicht gefunden; RTP-Placeholder bleiben deaktiviert.");
            return;
         }

         Object var6 = construct(Class.forName("de.maxzwo.tpodcore.RtpPlaceholderBridge", true, var2), var0);
         if (invoke(var6, "register") instanceof Boolean var8 && !var8) {
            throw new IllegalStateException("RTP-Placeholder konnten nicht registriert werden");
         }

         expansion = var6;
         log(var0, "[RTP] PlaceholderAPI erkannt; RTP-Placeholder registriert.");
      } catch (Throwable var9) {
         log(var0, "[RTP] Placeholder konnten nicht registriert werden: " + root(var9));
      }
   }

   private static void registerDisableHook(Object var0, Object var1, ClassLoader var2) {
      try {
         Class var3 = Class.forName("org.bukkit.event.Listener", true, var2);
         Class var4 = Class.forName("org.bukkit.plugin.EventExecutor", true, var2);
         Class var5 = Class.forName("org.bukkit.event.server.PluginDisableEvent", true, var2);
         Class var6 = Class.forName("org.bukkit.event.EventPriority", true, var2);
         Enum var7 = Enum.valueOf(var6.asSubclass(Enum.class), "MONITOR");
         Object var8 = SafeProxy329.newProxyInstance(var2, new Class[]{var3}, (var0x, var1x, var2x) -> null);
         Object var9 = SafeProxy329.newProxyInstance(var2, new Class[]{var4}, (var2x, var3x, var4x) -> {
            if (var4x != null && var4x.length >= 2) {
               Object var5x = var4x[1];
               Object var6x = invoke(var5x, "getPlugin");
               if (var6x == var0) {
                  cleanup(var0, var1);
               }
            }

            return null;
         });
         Object var10 = invoke(invoke(var0, "getServer"), "getPluginManager");

         for (Method var14 : var10.getClass().getMethods()) {
            if (var14.getName().equals("registerEvent") && var14.getParameterCount() == 6) {
               GuiSkin490.invoke(var14, var10, new Object[]{var5, var8, var7, var9, var0, true});
               return;
            }
         }
      } catch (Throwable var15) {
         log(var0, "[RTP] Disable-Hook konnte nicht registriert werden: " + root(var15));
      }
   }

   private static synchronized void cleanup(Object var0, Object var1) {
      try {
         if (expansion != null) {
            try {
               invoke(expansion, "unregister");
            } catch (Throwable var10) {
            }

            expansion = null;
         }

         try {
            invoke(var1, "onDisable");
         } catch (Throwable var9) {
         }

         try {
            Object var2 = invoke(invoke(var0, "getServer"), "getScheduler");
            invokeCompatible(var2, "cancelTasks", var1);
         } catch (Throwable var8) {
         }

         try {
            Class var13 = Class.forName("org.bukkit.event.HandlerList", true, var0.getClass().getClassLoader());

            for (Method var6 : var13.getMethods()) {
               if (var6.getName().equals("unregisterAll") && var6.getParameterCount() == 1 && Modifier.isStatic(var6.getModifiers())) {
                  Class var7 = var6.getParameterTypes()[0];
                  if (var7.isInstance(var1)) {
                     GuiSkin490.invoke(var6, null, new Object[]{var1});
                     break;
                  }
               }
            }
         } catch (Throwable var11) {
         }

         embedded = null;
         STARTED.set(false);
         log(var0, "[RTP] Integriertes RTP-System sauber beendet.");
      } catch (Throwable var12) {
      }
   }

   private static void migrateStandaloneData(Object var0) {
      try {
         if (!(invoke(var0, "getDataFolder") instanceof File var2)) {
            return;
         }

         File var3 = new File(var2, "data.yml");
         if (var3.isFile()) {
            return;
         }

         File var4 = var2.getParentFile();
         if (var4 == null) {
            return;
         }

         File var5 = new File(new File(var4, "RTP-System"), "data.yml");
         if (!var5.isFile()) {
            return;
         }

         if (!var2.isDirectory()) {
            var2.mkdirs();
         }

         Files.copy(var5.toPath(), var3.toPath(), StandardCopyOption.COPY_ATTRIBUTES);
         log(var0, "[RTP] Vorhandene RTP-System/data.yml wurde automatisch übernommen.");
      } catch (Throwable var6) {
         log(var0, "[RTP] Alte RTP-Daten konnten nicht automatisch übernommen werden: " + root(var6));
      }
   }

   private static Object allocateWithoutConstructor(Class<?> var0) throws Exception {
      Field var1 = Class.forName("sun.misc.Unsafe").getDeclaredField("theUnsafe");
      var1.setAccessible(true);
      Object var2 = var1.get(null);
      Method var3 = var2.getClass().getMethod("allocateInstance", Class.class);
      return GuiSkin490.invoke(var3, var2, new Object[]{var0});
   }

   private static void copyJavaPluginState(Object var0, Object var1) throws Exception {
      Class var2 = Class.forName("org.bukkit.plugin.java.JavaPlugin", true, var0.getClass().getClassLoader());
      if (var2.isInstance(var0) && var2.isInstance(var1)) {
         for (Class var3 = var2; var3 != null && var3 != Object.class; var3 = var3.getSuperclass()) {
            for (Field var7 : var3.getDeclaredFields()) {
               if (!Modifier.isStatic(var7.getModifiers())) {
                  try {
                     var7.setAccessible(true);
                     var7.set(var1, var7.get(var0));
                  } catch (Throwable var9) {
                  }
               }
            }
         }
      } else {
         throw new IllegalStateException("Host/Target sind keine JavaPlugin-Instanzen");
      }
   }

   private static Object construct(Class<?> var0, Object... var1) throws Exception {
      for (Constructor var5 : var0.getDeclaredConstructors()) {
         if (var5.getParameterCount() == var1.length) {
            Class[] var6 = var5.getParameterTypes();
            boolean var7 = true;

            for (int var8 = 0; var8 < var6.length; var8++) {
               if (var1[var8] != null && !wrap(var6[var8]).isInstance(var1[var8])) {
                  var7 = false;
                  break;
               }
            }

            if (var7) {
               var5.setAccessible(true);
               return var5.newInstance(var1);
            }
         }
      }

      throw new NoSuchMethodException("Kein passender Konstruktor: " + var0.getName());
   }

   private static void setField(Object var0, String var1, Object var2) throws Exception {
      Field var3 = var0.getClass().getDeclaredField(var1);
      var3.setAccessible(true);
      var3.set(var0, var2);
   }

   private static Object invoke(Object var0, String var1, Object... var2) throws Exception {
      var2 = FriendChat482.before(var0, var1, var2);
      Method var3 = findCompatibleMethod(var0.getClass(), var1, var2);
      if (var3 == null) {
         throw new NoSuchMethodException(var0.getClass().getName() + "." + var1);
      }

      var3.setAccessible(true);
      return GuiSkin490.invoke(var3, var0, var2);
   }

   private static Object invokeCompatible(Object var0, String var1, Object... var2) throws Exception {
      var2 = FriendChat482.before(var0, var1, var2);
      return invoke(var0, var1, var2);
   }

   private static Method findCompatibleMethod(Class<?> var0, String var1, Object[] var2) {
      for (Method var6 : var0.getMethods()) {
         if (var6.getName().equals(var1) && var6.getParameterCount() == var2.length && compatible(var6.getParameterTypes(), var2)) {
            return var6;
         }
      }

      for (Class var8 = var0; var8 != null; var8 = var8.getSuperclass()) {
         for (Method var7 : var8.getDeclaredMethods()) {
            if (var7.getName().equals(var1) && var7.getParameterCount() == var2.length && compatible(var7.getParameterTypes(), var2)) {
               return var7;
            }
         }
      }

      return null;
   }

   private static boolean compatible(Class<?>[] var0, Object[] var1) {
      for (int var2 = 0; var2 < var0.length; var2++) {
         if (var1[var2] == null) {
            if (var0[var2].isPrimitive()) {
               return false;
            }
         } else if (!wrap(var0[var2]).isInstance(var1[var2])) {
            return false;
         }
      }

      return true;
   }

   private static Class<?> wrap(Class<?> var0) {
      if (!var0.isPrimitive()) {
         return var0;
      } else if (var0 == boolean.class) {
         return Boolean.class;
      } else if (var0 == byte.class) {
         return Byte.class;
      } else if (var0 == short.class) {
         return Short.class;
      } else if (var0 == int.class) {
         return Integer.class;
      } else if (var0 == long.class) {
         return Long.class;
      } else if (var0 == float.class) {
         return Float.class;
      } else if (var0 == double.class) {
         return Double.class;
      } else {
         return var0 == char.class ? Character.class : var0;
      }
   }

   private static boolean configBoolean(Object var0, String var1, boolean var2) {
      try {
         Object var3 = invoke(var0, "getConfig");
         return invoke(var3, "getBoolean", var1, var2) instanceof Boolean var5 ? var5 : var2;
      } catch (Throwable var6) {
         return var2;
      }
   }

   private static void log(Object var0, String var1) {
      try {
         if (invoke(var0, "getLogger") instanceof Logger var3) {
            var3.info(var1);
         }
      } catch (Throwable var4) {
         LogBridge380.OUT.println("[TPoD-Core] " + var1);
      }
   }

   private static String root(Throwable var0) {
      Throwable var1 = var0;

      while (var1.getCause() != null) {
         var1 = var1.getCause();
      }

      return var1.getClass().getSimpleName() + ": " + var1.getMessage();
   }
}
