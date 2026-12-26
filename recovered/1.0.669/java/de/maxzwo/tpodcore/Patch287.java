package de.maxzwo.tpodcore;

import java.io.File;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class Patch287 {
   private static Object plugin;
   private static final long PAY_COOLDOWN_MS = 5000L;
   private static final Map<UUID, Long> PAY_COOLDOWNS = new ConcurrentHashMap<>();

   private Patch287() {
   }

   public static void start(Object var0) {
      plugin = var0;

      try {
         updateMessagesFile();
         log("[287] /pay Minimum-Text + 5s Cooldown aktiv; Plotwelt-Grosskopf-Fix geladen.");
      } catch (Throwable var2) {
         log("[287] messages.yml Update fehlgeschlagen: " + root(var2));
      }
   }

   public static boolean blockPayIfCoolingDown(Object var0) {
      try {
         UUID var1 = (UUID)call(var0, "getUniqueId");
         long var2 = System.currentTimeMillis();
         Long var4 = PAY_COOLDOWNS.get(var1);
         if (var4 == null) {
            return false;
         } else {
            long var5 = 5000L - (var2 - var4);
            if (var5 <= 0L) {
               PAY_COOLDOWNS.remove(var1, var4);
               return false;
            } else {
               long var7 = Math.max(1L, (var5 + 999L) / 1000L);
               String var9 = var7 == 1L ? "Sekunde" : "Sekunden";
               String var10 = "&cDu musst noch &7&o" + var7 + " " + var9 + " &cwarten, bevor du erneut einem Spieler Münzen überweisen kannst!";
               call(var0, "sendMessage", color(var10));
               return true;
            }
         }
      } catch (Throwable var11) {
         return false;
      }
   }

   public static void markPaySuccess(Object var0) {
      try {
         UUID var1 = (UUID)call(var0, "getUniqueId");
         PAY_COOLDOWNS.put(var1, System.currentTimeMillis());
         CooldownNotifier314.schedule(plugin, var0, "/pay", 5L);
      } catch (Throwable var2) {
      }
   }

   private static void updateMessagesFile() throws Exception {
      File var0 = (File)call(plugin, "getDataFolder");
      File var1 = new File(var0, "messages.yml");
      if (var1.exists()) {
         Class var2 = Class.forName("org.bukkit.configuration.file.YamlConfiguration");
         Object var3 = GuiSkin490.invoke(var2.getMethod("loadConfiguration", File.class), null, new Object[]{var1});
         Method var4 = findCompatible(var3.getClass(), "set", new Object[]{"pay-minimum", "x"});
         var4.setAccessible(true);
         GuiSkin490.invoke(var4, var3, new Object[]{"pay-minimum", "&cEs müssen mindestes &e5 Münzen &csein!"});
         Method var5 = findCompatible(var3.getClass(), "save", new Object[]{var1});
         var5.setAccessible(true);
         GuiSkin490.invoke(var5, var3, new Object[]{var1});

         try {
            call(plugin, "reloadMessagesForModule");
         } catch (Throwable var7) {
         }
      }
   }

   private static String color(String var0) {
      return var0 == null ? "" : var0.replace('&', '§');
   }

   private static Object call(Object var0, String var1, Object... var2) throws Exception {
      var2 = FriendChat482.before(var0, var1, var2);
      Method var3 = findCompatible(var0.getClass(), var1, var2);
      var3.setAccessible(true);

      try {
         return GuiSkin490.invoke(var3, var0, var2);
      } catch (InvocationTargetException var7) {
         Throwable var5 = var7.getCause();
         if (var5 instanceof Exception var9) {
            throw var9;
         } else if (var5 instanceof Error var6) {
            throw var6;
         } else {
            throw var7;
         }
      }
   }

   private static Method findCompatible(Class<?> var0, String var1, Object[] var2) throws Exception {
      for (Class var3 = var0; var3 != null; var3 = var3.getSuperclass()) {
         for (Method var7 : var3.getDeclaredMethods()) {
            if (var7.getName().equals(var1) && var7.getParameterCount() == var2.length) {
               Class[] var8 = var7.getParameterTypes();
               boolean var9 = true;

               for (int var10 = 0; var10 < var8.length; var10++) {
                  if (var2[var10] != null) {
                     Class var11 = var8[var10].isPrimitive() ? wrap(var8[var10]) : var8[var10];
                     if (!var11.isAssignableFrom(var2[var10].getClass())) {
                        var9 = false;
                        break;
                     }
                  }
               }

               if (var9) {
                  return var7;
               }
            }
         }
      }

      for (Method var15 : var0.getMethods()) {
         if (var15.getName().equals(var1) && var15.getParameterCount() == var2.length) {
            Class[] var16 = var15.getParameterTypes();
            boolean var17 = true;

            for (int var18 = 0; var18 < var16.length; var18++) {
               if (var2[var18] != null) {
                  Class var19 = var16[var18].isPrimitive() ? wrap(var16[var18]) : var16[var18];
                  if (!var19.isAssignableFrom(var2[var18].getClass())) {
                     var17 = false;
                     break;
                  }
               }
            }

            if (var17) {
               return var15;
            }
         }
      }

      throw new NoSuchMethodException(var0.getName() + "." + var1);
   }

   private static Class<?> wrap(Class<?> var0) {
      if (var0 == boolean.class) {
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

   private static void log(String var0) {
      try {
         Object var1 = call(plugin, "getLogger");
         call(var1, "info", var0);
      } catch (Throwable var2) {
         LogBridge380.OUT.println("[TPoD-Core] " + var0);
      }
   }

   private static String root(Throwable var0) {
      Throwable var1 = var0;

      while (var1 instanceof InvocationTargetException && var1.getCause() != null) {
         var1 = var1.getCause();
      }

      while (var1.getCause() != null && var1.getCause() != var1) {
         var1 = var1.getCause();
      }

      return var1.getClass().getSimpleName() + ": " + var1.getMessage();
   }
}
