package de.maxzwo.tpodcore;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class GameModeCommandFix174 {
   private static Object plugin;
   private static boolean started;
   private static final List<Object> KEEP = new ArrayList<>();

   private GameModeCommandFix174() {
   }

   public static synchronized void start(Object var0) throws Exception {
      if (!started) {
         plugin = var0;
         register();
         started = true;

         try {
            Class var1 = Class.forName("de.maxzwo.tpodcore.CoreSystems168", true, var0.getClass().getClassLoader());
            Method var2 = var1.getDeclaredMethod("log", String.class);
            var2.setAccessible(true);
            GuiSkin490.invoke(var2, null, new Object[]{"[373] Gamemode/F3+F4-Auswahl: tpodcore.admin + tpodcore.all zugelassen."});
         } catch (Throwable var3) {
            LogBridge380.OUT.println("[TPoD-Core] [373] Gamemode/F3+F4-Auswahl-Fix aktiv.");
         }
      }
   }

   private static void register() throws Exception {
      ClassLoader var0 = plugin.getClass().getClassLoader();
      Class var1 = Class.forName("org.bukkit.event.player.PlayerCommandPreprocessEvent", true, var0);
      Class var2 = Class.forName("org.bukkit.event.Listener", true, var0);
      Class var3 = Class.forName("org.bukkit.plugin.EventExecutor", true, var0);
      Class var4 = Class.forName("org.bukkit.event.EventPriority", true, var0);
      Object var5 = ProxyGuard497.create(var2.getClassLoader(), new Class[]{var2}, (var0x, var1x, var2x) -> objectMethod(var0x, var1x, var2x));
      Object var6 = ProxyGuard497.create(var3.getClassLoader(), new Class[]{var3}, (var1x, var2x, var3x) -> {
         if (var2x.getName().equals("execute") && var3x != null && var3x.length >= 2 && var1.isInstance(var3x[1])) {
            try {
               handle(var3x[1]);
            } catch (Throwable var5x) {
               var5x.printStackTrace();
            }

            return null;
         } else {
            return objectMethod(var1x, var2x, var3x);
         }
      });
      KEEP.add(var5);
      KEEP.add(var6);
      Enum var7 = Enum.valueOf(var4.asSubclass(Enum.class), "HIGHEST");
      Object var8 = call(plugin, "getServer");
      Object var9 = call(var8, "getPluginManager");
      Method var10 = null;

      for (Method var14 : var9.getClass().getMethods()) {
         if (var14.getName().equals("registerEvent") && var14.getParameterCount() == 6) {
            var10 = var14;
            break;
         }
      }

      if (var10 == null) {
         throw new NoSuchMethodException("registerEvent");
      }

      GuiSkin490.invoke(var10, var9, new Object[]{var1, var5, var7, var6, plugin, false});
   }

   private static Object objectMethod(Object var0, Method var1, Object[] var2) {
      switch (var1.getName()) {
         case "toString":
            return "TPoD-Core GameMode listener proxy";
         case "hashCode":
            return System.identityHashCode(var0);
         case "equals":
            return var0 == (var2 != null && var2.length != 0 ? var2[0] : null);
         default:
            return null;
      }
   }

   private static void handle(Object var0) throws Exception {
      String var1 = String.valueOf(call(var0, "getMessage"));
      if (var1 != null && !var1.isBlank()) {
         String[] var2 = var1.trim().split("\\s+");
         if (var2.length == 2) {
            String var3 = var2[0].toLowerCase(Locale.ROOT);
            if (var3.equals("/gamemode") || var3.equals("/gm") || var3.equals("/tpod-core:gamemode") || var3.equals("/minecraft:gamemode")) {
               Object var4 = call(var0, "getPlayer");
               if (canUse(var4)) {
                  String var5 = mode(var2[1]);
                  if (var5 != null) {
                     call(var0, "setCancelled", true);
                     Class var6 = Class.forName("org.bukkit.GameMode", true, plugin.getClass().getClassLoader());
                     Enum var7 = Enum.valueOf(var6.asSubclass(Enum.class), var5);
                     call(var4, "setGameMode", var7);
                  }
               }
            }
         }
      }
   }

   private static boolean canUse(Object var0) {
      try {
         if (Boolean.TRUE.equals(call(var0, "isOp"))) {
            return true;
         } else if (has(var0, "minecraft.command.gamemode")) {
            return true;
         } else if (has(var0, "tpod.gamemode")) {
            return true;
         } else {
            return has(var0, "tpodcore.admin") ? true : has(var0, "tpodcore.all");
         }
      } catch (Throwable var2) {
         return false;
      }
   }

   private static boolean has(Object var0, String var1) throws Exception {
      return Boolean.TRUE.equals(call(var0, "hasPermission", var1));
   }

   private static String mode(String var0) {
      String var1 = var0.toLowerCase(Locale.ROOT);
      switch (var1) {
         case "0":
         case "survival":
         case "s":
            return "SURVIVAL";
         case "1":
         case "creative":
         case "c":
            return "CREATIVE";
         case "2":
         case "adventure":
         case "a":
            return "ADVENTURE";
         case "3":
         case "spectator":
         case "sp":
            return "SPECTATOR";
         default:
            return null;
      }
   }

   private static Object call(Object var0, String var1, Object... var2) throws Exception {
      var2 = FriendChat482.before(var0, var1, var2);
      Method var3 = null;

      label37:
      for (Method var7 : var0.getClass().getMethods()) {
         if (var7.getName().equals(var1) && var7.getParameterCount() == var2.length) {
            Class[] var8 = var7.getParameterTypes();

            for (int var9 = 0; var9 < var8.length; var9++) {
               if (var2[var9] != null) {
                  Class var10 = var2[var9].getClass();
                  if (!wrap(var8[var9]).isAssignableFrom(wrap(var10))) {
                     continue label37;
                  }
               }
            }

            var3 = var7;
            break;
         }
      }

      if (var3 == null) {
         throw new NoSuchMethodException(var0.getClass().getName() + "." + var1);
      }

      var3.setAccessible(true);
      return GuiSkin490.invoke(var3, var0, var2);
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
}
