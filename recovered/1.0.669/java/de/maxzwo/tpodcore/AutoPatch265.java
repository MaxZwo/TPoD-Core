package de.maxzwo.tpodcore;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class AutoPatch265 {
   private static volatile Object plugin;
   private static volatile boolean customAutoStarted;
   private static volatile boolean customPvpStarted;
   private static final Pattern HEX = Pattern.compile("&#([A-Fa-f0-9]{6})");
   private static final String SHOP_MARKER = "SHOP ÖFFNEN";

   private AutoPatch265() {
   }

   public static void start(Object var0) {
      plugin = var0;

      try {
         AutoPatch265Legacy.start(var0);
      } catch (Throwable var3) {
         log("Legacy265", var3);
      }

      try {
         SchedulerCompat.runTaskLater(var0, () -> {
            try {
               applyConfig();
               stopLegacyAutoMessages();
               if (!customAutoStarted) {
                  customAutoStarted = true;
                  scheduleNextNormal();
               }

               if (!customPvpStarted) {
                  customPvpStarted = true;
                  schedulePvp();
               }

               installAdminCommand();
            } catch (Throwable var1) {
               log("apply", var1);
            }
         }, 20L);
         SchedulerCompat.runTaskTimer(var0, () -> {
            try {
               hideAllOpenPaneTooltips();
            } catch (Throwable var1) {
            }
         }, 1L, 1L);
         Patch269.start(var0);
      } catch (Throwable var2) {
         log("Start269", var2);
      }

      Patch281.start(var0);
   }

   private static void applyConfig() throws Exception {
      Object var0 = call(plugin, "getConfig");
      ArrayList var1 = new ArrayList((List)call(var0, "getStringList", "befehle-regeln.automessages.messages"));

      for (int var2 = 0; var2 < var1.size(); var2++) {
         if (var1.get(var2) != null && ((String)var1.get(var2)).contains("/booster")) {
            var1.set(var2, ((String)var1.get(var2)).replaceAll("&8»\\s+&d/booster", "&8» &d/booster"));
         }
      }

      addIfMissing(var1, "/plot merge", "&e❐   &8| &fDu möchtest deine &eGrundstücke vereinen&f? &8» &e/plot merge");
      addIfMissing(
         var1,
         "/plot warps",
         "&#00A800\ud83c\udf0d &8| &fEntdecke spannende Projekte unserer &#FF1744C&#FA1943o&#F51B42m&#F01D41m&#EB1F40u&#E6213Fn&#E1233Ei&#DC253Dt&#D7273Cy &8» &#00A800/&#06AA07p&#0BAC0El&#11AF15o&#16B11Ct &#21B529w&#2BBA37a&#37BE45r&#42C252p&#4DC760s"
      );
      addIfMissing(var1, "SHOP ÖFFNEN", "&#F2B600✦ &8| &fRänge, &cHaustiere &f& weitere Vorteile &8» &#F2B600&lSHOP ÖFFNEN");
      call(var0, "set", "befehle-regeln.automessages.messages", var1);
      call(var0, "set", "befehle-regeln.automessages.pvp.world", "__TPOD_OLD_PVP_DISABLED__");
      call(plugin, "saveConfig");
   }

   private static void addIfMissing(List<String> var0, String var1, String var2) {
      for (String var4 : var0) {
         if (var4 != null && var4.contains(var1)) {
            return;
         }
      }

      var0.add(var2);
   }

   private static void scheduleNextNormal() {
      try {
         Object var0 = call(plugin, "getConfig");
         int var1 = ((Number)call(var0, "getInt", "befehle-regeln.automessages.min-minutes", 5)).intValue();
         int var2 = ((Number)call(var0, "getInt", "befehle-regeln.automessages.max-minutes", 10)).intValue();
         if (var2 < var1) {
            var2 = var1;
         }

         int var3 = ThreadLocalRandom.current().nextInt(var1, var2 + 1);
         SchedulerCompat.runTaskLater(plugin, () -> {
            try {
               broadcastRandomNormal();
            } catch (Throwable var4x) {
               log("Normal", var4x);
            } finally {
               scheduleNextNormal();
            }
         }, var3 * 60L * 20L);
      } catch (Throwable var4) {
         log("ScheduleNormal", var4);
      }
   }

   private static void broadcastRandomNormal() throws Exception {
      Object var0 = call(plugin, "getConfig");
      List var1 = (List)call(var0, "getStringList", "befehle-regeln.automessages.messages");
      if (var1 != null && !var1.isEmpty()) {
         String var2 = AutoMessageHistory316.choose(var1);
         List var3 = (List)call(var0, "getStringList", "befehle-regeln.automessages.blacklist-worlds");

         for (Object var5 : onlinePlayers()) {
            try {
               Object var6 = call(var5, "getWorld");
               String var7 = String.valueOf(call(var6, "getName"));
               if (var3 == null || !var3.contains(var7)) {
                  if (var2.contains("SHOP ÖFFNEN")) {
                     sendShopClickable(var5);
                  } else {
                     sendLegacy(var5, var2);
                  }
               }
            } catch (Throwable var8) {
            }
         }
      }
   }

   private static void sendShopClickable(Object var0) throws Exception {
      Patch281.sendShopClickable(var0);
   }

   private static void schedulePvp() {
      try {
         long var0 = 72000L;
         SchedulerCompat.runTaskTimer(plugin, () -> {
            try {
               broadcastPvp(false);
            } catch (Throwable var1) {
               log("Pvp", var1);
            }
         }, var0, var0);
      } catch (Throwable var2) {
         log("SchedulePvp", var2);
      }
   }

   private static void broadcastPvp(boolean var0) throws Exception {
      Patch281.broadcastPvp(var0);
   }

   private static void installAdminCommand() throws Exception {
      Object var0 = call(plugin, "getCommand", "adminautomessage");
      if (var0 != null) {
         Class var1 = Class.forName("org.bukkit.command.CommandExecutor");
         Object var2 = SafeProxy329.newProxyInstance(var1.getClassLoader(), new Class[]{var1}, (var0x, var1x, var2x) -> {
            if ("onCommand".equals(var1x.getName())) {
               Object var3 = var2x[0];
               String[] var4 = (String[])var2x[3];

               try {
                  if (var4.length > 0 && "pvp".equalsIgnoreCase(var4[0])) {
                     broadcastPvp(true);
                  } else {
                     broadcastRandomNormal();
                  }

                  sendLegacy(var3, "&aAutoMessage wurde gesendet.");
               } catch (Throwable var6) {
                  log("AdminAuto", var6);
               }

               return true;
            } else if ("toString".equals(var1x.getName())) {
               return "TPoDCore269-adminautomessage";
            } else if ("hashCode".equals(var1x.getName())) {
               return System.identityHashCode(var0x);
            } else {
               return "equals".equals(var1x.getName()) ? var0x == var2x[0] : null;
            }
         });
         call(var0, "setExecutor", var2);
      }
   }

   private static void hideAllOpenPaneTooltips() throws Exception {
      Patch281.hideAllOpenPaneTooltips();
   }

   private static Collection<?> onlinePlayers() throws Exception {
      return (Collection<?>)callStatic(Class.forName("org.bukkit.Bukkit"), "getOnlinePlayers");
   }

   private static void sendLegacy(Object var0, String var1) {
      if (Settings503.automessage(var0)) {
         try {
            call(var0, "sendMessage", color(var1));
         } catch (Throwable var3) {
         }
      }
   }

   private static String color(String var0) {
      if (var0 == null) {
         return "";
      }

      Matcher var1 = HEX.matcher(var0);
      StringBuffer var2 = new StringBuffer();

      while (var1.find()) {
         String var3 = var1.group(1);
         StringBuilder var4 = new StringBuilder("§x");

         for (char var8 : var3.toCharArray()) {
            var4.append('§').append(var8);
         }

         var1.appendReplacement(var2, Matcher.quoteReplacement(var4.toString()));
      }

      var1.appendTail(var2);
      return var2.toString().replace('&', '§');
   }

   private static Object call(Object var0, String var1, Object... var2) throws Exception {
      var2 = FriendChat482.before(var0, var1, var2);
      Method var3 = findCompatible(var0.getClass(), var1, var2);
      return GuiSkin490.invoke(var3, var0, var2);
   }

   private static Object callStatic(Class<?> var0, String var1, Object... var2) throws Exception {
      Method var3 = findCompatible(var0, var1, var2);
      return GuiSkin490.invoke(var3, null, var2);
   }

   private static Method findCompatible(Class<?> var0, String var1, Object[] var2) throws Exception {
      for (Method var6 : var0.getMethods()) {
         if (var6.getName().equals(var1) && compatible(var6.getParameterTypes(), var2)) {
            return var6;
         }
      }

      for (Method var10 : var0.getDeclaredMethods()) {
         if (var10.getName().equals(var1) && compatible(var10.getParameterTypes(), var2)) {
            var10.setAccessible(true);
            return var10;
         }
      }

      throw new NoSuchMethodException(var0.getName() + "." + var1);
   }

   private static boolean compatible(Class<?>[] var0, Object[] var1) {
      if (var0.length != var1.length) {
         return false;
      }

      for (int var2 = 0; var2 < var0.length; var2++) {
         if (var1[var2] != null) {
            Class var3 = var0[var2].isPrimitive() ? wrap(var0[var2]) : var0[var2];
            if (!var3.isAssignableFrom(var1[var2].getClass())) {
               return false;
            }
         }
      }

      return true;
   }

   private static Class<?> wrap(Class<?> var0) {
      if (var0 == boolean.class) {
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

   private static void log(String var0, Throwable var1) {
      try {
         Object var2 = call(plugin, "getLogger");
         call(var2, "warning", "[269] " + var0 + ": " + root(var1));
      } catch (Throwable var3) {
      }
   }

   private static String root(Throwable var0) {
      Throwable var1 = var0;

      while (var1.getCause() != null && var1.getCause() != var1) {
         var1 = var1.getCause();
      }

      return var1.getClass().getSimpleName() + ": " + var1.getMessage();
   }

   private static void stopLegacyAutoMessages() {
   }
}
