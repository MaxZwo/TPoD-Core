package de.maxzwo.tpodcore;

import java.util.Locale;

public final class PayRankColor317 {
   private PayRankColor317() {
   }

   public static String simple(Object var0) {
      String var1 = "Spieler";

      try {
         var1 = String.valueOf(GuiSkin490.invoke(var0.getClass().getMethod("getName"), var0, new Object[0]));
      } catch (Throwable var7) {
      }

      String var2;
      try {
         var2 = RankResolver314.resolve(var0);
      } catch (Throwable var6) {
         var2 = "default";
      }

      if (var2 == null) {
         var2 = "default";
      }

      var2 = var2.toLowerCase(Locale.ROOT).replace(" ", "");

      String var3 = switch (var2) {
         case "op", "op", "op" -> "§3";
         case "admin", "developer" -> "§c";
         case "moderator", "moderator+", "moderatorplus" -> "§5";
         case "supporter", "supporter+", "supporterplus" -> "§e";
         case "jrsupporter" -> "§6";
         case "builder" -> hex("85D344");
         case "youtuber" -> "§c";
         case "streamer" -> hex("6340A3");
         case "platin" -> "§b";
         case "legend" -> "§a";
         case "hero" -> "§d";
         default -> "§7";
      };
      return var3 + var1;
   }

   private static String hex(String var0) {
      StringBuilder var1 = new StringBuilder("§x");

      for (char var5 : var0.toCharArray()) {
         var1.append('§').append(var5);
      }

      return var1.toString();
   }
}
