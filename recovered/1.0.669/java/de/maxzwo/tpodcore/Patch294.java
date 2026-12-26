package de.maxzwo.tpodcore;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.plugin.java.JavaPlugin;

public final class Patch294 implements Listener {
   private static Object plugin;

   private Patch294() {
   }

   public static void start(Object var0) {
      plugin = var0;

      try {
         Patch286.start(var0);
      } catch (Throwable var3) {
      }

      try {
         if (var0 instanceof JavaPlugin var1) {
            var1.getServer().getPluginManager().registerEvents(new Patch294(), var1);
         }

         log("[294] Chat-Rangfix + Plotwelt-Grosskoepfe unten + Sign-System-Fixes aktiv.");
      } catch (Throwable var2) {
         log("[294] Startfehler: " + root(var2));
      }
   }

   public static String simpleColoredName(Object var0) {
      try {
         for (StackTraceElement var4 : Thread.currentThread().getStackTrace()) {
            String var5 = var4.getClassName();
            if (var5.endsWith("ChatPatch") || var5.endsWith("ChatSystem169")) {
               return Patch269.displayName(var0);
            }
         }
      } catch (Throwable var8) {
      }

      try {
         return Patch286.simpleColoredName(var0);
      } catch (Throwable var7) {
         try {
            return String.valueOf(call(var0, "getName"));
         } catch (Throwable var6) {
            return "Spieler";
         }
      }
   }

   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = false)
   public void onOpen(InventoryOpenEvent var1) {
      try {
         Object var2 = call(var1, "getView");
         String var3 = String.valueOf(call(var2, "getTitle"));
         String var4 = var3.replace('§', '&');
         if (!var4.contains("Wähle eine Plotwelt") && !var4.contains("W?hle eine Plotwelt")) {
            return;
         }

         Object var5 = call(var2, "getTopInventory");
         Class var6 = Class.forName("de.maxzwo.tpodcore.PlotweltMenu208", true, plugin.getClass().getClassLoader());
         Method var7 = null;

         for (Method var11 : var6.getDeclaredMethods()) {
            if (var11.getName().equals("textured") && var11.getParameterCount() == 4) {
               var7 = var11;
               break;
            }
         }

         if (var7 == null) {
            return;
         }

         var7.setAccessible(true);

         for (int var22 : new int[]{29, 30, 31, 32}) {
            Object var12 = call(var5, "getItem", var22);
            if (var12 != null) {
               Object var13 = call(var12, "getItemMeta");
               if (var13 != null) {
                  String var14 = String.valueOf(call(var13, "getDisplayName"));
                  Object var15 = call(var13, "getLore");
                  List var16 = var15 instanceof List ? (List)var15 : Collections.emptyList();
                  Object var17 = GuiSkin490.invoke(
                     var7,
                     null,
                     new Object[]{
                        "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOWY2YmIzYWQ4ZGFmMGMxNDk5YjVlNDZkY2Y0MTc2YzgzNDU0MzU1M2ExYTgxODAwOWU3Njc1ZTg5NjI5NWUxYSJ9fX0=",
                        var14,
                        var16,
                        false
                     }
                  );
                  call(var5, "setItem", var22, var17);
               }
            }
         }
      } catch (Throwable var18) {
         log("[294] Plotwelt-Kopffix: " + root(var18));
      }
   }

   private static Object call(Object var0, String var1, Object... var2) throws Exception {
      var2 = FriendChat482.before(var0, var1, var2);
      Method var3 = findCompatible(var0.getClass(), var1, var2);
      var3.setAccessible(true);
      return GuiSkin490.invoke(var3, var0, var2);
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
                     if (!var11.isInstance(var2[var10])) {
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

      throw new NoSuchMethodException(var1);
   }

   private static Class<?> wrap(Class<?> var0) {
      if (var0 == int.class) {
         return Integer.class;
      } else if (var0 == boolean.class) {
         return Boolean.class;
      } else if (var0 == long.class) {
         return Long.class;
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

   private static void log(String var0) {
      try {
         call(call(plugin, "getLogger"), "info", var0);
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
