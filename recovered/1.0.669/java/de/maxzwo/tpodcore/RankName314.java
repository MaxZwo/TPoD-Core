package de.maxzwo.tpodcore;

import java.lang.reflect.Method;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class RankName314 {
   private static final Pattern HEX = Pattern.compile("(?:&)?#([0-9a-fA-F]{6})");
   private static final Pattern LEGACY = Pattern.compile("[&§]([0-9a-fA-F])");

   private RankName314() {
   }

   public static String simple(Object var0) {
      String var1 = "Spieler";

      try {
         var1 = String.valueOf(GuiSkin490.invoke(var0.getClass().getMethod("getName"), var0, new Object[0]));
      } catch (Throwable var3) {
      }

      String var2 = lastColor(luckPermsPrefix(var0));
      if (var2.isEmpty()) {
         var2 = fallbackColor(RankResolver314.resolve(var0));
      }

      if (var2.isEmpty()) {
         var2 = "§f";
      }

      return var2 + var1;
   }

   private static String luckPermsPrefix(Object var0) {
      try {
         Class var1 = Class.forName("net.luckperms.api.LuckPermsProvider");
         Object var2 = GuiSkin490.invoke(var1.getMethod("get"), null, new Object[0]);
         Object var3 = GuiSkin490.invoke(var2.getClass().getMethod("getUserManager"), var2, new Object[0]);
         Object var4 = GuiSkin490.invoke(var0.getClass().getMethod("getUniqueId"), var0, new Object[0]);
         Method var5 = null;

         for (Method var9 : var3.getClass().getMethods()) {
            if (var9.getName().equals("getUser") && var9.getParameterCount() == 1) {
               var5 = var9;
               break;
            }
         }

         Object var11 = var5 == null ? null : GuiSkin490.invoke(var5, var3, new Object[]{var4});
         if (var11 == null) {
            return "";
         }

         Object var12 = GuiSkin490.invoke(var11.getClass().getMethod("getCachedData"), var11, new Object[0]);
         Object var13 = GuiSkin490.invoke(var12.getClass().getMethod("getMetaData"), var12, new Object[0]);
         Object var14 = GuiSkin490.invoke(var13.getClass().getMethod("getPrefix"), var13, new Object[0]);
         return var14 == null ? "" : String.valueOf(var14);
      } catch (Throwable var10) {
         return "";
      }
   }

   private static String lastColor(String var0) {
      if (var0 == null) {
         return "";
      }

      String var1 = "";
      Matcher var2 = HEX.matcher(var0);

      while (var2.find()) {
         var1 = hex(var2.group(1));
      }

      Matcher var3 = LEGACY.matcher(var0);

      while (var3.find()) {
         var1 = "§" + var3.group(1).toLowerCase(Locale.ROOT);
      }

      return var1;
   }

   private static String fallbackColor(String var0) {
      if (var0 == null) {
         return "§f";
      }

      return switch (var0.toLowerCase(Locale.ROOT)) {
         case "op" -> "§4";
         case "op", "admin", "developer" -> "§c";
         case "moderator", "moderator+" -> "§5";
         case "supporter", "supporter+", "jrsupporter" -> "§e";
         case "streamer" -> "§5";
         case "youtuber" -> "§c";
         case "builder" -> hex("85D344");
         case "platin" -> hex("6340A3");
         default -> "§f";
      };
   }

   private static String hex(String var0) {
      StringBuilder var1 = new StringBuilder("§x");

      for (char var5 : var0.toCharArray()) {
         var1.append('§').append(var5);
      }

      return var1.toString();
   }
}
