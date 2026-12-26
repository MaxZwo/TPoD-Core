package de.maxzwo.tpodcore;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class Patch286 {
   private static Object plugin;
   public static final String HEAD_BIG = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOWY2YmIzYWQ4ZGFmMGMxNDk5YjVlNDZkY2Y0MTc2YzgzNDU0MzU1M2ExYTgxODAwOWU3Njc1ZTg5NjI5NWUxYSJ9fX0=";
   public static final String HEAD_SINGLE = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYmFkYzA0OGE3Y2U3OGY3ZGFkNzJhMDdkYTI3ZDg1YzA5MTY4ODFlNTUyMmVlZWQxZTNkYWYyMTdhMzhjMWEifX19";

   private Patch286() {
   }

   public static void start(Object var0) {
      plugin = var0;

      try {
         fixConfig();
      } catch (Throwable var2) {
         log("[286] Config/AutoMessages: " + root(var2));
      }

      log("[286] AutoMessages + Plot/Farmwelt-Heads + Rankfarben-/Pay-Fix aktiv.");
   }

   private static void fixConfig() throws Exception {
      Object var0 = call(plugin, "getConfig");
      Object var1 = call(var0, "getStringList", "befehle-regeln.automessages.messages");
      ArrayList var2 = new ArrayList();
      if (var1 instanceof List) {
         for (Object var4 : (List)var1) {
            if (var4 != null) {
               var2.add(String.valueOf(var4));
            }
         }
      }

      replaceOrAdd(var2, "/plot check", "&a⌂ &8| &fDu möchtest ein &besetztes Grundstück &fübernehmen? Prüfe, ob du es beanspruchen kannst &8» &a/plot check");
      replaceOrAdd(var2, "/plot merge", "&e❐ &8| &fDu möchtest deine &eGrundstücke vereinen&f? &8» &e/plot merge");
      replaceOrAdd(var2, "/wiki", "&b✎ &8| &fDu brauchst Hilfe? Antworten findest du in unserer &bWiki &8» &b/wiki");
      replaceOrAdd(
         var2, "/quest beginner", "&6☑ &8| &fHast du schon alle &6Beginner-Quests &fabgeschlossen? &fSichere dir tolle &eBelohnungen &8» &6/quest beginner"
      );

      for (int var5 = 0; var5 < var2.size(); var5++) {
         String var6 = (String)var2.get(var5);
         if (var6 != null) {
            var6 = var6.replace("Belonungen", "Belohnungen")
               .replace("Belohnugen", "Belohnungen")
               .replace("esetzte Grundstück", "besetztes Grundstück")
               .replace("besetzte Grundstück", "besetztes Grundstück")
               .replace("Grundstueck", "Grundstück")
               .replace("Grundstuecke", "Grundstücke")
               .replace("taegliche", "tägliche")
               .replace("Ressourcen", "Ressourcen");
            var2.set(var5, var6);
         }
      }

      set(var0, "befehle-regeln.automessages.messages", var2);
      set(
         var0,
         "heads.info",
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYmFkYzA0OGE3Y2U3OGY3ZGFkNzJhMDdkYTI3ZDg1YzA5MTY4ODFlNTUyMmVlZWQxZTNkYWYyMTdhMzhjMWEifX19"
      );
      set(var0, "config-version", 55);
      call(plugin, "saveConfig");
      log("[286] AutoMessages rechtschreibgeprüft; /quest beginner vorhanden; heads.info gesetzt.");
   }

   private static void replaceOrAdd(List<String> var0, String var1, String var2) {
      boolean var3 = false;

      for (int var4 = var0.size() - 1; var4 >= 0; var4--) {
         String var5 = (String)var0.get(var4);
         if (var5 != null && var5.toLowerCase(Locale.ROOT).contains(var1.toLowerCase(Locale.ROOT))) {
            if (!var3) {
               var0.set(var4, var2);
               var3 = true;
            } else {
               var0.remove(var4);
            }
         }
      }

      if (!var3) {
         var0.add(var2);
      }
   }

   public static String simpleColoredName(Object var0) {
      return RankName314.simple(var0);
   }

   private static void set(Object var0, String var1, Object var2) throws Exception {
      call(var0, "set", var1, var2);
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
