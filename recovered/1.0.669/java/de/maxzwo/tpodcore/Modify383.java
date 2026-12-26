package de.maxzwo.tpodcore;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class Modify383 {
   private static final Map<UUID, Modify383.Session> SESSIONS = new ConcurrentHashMap<>();
   private static Object plugin;

   private Modify383() {
   }

   public static void install(Object var0) {
      plugin = var0;

      try {
         Object var1 = call(var0, "getCommand", new Class[]{String.class}, "modify");
         if (var1 == null) {
            return;
         }

         Class var2 = Class.forName("org.bukkit.command.CommandExecutor");
         Object var3 = ProxyGuard497.create(var2.getClassLoader(), new Class[]{var2}, (var0x, var1x, var2x) -> {
            if ("onCommand".equals(var1x.getName()) && var2x != null && var2x.length >= 1) {
               Object var3x = var2x[0];
               if (!isPlayer(var3x)) {
                  sendMessage(var3x, "§cDieser Befehl kann nur von Spielern verwendet werden!");
                  return true;
               } else {
                  return handle(var3x);
               }
            } else {
               return defaultValue(var1x.getReturnType());
            }
         });
         Method var4 = findMethod(var1.getClass(), "setExecutor", 1);
         if (var4 != null) {
            GuiSkin490.invoke(var4, var1, new Object[]{var3});
         }
      } catch (Throwable var5) {
         logWarning("/modify konnte nicht registriert werden: " + var5.getClass().getSimpleName() + ": " + var5.getMessage());
      }
   }

   private static boolean handle(Object var0) {
      try {
         String var1 = Stream532.modifyRank(var0);
         if (var1 == null) {
            var1 = "";
         }

         var1 = var1.toLowerCase(Locale.ROOT);
         if (!var1.equals("admin") && !var1.equals("op") && !var1.equals("op")) {
            sendMessage(var0, "§cDazu hast du keine Berechtigung!");
            return true;
         }

         UUID var2 = (UUID)call(var0, "getUniqueId", new Class[0]);
         Modify383.Session var3 = SESSIONS.get(var2);
         if (var3 != null && var3.player() == var0) {
            SESSIONS.remove(var2);
            removeAttachment(var0, var3.attachment());
            recalculate(var0);
            actionbar(var0, "&aModify &8» &c&oDeaktiviert");
            return true;
         }

         if (var3 != null) {
            SESSIONS.remove(var2);
         }

         Object var4 = createAttachment(var0);
         if (var4 == null) {
            sendMessage(var0, "§cModify konnte nicht aktiviert werden!");
            return true;
         }

         setPermission(var4, "worldguard.region.bypass.*", true);
         setPermission(var4, "worldguard.region.bypass", true);

         for (String var6 : loadedWorldNames()) {
            setPermission(var4, "worldguard.region.bypass." + var6, true);
            setPermission(var4, "worldguard.region.bypass." + var6.toLowerCase(Locale.ROOT), true);
         }

         SESSIONS.put(var2, new Modify383.Session(var0, var4));
         recalculate(var0);
         actionbar(var0, "&aModify &8» &a&oAktiviert");
         return true;
      } catch (Throwable var7) {
         sendMessage(var0, "§cModify konnte nicht umgeschaltet werden!");
         logWarning("/modify Fehler: " + var7.getClass().getSimpleName() + ": " + var7.getMessage());
         return true;
      }
   }

   private static Object createAttachment(Object var0) throws Exception {
      for (Method var4 : var0.getClass().getMethods()) {
         if (var4.getName().equals("addAttachment") && var4.getParameterCount() == 1) {
            Class var5 = var4.getParameterTypes()[0];
            if (plugin != null && var5.isInstance(plugin)) {
               return GuiSkin490.invoke(var4, var0, new Object[]{plugin});
            }
         }
      }

      return null;
   }

   private static void removeAttachment(Object var0, Object var1) {
      if (var1 != null) {
         try {
            for (Method var5 : var0.getClass().getMethods()) {
               if (var5.getName().equals("removeAttachment") && var5.getParameterCount() == 1 && var5.getParameterTypes()[0].isInstance(var1)) {
                  GuiSkin490.invoke(var5, var0, new Object[]{var1});
                  return;
               }
            }
         } catch (Throwable var6) {
            logWarning("Modify-Permission-Attachment konnte nicht entfernt werden: " + var6.getClass().getSimpleName());
         }
      }
   }

   private static void setPermission(Object var0, String var1, boolean var2) {
      try {
         Method var3 = var0.getClass().getMethod("setPermission", String.class, boolean.class);
         GuiSkin490.invoke(var3, var0, new Object[]{var1, var2});
      } catch (Throwable var4) {
         logWarning("Modify-Permission konnte nicht gesetzt werden: " + var1);
      }
   }

   private static List<String> loadedWorldNames() {
      try {
         Class var0 = Class.forName("org.bukkit.Bukkit");
         Object var1 = GuiSkin490.invoke(var0.getMethod("getWorlds"), null, new Object[0]);
         ArrayList var2 = new ArrayList();
         if (var1 instanceof Iterable) {
            for (Object var5 : (Iterable)var1) {
               Object var6 = call(var5, "getName", new Class[0]);
               if (var6 != null) {
                  var2.add(String.valueOf(var6));
               }
            }
         }

         return var2;
      } catch (Throwable var7) {
         return Collections.emptyList();
      }
   }

   private static void recalculate(Object var0) {
      try {
         Method var1 = findMethod(var0.getClass(), "recalculatePermissions", 0);
         if (var1 != null) {
            GuiSkin490.invoke(var1, var0, new Object[0]);
         }
      } catch (Throwable var2) {
      }

      ModifyImmediate458.refresh(var0);
   }

   private static void actionbar(Object var0, String var1) {
      Stream532.modifyTitle(var0, var1);
   }

   private static boolean isPlayer(Object var0) {
      try {
         Class var1 = Class.forName("org.bukkit.entity.Player");
         return var1.isInstance(var0);
      } catch (Throwable var2) {
         return false;
      }
   }

   private static void sendMessage(Object var0, String var1) {
      try {
         Method var2 = var0.getClass().getMethod("sendMessage", String.class);
         GuiSkin490.invoke(var2, var0, new Object[]{var1});
      } catch (Throwable var3) {
      }
   }

   private static String color(String var0) {
      return var0.replace('&', '§');
   }

   private static Object call(Object var0, String var1, Class<?>[] var2, Object... var3) throws Exception {
      Method var4 = var0.getClass().getMethod(var1, var2);
      return GuiSkin490.invoke(var4, var0, var3);
   }

   private static Method findMethod(Class<?> var0, String var1, int var2) {
      for (Method var6 : var0.getMethods()) {
         if (var6.getName().equals(var1) && var6.getParameterCount() == var2) {
            return var6;
         }
      }

      return null;
   }

   private static Object defaultValue(Class<?> var0) {
      if (var0 == void.class) {
         return null;
      } else if (var0 == boolean.class) {
         return false;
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
      } else if (var0 == double.class) {
         return 0.0;
      } else {
         return var0 == char.class ? '\u0000' : null;
      }
   }

   private static void logWarning(String var0) {
      try {
         Object var1 = call(plugin, "getLogger", new Class[0]);
         Method var2 = var1.getClass().getMethod("warning", String.class);
         GuiSkin490.invoke(var2, var1, new Object[]{var0});
      } catch (Throwable var3) {
      }
   }

   private record Session(Object player, Object attachment) {
   }
}
