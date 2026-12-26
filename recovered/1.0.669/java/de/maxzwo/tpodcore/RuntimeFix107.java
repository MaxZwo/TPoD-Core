package de.maxzwo.tpodcore;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

public final class RuntimeFix107 {
   private static Object plugin;
   private static final List<Object> KEEP = new ArrayList<>();

   private RuntimeFix107() {
   }

   public static void start(Object var0) {
      plugin = var0;

      try {
         installBug();
         log("Bug-Ausgabe aktiv.");
      } catch (Throwable var2) {
         log("Bug-Ausgabe fehlgeschlagen: " + root(var2));
      }

      log("RuntimeFix 1.0.107 aktiv.");
      RuntimeFix117.start(var0);
   }

   private static void installBug() throws Exception {
      Object var0 = call(plugin, "getCommand", "bug");
      if (var0 == null) {
         throw new IllegalStateException("Command /bug fehlt");
      }

      Class var1 = Class.forName("org.bukkit.command.CommandExecutor");
      Object var2 = SafeProxy329.newProxyInstance(var1.getClassLoader(), new Class[]{var1}, (var0x, var1x, var2x) -> {
         if (!var1x.getName().equals("onCommand")) {
            return defaultValue(var1x.getReturnType());
         }

         Object var3 = var2x != null && var2x.length > 0 ? var2x[0] : null;
         if (var3 != null) {
            send(var3, "&c&lBUG MELDEN");
            send(var3, "&7Du hast einen Bug gefunden?");
            send(var3, "   &7Erstelle dafür ein &eSupport-Ticket &7auf unserem");
            send(var3, "                     &9Discord&7.");
            send(var3, " &cSchwerwiegende Bugs bitte nicht öffentlich teilen,");
            send(var3, "              &csondern privat melden.");
            send(var3, "      &aVielen Dank für deine Hilfe! ^-^");
            send(var3, "   &9https://discord.gg/GSz9UwSCjU");
         }

         return true;
      });
      KEEP.add(var2);
      call(var0, "setExecutor", var2);
   }

   private static void send(Object var0, String var1) {
      try {
         call(var0, "sendMessage", color(var1));
      } catch (Throwable var3) {
      }
   }

   private static String color(String var0) {
      return var0.replace('&', '§');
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
         Object var1 = call(plugin, "getLogger");
         call(var1, "info", "[Fix107] " + var0);
      } catch (Throwable var2) {
      }
   }
}
