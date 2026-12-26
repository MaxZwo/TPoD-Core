package de.maxzwo.tpodcore;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map.Entry;

public final class AutoPatch265Legacy {
   private AutoPatch265Legacy() {
   }

   public static void start(Object var0) {
      try {
         fixConfig(var0);
      } catch (Throwable var3) {
         log(var0, "[265] Config-Patch Fehler: " + root(var3));
      }

      try {
         registerInventoryOpen(var0);
      } catch (Throwable var2) {
         log(var0, "[265] GUI-Tooltip Patch Fehler: " + root(var2));
      }

      info(var0, "[265] AutoMessage + globale Glas-Tooltips + Banner-GUI + ChatColor-HeadValues aktiv.");
   }

   private static void fixConfig(Object var0) throws Exception {
      Object var1 = call(var0, "getConfig");
      String var2 = "befehle-regeln.automessages.messages";
      ArrayList var3 = new ArrayList((List)call(var1, "getStringList", var2));
      String var4 = "&e❐   &8| &fDu möchtest deine &eGrundstücke vereinen&f? &8» &e/plot merge";
      if (!var3.contains(var4)) {
         var3.add(var4);
      }

      call(var1, "set", var2, var3);
      LinkedHashMap var5 = new LinkedHashMap();
      var5.put(
         "black",
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNzYyNzU5NjdmZWJlNTQ5YmFhOWE0MzZlMDMyNDVhNjA3MTAyZTk3YWI5MDdmNzUyMzZhOTZlNTc0MThlNjJmNCJ9fX0="
      );
      var5.put(
         "dark_blue",
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMzUyYjVkZTljNmUyYjVmYTIwYzAyYzBlODlhMTc3MmFhMDQwYzIyZjkwNzVhNzQwMzAwYzY5MDE1MDA1ODkzYSJ9fX0="
      );
      var5.put(
         "dark_green",
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzdlNzAyMDgyYWZiODAxNmRlMmUxOTAxNDM2MDVhMDhiZTA1YzRlNjZiNmExOTgzOTA1YWI4MTkwMWRlZDQ0NjYifX19"
      );
      var5.put(
         "dark_aqua",
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZmY2ZDA5ODExMjY4MGU2MzQ4Y2Y1NTBlNjQ0MTExZmY3NDk0MTkyMTc0MWY1MmY4ZjI2Mzc2ZWU0NzIyYjI4YSJ9fX0="
      );
      var5.put(
         "dark_red",
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvM2E4MTA3Yzk0YTA5YjE3YzAyMDZiNmYxNWIxYjY1ZTAxMzZmMzY2ZDJhYmE2NTkwODJmMWQ1Zjk0ZTIwMTkwNiJ9fX0="
      );
      var5.put(
         "dark_purple",
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOGVjZDYyNDAxN2FjYTFiM2FhYmE5ZmY3ODMxOGM2ODQ3YjFiYTJhYTJjNGY0ZDc0NmNhYzM0MGFhMTM4OTg3NSJ9fX0="
      );
      var5.put(
         "gold",
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZjJmM2FmOGJhYjIxZDlhZDk2ODkwMGE0NTZlZmVmNzY5MzdmMjVmM2NhZTIwODRjZWIyODk4OWQ1OGJmMWY2MSJ9fX0="
      );
      var5.put(
         "gray",
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNGJmZjVhYWQ3YWFhYjE0YjBlNmJjN2YyMWY1YTcyOWY1ZTEwNTllMWEwNTgyOGI1ZjdhZjIxZTI5MDY5YTJjMyJ9fX0="
      );
      var5.put(
         "dark_gray",
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvM2U0YzEyMzJjNzg5NjEzMDMyNmJjZjQ5MjY4YzE3OTRkNGI4YzVhMzBmMWIwYTFlY2U1MzY2NGU4Y2Y5YzA3MCJ9fX0="
      );
      var5.put(
         "blue",
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNTY4YTVhNDgzZmRjMTgzYmQwMTAyN2NlNDEyMzY1YTM5YjM2ZWM4NjE5MDljNmYxNDdmMjk0YWM5YzM3YmRlYSJ9fX0="
      );
      var5.put(
         "green",
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNzIzMTIzZjBjMDc1ZmRmMzNhNDZhNWU1MzQ1ZDA1MzQ3NTEwZTI3MmRhMzM1MzYyNTJkYzUzNmU5MjczMzRmMCJ9fX0="
      );
      var5.put(
         "aqua",
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNWI4YjNkOGVjZTljYzYyMmFhY2NhZjNmZTA3Yjg5NTkxMzNjNmZlNWI1YmVkNGExOTJkYTQ5ZGU2MGI5ZjBkNyJ9fX0="
      );
      var5.put(
         "red",
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYTMxZmMyNGE2YmQyZTk1YTBlMmVmNzM1OGQyOTNlMTdmNmQyNWUxYTFlY2UyYzlkYmVlZjU4NjNjOTY5MDMyYiJ9fX0="
      );
      var5.put(
         "light_purple",
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOWFhZGQ2YjBjYjJmMjQ0Yzg1ZDYxZmQzMzY4YzFiOWQ3YmI2ZWYyZjM4YjBjNWQxOWYxY2I4ZDZkMWQ1NWM0NyJ9fX0="
      );
      var5.put(
         "yellow",
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNWU5YzYxMTk2M2YzNzIxZTY1M2QxODc0OTQ0Yzg2MTE1MGYzODNjNzZjOWU5MjQwY2ZkMDI4ZmVlNTA0N2QzNCJ9fX0="
      );
      var5.put(
         "white",
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZjJmZTA0NzkwMzRkZjJhODYyMTZlZDYwNjUwNzNkNzU3MzhhNTRjZmQwZTQ5NDAyOTUyYTE5MjA3NTZhYTBhYiJ9fX0="
      );

      for (Entry var7 : var5.entrySet()) {
         String var8 = "befehle-regeln.chatcolors.items." + (String)var7.getKey();
         call(var1, "set", var8 + ".head-value", var7.getValue());
         call(var1, "set", var8 + ".texture-url", null);
      }

      call(var0, "saveConfig");
   }

