package de.maxzwo.tpodcore;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

public final class CoreCommandRestore167 {
   private static final List<Object> KEEP = new ArrayList<>();

   private CoreCommandRestore167() {
   }

   public static void start(Object var0) {
      try {
         Object var1 = field(var0, "befehleRegeln");
         if (var1 != null) {
            for (String var3 : List.of("regeln", "onlineshop", "tpa", "tpahere", "tpaccept", "tpdeny", "msg", "reply", "afk", "afkadmin")) {
               bindExisting(var0, var3, var1);
            }
         }

         bindDiscord(var0);
         log(var0, "Core-Befehle nach Runtime-Fixes wiederhergestellt: /tpa, /discord, /regeln.");
      } catch (Throwable var4) {
         log(var0, "Core-Befehl-Wiederherstellung fehlgeschlagen: " + root(var4));
      }
   }

   private static void bindExisting(Object var0, String var1, Object var2) throws Exception {
      Object var3 = call(var0, "getCommand", var1);
      if (var3 != null) {
         call(var3, "setExecutor", var2);

         try {
            call(var3, "setTabCompleter", var2);
         } catch (Throwable var5) {
         }
      }
   }

   private static void bindDiscord(Object var0) throws Exception {
      Object var1 = call(var0, "getCommand", "discord");
      if (var1 != null) {
         ClassLoader var2 = var0.getClass().getClassLoader();
         Class var3 = Class.forName("org.bukkit.command.CommandExecutor", false, var2);
         Object var4 = SafeProxy329.newProxyInstance(var3.getClassLoader(), new Class[]{var3}, (var1x, var2x, var3x) -> {
            if ("onCommand".equals(var2x.getName()) && var3x != null && var3x.length == 4) {
               Object var4x = var3x[0];
               List var5 = stringList(var0, "commands.discord.lines");
               if (var5.isEmpty()) {
                  var5 = List.of("&8► &9Discord &8» &9https://discord.gg/GSz9UwSCjU");
               }

               for (String var7 : var5) {
                  send(var4x, color(var7));
               }

               return true;
            } else {
               return defaultValue(var2x.getReturnType());
            }
         });
         call(var1, "setExecutor", var4);
         KEEP.add(var4);
      }
   }

   private static List<String> stringList(Object var0, String var1) {
      try {
         Object var2 = call(var0, "getConfig");
         if (call(var2, "getStringList", var1) instanceof List var4) {
            ArrayList var5 = new ArrayList();

            for (Object var7 : var4) {
               var5.add(String.valueOf(var7));
            }

            return var5;
         }
      } catch (Throwable var8) {
      }

      return new ArrayList<>();
   }

   private static void send(Object var0, String var1) {
      try {
         call(var0, "sendMessage", var1);
      } catch (Throwable var3) {
      }
   }

   private static String color(String var0) {
      return var0 == null ? "" : var0.replace('&', '§');
   }

   private static Object field(Object var0, String var1) throws Exception {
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

   private static Object call(Object var0, String var1, Object... var2) throws Exception {
      var2 = FriendChat482.before(var0, var1, var2);
      if (var0 == null) {
         return null;
      }

      Method var3 = null;

      label41:
      for (Method var7 : var0.getClass().getMethods()) {
         if (var7.getName().equals(var1) && var7.getParameterCount() == var2.length) {
            Class[] var8 = var7.getParameterTypes();

            for (int var9 = 0; var9 < var8.length; var9++) {
               if (var2[var9] != null) {
                  Class var10 = wrap(var8[var9]);
                  if (!var10.isAssignableFrom(var2[var9].getClass())) {
                     continue label41;
                  }
               }
            }

            var3 = var7;
            break;
         }
      }

      if (var3 == null) {
         throw new NoSuchMethodException(var0.getClass().getName() + "." + var1 + "/" + var2.length);
      }

      var3.setAccessible(true);
      return GuiSkin490.invoke(var3, var0, var2);
   }

   private static Class<?> wrap(Class<?> var0) {
      if (!var0.isPrimitive()) {
         return var0;
      } else if (var0 == boolean.class) {
         return Boolean.class;
      } else if (var0 == int.class) {
         return Integer.class;
      } else if (var0 == long.class) {
         return Long.class;
      } else if (var0 == float.class) {
         return Float.class;
      } else if (var0 == double.class) {
         return Double.class;
      } else if (var0 == short.class) {
         return Short.class;
      } else if (var0 == byte.class) {
         return Byte.class;
      } else {
         return var0 == char.class ? Character.class : var0;
      }
   }

   private static Object defaultValue(Class<?> var0) {
      if (var0 == void.class) {
         return null;
      } else if (!var0.isPrimitive()) {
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

   private static void log(Object var0, String var1) {
      try {
         Object var2 = call(var0, "getLogger");
         call(var2, "info", "[Fix167] " + var1);
      } catch (Throwable var3) {
         LogBridge380.OUT.println("[TPoD-Core] [Fix167] " + var1);
      }
   }

   private static String root(Throwable var0) {
      while (var0.getCause() != null) {
         var0 = var0.getCause();
      }

      return var0.getClass().getSimpleName() + ": " + var0.getMessage();
   }
}
