package de.maxzwo.tpodcore;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

public final class Patch280 {
   private Patch280() {
   }

   public static void sendShopClickable(Object var0) {
      Patch270.sendShopClickable(var0);
   }

   public static void broadcastPvp(boolean var0) {
      Patch270.broadcastPvp(var0);
   }

   public static void hideAllOpenPaneTooltips() {
      Patch270.hideAllOpenPaneTooltips();
   }

   public static void start(Object var0) {
      try {
         Patch270.start(var0);
      } catch (Throwable var5) {
         log(var0, "[280] Patch270 konnte nicht gestartet werden: " + root(var5));
      }

      try {
         Object var1 = call(var0, "getConfig");
         List var2 = (List)call(var1, "getStringList", "befehle-regeln.automessages.messages");
         ArrayList var3 = new ArrayList(var2 == null ? List.of() : var2);
         replaceOrAdd(
            var3, "/plot check", "&a⌂ &8| &fDu möchtest ein &besetztes Grundstück &fübernehmen? Prüfe, ob du es beanspruchen kannst &8» &a/plot check"
         );
         replaceOrAdd(var3, "/plot merge", "&e❐ &8| &fDu möchtest deine &eGrundstücke vereinen&f? &8» &e/plot merge");
         replaceOrAdd(var3, "/wiki", "&b✎ &8| &fDu brauchst Hilfe? Antworten findest du in unserer &bWiki &8» &b/wiki");
         call(var1, "set", "befehle-regeln.automessages.messages", var3);
         call(var0, "saveConfig");
         reloadBefehleRegeln(var0);
         log(var0, "[283] AutoMessages /plot check + /plot merge aktualisiert und neu geladen.");
      } catch (Throwable var4) {
         log(var0, "[283] AutoMessage-Fix fehlgeschlagen: " + root(var4));
      }
   }

   private static void replaceOrAdd(List<String> var0, String var1, String var2) {
      for (int var3 = 0; var3 < var0.size(); var3++) {
         String var4 = (String)var0.get(var3);
         if (var4 != null && var4.contains(var1)) {
            var0.set(var3, var2);
            return;
         }
      }

      var0.add(var2);
   }

   private static void reloadBefehleRegeln(Object var0) throws Exception {
      Class var1 = var0.getClass();
      Field var2 = null;

      while (var1 != null && var2 == null) {
         try {
            var2 = var1.getDeclaredField("befehleRegeln");
         } catch (NoSuchFieldException var5) {
            var1 = var1.getSuperclass();
         }
      }

      if (var2 != null) {
         var2.setAccessible(true);
         Object var3 = var2.get(var0);
         if (var3 != null) {
            Method var4 = var3.getClass().getDeclaredMethod("reload");
            var4.setAccessible(true);
            GuiSkin490.invoke(var4, var3, new Object[0]);
         }
      }
   }

   private static Object call(Object var0, String var1, Object... var2) throws Exception {
      var2 = FriendChat482.before(var0, var1, var2);
      Method var3 = null;

      for (Method var7 : var0.getClass().getMethods()) {
         if (var7.getName().equals(var1) && var7.getParameterCount() == var2.length) {
            Class[] var8 = var7.getParameterTypes();
            boolean var9 = true;

            for (int var10 = 0; var10 < var8.length; var10++) {
               if (var2[var10] != null && !wrap(var8[var10]).isAssignableFrom(var2[var10].getClass())) {
                  var9 = false;
                  break;
               }
            }

            if (var9) {
               var3 = var7;
               break;
            }
         }
      }

      if (var3 == null) {
         throw new NoSuchMethodException(var0.getClass().getName() + "." + var1);
      } else {
         return GuiSkin490.invoke(var3, var0, var2);
      }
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

   private static void log(Object var0, String var1) {
      try {
         Object var2 = call(var0, "getLogger");
         call(var2, "info", var1);
      } catch (Throwable var3) {
      }
   }

   private static String root(Throwable var0) {
      Throwable var1 = var0;

      while (var1.getCause() != null) {
         var1 = var1.getCause();
      }

      String var2 = var1.getMessage();
      return var1.getClass().getSimpleName() + (var2 == null ? "" : ": " + var2);
   }
}