   private static void registerInventoryOpen(Object var0) throws Exception {
      ClassLoader var1 = var0.getClass().getClassLoader();
      Class var2 = Class.forName("org.bukkit.event.Listener", true, var1);
      Object var3 = SafeProxy329.newProxyInstance(var1, new Class[]{var2}, (var0x, var1x, var2x) -> null);
      Class var4 = Class.forName("org.bukkit.plugin.EventExecutor", true, var1);
      Object var5 = SafeProxy329.newProxyInstance(var1, new Class[]{var4}, (var0x, var1x, var2x) -> {
         if (var1x.getName().equals("execute") && var2x != null && var2x.length == 2) {
            try {
               handleInventoryOpen(var2x[1]);
            } catch (Throwable var4x) {
            }
         }

         return null;
      });
      Class var6 = Class.forName("org.bukkit.event.inventory.InventoryOpenEvent", true, var1);
      Class var7 = Class.forName("org.bukkit.event.EventPriority", true, var1);
      Enum var8 = Enum.valueOf(var7, "NORMAL");
      Class var9 = Class.forName("org.bukkit.plugin.Plugin", true, var1);
      Object var10 = callStatic(Class.forName("org.bukkit.Bukkit", true, var1), "getPluginManager");
      Method var11 = var10.getClass().getMethod("registerEvent", Class.class, var2, var7, var4, var9, boolean.class);
      GuiSkin490.invoke(var11, var10, new Object[]{var6, var3, var8, var5, var0, false});
   }

   private static void handleInventoryOpen(Object var0) throws Exception {
      Object var1 = call(var0, "getView");
      String var2 = String.valueOf(call(var1, "getTitle"));
      Object var3 = call(var0, "getInventory");
      int var4 = ((Number)call(var3, "getSize")).intValue();

      for (int var5 = 0; var5 < var4; var5++) {
         Object var6 = call(var3, "getItem", var5);
         if (var6 != null) {
            String var7 = String.valueOf(call(var6, "getType"));
            if (var2.toLowerCase(Locale.ROOT).contains("banner sichern") && (var5 == 1 || var5 == 3) && var7.equals("GRAY_STAINED_GLASS_PANE")) {
               call(var3, "setItem", var5, null);
            } else if (var7.endsWith("STAINED_GLASS_PANE")) {
               hideTooltip(var6);
            }
         }
      }
   }

