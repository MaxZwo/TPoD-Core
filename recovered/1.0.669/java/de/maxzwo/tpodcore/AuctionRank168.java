package de.maxzwo.tpodcore;

import java.lang.reflect.Method;
import java.util.Locale;

public final class AuctionRank168 {
   private static Object plugin;
   private static final String[] GROUPS_HIGH_TO_LOW = new String[]{
      "op",
      "admin",
      "developer",
      "moderator+",
      "moderator",
      "supporter+",
      "supporter",
      "jr-sup",
      "builder",
      "youtuber",
      "streamer",
      "platin",
      "legend",
      "hero",
      "spieler"
   };

   private AuctionRank168() {
   }

   public static void setPlugin(Object var0) {
      plugin = var0;
   }

   public static String primaryGroup(Object var0) {
      if (var0 == null) {
         return "spieler";
      }

      if (hasPermission(var0, "group.op")) {
         return "op";
      }

      try {
         Class var1 = Class.forName("net.luckperms.api.LuckPermsProvider");
         Object var2 = GuiSkin490.invoke(var1.getMethod("get"), null, new Object[0]);
         Object var3 = GuiSkin490.invoke(var2.getClass().getMethod("getUserManager"), var2, new Object[0]);
         Object var4 = GuiSkin490.invoke(var0.getClass().getMethod("getUniqueId"), var0, new Object[0]);
         Object var5 = null;

         for (Method var9 : var3.getClass().getMethods()) {
            if (var9.getName().equals("getUser") && var9.getParameterCount() == 1 && var9.getParameterTypes()[0].getName().equals("java.util.UUID")) {
               var5 = GuiSkin490.invoke(var9, var3, new Object[]{var4});
               break;
            }
         }

         if (var5 != null) {
            Object var16 = GuiSkin490.invoke(var5.getClass().getMethod("getPrimaryGroup"), var5, new Object[0]);
            String var18 = canonical(String.valueOf(var16));
            if (!var18.isBlank() && !var18.equals("default")) {
               return var18;
            }
         }
      } catch (Throwable var10) {
      }

      for (String var14 : GROUPS_HIGH_TO_LOW) {
         if (!var14.equals("spieler")) {
            String[] var15 = new String[]{var14, var14.replace("+", "plus"), var14.replace("-", ""), var14.replace("-", "_")};

            for (String var21 : var15) {
               if (hasPermission(var0, "group." + var21)) {
                  return canonical(var14);
               }
            }
         }
      }

      return "spieler";
   }

   public static int slots(Object var0) {
      return RankRules485.auctionSlots(var0);
   }

   public static String color(Object var0) {
      String var1 = primaryGroup(var0);

      return switch (var1) {
         case "op" -> "&3";
         case "admin", "developer" -> "&c";
         case "moderator", "moderator+", "streamer" -> "&5";
         case "supporter", "supporter+", "jr-sup" -> "&e";
         case "youtuber" -> "&c";
         case "builder" -> "&2";
         case "platin" -> "&b";
         case "legend" -> "&6";
         case "hero" -> "&9";
         default -> "&7";
      };
   }

   static String canonical(String var0) {
      String var1 = norm(var0);
      if (var1.equals("jr-sup") || var1.equals("jrsup") || var1.equals("jrsupporter")) {
         return "jr-sup";
      } else if (var1.equals("supporterplus")) {
         return "supporter+";
      } else if (var1.equals("moderatorplus")) {
         return "moderator+";
      } else {
         return !var1.equals("owner") && !var1.equals("inhaber") ? var1 : "op";
      }
   }

   static String norm(String var0) {
      return stripColors(var0 == null ? "" : var0).trim().toLowerCase(Locale.ROOT).replace(" ", "");
   }

   static String stripColors(String var0) {
      return var0 == null ? "" : var0.replaceAll("(?i)[&§][0-9A-FK-ORX]", "");
   }

   private static boolean hasPermission(Object var0, String var1) {
      try {
         Object var2 = GuiSkin490.invoke(var0.getClass().getMethod("hasPermission", String.class), var0, new Object[]{var1});
         return Boolean.TRUE.equals(var2);
      } catch (Throwable var3) {
         return false;
      }
   }

   private static int cfgInt(String var0, int var1) {
      if (plugin == null) {
         return var1;
      }

      try {
         Object var2 = GuiSkin490.invoke(plugin.getClass().getMethod("getConfig"), plugin, new Object[0]);

         try {
            Object var3 = GuiSkin490.invoke(var2.getClass().getMethod("getInt", String.class, int.class), var2, new Object[]{var0, var1});
            return ((Number)var3).intValue();
         } catch (NoSuchMethodException var6) {
            Object var4 = GuiSkin490.invoke(var2.getClass().getMethod("contains", String.class), var2, new Object[]{var0});
            if (!Boolean.TRUE.equals(var4)) {
               return var1;
            }

            Object var5 = GuiSkin490.invoke(var2.getClass().getMethod("getInt", String.class), var2, new Object[]{var0});
            return ((Number)var5).intValue();
         }
      } catch (Throwable var7) {
         return var1;
      }
   }
}
