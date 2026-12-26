package de.maxzwo.tpodcore;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class RankColor446 {
   static String color(String var0) {
      if (FriendChat482.isPlayerRank(var0)) {
         return "§9";
      }

      if (var0 == null) {
         return "§7";
      }

      if (var0.equalsIgnoreCase("streamer")) {
         return hex("6340A3");
      }

      if (var0.equalsIgnoreCase("builder")) {
         return hex("85D344");
      }

      String var1 = RankCommands.rankText(var0);
      Matcher var2 = Pattern.compile("(?i)§x(?:§[0-9a-f]){6}|§[0-9a-f]").matcher(var1);
      return var2.find() ? var2.group() : "§7";
   }

   static String hex(String var0) {
      StringBuilder var1 = new StringBuilder("§x");

      for (char var5 : var0.toCharArray()) {
         var1.append('§').append(var5);
      }

      return var1.toString();
   }
}