   private static void hideTooltip(Object var0) {
      try {
         Object var1 = call(var0, "getItemMeta");
         if (var1 == null) {
            return;
         }

         Method var2 = findMethod(var1.getClass(), "setHideTooltip", boolean.class);
         if (var2 != null) {
            GuiSkin490.invoke(var2, var1, new Object[]{true});
            call(var0, "setItemMeta", var1);
         }
      } catch (Throwable var3) {
      }
   }

   private static Method findMethod(Class<?> var0, String var1, Class<?>... var2) {
      try {
         return var0.getMethod(var1, var2);
      } catch (Throwable var9) {
         for (Class var6 : var0.getInterfaces()) {
            try {
               return var6.getMethod(var1, var2);
            } catch (Throwable var8) {
            }
         }

         Class var10 = var0.getSuperclass();
         return var10 == null ? null : findMethod(var10, var1, var2);
      }
   }

   private static Object call(Object var0, String var1, Object... var2) throws Exception {
      var2 = FriendChat482.before(var0, var1, var2);
      Method var3 = findCompatible(var0.getClass(), var1, var2);
      if (var3 == null) {
         throw new NoSuchMethodException(var1);
      } else {
         return GuiSkin490.invoke(var3, var0, var2);
      }
   }

   private static Object callStatic(Class<?> var0, String var1, Object... var2) throws Exception {
      Method var3 = findCompatible(var0, var1, var2);
      if (var3 == null) {
         throw new NoSuchMethodException(var1);
      } else {
         return GuiSkin490.invoke(var3, null, var2);
      }
   }

   private static Method findCompatible(Class<?> var0, String var1, Object[] var2) {
      for (Method var6 : var0.getMethods()) {
         if (var6.getName().equals(var1) && var6.getParameterCount() == var2.length && compatible(var6.getParameterTypes(), var2)) {
            return var6;
         }
      }

      for (Class var12 : var0.getInterfaces()) {
         Method var7 = findCompatible(var12, var1, var2);
         if (var7 != null) {
            return var7;
         }
      }

      Class var9 = var0.getSuperclass();
      return var9 == null ? null : findCompatible(var9, var1, var2);
   }

   private static boolean compatible(Class<?>[] var0, Object[] var1) {
      for (int var2 = 0; var2 < var0.length; var2++) {
         if (var1[var2] == null) {
            if (var0[var2].isPrimitive()) {
               return false;
            }
         } else {
            Class var3 = var0[var2];
            if (var3.isPrimitive()) {
               var3 = wrap(var3);
            }

            if (!var3.isAssignableFrom(var1[var2].getClass())) {
               return false;
            }
         }
      }

      return true;
   }

   private static Class<?> wrap(Class<?> var0) {
      if (var0 == int.class) {
         return Integer.class;
      } else if (var0 == long.class) {
         return Long.class;
      } else if (var0 == boolean.class) {
         return Boolean.class;
      } else if (var0 == double.class) {
         return Double.class;
      } else if (var0 == float.class) {
         return Float.class;
      } else if (var0 == short.class) {
         return Short.class;
      } else if (var0 == byte.class) {
         return Byte.class;
      } else {
         return var0 == char.class ? Character.class : var0;
      }
   }

   private static void info(Object var0, String var1) {
      try {
         Object var2 = call(var0, "getLogger");
         call(var2, "info", var1);
      } catch (Throwable var3) {
      }
   }

   private static void log(Object var0, String var1) {
      try {
         Object var2 = call(var0, "getLogger");
         call(var2, "warning", var1);
      } catch (Throwable var3) {
      }
   }

   private static String root(Throwable var0) {
      while (var0.getCause() != null) {
         var0 = var0.getCause();
      }

      return var0.getClass().getSimpleName() + ": " + var0.getMessage();
   }
}
