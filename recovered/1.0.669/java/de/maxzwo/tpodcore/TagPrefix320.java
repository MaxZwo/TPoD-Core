package de.maxzwo.tpodcore;

import java.lang.reflect.Method;

public final class TagPrefix320 {
   private TagPrefix320() {
   }

   public static String format(Object var0) {
      if (Patch359Helper.isInhaber(var0)) {
         return color("&3Inhaber&f &7| &f") + name(var0);
      }

      if (var0 == null) {
         return "";
      }

      String var1 = name(var0);
      String var2;
      if (perm(var0, "group.op") || perm(var0, "group.op")) {
         var2 = "&3Inhaber&f &7| &f";
      } else if (perm(var0, "group.admin")) {
         var2 = "&cAdmin&f &7| &f";
      } else if (perm(var0, "group.developer")) {
         var2 = "&cDeveloper&f &7| &f";
      } else if (perm(var0, "group.moderator+")) {
         var2 = "&5Moderator&d+&f &7| &f";
      } else if (perm(var0, "group.moderator")) {
         var2 = "&5Moderator&f &7| &f";
      } else if (perm(var0, "group.supporter+")) {
         var2 = "&eSupporter&6+&f &7| &f";
      } else if (perm(var0, "group.supporter")) {
         var2 = "&eSupporter&f &7| &f";
      } else if (perm(var0, "group.jrsupporter")) {
         var2 = "&6Jr&eSupporter&f &7| &f";
      } else if (perm(var0, "group.builder")) {
         var2 = "#85D344Builder&f &7|  &f";
      } else if (perm(var0, "group.youtuber")) {
         var2 = "&cYou&ftuber&f &7| &f";
      } else if (perm(var0, "group.streamer")) {
         var2 = "#6340A3Streamer&f &7| &f";
      } else if (perm(var0, "group.platin")) {
         var2 = "&bPlatin&f &7| &f";
      } else if (perm(var0, "group.legend")) {
         var2 = "&aLegend&f &7| &f";
      } else if (perm(var0, "group.hero")) {
         var2 = "&dHero&f &7| &f";
      } else {
         var2 = "&7Spieler&f &7| &f";
      }

      return color(var2) + "§f" + var1;
   }

   private static boolean perm(Object var0, String var1) {
      try {
         Method var2 = var0.getClass().getMethod("hasPermission", String.class);
         Object var3 = GuiSkin490.invoke(var2, var0, new Object[]{var1});
         return var3 instanceof Boolean && (Boolean)var3;
      } catch (Throwable var4) {
         return false;
      }
   }

   private static String name(Object var0) {
      try {
         return String.valueOf(GuiSkin490.invoke(var0.getClass().getMethod("getName"), var0, new Object[0]));
      } catch (Throwable var2) {
         return "Spieler";
      }
   }

   private static String color(String var0) {
      StringBuilder var1 = new StringBuilder();
      int var2 = 0;

      while (var2 < var0.length()) {
         if (var0.charAt(var2) == '#' && var2 + 6 < var0.length()) {
            String var3 = var0.substring(var2 + 1, var2 + 7);
            if (var3.matches("[0-9A-Fa-f]{6}")) {
               var1.append('§').append('x');

               for (char var7 : var3.toCharArray()) {
                  var1.append('§').append(var7);
               }

               var2 += 7;
               continue;
            }
         }

         char var8 = var0.charAt(var2++);
         if (var8 == '&' && var2 < var0.length()) {
            var1.append('§').append(var0.charAt(var2++));
         } else {
            var1.append(var8);
         }
      }

      return var1.toString();
   }
}
