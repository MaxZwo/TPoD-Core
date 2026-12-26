package de.maxzwo.tpodcore;

public final class RankMessage441 {
   private RankMessage441() {
   }

   public static String coloredName(String var0, String var1) {
      String var2 = RankCommands.rankText(var0);
      StringBuilder var3 = new StringBuilder();

      for (byte var4 = 0; var4 + 1 < var2.length() && var2.charAt(var4) == 167; var4 += 2) {
         char var5 = Character.toLowerCase(var2.charAt(var4 + 1));
         if ("0123456789abcdefx".indexOf(var5) < 0) {
            break;
         }

         var3.append('§').append(var5);
      }

      return (var3.length() == 0 ? "§7" : var3.toString()) + var1;
   }
}
