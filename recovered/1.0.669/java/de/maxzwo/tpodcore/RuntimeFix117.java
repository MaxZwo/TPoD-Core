package de.maxzwo.tpodcore;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class RuntimeFix117 {
   private static Object plugin;
   private static final List<Object> KEEP = new ArrayList<>();

   private RuntimeFix117() {
   }

   public static void start(Object var0) {
      plugin = var0;

      try {
         install("bug", "commands.bug");
      } catch (Throwable var3) {
         log("Bug-Config Fehler: " + root(var3));
      }

      try {
         install("discord", "commands.discord");
      } catch (Throwable var2) {
         log("Discord-Config Fehler: " + root(var2));
      }

      log("RuntimeFix 1.0.117 aktiv.");
   }

   private static void install(String var0, String var1) throws Exception {
      Object var2 = call(plugin, "getCommand", var0);
      if (var2 != null) {
         List var3 = stringList(var1 + ".aliases");
         if (!var3.isEmpty()) {
            try {
               call(var2, "setAliases", var3);
            } catch (Throwable var6) {
            }
         }

         Class var4 = Class.forName("org.bukkit.command.CommandExecutor");
         Object var5 = SafeProxy329.newProxyInstance(var4.getClassLoader(), new Class[]{var4}, (var1x, var2x, var3x) -> {
            if (!"onCommand".equals(var2x.getName())) {
               return defaultValue(var2x.getReturnType());
            }

            Object var4x = var3x != null && var3x.length > 0 ? var3x[0] : null;
            String var5x = str(var1 + ".permission", "").trim();
            if (!var5x.isEmpty() && var4x != null && !boolCall(var4x, "hasPermission", var5x)) {
               send(var4x, str("commands.no-permission", "&cDazu hast du keine Berechtigung."));
               return Boolean.TRUE;
            }

            for (String var7 : stringList(var1 + ".lines")) {
               send(var4x, var7);
            }

            return Boolean.TRUE;
         });
         KEEP.add(var5);
         call(var2, "setExecutor", var5);
      }
   }

   private static List<String> stringList(String var0) {
      try {
         Object var1 = call(plugin, "getConfig");
         Object var2 = call(var1, "getStringList", var0);
         if (var2 instanceof List) {
            return (List<String>)var2;
         }
      } catch (Throwable var3) {
      }

      return Collections.emptyList();
   }

   private static String str(String var0, String var1) {
      try {
         Object var2 = call(plugin, "getConfig");
         Object var3 = call(var2, "getString", var0, var1);
         return var3 == null ? var1 : String.valueOf(var3);
      } catch (Throwable var4) {
         return var1;
      }
   }

   private static boolean boolCall(Object var0, String var1, Object var2) {
      try {
         Object var3 = call(var0, var1, var2);
         return var3 instanceof Boolean && (Boolean)var3;
      } catch (Throwable var4) {
         return false;
      }
   }

   private static void send(Object var0, String var1) {
      if (var0 != null) {
         try {
            call(var0, "sendMessage", color(var1));
         } catch (Throwable var3) {
         }
      }
   }

   private static String color(String var0) {
      return var0 == null ? "" : var0.replace('&', '§');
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
      } catch (InvocationTargetException var6) {
         Throwable var5 = var6.getCause();
         if (var5 instanceof Exception) {
            throw (Exception)var5;
         } else {
            throw var6;
         }
      }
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

   private static Object defaultValue(Class<?> var0) {
      if (var0 == void.class || !var0.isPrimitive()) {
         return null;
      } else if (var0 == boolean.class) {
         return false;
      } else {
         return var0 == char.class ? '\u0000' : 0;
      }
   }

   private static String root(Throwable var0) {
      while (var0.getCause() != null) {
         var0 = var0.getCause();
      }

      return var0.getClass().getSimpleName() + ": " + var0.getMessage();
   }

   private static void log(String var0) {
      try {
         Object var1 = call(plugin, "getLogger");
         call(var1, "info", "[Fix117] " + var0);
      } catch (Throwable var2) {
      }
   }
}
