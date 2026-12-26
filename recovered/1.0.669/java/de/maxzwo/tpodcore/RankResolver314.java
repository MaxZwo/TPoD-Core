package de.maxzwo.tpodcore;

import java.lang.reflect.Method;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class RankResolver314 {
   private static final List<String> ORDER = List.of(
      "op",
      "op",
      "admin",
      "developer",
      "moderator+",
      "moderator",
      "supporter+",
      "supporter",
      "jrsupporter",
      "jr-sup",
      "builder",
      "youtuber",
      "streamer",
      "platin",
      "legend",
      "hero",
      "spieler"
   );

   private RankResolver314() {
   }

   public static String resolve(Object var0) {
      if (Patch359Helper.isInhaber(var0)) {
         return "op";
      }

      if (var0 == null) {
         return "";
      }

      LinkedHashSet var1 = new LinkedHashSet();

      try {
         Object var2 = call(var0, "getUniqueId");
         Class var3 = Class.forName("net.luckperms.api.LuckPerms");
         Class var4 = Class.forName("org.bukkit.Bukkit");
         Object var5 = GuiSkin490.invoke(var4.getMethod("getServicesManager"), null, new Object[0]);
         Object var6 = GuiSkin490.invoke(var5.getClass().getMethod("getRegistration", Class.class), var5, new Object[]{var3});
         if (var6 != null) {
            Object var7 = GuiSkin490.invoke(var6.getClass().getMethod("getProvider"), var6, new Object[0]);
            Object var8 = call(var7, "getUserManager");
            Method var9 = null;

            for (Method var13 : var8.getClass().getMethods()) {
               if (var13.getName().equals("getUser") && var13.getParameterCount() == 1) {
                  var9 = var13;
                  break;
               }
            }

            Object var25 = var9 == null ? null : GuiSkin490.invoke(var9, var8, new Object[]{var2});
            if (var25 != null) {
               add(var1, call(var25, "getPrimaryGroup"));

               try {
                  collectNodes(var1, call(var25, "getNodes"));
               } catch (Throwable var16) {
               }

               try {
                  Object var26 = call(var25, "getCachedData");
                  Object var27 = call(var26, "getMetaData");
                  Object var28 = call(var27, "getPrefix");
                  if (var28 != null) {
                     inferFromText(var1, String.valueOf(var28));
                  }
               } catch (Throwable var15) {
               }
            }
         }
      } catch (Throwable var17) {
      }

      for (String var20 : ORDER) {
         for (String var23 : permissionVariants(var20)) {
            try {
               Object var24 = GuiSkin490.invoke(var0.getClass().getMethod("hasPermission", String.class), var0, new Object[]{var23});
               if (Boolean.TRUE.equals(var24)) {
                  var1.add(var20);
               }
            } catch (Throwable var14) {
            }
         }
      }

      for (String var21 : ORDER) {
         if (var1.contains(var21)) {
            return normalizeAlias(var21);
         }
      }

      return var1.isEmpty() ? "" : normalizeAlias((String)var1.iterator().next());
   }

   private static List<String> permissionVariants(String var0) {
      String var1 = normalizeAlias(var0);
      return List.of("group." + var1, "luckperms.group." + var1, "tpod.rank." + var1);
   }

   private static String normalizeAlias(String var0) {
      if (var0 == null) {
         return "";
      } else {
         var0 = var0.toLowerCase(Locale.ROOT).trim().replace(" ", "").replace("_", "-");
         if (var0.equals("jr-supporter") || var0.equals("jrsupporter") || var0.equals("jr-sup")) {
            return "jrsupporter";
         } else {
            return var0.equals("platinum") ? "platin" : var0;
         }
      }
   }

   private static void inferFromText(Set<String> var0, String var1) {
      String var2 = var1.toLowerCase(Locale.ROOT).replaceAll("(?i)[&§][0-9a-fk-or]", "").replaceAll("(?i)&#[0-9a-f]{6}", "");

      for (String var4 : ORDER) {
         if (var2.contains(var4.replace("+", ""))) {
            var0.add(normalizeAlias(var4));
         }
      }
   }

   private static void collectNodes(Set<String> var0, Object var1) {
      if (var1 instanceof Iterable) {
         for (Object var4 : (Iterable)var1) {
            if (var4 != null) {
               try {
                  Object var5 = call(var4, "getKey");
                  String var6 = String.valueOf(var5).toLowerCase(Locale.ROOT);
                  if (var6.startsWith("group.")) {
                     add(var0, var6.substring(6));
                  }
               } catch (Throwable var7) {
               }
            }
         }
      }
   }

   private static void add(Set<String> var0, Object var1) {
      if (var1 != null) {
         String var2 = normalizeAlias(String.valueOf(var1));
         if (!var2.isEmpty()) {
            var0.add(var2);
         }
      }
   }

   private static Object call(Object var0, String var1) throws Exception {
      Method var2 = var0.getClass().getMethod(var1);
      return GuiSkin490.invoke(var2, var0, new Object[0]);
   }
}
